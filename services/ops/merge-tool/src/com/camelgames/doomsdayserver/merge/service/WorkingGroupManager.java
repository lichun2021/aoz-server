package com.camelgames.doomsdayserver.merge.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.doomsdayserver.merge.bean.workingservers.GameServer;
import com.camelgames.doomsdayserver.merge.bean.workingservers.ServerBase;
import com.camelgames.doomsdayserver.merge.bean.workingservers.SsoServer;
import com.camelgames.doomsdayserver.merge.bean.workingservers.WorkingGroup;
import com.camelgames.doomsdayserver.merge.bean.workingservers.WorkingGroupConfigKeyConstants;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;

import sun.misc.BASE64Decoder;

public class WorkingGroupManager {
    public List<WorkingGroup> workingGroups;
    public static int working_root_id = 1;
    public static WorkingGroupManager instance;
    JdbcDBTool dbTool;
    protected String activitySchema = "activity";

    public String getActivitySchema() {
        return activitySchema;
    }

    public void setActivitySchema(String activitySchema) {
        this.activitySchema = activitySchema;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public WorkingGroupManager() {
        instance = this;
    }

    public void load() {
        this.workingGroups = getLastDBConfigFromDB();
    }

    public WorkingGroup getWorkingGroup(int groupId) {
        for (WorkingGroup item : this.workingGroups) {
            if (item.getGroupId() == groupId) {
                return item;
            }
        }
        return null;
    }

    public GameServer getGameServer(int groupId, int serverId) {
        WorkingGroup workingGroup = getWorkingGroup(groupId);
        for (GameServer gameServer : workingGroup.getGameServers()) {
            if (gameServer.gameServerId == serverId) {
                return gameServer;
            }
        }
        return null;
    }

    public List<GameServer> getGameServers(int groupId) {
        WorkingGroup workingGroup = getWorkingGroup(groupId);
        return workingGroup.getGameServers();
    }

    public SsoServer getSsoServer(int groupId) {
        WorkingGroup workingGroup = getWorkingGroup(groupId);
        return workingGroup.getSsoServer();
    }

    public List<WorkingGroup> getLastDBConfigFromDB() {
        try {
            String dbConfigStr = (String) dbTool.getJdbcTemplate().query("select  *  from " + activitySchema + ".gs_db_confs order by id desc limit 1",
                    new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    String dbconfigData = null;
                    if (rs.next()) {
                        dbconfigData = rs.getString("data");

                    }
                    return dbconfigData;
                }
            });
            if (dbConfigStr == null) {
                return null;
            }
            String resultData = dbConfigStr.contains("{") ? dbConfigStr : new String(new BASE64Decoder().decodeBuffer(dbConfigStr));
            System.out.println(resultData);
            Map resultMap = JsonUtils.fromStringToMap(resultData);
            List<Map> data = (List<Map>) resultMap.get("result");
            List<WorkingGroup> ret = new ArrayList<WorkingGroup>();
            for (Map dataItem : data) {
                WorkingGroup workingGroup = WorkingGroup.fromMap(dataItem);
                ret.add(workingGroup);
                if (workingGroup.getGroupId() == working_root_id) {
                    initOtherDBJdbc(workingGroup);

                }
            }

            return ret;

        } catch (Exception e) {
            LoggerService.error("load server dbconfigs data error ", e);
            return null;
        }
    }

    private void initOtherDBJdbc(WorkingGroup workingGroup) {
        if (workingGroup.activityServer != null) {
            DBManager.instance.addOtherDBNode(WorkingGroupConfigKeyConstants.activityServer, workingGroup.activityServer.getDataDbConfig().getDbUrl(), workingGroup.activityServer.getDataDbConfig()
                    .getUser(), workingGroup.activityServer.getDataDbConfig().getPassword());
        }

        if (workingGroup.allianceWarServers != null && (workingGroup.allianceWarServers.size() > 0)) {
            ServerBase server = workingGroup.allianceWarServers.get(0);
            DBManager.instance.addOtherDBNode(WorkingGroupConfigKeyConstants.alliancewarServers, server.getDataDbConfig().getDbUrl(), server.getDataDbConfig().getUser(), server.getDataDbConfig()
                    .getPassword());
        }
        if (workingGroup.legendServers != null && (workingGroup.legendServers.size() > 0)) {
            ServerBase server = workingGroup.legendServers.get(0);
            DBManager.instance.addOtherDBNode(WorkingGroupConfigKeyConstants.legend_war_servers, server.getDataDbConfig().getDbUrl(), server.getDataDbConfig().getUser(), server.getDataDbConfig()
                    .getPassword());
        }
        if (workingGroup.kingdomwarServers != null && (workingGroup.kingdomwarServers.size() > 0)) {
            ServerBase server = workingGroup.kingdomwarServers.get(0);
            DBManager.instance.addOtherDBNode(WorkingGroupConfigKeyConstants.kingdomwarServers, server.getDataDbConfig().getDbUrl(), server.getDataDbConfig().getUser(), server.getDataDbConfig()
                    .getPassword());
        }
        if (workingGroup.championServers != null && (workingGroup.championServers.size() > 0)) {
            ServerBase server = workingGroup.championServers.get(0);
            DBManager.instance.addOtherDBNode(WorkingGroupConfigKeyConstants.championServers, server.getDataDbConfig().getDbUrl(), server.getDataDbConfig().getUser(), server.getDataDbConfig()
                    .getPassword());
        }
    }

}
