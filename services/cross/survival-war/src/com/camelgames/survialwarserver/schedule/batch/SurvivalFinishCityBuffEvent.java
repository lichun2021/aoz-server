package com.camelgames.survialwarserver.schedule.batch;

import com.camelgames.survialwarserver.bean.SurvivalWarBuff;
import com.camelgames.survialwarserver.schedule.SurvivalScheduleEvent;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.SurvivalBuffService;
import com.camelgames.survialwarserver.world.SurvivalMapNode;
import com.camelgames.survialwarserver.world.SurvivalMapNodeManager;
import com.camelgames.survialwarserver.world.WorldSurvivalUser;
import com.camelgames.survialwarserver.world.WorldSurvivalUserManager;
import com.camelgames.tools.Time;

public class SurvivalFinishCityBuffEvent extends SurvivalScheduleEvent {

    private long warId;
    private long userId;
    private int gid;
    private int level;
    private long nodeId;
    private long id;

    public SurvivalFinishCityBuffEvent(SurvivalWarBuff buff) {
        super(buff.getExpireTime() - Time.nowLong());
        this.warId = buff.getWarId();
        this.userId = buff.getUserId();
        this.gid = buff.getGid();
        this.level = buff.getLevel();
        this.nodeId = buff.getNodeId();
        this.id = buff.getId();
    }

    @Override
    public void exec() {
        SurvivalWarBuff buff = SurvivalBuffService.instance.findBuff(id);
        if (buff == null)
            return;
        SurvivalMapNode node = SurvivalMapNodeManager.getInstance(warId).getMapNodeWrite(nodeId);
        WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
        SurvivalMapNodeManager man = SurvivalMapNodeManager.getInstance(user.getJoinWarId());
        LoggerService.debug("SurvivalFinishCityBuffEvent delete buff:{}",buff.getId());
        SurvivalBuffService.instance.deleteBuff(buff, man != null);
        node.needSync();
        node.update();
    }

    @Override
    public String getId() {
        return getEventId(warId, id);
    }

    public static String getEventId(long warId, long id) {
        return SurvivalFinishCityBuffEvent.class.getName() + "_" + id;
    }
}
