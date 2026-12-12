package com.camelgames.slg.gmtools.service;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.net.URLConnection;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TimeZone;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.DataSourceImpl;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfig;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfig.QueryServerType;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfigManager;
import com.camelgames.slg.gmtools.bean.configs.workingservers.DbConnectConfig;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.query.DataQuery;
import com.camelgames.slg.gmtools.service.query.QueryData;
import com.camelgames.slg.gmtools.service.report.GiftReportService;
import com.camelgames.slg.gmtools.storage.GMToolStorage;
import com.camelgames.tools.JsonUtils;
import commontools.CSVUtil;
import commontools.DateUtil;

public class CustomQueryService {
    public static CustomQueryService instance;
    private JdbcTemplate reportJdbc;
    private JdbcTemplate reportJdbcReader;
    
    private ConcurrentHashMap<Integer, Integer> currentQuerys = new ConcurrentHashMap<Integer, Integer>();
    JdbcTemplate jdbcTemplate;
    private String aimsg_ip = "34.215.122.5:9000";

    public JdbcTemplate getJdbcTemplate() {
        return jdbcTemplate;
    }

    public void setJdbcTemplate(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }
    
    public JdbcTemplate getReportJdbcReader() {
        return reportJdbcReader;
    }

    public void setReportJdbcReader(JdbcTemplate reportJdbcReader) {
        this.reportJdbcReader = reportJdbcReader;
    }

    public CustomQueryService() {
        instance = this;
    }

    public String getAimsg_ip() {
        return aimsg_ip;
    }

    public void setAimsg_ip(String aimsg_ip) {
        this.aimsg_ip = aimsg_ip;
    }

    public Map query2(int queryId, String serverId, Map conditions) throws Exception {
        QueryServerType serverType = CustomQueryConfigManager.instance.getQueryServerTypeById(queryId);
        QueryData rData = null;
        LoggerService.debug("query queryId={} start get templates serverIds={}, condition={}", queryId, serverId, JsonUtils.toString(conditions));
        if (serverType != QueryServerType.gameserver && serverType != QueryServerType.log) {
            JdbcTemplate template = getJdbcTemplate(serverType, 0);
            String sql = CustomQueryConfigManager.instance.getQuerySql(-1, template, queryId, conditions);
            rData = querySql(sql, template);
        } else {
            String[] ids = serverId.split(",");
            List<Integer> serverIdList = new ArrayList<Integer>();
            for (String idStr : ids) {
                if (!StringUtils.isEmpty(idStr)) {
                    serverIdList.add(Integer.parseInt(idStr));
                }
            }
            for (Integer sid : serverIdList) {
                JdbcTemplate template = getJdbcTemplate(serverType, sid);
                String sql = CustomQueryConfigManager.instance.getQuerySql(sid, template, queryId, conditions);
                LoggerService.debug("query from server=" + sid + " sql=" + sql);
                QueryData nData = querySql(sql.replaceAll("@@server_id;", String.valueOf(sid.intValue())), template);
                if (nData == null || nData.dataSet == null) {
                    continue;
                }
                LoggerService.debug("query batch result list size={}", nData.dataSet.size());
                if (rData == null) {
                    rData = nData;
                } else {
                    rData.dataSet.addAll(nData.dataSet);
                }
            }
        }
        LoggerService.debug("query queryId={} end total size={}", queryId, rData.dataSet.size());
        return rData.getMapData();
    }

    public JdbcTemplate getJdbcTemplate(QueryServerType serverType, int serverId) throws Exception {
        switch (serverType) {
        case report:
            return reportJdbcReader;
        case gameserver:
            return CustomQueryGroupManager.instance.getGameServerDataDbTemplate(serverId);
        case log:
            return CustomQueryGroupManager.instance.getGameServerLogDbTemplate(serverId);
        case payment:
            return CustomQueryGroupManager.instance.getPaymentServerDbTemplate();
        case activity:
            return CustomQueryGroupManager.instance.getActivityDbTemplate();
        case allianceWar:
            return CustomQueryGroupManager.instance.getAlliancewarDbTemplate(serverId);
        case allianceWarLog:
            return CustomQueryGroupManager.instance.getAlliancewarLogDbTemplate(serverId);
        case sso:
            return CustomQueryGroupManager.instance.getSsoDbTemplate();
        case kingdomwar:
            return CustomQueryGroupManager.instance.getKingdomServerDbTemplate(serverId);
        case kingdomwarLog:
            return CustomQueryGroupManager.instance.getKingdomLogDbTemplate(serverId);
        case race:
            return CustomQueryGroupManager.instance.getChampionServerDbTemplate(serverId);
        case raceLog:
            return CustomQueryGroupManager.instance.getChampionLogDbTemplate(serverId);
        case legendwar:
            return CustomQueryGroupManager.instance.getLegendwarDbTemplate(serverId);
        case legendwarLog:
            return CustomQueryGroupManager.instance.getLegendwarLogDbTemplate(serverId);
        default:
            return null;
        }
    }

    public QueryData querySql(String sql, JdbcTemplate jdbcTemplate) {
        try {
            LoggerService.debug("start query sql " + sql);
            final List<String> colNames = new ArrayList<String>();
            final List<List<String>> dataSet = new ArrayList<List<String>>();
            jdbcTemplate.query(sql, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    ResultSetMetaData metaData = rs.getMetaData();
                    int colLen = metaData.getColumnCount();
                    for (int i = 1; i <= colLen; i++) {
                        colNames.add(metaData.getColumnLabel(i));
                    }
                    while (rs.next()) {
                        List<String> row = new ArrayList<String>();
                        for (int i = 1; i <= colLen; i++) {
                            row.add(rs.getString(i) == null ? "" : rs.getString(i));
                        }
                        dataSet.add(row);
                    }
                    return dataSet;
                }
            });
            QueryData rData = new QueryData();
            rData.colNames = colNames;
            rData.dataSet = dataSet;
            LoggerService.debug("end query sql " + sql);
            return rData;
        } catch (Exception e) {
            e.printStackTrace();
            LoggerService.logError("query error " + sql, e);
            return null;
        }
    }

    public JdbcTemplate getReportJdbc() {
        return reportJdbc;
    }

    public void setReportJdbc(JdbcTemplate reportJdbc) {
        this.reportJdbc = reportJdbc;
    }
    public Map query(int queryId, String serverId, Map conditions, boolean isDownload,boolean fromCache) throws Exception {
        // if (currentQuerys.containsKey(queryId)) {
        // CustomQueryConfig reportQueryConfig =
        // CustomQueryConfigManager.instance.getConfigById(queryId);
        // throw new Exception("the query " + reportQueryConfig.name +
        // " start failed. already exist 1 running");
        // }
        try {
            currentQuerys.put(queryId, queryId);
            QueryData data = queryData(queryId, serverId, conditions);
            if (data == null) {
                return null;
            } else {
                if (isDownload) {
                    String fileName = writeQueryDataToFile(queryId, serverId, data);
                    Map result = new HashMap();
                    result.put("file_name", fileName);
                    return result;
                } else {
                    return data.getMapData();
                }
            }
        } finally {
            currentQuerys.remove(queryId);
        }
    }
    
    public Map query(int queryId, String serverId, Map conditions, boolean isDownload) throws Exception {
         return query(queryId, serverId, conditions, isDownload,false);
    }
//    public Map query(int queryId, String serverId, Map conditions, boolean isDownload,boolean fromCache) throws Exception {
//        String cacheKey = getQueryKey(queryId+JsonUtils.toString(conditions));
//        QueryData data = null;
//        if(fromCache){
//            data =  (QueryData)GMToolStorage.instance.getCach(cacheKey);  
//            if(data != null){
//                LoggerService.debug("start query,load from cached query id=" + queryId);
//            }else{
//                LoggerService.debug("start query,load from db query id=" + queryId);
//            }
//        }      
//       try {
//           if(data == null){
//               if (currentQuerys.containsKey(cacheKey)) {
//               CustomQueryConfig reportQueryConfig = CustomQueryConfigManager.instance.getConfigById(queryId);
//               throw new Exception("the query " + reportQueryConfig.name +  " start failed. already exist 1 running");
//               }       
//           currentQuerys.put(cacheKey, queryId);
//            data = queryData(queryId, serverId, conditions);
//            try{
//                GMToolStorage.instance.saveCach(cacheKey, data);  
//            }catch(Exception e){
//                LoggerService.logError("save query data to cache error.", e);
//            }
//           }
//           if (data == null) {
//               return null;
//           } else {
//               if (isDownload) {
//                   String fileName = writeQueryDataToFile(queryId, serverId, data);
//                   Map result = new HashMap();
//                   result.put("file_name", fileName);
//                   return result;
//               } else {
//                   return data.getMapData();
//               }
//           }
//       } finally {
//           currentQuerys.remove(cacheKey);
//       }
//    }
    public QueryData queryData(int queryId, String serverId, Map conditions) throws Exception {
        //long start_time = System.currentTimeMillis();
        CustomQueryConfig reportQueryConfig = CustomQueryConfigManager.instance.getConfigById(queryId);
        if (reportQueryConfig == null) {
            throw new Exception("the query is not exist.");
        }
        DataQuery query = null;
        try {
            LoggerService.debug("query queryId={} name={} start ", queryId, reportQueryConfig.name);
            query = new DataQuery(queryId, serverId, conditions);
            query.startQuery();
            QueryData data = query.getData();
            parseUrlencode(queryId, data);
            if (!StringUtils.isEmpty(reportQueryConfig.gid_convert)) {

            }
            //LoggerService.debug("query queryId={} name={} end total size={} time={}", queryId, reportQueryConfig.name, data.dataSet.size(), System.currentTimeMillis() - start_time);
            return data;
        } finally {
            query.Dispose();
        }
    }

    public void parseUrlencode(int queryId, QueryData data) {
        try {
            CustomQueryConfig reportQueryConfig = CustomQueryConfigManager.instance.getConfigById(queryId);
            String sql = reportQueryConfig.sql;
            if (sql.contains("sendAllianceChatMessage") || sql.contains("singleChat") || sql.contains("commentTopic") || sql.contains("createTopic") || sql.contains("request_log_")
                    || sql.contains("monitor_chat") || sql.contains("operate_yun_clean_log") || sql.contains("operate_aimsg_log")) {
                // text,content,value2
                if (data != null && data.colNames.size() > 0 && data.getDataSet().size() > 0) {

                    for (int i = 0; i < data.colNames.size(); i++) {
                        String colName = data.colNames.get(i);
                        if (colName.contains("text") || colName.contains("content") || colName.equals("receiver") || ((colName.equals("value3") || colName.equals("value4")))
                                || colName.equals("message") || colName.equals("def_text")) {
                            for (List<String> listValue : data.getDataSet()) {
                                String imstatus = "0";
                                if (listValue.size() > i) {
                                    String newValue = listValue.get(i);
                                    try {
                                        if (newValue.contains("%") && newValue.lastIndexOf("%") > newValue.length() - 3) {
                                            newValue = newValue.substring(0, newValue.lastIndexOf("%"));
                                        }
                                        newValue = URLDecoder.decode(newValue, "utf-8");
                                    } catch (Exception e) {
                                        LoggerService.logError("parse topic chat  url decode error. encode text=" + newValue, e);
                                    }
                                    listValue.set(i, newValue);
                                    if (!imstatus.equals("1") && (sql.contains("sendAllianceChatMessage") || sql.contains("singleChat"))) {
                                        imstatus = getAimsgStatus(newValue);
                                    }
                                }
                                if ((sql.contains("sendAllianceChatMessage") || sql.contains("singleChat"))) {
                                    listValue.add(imstatus);
                                }
                            }
                        }

                    }
                    if ((sql.contains("sendAllianceChatMessage") || sql.contains("singleChat"))) {
                        data.colNames.add("msg_status");
                    }
                }
            }
        } catch (Exception e) {
            LoggerService.logError("parse topic chat  url decode error. query id=" + queryId, e);
        }
    }

    public static String writeQueryDataToFile(int queryId, String serverId, QueryData data) throws IOException {
        String fileName = queryId + "_" + UUID.randomUUID().toString().substring(0, 8) + ".csv";
        String[] title = data.colNames.toArray(new String[] {});
        CSVUtil.writeListToCSVFile(Constants.getFileDownloadPath() + "/" + fileName, title, data.getDataSet(), ",");
        return fileName;

    }

    public class GidName {
        public int gid;
        public String name;
    }

    public List<GidName> getGidNameList() {
        List<GidName> list = (List<GidName>) jdbcTemplate.query("select *  from item", new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<GidName> list = new ArrayList<GidName>();
                while (rs.next()) {
                    GidName gn = new GidName();
                    gn.gid = rs.getInt("gid");
                    gn.name = rs.getString("name");
                    list.add(gn);
                }
                return list;
            }
        });

        return list;
    }

    public void gidConvert(int queryId, String columns, QueryData data) {
        try {
            String[] columnArray = columns.split(",");
            List<Integer> indexList = new ArrayList<Integer>();
            if (data != null && data.colNames.size() > 0 && data.getDataSet().size() > 0 && columns.length() > 0) {
                List<GidName> gidNames = getGidNameList();
                for (int i = 0; i < data.colNames.size(); i++) {
                    for (String cName : columnArray) {
                        if (!StringUtils.equals(cName.trim(), data.colNames.get(i))) {
                            indexList.add(i);
                        }

                    }
                }

                for (List<String> listValue : data.getDataSet()) {
                    for (Integer v : indexList) {
                        String newValue = listValue.get(v);
                        for (GidName gn : gidNames) {

                            try {
                                newValue = newValue.replaceAll(String.valueOf(gn.gid), gn.name);
                            } catch (Exception e) {
                                LoggerService.logError("parse data gid convert error. text=" + newValue, e);
                            }
                        }

                    }

                }

            }

        } catch (Exception e) {
            LoggerService.logError("parse gid convert error. query id=" + queryId, e);
        }
    }

    String getAimsgStatus(String msg) {
        if (!StringUtils.isEmpty(msg)) {
            try {
                Map<Object,Object> params = new HashMap<Object, Object>();
                params.put("msg", msg);
                Map map = sendGet("http://"+aimsg_ip + "/validate",params );

                String res = (String) map.get("result");
                if (StringUtils.equals(res, "negative")) {

                    return "1";
                } else if (StringUtils.equals(res, "positive")) {
                    return "2";
                }
            } catch (Exception e) {
                LoggerService.logError("check aimsg error: msg=" + msg, e);

            }
        }
        return "0";
    }

    public static Map<String, String> sendGet(String url, Map<Object, Object> uriParamMap) {
        String result = "";
        BufferedReader in = null;
        try {
            StringBuilder uriBuilder = new StringBuilder();
            for (Entry entry : uriParamMap.entrySet()) {
                uriBuilder.append(String.valueOf(entry.getKey()));
                uriBuilder.append("=");
                uriBuilder.append(URLEncoder.encode(String.valueOf(entry.getValue()), "UTF-8"));
                uriBuilder.append("&");
            }

            String urlNameString = url + "?" + uriBuilder.toString();
            URL realUrl = new URL(urlNameString);
            // 打开和URL之间的连接
            URLConnection connection = realUrl.openConnection();
            // 建立实际的连接
            int timeout = 1500;
            connection.setConnectTimeout(timeout);
            connection.setReadTimeout(timeout);
            connection.connect();
            // 获取所有响应头字段
            // 定义 BufferedReader输入流来读取URL的响应
            in = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            String line;
            while ((line = in.readLine()) != null) {
                result += line;
            }
            System.out.println(result);
        } catch (Exception e) {
            LoggerService.logError("aimsg call error", e);
        }
        // 使用finally块来关闭输入流
        finally {
            try {
                if (in != null) {
                    in.close();
                }
            } catch (Exception e2) {
                LoggerService.logError("aimsg call error", e2);
            }
        }
        return JsonUtils.fromStringToMap(result);
    }
    //玩家士兵数量查询
    public Map<String, Integer> calculateSoldierNum(int serverId,long uid,String codes) throws Exception{
        JdbcTemplate jdbcTemplate=CustomQueryGroupManager.instance.getGameServerDataDbTemplate(serverId);
        String sql="select soldier_map,wounded_map from user_army where user_id=?";
        String sql1="select soldiers from troop_info where user_id=?";
        Object[]args=new Object[]{uid};
        final List<Map<String, String>> armyList=new ArrayList<Map<String,String>>();
        final List<String> troopList=new ArrayList<String>();
        jdbcTemplate.query(sql, args, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    Map<String, String>map=new HashMap<String, String>();
                    map.put("soldier_map", rs.getString("soldier_map"));
                    map.put("wounded_map", rs.getString("wounded_map"));
                    armyList.add(map);
                }
                return null;
            }
        });
        
        jdbcTemplate.query(sql1, args, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    troopList.add(rs.getString("soldiers"));
                }
                return null;
            }
        });
        List<String> list=new ArrayList<String>();
        for (Map<String, String> map : armyList) {
            list.add(map.get("soldier_map"));
            list.add(map.get("wounded_map"));
        }
        list.addAll(troopList);
        Map<String, Integer> rs1=new HashMap<String, Integer>();
        for (String str:list) {
            String[] arr = str.split(",");
            String codeName="";
            for(int i=0;i<arr.length;i++){
                if(i%2==0){
                    codeName=arr[i];
                }else{
                    if(!rs1.containsKey(codeName)){
                        rs1.put(codeName, Integer.valueOf(arr[i]));
                    }else{
                        rs1.put(codeName, rs1.get(codeName)+Integer.valueOf(arr[i]));
                    }
                }
            }
        }
        String[] codeName1 = codes.split(",");
        Map<String, Integer> result=new HashMap<String, Integer>();
        result.put("total", 0);
        for (String name : codeName1) {
            if(rs1.containsKey(name)){
                result.put(name, rs1.get(name));
                result.put("total", result.get("total")+rs1.get(name)); 
            }
        }
        return result;
    }
    
    //神秘学院查询
    public List<Map> queryMagicalCollegeInfo(String serverIds) throws Exception{
        List<Map<String, Map<String, Integer>>> result=new ArrayList<Map<String, Map<String, Integer>>>();
        String[]sids=serverIds.split(",");
        for (final String sid : sids) {
            int serverId=Integer.valueOf(sid);
            DbConnectConfig dbConfig = GiftReportService.CustomQueryServiceNew.getJdbcTemplate(QueryServerType.gameserver, serverId);
            JdbcTemplate template=new JdbcTemplate(new DataSourceImpl(GiftReportService.getConnection(dbConfig)));
            List<Map> rs=(List<Map>)template.query("SELECT magics FROM tech_academy where magics is not null and magics!=\"\"", new ResultSetExtractor(){
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    List<Map> tem=new ArrayList<Map>();
                    //封装每条记录
                    while(rs.next()){
                        Map<String,Object> temMap=new HashMap();
                        String magics=rs.getString("magics");
                        String[] arr = magics.split(",");
                        List<String> temList=new ArrayList<String>();
                        for(int i=0;i<arr.length;i++){
                            if(i%2!=0){
                                String t=arr[i-1]+","+arr[i];
                                temList.add(t);
                            }
                        }
                        temMap.put("list", temList);
                        tem.add(temMap);
                    }
                    return tem;
                }
            });
            //获取所有的类别
            Set<String> set=new HashSet<String>();
            for (Map map : rs) {
                set.addAll((List<String>)(map.get("list")));
            }
            //为每种类别（gig+level唯一）统计数量
            Map<String, Map<String, Integer>> mapmap=new HashMap<String, Map<String, Integer>>();
            for (String s : set) {
                if(!mapmap.containsKey(s)){
                    Map<String, Integer> t=new HashMap<String, Integer>();
                    t.put("count", 0);
                    t.put("serverId", serverId);
                    mapmap.put(s, t);
                }
                Map<String, Integer> ss = mapmap.get(s);
                for (Map map : rs) {
                    List<String> l = (List<String>)(map.get("list"));
                    if(l.contains(s)){
                        Integer value=ss.get("count")+1;
                        ss.put("count", value);
                    }
                }
            }
            result.add(mapmap);
        }
        
        List<Map> result1=new ArrayList<Map>();
        for (Map<String, Map<String, Integer>> map : result) {
            Set<String> keys = map.keySet();
            Iterator<String> its = keys.iterator();
            while(its.hasNext()){
                Map temMap=new HashMap();
                String gid_level=its.next();
                Map<String, Integer> m=map.get(gid_level);
                String[]arr=gid_level.split(",");
                temMap.put("gid", arr[0]);
                temMap.put("level", arr[1]);
                temMap.put("count", m.get("count"));
                temMap.put("serverId", m.get("serverId"));
                result1.add(temMap);
            }
        }
        return result1;
    }

    //查询每个联盟每场战斗后参战人员的数值的均值
    public Map<Long, Integer> queryUsersNum(int groupId) throws Exception{
        JdbcTemplate dbTool = WorkingGroupManager.instance.getAllianceWarDBTemplate(groupId);
        //JdbcDBTool dbTool = null;
        Map<Long, Integer> map = new HashMap();
        List<Long> allianceIds = dbTool.queryForList("select id from cross_alliance", Long.class);
        //allianceIds = allianceIds.subList(0, 10);
        for (long allianceId : allianceIds) {
            List<Long> warIds = dbTool.queryForList("select id from alli_battle where (attack_alliance_id=" + allianceId + " or defend_alliance_id=" + allianceId
                    + ") and war_status=2 order by declare_time desc limit 6", Long.class);
            if (warIds.size() > 0) {
                int count = dbTool.queryForInt("select count(1) from cross_user_war w, cross_user u where w.war_id in (" + convertListToString(warIds)
                        + ") and w.user_id=u.id and u.alliance_id=" + allianceId);
                map.put(allianceId, count / warIds.size());
            } else {
                //map.put(allianceId, 0);
            }
        }
        return map;
    }
    private String convertListToString(Collection<Long> list){
        StringBuilder sb=new StringBuilder();
        for(Long n:list){
            sb.append(n+",");
        }
        String result=sb.toString();
        result=result.substring(0,result.lastIndexOf(","));
        return result;
    }
    
    public String getQueryKey(String args){
         String k =args.replaceAll(",", "");
        return k.length()>500?k.substring(0,5200):k;
    }
    
    public List<Map<String,String>> queryList(int queryId, String serverId, Map conditions) throws Exception{
        QueryData dataMap = queryData(queryId,serverId,conditions);
        return dataMap==null?null:dataMap.getMapList();
    }
    /**
     * 查询服务器开服时间
     * */
    public Date getOpenServerTime(int server_id) throws Exception{
        JdbcTemplate activityTemplate = CustomQueryGroupManager.instance.getActivityDbTemplate();
        Long dateStamp=(Long)activityTemplate.query("SELECT open_time FROM activity.server_loop_open_time where server_id="+server_id, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if(rs.next()) return rs.getLong("open_time");
                return null;
            }
        });
        return dateStamp==null?null:new Date(dateStamp);
    }
    /**
     * 获取开服时间
     * */
    public String getOpenServerTime(int server_id,String pattern,TimeZone zone) throws Exception{
        return DateUtil.getInstance().format(pattern, zone, getOpenServerTime(server_id));
    }
    
    /**
     * 获取各类型推荐服及次新服serverId
     * */
    public Map<String,String> getSuggestServerId(int is_cn_group) throws Exception{//1国服  0国际服
        final Map<String,String> map=new HashMap<String,String>();
        CustomQueryGroupManager.instance.getSsoDbTemplate().query("select id  from server_info where is_cn_group="+is_cn_group+" and status=1 and id <9000 and is_open=1 group by id order by id desc limit 2", new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                Integer key=0;
                while(rs.next()) {
                    map.put(Integer.toString(key), Integer.toString(rs.getInt("id")));
                    key++;
                }
                return null;
            }
        });
        return map;
    }
    
  
   
}
