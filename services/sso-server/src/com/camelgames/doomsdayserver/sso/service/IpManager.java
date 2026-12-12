package com.camelgames.doomsdayserver.sso.service;

import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.doomsdayserver.sso.Time;
import com.camelgames.storage.mysql.JdbcDBTool;

public class IpManager {
    public static IpManager instance;
    protected JdbcDBTool dbTool;

    public IpManager() {
        instance = this;
    }

    public boolean checkCreateIp(String ip) {
        if (SystemConfigService.instance.getIpAccountLimit().contains(ip)) {
            return true;
        }
        if (isValidIp(ip)) {
            if (getIpDayCount(ip) > SystemConfigService.instance.getIpDayUserLimit()) {
                return false;
            }
            if (getIpTotalCount(ip) > SystemConfigService.instance.getIpTotalUserLimit()) {
                return false;
            }
        }
        return true;
    }

    public void recordIp(String ip, String countryCode, long userId, int serverId) {
        if (isValidIp(ip)) {
            String currentIp = getUserIp(userId);
            if (StringUtils.isEmpty(currentIp)) {
                dbTool.getJdbcTemplate().update("insert into ip_count(ip, ip_country_code, time, user_id, server_id) value(?,?,?,?,?)", new Object[] { ip, countryCode, Time.nowInt(), userId, serverId });
            } else {
                dbTool.getJdbcTemplate().update("update ip_count set ip = ?, ip_country_code = ?, time = ?, server_id = ? where user_id = ?", new Object[] { ip, countryCode, Time.nowInt(), serverId, userId });
            }
        }
    }

    public String getUserIp(long userId) {
        String ip = (String) dbTool.getJdbcTemplate().query("select ip from ip_count where user_id = ? order by time desc limit 1", new Object[] { userId }, new ResultSetExtractor() {

            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if (rs.next()) {
                    return rs.getString("ip");
                } else {
                    return null;
                }
            }

        });
        return ip;
    }

    public String[] getUserIpAndCountryCode(long userId) {
        String[] ipAndCountry = (String[]) dbTool.getJdbcTemplate().query(
                "select ip, ip_country_code from ip_count where user_id = ? order by time desc limit 1",
                new Object[] { userId },
                new ResultSetExtractor() {

                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        if (rs.next()) {
                            return new String[] { rs.getString("ip"), rs.getString("ip_country_code") };
                        } else {
                            return new String[] { null, null };
                        }
                    }

                });
        return ipAndCountry;
    }

    public static IpManager getInstance() {
        return instance;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public int getIpDayCount(String ip) {
        if (!isValidIp(ip)) {
            return 0;
        } else {
            return dbTool.getJdbcTemplate().queryForInt("select count(distinct user_id) from ip_count where ip=? and from_unixtime(time,'%y%m%d')=from_unixtime(?,'%y%m%d')",
                    new Object[] { ip, Time.nowInt() });
        }
    }

    public int getIpTotalCount(String ip) {
        if (!isValidIp(ip)) {
            return 0;
        } else {
            return dbTool.getJdbcTemplate().queryForInt("select count(distinct user_id) from ip_count where ip=?", new Object[] { ip });
        }
    }

    public boolean isValidIp(String ip) {
        return !(StringUtils.equals("0.0.0.0", ip) || StringUtils.equals("127.0.0.1", ip));
    }
}
