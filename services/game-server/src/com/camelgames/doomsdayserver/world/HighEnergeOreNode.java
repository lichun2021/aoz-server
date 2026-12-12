package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.bean.UserInfo;

public class HighEnergeOreNode extends MapNode {
    long infoId;

    public HighEnergeOreNode(long nodeId, int gid, long infoId) {
        super(nodeId, gid);
        this.gid = gid;
        this.infoId = infoId;
    }

    @Override
    protected WorldEntity copyTo() {
        HighEnergeOreNode obj = new HighEnergeOreNode(id, gid, infoId);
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
        if (entity instanceof HighEnergeOreNode) {
            HighEnergeOreNode node = (HighEnergeOreNode) entity;
            this.infoId = node.infoId;
        }
    }

    public long getInfoId() {
        return infoId;
    }

    @Override
    public void onAdd() {
        WorldMapRegionManager.instance.addHighEnergeOreNode(id);
    }

    @Override
    public void onDelete() {
        WorldMapRegionManager.instance.removeHighEnergeOreNode(id);
    }

}
