package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.bean.UserInfo;

public class PveChapterNode extends MapNode {

    private int level;
    private long infoId;

    public PveChapterNode(long nodeId, int gid, int level, long infoId) {
        super(nodeId, gid);
        this.level = level;
        this.infoId = infoId;
    }

    @Override
    protected WorldEntity copyTo() {
        PveChapterNode obj = new PveChapterNode(id, gid, level, infoId);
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
        if (entity instanceof PveChapterNode) {
            PveChapterNode node = (PveChapterNode) entity;
            this.gid = node.gid;
            this.level = node.level;
            this.infoId = node.infoId;
        }
    }

    @Override
    protected void onAdd() {
        if (this.isPveChapterNode()) {
            WorldMapRegionManager.instance.addPveChapterNode(id);
        }
    }

    @Override
    protected void onDelete() {
        if (this.isPveChapterNode()) {
            WorldMapRegionManager.instance.removePveChapterNode(id);
        }
    }

    public int getLevel() {
        return level;
    }

    public long getInfoId() {
        return infoId;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setInfoId(long infoId) {
        this.infoId = infoId;
    }

}
