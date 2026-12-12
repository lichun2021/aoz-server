package com.camelgames.slg.gmtools.service;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.AccountWhitelist;
import com.camelgames.slg.gmtools.bean.configs.ChannelAccountWhitelist;
import com.camelgames.slg.gmtools.bean.configs.ChannelWhitelist;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.WorkingGroup;
import com.camelgames.tools.ServerUtility;

public class WhitelistService {
    public static WhitelistService instance = new WhitelistService();

    public List<ChannelWhitelist> getChannelWhitelist(int groupId) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);

        List<ChannelWhitelist> ret = (List<ChannelWhitelist>) jdbc.query("select * from whitelist_channel", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<ChannelWhitelist> list = new ArrayList<ChannelWhitelist>();
                while (rs.next()) {
                    ChannelWhitelist item = new ChannelWhitelist();
                    item.setId(rs.getInt("id"));
                    item.setChannelName(rs.getString("channel_name"));
                    list.add(item);
                }
                return list;
            }
        });
        return ret;
    }

    public void addChannelWhitelist(int groupId, String channel) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        jdbc.update("insert whitelist_channel(channel_name) value(?)", new Object[] { channel });
        syncToSSO(groupId);
    }

    public void deleteChannelWhitelist(int groupId, int id) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        jdbc.update("delete from whitelist_channel where id=?", new Object[] { id });
        syncToSSO(groupId);
    }

    public List<Map> getIpWhitelist(int groupId) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);

        List<Map> ret = (List<Map>) jdbc.query("select * from whitelist_ip", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> list = new ArrayList<Map>();
                while (rs.next()) {
                    Map item = new HashMap();
                    item.put("ip", rs.getString("ip"));
                    list.add(item);
                }
                return list;
            }
        });
        return ret;
    }

    public void addIpWhitelist(int groupId, String ip) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        jdbc.update("insert whitelist_ip(ip) value(?)", new Object[] { ip });
        syncToSSO(groupId);
    }

    public void deleteIpWhitelist(int groupId, String ip) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        jdbc.update("delete from whitelist_ip where ip=?", new Object[] { ip });
        syncToSSO(groupId);
    }

    public List<ChannelAccountWhitelist> getChannelAccountWhitelist(int groupId) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);

        List<ChannelAccountWhitelist> ret = (List<ChannelAccountWhitelist>) jdbc.query("select * from whitelist_account", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<ChannelAccountWhitelist> list = new ArrayList<ChannelAccountWhitelist>();
                while (rs.next()) {
                    ChannelAccountWhitelist item = new ChannelAccountWhitelist();
                    item.setId(rs.getInt("id"));
                    item.setChannelName(rs.getString("channel_name"));
                    item.setChannelUserId(rs.getString("channel_user_id"));
                    item.setEmail(rs.getString("email"));
                    list.add(item);
                }
                return list;
            }
        });

        return ret;
    }

    public List<AccountWhitelist> getAccountWhitelist(int groupId) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        final WorkingGroup workingGroup = WorkingGroupManager.instance.getWorkingGroup(groupId);
        List<AccountWhitelist> ret = (List<AccountWhitelist>) jdbc.query("select * from whitelist", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<AccountWhitelist> list = new ArrayList<AccountWhitelist>();
                while (rs.next()) {
                    AccountWhitelist item = new AccountWhitelist();
                    item.setId(rs.getInt("id"));
                    item.setServerId(rs.getInt("server_id"));
                    item.setNickName(rs.getString("nickname"));
                    for (GameServer gameServer : workingGroup.getGameServers()) {
                        if (gameServer.getGameServerId() == item.getServerId()) {
                            item.setServerName(gameServer.getName());
                        }
                    }
                    list.add(item);
                }
                return list;
            }
        });

        return ret;
    }

    public void addChannelAccountWhitelist(int groupId, String email, String channelUserId, String channel) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        jdbc.update("insert whitelist_account(email, channel_user_id, channel_name) value(?,?,?)", new Object[] { email, channelUserId, channel });
        syncToSSO(groupId);
    }

    public void deleteChannelAccountWhitelist(int groupId, int id) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        jdbc.update("delete from whitelist_account where id=?", new Object[] { id });
        syncToSSO(groupId);
    }

    public void addAccountWhitelist(int groupId, int serverId, String nickName) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        jdbc.update("insert whitelist(server_id, nickname) value(?,?)", new Object[] { serverId, nickName });
        syncToSSO(groupId);
    }

    public void deleteAccountWhitelist(int groupId, int id) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        jdbc.update("delete from whitelist where id=?", new Object[] { id });
        syncToSSO(groupId);
    }

    public void addSLGWhitelist(int groupId, long userId, String userName,String deviceId,String ip,int status) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        jdbc.update("insert whitelist(user_id, name, device_id,ip, status) value(?,?,?,?,?)", new Object[] { userId, userName,deviceId,ip,status });
        syncToSSO(groupId);
    }
    public void updateSLGWhitelist(int groupId,int id, long userId, String userName,String deviceId,String ip,int status) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        jdbc.update("update whitelist set user_id=?, name=?, device_id=?,ip=?, status=? where id=?", new Object[] { userId, userName,deviceId,ip,status,id });
        syncToSSO(groupId);
    }
    public void deleteSLGWhitelist(int groupId, int id) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        jdbc.update("delete from whitelist where id=?", new Object[] { id });
        syncToSSO(groupId);
    }
    
    public List<Map> getSLGWhitelist(int groupId) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(groupId);
        final WorkingGroup workingGroup = WorkingGroupManager.instance.getWorkingGroup(groupId);
        List<Map> ret = (List<Map>) jdbc.query("select * from whitelist", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> list = new ArrayList<Map>();
                while (rs.next()) {
                    Map item = new HashMap();
                    item.put("id",rs.getInt("id"));
                    item.put("name",rs.getString("name"));
                    item.put("user_id",rs.getLong("user_id"));
                    item.put("device_id",rs.getString("device_id"));
                    item.put("ip",rs.getString("ip"));
                    item.put("status",rs.getInt("status"));
                     
                    list.add(item);
                }
                return list;
            }
        });

        return ret;
    }
    public void syncToSSO(int workingGroupId) {
        WorkingGroup workingGroup = WorkingGroupManager.instance.getWorkingGroup(workingGroupId);
        String host = workingGroup.getSsoServer().getUrl();
        ServerUtility.call(host, "/api2/ssoReload", null);
    }
    
    public void addGMWhitelist(int groupId, long userId, String userName,String deviceId,int status) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        jdbc.update("insert gm_whitelist(user_id, name, device_id, status) value(?,?,?,?)", new Object[] { userId, userName,deviceId,status });
        syncToSSO(groupId);
    }
    public void updateGMWhitelist(int groupId,int id, long userId, String userName,String deviceId,int status) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        jdbc.update("update gm_whitelist set user_id=?, name=?, device_id=?, status=? where id=?", new Object[] { userId, userName,deviceId,status,id });
        syncToSSO(groupId);
    }
    public void deleteGMWhitelist(int groupId, int id) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        jdbc.update("delete from gm_whitelist where id=?", new Object[] { id });
        syncToSSO(groupId);
    }
    
    public List<Map> getGMWhitelist(int groupId) throws Exception {
        JdbcTemplate jdbc = WorkingGroupManager.instance.getWorkingGroupActivityDbTemplate(groupId);
        final WorkingGroup workingGroup = WorkingGroupManager.instance.getWorkingGroup(groupId);
        List<Map> ret = (List<Map>) jdbc.query("select * from gm_whitelist", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> list = new ArrayList<Map>();
                while (rs.next()) {
                    Map item = new HashMap();
                    item.put("id",rs.getInt("id"));
                    item.put("name",rs.getString("name"));
                    item.put("user_id",rs.getLong("user_id"));
                    item.put("device_id",rs.getString("device_id"));
                    item.put("status",rs.getInt("status"));
                     
                    list.add(item);
                }
                return list;
            }
        });

        return ret;
    }
    public List<Map> getZonelist() throws Exception {
        JdbcTemplate jdbc = CustomQueryGroupManager.instance.getSsoDbTemplate();
        List<Map> ret = (List<Map>) jdbc.query("select * from zone_config", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> list = new ArrayList<Map>();
                while (rs.next()) {
                    Map item = new HashMap();
                    item.put("id",rs.getInt("id"));
                    item.put("name",rs.getString("name"));
                    item.put("baseVersion",rs.getString("base_version"));
                    list.add(item);
                }
                return list;
            }
        });

        return ret;
    }
}
