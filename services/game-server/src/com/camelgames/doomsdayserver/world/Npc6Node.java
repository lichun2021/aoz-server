package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.bean.UserInfo;

public class Npc6Node extends MapNode {

    int level;
    long infoId;
    long activityId;

    public Npc6Node(long nodeId, int gid, int level, long infoId, long activityId) {
        super(nodeId, gid);
        this.level = level;
        this.infoId = infoId;
        this.activityId = activityId;
    }

    @Override
    protected WorldEntity copyTo() {
        Npc6Node obj = new Npc6Node(id, gid, level, infoId, activityId);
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
        if (entity instanceof Npc6Node) {
            Npc6Node node = (Npc6Node) entity;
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
        WorldMapRegionManager.instance.addNpc6Node(id);
    }

    @Override
    public void onDelete() {
        WorldMapRegionManager.instance.removeNpc6Node(id);
    }

}
