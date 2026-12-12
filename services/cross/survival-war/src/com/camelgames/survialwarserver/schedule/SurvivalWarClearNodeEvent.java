package com.camelgames.survialwarserver.schedule;

import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.survialwarserver.bean.SurvivalWarArmy;
import com.camelgames.survialwarserver.bean.SurvivalWarBuff;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.SurvivalArmyService;
import com.camelgames.survialwarserver.service.SurvivalBuffService;
import com.camelgames.survialwarserver.service.SurvivalService;
import com.camelgames.survialwarserver.service.SurvivalTroopService;
import com.camelgames.survialwarserver.service.battle.SurvivalBattleService;
import com.camelgames.survialwarserver.world.SurvivalMapNodeManager;
import com.camelgames.survialwarserver.world.WorldSurvivalWar;
import com.camelgames.survialwarserver.world.WorldSurvivalWarManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.List;

public class SurvivalWarClearNodeEvent extends SurvivalScheduleEvent {

    private long warId;

    public SurvivalWarClearNodeEvent(long warId) {
        super(0);
        this.warId = warId;
    }

    @Override
    public void exec() {
        try {
            SurvivalWar war = SurvivalService.instance.findSurvivalWar(warId);
            if (war == null || !war.inBattleServer() || war.inFight()) {
                return;
            }
            if (war.getEndTime() + Time.Second*2  <= Time.nowLong() && Time.nowLong() <= war.getEndTime() + Time.Second * 10) {
            	WorldSurvivalWarManager.getInstance().refreshWar(warId);
            	List<SurvivalWarTroop> troops = SurvivalTroopService.instance.getTroopInfoListByWarId(warId);
                for (SurvivalWarTroop troop : troops) {
                    try {
                        if (troop.getStatus() == TroopStatus.battle || troop.getStatus() == TroopStatus.waitingAttack) {
                            SurvivalBattleService.instance.failBattle(troop.getToNodeId(), troop.getWarId());
                        }
                    } catch (Exception exp) {
                    	LoggerService.error("SurvivalWarFailBattle clear troop error war_id {}", warId);
                    }
                }
            }
            if (war.getEndTime() + Time.Second * 10 <= Time.nowLong() && Time.nowLong() <= war.getEndTime() + Time.Minute * 10) {
                WorldSurvivalWar worldWar = WorldSurvivalWarManager.getInstance().getWarRead(warId);
                SurvivalMapNodeManager.getInstance(warId).lockNodes(worldWar.getNodeIds().toArray(new Long[0]));
                deleteAllTroop();
                deleteAllUser();
                deleteNodeBuff();
            }
        } catch (Exception exp) {
            LoggerService.error("SurvivalWarClearNodeEvent error {}", exp);
        }
    }

    private void deleteAllTroop() {
        List<Long> exceptionIds = Lists.newArrayList();
        List<SurvivalWarTroop> troops = SurvivalTroopService.instance.getTroopInfoListByWarId(warId);
        for (SurvivalWarTroop troop : troops) {
            try {
                SurvivalTroopService.instance.safeRemove(troop);
            } catch (Exception exp) {
                exceptionIds.add(troop.getId());
            }
        }
        if (exceptionIds.size() > 0) {
            LoggerService.error("SurvivalWarClearNodeEvent clear troop error war_id {} {}", warId, GameUtility.convertListToString(exceptionIds));
            SurvivalTroopService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().getJdbcTemplate().execute("delete from " + SurvivalWarTroop.EntryName + " where id in (" + GameUtility
                    .convertListToString(exceptionIds) + ")");
        }
    }

    private void deleteAllUser() {
        List<SurvivalWarArmy> armys = SurvivalArmyService.instance.getArmyListByWarId(warId);
        for (SurvivalWarArmy army : armys) {
            LoggerService.debug("SurvivalWarClearNodeEvent clear user {} war_id {}", army.getUserId(), warId);
            SurvivalArmyService.instance.delete(army);
        }

    }

    private void deleteNodeBuff() {
        String sql = "delete from " + SurvivalWarBuff.EntryTableName + " where war_id=" + warId + " and id>0";
        SurvivalBuffService.instance.getStorageManager().getMysqlStorageProvider().getDbTool().executeUpdate(sql, new Object[] {});
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + warId;
    }

}
