package com.camelgames.legendwarserver.world;

import com.camelgames.doomsdayserver.bean.UserInfo;

public class LegendNpc1Node extends LegendMapNode {
    int level;
    long infoId;

    public LegendNpc1Node(long nodeId, long warId, int gid, int level, long infoId) {
        super(nodeId, warId, gid);
        this.level = level;
        this.gid = gid;
        this.infoId = infoId;
    }

    @Override
    protected WorldLegendEntity copyTo() {
        LegendNpc1Node obj = new LegendNpc1Node(id, warId, gid, level, infoId);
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
        if (entity instanceof LegendNpc1Node) {
            LegendNpc1Node node = (LegendNpc1Node) entity;
            this.id = node.id;
            this.warId = node.warId;
            this.gid = node.gid;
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
        if (this.isNpc1()) {
            WorldLegendMapRegionManager.getInstance(this.warId).addNpc1Node(this.id);
        }
    }

    @Override
    public void onDelete() {
        if (this.isNpc1()) {
            WorldLegendMapRegionManager.getInstance(this.warId).removeNpc1Node(this.id);
        }
    }

}
