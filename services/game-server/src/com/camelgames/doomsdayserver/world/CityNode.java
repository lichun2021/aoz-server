package com.camelgames.doomsdayserver.world;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;

public class CityNode extends MapNode {
    long userId;
    boolean burning;
    int level;
    boolean fog;
    boolean protect;

    public CityNode(long nodeId, long userId, int level, boolean fog, boolean protect) {
        super(nodeId, GlobalType.mapCity.id());
        this.userId = userId;
        this.level = level;
        this.fog = fog;
        this.protect = protect;
    }

    public boolean isBurning() {
        return burning;
    }

    public void setBurning(boolean burning) {
        this.burning = burning;
        needSync();
    }

    public long getUserId() {
        return userId;
    }

    @Override
    protected WorldEntity copyTo() {
        CityNode obj = new CityNode(id, userId, level, fog, protect);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    public long getViewId() {
        return 100000000 + userId;
    }

    @Override
    protected void copyFrom(WorldEntity entity) {
        copy(this, (MapNode) entity);
        if (entity instanceof CityNode) {
            CityNode node = (CityNode) entity;
            this.userId = node.userId;
            this.burning = node.burning;
            this.fog = node.fog;
            this.protect = node.protect;
            this.level = node.level;
        }
    }

    public void setLevel(int level) {
        this.level = level;
        needSync();
    }

    public int getLevel() {
        return level;
    }

    public void setFog(boolean fog) {
        this.fog = fog;
    }

    public void setProtect(boolean shield) {
        this.protect = shield;
    }

    @Override
    public boolean hasProtect() {
        return this.protect;
    }

    @Override
    public boolean hasFog() {
        return this.fog;
    }

    @Override
    public void removeProtect() {
        UserInfo user = AccountService.instance.getUserInfo(this.userId);
        CityBuffService.instance.removeProtect(this.userId);
        MapNodeManager.getInstance().syncCityNodeView(user);
    }

}
