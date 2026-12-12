package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.bean.AllianceInfoExt;
import com.camelgames.doomsdayserver.service.AllianceExtService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.WorldAllianceLockManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;

/**
 * 赛季声望首次上线后，根据当前赛季的声望值发一下奖励
 */
public class PopularitySeasonRewardEvent extends ScheduleEvent{
    
    @Deprecated
    public PopularitySeasonRewardEvent(long delay) {
        super(delay);
    }
    
    @Override
    public void exec() {
//        try {
//            long start = Time.nowLong();
//            LoggerService.debug("PopularitySeasonRewardEvent start.");
//            PopularityService.instance.loadAllianceIdForFirstReward();
//            List<Long> allianceIdList = PopularityService.instance.getAllianceIdList();
//            for (int i = 0; i < PopularityService.instance.getGroupSize(); i++) {
//                if (allianceIdList.isEmpty()) {
//                    break;
//                }
//                Long allianceId = allianceIdList.remove(0);
//                WorldAllianceLockManager.getInstance().lockAlliance(allianceId);
//                AllianceInfoExt allianceInfoExt = AllianceExtService.instance.find(allianceId);
//                if (allianceInfoExt == null) {
//                    allianceInfoExt = new AllianceInfoExt();
//                    allianceInfoExt.setId(allianceId);
//                    AllianceExtService.instance.create(allianceInfoExt);
//                }
//                allianceInfoExt.setSendPopularityFirstReward(true);
//                AllianceExtService.instance.update(allianceInfoExt);
//                PopularityService.instance.sendAllianceReward(allianceId);
//                LoggerService.debug("PopularitySeasonRewardEvent send season-popularity first reward. No: {}. allianceId: {}. remaining alliances: {}", i, allianceId, allianceIdList.size());
//            }
//            LoggerService.debug("PopularitySeasonRewardEvent end. cost {}ms", Time.nowLong() - start);
//            if (!allianceIdList.isEmpty()) {
//                ScheduleEventManager.instance.submit(new PopularitySeasonRewardEvent(0));
//            }
//        } catch (Exception e) {
//            LoggerService.error(this.getClass() + " error!", e);
//        }
    }

    @Override
    public String getId() {
        return PopularitySeasonRewardEvent.class.getSimpleName();
    }

}
