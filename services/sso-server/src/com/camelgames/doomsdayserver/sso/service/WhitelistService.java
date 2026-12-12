package com.camelgames.doomsdayserver.sso.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.doomsdayserver.sso.Time;
import com.camelgames.doomsdayserver.sso.bean.UserAccount;
import com.camelgames.messages.view.ViewWhiteList;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.code.yanf4j.util.ConcurrentHashSet;

public class WhitelistService {
    public static WhitelistService instance;
    protected JdbcDBTool dbTool;
    protected List<ViewWhiteList> whiteList = new CopyOnWriteArrayList<ViewWhiteList>();
    ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    protected ConcurrentHashSet<String> badIdfaSet = new ConcurrentHashSet<>();

    public void init() {
        load();
        executor.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                load();
            }
        }, 0, Time.Minute / 2, TimeUnit.MILLISECONDS);
    }

    public void load() {
        List<ViewWhiteList> newList = this.loadAllWhiteList();
        whiteList = newList;
        LoggerService.debug("load white list size={}", whiteList.size());

        List<String> badIdfaList = (List<String>) dbTool.getJdbcTemplate().queryForList("select idfa from bad_idfa", String.class);
        ConcurrentHashSet<String> set = new ConcurrentHashSet<>(badIdfaList);
        this.badIdfaSet = set;
    }

    public List<ViewWhiteList> getWhiteList() {
        return whiteList;
    }

    public WhitelistService() {
        instance = this;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    private List<ViewWhiteList> loadAllWhiteList() {
        @SuppressWarnings("unchecked")
        List<ViewWhiteList> whiteList = (List<ViewWhiteList>) dbTool.getJdbcTemplate().query("select * from whitelist a", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<ViewWhiteList> list = new ArrayList<ViewWhiteList>();
                while (rs.next()) {
                    ViewWhiteList wl = new ViewWhiteList();
                    wl.id = rs.getLong("id");
                    wl.userId = rs.getLong("user_id");
                    wl.name = rs.getString("name");
                    wl.deviceId = rs.getString("device_id");
                    wl.ip = rs.getString("ip");
                    wl.status = rs.getInt("status");
                    list.add(wl);
                }
                return list;
            }
        });
        return whiteList;
    }

    public ViewWhiteList getViewWhiteList(long userId, String userName, String deviceId, String ip) {
        for (ViewWhiteList whiteUser : whiteList) {
            if (userId > 0 && whiteUser.userId > 0 && userId == whiteUser.userId) {
                return whiteUser;
            }
            if (!StringUtils.isEmpty(userName) && !StringUtils.isEmpty(whiteUser.name) && StringUtils.equals(userName, whiteUser.name)) {
                return whiteUser;
            }
            if (!StringUtils.isEmpty(deviceId) && !StringUtils.isEmpty(whiteUser.deviceId) && StringUtils.equals(deviceId, whiteUser.deviceId)) {
                return whiteUser;
            }
            if (!StringUtils.isEmpty(ip) && !StringUtils.isEmpty(whiteUser.ip) && StringUtils.equals(ip, whiteUser.ip)) {
                return whiteUser;
            }
        }
        return null;
    }

    public ViewWhiteList getWhitList(String deviceId, String ip) {
        return getViewWhiteList(0, null, deviceId, ip);
    }

    public ViewWhiteList getWhitList(UserAccount account) {
        return getViewWhiteList(account.getId(), account.getName(), account.getLoginDeviceId(), null);
    }

    public ViewWhiteList getWhitList(UserAccount account, String ip) {
        return getViewWhiteList(account.getId(), account.getName(), account.getLoginDeviceId(), ip);
    }

    public boolean isBadIdfa(String idfa) {
        if (StringUtils.isEmpty(idfa)) {
            return true;
        } else {
            return this.badIdfaSet.contains(idfa.trim());
        }
    }
}
