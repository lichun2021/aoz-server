package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.bean.UserInfo;

public class ActivityNPCNode extends MapNode {
    private int level;
    private int fightCount;
    private long infoId;
    private double hp;

    public ActivityNPCNode(long nodeId, int gid, int level, long infoId, double hp) {
        super(nodeId, gid);
        this.infoId = infoId;
        this.level = level;
        this.hp = hp;
    }

    @Override
    protected WorldEntity copyTo() {
        ActivityNPCNode obj = new ActivityNPCNode(id, gid, level, infoId, hp);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    public long getUserId() {
        return UserInfo.NPC_USER;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        copy(this, (MapNode) entity);
        if (entity instanceof ActivityNPCNode) {
            ActivityNPCNode node = (ActivityNPCNode) entity;
            this.infoId = node.infoId;
            this.level = node.level;
            this.hp = node.hp;
        }
    }

    @Override
    public void onAdd() {
        if (this.isActivityNpc()) {
            WorldMapRegionManager.instance.addActMonsterNode(id);
        }
    }

    @Override
    public void onDelete() {
        if (this.isActivityNpc()) {
            WorldMapRegionManager.instance.removeActMonsterNode(id);
        }
    }

    @Override
    public int getLevel() {
        return level;
    }

    public double getHp() {
        return hp;
    }

    public int getFightCount() {
        return fightCount;
    }

    public void setLeftHp(double hp2) {
        this.hp = hp2;
    }

    public long getInfoId() {
        return infoId;
    }
}
