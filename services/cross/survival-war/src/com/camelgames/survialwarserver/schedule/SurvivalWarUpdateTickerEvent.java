package com.camelgames.survialwarserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.survivalwar.SurvivalWarConstantConf;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAlliInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.SurvivalService;
import com.camelgames.survialwarserver.service.SurvivalWarFlagService;
import com.camelgames.survialwarserver.world.WorldSurvivalWar;
import com.camelgames.survialwarserver.world.WorldSurvivalWarManager;
import com.camelgames.tools.Time;

public class SurvivalWarUpdateTickerEvent extends SurvivalScheduleEvent {

    private long warId;

    public SurvivalWarUpdateTickerEvent(long warId) {
        super(0);
        this.warId = warId;
    }

    @Override
    public void exec() {
    	long now = Time.nowLong();
    	SurvivalWarConstantConf constantConf = ConfigManager.getInstance().getSurvivalWarConstantConf();
        try {
        	WorldSurvivalWar worldSurvivalWar = WorldSurvivalWarManager.getInstance().get(warId);
        	if(worldSurvivalWar != null) {
        		if(now > worldSurvivalWar.getStartTime() + constantConf.getNoticeTime() * Time.Minute && Time.nowLong() < worldSurvivalWar.getEndTime()) {
        			//联盟第一五分钟
        			long firstScoreAlliId = worldSurvivalWar.getFirstScoreAlliId();
        			long firstScoreAlliTime = worldSurvivalWar.getFirstScoreAlliTime();
        			if(firstScoreAlliId > 0 && now >= firstScoreAlliTime + Time.Minute * 5) {
        				if(!worldSurvivalWar.checkTickerSent(TickerNoticeType.SWAlliScoreFirst5Min, firstScoreAlliId)) {
        					SurvivalAlliInfo alliInfo = SurvivalService.instance.findSurvivalAlli(firstScoreAlliId);
        					if(alliInfo != null) {
        						SurvivalWarFlagService.instance.sendTicker(warId, TickerNoticeType.SWAlliScoreFirst5Min, alliInfo.getName(), alliInfo.getShortName(), null, String.valueOf(alliInfo.getServerId()));
            					worldSurvivalWar.getAlreadySendTickerMap().put(TickerNoticeType.SWAlliScoreFirst5Min.id(), firstScoreAlliId);
            					LoggerService.debug("SurvivalWarUpdateTickerEvent SWAlliScoreFirst5Min alli:{}",alliInfo.getId());
        					}
        				}
        			}
        			
        			//玩家第一五分钟
        			long firstScoreUserId = worldSurvivalWar.getFirstScoreUserId();
        			long firstScoreUserTime = worldSurvivalWar.getFirstScoreUserTime();
        			if(firstScoreUserId > 0 && now >= firstScoreUserTime + Time.Minute * 5) {
        				if(!worldSurvivalWar.checkTickerSent(TickerNoticeType.SWUserScoreFirst5Min, firstScoreUserId)) {
        					SurvivalUserInfo userInfo = SurvivalService.instance.findSurvivalUser(firstScoreUserId);
        					if(userInfo != null) {
        						SurvivalAlliInfo alliInfo = SurvivalService.instance.findSurvivalAlli(userInfo.getAllianceId());
        						if(alliInfo != null) {
        							SurvivalWarFlagService.instance.sendTicker(warId, TickerNoticeType.SWUserScoreFirst5Min, userInfo.getName(), alliInfo.getShortName(), null, String.valueOf(alliInfo.getServerId()));
                					worldSurvivalWar.getAlreadySendTickerMap().put(TickerNoticeType.SWUserScoreFirst5Min.id(), userInfo.getId());
                					LoggerService.debug("SurvivalWarUpdateTickerEvent SWUserScoreFirst5Min user:{}",userInfo.getId());
        						}
        						
        					}
        				}
        			}
        		}
        	}
        } catch (Exception exp) {
            LoggerService.error("SurvivalWarClearNodeEvent error {}", exp);
        }
    }


    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + warId;
    }

}
