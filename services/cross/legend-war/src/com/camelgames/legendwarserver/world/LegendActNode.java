package com.camelgames.legendwarserver.world;

import com.camelgames.doomsdayserver.bean.UserInfo;

public class LegendActNode extends LegendMapNode {

    private int level;
    private long infoId;
    private double hp;

    public LegendActNode(long nodeId, long warId, int gid, int level, long infoId, double hp) {
        super(nodeId, warId, gid);
        this.infoId = infoId;
        this.level = level;
        this.hp = hp;
    }

    @Override
    protected WorldLegendEntity copyTo() {
        LegendActNode obj = new LegendActNode(id, warId, gid, level, infoId, hp);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    public long getUserId() {
        return UserInfo.NPC_USER;
    }

    @Override
    protected void copyFrom(WorldLegendEntity entity) {
        copy(this, (LegendMapNode) entity);
        if (entity instanceof LegendActNode) {
            LegendActNode node = (LegendActNode) entity;
            this.id = node.id;
            this.warId = node.warId;
            this.gid = node.gid;
            this.infoId = node.infoId;
            this.level = node.level;
            this.hp = node.hp;
        }
    }

    @Override
    public void onAdd() {
        if (this.isLegendMonster()) {
            WorldLegendMapRegionManager.getInstance(warId).addNpcActNode(id);
        }
    }

    @Override
    public void onDelete() {
        if (this.isLegendMonster()) {
            WorldLegendMapRegionManager.getInstance(warId).removeActNode(id);
        }
    }

    @Override
    public int getLevel() {
        return level;
    }

    public double getHp() {
        return hp;
    }

    public void setLeftHp(double hp2) {
        this.hp = hp2;
    }

    public long getInfoId() {
        return infoId;
    }
}
