package com.camelgames.crosskingdomwarserver.supercarnival;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.crosskingdomwarserver.schedule.ScheduleEventManager;
import com.camelgames.crosskingdomwarserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCarnivalActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCarnivalActivityConf.SuperCarnivalMatchConf;
import com.camelgames.doomsdayserver.spacewar.SpaceWarTimeManager;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRealm;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;

@Deprecated
/**
 * 
 * 用于最老的跨服激战的匹配，后来跨服激战和大循环合并，所以这个被废弃
 * 
 * @author ocean
 *
 */
public class SuperCarnivalMatchService {

    public static SuperCarnivalMatchService instance = new SuperCarnivalMatchService();

    public void onBootstrap() {
        ScheduleEventManager.instance.submit(new SuperCarnivalLoadActEvent());
    }

    public void createWar(SuperCarnivalWar war) {
        SpaceWarService.instance.getStorageManager().create(war);
    }

    public void createRealm(SuperCarnivalWarRealm realm) {
        SpaceWarService.instance.getStorageManager().create(realm);
    }

    public void checkWar(SuperCarnivalActivityConf actConf) {
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");

        // matchMap = 查找已经匹配的所有start_time, server_id
        Map<Long, Long> warTimeMap = Maps.newHashMap();
        List<Map> warTimeList = dbTool.getList("select id, start_time from " + SuperCarnivalWar.EntryTableName, new Object[] {});
        for (Map row : warTimeList) {
            long warId = ((Number) row.get("id")).longValue();
            long time = ((Number) row.get("start_time")).longValue();
            warTimeMap.put(warId, time);
        }

        Map<Long, Integer> warSvrMap = Maps.newHashMap();
        List<Map> warSvrList = dbTool.getList("select war_id, server_id from " + SuperCarnivalWarRealm.EntryTableName, new Object[] {});
        for (Map row : warSvrList) {
            long warId = ((Number) row.get("war_id")).longValue();
            int svrId = ((Number) row.get("server_id")).intValue();
            warSvrMap.put(warId, svrId);
        }

        Multimap<Long, Integer> matchMap = ArrayListMultimap.create();
        for (Entry<Long, Integer> ent : warSvrMap.entrySet()) {
            long warId = ent.getKey();
            int svrId = ent.getValue();
            if (warTimeMap.containsKey(warId)) {
                long time = warTimeMap.get(warId);
                matchMap.put(time, svrId);
            }
        }

        // 检查如果match conf存在就不匹配
        for (SuperCarnivalMatchConf conf : actConf.getMatchConf()) {
            boolean matched = false;
            for (int serverId : conf.getServerIds()) {
                if (matchMap.containsEntry(conf.getWarTime(), serverId)) {
                    matched = true;
                }
            }
            if (matched) {
                continue;
            }

            SuperCarnivalWar war = new SuperCarnivalWar();
            war.setWeekStartTime(SpaceWarTimeManager.monday(conf.getWarTime()));
            war.setStartTime(conf.getWarTime());
            war.setFinishTime(war.getStartTime() + conf.getWarDura());
            this.createWar(war);

            for (int serverId : conf.getServerIds()) {
                SuperCarnivalWarRealm realm = new SuperCarnivalWarRealm();
                realm.setWarId(war.getId());
                realm.setServerId(serverId);
                this.createRealm(realm);
            }
        }
    }

}
