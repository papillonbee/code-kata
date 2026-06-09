package com.code.kata.service;


import com.code.kata.client.HealthApiClient;
import com.code.kata.model.Server;
import com.code.kata.service.strategy.LoadBalancerStrategy;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

/**
 * LoadBalancerServiceImpl
 *
 * @author papan.yongmalwong
 * @version LoadBalancerServiceImpl.java v1.0 2026-04-01
 */
public class LoadBalancerServiceImpl implements LoadBalancerService {

    // requirements: design load balancer service

    // load balancer distributes incoming requests to multiple servers
    // - register/deregister server — called by downstream services
    // - select server — called by itself to route incoming request to a specific server

    // stateless vs stateful
    // stateless at client level
    // stateful at server level, e.g., keep a list of servers in concrete class of load balancer

    // select server has strategy = round-robin for simplicity

    private static final Logger LOGGER = LoggerFactory.getLogger(LoadBalancerServiceImpl.class);

    private final HealthApiClient healthApiClient;

    private final LoadBalancerStrategy loadBalancerStrategy;

    public LoadBalancerServiceImpl(HealthApiClient healthApiClient, LoadBalancerStrategy loadBalancerStrategy) {
        this.healthApiClient = healthApiClient;
        this.loadBalancerStrategy = loadBalancerStrategy;
        startHealthCheck();
    }

    private final ConcurrentMap<String, Server> servers = new ConcurrentHashMap<>();

    private final ScheduledExecutorService healthCheckScheduler = Executors.newSingleThreadScheduledExecutor();

    private final AtomicInteger roundRobinCounter = new AtomicInteger(0);

    @Override
    public void registerServer(Server server) {
        if (server == null) throw new IllegalArgumentException("Cannot register null server");
        // optimistic lock by each server's id is more preferred over pessimistic lock on full list of servers
        // so server registration can scale by server's id
        Server previous = servers.putIfAbsent(server.getId(), server);
        if (previous == null) {
            LOGGER.info("Adding server: {}", server.getId());
        }
    }

    @Override
    public Server selectServer() {
        List<Server> healthyServers = servers.values().stream().filter(Server::isHealthy).collect(Collectors.toList());
        if (healthyServers.isEmpty()) {
            throw new IllegalStateException("No healthy servers available");
        }
        // pass snapshot of healthy servers down to strategy
        return loadBalancerStrategy.select(healthyServers);
    }

    private void startHealthCheck() {
        healthCheckScheduler.scheduleAtFixedRate(this::doHealthCheck, 0, 5, TimeUnit.SECONDS);
    }

    private void doHealthCheck() {
        LOGGER.info("Start health check for {} servers", servers.size());
        for (Server server : servers.values()) {
            try {
                boolean healthy = healthApiClient.health(server);
                LOGGER.info("Server: {} healthy: {}", server.getId(), healthy);
                server.setHealthy(healthy);
            } catch (Exception e) {
                LOGGER.info("Server: {} not healthy with exception: {}", server.getId(), e.getMessage());
                server.setHealthy(false);
            }
        }
    }
}
