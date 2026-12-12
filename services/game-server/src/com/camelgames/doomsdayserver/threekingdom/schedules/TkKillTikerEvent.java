package com.camelgames.doomsdayserver.threekingdom.schedules;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.SystemConfigService;
import com.camelgames.doomsdayserver.service.activity.common.threekingdom.ThreeKingdomActivityManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDataManager;
import com.camelgames.doomsdayserver.threekingdom.ThreeKingdomDbToolManager;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAct;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import org.apache.commons.lang.StringUtils;

public class TkKillTikerEvent extends ScheduleEvent {

    public TkKillTikerEvent(long delay) {
        super(delay);
    }
    
    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            ScheduleEventManager.instance.submit(new TkKillTikerEvent(SystemConfigService.instance.getTkCheckSecond() == null ? Time.Hour:Time.Second*SystemConfigService.instance.getTkCheckSecond().intValue()));
            return;
        }
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        if (act == null) {
            ScheduleEventManager.instance.submit(new TkKillTikerEvent(SystemConfigService.instance.getTkCheckSecond() == null ? Time.Hour:Time.Second*SystemConfigService.instance.getTkCheckSecond().intValue()));
            return;
        }
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        if (conf == null) {
            ScheduleEventManager.instance.submit(new TkKillTikerEvent(SystemConfigService.instance.getTkCheckSecond() == null ? Time.Hour:Time.Second*SystemConfigService.instance.getTkCheckSecond().intValue()));
            return;
        }
        if (!act.inFight()) {
            ScheduleEventManager.instance.submit(new TkKillTikerEvent(SystemConfigService.instance.getTkCheckSecond() == null ? Time.Hour:Time.Second*SystemConfigService.instance.getTkCheckSecond().intValue()));
            return;
        }
        List<Long> warIds = ThreeKingdomDbToolManager.instance.findWarIdList(act.getActId(), conf.getServerMap().get(ConstantConfig.server_id), Time.startOfDay(Time.nowLong()));
        if (warIds == null || warIds.size() == 0) {
            return;
        }
        List<Map> resultMap = ThreeKingdomDbToolManager.instance.queryThreeKingdomUserKillRankList(warIds, 3);
        if (resultMap == null || resultMap.size() < 3) {
            ScheduleEventManager.instance.submit(new TkKillTikerEvent(SystemConfigService.instance.getTkCheckSecond() == null ? Time.Hour:Time.Second*SystemConfigService.instance.getTkCheckSecond().intValue()));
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
        ticker.type = TickerNoticeType.TkWarKill.id();
        ticker.value1 = StringUtils.join(lst, ",");
        ThreeKingdomDataManager.instance.setKillRank(act.getActId(), act.getActStatus().id(), StringUtils.join(lst, ","));
        
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            CommonResponse.addUpdateView(userId, ticker);
        }

        ScheduleEventManager.instance.submit(new TkKillTikerEvent(SystemConfigService.instance.getTkCheckSecond() == null ? Time.Hour:Time.Second*SystemConfigService.instance.getTkCheckSecond().intValue()));
    }

    
    
    @Override
    public void onFailed(Throwable e) {
        ScheduleEventManager.instance.submit(new TkKillTikerEvent(SystemConfigService.instance.getTkCheckSecond() == null ? Time.Hour:Time.Second*SystemConfigService.instance.getTkCheckSecond().intValue()));
    }
}
