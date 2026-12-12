package com.camelgames.doomsdayserver.sso.service;

import com.camelgames.bean.ChannelSet;
import com.camelgames.doomsdayserver.sso.ConstantConfig;
import com.camelgames.doomsdayserver.sso.bean.ChannelGroupConfig;
import com.camelgames.doomsdayserver.sso.bean.HostInfo;
import com.camelgames.doomsdayserver.sso.bean.ServerInfo;
import com.camelgames.doomsdayserver.sso.bean.ZoneConfig;
import com.camelgames.doomsdayserver.sso.service.proxy.ProxyManager;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ServerUtility;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

public class ServerManager {
    /**
     * 全局的服务器id和ServerInfo映射表
     */
    private ConcurrentSkipListMap<Integer, ServerInfo> serverMap = new ConcurrentSkipListMap<Integer, ServerInfo>();
    /**
     * host名字和HostInfo映射表
     */
    private ConcurrentHashMap<String, HostInfo> hostMap = new ConcurrentHashMap<String, HostInfo>();

    private List<ZoneConfig> zoneList = new CopyOnWriteArrayList<ZoneConfig>();

    /**
     * 泰奇的额外zone系统，主要是针对cid/aid的细分子渠道
     * 
     * 例如 camel_ios_taiqi_20047_1569之类的
     */
    private List<ZoneConfig> taiqiZoneList = new CopyOnWriteArrayList<ZoneConfig>();

    private List<ChannelGroupConfig> channelGroupList = new CopyOnWriteArrayList<ChannelGroupConfig>();
    /**
     * 分区对应的服务器列表
     */
    private ConcurrentHashMap<Integer, List<ServerInfo>> zoneServersMap = new ConcurrentHashMap<Integer, List<ServerInfo>>();
    public static ServerManager instance;
    JdbcDBTool dbTool;
    public final static long lookupPeriod = 60 * 1000; // host检查任务启动的间隔时间,单位是毫秒

    // 定时启动host状态检查的Executor
    ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    // 并发进行单个host状态检查的Excutor
    ExecutorService hostValidationExecutor = Executors.newFixedThreadPool(20);
    public int maintaimTime = 0;
    private List<String> cnGroupCountryList = new ArrayList<String>();

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public ServerManager() {
        instance = this;
    }

    public void init() {
        GeoIp.instance.load();
        load();
        ProxyManager.instance.load();
        executor.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                load();
            }
        }, lookupPeriod, lookupPeriod, TimeUnit.MILLISECONDS);
    }

    synchronized public void addCheckTask(Map<String, ServerInfo> hostIdServerMap) {
        try {
            HostInfo[] hostArray = hostMap.values().toArray(new HostInfo[0]);
            for (HostInfo host : hostArray) {
                ServerInfo server = hostIdServerMap.get(host.getId());
                if (server == null) { //没有关联具体服务器的host不需要检查
                    continue;
                }
                if (server != null && server.getStatus() == ServerInfo.STATUS_MAINTAIN && server.getMergerServerId() > 0) {//合服以后的服务器都不需要检查
                    continue;
                }
                if (host.canNextCheck()) {
                    Future f = hostValidationExecutor.submit(new HostValidationTask(host));
                    host.setCheckTask(f);
                }
            }
        } catch (Exception e) {
            LoggerService.error("service check thread error!", e);
        }
    }

    public List<ServerInfo> getServersByZoneId(int zoneId) {
        return this.zoneServersMap.get(zoneId);
    }
    
    public List<ViewServerInfo> getViewServerInfoList(int serverId) {
        ServerInfo server = serverMap.get(serverId);
        List<ViewServerInfo> serverViews = new ArrayList<ViewServerInfo>();
        if (server != null) {
            List<ServerInfo> serverL = zoneServersMap.get(server.getZoneId());
            for (ServerInfo s : serverL) {
                serverViews.add(s.getView());
            }
        }
        return serverViews;
    }

    protected void loadServerMap(final ConcurrentHashMap<String, HostInfo> newHostMap, final ConcurrentSkipListMap<Integer, ServerInfo> newServerMap) {
        dbTool.getJdbcTemplate().query("select * from server_info a order by id", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    ServerInfo serverInfo = new ServerInfo();
                    serverInfo.setId(rs.getInt("id"));
                    String hostId = rs.getString("host_id");
                    serverInfo.setHostId(hostId);
                    serverInfo.setHostInfo(newHostMap.get(hostId));
                    serverInfo.setName(rs.getString("name"));
                    serverInfo.setStatus(rs.getInt("status"));
                    serverInfo.setUserCount(rs.getInt("user_count"));
                    serverInfo.setFlagIcon(rs.getInt("kingdom_flag"));
                    serverInfo.setKingdomIcon(rs.getInt("kingdom_icon"));
                    serverInfo.setKingdomName(rs.getString("kingdom_name"));
                    serverInfo.setKingName(rs.getString("king_name"));
                    serverInfo.setZoneId(rs.getInt("zone_id"));
                    serverInfo.setKingdomQueen(rs.getBoolean("kingdom_queen"));
                    serverInfo.setGroupId(rs.getInt("is_cn_group"));
                    serverInfo.setSuggest(rs.getBoolean("suggest"));
                    serverInfo.setOccupiedServer(rs.getInt("occupied_server"));
                    serverInfo.setBundleGroup(rs.getInt("bundle_group"));
                    serverInfo.setCheckBundleDownload(rs.getBoolean("check_bundle_download"));
                    serverInfo.setMergerServerId(rs.getInt("merge_server_id"));
                    ResultSetMetaData metaData = rs.getMetaData();
                    for (int i = 1; i <= metaData.getColumnCount(); ++i) {
                        if ("cn_server_id".equals(metaData.getColumnName(i))) {
                            serverInfo.setCnServerId(rs.getInt("cn_server_id"));
                        }
                    }
                    newServerMap.put(serverInfo.getId(), serverInfo);
                }
                return null;
            }
        });
    }

    protected void loadHostMap(final ConcurrentHashMap<String, HostInfo> newHostMap) {
        dbTool.getJdbcTemplate().query("select * from host_info", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    HostInfo hostInfo = new HostInfo();
                    hostInfo.setId(rs.getString("id"));
                    hostInfo.setIp(rs.getString("ip"));
                    hostInfo.setTcpPort(rs.getInt("tcp_port"));
                    hostInfo.setHttpPort(rs.getInt("http_port"));
                    hostInfo.setInternalIp(rs.getString("internal_ip"));
                    if (hostMap.containsKey(hostInfo.getId())) {
                        hostInfo.setLife(hostMap.get(hostInfo.getId()).getLife());
                    }
                    newHostMap.put(hostInfo.getId(), hostInfo);
                }
                return null;
            }
        });
    }

    public int getServerStatusFromDB(int serverId) {
        try {
            return (Integer) dbTool.getJdbcTemplate().queryForObject("select status from server_info where id=" + serverId, Integer.class);
        } catch (Exception e) {
            return ServerInfo.STATUS_MAINTAIN;
        }
    }

    public ServerInfo getServerInfo(int serverId) {
        return serverMap.get(serverId);
    }

    public List<ServerInfo> getAllServer() {
        return new ArrayList<ServerInfo>(serverMap.values());
    }

    public List<Integer> getAdjacentServers(int serverId, int count) {
        ServerInfo serverInfo = getServerInfo(serverId);
        List<ServerInfo> servers = serverMap.values().stream()
                .filter(server -> server.isOK() && server.isHostValid() && server.getZoneId() == serverInfo.getZoneId())
                .sorted(Comparator.comparingInt(ServerInfo::getId)).collect(Collectors.toList());
        int idx = servers.stream()
                .map(ServerInfo::getId)
                .collect(Collectors.toList())
                .indexOf(serverId);
        List<Integer> serverIds = new ArrayList<>();
        for (int i = Math.max(0, idx - count); i < Math.min(servers.size(), idx + count); i++) {
            serverIds.add(servers.get(i).getId());
        }
        return serverIds;
    }

    synchronized public void load() {
        LoggerService.debug("load server and check status");
        try {
            maintaimTime = SystemConfigService.instance.getMaintainTime();
            final ConcurrentHashMap<String, HostInfo> newHostMap = new ConcurrentHashMap<String, HostInfo>();
            LoggerService.debug("load server and check status, start loadHostMap");
            loadHostMap(newHostMap);
            ConcurrentSkipListMap<Integer, ServerInfo> newServerMap = new ConcurrentSkipListMap<Integer, ServerInfo>();

            LoggerService.debug("load server and check status, start loadServerMap");
            loadServerMap(newHostMap, newServerMap);
            this.serverMap = newServerMap;
            this.hostMap = newHostMap;

            {
                LoggerService.debug("load server and check status, start loadZoneList zone_config");
                final List<ZoneConfig> newZoneList = new ArrayList<ZoneConfig>();
                loadZoneList(newZoneList, "zone_config");
                this.zoneList = new CopyOnWriteArrayList<ZoneConfig>(newZoneList);
            }

            {
                LoggerService.debug("load server and check status, start loadZoneList taiqi_zone_config");
                final List<ZoneConfig> taiqiNewZoneList = new ArrayList<ZoneConfig>();
                loadZoneList(taiqiNewZoneList, "taiqi_zone_config");
                this.taiqiZoneList = new CopyOnWriteArrayList<ZoneConfig>(taiqiNewZoneList);
            }

            ConcurrentHashMap<Integer, List<ServerInfo>> newZoneServerMap = createZoneServerMap(newServerMap);
            this.zoneServersMap = newZoneServerMap;
            List<String> newCnGroupCountryList = new ArrayList<String>();

            LoggerService.debug("load server and check status, start loadCNGroupCountry");
            loadCNGroupCountry(newCnGroupCountryList);
            this.cnGroupCountryList = newCnGroupCountryList;

            final List<ChannelGroupConfig> channelGroupList = new ArrayList<ChannelGroupConfig>();
            LoggerService.debug("load server and check status, start loadGroupList");
            loadGroupList(channelGroupList);
            this.channelGroupList = new CopyOnWriteArrayList<ChannelGroupConfig>(channelGroupList);

            Map<String, ServerInfo> hostIdServerMap = new HashMap<>();
            for (ServerInfo server : newServerMap.values()) {
                hostIdServerMap.put(server.getHostId(), server);
            }
            LoggerService.debug("load server and check status, start addCheckTask");
            addCheckTask(hostIdServerMap);
        } catch (Throwable e) {
            LoggerService.error("ServerManager load error.", e);
        } finally {
            LoggerService.debug("load server and check status finished.");
        }
    }

    private void loadCNGroupCountry(final List<String> newCnGroupCountryList) {
        dbTool.getJdbcTemplate().query("select * from cn_group_country", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    String countryCode = rs.getString("country_code");
                    newCnGroupCountryList.add(countryCode);
                }
                return null;
            }
        });
    }

    public ServerInfo getSuggestServer(String channel, String subChannel, String version, String countryCode, int status) {
        List<ServerInfo> serverList = getSuggestServerList(channel, subChannel, version, countryCode, status);
        if (serverList.size() == 0) {
            return null;
        } else if (serverList.size() == 1) {
            return serverList.get(0);
        } else {
            int index = (int) (Math.random() * serverList.size());
            return serverList.get(index);
        }
    }

    public List<ServerInfo> getTaiqiZoneServerList(String channel, String taiqiChannel, String version, boolean needHidden) {
        ZoneConfig zone = this.getTaiqiZone(taiqiChannel, version);
        if (zone == null) {
            zone = this.getZone(channel, version);
            if (zone == null) {
                LoggerService.error("can not find zone info! channel={} taiqiChannel= {} version={}", channel, taiqiChannel, version);
                return Lists.newArrayList();
            } else {
                LoggerService.debug("getTaiqiZoneServerList, find zone with normal channel! channel={} taiqiChannel={} version={} zone id={}", channel,
                        taiqiChannel, version, zone.getId());
            }
        } else {
            LoggerService.debug("getTaiqiZoneServerList, find zone with taiqichannel! channel={} taiqiChannel={} version={} zone id={}", channel, taiqiChannel,
                    version, zone.getId());
        }

        List<ServerInfo> servers = Lists.newArrayList();
        for (ServerInfo server : this.getServersByZoneId(zone.getId())) {
            if (server.getStatus() == ServerInfo.STATUS_OK || (needHidden && server.getStatus() == ServerInfo.STATUS_HIDDEN)) {
                servers.add(server);
            }
        }
        return servers;
    }

    public List<ServerInfo> getZoneServerList(String channel, String version, boolean needHidden) {
        ZoneConfig zone = this.getZone(channel, version);
        if (zone == null) {
            LoggerService.error("can not find zone info! channel={} version={}", channel, version);
            return Lists.newArrayList();
        }
        List<ServerInfo> servers = Lists.newArrayList();
        for (ServerInfo server : this.getServersByZoneId(zone.getId())) {
            if (server.getStatus() == ServerInfo.STATUS_OK || (needHidden && server.getStatus() == ServerInfo.STATUS_HIDDEN)) {
                servers.add(server);
            }
        }
        return servers;
    }

    private int getGroupId(ZoneConfig zone, String channel, String subChannel, String countryCode) {
        int groupId = 0;
        if (zone.getId() == ConstantConfig.audit_zone_id) {
            return groupId;
        }

        if (isCNGroup(countryCode) && zone.getId() != ConstantConfig.audit_zone_id) {
            groupId = 1;
        }

        ChannelGroupConfig channelGroup = ServerManager.instance.getGroupConfig(subChannel, countryCode);
        if (channelGroup == null) {
            channelGroup = ServerManager.instance.getGroupConfig(channel, countryCode);
        }
        if (channelGroup != null) {
            groupId = channelGroup.getGroup();
        }
        return groupId;
    }

    public List<ServerInfo> getSuggestServerList(String channel, String subChannel, String version, String countryCode, int status) {
        ZoneConfig zone = this.getZone(channel, version);
        if (zone == null) {
            LoggerService.error("can not find zone info! channel={} version={}", channel, version);
        }
        List<ServerInfo> zoneServers = this.getServersByZoneId(zone.getId());
        ServerInfo suggestServer = null;

        int groupId = getGroupId(zone, channel, subChannel, countryCode);
        List<ServerInfo> suggestServers = new ArrayList<ServerInfo>();

        if (zoneServers != null) {
            //如果有推荐标志位,那么优先进推荐标志位的服务器,使用推荐标志位可以设置多个推荐服同时导入玩家
            for (ServerInfo server : zoneServers) {
                if (!server.isMergeServer() && server.getStatus() == status && server.isHostValid() && server.isAccept(groupId) && server.isSuggest()) {
                    suggestServers.add(server);
                }
            }
            if (suggestServers.size() == 0) {
                for (ServerInfo server : zoneServers) {
                    if (!server.isMergeServer() && server.getStatus() == ServerInfo.STATUS_OK && server.isHostValid() && server.isAccept(groupId)
                            && server.isSuggest()) {
                        suggestServers.add(server);
                    }
                }
            }
            LoggerService.debug("suggestServers size = {}, ", suggestServers.size());
            if (suggestServers.size() > 0) {
                return suggestServers;
            }

            //没有手动设置的推荐服就选择一个serverId最大的服进入，上一层逻辑决定了zoneServers遍历顺序是从小到大
            if (suggestServer == null) {
                for (ServerInfo server : zoneServers) {
                    if (!server.isMergeServer() && server.getStatus() == status && server.isHostValid() && server.isAccept(groupId)) {
                        suggestServer = server;
                    }
                }
            }
            if (suggestServer == null) {
                for (ServerInfo server : zoneServers) {
                    if (!server.isMergeServer() && server.getStatus() == ServerInfo.STATUS_OK && server.isHostValid() && server.isAccept(groupId)) {
                        suggestServer = server;
                    }
                }
            }
        }
        if (suggestServer != null) {
            suggestServers.add(suggestServer);
        }
        return suggestServers;
    }

    private boolean isCNGroup(String countryCode) {
        if (StringUtils.isNotEmpty(countryCode)) {
            return cnGroupCountryList.contains(countryCode);
        } else {
            return false;
        }
    }

    protected void loadZoneList(final List<ZoneConfig> newZoneList, String tableName) {
        dbTool.getJdbcTemplate().query("select * from " + tableName, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    String name = rs.getString("name");
                    String baseVersion = rs.getString("base_version");
                    String channelSetStr = rs.getString("channel_set");
                    newZoneList.add(new ZoneConfig(id, baseVersion, name, channelSetStr));
                }
                return null;
            }
        });

        Collections.sort(newZoneList, new Comparator<ZoneConfig>() {
            @Override
            public int compare(ZoneConfig o1, ZoneConfig o2) {
                int r = -1 * ServerUtility.compare(o1.getBaseVersion(), o2.getBaseVersion());
                if (r == 0) {
                    return ChannelSet.compare(o1.getChannelSet(), o2.getChannelSet());
                }
                return r;
            }
        });
    }

    private ConcurrentHashMap<Integer, List<ServerInfo>> createZoneServerMap(Map<Integer, ServerInfo> m) {
        ConcurrentHashMap<Integer, List<ServerInfo>> resultMap = new ConcurrentHashMap<Integer, List<ServerInfo>>();
        for (ServerInfo server : m.values()) {
            List<ServerInfo> list = resultMap.get(server.getZoneId());
            if (list == null) {
                list = new ArrayList<ServerInfo>();
                resultMap.put(server.getZoneId(), list);
            }
            list.add(server);
        }
        return resultMap;
    }

    public ZoneConfig getTaiqiZone(String channel, String version) {
        ZoneConfig maxVersionZone = null;
        for (ZoneConfig z : this.taiqiZoneList) {
            if (z.isInZone(channel, version)) {
                if (maxVersionZone == null || ServerUtility.compare(maxVersionZone.getBaseVersion(), z.getBaseVersion()) < 0) {
                    maxVersionZone = z;
                }
            }
        }
        return maxVersionZone;
    }

    public ZoneConfig getZone(String channel, String version) {
        ZoneConfig maxVersionZone = null;
        for (ZoneConfig z : this.zoneList) {
            if (z.isInZone(channel, version)) {
                if (maxVersionZone == null || ServerUtility.compare(maxVersionZone.getBaseVersion(), z.getBaseVersion()) < 0) {
                    maxVersionZone = z;
                }
            }
        }
        return maxVersionZone;
    }

    public ZoneConfig getZone(int zoneId) {
        for (ZoneConfig z : this.zoneList) {
            if (z.getId() == zoneId) {
                return z;
            }
        }
        return null;
    }

    public List<ZoneConfig> getAllZoneConfig() {
        List<ZoneConfig> retList = new ArrayList<ZoneConfig>();
        retList.addAll(zoneList);
        return retList;
    }

    public boolean updateKingInfo(int serverId, String kingName, String kingdomName, Integer flagIcon, Integer kingdomIcon, Boolean kingdomQueen, Integer occupiedServer) {
        ServerInfo serverInfo = serverMap.get(serverId);
        if (serverInfo != null) {
            StringBuilder bodyStr = new StringBuilder();
            List<Object> sqlObjects = new ArrayList<Object>();
            if (kingName != null) {
                bodyStr.append(", king_name = ? ");
                sqlObjects.add(kingName);
            }
            if (kingdomName != null) {
                bodyStr.append(", kingdom_name = ? ");
                sqlObjects.add(kingdomName);
            }
            if (flagIcon != null) {
                bodyStr.append(", kingdom_flag = " + flagIcon + " ");
            }

            if (kingdomIcon != null) {
                bodyStr.append(", kingdom_icon = " + kingdomIcon + " ");
            }

            if (kingdomQueen != null) {
                bodyStr.append(", kingdom_queen = ? ");
                sqlObjects.add(kingdomQueen);
            }

            if (occupiedServer != null) {
                bodyStr.append(", occupied_server = " + occupiedServer + " ");
            }

            String body = bodyStr.toString();
            if (body.startsWith(",")) {
                body = body.substring(1);
            }

            String sbSql = "update server_info set " + body + "where id= " + serverId;
            dbTool.getJdbcTemplate().update(sbSql.toString(), sqlObjects.toArray(new Object[0]));

            if (kingName != null) {
                serverInfo.setKingName(kingName);
            }
            if (kingdomName != null) {
                serverInfo.setKingdomName(kingdomName);
            }
            if (flagIcon != null) {
                serverInfo.setFlagIcon(flagIcon);
            }
            if (kingdomIcon != null) {
                serverInfo.setKingdomIcon(kingdomIcon);
            }
            if (kingdomQueen != null) {
                serverInfo.setKingdomQueen(kingdomQueen);
            }
            if (occupiedServer != null) {
                serverInfo.setOccupiedServer(occupiedServer);
            }
            return true;
        }
        return false;
    }

    public ConcurrentHashMap<String, HostInfo> getHostMap() {
        return hostMap;
    }

    public Map<String, HostInfo> getValidHostExceptAuditMap() {
        Map<String, HostInfo> hostMap = new HashMap<>(this.hostMap);
        Map<String, HostInfo> map = Maps.newHashMap();
        for (ServerInfo server : this.getAllServer()) {
            if (server.getStatus() != ServerInfo.STATUS_MAINTAIN && !server.getHostId().equals("-1") && server.getMergerServerId() == 0
                    && !map.containsKey(server.getHostId())) {
                if (server.getId() != 0) { //排除审核服，一般审核服都不配置代理系统
                    map.put(server.getHostId(), hostMap.get(server.getHostId()));
                }
            }
        }
        return map;
    }

    protected void loadGroupList(final List<ChannelGroupConfig> list) {
        dbTool.getJdbcTemplate().query("select * from channel_group_conf", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    int id = rs.getInt("id");
                    int group = rs.getInt("group");
                    String channelSetStr = rs.getString("channel_set");
                    String countryCodeSetStr = "*";
                    try {
                        countryCodeSetStr = rs.getString("country_code_set");
                    } catch (Exception e) {
                    }
                    list.add(new ChannelGroupConfig(id, group, channelSetStr, countryCodeSetStr));
                }
                return null;
            }
        });

    }

    public ChannelGroupConfig getGroupConfig(String channel, String countryCode) {
        if (channel == null) {
            return null;
        }
        for (ChannelGroupConfig config : this.channelGroupList) {
            if (config.isInGroup(channel, countryCode)) {
                return config;
            }
        }
        return null;
    }

    public ChannelGroupConfig getGroupConfig(String channel) {
        if (channel == null) {
            return null;
        }
        for (ChannelGroupConfig config : this.channelGroupList) {
            if (config.isInGroup(channel)) {
                return config;
            }
        }
        return null;
    }

    /**
     * 获取originalServerId被多次合并以后的最终服务器，如果没有合并过就返回本服
     * @param originalServerId
     * @return
     */
    public ServerInfo getMergeTargetServer(int originalServerId) {
        ServerInfo serverInfo = this.serverMap.get(originalServerId);
        if (serverInfo != null && serverInfo.getMergerServerId() == 0) {
            return serverInfo;
        } else if (serverInfo == null) {
            return null;
        }
        List<ServerInfo> visitedServers = Lists.newArrayList();
        visitedServers.add(serverInfo);
        do {
            serverInfo = this.serverMap.get(serverInfo.getMergerServerId());
            if (serverInfo == null) {
                return null;
            }
            if (visitedServers.contains(serverInfo)) {
                LoggerService.error("merge info find circle! originalServerId={}", originalServerId);
                return null;
            }
            if (serverInfo.getMergerServerId() == 0) {
                return serverInfo;
            } else {
                visitedServers.add(serverInfo);
            }
        } while(true);
    }
}
