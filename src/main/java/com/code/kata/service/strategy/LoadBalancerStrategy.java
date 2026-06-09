package com.code.kata.service.strategy;


import com.code.kata.model.Server;

import java.util.List;

/**
 * LoadBalancerStrategy
 *
 * @author papan.yongmalwong
 * @version LoadBalancerStrategy.java v1.0 2026-04-01
 */
public interface LoadBalancerStrategy {

    Server select(List<Server> servers);
}
