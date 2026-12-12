package com.camelgames.royalwarserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalService;
import com.camelgames.royalwarserver.service.RoyalTroopService;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;
import com.camelgames.royalwarserver.world.RoyalMarchingTroop;
import com.camelgames.royalwarserver.world.RoyalMarchingTroopManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class RoyalFinishMarchEvent extends RoyalScheduleEvent {
    long userId;
    long troopId;
    long nodeId;
    long warId;
    int battleField;

    @Override
    public void exec() {
    	RoyalWar war = RoyalService.instance.findRoyalWar(warId);
    	if(war != null) {
    		List<Integer> stageChangeTimes = Lists.newArrayList(war.getFight1S2(), war.getFight1S3(), war.getFight2S2(), war.getFight2S3(), war.getFight3S2(), war.getFight3S3());
    		int now = Time.nowInt();
            for (int stageChangeTime : stageChangeTimes) {//最后三秒到达什么也不操作
            	if( now <= stageChangeTime  && now > (stageChangeTime - 3)){
            		LoggerService.debug("RoyalFinishMarchEvent do nothing now:{},stageChangeTime:{}",now,stageChangeTime);
            		return;
            	}
            }
    	}
    	
        RoyalMapNodeManager.getInstance(warId,battleField).lockNode(nodeId);
        RoyalMarchingTroop troop = RoyalMarchingTroopManager.getInstance(warId,battleField).getTroopWrite(troopId);
        if (troop == null) {// 行军没过半recall 会引起 troop会因为己经返家而被删掉
            return;
        }
        setLogName(troop.getMarchType().toString());

        if (nodeId == troop.getTo()) { // 行军过半recall 会引起 node != troop.getTo()
            RoyalTroopService.instance.finishMarch(troopId);
        }
    }

    public RoyalFinishMarchEvent(long userId, long troopId, long nodeId, int duration, long warId, int battleField) {
        super(duration);
        this.userId = userId;
        this.troopId = troopId;
        this.nodeId = nodeId;
        this.warId = warId;
        this.battleField = battleField;
    }

    @Override
    public void onFailed(Throwable e) {
        RoyalWarTroop troopInfo = RoyalTroopService.instance.getTroopInfo(troopId);
        if (troopInfo != null) {
            RoyalTroopService.instance.withdraw(troopInfo);
            LoggerService.debug("exec FinishMarchEvent failed , troop id {}, user {}, withdraw troop!", new Object[] { troopInfo.getId(), troopInfo.getUserId() });
        } else {
            LoggerService.debug("failed FinishMarchEvent failed , troopInfo not found, troop id {}, withdraw troop!", new Object[] { troopId });
        }
    }

    @Override
    public String getId() {
        return RoyalFinishMarchEvent.class.getSimpleName() + troopId;
    }
}
