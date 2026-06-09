package com.code.kata.service;

import com.code.kata.client.HealthApiClient;
import com.code.kata.model.Server;
import com.code.kata.service.strategy.LoadBalancerStrategy;
import com.code.kata.service.strategy.RoundRobinStrategyImpl;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * LoadBalancerServiceImplTest
 *
 * @author papan.yongmalwong
 * @version LoadBalancerServiceImplTest.java v1.0 2026-04-01
 */
public class LoadBalancerServiceImplTest {

    private LoadBalancerService lb;

    private HealthApiClient healthApiClient;

    private LoadBalancerStrategy strategy;

    @Before
    public void beforeEach() {
        healthApiClient = Mockito.mock(HealthApiClient.class);
        Mockito.when(healthApiClient.health(Mockito.any())).thenReturn(true);

        strategy = new RoundRobinStrategyImpl();
        lb = new LoadBalancerServiceImpl(healthApiClient, strategy);
    }

    @Test
    public void testRegisterServerSuccessfully() throws NoSuchFieldException, IllegalAccessException {
        Server server = new Server("1", "localhost", 15000);
        lb.registerServer(server);

        List<Server> servers = getServers(lb);
        Assert.assertNotNull(servers);
        Assert.assertEquals(1, servers.size());
        Assert.assertTrue(servers.stream().anyMatch(s -> s.getId().equals(server.getId())));
        Assert.assertTrue(server.isHealthy());
    }

    @Test
    public void testRegisterDuplicateServerIgnored() throws NoSuchFieldException, IllegalAccessException {
        Server server = new Server("1", "localhost", 15000);
        lb.registerServer(server);
        lb.registerServer(server);

        List<Server> servers = getServers(lb);
        Assert.assertNotNull(servers);
        Assert.assertEquals(1, servers.size());
        Assert.assertTrue(servers.stream().anyMatch(s -> s.getId().equals(server.getId())));
        Assert.assertTrue(server.isHealthy());
    }

    @Test
    public void testRegisterNullServerThrowsException() {
        IllegalArgumentException e = Assert.assertThrows(IllegalArgumentException.class, () -> lb.registerServer(null));
        Assert.assertEquals("Cannot register null server", e.getMessage());
    }

    @Test
    public void testServerListThreadSafety() throws NoSuchFieldException, IllegalAccessException, InterruptedException {
        ExecutorService executorService = Executors.newFixedThreadPool(10);

        List<Callable<Void>> tasks = IntStream.range(0, 100).mapToObj(i ->
                        (Callable<Void>) (() -> {
                            Server server = new Server(String.valueOf(i), "localhost", 15000 + i);
                            lb.registerServer(server);
                            return null;
                        }))
                .collect(Collectors.toList());

        executorService.invokeAll(tasks);

        executorService.shutdown();
        boolean terminated = executorService.awaitTermination(10, TimeUnit.SECONDS);
        Assert.assertTrue(terminated);

        List<Server> servers = getServers(lb);
        Assert.assertEquals(100, servers.size());
        Assert.assertTrue(servers.stream().allMatch(Server::isHealthy));
    }

    @Test
    public void testSelectServerSingleServer() {
        Server server = new Server("1", "localhost", 15000);
        lb.registerServer(server);
        Server selectedServer = lb.selectServer();

        Assert.assertNotNull(selectedServer);
        Assert.assertTrue(selectedServer.isHealthy());
    }

    @Test
    public void testSelectServerMultipleServersRoundRobin() {
        Server server1 = new Server("1", "localhost", 15000);
        Server server2 = new Server("2", "localhost", 15001);
        lb.registerServer(server1);
        lb.registerServer(server2);

        Assert.assertEquals("1", lb.selectServer().getId());
        Assert.assertEquals("2", lb.selectServer().getId());
        Assert.assertEquals("1", lb.selectServer().getId());
        Assert.assertEquals("2", lb.selectServer().getId());
    }

    @Test
    public void testSelectServerEmptyListThrowsException() {
        IllegalStateException e = Assert.assertThrows(IllegalStateException.class, () -> lb.selectServer());
        Assert.assertEquals("No healthy servers available", e.getMessage());
    }

    @Test
    public void testSelectServerSkipsUnhealthyServers() {
        Server server1 = new Server("1", "localhost", 15000);
        Server server2 = new Server("2", "localhost", 15001);
        server2.setHealthy(false);

        lb.registerServer(server1);
        lb.registerServer(server2);

        Assert.assertEquals("1", lb.selectServer().getId());
        Assert.assertEquals("1", lb.selectServer().getId());
    }

    @Test
    public void testSelectServerAllUnhealthyThrowsException() {
        Mockito.when(healthApiClient.health(Mockito.any())).thenReturn(false);

        Server server1 = new Server("1", "localhost", 15000);
        server1.setHealthy(false);
        Server server2 = new Server("2", "localhost", 15001);
        server2.setHealthy(false);

        lb.registerServer(server1);
        lb.registerServer(server2);

        IllegalStateException e = Assert.assertThrows(IllegalStateException.class, () -> lb.selectServer());
        Assert.assertEquals("No healthy servers available", e.getMessage());
    }

    @Test
    public void testSelectServerThreadSafety() throws InterruptedException, ExecutionException {
        Server server1 = new Server("1", "localhost", 15000);
        Server server2 = new Server("2", "localhost", 15001);

        lb.registerServer(server1);
        lb.registerServer(server2);

        ExecutorService executorService = Executors.newFixedThreadPool(10);

        List<Callable<Server>> tasks = IntStream.range(0, 100).mapToObj(i ->
                (Callable<Server>) (() -> lb.selectServer())).collect(Collectors.toList());

        List<Future<Server>> results = executorService.invokeAll(tasks);

        executorService.shutdown();
        executorService.awaitTermination(5, TimeUnit.SECONDS);

        int[] count = new int[] {0, 0};
        for (Future<Server> result : results) {
            Server server = result.get();
            Assert.assertNotNull(server);
            count[Integer.parseInt(server.getId()) - 1]++;
            Assert.assertTrue(Arrays.asList("1", "2").contains(server.getId()));
        }
        System.out.println(Arrays.toString(count));
    }

    private List<Server> getServers(LoadBalancerService loadBalancerService) throws NoSuchFieldException, IllegalAccessException {
        Field field = LoadBalancerServiceImpl.class.getDeclaredField("servers");
        field.setAccessible(true);
        ConcurrentHashMap<String, Server> map = (ConcurrentHashMap<String, Server>) field.get(loadBalancerService);
        return new ArrayList<>(map.values());
    }
}
