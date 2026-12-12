package com.camelgames.doomsdayserver.world;

import java.util.concurrent.locks.ReentrantLock;

public class PortalLine extends WorldEntity {
    long allianceId;
    long from;
    long to;

    public PortalLine(long allianceId, long fromNodeId, long toNodeId) {
        this.id = this.allianceId = allianceId;
        this.from = fromNodeId;
        this.to = toNodeId;
    }

    @Override
    protected WorldEntity copyTo() {
        PortalLine obj = new PortalLine(allianceId, from, to);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        PortalLine troop = (PortalLine) entity;
        this.from = troop.from;
        this.id = troop.id;
        this.to = troop.to;
        this.allianceId = troop.allianceId;
    }

    public long getFrom() {
        return from;
    }

    public long getTo() {
        return to;
    }

    public long getAllianceId() {
        return allianceId;
    }

    @Override
    protected ReentrantLock getLock() {
        return null;
    }

    @Override
    public void update() {
        super.update();
    }

    @Override
    public void delete() {
        super.delete();
    }

}
