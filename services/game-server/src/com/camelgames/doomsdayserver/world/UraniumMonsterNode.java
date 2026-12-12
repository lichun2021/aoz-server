package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.bean.UserInfo;

public class UraniumMonsterNode extends MapNode {

    public UraniumMonsterNode(long nodeId, int gid) {
        super(nodeId, gid);
        this.gid = gid;
    }

    @Override
    protected WorldEntity copyTo() {
        UraniumMonsterNode obj = new UraniumMonsterNode(id, gid);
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
    }
}
