package com.camelgames.expeditionwarserver.schedule;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarArmy;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarBuff;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeCity;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.service.ExpeditionArmyService;
import com.camelgames.expeditionwarserver.service.ExpeditionBuffService;
import com.camelgames.expeditionwarserver.service.ExpeditionCityNodeService;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.service.ExpeditionTroopService;
import com.camelgames.expeditionwarserver.service.battle.ExpeditionBattleService;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.ExpeditionTowerManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class ExpeditionWarClearNodeEvent extends ExpeditionScheduleEvent {

    private long warId;

    public ExpeditionWarClearNodeEvent(long warId) {
        super(0);
        this.warId = warId;
    }

    /**
     * key: warId
     * 
     * value: 最近一次检查，状态为fight的时间
     */
    private static ConcurrentHashMap<Long, Long> lastFightStatusTime = new ConcurrentHashMap<>();

    private static void setLastFightStatusTime(long warId, long now) {
        lastFightStatusTime.put(warId, now);
    }

    private static long getLastFightStatusTime(long warId) {
        return lastFightStatusTime.getOrDefault(warId, 0L);
    }


    @Override
    public void exec() {
        ExpeditionWar war = ExpeditionService.instance.findExpeditionWar(warId);
        if (war == null || !war.inBattleServer()) {
            return;
        }
        if (war.inFight()) {
            setLastFightStatusTime(warId, Time.nowLong());
        } else {
            if (Time.nowLong() - getLastFightStatusTime(warId) < 90 * Time.Second) { //阶段战斗结束以后等一段时间再进行清理工作
                return;
            }
            List<Long> exceptionIds = Lists.newArrayList();
            List<ExpeditionWarTroop> troops = ExpeditionTroopService.instance.getTroopInfoListByWarId(warId);
            for (ExpeditionWarTroop troop : troops) {
                try {
                    if (troop.getStatus() == TroopStatus.battle || troop.getStatus() == TroopStatus.waitingAttack) {
                        ExpeditionBattleService.instance.failBattle(troop.getToNodeId(), troop.getWarId());
                    }
                    LoggerService.debug("ExpeditionWarClearNodeEvent clear war_id {} user_id {} troop_id {} success", warId, troop.getUserId(), troop.getId());
                    ExpeditionTroopService.instance.safeRemove(troop);
                } catch (Exception exp) {
                    exceptionIds.add(troop.getId());
                }
            }
            if (exceptionIds.size() > 0) {
                LoggerService.debug("ExpeditionWarClearNodeEvent clear troop error war_id {} {}", warId, GameUtility.convertListToString(exceptionIds));
                ExpeditionTroopService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getJdbcTemplate().execute("delete from " + ExpeditionWarTroop.EntryName + " where id in ("
                        + GameUtility.convertListToString(exceptionIds) + ")");
            }

            List<ExpeditionWarNodeCity> infos = ExpeditionCityNodeService.instance.getCityList(warId);
            for (ExpeditionWarNodeCity info : infos) {
                LoggerService.debug("ExpeditionWarClearNodeEvent clear war_id {} user_id {} city node_id {}", warId, info.getUserId(), info.getNodeId());
                ExpeditionMapNode node = ExpeditionMapNodeManager.getInstance(info.getWarId()).getMapNodeWrite(info.getNodeId());
                node.delete();
                ExpeditionCityNodeService.instance.deleteCity(info);

                LoggerService.debug("ExpeditionWarClearNodeEvent clear war_id {} user_id {} tower", warId, info.getUserId());
                ExpeditionTowerManager.instance.clear(info.getUserId());

                LoggerService.debug("ExpeditionWarClearNodeEvent clear war_id {} user_id {} buff", warId, info.getUserId());
                ExpeditionBuffService.instance.leaveWar(warId, info.getUserId());

                ExpeditionWarArmy army = ExpeditionArmyService.instance.getUserArmy(info.getUserId());
                if (army != null) {
                    LoggerService.debug("ExpeditionWarClearNodeEvent clear war_id {} user_id {} army", warId, info.getUserId());
                    ExpeditionArmyService.instance.delete(army);
                }
            }
            if (infos.isEmpty()) {
                List<ExpeditionWarArmy> armys = ExpeditionArmyService.instance.getArmyListByWarId(warId);
                for (ExpeditionWarArmy army : armys) {
                    LoggerService.debug("ExpeditionWarClearNodeEvent clear war_id {} user_id {} army", warId, army.getUserId());
                    ExpeditionArmyService.instance.delete(army);
                }
                List<ExpeditionWarBuff> buffs = ExpeditionBuffService.instance.findBuffsByWarId(warId);
                for (ExpeditionWarBuff buff : buffs) {
                    LoggerService.debug("ExpeditionWarClearNodeEvent clear war_id {} user_id {} buff", warId, buff.getUserId());
                    ExpeditionBuffService.instance.deleteBuff(buff, false);
                }
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + warId;
    }

}
