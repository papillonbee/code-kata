package com.code.kata.model;


import java.util.Objects;

/**
 * Server
 *
 * @author papan.yongmalwong
 * @version Server.java v1.0 2026-04-01
 */
public class Server {

    private final String id;
    private final String host;
    private final int port;
    private volatile boolean healthy = true;

    public Server(String id, String host, int port) {
        this.id = Objects.requireNonNull(id);
        this.host = Objects.requireNonNull(host);
        this.port = port;
    }

    public String getId() {
        return id;
    }

    public String getHost() {
        return host;
    }

    public int getPort() {
        return port;
    }

    public boolean isHealthy() {
        return healthy;
    }

    public void setHealthy(boolean healthy) {
        this.healthy = healthy;
    }
}
