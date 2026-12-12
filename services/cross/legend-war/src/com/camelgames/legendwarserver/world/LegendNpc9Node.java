package com.camelgames.legendwarserver.world;

import com.camelgames.tools.Time;

public class LegendNpc9Node extends LegendMapNode {
    int level;
    long infoId;
    long shield;

    public LegendNpc9Node(long nodeId, long warId, int gid, int level, long infoId, long shield) {
        super(nodeId, warId, gid);
        this.level = level;
        this.gid = gid;
        this.infoId = infoId;
        this.shield = shield;
    }

    @Override
    protected WorldLegendEntity copyTo() {
        LegendNpc9Node obj = new LegendNpc9Node(id, warId, gid, level, infoId, shield);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldLegendEntity entity) {
        copy(this, (LegendMapNode) entity);
        if (entity instanceof LegendNpc9Node) {
            LegendNpc9Node node = (LegendNpc9Node) entity;
            this.id = node.id;
            this.warId = node.warId;
            this.gid = node.gid;
            this.level = node.level;
            this.infoId = node.infoId;
            this.shield = node.shield;
        }
    }

    public int getLevel() {
        return level;
    }

    public long getInfoId() {
        return infoId;
    }

    @Override
    public void onAdd() {
        if (this.isNpc9()) {
            WorldLegendMapRegionManager.getInstance(this.warId).addNpc9Node(this.id);
        }
    }

    @Override
    public void onDelete() {
        if (this.isNpc9()) {
            WorldLegendMapRegionManager.getInstance(this.warId).removeNpc9Node(this.id);
        }
    }

    @Override
    public boolean hasProtect() {
        return this.shield > Time.nowLong();
    }

    public long getShield() {
        return shield;
    }

    public int getLeftTime() {
        return Math.max(0, (int) ((this.shield - Time.nowLong()) / Time.Second));
    }

    public void setShield(long shield) {
        this.shield = shield;
    }

}
