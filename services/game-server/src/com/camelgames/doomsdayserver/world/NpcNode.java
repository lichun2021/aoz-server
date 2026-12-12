package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.bean.UserInfo;

public class NpcNode extends MapNode {
    int level;
    long infoId;

    public NpcNode(long nodeId, int gid, int level, long infoId) {
        super(nodeId, gid);
        this.level = level;
        this.gid = gid;
        this.infoId = infoId;
    }

    @Override
    protected WorldEntity copyTo() {
        NpcNode obj = new NpcNode(id, gid, level, infoId);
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
        if (entity instanceof NpcNode) {
            NpcNode node = (NpcNode) entity;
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
            WorldMapRegionManager.instance.addMonsterNode(id);
            WorldMapRegionManager.instance.addNodeInfo(this.gid, this.id, this.level);
        }
        if (this.isNpc4()) {
            WorldMapRegionManager.instance.addRelicNode(id);
        }
    }

    @Override
    public void onDelete() {
        if (this.isNpc1()) {
            WorldMapRegionManager.instance.removeMonsterNode(id);
            WorldMapRegionManager.instance.removeNodeInfo(this.gid, this.id);
        }
        if (this.isNpc4()) {
            WorldMapRegionManager.instance.removeRelicNode(id);
        }
    }

}
