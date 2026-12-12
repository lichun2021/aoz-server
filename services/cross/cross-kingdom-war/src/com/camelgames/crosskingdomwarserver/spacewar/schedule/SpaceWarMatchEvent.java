package com.camelgames.crosskingdomwarserver.spacewar.schedule;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.crosskingdomwarserver.schedule.ScheduleEvent;
import com.camelgames.crosskingdomwarserver.schedule.ScheduleEventManager;
import com.camelgames.crosskingdomwarserver.service.CrossKingdomServerService;
import com.camelgames.crosskingdomwarserver.service.LoggerService;
import com.camelgames.crosskingdomwarserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.spacewar.SpaceWarTimeManager;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServerCycleGroup;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServerExt;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class SpaceWarMatchEvent extends ScheduleEvent {

    JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");

    public SpaceWarMatchEvent() {
        super(Time.Minute);
    }

    @Override
    public void exec() {
        try {
            if (ConstantConfig.server_id != CrossKingdomServerService.instance.minBattleServer())
                return;

            long now = Time.nowLong();

            long loopStart = SpaceWarTimeManager.getCurrentLoopStartTime(now);

            long weekStart = SpaceWarTimeManager.monday(now);

            boolean match = false;
            boolean noWar = dbTool.getJdbcTemplate().queryForInt("select count(1) from " + SpaceWar.EntryTableName + " where week_start=" + weekStart) == 0;
            if (noWar) {
                if (ConstantConfig.openSpaceWarDebug) {
                    match = true;
                }
                List<Long> battleWeek = Lists.newArrayList(loopStart, loopStart + Time.Week); // 每个周期的前两周开始战斗
                if (battleWeek.contains(weekStart) && SpaceWarTimeManager.getMatchStartTime(now) <= now && now <= SpaceWarTimeManager.getMatchEndTime(now)) {
                    match = true;
                }
            }
            List<Integer> serverGroup = dbTool.getJdbcTemplate().queryForList("select id from " + SpaceServerCycleGroup.EntryTableName + " where start_time=" + (weekStart / Time.Second),
                    Integer.class);
            if (match && serverGroup.size() > 0) {
                // 查找运营配置的匹配优先级
                Map<Integer, Integer> result = getHighPriorityMap(serverGroup);
                for (Entry<Integer, Integer> ent : result.entrySet()) {
                    int attackServerId = ent.getKey();
                    int defendServerId = ent.getValue();
                    SpaceWarService.instance.createWar(attackServerId, defendServerId, SpaceWarTimeManager.sunday(now), weekStart, loopStart);
                }
            }
        } catch (Exception e) {
            LoggerService.error("space match error!", e);
        } finally {
            ScheduleEventManager.instance.submit(new SpaceWarMatchEvent());
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    private Map<Integer, Integer> getHighPriorityMap(List<Integer> serverGroup) {
        Map<Integer, Integer> ret = Maps.newHashMap();
        List<SpaceServerExt> list = dbTool.queryList("select * from " + SpaceServerExt.EntryTableName + " where open=1 and id in (" + GameUtility.convertListToString(serverGroup)
                + ") and length(pool)>0", SpaceServerExt.class, new Object[] {});
        for (SpaceServerExt l : list) {
            List<Integer> pools = Lists.newArrayList(l.getPool());
            Collections.shuffle(pools);

            Map<Integer, Integer> temp = Maps.newHashMap();
            for (int idx = 0; idx < pools.size(); idx += 2) {
                int atk = pools.get(idx);
                int def = pools.get(idx + 1);
                if (ret.containsKey(atk) || ret.containsValue(atk) || ret.containsKey(def) || ret.containsValue(def))
                    continue;
                ret.put(atk, def);
            }
        }
        return ret;
    }

}
