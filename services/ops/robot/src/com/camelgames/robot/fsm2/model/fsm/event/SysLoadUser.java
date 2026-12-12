package com.camelgames.robot.fsm2.model.fsm.event;

import akka.actor.ActorRef;
import com.camelgames.robot.fsm2.model.fsm.data.Reply;
import com.camelgames.robot.fsm2.model.fsm.data.system.SysData;
import com.camelgames.robot.fsm2.model.fsm.data.user.UserData;
import com.camelgames.robot.fsm2.util.DatabaManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.base.Joiner;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.commons.lang.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SysLoadUser extends SysCommand {

    public enum LoadType {
        // 
        load_by_count("SELECT id, server_id, auth_key FROM user_account WHERE server_id = ? LIMIT ?"),
        // 加载指定ID
        load_by_user_id("SELECT id, server_id, auth_key FROM user_account WHERE id IN"),
        // 加载一定数量的指定主城等级的账号
        load_by_city_level("SELECT id, server_id, auth_key FROM user_account WHERE server_id = ? AND city_level = ? ORDER BY city_level DESC, id LIMIT ?"),
        // 加载一定数量的指定主城等级的账号
        load_greater_than_city_level("SELECT id, server_id, auth_key FROM user_account WHERE server_id = ? AND city_level > ? ORDER BY city_level DESC, id LIMIT ?"),
        load_no_alli_target_city_level("SELECT id, server_id, auth_key FROM user_account WHERE server_id = ? AND city_level > ? AND alliance_id = 0 ORDER BY city_level DESC, id LIMIT ?"),
        load_user_by_alliance_id("SELECT id, server_id, auth_key FROM user_account WHERE alliance_id IN"),
        load_alliance_id("SELECT id, server_id FROM alliance_info WHERE id IN"),
        load_alliance_member("SELECT alliance_id, user_id FROM alliance_member WHERE alliance_id IN");;

        final String sql;

        LoadType(String sql) {
            this.sql = sql;
        }

        public String sql() {
            return sql;
        }
    }

    private final int count;
    private final Set<Long> userIds = Sets.newHashSet();
    private final LoadType type;
    private final long limit;
    private final Number[] params;

    private final List<Long> userFilter = Lists.newArrayList(
            222333179l, 152223l, 47215646l, 47215648l,7455726l,4418976l,223295292l,
            223300187l, 223300313l, 223300736l, 222341377l, 222339455l,223312730l,
            222337434l, 222333179l, 11088l, 222337440l, 222341364l,222341378l,
            222337523l,  223304978l, 222333847l, 223299344l,222333846l,222334546l,
            187812l, 167692l, 163737l, 222333711l, 1178846l,10774l,223310545l, 223295736l,
            223308411L,223300202L,222341364L,222337471L,223299344L, 222337523L,223302146l,
            222333231L, 222333362L, 222341441L, 11814L, 223294619l,223306265l, 222337109l);

    public SysLoadUser() {
        this.count = 0;
        // this.type = LoadType.load_alliance_id;
        this.type = LoadType.load_by_user_id;
        this.limit = 0;
        // this.params = new Number[] {50, 111222298};
        this.params = new Number[] {223299674};
    }

    // public SysLoadUser(LoadType type, Number... params) {
    //     this.count = 0;
    //     this.type = type;
    //     this.limit = 0;
    //     this.params = params;
    // }

    // public SysLoadUser(LoadType type, long limit, Number... params) {
    //     this.count = 0;
    //     this.type = type;
    //     this.limit = limit;
    //     this.params = params;
    // }

    // public SysLoadUser(int count) {
    //     this.count = count;
    //     this.type = null;
    //     this.limit = 0;
    //     this.params = null;
    // }

    // public SysLoadUser(Set<Long> userIds) {
    //     this.count = 0;
    //     this.userIds.addAll(userIds);
    //     this.type = null;
    //     this.limit = 0;
    //     this.params = null;
    // }

    public int getCount() {
        return count;
    }

    @Override
    public void exec() {

    }

    @Override
    public String id() {
        return "id=" + SysLoadUser.class.getName();
    }

    @Override
    public Reply reply(String message) {
        return super.reply(message);
    }

    @Override
    public void exec(SysData sysData, ActorRef sysRef) {
        // if (count > 0) {
        //     loadByCount(sysData);
        // } else if (!userIds.isEmpty()) {
        //     loadById(sysData);
        // }
        load(sysData);
    }

    void load(SysData sysData) {
        JdbcDBTool sso = DatabaManager.getDBTool(DatabaManager.SSO.id(), isLocal());
        String sql = type.sql;
        Object[] sqlParams = new Object[params.length];
        switch (type) {
            case load_by_count: {
                sqlParams[0] = params[0].intValue();
                sqlParams[1] = params[1].intValue();
                break;
            }
            case load_by_user_id: {
                sql = type.sql + "(" + Joiner.on(",").join(Arrays.stream(params).toArray()) + ")";
                sqlParams = new Object[0];
                break;
            }
            case load_by_city_level: {
                sqlParams[0] = params[0].intValue();
                sqlParams[1] = params[1].intValue();
                sqlParams[2] = params[2].intValue();
                break;
            }
            case load_greater_than_city_level:
            case load_no_alli_target_city_level: {
                sqlParams[0] = params[0].intValue();
                sqlParams[1] = params[1].intValue();
                sqlParams[2] = params[2].intValue();
                break;
            }
            case load_user_by_alliance_id: {
                sql = type.sql + "(" + Joiner.on(",").join(Arrays.stream(params).toArray()) + ")";
                if (this.limit > 0) {
                    sql = type.sql + " LIMIT ?";
                    sqlParams = new Object[] {this.limit};
                } else {
                    sqlParams = new Object[0];
                }
                break;
            }
            case load_alliance_id: {
                sql = type.sql + "(" + Joiner.on(",").join(Arrays.stream(params).toArray()) + ")";
                sqlParams = new Object[0];
                List<Map> rows = sso.getList(sql, sqlParams);
                ArrayListMultimap<Integer, Long> alliServerMap = ArrayListMultimap.create();
                for (Map row : rows) {
                    long allianceId = ((Number) row.get("id")).longValue();
                    int serverId = ((Number) row.get("server_id")).intValue();
                    alliServerMap.put(serverId, allianceId);
                }
                ArrayListMultimap<Long, Long> alliUserMap = ArrayListMultimap.create();
                alliServerMap.asMap().forEach((serverId, allianceIds) -> {
                    String s = LoadType.load_alliance_member.sql + "(" + Joiner.on(",").join(allianceIds.toArray()) + ")";
                    List<Map> r = DatabaManager.getDBTool(serverId, isLocal()).getList(s, new Object[0]);
                    for (Map row : r) {
                        long allianceId = ((Number) row.get("alliance_id")).longValue();
                        long userId = ((Number) row.get("user_id")).longValue();
                        alliUserMap.put(allianceId, userId);
                    }
                });
                Set<Long> allUserId = Sets.newHashSet();
                alliUserMap.asMap().forEach((allianceId, userIds) -> {
                    int count = 0;
                    for (Long userId : userIds) {
                        if (this.userFilter.contains(userId)) {
                            continue;
                        }
                        allUserId.add(userId);
                        if (++count >= this.limit) {
                            break;
                        }
                    }
                });
                sql = LoadType.load_by_user_id.sql + "(" + Joiner.on(",").join(allUserId.toArray()) + ")";
                sql = sql + " AND city_level >= 19";
                break;
            }
        }
        if (StringUtils.isBlank(sql)) {
            return;
        }
        List<Map> rows = sso.getList(sql, sqlParams);
        for (Map row : rows) {
            long userId = ((Number) row.get("id")).longValue();
            if (this.userFilter.contains(userId)) {
                continue;
            }
            int serverId = ((Number) row.get("server_id")).intValue();
            String authKey = row.get("auth_key").toString();
            UserData user = new UserData();
            user.setId(userId);
            user.setServerId(serverId);
            user.setAuthKey(authKey);
            sysData.register(user, isLocal());
        }
    }

    void loadByCount(SysData sysData) {
        JdbcDBTool sso = DatabaManager.getDBTool(DatabaManager.SSO.id(), isLocal());
        String sql = "select id, server_id, auth_key from user_account limit ?";
        List<Map> rows = sso.getList(sql, new Object[] {this.count});
        for (Map row : rows) {
            long userId = ((Number) row.get("id")).longValue();
            String authKey = row.get("auth_key").toString();
            UserData user = new UserData();
            user.setId(userId);
            user.setAuthKey(authKey);
            sysData.register(user, isLocal());
        }
    }

    void loadById(SysData sysData) {
        JdbcDBTool sso = DatabaManager.getDBTool(DatabaManager.SSO.id(), isLocal());
        String sql = "select id, server_id, auth_key from user_account where id = " + Joiner.on(",").join(userIds);
        List<Map> rows = sso.getList(sql, new Object[] {});
        for (Map row : rows) {
            long userId = ((Number) row.get("id")).longValue();
            String authKey = row.get("auth_key").toString();
            UserData user = new UserData();
            user.setId(userId);
            user.setAuthKey(authKey);
            sysData.register(user, isLocal());
        }
    }
}
