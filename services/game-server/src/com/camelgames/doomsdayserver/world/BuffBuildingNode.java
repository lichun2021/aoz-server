package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.bean.UserInfo;

public class BuffBuildingNode extends MapNode {
    int level;
    long infoId;

    public BuffBuildingNode(long nodeId, int gid, int level, long infoId) {
        super(nodeId, gid);
        this.level = level;
        this.gid = gid;
        this.infoId = infoId;
    }

    @Override
    protected WorldEntity copyTo() {
        BuffBuildingNode obj = new BuffBuildingNode(id, gid, level, infoId);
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
        if (entity instanceof BuffBuildingNode) {
            BuffBuildingNode node = (BuffBuildingNode) entity;
            this.level = node.level;
            this.infoId = node.infoId;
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
        WorldMapRegionManager.instance.addBuffBuildingNode(id);
    }

    @Override
    public void onDelete() {
        WorldMapRegionManager.instance.removeBuffBuildingNode(id);
    }

}
