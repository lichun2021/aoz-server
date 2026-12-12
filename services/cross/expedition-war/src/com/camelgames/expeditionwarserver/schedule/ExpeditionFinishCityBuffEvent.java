package com.camelgames.expeditionwarserver.schedule;

import com.camelgames.expeditionwarserver.bean.ExpeditionWarBuff;
import com.camelgames.expeditionwarserver.service.ExpeditionBuffService;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.tools.Time;

public class ExpeditionFinishCityBuffEvent extends ExpeditionScheduleEvent {

    private long warId;
    private long userId;
    private int gid;
    private int level;
    private ExpeditionWarStatus status;

    public ExpeditionFinishCityBuffEvent(ExpeditionWarBuff buff) {
        super(buff.getExpireTime() - Time.nowLong());
        this.warId = buff.getWarId();
        this.userId = buff.getUserId();
        this.gid = buff.getGid();
        this.level = buff.getLevel();
        this.status = buff.getStatus();
    }

    @Override
    public void exec() {
        ExpeditionWarBuff buff = ExpeditionBuffService.instance.findBuff(warId, status, userId, gid, level);
        if (buff == null)
            return;
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        ExpeditionMapNodeManager man = ExpeditionMapNodeManager.getInstance(user.getJoinWarId());
        ExpeditionBuffService.instance.deleteBuff(buff, man != null);
        ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(warId);
        if (war.inFight() && ExpeditionBuffService.instance.getBubbleBuffGids().contains(buff.getGid())) {
            ExpeditionMapNodeManager.getInstance(this.warId).syncCityNodeView(this.userId);
        }
        WorldExpeditionUserManager.getInstance().refreshUser(userId);
    }

    @Override
    public String getId() {
        return super.getId() + "_" + this.warId + "_" + this.status.id() + "_" + this.userId + "_" + this.gid + "_" + this.level;
    }

}
