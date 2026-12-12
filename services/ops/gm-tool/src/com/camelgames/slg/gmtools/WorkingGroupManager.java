package com.camelgames.slg.gmtools;

import java.io.UnsupportedEncodingException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.apache.commons.codec.binary.Base64;
import org.apache.commons.lang.StringUtils;
import org.springframework.context.ApplicationContext;
import org.springframework.context.support.FileSystemXmlApplicationContext;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.alibaba.fastjson.JSON;
import com.camelgames.slg.gmtools.bean.Platform;
import com.camelgames.slg.gmtools.bean.configs.ConstantsSql;
import com.camelgames.slg.gmtools.bean.configs.workingservers.ActivityServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.AllianceWarServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.ChampionServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.Channel;
import com.camelgames.slg.gmtools.bean.configs.workingservers.DbConnectConfig;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.IconServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.PaymentServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.PublicServerBase;
import com.camelgames.slg.gmtools.bean.configs.workingservers.SsoServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.WorkingGroup;
import com.camelgames.slg.gmtools.bean.configs.workingservers.Zone;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.tools.FileUtils;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;

public class WorkingGroupManager {
    public List<WorkingGroup> workingGroups;
    String deployServerUrl;
    String deployWorkingGroupQuery = "/api/get_server_group_config";
    String workingGroupJsonString = null;
    JdbcTemplate jdbcTemplate = null;
    public static int working_root_id = 1;
    private String lastUpdateServerDBConf = null;

    ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    public static WorkingGroupManager instance;

    public WorkingGroupManager() {
        instance = this;
        executor.scheduleWithFixedDelay(new Runnable() {
            @Override
            public void run() {
                try {
                    update();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, 1000, 60000, TimeUnit.MILLISECONDS);
    }

    private void update() {
        String result = null;
        if (!StringUtils.isEmpty(deployServerUrl) && (Constants.isMainManager() || Constants.isTest())) {
            result = ServerUtility.call(deployServerUrl, deployWorkingGroupQuery);
        }
        // LoggerService.debug("load workingGroup :"+result);
        if (result != null && result.contains("\"success\":true")) {
            if (!StringUtils.equals(workingGroupJsonString, result)) {
                Map resultMap = JsonUtils.fromStringToMap(result);
                List<Map> data = (List<Map>) resultMap.get("result");
                workingGroups = buildWorkGroupList(data);
                workingGroupJsonString = result;
                if (Constants.isMainManager()) {
                    saveWorkingGroupConfig(result);
                }
                // LoggerService.debug(workingGroupJsonString);
                LoggerService.debug("load workingGroup success");
            }
            if (Constants.isMainManager()) {
                updateGSDBConfig(result);
            }
        } else {
            result = loadLastWorkingGroupConfig();
            Map resultMap = JsonUtils.fromStringToMap(result);
            List<Map> data = (List<Map>) resultMap.get("result");
            workingGroups = buildWorkGroupList(data);
            workingGroupJsonString = result;
            // LoggerService.logError("load workingGroup error rsult={}", new
            // Object[] {result});
        }
    }

    protected void saveWorkingGroupConfig(String configJson) {
         jdbcTemplate.update(ConstantsSql.save_workinggroup_config, new Object[] { System.currentTimeMillis(), configJson });
    }

    protected String loadLastWorkingGroupConfig() {
        String configStr = (String) jdbcTemplate.query(ConstantsSql.load_last_workinggroup_config, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    return rs.getString("data");

                }
                return null;
            }
        });
        return configStr;
    }

    public void setDeployServerUrl(String deployServerUrl) {
        this.deployServerUrl = deployServerUrl;
    }

    public String getDeployServerUrl() {
        return deployServerUrl;
    }

    private List<WorkingGroup> buildWorkGroupList(List<Map> data) {
        List<WorkingGroup> ret = new ArrayList<WorkingGroup>();
        for (Map dataItem : data) {
            WorkingGroup workingGroup = WorkingGroup.fromMap(dataItem);
            ret.add(workingGroup);
        }
        return ret;
    }

    public JdbcTemplate getJdbcTemplate(DbConnectConfig dbConfig) throws Exception {
        return WorkingGroupDbManager.instance.getJdbcTemplate(dbConfig);
    }

    public List<WorkingGroup> getWorkGroupList() {
        List<WorkingGroup> result = new ArrayList<WorkingGroup>();
        result.addAll(workingGroups);
        Collections.sort(result, new Comparator<WorkingGroup>() {
            @Override
            public int compare(WorkingGroup w1, WorkingGroup w2) {
                return new Integer(w2.getGroupId()).compareTo(new Integer(w1.getGroupId()));
            }
        });
        return result;
    }

    public WorkingGroup getWorkingGroup(int groupId) {
        for (WorkingGroup item : this.workingGroups) {
            if (item.getGroupId() == groupId) {
                return item;
            }
        }
        return null;
    }

    public Channel getChannel(int groupId, String channelName) {
        WorkingGroup workingGroup = getWorkingGroup(groupId);
        if (workingGroup != null) {
            for (Channel channel : workingGroup.getChannels()) {
                if (StringUtils.equals(channel.getChannelName(), channelName)) {
                    return channel;
                }
            }
        }
        return null;
    }

    /**
     * @param groupId
     * @param serverId
     * @return
     */
    public GameServer getGameServer(int groupId, int serverId) {
        WorkingGroup workingGroup = getWorkingGroup(groupId);
        for (GameServer gameServer : workingGroup.getGameServers()) {
            if (gameServer.getGameServerId() == serverId) {
                return gameServer;
            }
        }
        return null;
    }

    public List<GameServer> getGameServers(int groupId) {
        WorkingGroup workingGroup = getWorkingGroup(groupId);
        return workingGroup.getGameServers();
    }

    public List<GameServer> getGameServerByZoneId(int groupId, int zoneId) {
        List<GameServer> list = new ArrayList<GameServer>();
        WorkingGroup workingGroup = getWorkingGroup(groupId);
        for (GameServer gameServer : workingGroup.getGameServers()) {
            if (gameServer.getZoneId() == zoneId) {
                list.add(gameServer);
            }
        }
        return list;
    }

    public ActivityServer getActivityServer(int groupId) {
        WorkingGroup workingGroup = getWorkingGroup(groupId);
        return workingGroup.getActivityServer();
    }

    public SsoServer getSsoServer(int groupId) {
        WorkingGroup workingGroup = getWorkingGroup(groupId);
        return workingGroup.getSsoServer();
    }

    public PaymentServer getPaymentServer(int groupId) {
        WorkingGroup workingGroup = getWorkingGroup(groupId);
        return workingGroup.getPaymentServer();
    }

    public IconServer getIconServer(int groupId) {
        WorkingGroup workingGroup = getWorkingGroup(groupId);
        return workingGroup.getIconServer();
    }

    public JdbcTemplate getIconDbTemplate(int groupId) throws Exception {
        IconServer iconServer = getIconServer(groupId);
        return WorkingGroupDbManager.instance.getJdbcTemplate(iconServer.getDataDbConfig());
    }

    public JdbcTemplate getGameServerLogDbTemplate(int groupId, int serverId) throws Exception {
        GameServer gameServer = getGameServer(groupId, serverId);
        return WorkingGroupDbManager.instance.getJdbcTemplate(gameServer.getLogDbConfig());
    }

    public JdbcTemplate getGameServerDataDbTemplate(int groupId, int serverId) throws Exception {
        GameServer gameServer = getGameServer(groupId, serverId);
        return WorkingGroupDbManager.instance.getJdbcTemplate(gameServer.getDataDbConfig());
    }

    public String getGameServerUrl(int groupId, int serverId) {
        GameServer gameServer = getGameServer(groupId, serverId);
        return gameServer.getUrl();
    }

    public JdbcTemplate getWorkingGroupActivityDbTemplate(int groupId) throws Exception {
        ActivityServer gameServer = getActivityServer(groupId);
        return WorkingGroupDbManager.instance.getJdbcTemplate(gameServer.getDataDbConfig());
        // return WorkingGroupDbManager.instance.getJdbcTemplate(new
        // DbConnectConfig("jdbc:mysql://127.0.0.1:3306/activity_slg?useUnicode=true&characterEncoding=utf-8",
        // "root", "123456"));
    }

    public JdbcTemplate getWorkingGroupPaymentDbTemplate(int groupId) throws Exception {
        PaymentServer paymentServer = getPaymentServer(groupId);
        return WorkingGroupDbManager.instance.getJdbcTemplate(paymentServer.getDataDbConfig());
    }

    public JdbcTemplate getWorkingGroupSsoDbTemplate(int groupId) throws Exception {
        SsoServer ssoServer = getSsoServer(groupId);
        return WorkingGroupDbManager.instance.getJdbcTemplate(ssoServer.getDataDbConfig());
    }

    public Zone getZone(int groupId, int zoneId) {
        WorkingGroup workingGroup = this.getWorkingGroup(groupId);
        if (workingGroup == null) {
            return null;
        }
        for (Zone zone : workingGroup.getZones()) {
            if (zone.getId() == zoneId) {
                return zone;
            }
        }
        return null;
    }

    public JdbcTemplate getWorkingGroupIconDbTemplate(int groupId) throws Exception {
        IconServer iconServer = this.getIconServer(groupId);
        return WorkingGroupDbManager.instance.getJdbcTemplate(iconServer.getDataDbConfig());
        // return WorkingGroupDbManager.instance.getJdbcTemplate(new
        // DbConnectConfig("jdbc:mysql://127.0.0.1:3306/activity_slg?useUnicode=true&characterEncoding=utf-8",
        // "root", "123456"));
    }

    public List<Map> getZoneData(int groupId, String zoneIdString) {
        List<Map> list = new ArrayList<Map>();
        if (!StringUtils.isEmpty(zoneIdString)) {
            String[] strs = zoneIdString.split(",");
            for (int i = 0; i < strs.length; i++) {
                String zoneIdStr = strs[i];
                int zoneId = Integer.parseInt(zoneIdStr);
                Zone zone = getZone(groupId, zoneId);
                if (zone == null) {
                    continue;
                }
                String name = zone.getName();
                int id = zone.getId();
                Map data = new HashMap();
                data.put("name", name);
                data.put("id", id);
                list.add(data);
            }
        }
        return list;
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<GameServer> getServersLikeName(int groupId, String name) {
        WorkingGroup workingGroup = getWorkingGroup(groupId);
        List<GameServer> servers = workingGroup.getGameServers();
        List<GameServer> result = new ArrayList<GameServer>();
        for (GameServer server : servers) {
            if (server.getName().contains(name)) {
                result.add(server);
            }

        }
        return result;
    }

    public List<Platform> getPlatforms() {
        List<Platform> list = new ArrayList<Platform>();
        list.add(new Platform("ios", "ios"));
        list.add(new Platform("android", "android"));
        list.add(new Platform("windows", "windows"));
        return list;

    }

    public List<PublicServerBase> getChampionServers(int groupId) {
        WorkingGroup workingGroup = getWorkingGroup(groupId);
        return workingGroup.getChampionServers();
    }

    public List<PublicServerBase> getKingdomwarServers(int groupId) {
        WorkingGroup workingGroup = getWorkingGroup(groupId);
        return workingGroup.getKingdomwarServers();
    }

    public void updateGSDBConfig(String alldbConfigStr) {

        try {
            if (StringUtils.isEmpty(alldbConfigStr)) {
                LoggerService.logError("update server dbconfigs dbconfigs data error dbconfig is null ", new Object[] {});
                return;
            }
            Map resultMap = JsonUtils.fromStringToMap(alldbConfigStr);
            List<Map> data = (List<Map>) resultMap.get("result");
            Map trueMap = new HashMap();
            List<Map> serversList = new ArrayList<Map>();
            trueMap.put("result", serversList);
            for (Map map : data) {
                if ((Integer) map.get("id") == Constants.getDefaultWorkingGroup()) {
                    serversList.add(map);
                }
            }
            String dbConfigStr = JsonUtils.toString(trueMap);

            if (lastUpdateServerDBConf == null) {
                String oldDbConfigStr = getLastDBConfigFromDB();
                if (!StringUtils.isEmpty(oldDbConfigStr)) {
                    oldDbConfigStr = new String(Base64.decodeBase64(oldDbConfigStr.getBytes()));
                }
                lastUpdateServerDBConf = oldDbConfigStr;
                LoggerService.debug("update server dbconfigs new conf =" + (dbConfigStr == null ? 0 : dbConfigStr.length()) + " ol conf=" + (oldDbConfigStr == null ? 0 : oldDbConfigStr.length()));

            }
            String newConfigStr = Base64.encodeBase64String(dbConfigStr.getBytes());

            if (StringUtils.equals(lastUpdateServerDBConf, newConfigStr)) {
                LoggerService.debug("update server dbconfigs new conf == ol conf=");

                return;
            }
            // LoggerService.debug("update server dbconfigs laseddata + "+lastUpdateServerDBConf);
            // LoggerService.debug("update server dbconfigs newddata + "+newConfigStr);

            if (!StringUtils.isEmpty(newConfigStr)) {
                jdbcTemplate.update("insert into activity.gs_db_confs  (`time`, `data`) values (?,?) ", new Object[] { System.currentTimeMillis() / 1000, newConfigStr });
                lastUpdateServerDBConf = newConfigStr;
                LoggerService.debug("update server dbconfigs success ");

            } else {
                LoggerService.logError("update server dbconfigs error,new conf after decode is null ", new Object[] {});

            }

        } catch (Exception e) {
            LoggerService.logError("update server dbconfigs data error ", e);
        }

    }

    public String getLastDBConfigFromDB() {
        try {
            String dbConfigStr = (String) jdbcTemplate.query("select  *  from activity.gs_db_confs order by id desc limit 1", new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    String dbconfigData = null;
                    if (rs.next()) {
                        dbconfigData = rs.getString("data");

                    }
                    return dbconfigData;
                }
            });

            return dbConfigStr;
        } catch (Exception e) {
            LoggerService.logError("load server dbconfigs data error ", e);
            return null;
        }
    }

    private List<GameServer> getGameServerByType(int groupId, int type) {
        List<GameServer> serverList = getGameServers(groupId);
        List<GameServer> resultList = new ArrayList<GameServer>();
        for (GameServer gs : serverList) {
            if (gs.getGameServerId() > 0 && gs.getGameServerType() == type) {
                resultList.add(gs);
            }
        }
        return resultList;

    }

    public List<Integer> getUSGameServerId(int groupId) {
        List<GameServer> serverList = getGameServerByType(groupId, 0);
        List<Integer> ids = new ArrayList<Integer>();
        for (GameServer gs : serverList) {
            ids.add(gs.getGameServerId());
        }
        return ids;
    }

    public List<Integer> getCNGameServerId(int groupId) {
        List<GameServer> serverList = getGameServerByType(groupId, 1);
        List<Integer> ids = new ArrayList<Integer>();
        for (GameServer gs : serverList) {
            ids.add(gs.getGameServerId());
        }
        return ids;
    }

    public List<Integer> getTaiqiGameServerId(int groupId) {
        List<GameServer> taiqiList = new ArrayList<GameServer>();
        List<GameServer> serverList = getGameServerByType(groupId, 2);
        taiqiList.addAll(serverList);
        serverList = getGameServerByType(groupId, 3);
        taiqiList.addAll(serverList);
        serverList = getGameServerByType(groupId, 4);
        taiqiList.addAll(serverList);
        List<Integer> ids = new ArrayList<Integer>();
        for (GameServer gs : taiqiList) {
            ids.add(gs.getGameServerId());
        }
        return ids;
    }

    public AllianceWarServer getAllianceWarServer(int groupId) {
        WorkingGroup workingGroup = getWorkingGroup(groupId);
        return workingGroup.getAllianceWarServers().get(0);
    }

    public JdbcTemplate getAllianceWarDBTemplate(int groupId) throws Exception {
        AllianceWarServer alliServer = getAllianceWarServer(groupId);
        return WorkingGroupDbManager.instance.getJdbcTemplate(alliServer.getDataDbConfig());
    }

    public PublicServerBase getRaceServer(int groupId) {
        WorkingGroup workingGroup = getWorkingGroup(groupId);
        return workingGroup.getChampionServers().get(0);
    }

    public JdbcTemplate getRaceDBTemplate(int groupId) throws Exception {
        PublicServerBase raceServer = getRaceServer(groupId);
        return WorkingGroupDbManager.instance.getJdbcTemplate(raceServer.getDataDbConfig());
    }

    public JdbcTemplate getKingdomwarDBTemplate(int groupId) throws Exception {
        PublicServerBase kingdomServer = getKingdomwarServers(groupId).get(0);
        return WorkingGroupDbManager.instance.getJdbcTemplate(kingdomServer.getDataDbConfig());
    }

    public JdbcTemplate getActivityDBTemplate(int groupId) throws Exception {
        ActivityServer activityServer = getActivityServer(groupId);
        return WorkingGroupManager.instance.getJdbcTemplate(activityServer.getDataDbConfig());
    }

    public String getDeployWorkingGroupQuery() {
        return deployWorkingGroupQuery;
    }

    public void setDeployWorkingGroupQuery(String deployWorkingGroupQuery) {
        this.deployWorkingGroupQuery = deployWorkingGroupQuery;
    }

    public static void main(String[] args) {
        System.out.println(new String(Base64.decodeBase64("eyJyZXN1bHQiOlt7InNzb19zZXJ2ZXIiOnsiZGF0YV9kYl9wYXNzd29yZCI6IlBTY1g1aHRPYjNseCIsImRhdGFfZGJfdXJsIjoiamRiYzpteXNxbDpcL1wvdGhyb25lLXNzby5jbHVzdGVyLWNmbHAwb2FmY256Zy51cy13ZXN0LTIucmRzLmFtYXpvbmF3cy5jb206NTMwNlwvdGhyb25lX3Nzbz91c2VVbmljb2RlPXRydWUmY2hhcmFjdGVyRW5jb2Rpbmc9dXRmLTgiLCJkYXRhX2RiX3VzZXIiOiJyb290IiwidXJsIjoidGhyb25lLXNzby00Mzg3MjY3NzYudXMtd2VzdC0yLmVsYi5hbWF6b25hd3MuY29tOjk2MjAifSwiYWN0aXZpdHlfc2VydmVyIjp7ImRhdGFfZGJfcGFzc3dvcmQiOiJQU2NYNWh0T2IzbHgiLCJkYXRhX2RiX3VybCI6ImpkYmM6bXlzcWw6XC9cL3Rocm9uZS1zc28uY2x1c3Rlci1jZmxwMG9hZmNuemcudXMtd2VzdC0yLnJkcy5hbWF6b25hd3MuY29tOjUzMDZcL2FjdGl2aXR5P3VzZVVuaWNvZGU9dHJ1ZSZjaGFyYWN0ZXJFbmNvZGluZz11dGYtOCIsImRhdGFfZGJfdXNlciI6InJvb3QiLCJ1cmwiOiIzNC4yMDguODAuNTI6OTgwNSJ9LCJjaGFubmVscyI6W3siY2hhbm5lbF9uYW1lIjoiY2FtZWxfZ29vZ2xlIiwiY2hhbm5lbF9kaXNwbGF5X25hbWUiOiJjYW1lbF9nb29nbGUifSx7ImNoYW5uZWxfbmFtZSI6ImNhbWVsX2lvcyIsImNoYW5uZWxfZGlzcGxheV9uYW1lIjoiY2FtZWxfaW9zIn1dLCJuYW1lIjoi5q2j5byP5Yy6IiwiZ2FtZV9zZXJ2ZXJzIjpbeyJsb2dfZGJfcGFzc3dvcmQiOiJQU2NYNWh0T2IzbHgiLCJ6b25lX2lkIjoxLCJkYXRhX2RiX3Bhc3N3b3JkIjoiUFNjWDVodE9iM2x4IiwibG9nX2RiX3VzZXIiOiJyb290IiwiZGF0YV9kYl91cmwiOiJqZGJjOm15c3FsOlwvXC90aHJvbmUtZzEuY2x1c3Rlci1jZmxwMG9hZmNuemcudXMtd2VzdC0yLnJkcy5hbWF6b25hd3MuY29tOjUzMDZcL3Rocm9uZWRiMT91c2VVbmljb2RlPXRydWUmY2hhcmFjdGVyRW5jb2Rpbmc9dXRmLTgiLCJuYW1lIjoiZ2FtZVNlcnZlcjEiLCJkYXRhX2RiX3VzZXIiOiJyb290Iiwic2VydmVyX2lkIjoxLCJ0aW1lX3pvbmVfaWQiOjAsInJvb3Rfc2VydmVyX2lkIjoxLCJsb2dfZGJfdXJsIjoiamRiYzpteXNxbDpcL1wvdGhyb25lbG9nLWcxLmNsdXN0ZXItY2ZscDBvYWZjbnpnLnVzLXdlc3QtMi5yZHMuYW1hem9uYXdzLmNvbTo1MzA2XC9zMT91c2VVbmljb2RlPXRydWUmY2hhcmFjdGVyRW5jb2Rpbmc9dXRmLTgiLCJ1cmwiOiIzNC4yMTcuMzQuOTg6OTcyMSJ9XSwiaWNvbl9zZXJ2ZXIiOnsiZGF0YV9kYl9wYXNzd29yZCI6IlBTY1g1aHRPYjNseCIsImRhdGFfZGJfdXJsIjoiamRiYzpteXNxbDpcL1wvdGhyb25lLXRvb2xzLmNsdXN0ZXItY2ZscDBvYWZjbnpnLnVzLXdlc3QtMi5yZHMuYW1hem9uYXdzLmNvbTo1MzA2XC90aHJvbmVfaWNvbj91c2VVbmljb2RlPXRydWUmY2hhcmFjdGVyRW5jb2Rpbmc9dXRmLTgiLCJkYXRhX2RiX3VzZXIiOiJyb290IiwidXJsIjoiMzQuMjA4LjgwLjUyOjk4MDAifSwiaWQiOjEsImFsbGlhbmNld2FyX3NlcnZlcnMiOltdLCJ6b25lcyI6W3siem9uZV9pZCI6MSwibmFtZSI6Iuato+W8jyJ9LHsiem9uZV9pZCI6MiwibmFtZSI6IuWuoeaguOWMuiJ9LHsiem9uZV9pZCI6OTksIm5hbWUiOiLlpIfnlKjljLoifV0sInBheW1lbnRfc2VydmVyIjp7ImRhdGFfZGJfcGFzc3dvcmQiOiJQU2NYNWh0T2IzbHgiLCJkYXRhX2RiX3VybCI6ImpkYmM6bXlzcWw6XC9cL3Rocm9uZS1zc28uY2x1c3Rlci1jZmxwMG9hZmNuemcudXMtd2VzdC0yLnJkcy5hbWF6b25hd3MuY29tOjUzMDZcL3BheW1lbnQ/dXNlVW5pY29kZT10cnVlJmNoYXJhY3RlckVuY29kaW5nPXV0Zi04IiwiZGF0YV9kYl91c2VyIjoicm9vdCIsInVybCI6IjM0LjIwOC44MC41Mjo5NTIxIn0sInRpbWVfem9uZSI6W119XX0=".getBytes())));
        FileUtils.writeAllText("e://new2.txt", new String(Base64.decodeBase64(FileUtils.readAllText("e://app2.txt").getBytes())));
        
        String json=FileUtils.readAllLines("E:\\message_qq\\2389110588\\FileRecv\\sssss.txt")[0];
        ApplicationContext actx = new FileSystemXmlApplicationContext("E:\\WorkSpaces\\eclipse\\doomsday_win32\\GmToolServerFor_Aoz\\web\\WEB-INF\\spring_test.xml");
        
        Map resultMap = JsonUtils.fromStringToMap(json);
        List<Map> data = (List<Map>) resultMap.get("result");
        System.out.println(JSON.toJSONString(new WorkingGroupManager().buildWorkGroupList(data)));

        
        // try {
        // Map map =
        // JsonUtils.fromStringToMap("{\"result\": [{\"sso_server\": {\"data_db_password\": \"GW6XwG1Ne4km\",\"data_db_url\": \"jdbc:mysql://superkingssotest1-cluster.cluster-cflp0oafcnzg.us-west-2.rds.amazonaws.com:5306/superking_sso?useUnicode=true&characterEncoding=utf-8\",\"data_db_user\": \"root\",\"tag\": null,\"url\": \"54.244.110.238:9620\"},\"activity_server\": {\"data_db_password\": \"GW6XwG1Ne4km\",\"data_db_url\": \"jdbc:mysql://superkingssotest1-cluster.cluster-cflp0oafcnzg.us-west-2.rds.amazonaws.com:5306/activity?useUnicode=true&characterEncoding=utf-8\",\"data_db_user\": \"root\",\"tag\": null,\"url\": \"54.244.110.238:9805\"},\"zones\": [{\"zone_id\": 1,\"name\": \"正式\"},{\"zone_id\": 2,\"name\": \"审核区\"},{\"zone_id\": 99,\"name\": \"备用区\"}],\"time_zone\": [],\"channels\": [{\"channel_name\": \"camel_amazon\",\"channel_display_name\": \"camel_amazon\"},{\"channel_name\": \"camel_cn2_ios\",\"channel_display_name\": \"camel_cn2_ios\"},{\"channel_name\": \"camel_cn_google\",\"channel_display_name\": \"camel_cn_google\"},{\"channel_name\": \"camel_cn_ios\",\"channel_display_name\": \"camel_cn_ios\"},{\"channel_name\": \"camel_cn_taptap\",\"channel_display_name\": \"camel_cn_taptap\"},{\"channel_name\": \"camel_google\",\"channel_display_name\": \"camel_google\"},{\"channel_name\": \"camel_ios\",\"channel_display_name\": \"camel_ios\"},{\"channel_name\": \"camel_jk_ios\",\"channel_display_name\": \"camel_jk_ios\"},{\"channel_name\": \"camel_taiqi\",\"channel_display_name\": \"camel_taiqi\"},{\"channel_name\": \"camel_zh_ios\",\"channel_display_name\": \"camel_zh_ios\"}],\"name\": \" 正式区\",\"game_servers\": [{\"log_db_password\": \"oJJVK9YricfY\",\"data_db_url\": \"jdbc:mysql://superking-g1test-cluster.cluster-cflp0oafcnzg.us-west-2.rds.amazonaws.com:5306/superkingdb1?useUnicode=true&characterEncoding=utf-8\",\"server_id\": 1,\"type\": 0,\"root_server_id\": 1,\"log_db_url\": \"jdbc:mysql://superkinglog.cflp0oafcnzg.us-west-2.rds.amazonaws.com:5306/s1?useUnicode=true&characterEncoding=utf-8\",\"url\": \"54.244.110.238:9720\",\"zone_id\": 1,\"data_db_password\": \"GW6XwG1Ne4km\",\"log_db_user\": \"root\",\"name\": \"server1\",\"data_db_user\": \"root\",\"tag\": null,\"time_zone_id\": 0},{\"log_db_password\": \"oJJVK9YricfY\",\"data_db_url\": \"jdbc:mysql://superking-g1test-cluster.cluster-cflp0oafcnzg.us-west-2.rds.amazonaws.com:5306/superkingdb2?useUnicode=true&characterEncoding=utf-8\",\"server_id\": 2,\"type\": 0,\"root_server_id\": 2,\"log_db_url\": \"jdbc:mysql://superkinglog.cflp0oafcnzg.us-west-2.rds.amazonaws.com:5306/s2?useUnicode=true&characterEncoding=utf-8\",\"url\": \"54.244.110.238:9720\",\"zone_id\": 1,\"data_db_password\": \"GW6XwG1Ne4km\",\"log_db_user\": \"root\",\"name\": \"server2\",\"data_db_user\": \"root\",\"tag\": null,\"time_zone_id\": 0}]}]}");
        // System.out.println(new
        // String(Base64.encodeBase64("{\"result\": [{\"sso_server\": {\"data_db_password\": \"GW6XwG1Ne4km\",\"data_db_url\": \"jdbc:mysql://superkingssotest1-cluster.cluster-cflp0oafcnzg.us-west-2.rds.amazonaws.com:5306/superking_sso?useUnicode=true&characterEncoding=utf-8\",\"data_db_user\": \"root\",\"tag\": null,\"url\": \"54.244.110.238:9620\"},\"activity_server\": {\"data_db_password\": \"GW6XwG1Ne4km\",\"data_db_url\": \"jdbc:mysql://superkingssotest1-cluster.cluster-cflp0oafcnzg.us-west-2.rds.amazonaws.com:5306/activity?useUnicode=true&characterEncoding=utf-8\",\"data_db_user\": \"root\",\"tag\": null,\"url\": \"54.244.110.238:9805\"},\"zones\": [{\"zone_id\": 1,\"name\": \"正式\"},{\"zone_id\": 2,\"name\": \"审核区\"},{\"zone_id\": 99,\"name\": \"备用区\"}],\"time_zone\": [],\"channels\": [{\"channel_name\": \"camel_amazon\",\"channel_display_name\": \"camel_amazon\"},{\"channel_name\": \"camel_cn2_ios\",\"channel_display_name\": \"camel_cn2_ios\"},{\"channel_name\": \"camel_cn_google\",\"channel_display_name\": \"camel_cn_google\"},{\"channel_name\": \"camel_cn_ios\",\"channel_display_name\": \"camel_cn_ios\"},{\"channel_name\": \"camel_cn_taptap\",\"channel_display_name\": \"camel_cn_taptap\"},{\"channel_name\": \"camel_google\",\"channel_display_name\": \"camel_google\"},{\"channel_name\": \"camel_ios\",\"channel_display_name\": \"camel_ios\"},{\"channel_name\": \"camel_jk_ios\",\"channel_display_name\": \"camel_jk_ios\"},{\"channel_name\": \"camel_taiqi\",\"channel_display_name\": \"camel_taiqi\"},{\"channel_name\": \"camel_zh_ios\",\"channel_display_name\": \"camel_zh_ios\"}],\"name\": \" 正式区\",\"game_servers\": [{\"log_db_password\": \"oJJVK9YricfY\",\"data_db_url\": \"jdbc:mysql://superking-g1test-cluster.cluster-cflp0oafcnzg.us-west-2.rds.amazonaws.com:5306/superkingdb1?useUnicode=true&characterEncoding=utf-8\",\"server_id\": 1,\"type\": 0,\"root_server_id\": 1,\"log_db_url\": \"jdbc:mysql://superkinglog.cflp0oafcnzg.us-west-2.rds.amazonaws.com:5306/s1?useUnicode=true&characterEncoding=utf-8\",\"url\": \"54.244.110.238:9720\",\"zone_id\": 1,\"data_db_password\": \"GW6XwG1Ne4km\",\"log_db_user\": \"root\",\"name\": \"server1\",\"data_db_user\": \"root\",\"tag\": null,\"time_zone_id\": 0},{\"log_db_password\": \"oJJVK9YricfY\",\"data_db_url\": \"jdbc:mysql://superking-g1test-cluster.cluster-cflp0oafcnzg.us-west-2.rds.amazonaws.com:5306/superkingdb2?useUnicode=true&characterEncoding=utf-8\",\"server_id\": 2,\"type\": 0,\"root_server_id\": 2,\"log_db_url\": \"jdbc:mysql://superkinglog.cflp0oafcnzg.us-west-2.rds.amazonaws.com:5306/s2?useUnicode=true&characterEncoding=utf-8\",\"url\": \"54.244.110.238:9720\",\"zone_id\": 1,\"data_db_password\": \"GW6XwG1Ne4km\",\"log_db_user\": \"root\",\"name\": \"server2\",\"data_db_user\": \"root\",\"tag\": null,\"time_zone_id\": 0}}]}".getBytes("utf-8"))));
        //
        // } catch (UnsupportedEncodingException e) {
        // // TODO Auto-generated catch block
        // e.printStackTrace();
        // }

    }
}
