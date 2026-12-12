package com.camelgames.robot.util;

import com.camelgames.GameEnum;

public enum ServerUrl implements GameEnum {
    SSO(-1, "39.98.196.51", "10801", "api2"),
    LOCAL_SSO(-11, "192.160.29.42", "10801", "api2"),
    ;

    private int id;
    private String ip;
    private String port;
    private String rest;

    ServerUrl(int id, String ip, String port, String rest) {
        this.id = id;
        this.ip = ip;
        this.port = port;
        this.rest = rest;
    }

    @Override
    public int id() {
        return id;
    }

    public static String getUrlPrefix(ServerUrl server) {
        return "http://" + server.ip + ":" + server.port + "/" + server.rest + "/";
    }
}
