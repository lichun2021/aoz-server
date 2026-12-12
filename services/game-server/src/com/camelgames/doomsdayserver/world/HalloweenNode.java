package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;

public class HalloweenNode extends MapNode {
    int level;
    long infoId;
    long activityId;

    public HalloweenNode(long nodeId, int gid, int level, long infoId, long activityId) {
        super(nodeId, GlobalType.mapVisitNPC.id());
        this.level = level;
        this.infoId = infoId;
        this.activityId = activityId;
    }

    @Override
    protected WorldEntity copyTo() {
        HalloweenNode obj = new HalloweenNode(id, gid, level, infoId, activityId);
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
        if (entity instanceof HalloweenNode) {
            HalloweenNode node = (HalloweenNode) entity;
            this.level = node.level;
            this.infoId = node.infoId;
            this.activityId = node.activityId;
        }
    }

    public int getLevel() {
        return level;
    }

    public long getInfoId() {
        return infoId;
    }

    public long getActivityId() {
        return activityId;
    }

    @Override
    public void onAdd() {
        WorldMapRegionManager.instance.addHalloweenNode(id);
    }

    @Override
    public void onDelete() {
        WorldMapRegionManager.instance.removeHalloweenNode(id);
    }

}
