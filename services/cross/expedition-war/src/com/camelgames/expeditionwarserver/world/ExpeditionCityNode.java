package com.camelgames.expeditionwarserver.world;

import com.camelgames.expeditionwarserver.service.ExpeditionBuffService;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.tools.Time;

public class ExpeditionCityNode extends ExpeditionMapNode {
    long userId;
    int level;
    int maxHp;
    int curHp;
    long shield;
    long fog;

    public ExpeditionCityNode(long nodeId, long warId, long userId, int level, int maxHp, int curHp, long fog, long shield) {
        super(nodeId, warId, GlobalType.mapCity.id());
        this.userId = userId;
        this.level = level;
        this.maxHp = maxHp;
        this.curHp = curHp;
        this.shield = shield;
        this.fog = fog;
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
    protected WorldExpeditionEntity copyTo() {
        ExpeditionCityNode obj = new ExpeditionCityNode(id, warId, userId, level, maxHp, curHp, fog, shield);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    public long getViewId() {
        return 100000000 + userId;
    }

    @Override
    protected void copyFrom(WorldExpeditionEntity entity) {
        copy(this, (ExpeditionMapNode) entity);
        if (entity instanceof ExpeditionCityNode) {
            ExpeditionCityNode node = (ExpeditionCityNode) entity;
            this.userId = node.userId;
            this.warId = node.warId;
            this.id = node.id;
            this.level = node.level;
            this.maxHp = node.maxHp;
            this.curHp = node.curHp;
            this.shield = node.shield;
            this.fog = node.fog;
        }
    }

    public void setLevel(int level) {
        this.level = level;
        needSync();
    }

    public int getLevel() {
        return level;
    }

    public void setFog(long fog) {
        this.fog = fog;
    }

    public void setProtect(long shield) {
        this.shield = shield;
    }

    @Override
    public boolean hasProtect() {
        return this.shield >= Time.nowLong();
    }

    @Override
    public boolean hasFog() {
        return this.fog >= Time.nowLong();
    }

    @Override
    public void removeProtect() {
        ExpeditionBuffService.instance.removeShield(userId);
    }

    public int getCurHp() {
        return curHp;
    }

    public int getExpireLeftTime() {
        return Math.max(0, (int) ((this.shield - Time.nowLong()) / Time.Second));
    }

    public void setMaxHp(int maxHp) {
        this.maxHp = maxHp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public long getShield() {
        return shield;
    }

    public long getFog() {
        return fog;
    }

}
