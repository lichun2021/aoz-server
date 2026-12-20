package com.camelgames.crosskingdomwarserver.supercycle;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map.Entry;

import com.alibaba.fastjson.JSON;
import com.camelgames.crosskingdomwarserver.schedule.ScheduleEventManager;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.crosskingdomwarserver.spacewar.SpaceWarService;
import com.camelgames.crosskingdomwarserver.supercarnival.SuperCarnivalMatchService;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCycleActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCycleActivityConf.SuperCycleMatchConf;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRealm;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleGroup;
import com.camelgames.doomsdayserver.supercycle.SuperCycleService.SuperCycleType;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleMatch;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleTime;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWar;
import com.camelgames.doomsdayserver.supercycle.bean.centerdb.SuperCycleWarRealm;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class SuperCycleWarService {

    public static SuperCycleWarService instance = new SuperCycleWarService();

    public void onBootstrap() {
        ScheduleEventManager.instance.submit(new SuperCycleWarLoadActEvent());
        ScheduleEventManager.instance.submit(new SuperCycleWarMatchEvent());
    }

    public void createWar(SuperCycleWar war) {
        SpaceWarService.instance.getStorageManager().create(war);
    }

    public void createRealm(SuperCycleWarRealm realm) {
        SpaceWarService.instance.getStorageManager().create(realm);
    }

    public void updateMatch(SuperCycleMatch match) {
        SpaceWarService.instance.getStorageManager().update(match);
    }

    // 参考:svn://192.160.1.200/usa_slg/server/SLGServer1.0.1/辅助文档/时空-无主之地周期计算.xlsx
    public void checkWar(SuperCycleActivityConf actConf, List<Integer> realms) {
        long now = Time.nowLong();
        for (int loop = 0; loop <= Integer.MAX_VALUE; loop++) {
            long weekStartTime = SuperCycleService.getSuperCycleInitTime() + Time.Week * 2 * loop;
            boolean valid = weekStartTime - 2 * Time.Day + Time.Hour * 2 <= now && now < weekStartTime;
            if (valid) {
                if (actConf.getBase().isEnable() && actConf.getBase().isVisible() && actConf.getBase().isValid()
                        && actConf.getBase().getStatus() == com.camelgames.doomsdayserver.GameEnums.ActivityStatus.Valid
                        && weekStartTime + Time.Week <= actConf.getBase().getEndTime()*1000L) {
                    checkWar(actConf, weekStartTime, realms);
                }
                break;
            }
            if (weekStartTime >= Time.nowLong()) {
                break;
            }
        }
    }

    private void checkWar(SuperCycleActivityConf actConf, long weekStartTime, List<Integer> realms) {
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        List<Integer> allServerIds = dbTool.getJdbcTemplate().queryForList("select server_id from " + SuperCycleTime.EntryTableName + " where next_time=" + weekStartTime, Integer.class);

        allServerIds.retainAll(realms);
        List<Integer> existServerIds = dbTool.getJdbcTemplate().queryForList("select server_id from " + SuperCycleWarRealm.EntryTableName + " where war_id in (select id from "
                + SuperCycleWar.EntryTableName + " where week_start_time=" + weekStartTime + ")", Integer.class);

        for (SuperCycleMatchConf conf : actConf.getMatchConfs()) {
            if (conf.getWeekStartTime() != weekStartTime) {
                continue;
            }

            if (!allServerIds.containsAll(conf.getServerIds())) {
                allServerIds.removeAll(conf.getServerIds());
                continue;
            }
            boolean exists = false;
            for (int svr : conf.getServerIds()) {
                if (existServerIds.contains(svr)) {
                    exists = true;
                }
            }
            if (exists) {
                continue;
            }

            if (conf.getType() == 0) {
                if (conf.getServerIds().size() != 2) {
                    continue;
                }
                int attackServerId = conf.getServerIds().get(0);
                int defendServerId = conf.getServerIds().get(1);
                createType0(actConf, weekStartTime, attackServerId, defendServerId);
            }
            if (conf.getType() == 1) {
                if (conf.getServerIds().size() != 2) {
                    continue;
                }
                int attackServerId = conf.getServerIds().get(0);
                int defendServerId = conf.getServerIds().get(1);
                createType1(actConf, weekStartTime, attackServerId, defendServerId);
            }
            if (conf.getType() == 3) {
                createType3(actConf, weekStartTime, conf.getServerIds());
            }
            
            if(conf.getType() == 4) {
            	createType4(actConf, weekStartTime, conf.getServerIds());
            }
            existServerIds.addAll(conf.getServerIds());
        }
        for (int serverId : allServerIds) {
            if (existServerIds.contains(serverId)) {
                continue;
            }
            SuperCycleWarService.instance.createType2(actConf, weekStartTime, serverId);
        }
    }

    public void createType0(SuperCycleActivityConf actConf, long weekStartTime, Integer atkSvrId, Integer defSvrId) {
        SuperCycleWar cycleWar = createSuperCycleWar(actConf, weekStartTime, SuperCycleGroup.SpaceWar);

        SuperCycleWarRealm atk = new SuperCycleWarRealm();
        atk.setWarId(cycleWar.getId());
        atk.setServerId(atkSvrId);
        createRealm(atk);

        SuperCycleWarRealm def = new SuperCycleWarRealm();
        def.setWarId(cycleWar.getId());
        def.setServerId(defSvrId);
        createRealm(def);

        SpaceWar spaceWar = SpaceWarService.instance.createWar(atkSvrId, defSvrId, weekStartTime + Time.Day * 6, weekStartTime, 0);
        LoggerService.debug("supercyclewar cycle_war_id={},space_war_id={},week_start_time={},cross_cycle server_id={} ", cycleWar.getId(), spaceWar.getId(), weekStartTime, atkSvrId);
        LoggerService.debug("supercyclewar cycle_war_id={},space_war_id={},week_start_time={},cross_cycle server_id={} ", cycleWar.getId(), spaceWar.getId(), weekStartTime, defSvrId);
    }

    public void createType1(SuperCycleActivityConf actConf, long weekStartTime, Integer atkSvrId, Integer defSvrId) {
        SuperCycleWar atkWar = createSuperCycleWar(actConf, weekStartTime, SuperCycleGroup.NormalWar);
        SuperCycleWarRealm atk = new SuperCycleWarRealm();
        atk.setWarId(atkWar.getId());
        atk.setServerId(atkSvrId);
        createRealm(atk);

        SuperCycleWar defWar = createSuperCycleWar(actConf, weekStartTime, SuperCycleGroup.NormalWar);
        SuperCycleWarRealm def = new SuperCycleWarRealm();
        def.setWarId(defWar.getId());
        def.setServerId(defSvrId);
        createRealm(def);

        SpaceWar spaceWar = SpaceWarService.instance.createWar(atkSvrId, defSvrId, weekStartTime + Time.Day * 6, weekStartTime, 0);
        LoggerService.debug("supercyclewar cycle_war_id={},space_war_id={},week_start_time={},normal_cycle server_id={} ", atkWar.getId(), spaceWar.getId(), weekStartTime, atkSvrId);
        LoggerService.debug("supercyclewar cycle_war_id={},space_war_id={},week_start_time={},normal_cycle server_id={} ", defWar.getId(), spaceWar.getId(), weekStartTime, defSvrId);
    }

    public void createType2(SuperCycleActivityConf actConf, long weekStartTime, int serverId) {
        SuperCycleWar war = createSuperCycleWar(actConf, weekStartTime, SuperCycleGroup.NormalWar);

        SuperCycleWarRealm realm = new SuperCycleWarRealm();
        realm.setWarId(war.getId());
        realm.setServerId(serverId);
        createRealm(realm);

        LoggerService.debug("supercyclewar cycle_war_id={},space_war_id=0,week_start_time={},normal_cycle server_id={}", war.getId(), weekStartTime, serverId);
    }

    public void createType3(SuperCycleActivityConf actConf, long weekStartTime, List<Integer> serverIds) {
        SuperCycleWar cycleWar = createSuperCycleWar(actConf, weekStartTime, SuperCycleGroup.CarnivalWar);

        for (int svr : serverIds) {
            SuperCycleWarRealm cycleAtk = new SuperCycleWarRealm();
            cycleAtk.setWarId(cycleWar.getId());
            cycleAtk.setServerId(svr);
            createRealm(cycleAtk);
        }

        List<Long> warTimes = Lists.newArrayList();
        if (cycleWar.getCarnival1StartTime() > 0) {
            warTimes.add(cycleWar.getCarnival1StartTime());
            warTimes.add(cycleWar.getCarnival1EndTime());
        }
        for (int i = 0; i < warTimes.size(); i += 2) {
            SuperCarnivalWar carnivalWar = new SuperCarnivalWar();
            carnivalWar.setWeekStartTime(cycleWar.getWeekStartTime());
            carnivalWar.setStartTime(warTimes.get(i));
            carnivalWar.setFinishTime(warTimes.get(i + 1));
            SuperCarnivalMatchService.instance.createWar(carnivalWar);

            for (int svr : serverIds) {
                SuperCarnivalWarRealm carnivalAtk = new SuperCarnivalWarRealm();
                carnivalAtk.setWarId(carnivalWar.getId());
                carnivalAtk.setServerId(svr);
                SuperCarnivalMatchService.instance.createRealm(carnivalAtk);
            }

            LoggerService.debug("supercyclewar cycle_war_id={},carnival_war_id={},week_start_time={},cross_carnival server_id={} ", cycleWar.getId(), carnivalWar.getId(), weekStartTime, JSON
                    .toJSONString(serverIds));
        }
    }
    
    /**
     *1 带争夺主殿玩法的激战大循环
     * @param actConf
     * @param weekStartTime
     * @param serverIds
     */
    public void createType4(SuperCycleActivityConf actConf, long weekStartTime, List<Integer> serverIds) {
        SuperCycleWar cycleWar = createSuperCycleWar(actConf, weekStartTime, SuperCycleGroup.CarnivalWar);

        for (int svr : serverIds) {
            SuperCycleWarRealm cycleAtk = new SuperCycleWarRealm();
            cycleAtk.setWarId(cycleWar.getId());
            cycleAtk.setServerId(svr);
            createRealm(cycleAtk);
        }

        List<Long> warTimes = Lists.newArrayList();
        if (cycleWar.getCarnival1StartTime() > 0) {
            warTimes.add(cycleWar.getCarnival1StartTime());
            warTimes.add(cycleWar.getCarnival1EndTime());
        }
        for (int i = 0; i < warTimes.size(); i += 2) {
            SuperCarnivalWar carnivalWar = new SuperCarnivalWar();
            carnivalWar.setWeekStartTime(cycleWar.getWeekStartTime());
            carnivalWar.setStartTime(warTimes.get(i));
            carnivalWar.setFinishTime(warTimes.get(i + 1));
            carnivalWar.setSeizeHall(true);
            SuperCarnivalMatchService.instance.createWar(carnivalWar);

            for (int svr : serverIds) {
                SuperCarnivalWarRealm carnivalAtk = new SuperCarnivalWarRealm();
                carnivalAtk.setWarId(carnivalWar.getId());
                carnivalAtk.setServerId(svr);
                SuperCarnivalMatchService.instance.createRealm(carnivalAtk);
            }

            LoggerService.debug("supercyclewar cycle_war_id={},carnival_war_id={},week_start_time={},cross_carnival server_id={} ", cycleWar.getId(), carnivalWar.getId(), weekStartTime, JSON
                    .toJSONString(serverIds));
        }
    }

    private SuperCycleWar createSuperCycleWar(SuperCycleActivityConf actConf, long weekStartTime, SuperCycleGroup groupType) {
        LinkedHashMap<Integer, Integer> orderTimeMap = actConf.getRuleOrder(groupType);

        SuperCycleWar war = new SuperCycleWar();
        war.setWeekStartTime(weekStartTime);
        int i = 0;
        for (Entry<Integer, Integer> ent : orderTimeMap.entrySet()) {
            long st = weekStartTime + i * Time.Day;
            long et = weekStartTime + (i + ent.getValue()) * Time.Day;
            if (ent.getKey() == SuperCycleType.power_score.id()) {
                war.setPowerStartTime(st);
                war.setPowerEndTime(et);
            } else if (ent.getKey() == SuperCycleType.recruit_score.id()) {
                war.setRecruitStartTime(st);
                war.setRecruitEndTime(et);
            } else if (ent.getKey() == SuperCycleType.farm_score.id()) {
                war.setFarmStartTime(st);
                war.setFarmEndTime(et);
            } else if (ent.getKey() == SuperCycleType.npc_score.id()) {
                war.setNpcStartTime(st);
                war.setNpcEndTime(et);
            } else if (ent.getKey() == SuperCycleType.kill_score.id()) {
                war.setKillStartTime(st);
                war.setKillEndTime(et);
            } else if (ent.getKey() == SuperCycleType.carnival1_score.id()) {
                war.setCarnival1StartTime(st);
                war.setCarnival1EndTime(et);
            }
            i += ent.getValue();
        }
        war.bindPeriod(actConf);
        createWar(war);
        return war;
    }

}
