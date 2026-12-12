package com.camelgames.alliancebattleserver.schedule;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import com.camelgames.alliancebattleserver.service.BattleUserService;
import com.camelgames.alliancebattleserver.service.LoggerService;
import com.camelgames.doomsdayserver.GameEnums.CrossWarStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.CrossUserArmy;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class CheckAllianceBattleJoinUserEvent extends ScheduleEvent {

    public CheckAllianceBattleJoinUserEvent() {
        super(5 * Time.Second);
    }

    @Override
    public void exec() {
        try {
            LoggerService.debug("start check_event :" + this.getId());
            JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
            List<Map> resultMap = dbTool.getList("select user_id, current_join_war_id from " + CrossUserArmy.EntryTableName + " where current_join_war_id>0", new Object[] {});
            Map<Long, Long> wars = Maps.newHashMap();
            for (Map resultItem : resultMap) {
                long userId = ((Number) resultItem.get("user_id")).longValue();
                long warId = ((Number) resultItem.get("current_join_war_id")).longValue();
                wars.put(userId, warId);
            }
            if (wars.size() > 0) {
                List<Integer> status = Lists.newArrayList(CrossWarStatus.finish.id(), CrossWarStatus.settlement.id(), CrossWarStatus.exception.id());
                Set<Long> warIds = Sets.newHashSet(wars.values());

                List<Long> finished = dbTool.getJdbcTemplate().queryForList(
                        "select id from " + AlliBattle.EntryTableName + " where id in (" + GameUtility.convertListToString(warIds) + ") and war_status in (" + GameUtility.convertListToString(status)
                                + ")", Long.class);
                for (Entry<Long, Long> ent : wars.entrySet()) {
                    if (finished.contains(ent.getValue())) {
                        LoggerService.debug("check battle join error user:{},war:{}", ent.getKey(), ent.getValue());
                        CrossUserArmy army = BattleUserService.instance.getUserArmy(ent.getKey());
                        army.reset();
                        BattleUserService.instance.updateUserArmy(army);
                    }
                }
            }
        } catch (Throwable e) {
            LoggerService.error(this.getId() + " error!", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
