package com.camelgames.legendwarserver.schedule;

import com.camelgames.legendwarserver.bean.LegendWarBuff;
import com.camelgames.legendwarserver.service.LegendBuffService;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.WorldLegendUser;
import com.camelgames.legendwarserver.world.WorldLegendUserManager;
import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.tools.Time;

public class LegendFinishCityBuffEvent extends LegendScheduleEvent {

    private long warId;
    private long userId;
    private int gid;
    private int level;
    private LegendWarStatus status;

    public LegendFinishCityBuffEvent(LegendWarBuff buff) {
        super(buff.getExpireTime() - Time.nowLong());
        this.warId = buff.getWarId();
        this.userId = buff.getUserId();
        this.gid = buff.getGid();
        this.level = buff.getLevel();
        this.status = buff.getStatus();
    }

    @Override
    public void exec() {
        LegendWarBuff buff = LegendBuffService.instance.findBuff(warId, status, userId, gid, level);
        if (buff == null)
            return;
        WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);
        LegendMapNodeManager man = LegendMapNodeManager.getInstance(user.getJoinWarId());
        LegendBuffService.instance.deleteBuff(buff, man != null);
        LegendWar war = LegendService.instance.findLegendWar(warId);
        if (war.inFight() && LegendBuffService.instance.getBubbleBuffGidList().contains(buff.getGid())) {
            LegendMapNodeManager.getInstance(this.warId).syncCityNodeView(this.userId);
        }
        WorldLegendUserManager.getInstance().refreshUser(userId);
    }

    @Override
    public String getId() {
        return super.getId() + "_" + this.warId + "_" + this.status.id() + "_" + this.userId + "_" + this.gid + "_" + this.level;
    }

}
