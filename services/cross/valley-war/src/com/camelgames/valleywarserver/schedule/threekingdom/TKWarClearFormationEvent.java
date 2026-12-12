package com.camelgames.valleywarserver.schedule.threekingdom;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.ThreeKingdomStatus;
import com.camelgames.doomsdayserver.bean.activity.common.threekingdom.ThreeKingdomActivityConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAct;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomDefendFormation;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWar;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarNode;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.schedule.ScheduleEvent;
import com.camelgames.valleywarserver.schedule.ScheduleEventManager;
import com.camelgames.valleywarserver.service.threekingdom.ThreeKingdomCenterService;

public class TKWarClearFormationEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
        	Map<Long, ThreeKingdomActivityConf> map = ThreeKingdomCenterService.instance.getConfList();
        	boolean hasAct = false;
        	for (ThreeKingdomActivityConf conf : map.values()) {
        		ThreeKingdomAct act = ThreeKingdomCenterService.instance.findThreeKingdomAct(conf.getId());
                if (act == null) {
                    continue;
                }
        		
        		if(act.getActStatus().id() <  ThreeKingdomStatus.FINISH.id())
        			hasAct = true;
        	}
        	JdbcDBTool dbTool = ThreeKingdomCenterService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();
        	LoggerService.debug("TkClearFormationEvent hasAct:{}",hasAct);
        	if(!hasAct) {
        		List<Long> actIds = dbTool.getJdbcTemplate().queryForList("select act_id from " + ThreeKingdomAct.EntryTableName
                        , Long.class);
            	
            	for (Long actId : actIds) {
            		LoggerService.debug("TKWarClearFormationEvent before actId:{}",actId);
            		ThreeKingdomAct act = ThreeKingdomCenterService.instance.findThreeKingdomAct(actId);
        			if(act != null &&  Time.nowLong() - act.getEndTime() > 40 * Time.Day) {
        				List<Long> warIds = dbTool.getJdbcTemplate().queryForList("select id from " + ThreeKingdomWar.EntryTableName
                                + " where act_id=" + actId, Long.class);
        				dbTool.getJdbcTemplate().update("delete from " + ThreeKingdomDefendFormation.EntryTableName + " where act_id = " + actId +" limit 1000", new Object[] {});
        				for(Long warId : warIds) {
        					dbTool.getJdbcTemplate().update("delete from " + ThreeKingdomWarNode.EntryTableName + " where war_id = " + warId +" limit 1000", new Object[] {});
        					LoggerService.debug("TKWarClearFormationEvent warId:{}",warId);
        				}
        				LoggerService.debug("TKWarClearFormationEvent actId:{}",act.getActId());
        			}
            	}
        	}
        	
        	
        } catch (Exception exp) {
        	 ScheduleEventManager.instance.submit(new TKWarClearFormationEvent());
        } 
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

   
}
