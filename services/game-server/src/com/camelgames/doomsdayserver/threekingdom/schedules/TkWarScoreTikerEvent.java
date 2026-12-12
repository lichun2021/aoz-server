package com.camelgames.doomsdayserver.threekingdom.schedules;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.ThreeKingdomStatus;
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

public class TkWarScoreTikerEvent extends ScheduleEvent {


    public TkWarScoreTikerEvent(long delay) {
        super(delay);
    }
    
    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            ScheduleEventManager.instance.submit(new TkWarScoreTikerEvent(SystemConfigService.instance.getTkCheckSecond() == null ? Time.Hour:Time.Second*SystemConfigService.instance.getTkCheckSecond().intValue()));
            return;
        }
        ThreeKingdomAct act = ThreeKingdomDataManager.instance.getCurAct();
        if (act == null) {
            ScheduleEventManager.instance.submit(new TkWarScoreTikerEvent(SystemConfigService.instance.getTkCheckSecond() == null ? Time.Hour:Time.Second*SystemConfigService.instance.getTkCheckSecond().intValue()));
            return;
        }
        ThreeKingdomActivityConf conf = ThreeKingdomActivityManager.instance.getActById(act.getActId());
        if (conf == null) {
            ScheduleEventManager.instance.submit(new TkWarScoreTikerEvent(SystemConfigService.instance.getTkCheckSecond() == null ? Time.Hour:Time.Second*SystemConfigService.instance.getTkCheckSecond().intValue()));
            return;
        }
        ThreeKingdomStatus status = act.getActStatus();
        if (status == ThreeKingdomStatus.PREVIEW || status.id() >= ThreeKingdomStatus.RESULT.id()) {
            ScheduleEventManager.instance.submit(new TkWarScoreTikerEvent(SystemConfigService.instance.getTkCheckSecond() == null ? Time.Hour:Time.Second*SystemConfigService.instance.getTkCheckSecond().intValue()));
            return;
        }
        List<Map> resultMap = ThreeKingdomDbToolManager.instance.queryPersonalHonorRankList(act.getActId(), conf.getServerMap().get(ConstantConfig.server_id), 5);
        if (resultMap == null || resultMap.size() < 5) {
            ScheduleEventManager.instance.submit(new TkWarScoreTikerEvent(SystemConfigService.instance.getTkCheckSecond() == null ? Time.Hour:Time.Second*SystemConfigService.instance.getTkCheckSecond().intValue()));
            return;
        }
        List<String> lst = Lists.newArrayList();
        for (int i = 0; i < resultMap.size(); i++) {
            Map resultItem = resultMap.get(i);
            lst.add(String.valueOf((Number) resultItem.get("server_id")));
            lst.add((String) resultItem.get("alli_short_name"));
            lst.add((String) resultItem.get("name"));
        }
        ViewTicker ticker = new ViewTicker();
        ticker.type = TickerNoticeType.TkScore.id();
        ticker.value1 = StringUtils.join(lst, ",");
        ThreeKingdomDataManager.instance.setScoreRank(act.getActId(), StringUtils.join(lst, ","));
        
        List<Long> allUser = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
        for (long userId : allUser) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
            if (wu == null) {
                continue;
            }
            CommonResponse.addUpdateView(userId, ticker);
        }
        
        ScheduleEventManager.instance.submit(new TkWarScoreTikerEvent(SystemConfigService.instance.getTkCheckSecond() == null ? Time.Hour:Time.Second*SystemConfigService.instance.getTkCheckSecond().intValue()));
    }
    
    @Override
    public void onFailed(Throwable e) {
        ScheduleEventManager.instance.submit(new TkWarScoreTikerEvent(SystemConfigService.instance.getTkCheckSecond() == null ? Time.Hour:Time.Second*SystemConfigService.instance.getTkCheckSecond().intValue()));
    }

}
