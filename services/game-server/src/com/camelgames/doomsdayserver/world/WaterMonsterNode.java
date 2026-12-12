package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.bean.UserInfo;

public class WaterMonsterNode extends MapNode {
    private int level;
    private long infoId;
    private double hp;
    private long activityId;

    public WaterMonsterNode(long nodeId, int gid, int level, long infoId, double hp, long activityId) {
        super(nodeId, gid);
        this.infoId = infoId;
        this.level = level;
        this.hp = hp;
        this.activityId = activityId;
    }

    @Override
    protected WorldEntity copyTo() {
        WaterMonsterNode obj = new WaterMonsterNode(id, gid, level, infoId, hp, activityId);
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
        if (entity instanceof WaterMonsterNode) {
            WaterMonsterNode node = (WaterMonsterNode) entity;
            this.gid = node.gid;
            this.infoId = node.infoId;
            this.level = node.level;
            this.hp = node.hp;
            this.activityId = node.activityId;
        }
    }

    @Override
    public void onAdd() {
        if (this.isNpc5()) {
            WorldMapRegionManager.instance.addWaterMonsterNode(id);
        }
    }

    @Override
    public void onDelete() {
        if (this.isNpc5()) {
            WorldMapRegionManager.instance.removeWaterMonsterNode(id);
        }
    }

    @Override
    public int getLevel() {
        return level;
    }

    public int getGid() {
        return gid;
    }

    public long getInfoId() {
        return infoId;
    }

    public double getHp() {
        return hp;
    }

    public WaterMonsterNode setGid(int gid) {
        this.gid = gid;
        return this;
    }

    public WaterMonsterNode setLevel(int level) {
        this.level = level;
        return this;
    }

    public WaterMonsterNode setInfoId(long infoId) {
        this.infoId = infoId;
        return this;
    }

    public WaterMonsterNode setHp(double hp) {
        this.hp = hp;
        return this;
    }

    public long getActivityId() {
        return activityId;
    }

    public WaterMonsterNode setActivityId(long activityId) {
        this.activityId = activityId;
        return this;
    }

}
