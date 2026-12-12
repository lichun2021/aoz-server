package com.camelgames.expeditionwarserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWTicker;
import com.camelgames.expeditionwarserver.Bootstrap;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeMine;
import com.camelgames.expeditionwarserver.service.ExpeditionMineNodeService;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.service.ExpeditionViewService;
import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.expeditionwarserver.service.battle.ExpeditionBattleService;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionAlliance;
import com.camelgames.expeditionwarserver.world.WorldExpeditionAllianceManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMapRegionManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMessage;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMessageManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionWar;
import com.camelgames.expeditionwarserver.world.WorldExpeditionWarManager;

public class ExpeditionRefreshAllRamdonNodeEvent extends ExpeditionScheduleEvent {

    private final long warId;

    public ExpeditionRefreshAllRamdonNodeEvent(long warId) {
        this.warId = warId;
    }

    @Override
    public void exec() {
        try {
            if (!Bootstrap.isStarted())
                return;
            ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(warId);
            if (war != null && war.inBattleServer()) {
                if (war.inCreateMineStage() && !war.inReCreateMineStage()) {
                	int addCount = WorldExpeditionMapRegionManager.getInstance(warId).refreshRandomNode();
                    if(addCount > 0 && war.canSendRefreshTicker()) {
                    	LoggerService.debug("ExpeditionRefreshAllRamdonNodeEvent war:{} addCount:{} ",warId,addCount);
                    	WorldExpeditionWar worldWar = WorldExpeditionWarManager.getInstance().getWarRead(warId);
                    	if(worldWar != null) {
                    		for (int serverId : worldWar.getFlagServerIds()) {
                                RPCEWTicker.Response resp = new RPCEWTicker.Response();
                                resp.tickerType = TickerNoticeType.EWMineRefresh.id();
                                ExpeditionViewService.instance.fillResponseMessage(resp);
                                WorldExpeditionMessage msg = new WorldExpeditionMessage(serverId, resp);
                                WorldExpeditionMessageManager.instance.commitToSend(msg);
                            }
                    	}
                    }
                }
                if (war.inReCreateMineStage() || war.inDeleteMineStage()) {
                    List<ExpeditionWarNodeMine> infos = ExpeditionMineNodeService.instance.findMineNodes(warId);
                    for (ExpeditionWarNodeMine info : infos) {
                        ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(war.getId()).getMapNodeRead(info.getNodeId());
                        if (node.isInBattle()) {
                            ExpeditionBattleService.instance.failBattle(node.getId(), warId);
                        }
                        LoggerService.debug("ExpeditionRefreshAllRamdonNodeEvent delete mine warId:{},node:{}",warId,node.getId());
                        ExpeditionMineNodeService.instance.deleteMineNode(info);
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

    @Override
    public void onFailed(Throwable e) {

    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + warId;
    }

}
