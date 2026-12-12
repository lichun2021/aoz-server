package com.camelgames.doomsdayserver.merge.service.modifier;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowCallbackHandler;

import com.camelgames.doomsdayserver.bean.activity.user.UserWorldBossActivity;
import com.camelgames.doomsdayserver.merge.bean.MergeParams;
import com.camelgames.doomsdayserver.merge.service.LoggerService;
import com.camelgames.storage.EntryObject;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;

public class UserWorldBossActivityModifier extends EntryModifier {
    MergeParams params;

    /**
     * 源站的数据
     * 
     * key: activityType (worldboss 和worldbossnew)
     * 
     * value: num, 需要保留的轮数数据, 如果玩家当天有战斗，那么这个是当天有战斗的最大轮数，否则是-1
     * 
     */
    Map<Integer, Integer> sourceTypeNumberMap = new HashMap<Integer, Integer>();
    Map<Integer, Integer> targetTypeNumberMap = new HashMap<Integer, Integer>();


    @Override
    public EntryObject before(EntryObject entry) {
        if (entry instanceof UserWorldBossActivity) {
            UserWorldBossActivity userWorldBoss = (UserWorldBossActivity) entry;
            Integer sourceNumberValue = sourceTypeNumberMap.get(userWorldBoss.getActivityType());
            if (sourceNumberValue == null || sourceNumberValue.intValue() == -1 || sourceNumberValue.intValue() != userWorldBoss.getNum()) {
                return null;
            }

            Integer targetNumberValue = targetTypeNumberMap.get(userWorldBoss.getActivityType());
            if (targetNumberValue == null || targetNumberValue.intValue() == -1) {
                LoggerService.error("UserWorldBossActivity, lose user {} type {} today's attack info!", userWorldBoss.getId(), userWorldBoss.getActivityType());
                return null;
            }

            userWorldBoss.setNum(targetNumberValue);
        }
        return entry;
    }

    @Override
    public void after(EntryObject entry) {
    }

    @Override
    public void init(MergeParams params) {
        this.params=params;
        sourceTypeNumberMap = createTypeNumberMap(this.params.sourceResource.getJdbcTool().getJdbcTemplate());
        LoggerService.debug("source UserWorldBoss modify type num info={}", JsonUtils.toString(sourceTypeNumberMap));
        targetTypeNumberMap = createTypeNumberMap(this.params.targetResource.getJdbcTool().getJdbcTemplate());
        LoggerService.debug("target UserWorldBoss modify type num info={}", JsonUtils.toString(targetTypeNumberMap));
    }

    private Map<Integer, Integer> createTypeNumberMap(JdbcTemplate jdbcTemplate) {
        final Map<Integer, Integer> map = new HashMap<>();
        jdbcTemplate.query("select distinct(activity_type) as a_type from " + UserWorldBossActivity.EntryTableName , new RowCallbackHandler() {
            
            @Override
            public void processRow(ResultSet rs) throws SQLException {
                int type = rs.getInt("a_type");
                map.put(type, -1);
            }
        });

        int startOfDay = (int) (Time.startOfDay(Time.nowLong()) / 1000);
        jdbcTemplate.query("SELECT  activity_type as a_type, max(num) as max_num FROM " + UserWorldBossActivity.EntryTableName
                + " where last_attack_time > ? group by activity_type ", new Object[] { startOfDay }, new RowCallbackHandler() {

            @Override
            public void processRow(ResultSet rs) throws SQLException {
                int type = rs.getInt("a_type");
                        int maxNum = rs.getInt("max_num");
                        map.put(type, maxNum);
            }
        });

        return map;
    }

    public Map<Integer, Integer> getTargetTypeNumberMap() {
        return targetTypeNumberMap;
    }

    public void setTargetTypeNumberMap(Map<Integer, Integer> targetTypeNumberMap) {
        this.targetTypeNumberMap = targetTypeNumberMap;
    }

}
