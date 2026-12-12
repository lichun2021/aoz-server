package com.camelgames.crosskingdomwarserver.supercarnival;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.crosskingdomwarserver.schedule.ScheduleEventManager;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.crosskingdomwarserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCarnivalActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCarnivalActivityConf.SuperCarnivalMatchConf;
import com.camelgames.doomsdayserver.spacewar.SpaceWarTimeManager;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalMatch;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRealm;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;

/**
 * 
 * 和大循环独立的跨服激战活动匹配实现
 * 
 *
 */
public class SuperCarnivalIndependentMatchService {

    public static SuperCarnivalIndependentMatchService instance = new SuperCarnivalIndependentMatchService();

    public void onBootstrap() {
        ScheduleEventManager.instance.submit(new SuperCarnivalIndependentLoadActEvent());
        ScheduleEventManager.instance.submit(new SuperCarnivalIndependentMatchEvent());
    }

    public void createWar(SuperCarnivalWar war) {
        SpaceWarService.instance.getStorageManager().create(war);
    }

    public void createRealm(SuperCarnivalWarRealm realm) {
        SpaceWarService.instance.getStorageManager().create(realm);
    }

    /**
     * 创建的时候保证不会和原来有的造成覆盖冲突
     * 
     * @param serverWarMap
     * @return
     */
    private boolean checkTimeValid(long startTime, long finishTime, List<Integer> serverIds, Map<Integer, List<SuperCarnivalWar>> serverWarMap) {
        for (Integer serverId : serverIds) {
            List<SuperCarnivalWar> wars = serverWarMap.get(serverId);
            if (wars != null) {
                for (SuperCarnivalWar war : wars) {
                    if (war.getStartTime() == startTime) {
                        return false; //表示相关的战斗已经生成，直接返回
                    }
                    if (startTime <= war.getFinishTime() && war.getStartTime() <= finishTime) {
                        LoggerService.error(
                                "SuperCarnivalIndependentMatchService.checkTimeValid find overlap match config! conf startTime={}, finishTime={}, serverId={}, overlap war id={}, startTime={}, finishTime={}",
                                startTime, finishTime, war.getId(), war.getStartTime(), war.getFinishTime());
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private Map<Integer, List<SuperCarnivalWar>> getServerWarMap(JdbcDBTool dbTool) {
        List<SuperCarnivalWar> wars = dbTool.getList("select * from " + SuperCarnivalWar.EntryTableName + " where independent=1", new Object[] {},
                SuperCarnivalWar.class);
        Map<Long, SuperCarnivalWar> warMap = wars.stream().collect(Collectors.toMap(SuperCarnivalWar::getId, Function.identity()));

        /**
         * key: serverId
         * 
         * value: 已经关联的SuperCarnivalWar 列表
         */
        Map<Integer, List<SuperCarnivalWar>> serverWarMap = new HashMap<Integer, List<SuperCarnivalWar>>();
        dbTool.getJdbcTemplate().query(String.format("select war_id, server_id from %s where war_id in (select id from %s where independent=1)",
                new Object[] { SuperCarnivalWarRealm.EntryTableName, SuperCarnivalWar.EntryTableName }), new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        while (rs.next()) {
                            long warId = rs.getLong("war_id");
                            int serverId = rs.getInt("server_id");
                            SuperCarnivalWar war = warMap.get(warId);
                            if (war != null) {
                                serverWarMap.computeIfAbsent(serverId, k -> new ArrayList<>()).add(war);
                            }
                        }
                        return null;
                    }
                });
        return serverWarMap;
    }

    public void checkWar(SuperCarnivalActivityConf actConf) {
        long timeNow = Time.nowLong();
        List<SuperCarnivalMatchConf> matchConfs = actConf.getMatchConf().stream()
                .filter(e -> timeNow > e.getWarTime() - 2 * Time.Day && timeNow < e.getWarTime() - 1 * Time.Hour).collect(Collectors.toList());

        if (matchConfs.size() == 0) {
            return;
        }

        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");

        /**
         * key: serverId
         * 
         * value: 已经关联的SuperCarnivalWar 列表
         */
        final Map<Integer, List<SuperCarnivalWar>> serverWarMap = getServerWarMap(dbTool);

        for (SuperCarnivalMatchConf conf : matchConfs) {
            if (!checkTimeValid(conf.getWarTime(), conf.getWarTime() + conf.getWarDura(), conf.getServerIds(), serverWarMap)) {
                continue;
            }
            createWarAndRealms(conf.getWarTime(), conf.getWarTime() + conf.getWarDura(), conf.getServerIds());
        }
    }

    private void createWarAndRealms(long warStartTime, long warFinishTime, List<Integer> serverIds) {
        SuperCarnivalWar war = new SuperCarnivalWar();
        war.setWeekStartTime(SpaceWarTimeManager.monday(warStartTime));
        war.setStartTime(warStartTime);
        war.setFinishTime(warFinishTime);
        war.setIndependent(true);
        this.createWar(war);

        for (int serverId : serverIds) {
            SuperCarnivalWarRealm realm = new SuperCarnivalWarRealm();
            realm.setWarId(war.getId());
            realm.setServerId(serverId);
            this.createRealm(realm);
        }
        LoggerService.debug("create SuperCarnivalIndependent war! id={}, weekStartTime={}, startTime={}, finishTime={}, servers={}", war.getId(),
                war.getWeekStartTime(), war.getStartTime(), war.getFinishTime(), serverIds);
    }

    public void createWeekWars() {
        long now = Time.nowLong();
        long weekStartTime = SpaceWarTimeManager.monday(now);
        if (now < weekStartTime + 4 * Time.Day) { // 周五之前不执行这段代码
            LoggerService.debug("create super carnival week wars after Friday");
            return;
        } else {
            LoggerService.debug("try to create super carnival week war running.....");
        }
        long warStartTime = weekStartTime + 6 * Time.Day;
        long warFinishTime = warStartTime + Time.Day;
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        List<SuperCarnivalMatch> matchList = dbTool
                .queryList(
                        "select * from " + SuperCarnivalMatch.EntryTableName
                                + " where week_start_time=? and war_create_time =0 and group_id is not null and group_id<>''",
                        SuperCarnivalMatch.class, new Object[] { weekStartTime });
        Map<String, List<SuperCarnivalMatch>> matchMap = matchList.stream().collect(Collectors.groupingBy(SuperCarnivalMatch::getGroupId));
        final Map<Integer, List<SuperCarnivalWar>> serverWarMap = getServerWarMap(dbTool);
        matchMap.forEach((groupId, serverlist) -> {
            if (serverlist.size() != 2) {
                LoggerService.error("SuperCarnivalIndependentMatchService.createWeekWars find server count is not 2!weekStartTime={}, groupId={}",
                        weekStartTime, groupId);
            } else {
                List<Integer> serverIds = serverlist.stream().map(m -> m.getServerId()).collect(Collectors.toList());
                if (checkTimeValid(warStartTime, warFinishTime, serverIds, serverWarMap)) {
                    createWarAndRealms(warStartTime, warFinishTime, serverIds);
                }
                for (SuperCarnivalMatch m : serverlist) {
                    m.setWarCreateTime(now);
                    dbTool.update(m);
                }
            }
        });
    }
}
