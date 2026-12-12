package com.camelgames.expeditionwarserver.world;

import com.camelgames.tools.Time;

public class ExpeditionMineNode extends ExpeditionMapNode {
    int level;
    long infoId;
    long createTime;
    long expireTime;

    public ExpeditionMineNode(long nodeId, long warId, int gid, int level, long infoId, long createTime,long expireTime) {
        super(nodeId, warId, gid);
        this.level = level;
        this.gid = gid;
        this.infoId = infoId;
        this.createTime = createTime;
        this.expireTime = expireTime;
    }

    @Override
    protected WorldExpeditionEntity copyTo() {
        ExpeditionMineNode obj = new ExpeditionMineNode(id, warId, gid, level, infoId, createTime,expireTime);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldExpeditionEntity entity) {
        copy(this, (ExpeditionMapNode) entity);
        if (entity instanceof ExpeditionMineNode) {
            ExpeditionMineNode node = (ExpeditionMineNode) entity;
            this.id = node.id;
            this.warId = node.warId;
            this.gid = node.gid;
            this.level = node.level;
            this.infoId = node.infoId;
            this.createTime = node.createTime;
            this.expireTime = node.expireTime;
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

    public long getCreateTime() {
        return createTime;
    }

    public void setCreateTime(long createTime) {
        this.createTime = createTime;
    }
    
    @Override
    public int getExpireLeftTime() {
        return Math.max(0, (int) ((this.expireTime - Time.nowLong()) / Time.Second));
    }

    @Override
    public void onAdd() {
        if (this.isExpeditionMine()) {
            WorldExpeditionMapRegionManager.getInstance(this.warId).addMineNode(this.id);
        }
    }

    @Override
    public void onDelete() {
        if (this.isExpeditionMine()) {
            WorldExpeditionMapRegionManager.getInstance(this.warId).removeMineNode(this.id);
        }
    }

}
