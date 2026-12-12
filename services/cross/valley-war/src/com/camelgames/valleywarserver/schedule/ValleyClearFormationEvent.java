package com.camelgames.valleywarserver.schedule;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.ValleyActStatus;
import com.camelgames.doomsdayserver.bean.activity.common.ValleyWarActivityConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyFormation;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWar;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarNode;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.service.ValleyWarService;

public class ValleyClearFormationEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
        	Map<Long, ValleyWarActivityConf> map = ValleyWarService.instance.getConfList();
        	boolean hasAct = false;
        	for (ValleyWarActivityConf conf : map.values()) {
        		ValleyAct act = ValleyWarService.instance.findValleyAct(conf.getId());
                if (act == null) {
                    continue;
                }
        		
        		if(act.getActStatus().id() <  ValleyActStatus.FINISH.id())
        			hasAct = true;
        	}
        	JdbcDBTool dbTool = ValleyWarService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();
        	LoggerService.debug("ValleyClearFormationEvent hasAct:{}",hasAct);
        	if(!hasAct) {
                long time = Time.nowLong() - Time.Day * 40;
                dbTool.getJdbcTemplate().update("delete from " + ValleyFormation.EntryTableName + " where join_time < " + time +" limit 5000", new Object[] {});
                LoggerService.debug("ValleyClearFormationEvent..");
                
                //clear nodes
            	List<Long> actIds = dbTool.getJdbcTemplate().queryForList("select act_id from " + ValleyAct.EntryTableName
                        , Long.class);
            	
            	for (Long actId : actIds) {
            		LoggerService.debug("ValleyClearFormationEvent before actId:{}",actId);
            		ValleyAct act = ValleyWarService.instance.findValleyAct(actId);
        			if(act != null &&  Time.nowLong() - act.getEndTime() > 40 * Time.Day) {
        				List<Long> warIds = dbTool.getJdbcTemplate().queryForList("select id from " + ValleyWar.EntryTableName
                                + " where act_id=" + actId, Long.class);
        				long timeBefore = Time.nowInt();
        				for(Long warId : warIds) {
        					dbTool.getJdbcTemplate().update("delete from " + ValleyWarNode.EntryTableName + " where war_id = " + warId +" limit 1000", new Object[] {});
        					LoggerService.debug("ValleyClearFormationEvent warId:{}",warId);
        				}
        				long timeAfter = Time.nowInt();
        				LoggerService.debug("ValleyClearFormationEvent actId:{},time:{}",act.getActId(), timeAfter - timeBefore);
        			}
            	}
        	}
        	
        } catch (Exception exp) {
        	 
        	 
        } 
    }

    @Override
    public void onFailed(Throwable e) {
    	LoggerService.error("ValleyClearFormationEvent failed e:{}",e.toString());
    	ScheduleEventManager.instance.submit(new ValleyClearFormationEvent());
    }
    
    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

   
}
