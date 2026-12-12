package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.UraniumMonsterService;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.UraniumMonsterNode;
import com.camelgames.tools.Time;

public class UraniumMonsterCreateEvent extends ScheduleEvent {


    public UraniumMonsterCreateEvent() {
        super(Time.Second * 10);
        LoggerService.debug("UraniumMonsterCreateEvent start");
    }

    @Override
    public void exec() {
    	LoggerService.debug("UraniumMonsterCreateEvent exec size :{}",GlobalConf.instance.uraniumMonsterPos.size());
    	UraniumMonsterService.instance.monsterNodeIds.clear();
		for(int i = 0;i < GlobalConf.instance.uraniumMonsterPos.size(); i++) {
			long nodeId = GlobalConf.instance.getUraniumMonsterPos(i);
			UraniumMonsterNode node = MapNodeManager.getInstance().createUraniumMonsterNode(nodeId, GlobalType.mapUraniumMonster.getId());
			if(nodeId != node.getId()) {
				LoggerService.debug("UraniumMonsterCreateEvent nodeId not match conf:{},real :{}",nodeId, node.getId());
			}
			LoggerService.debug("UraniumMonsterCreateEvent create node on :{}",node.getId());
			UraniumMonsterService.instance.monsterNodeIds.add(node.getId());
		}
    	
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + 1;
    }
    
    @Override
    public void onFailed(Throwable e) {
    	LoggerService.error("UraniumMonsterCreateEvent failed");
        ScheduleEventManager.instance.submit(new UraniumMonsterCreateEvent());
    }

}
