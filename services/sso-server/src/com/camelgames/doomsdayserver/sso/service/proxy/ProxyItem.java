package com.camelgames.doomsdayserver.sso.service.proxy;

import org.apache.mina.core.session.IoSession;
import org.apache.mina.transport.socket.nio.NioSocketConnector;

public class ProxyItem {
    String ip;
    int port;
    boolean tcpProxyOk = false;
    NioSocketConnector proxyConnector;
    IoSession proxyIoSession;

    public ProxyItem() {

    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public int getPort() {
        return port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public boolean isTcpProxyOk() {
        return tcpProxyOk;
    }

    public void setTcpProxyOk(boolean tcpProxyOk) {
        this.tcpProxyOk = tcpProxyOk;
    }

    public NioSocketConnector getProxyConnector() {
        return proxyConnector;
    }

    public void setProxyConnector(NioSocketConnector proxyConnector) {
        this.proxyConnector = proxyConnector;
    }

    public IoSession getProxyIoSession() {
        return proxyIoSession;
    }

    public void setProxyIoSession(IoSession proxyIoSession) {
        this.proxyIoSession = proxyIoSession;
    }

    public String getUrl() {
        return ip + ":" + port;
    }

    @Override
    public String toString() {
        return getUrl();
    }

}
