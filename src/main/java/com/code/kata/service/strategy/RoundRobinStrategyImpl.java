package com.code.kata.service.strategy;


import com.code.kata.model.Server;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * RoundRobinStrategyImpl
 *
 * @author papan.yongmalwong
 * @version RoundRobinStrategyImpl.java v1.0 2026-04-01
 */
public class RoundRobinStrategyImpl implements LoadBalancerStrategy {

    private final AtomicInteger roundRobinCounter = new AtomicInteger(0);

    @Override
    public Server select(List<Server> servers) {
        int i = Math.abs(roundRobinCounter.getAndIncrement() % servers.size());
        return servers.get(i);
    }
}
