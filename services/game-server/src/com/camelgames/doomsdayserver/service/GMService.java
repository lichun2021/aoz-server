package com.camelgames.doomsdayserver.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameEnums.GmWhiteUserType;
import com.camelgames.doomsdayserver.GameEnums.SimWhiteUserType;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.messages.view.ViewWhiteList;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Lists;

public class GMService {

    public static GMService instance;

    public GMService() {
        instance = this;
    }

    private String global_name_mod_ban_chat_day = "mod_ban_chat_day";
    private List<ViewWhiteList> gmWhiteList = new ArrayList<ViewWhiteList>();
    private Map<String, String> globalConf = new HashMap<String, String>();
    private List<ViewWhiteList> simWhiteList = new ArrayList<ViewWhiteList>();

    public void load() {
        loadGlobalConf();
        loadGmWhiteList();
        loadSimulatorWhiteList();
    }
    
    @SuppressWarnings("unchecked")
    private void loadSimulatorWhiteList() {
        try {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
            String sql = "select * from sim_whitelist";
            List<ViewWhiteList> list = (List<ViewWhiteList>) dbTool.getJdbcTemplate().query(sql, new Object[] {}, new ResultSetExtractor() {

                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<ViewWhiteList> resList = Lists.newArrayList();
                    while (rs.next()) {
                        ViewWhiteList whiteUser = new ViewWhiteList();
                        whiteUser.id = rs.getLong("id");
                        whiteUser.userId = rs.getLong("user_id");
                        whiteUser.deviceId = rs.getString("device_id");
                        whiteUser.name = rs.getString("name");
                        whiteUser.status = rs.getInt("status");
                        resList.add(whiteUser);
                    }
                    return resList;
                }
            });
            simWhiteList = list;
            LoggerService.debug("load simulator whitelist size:" + gmWhiteList.size());
        } catch (Exception e) {
            LoggerService.error("load simulator whitelist from activity.sim_whitelist error", e);
        }
    }

    @SuppressWarnings("unchecked")
    private void loadGmWhiteList() {
        try {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
            String sql = "select * from gm_whitelist";
            List<ViewWhiteList> list = (List<ViewWhiteList>) dbTool.getJdbcTemplate().query(sql, new Object[] {}, new ResultSetExtractor() {

                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<ViewWhiteList> resList = Lists.newArrayList();
                    while (rs.next()) {
                        ViewWhiteList whiteUser = new ViewWhiteList();
                        whiteUser.id = rs.getLong("id");
                        whiteUser.userId = rs.getLong("user_id");
                        whiteUser.deviceId = rs.getString("device_id");
                        whiteUser.name = rs.getString("name");
                        whiteUser.status = rs.getInt("status");
                        resList.add(whiteUser);
                    }
                    return resList;
                }
            });
            gmWhiteList = list;
            LoggerService.debug("load gm whitelist size:" + gmWhiteList.size());
        } catch (Exception e) {
            LoggerService.error("load gm whitelist from activity.gm_whitelist error", e);
        }
    }

    @SuppressWarnings("unchecked")
    private void loadGlobalConf() {
        try {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getActivityDBTool();
            String sql = "select * from var_field";
            Map<String, String> map = (Map<String, String>) dbTool.getJdbcTemplate().query(sql, new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    Map<String, String> map = new HashMap<String, String>();
                    while (rs.next()) {
                        map.put(rs.getString("field_name"), rs.getString("field_value"));
                    }
                    return map;
                }
            });
            globalConf = map;
            LoggerService.debug("load global config success:" + JsonUtils.toString(globalConf));
        } catch (Exception e) {
            LoggerService.error("load global config from activity.var_field error", e);
        }
    }


    public boolean isChatWhiteUser(UserInfo user) {
        if (user == null) {
            return false;
        }
        for (ViewWhiteList whiteUser : gmWhiteList) {
            if (whiteUser.status == GmWhiteUserType.chat.id() && user.getId() == whiteUser.userId) {
                return true;
            }

        }
        return false;
    }
    
    public boolean isSimulatorWhiteUser(UserInfo user, SimWhiteUserType type) {
        if (user == null) {
            return false;
        }
        for (ViewWhiteList whiteUser : simWhiteList) {
            if (user.getId() == whiteUser.userId) {
                if (whiteUser.status == type.id() || whiteUser.status == SimWhiteUserType.all.id()) {
                    return true;
                }
            }
        }
        return false;
    }

    public int getUserWhiteStatus(UserInfo user) {
        int status = 0;
        if (isChatWhiteUser(user)) {
            status = status | (1 << GmWhiteUserType.chat.id());
        }
        return status;
    }

    public int getGMBanChatTime() {
        try {
            if (this.globalConf.containsKey(this.global_name_mod_ban_chat_day)) {
                return Integer.parseInt(this.globalConf.get(this.global_name_mod_ban_chat_day)) * 24 * 3600;
            }
        } catch (Exception e) {
        }
        return 3 * 24 * 3600;
    }
}
