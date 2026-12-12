package com.camelgames.legendwarserver.schedule;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.legendwarserver.bean.LegendWarArmy;
import com.camelgames.legendwarserver.bean.LegendWarBuff;
import com.camelgames.legendwarserver.bean.LegendWarNodeAct;
import com.camelgames.legendwarserver.bean.LegendWarNodeCity;
import com.camelgames.legendwarserver.bean.LegendWarNodeNpc1;
import com.camelgames.legendwarserver.bean.LegendWarNodeNpc9;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.service.LegendArmyService;
import com.camelgames.legendwarserver.service.LegendBuffService;
import com.camelgames.legendwarserver.service.LegendCityNodeService;
import com.camelgames.legendwarserver.service.LegendNpcService;
import com.camelgames.legendwarserver.service.LegendService;
import com.camelgames.legendwarserver.service.LegendTroopService;
import com.camelgames.legendwarserver.service.battle.LegendBattleService;
import com.camelgames.legendwarserver.world.LegendActNode;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.google.common.collect.Lists;

public class LegendWarClearNodeEvent extends LegendScheduleEvent {

    private long warId;

    private boolean hasClearNode = true; //表示本次操作是否清除了节点

    public LegendWarClearNodeEvent(long warId) {
        super(0);
        this.warId = warId;
    }

    @Override
    public void exec() {
        try {
            LegendWar war = LegendService.instance.findLegendWar(warId);
            if (war != null && war.inBattleServer() && !war.inFight()) {
                boolean clearNode = false;
                clearNode |= deleteAllTroop();
                clearNode |= deleteNpc1();
                clearNode |= deleteNpc9();
                clearNode |= deleteNpcAct();
                clearNode |= deleteAllUser();
                clearNode |= deleteCityBuff();
                clearNode |= forceDeleteAllMapNodes();
                this.hasClearNode = clearNode;
            }
        } catch (Exception exp) {
            LoggerService.error("LegendWarClearNodeEvent error {}", exp);
        }
    }

    public boolean hasClearNode() {
        return hasClearNode;
    }

    private boolean forceDeleteAllMapNodes() {
    	ConcurrentHashMap<Long, LegendMapNode> mapNodes = LegendMapNodeManager.getInstance(warId).getMapNodes();
    	for(LegendMapNode node : mapNodes.values()){
    		if(node.getUserId() > 0){
    			LoggerService.debug("force delete node id : {}, userId : {}", node.getId(),node.getUserId());
        		LegendMapNodeManager.getInstance(warId).delete(node);
    		}
    	}
        return mapNodes.size() > 0;
	}

    private boolean deleteNpc1() {
        List<LegendWarNodeNpc1> infos = LegendNpcService.instance.getNpc1List(warId);
        for (LegendWarNodeNpc1 info : infos) {
            LegendMapNode node = LegendMapNodeManager.getInstance(warId).getMapNodeWrite(info.getNodeId());
            node.delete();
            LegendNpcService.instance.deleteNpc1(info);
        }
        return infos.size() > 0;
    }

    private boolean deleteNpc9() {
        List<LegendWarNodeNpc9> infos = LegendNpcService.instance.getNpc9List(warId);
        for (LegendWarNodeNpc9 info : infos) {
            LegendMapNode node = LegendMapNodeManager.getInstance(warId).getMapNodeWrite(info.getNodeId());
            node.delete();
            LegendNpcService.instance.deleteNpc9(info);
        }
        return infos.size() > 0;
    }

    private boolean deleteNpcAct() {
        List<LegendWarNodeAct> infos = LegendNpcService.instance.getNpcActList(warId);
        for (LegendWarNodeAct info : infos) {
            LegendMapNode node = LegendMapNodeManager.getInstance(warId).getMapNodeWrite(info.getNodeId());
            if (node.isLegendMonster()) {
                LegendNpcService.instance.deleteNpcAct((LegendActNode) node);
            }
        }
        return infos.size() > 0;
    }

    private boolean deleteAllTroop() {
        List<Long> exceptionIds = Lists.newArrayList();
        List<LegendWarTroop> troops = LegendTroopService.instance.getTroopInfoListByWarId(warId);
        for (LegendWarTroop troop : troops) {
            try {
                if (troop.getStatus() == TroopStatus.battle || troop.getStatus() == TroopStatus.waitingAttack) {
                    LegendBattleService.instance.failBattle(troop.getToNodeId(), troop.getWarId());
                }
                LegendTroopService.instance.safeRemove(troop);
            } catch (Exception exp) {
                exceptionIds.add(troop.getId());
            }
        }
        if (exceptionIds.size() > 0) {
            LoggerService.error("LegendWarClearNodeEvent clear troop error war_id {} {}", warId, GameUtility.convertListToString(exceptionIds));
            LegendTroopService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getJdbcTemplate().execute("delete from " + LegendWarTroop.EntryName + " where id in (" + GameUtility
                    .convertListToString(exceptionIds) + ")");
        }
        return troops.size() > 0 || exceptionIds.size() > 0;
    }

    private boolean deleteAllUser() {
        List<LegendWarArmy> armys = LegendArmyService.instance.getArmyListByWarId(warId);
        for (LegendWarArmy army : armys) {
            LoggerService.debug("LegendWarClearNodeEvent clear user {} war_id {}", army.getUserId(), warId);
            LegendArmyService.instance.delete(army);
        }

        List<LegendWarNodeCity> infos = LegendCityNodeService.instance.getCityList(warId);
        for (LegendWarNodeCity info : infos) {
            LoggerService.debug("LegendWarClearNodeEvent clear city {} war_id {}, nodeId {}", info.getUserId(), warId, info.getNodeId());
            LegendMapNode node = LegendMapNodeManager.getInstance(warId).getMapNodeWrite(info.getNodeId());
            node.delete();

            LegendCityNodeService.instance.deleteCity(info);
        }
        return armys.size() > 0 || infos.size() > 0;
    }

    private boolean deleteCityBuff() {
        String sql = "delete from " + LegendWarBuff.EntryTableName + " where war_id=" + warId + " and id>0";
        int c = LegendBuffService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().executeUpdate(sql, new Object[] {});
        return c > 0;
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + warId;
    }

}
