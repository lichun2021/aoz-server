package com.camelgames.survialwarserver.world;

import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.GameEnums.SurvivalWarStatus;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.survialwarserver.bean.SurvivalWarArmy;
import com.camelgames.survialwarserver.bean.SurvivalWarBuff;
import com.camelgames.survialwarserver.bean.SurvivalWarNodeBase;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.schedule.SurvivalFinishTreatmentEvent;
import com.camelgames.survialwarserver.schedule.SurvivalScheduleEventManager;
import com.camelgames.survialwarserver.schedule.SurvivalWarClearNodeEvent;
import com.camelgames.survialwarserver.schedule.SurvivalWarUpdateEvent;
import com.camelgames.survialwarserver.schedule.SurvivalWarUpdateTickerEvent;
import com.camelgames.survialwarserver.schedule.batch.SurvivalFinishCityBuffEvent;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.survialwarserver.service.SurvivalTroopService;
import com.camelgames.survialwarserver.service.battle.SurvivalBattleService;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Sets;

public class WorldSurvivalLoader {
    JdbcDBTool dbTool;
    WorldSurvivalEntityManager entityManager;
    static WorldSurvivalLoader instance;

    private static Set<Long> loadedWar = Sets.newHashSet();


    public WorldSurvivalLoader() {
        this.entityManager = WorldSurvivalEntityManager.instance;
        this.dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
    }

    public static WorldSurvivalLoader getInstance() {
        if (instance == null) {
            instance = new WorldSurvivalLoader();
        }
        return instance;
    }

    public void load() {
    	List<Long> warIds = dbTool.getJdbcTemplate().queryForList("select id from " + SurvivalWar.EntryTableName + " where battle_server_id=" + ConstantConfig.server_id + " and war_status!="
                + SurvivalWarStatus.Finish.id(), Long.class);
        for (long warId : warIds) {
            loadWar(warId);
        }
    }

    public void loadWar(long warId) {
        if (loadedWar.contains(warId))
            return;
        WorldSurvivalEntityManager.instance.buildProcessor(warId);
        long time = Time.nowLong();
        SurvivalMapNodeManager.getInstance(warId).load();
        LoggerService.debug("loading static map completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadMapNodes(warId);
        LoggerService.debug("loading map node completed, used " + (Time.nowLong() - time) + " ms.");

        time = Time.nowLong();
        loadBuffs(warId);
        LoggerService.debug("loading buffs completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadTroops(warId);
        LoggerService.debug("loading troops completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();
        loadHospital(warId);
        LoggerService.debug("loading hospital completed, used " + (Time.nowLong() - time) + " ms.");
        time = Time.nowLong();

        SurvivalScheduleEventManager.instance.submitWithFixedDelay(new SurvivalWarUpdateEvent(warId), 0, Time.Second);
        SurvivalScheduleEventManager.instance.submitWithFixedDelay(new SurvivalWarClearNodeEvent(warId), 0, Time.Second * 5);
        SurvivalScheduleEventManager.instance.submitWithFixedDelay(new SurvivalWarUpdateTickerEvent(warId), 0, Time.Second * 5);
        LoggerService.debug("loading war event completed, used " + (Time.nowLong() - time) + " ms.");
        loadedWar.add(warId);
    }

    private void loadMapNodes(long warId) {
        long time = Time.nowLong();
        time = Time.nowLong();
        loadMapNode(warId);
        LoggerService.debug("loading map node completed, used " + (Time.nowLong() - time) + " ms.");
    }

    private void loadMapNode(long warId) {
        List<SurvivalWarNodeBase> nodes = dbTool.getList("select * from " + SurvivalWarNodeBase.EntryTableName + " where war_id=?", new Object[] { warId },
                SurvivalWarNodeBase.class);
        for (SurvivalWarNodeBase node : nodes) {
            SurvivalMapNodeManager.getInstance(warId).createNode(node.getNodeId(), node.getWarId(), node.getAllianceId());
        }
    }
    
    private void loadBuffs(long warId) {
        List<SurvivalWarBuff> buffs = dbTool.findAll(SurvivalWarBuff.class);
        for (SurvivalWarBuff buff : buffs) {
            if (buff.isExpired()) {
                dbTool.delete(buff);
            }else {
                SurvivalScheduleEventManager.instance.submit(new SurvivalFinishCityBuffEvent(buff));
            }
        }
    }
    
    void loadTroops(long warId) {
        List<Long> troopIds = dbTool.getJdbcTemplate().queryForList("select id from " + SurvivalWarTroop.EntryName + " where war_id=" + warId + " order by end_march_time", Long.class);
        for (long troopId : troopIds) {
            SurvivalWarTroop troopInfo = SurvivalTroopService.instance.getTroopInfo(troopId);
            recoverTroop(troopInfo);
        }
    }
    
    void recoverTroop(SurvivalWarTroop troopInfo) {
        try {
            if (troopInfo == null) {
                return;
            }
            SurvivalMapNode node = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
            switch (troopInfo.getStatus()) {
            case waitingAttack:
            case battle:
                SurvivalTroopService.instance.safeRemove(troopInfo);
                break;
            case marching: {
                if (!SurvivalBattleService.instance.isAttacking(troopInfo)) {
                    goOnMarching(troopInfo);
                } else {
                    SurvivalTroopService.instance.safeRemove(troopInfo);
                }
                break;
            }
            case stay: {
                switch (troopInfo.getMarchType()) {
                case attack:
                    SurvivalTroopService.instance.safeRemove(troopInfo);
                    break;
                case spy:
                case sendback:
                    goOnMarching(troopInfo);
                    break;
                case defence:
                    SurvivalTroopService.instance.safeRemove(troopInfo);
                    break;
                case reinforce:
                    SurvivalTroopService.instance.enterReinforceNode(troopInfo);
                    break;
                default:
                    SurvivalTroopService.instance.withdraw(troopInfo);
                    break;
                }
            }
            default:
                break;
            }
        } catch (Exception e) {
            LoggerService.error("recover troop failed, user " + troopInfo.getUserId() + ", troop id {} " + troopInfo.getId(), e);
            SurvivalTroopService.instance.withdraw(troopInfo);
        }
    }
    
    private void goOnMarching(SurvivalWarTroop troopInfo) {
        if (troopInfo.getStatus() != TroopStatus.marching) {
            SurvivalTroopService.instance.setTroopStatus(troopInfo, TroopStatus.marching);
        }
        SurvivalTroopService.instance.startTroop(troopInfo);
    }

    private void loadHospital(long warId) {
        List<SurvivalWarArmy> armys = dbTool.queryList("select * from " + SurvivalWarArmy.EntryTableName + " where finish_time>=" + Time.nowLong() + " and war_id=" + warId, SurvivalWarArmy.class,
                new Object[] {});
        for (SurvivalWarArmy army : armys) {
            SurvivalScheduleEventManager.instance.submit(new SurvivalFinishTreatmentEvent(army.getUserId(), army.getFinishTime()));
        }
    }

}
