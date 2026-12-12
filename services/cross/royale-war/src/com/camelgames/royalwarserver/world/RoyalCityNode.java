package com.camelgames.royalwarserver.world;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.royalwarserver.service.RoyalBuffService;
import com.camelgames.tools.Time;

public class RoyalCityNode extends RoyalMapNode {
    long userId;
    int level;
    int maxHp;
    int curHp;

    public RoyalCityNode(long nodeId, long warId, int battleField, long userId, int level, int maxHp, int curHp) {
        super(nodeId, warId, battleField, GlobalType.mapCity.id());
        this.userId = userId;
        this.level = level;
        this.maxHp = maxHp;
        this.curHp = curHp;
    }

    public boolean isBurning() {
        return this.maxHp > this.curHp;
    }

    public void setCurHp(int curHp) {
        this.curHp = curHp;
        needSync();
    }

    public long getUserId() {
        return userId;
    }

    @Override
    protected WorldRoyalEntity copyTo() {
        RoyalCityNode obj = new RoyalCityNode(id, warId, battleField, userId, level, maxHp, curHp);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    public long getViewId() {
        return 100000000 + userId;
    }

    @Override
    protected void copyFrom(WorldRoyalEntity entity) {
        copy(this, (RoyalMapNode) entity);
        if (entity instanceof RoyalCityNode) {
            RoyalCityNode node = (RoyalCityNode) entity;
            this.userId = node.userId;
            this.warId = node.warId;
            this.battleField = node.battleField;
            this.id = node.id;
            this.level = node.level;
            this.maxHp = node.maxHp;
            this.curHp = node.curHp;
        }
    }

    public void setLevel(int level) {
        this.level = level;
        needSync();
    }

    public int getLevel() {
        return level;
    }

    @Override
    public boolean hasProtect() {
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(this.userId);
        return user.getShield() >= Time.nowLong();
    }

    @Override
    public boolean hasFog() {
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(this.userId);
        return user.getFog() >= Time.nowLong();
    }

    @Override
    public void removeProtect() {
        RoyalBuffService.instance.removeShield(userId);
    }

    public int getCurHp() {
        return curHp;
    }

    public int getLeftTime() {
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(this.userId);
        return Math.max(0, (int) ((user.getShield() - Time.nowLong()) / Time.Second));
    }

    public void setMaxHp(int maxHp) {
        this.maxHp = maxHp;
    }

    public int getMaxHp() {
        return maxHp;
    }
}
