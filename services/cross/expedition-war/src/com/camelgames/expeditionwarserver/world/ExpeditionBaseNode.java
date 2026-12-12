package com.camelgames.expeditionwarserver.world;

import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ExpeditionBuffConf;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWBuff;
import com.camelgames.tools.Time;

public class ExpeditionBaseNode extends ExpeditionMapNode {
    int level;
    long infoId;
    int buff1;
    int buff2;
    int buff3;

    public ExpeditionBaseNode(long nodeId, long warId, int gid, int level, long infoId, int buff1, int buff2, int buff3) {
        super(nodeId, warId, gid);
        this.level = level;
        this.gid = gid;
        this.infoId = infoId;
        this.buff1 = buff1;
        this.buff2 = buff2;
        this.buff3 = buff3;
    }

    @Override
    protected WorldExpeditionEntity copyTo() {
        ExpeditionBaseNode obj = new ExpeditionBaseNode(id, warId, gid, level, infoId, buff1, buff2, buff3);
        obj.copyFrom(this);
        return obj;
    }

    @Override
    protected void copyFrom(WorldExpeditionEntity entity) {
        copy(this, (ExpeditionMapNode) entity);
        if (entity instanceof ExpeditionBaseNode) {
            ExpeditionBaseNode node = (ExpeditionBaseNode) entity;
            this.id = node.id;
            this.warId = node.warId;
            this.gid = node.gid;
            this.level = node.level;
            this.infoId = node.infoId;
            this.buff1 = node.buff1;
            this.buff2 = node.buff2;
            this.buff3 = node.buff3;
        }
    }

    public int getLevel() {
        return level;
    }

    public long getInfoId() {
        return infoId;
    }

    public int getBuff1() {
        return buff1;
    }

    public void setBuff1(int buff1) {
        this.buff1 = buff1;
    }

    public int getBuff2() {
        return buff2;
    }

    public void setBuff2(int buff2) {
        this.buff2 = buff2;
    }

    public int getBuff3() {
        return buff3;
    }

    public void setBuff3(int buff3) {
        this.buff3 = buff3;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setInfoId(long infoId) {
        this.infoId = infoId;
    }

    @Override
    public void onAdd() {
        if (this.isExpeditionBaseTower() || this.isExpeditionBuffTower() || this.isExpeditionWatchTower()) {
            WorldExpeditionMapRegionManager.getInstance(this.warId).addBaseTowerNode(this.id);
        }
    }

    @Override
    public void onDelete() {
        if (this.isExpeditionBaseTower() || this.isExpeditionBuffTower() || this.isExpeditionWatchTower()) {
            WorldExpeditionMapRegionManager.getInstance(this.warId).removeBaseTowerNode(this.id);
        }
    }

    @Override
    public boolean hasProtect() {
        long protectTime = ExpeditionProtectManager.getNodeProtectTime(gid);
        WorldExpeditionWar currentWar = WorldExpeditionWarManager.getInstance().getWarRead(this.warId);
        if (currentWar != null) {
            long now = Time.nowLong();
            if (currentWar.getWarStatus() == ExpeditionWarStatus.Fight1) {
                return currentWar.getFight1() <= now && now <= currentWar.getFight1() + protectTime;
            }
            if (currentWar.getWarStatus() == ExpeditionWarStatus.Fight2) {
                return currentWar.getFight2() <= now && now <= currentWar.getFight2() + protectTime;
            }
            if (currentWar.getWarStatus() == ExpeditionWarStatus.Fight3) {
                return currentWar.getFight3() <= now && now <= currentWar.getFight3() + protectTime;
            }
        }
        return false;
    }

    @Override
    public ViewEWBuff getNodeBuffs(ExpeditionWarStatus warStatus) {
        int buffGid = 0;
        switch (warStatus) {
        case Fight1:
            buffGid = buff1;
            break;
        case Fight2:
            buffGid = buff2;
            break;
        case Fight3:
            buffGid = buff3;
            break;
        }
        ExpeditionBuffConf conf = ConfigManager.getInstance().getExpeditionBuffConfMap().get(buffGid);
        return conf == null ? null : conf.toView();
    }

    public int getExpireLeftTime() {
        long protectTime = ExpeditionProtectManager.getNodeProtectTime(gid);
        long now = Time.nowLong();
        WorldExpeditionWar currentWar = WorldExpeditionWarManager.getInstance().getWarRead(this.warId);
        if (currentWar != null) {
            if (currentWar.getWarStatus() == ExpeditionWarStatus.Fight1) {
                if (now <= currentWar.getFight1() + protectTime) {
                    return (int) ((currentWar.getFight1() + protectTime - now) / Time.Second);
                }
            } else if (currentWar.getWarStatus() == ExpeditionWarStatus.Fight2) {
                if (now <= currentWar.getFight2() + protectTime) {
                    return (int) ((currentWar.getFight2() + protectTime - now) / Time.Second);
                }
            } else if (currentWar.getWarStatus() == ExpeditionWarStatus.Fight3) {
                if (now <= currentWar.getFight3() + protectTime) {
                    return (int) ((currentWar.getFight3() + protectTime - now) / Time.Second);
                }
            }
        }
        return 0;
    }

}
