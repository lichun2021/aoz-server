package com.camelgames.slg.gmtools.thread;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.Constants.GameServerStatus;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.log.LoggerService;
import commontools.OneapmAlert;

public class AutoOpenNewServer extends TransactionScheduleEvent {
    static Map<Integer, Integer> checkCountMap = new HashMap<Integer, Integer>();

    public AutoOpenNewServer() {

    }

    @Override
    public Object exec() {

        try {
            if (Constants.isMainManager()) {
                LoggerService.debug("start auto open server......");
                checkAndOpenServer();
                LoggerService.debug("end auto open server......");

            }
            return null;
        } catch (Exception e) {
            lastError = e;
            LoggerService.logError("end auto open server......", e);
        }
        return null;

    }

    public String getName() {
        return "AutoOpenNewServer";
    }

    public void checkAndOpenServer() throws Exception {
        List<Integer> types = Constants.getAutoOpenServerType();
        for (Integer type : types) {
            Integer suggestServer = getSuggestServer(type);
            Integer limit = getServerUserLimit(type);
            Integer validUserCount = getSuggestServerValidUser(suggestServer);
            LoggerService.info("check auto open server type=" + type + " suggestServer=" + suggestServer + " user limit=" + limit + " current user=" + validUserCount);
            if (validUserCount >= limit) {
                if (checkCountMap.containsKey(suggestServer) && checkCountMap.get(suggestServer) > 1) {
                    Integer minHaddenServer = getMinHiddenServer();
                    LoggerService.info("check auto open server check alart type=" + type + " suggestServer=" + suggestServer + " user limit=" + limit + " current user=" + validUserCount
                            + " new Server=" + minHaddenServer);
                    if (minHaddenServer != null) {
                        boolean filter_chat = type > 0;
                     //   GameUserService.instance.openNewServer(Constants.default_working_id, minHaddenServer, type, true, filter_chat);
                        LoggerService.info("check auto open server type=" + type + " suggestServer=" + suggestServer + " user limit=" + limit + " current user=" + validUserCount + " new Server="
                                + minHaddenServer);
                       new OneapmAlert().alert("server"+minHaddenServer, "server"+minHaddenServer, "the server "+suggestServer+" user is full,open new server "+minHaddenServer, 2);

                    }
                }else{
                    LoggerService.info("check auto open server type=" + type + " suggestServer=" + suggestServer + " user limit=" + limit + " current user=" + validUserCount + " check count="
                            + checkCountMap.get(suggestServer));
                    if(checkCountMap.containsKey(suggestServer)){
                        checkCountMap.put(suggestServer, checkCountMap.get(suggestServer) +1);
                    }else{
                        checkCountMap.put(suggestServer, 1);
                    }
                }
                break;
            }

        }

    }

    public Integer getSuggestServer(int serverType) throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(Constants.getDefaultWorkingGroup());

        String sql = "select * from server_info where is_open =1 and is_cn_group=?";
        Integer suggerServerId = (Integer) jdbcTemplate.query(sql, new Object[] { serverType }, new ResultSetExtractor() {
            @Override
            public Integer extractData(ResultSet rs) throws SQLException, DataAccessException {

                if (rs.next()) {
                    return rs.getInt("id");

                }
                return null;
            }
        });
        return suggerServerId;
    }

    public Integer getServerUserLimit(int serverType) throws Exception {
        JdbcTemplate jdbcTemplate = CustomQueryGroupManager.instance.getActivityDbTemplate();

        String sql = "select * from new_server_user_limit where  server_type=?";
        Integer limit = (Integer) jdbcTemplate.query(sql, new Object[] { serverType }, new ResultSetExtractor() {
            @Override
            public Integer extractData(ResultSet rs) throws SQLException, DataAccessException {

                if (rs.next()) {
                    return rs.getInt("max_limit");
                }
                return null;
            }
        });
        return limit;

    }

    private int getSuggestServerValidUser(int serverId) throws Exception {
        int validCount = 0;
        JdbcTemplate jdbcTemplate = CustomQueryGroupManager.instance.getGameServerDataDbTemplate(serverId);
        validCount = jdbcTemplate.queryForInt("select count(distinct ip) from user_info_ext,user_info where user_info.id=user_info_ext.id ;");
        return validCount;
    }

    public Integer getMinHiddenServer() throws Exception {
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(Constants.getDefaultWorkingGroup());

        String sql = "select min(id) from server_info where is_open =0 and status=?";
        Integer minHaddenServer = (Integer) jdbcTemplate.query(sql, new Object[] { GameServerStatus.STATUS_HIDDEN.getCode() }, new ResultSetExtractor() {
            @Override
            public Integer extractData(ResultSet rs) throws SQLException, DataAccessException {

                if (rs.next()) {
                    return rs.getInt("id");

                }
                return null;
            }
        });
        return minHaddenServer;
    }
}
