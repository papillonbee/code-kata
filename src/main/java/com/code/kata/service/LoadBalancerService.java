package com.code.kata.service;


import com.code.kata.model.Server;

/**
 * LoadBalancerService
 *
 * @author papan.yongmalwong
 * @version LoadBalancerService.java v1.0 2026-04-01
 */
public interface LoadBalancerService {

    void registerServer(Server server);

    Server selectServer();
}
