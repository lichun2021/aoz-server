package com.camelgames.doomsdayserver.sso.bean;

import java.util.concurrent.Future;

public class HostInfo {
    final int DEFAULT_LIFE = 2; // 默认连续2次失效才把ServerInfo设置为出错

    String id;
    String ip;
    String internalIp;
    int tcpPort;
    int httpPort;
    int life = 0;
    Future checkTask;

    public HostInfo() {
    }

    public boolean canNextCheck() {
        if (checkTask == null) {
            return true;
        }
        if (checkTask.isCancelled() || checkTask.isDone()) {
            checkTask = null;
            return true;
        }
        return false;
    }

    public void setCheckTask(Future f) {
        this.checkTask = f;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getInternalUrl() {
        return internalIp + ":" + httpPort;
    }

    public String getServerUrl() {
        return ip + ":" + tcpPort;
    }

    public String getTaiqiPaymentUrl() {
        return "SI-http://" + ip + ":" + httpPort + "/taiqi_pay";
    }

    public String getServerHttpUrl() {
        return "http://" + ip + ":" + httpPort + "/api2";
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public String getInternalIp() {
        return internalIp;
    }

    public void setInternalIp(String internalIp) {
        this.internalIp = internalIp;
    }

    public int getTcpPort() {
        return tcpPort;
    }

    public void setTcpPort(int tcpPort) {
        this.tcpPort = tcpPort;
    }

    public int getHttpPort() {
        return httpPort;
    }

    public void setHttpPort(int httpPort) {
        this.httpPort = httpPort;
    }

    public boolean isValid() {
        return life > 0;
    }

    public int getLife() {
        return life;
    }

    public void setLife(int life) {
        this.life = life;
    }

    public void decLife() {
        if (life > 0) {
            life--;
        }
    }

    public void restoreLife() {
        life = DEFAULT_LIFE;
    }

}
