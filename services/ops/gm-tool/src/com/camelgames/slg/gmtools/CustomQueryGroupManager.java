 package com.camelgames.slg.gmtools;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.bean.ReportItem;
import com.camelgames.slg.gmtools.bean.configs.ConstantsSql;
import com.camelgames.slg.gmtools.bean.configs.workingservers.ActivityServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.AllianceWarServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.DbConnectConfig;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.IconServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.PaymentServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.PublicServerBase;
import com.camelgames.slg.gmtools.bean.configs.workingservers.SsoServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.WorkingGroup;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.ReportService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;

public class CustomQueryGroupManager {
    public List<WorkingGroup> queryGroups;
    String deployServerUrl;
    String deployWorkingGroupQuery="/api/get_report_server_config";
    String workingGroupJsonString = null;
    JdbcTemplate jdbcTemplate = null;
    ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
    Map<Integer, Long> openServerTime = new HashMap<Integer, Long>();
    public List<Map> reportInfoList = new ArrayList<Map>();
    public static CustomQueryGroupManager instance;
    public List<ReportItem> reportItemInfoList = new ArrayList<ReportItem>();

    public CustomQueryGroupManager() {
        new QueryGroupDBManager();
        instance = this;
        executor.scheduleWithFixedDelay(new Runnable() {
            @Override
            public void run() {
                try {
                    update();
                    loadReportInfo();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }, 1000, 60000, TimeUnit.MILLISECONDS);
        
    }

    private void update() {
        LoggerService.debug("start load queryGroup deployServerUrl="+deployServerUrl);
        String result = null;
        if (!StringUtils.isEmpty(deployServerUrl) && (Constants.isMainManager() || Constants.isTest())) {
            result = ServerUtility.call(deployServerUrl, deployWorkingGroupQuery);
        }
        LoggerService.debug("load new queryGroups"+(result!=null?result.substring(0,result.length()>100?100:result.length()):null));
        if (result != null && result.contains("\"success\":true")) {
            if (!StringUtils.equals(workingGroupJsonString, result)) {
                Map resultMap = JsonUtils.fromStringToMap(result);
                List<Map> data = (List<Map>) resultMap.get("result");
                // LoggerService.debug("load report queryGroup :"+ result);
                queryGroups = buildWorkGroupList(data);
                workingGroupJsonString = result;
               if(Constants.isMainManager()){
                saveWorkingGroupConfig(result);
               }
                // LoggerService.debug(workingGroupJsonString);
                LoggerService.debug("load report queryGroup :success");
            }
        } else {
            result = loadLastWorkingGroupConfig();
            LoggerService.debug("load old queryGroups"+(result!=null?result.substring(0,100):null));
            
            Map resultMap = JsonUtils.fromStringToMap(result);
            List<Map> data = (List<Map>) resultMap.get("result");
            queryGroups = buildWorkGroupList(data);
            workingGroupJsonString = result;
            LoggerService.logError("load queryGroup error", new Object[] {});
        }
        loadOpenServerTime();
    }

    public WorkingGroup getDefaultWorkingGroup(){        
        for (WorkingGroup workingGroup : queryGroups) {
             if(workingGroup.getGroupId() == Constants.getDefaultWorkingGroup()){
                 return workingGroup;
             }
        }
        return queryGroups.get(0);
    }
    protected void saveWorkingGroupConfig(String configJson) {
        jdbcTemplate.update(ConstantsSql.save_querygroup_config, new Object[] { System.currentTimeMillis(), configJson });
    }

    protected String loadLastWorkingGroupConfig() {
        String configStr = (String) jdbcTemplate.query(ConstantsSql.load_last_querygroup_config, new ResultSetExtractor() {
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

    protected void loadOpenServerTime() {
        try {
            this.getActivityDbTemplate().query("SELECT server_id , open_time FROM server_loop_open_time", new ResultSetExtractor() {

                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    openServerTime.clear();
                    while (rs.next()) {
                        openServerTime.put(rs.getInt("server_id"), rs.getLong("open_time"));
                    }
                    return null;
                }
            });
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    public void setDeployServerUrl(String deployServerUrl) {
        this.deployServerUrl = deployServerUrl;
    }

    private List<WorkingGroup> buildWorkGroupList(List<Map> data) {
        List<WorkingGroup> newList = new ArrayList<WorkingGroup>(); 
        for (Map dataItem : data) {
            WorkingGroup workingGroup = WorkingGroup.fromMap(dataItem);
            newList.add(workingGroup);
        }
        return newList;
    }

    public JdbcTemplate getJdbcTemplate(DbConnectConfig dbConfig) throws Exception {
        return QueryGroupDBManager.instance.getJdbcTemplate(dbConfig);
    }

    public GameServer getGameServer(int serverId) {
        for (GameServer gameServer : getDefaultWorkingGroup().getGameServers()) {
            if (gameServer.getGameServerId() == serverId) {
                return gameServer;
            }
        }
        return null;
    }

    public WorkingGroup getQueryGroup() {
        return getDefaultWorkingGroup();
    }

    public JdbcTemplate getGameServerLogDbTemplate(int serverId) throws Exception {
        GameServer gameServer = getGameServer(serverId);
        if(gameServer == null){
            return null;
        }
        return QueryGroupDBManager.instance.getJdbcTemplate(gameServer.getLogDbConfig());
    }

    public JdbcTemplate getGameServerDataDbTemplate(int serverId) throws Exception {
        GameServer gameServer = getGameServer(serverId);
        if(gameServer == null){
            return null;
        }
        return QueryGroupDBManager.instance.getJdbcTemplate(gameServer.getDataDbConfig());
    }

    public JdbcTemplate getPaymentServerDbTemplate() throws Exception {
        PaymentServer paymentServer = getDefaultWorkingGroup().getPaymentServer();
        return QueryGroupDBManager.instance.getJdbcTemplate(paymentServer.getDataDbConfig());
    }

    public JdbcTemplate getActivityDbTemplate() throws Exception {
        ActivityServer activityServer = getDefaultWorkingGroup().getActivityServer();
        return QueryGroupDBManager.instance.getJdbcTemplate(activityServer.getDataDbConfig());
        // return QueryGroupDBManager.instance.getJdbcTemplate(new
        // DbConnectConfig("jdbc:mysql://127.0.0.1:3306/activity_slg?useUnicode=true&characterEncoding=utf-8",
        // "root", "123456"));
    }
    
    public JdbcTemplate getIconDbTemplate() throws Exception {
        IconServer activityServer = getDefaultWorkingGroup().getIconServer();
        return QueryGroupDBManager.instance.getJdbcTemplate(activityServer.getDataDbConfig());
        // return QueryGroupDBManager.instance.getJdbcTemplate(new
        // DbConnectConfig("jdbc:mysql://127.0.0.1:3306/activity_slg?useUnicode=true&characterEncoding=utf-8",
        // "root", "123456"));
    }

    public JdbcTemplate getSsoDbTemplate() throws Exception {
        SsoServer ssoServer = getDefaultWorkingGroup().getSsoServer();
        return QueryGroupDBManager.instance.getJdbcTemplate(ssoServer.getDataDbConfig());
    }

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public long getServerOpenTime(int serverId) {
        return openServerTime.get(serverId);
    }

    public AllianceWarServer getAllianceWarServer(int id) {
        for (AllianceWarServer server : getDefaultWorkingGroup().getAllianceWarServers()) {
            if (server.getId() == id) {
                return server;
            }
        }
        return null;
    }

    public JdbcTemplate getAlliancewarDbTemplate(int id) throws Exception {
        AllianceWarServer alliancewarServer = getAllianceWarServer(id);
        if(alliancewarServer==null){throw new Exception("该巅峰服务器不存在");}
        return QueryGroupDBManager.instance.getJdbcTemplate(alliancewarServer.getDataDbConfig());
    }
    public JdbcTemplate getAllianceWarDbTemplate(int groupId) throws Exception{
        WorkingGroup querygroups = getQueryGroup();
        AllianceWarServer alliServer = querygroups.getAllianceWarServers().get(0);
        return QueryGroupDBManager.instance.getJdbcTemplate(alliServer.getDataDbConfig());
    }

    public JdbcTemplate getAlliancewarLogDbTemplate(int id) throws Exception {
        AllianceWarServer alliancewarServer = getAllianceWarServer(id);
        return QueryGroupDBManager.instance.getJdbcTemplate(alliancewarServer.getLogDbConfig());
    }

    public List<AllianceWarServer> getAllianceWarServers() {
        return getDefaultWorkingGroup().getAllianceWarServers();

    }

    public PublicServerBase getChampionServer(int id) {
        for (PublicServerBase server : getDefaultWorkingGroup().getChampionServers()) {
            if (server.getId() == id) {
                return server;
            }
        }
        return null;
    }

    public JdbcTemplate getChampionServerDbTemplate(int id) throws Exception {
        PublicServerBase championServer = getChampionServer(id);
        return QueryGroupDBManager.instance.getJdbcTemplate(championServer.getDataDbConfig());
    }

    public JdbcTemplate getChampionLogDbTemplate(int id) throws Exception {
        PublicServerBase championServer = getChampionServer(id);
        return QueryGroupDBManager.instance.getJdbcTemplate(championServer.getLogDbConfig());
    }

    public List<PublicServerBase> getChampionServers() {
        return getDefaultWorkingGroup().getChampionServers();

    }

    public PublicServerBase getKingdomServer(int id) {
        for (PublicServerBase server : getDefaultWorkingGroup().getKingdomwarServers()) {
            if (server.getId() == id) {
                return server;
            }
        }
        return null;
    }

    public JdbcTemplate getKingdomServerDbTemplate(int id) throws Exception {
        PublicServerBase kingdomwarServer = getKingdomServer(id);
        return QueryGroupDBManager.instance.getJdbcTemplate(kingdomwarServer.getDataDbConfig());
    }

    public JdbcTemplate getKingdomLogDbTemplate(int id) throws Exception {
        PublicServerBase kingdomwarServer = getKingdomServer(id);
        return QueryGroupDBManager.instance.getJdbcTemplate(kingdomwarServer.getLogDbConfig());
    }

    public List<PublicServerBase> getKingdomwarServers() {
        return getDefaultWorkingGroup().getKingdomwarServers();

    }
    
    public PublicServerBase getLegendWarServer(int id) {
        for (PublicServerBase server : getDefaultWorkingGroup().getLegendServers()) {
            if (server.getId() == id) {
                return server;
            }
        }
        return null;
    }
    
    public JdbcTemplate getLegendwarDbTemplate(int id) throws Exception {
        PublicServerBase server = getLegendWarServer(id);
        return QueryGroupDBManager.instance.getJdbcTemplate(server.getDataDbConfig());
    }

    public JdbcTemplate getLegendwarLogDbTemplate(int id) throws Exception {
        PublicServerBase server = getLegendWarServer(id);
        return QueryGroupDBManager.instance.getJdbcTemplate(server.getLogDbConfig());
    }
    
    public String getDeployWorkingGroupQuery() {
        return deployWorkingGroupQuery;
    }

    public void setDeployWorkingGroupQuery(String deployWorkingGroupQuery) {
        this.deployWorkingGroupQuery = deployWorkingGroupQuery;
    }
    
    
    protected void loadReportInfo() {
        try {
            Map ret =  (Map) this.jdbcTemplate.query("select  * from  report_url", new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    while(rs.next()){
                        Map ret = new HashMap();
                        ret.put("id", rs.getInt("id"));
                        ret.put("api", rs.getString("api"));
                        ret.put("name", rs.getString("name"));
                        ret.put("reportItemId", rs.getInt("reportItemId"));
                        reportInfoList.add(ret);
                    }
                    return null;
                }
            });
            LoggerService.debug("report_url 信息完成");
            ReportItem reportItem = new ReportItem();
            List<ReportItem> reprotItemMaps = ReportService.instance.getAllReportSqls();
            List<Map> reportItemsMap = ReportService.instance.getAllReportSqls();
            List<ReportItem> reportItems = reportItem.toList(reportItemsMap);
            reportItemInfoList = reportItems;
        } catch (Exception e) {
            e.printStackTrace();
        }        
    }
    public List<Map> getReprotInfo(){
        return this.reportInfoList;
    }
    public List<ReportItem> getReprotItems(){
        return this.reportItemInfoList;
    }
    
    
    
    
    public static void main(String[] args){
        String result = null;
            result = ServerUtility.call("35.163.57.140:8100", "/api/get_report_server_config");
       
        if (result != null) {
        
                Map resultMap = JsonUtils.fromStringToMap(result);
                List<Map> data = (List<Map>) resultMap.get("result");
                for (Map dataItem : data) {
                    WorkingGroup workingGroup = WorkingGroup.fromMap(dataItem);
                    System.out.print("11111");
                }
                
            
        } 
    }
    /**
     * 获取所有游戏服的服务器id（不含被合服务器的id）
     * */
    public List<Integer> getAllGameServerIds(){
        List<Integer> serverIds=new ArrayList<Integer>();
        List<GameServer> servers = getDefaultWorkingGroup().getGameServers();
        for (GameServer gameServer : servers) {
            serverIds.add(gameServer.getGameServerId());
        }
        return serverIds;
    }
    
    /**
     * 获取所有游戏服的服务器id（不含被合服务器的id和0服）
     * */
    public List<Integer> getAllGameServerIdsNotContainZero(){
        List<Integer> serverIds = getAllGameServerIds();
        serverIds.remove(Integer.valueOf(0));
        return serverIds;
    }
    
    /** 判断是否开服(非实时数据)*/
    public boolean isOpened(Integer serverId){
        return openServerTime.containsKey(serverId);
    }

    /**获取所有游戏服的服务器id,不包含0服、已经合服的服务器，以及备用服*/
    public List<Integer> getAllGameServerIdsNotContainZeroOrBackup(){
        List<Integer> result=new ArrayList<Integer>();
        List<Integer> serverIds = getAllGameServerIdsNotContainZero();
        loadOpenServerTime();
        for(Integer serverId:serverIds){
            if(isOpened(serverId)){
                result.add(serverId);
            }
        }
        return result;
    }
    
    
}
