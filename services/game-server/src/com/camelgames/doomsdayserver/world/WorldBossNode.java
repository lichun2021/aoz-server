package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.bean.UserInfo;

public class WorldBossNode extends MapNode {
    int level;

    public WorldBossNode(long nodeId, int gid, int level) {
        super(nodeId, gid);
        this.level = level;
        this.gid = gid;
    }

    @Override
    protected WorldEntity copyTo() {
        WorldBossNode obj = new WorldBossNode(id, gid, level);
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
        if (entity instanceof WorldBossNode) {
            WorldBossNode node = (WorldBossNode) entity;
            this.level = node.level;
        }
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

}
