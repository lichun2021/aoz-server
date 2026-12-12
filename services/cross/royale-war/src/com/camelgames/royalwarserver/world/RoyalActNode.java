package com.camelgames.royalwarserver.world;

import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.bean.UserInfo;

public class RoyalActNode extends RoyalMapNode {
    private int level;
    private long infoId;
    private double hp;
    private int expireTime;
    private RoyalWarStatus status;

    public RoyalActNode(long nodeId, long warId, int battleField, int gid, int level, long infoId, double hp, int expireTime, RoyalWarStatus status) {
        super(nodeId, warId, battleField, gid);
        this.infoId = infoId;
        this.level = level;
        this.hp = hp;
        this.expireTime = expireTime;
        this.status = status;
    }

    @Override
    protected WorldRoyalEntity copyTo() {
        RoyalActNode obj = new RoyalActNode(id, warId, battleField, gid, level, infoId, hp, expireTime, status);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    public long getUserId() {
        return UserInfo.NPC_USER;
    }

    @Override
    protected void copyFrom(WorldRoyalEntity entity) {
        copy(this, (RoyalMapNode) entity);
        if (entity instanceof RoyalActNode) {
            RoyalActNode node = (RoyalActNode) entity;
            this.id = node.id;
            this.warId = node.warId;
            this.battleField = node.battleField;
            this.gid = node.gid;
            this.infoId = node.infoId;
            this.hp = node.hp;
            this.level = node.level;
            this.expireTime = node.expireTime;
            this.status = node.status;
        }
    }

    @Override
    public void onAdd() {
        if (this.isRoyalMonster()) {
            WorldRoyalMapRegionManager.getInstance(warId, battleField).addNpcActNode(status, id);
        }
    }

    @Override
    public void onDelete() {
        if (this.isRoyalMonster()) {
            WorldRoyalMapRegionManager.getInstance(warId, battleField).removeActNode(status, id);
        }
    }

    @Override
    public int getLevel() {
        return level;
    }

    public long getInfoId() {
        return infoId;
    }

    public int getExpireTime() {
        return expireTime;
    }

    public RoyalWarStatus getStatus() {
        return status;
    }

    public double getHp() {
        return hp;
    }

    public void setLeftHp(double hp2) {
        this.hp = hp2;
    }
}
