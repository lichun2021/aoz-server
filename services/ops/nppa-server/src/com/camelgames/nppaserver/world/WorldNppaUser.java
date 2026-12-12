package com.camelgames.nppaserver.world;

import java.util.concurrent.locks.ReentrantLock;

public class WorldNppaUser extends WorldNppaEntity {

    private String name = "";
    private String number = "";
    private String pi = "";
    private int piStatus;
    private int piTime;
    private int serverId;

    @Override
    protected void copyFrom(WorldNppaEntity entity) {
        WorldNppaUser obj = (WorldNppaUser) entity;
        this.id = obj.id;
        this.warId = obj.warId;
        this.name = obj.name;
        this.number = obj.number;
        this.pi = obj.pi;
        this.piStatus = obj.piStatus;
        this.piTime = obj.piTime;
        this.serverId = obj.serverId;
    }

    public WorldNppaUser(long userId) {
        this.id = userId;
        this.warId = WorldNppaEntity.NoWar;
    }

    @Override
    protected WorldNppaEntity copyTo() {
        WorldNppaUser obj = new WorldNppaUser(this.id);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public String getPi() {
        return pi;
    }

    public void setPi(String pi) {
        this.pi = pi;
    }

    public int getPiStatus() {
        return piStatus;
    }

    public void setPiStatus(int piStatus) {
        this.piStatus = piStatus;
    }

    public int getServerId() {
        return serverId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public int getPiTime() {
        return piTime;
    }

    public void setPiTime(int piTime) {
        this.piTime = piTime;
    }

}
