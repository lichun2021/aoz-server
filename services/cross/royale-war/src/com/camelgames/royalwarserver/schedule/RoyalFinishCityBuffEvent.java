package com.camelgames.royalwarserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.royalwarserver.bean.RoyalWarBuff;
import com.camelgames.royalwarserver.service.RoyalBuffService;
import com.camelgames.royalwarserver.service.RoyalService;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;
import com.camelgames.royalwarserver.world.WorldRoyalUser;
import com.camelgames.royalwarserver.world.WorldRoyalUserManager;
import com.camelgames.tools.Time;

public class RoyalFinishCityBuffEvent extends RoyalScheduleEvent {

    private long warId;
    private long userId;
    private RoyalWarStatus status = RoyalWarStatus.Fight1S1;
    private int gid;
    private int level;

    public RoyalFinishCityBuffEvent(RoyalWarBuff buff) {
        super(buff.getExpireTime() - Time.nowLong());
        this.warId = buff.getWarId();
        this.userId = buff.getUserId();
        this.gid = buff.getGid();
        this.level = buff.getLevel();
        this.status = buff.getStatus();
    }

    @Override
    public void exec() {
        RoyalWarBuff buff = RoyalBuffService.instance.findBuff(warId, userId, gid, level);
        if (buff == null)
            return;
        WorldRoyalUser user = WorldRoyalUserManager.getInstance().getUserRead(userId);
        RoyalMapNodeManager man = RoyalMapNodeManager.getInstance(user.getJoinWarId(), user.getJoinBattleField());
        RoyalBuffService.instance.deleteBuff(buff, man != null);
        RoyalWar war = RoyalService.instance.findRoyalWar(warId);
        if (man != null && war.inFight() && RoyalBuffService.instance.getNeedSyncBuffList().contains(buff.getGid())) {
            RoyalMapNodeManager.getInstance(user.getJoinWarId(), user.getJoinBattleField()).syncCityNodeView(user.getJoinWarId(), user.getJoinBattleField(), this.userId);
        }
        WorldRoyalUserManager.getInstance().refreshUser(userId);
    }

    @Override
    public String getId() {
        return getEventId(warId, userId, gid);
    }

    public static String getEventId(long warId, long userId, int gid) {
        return RoyalFinishCityBuffEvent.class.getName() + "_" + warId + "_" + userId + "_" + gid;
    }
}
