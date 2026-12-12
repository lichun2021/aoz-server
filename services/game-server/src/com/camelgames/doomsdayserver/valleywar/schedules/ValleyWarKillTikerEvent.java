package com.camelgames.doomsdayserver.valleywar.schedules;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.common.ValleyWarActivityManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDataManager;
import com.camelgames.doomsdayserver.valleywar.ValleyWarDbToolManager;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class ValleyWarKillTikerEvent extends ScheduleEvent {

    public ValleyWarKillTikerEvent(long delay) {
        super(delay);
    }
    
    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            ScheduleEventManager.instance.submit(new ValleyWarKillTikerEvent(Time.Hour));
            return;
        }
        ValleyAct act = ValleyWarDataManager.instance.getCurAct();
        if (act == null) {
            ScheduleEventManager.instance.submit(new ValleyWarKillTikerEvent(Time.Hour));
            return;
        }
        ValleyWarActivityConf conf = ValleyWarActivityManager.instance.getActById(act.getActId());
        if (conf == null) {
            ScheduleEventManager.instance.submit(new ValleyWarKillTikerEvent(Time.Hour));
            return;
        }
        if (!act.inFight()) {
            ScheduleEventManager.instance.submit(new ValleyWarKillTikerEvent(Time.Hour));
            return;
        }
        List<Long> warIds = ValleyWarDbToolManager.instance.findWarIdList(act.getActId(), conf.getServerMap().get(ConstantConfig.server_id), Time.startOfDay(Time.nowLong()));
        if (warIds == null || warIds.size() == 0) {
            return;
        }
        List<Map> resultMap = ValleyWarDbToolManager.instance.queryValleyUserKillRankList(warIds, 3, conf.getServerMap().get(ConstantConfig.server_id));
        if (resultMap == null || resultMap.size() < 3) {
            ScheduleEventManager.instance.submit(new ValleyWarKillTikerEvent(Time.Hour));
            return;
        }
        List<String> lst = Lists.newArrayList();
        for (int i = 0; i < resultMap.size(); i++) {
            Map resultItem = resultMap.get(i);
            lst.add(String.valueOf((Number) resultItem.get("sid")));
            lst.add((String) resultItem.get("aname"));
            lst.add((String) resultItem.get("uname"));
        }
        ViewTicker ticker = new ViewTicker();
        ticker.type = TickerNoticeType.ValleyWarSkill.id();
        ticker.value1 = StringUtils.join(lst, ",");
        ValleyWarDataManager.instance.setKillRank(act.getActId(), act.getActStatus().id(), StringUtils.join(lst, ","));
        
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            CommonResponse.addUpdateView(userId, ticker);
        }

        ScheduleEventManager.instance.submit(new ValleyWarKillTikerEvent(Time.Hour));
    }

    
    
    @Override
    public void onFailed(Throwable e) {
        ScheduleEventManager.instance.submit(new ValleyWarKillTikerEvent(Time.Hour));
    }
}
