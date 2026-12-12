package com.camelgames.royalwarserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWarUserWatch;
import com.camelgames.royalwarserver.bean.RoyalWarArmy;
import com.camelgames.royalwarserver.bean.RoyalWarBuff;
import com.camelgames.royalwarserver.bean.RoyalWarNodeAct;
import com.camelgames.royalwarserver.bean.RoyalWarNodeCity;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.service.RoyalArmyService;
import com.camelgames.royalwarserver.service.RoyalBuffService;
import com.camelgames.royalwarserver.service.RoyalCityNodeService;
import com.camelgames.royalwarserver.service.RoyalNpcService;
import com.camelgames.royalwarserver.service.RoyalService;
import com.camelgames.royalwarserver.service.RoyalTroopService;
import com.camelgames.royalwarserver.service.battle.RoyalBattleService;
import com.camelgames.royalwarserver.world.RoyalActNode;
import com.camelgames.royalwarserver.world.RoyalMapNode;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;
import com.camelgames.royalwarserver.world.WorldRoyalMapManager;
import com.google.common.collect.Lists;

import java.util.List;

public class RoyalWarClearNodeEvent extends RoyalScheduleEvent {

    private long warId;

    public RoyalWarClearNodeEvent(long warId) {
        super(0);
        this.warId = warId;
    }

    @Override
    public void exec() {
        try {
            RoyalWar war = RoyalService.instance.findRoyalWar(warId);
            if (war != null && war.inBattleServer() && !war.inFight()) {
                deleteAllTroop();
                deleteAllUser();
                deleteCityBuff();
                deleteNpcAct();
            }
        } catch (Exception exp) {
            LoggerService.error("RoyaleWarClearNodeEvent error {}", exp);
        }
    }

    private void deleteNpcAct() {
        List<RoyalWarNodeAct> infos = RoyalNpcService.instance.getNpcActList(warId);
        for (RoyalWarNodeAct info : infos) {
            RoyalMapNode node = RoyalMapNodeManager.getInstance(info.getWarId(), info.getBattleField()).getMapNodeWrite(info.getNodeId());
            if (node.isRoyalMonster()) {
                RoyalNpcService.instance.deleteNpcAct((RoyalActNode) node);
            }
        }
    }

    private void deleteAllTroop() {
        List<Long> exceptionIds = Lists.newArrayList();
        List<RoyalWarTroop> troops = RoyalTroopService.instance.getTroopInfoListByWarId(warId);
        for (RoyalWarTroop troop : troops) {
            try {
                if (troop.getStatus() == TroopStatus.battle || troop.getStatus() == TroopStatus.waitingAttack) {
                    RoyalBattleService.instance.failBattle(troop.getToNodeId(), troop.getWarId(), troop.getBattleField(), null);
                }
                RoyalTroopService.instance.safeRemove(troop);
            } catch (Exception exp) {
                exceptionIds.add(troop.getId());
            }
        }
        if (exceptionIds.size() > 0) {
            LoggerService.error("RoyaleWarClearNodeEvent clear troop error war_id {} {}", warId, GameUtility.convertListToString(exceptionIds));
            RoyalTroopService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getJdbcTemplate().execute("delete from " + RoyalWarTroop.EntryName + " where id in (" + GameUtility
                    .convertListToString(exceptionIds) + ")");
        }
    }

    private void deleteAllUser() {
        List<RoyalWarArmy> armys = RoyalArmyService.instance.getArmyListByWarId(warId);
        for (RoyalWarArmy army : armys) {
            RoyalArmyService.instance.delete(army);
        }

        List<RoyalWarNodeCity> infos = RoyalCityNodeService.instance.getCityList(warId);
        for (RoyalWarNodeCity info : infos) {
            WorldRoyalMapManager.instance.clearUserViewPort(info.getUserId(), warId);
            RoyalMapNode node = RoyalMapNodeManager.getInstance(info.getWarId(), info.getBattleField()).getMapNodeWrite(info.getNodeId());
            node.delete();
            RoyalCityNodeService.instance.deleteCity(info);
        }

        List<RoyalWarUserWatch> watches = RoyalService.instance.findUserWatchesByWarId(warId);
        for (RoyalWarUserWatch watch : watches) {
            RoyalService.instance.delete(watch);
        }

    }

    private void deleteCityBuff() {
        String sql = "delete from " + RoyalWarBuff.EntryTableName + " where war_id=" + warId + " and id>0";
        RoyalBuffService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().executeUpdate(sql, new Object[] {});
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + warId;
    }
}
