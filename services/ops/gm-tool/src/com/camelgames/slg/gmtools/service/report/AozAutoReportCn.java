package com.camelgames.slg.gmtools.service.report;

import java.io.FileInputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.Set;

import org.apache.commons.lang.StringUtils;
import org.apache.http.ParseException;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfigManager;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.ActivityService;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.slg.gmtools.service.query.QueryData;
import com.camelgames.tools.TextTemplateWrapper;
import commontools.FreeMarkerManager;
import commontools.ReportCommon;
import commontools.UcloudMailSender;

public class AozAutoReportCn  extends ReportService{
    private static String Autohtml=null;
    
    private Properties queryProp;
    private static String template_file="aozAutoReport.html";
    private String channelGroup;
    public AozAutoReportCn(){}
    public AozAutoReportCn(String channelGroup) throws Exception{
        this.channelGroup = channelGroup;
        Properties prop = new Properties();
        prop.load(new FileInputStream("conf/AozAutoReportCn.properties"));
        this.queryProp = prop;
        if(!StringUtils.isEmpty(queryProp.getProperty("template_file"))){
            template_file =  queryProp.getProperty("template_file");
        }
        
    }
    public static String getAutohtml() {
        return Autohtml;
    }
    public static void setAutohtml(String autohtml) {
        Autohtml = autohtml;
    }

    public static final int working_root_id = 1;
    private static final String report_basic_everday_1Id = "report_basic_everday_1Id";//"";// 自动日报-1_日常基础日报
    private static final String report_basic_everday_2Id = "report_basic_everday_2Id";//635;// 自动日报-2_日常基础日报748
    private static final String report_basic_everday_summarizing = "report_basic_everday_summarizing";//636;// 自动日报-3_汇总每日报告
    private static final String report_basic_everday_summarizing4 = "report_basic_everday_summarizing4";//637;// 自动日报-4_汇总每日报告
    private static final String report_basic_everday_summarizing5 = "report_basic_everday_summarizing5";//638;// 自动日报-5_汇总每日报告
    private static final String report_basic_everday_summarizing6 = "report_basic_everday_summarizing6";//639;// 自动日报-6_付费率
    private static final String report_basic_everday_summarizing6_1 = "report_basic_everday_summarizing6_1";//640;// 自动日报-6.1_留存率
    private static final String report_basic_everday_summarizing6_2 = "report_basic_everday_summarizing6_2";//641;// 自动日报-6.2_留存率
    private static final String report_basic_everday_summarizing6_3 = "report_basic_everday_summarizing6_3";//642;// 自动日报-6.3_用户价值
    private static final String report_basic_everday_summarizing7 = "report_basic_everday_summarizing7";//643;// 自动日报-7_付费率
    private static final String report_basic_everday_summarizing7_1 = "report_basic_everday_summarizing7_1";//644;// 自动日报-7.1_付费留存
    private static final String report_basic_everday_summarizing7_2 = "report_basic_everday_summarizing7_2";//645;// 自动日报-7.2_留存率
    private static final String report_basic_everday_summarizing7_3 = "report_basic_everday_summarizing7_3";//646;// 自动日报-7.2_留存率
    private static final String report_basic_everday_summarizing8 = "report_basic_everday_summarizing8";//647;//自动日报-8_付费水平/DAU
    private static final String report_basic_everday_summarizing9 = "report_basic_everday_summarizing9";//648;//自动日报-8_付费水平/DAU
    private static final String report_basic_everday_summarizing10 = "report_basic_everday_summarizing10";//649;//自动日报-10_全部/次新/新服
    private static final String report_basic_everday_summarizing11 = "report_basic_everday_summarizing11";//650;//11_全服LTV
    private static final String report_basic_everday_summarizing12 = "report_basic_everday_summarizing12";//651;//12_LTV趋势
    private static final String report_basic_everday_summarizing13 = "report_basic_everday_summarizing13";//652;//13_分服留存数据
    private static final String report_basic_everday_summarizing14 = "report_basic_everday_summarizing14";//653;//14_服务器累计回收数据
    private static final String report_basic_everday_summarizing15 = "report_basic_everday_summarizing15";//10220;//15_服务器
    
    private static final String report_basic_everday_summarizing16 = "report_basic_everday_summarizing16";//10242;//
    private static final String report_basic_everday_summarizing20 = "report_basic_everday_summarizing20";//10295;
    private static final String report_basic_everday_summarizing17 = "report_basic_everday_summarizing17";//10246;//设备DAU
    private static final String report_basic_everday_summarizing18 = "report_basic_everday_summarizing18";//10247;//7日DAU
    private static final String report_basic_everday_summarizing19 = "report_basic_everday_summarizing19";//10254;//付费DAU-登录渠道
    
    private static final String report_basic_everday_summarizing22 = "report_basic_everday_summarizing22";//10454;//单点库各级连接转化率&5级率_按user_id计数
    private static final String report_basic_everday_summarizing23 = "report_basic_everday_summarizing23";//10453;//单点库各级连接转化率&5级率_按af_device_id计数
    private static final String report_basic_everday_summarizing24 = "report_basic_everday_summarizing24";//10538;//dau_pay,设备dau
 
    private String getQueryChaannelGroupStr(){
        String[] channels = channelGroup.split(",");
        String str = "";
        for(String channel:channels){
           if(str.length()>0){
               str =str + ",";
           }
            str=str + "'"+channel+"'";
            
        }
        return str;
    }
    private List<String> getQueryChaannelGroupList(){
        String[] channels = channelGroup.split(",");
        List<String> list =new ArrayList<String>();
        for(String channel:channels){
           list.add(channel);
            
        }
        return list;
    }
    
    private Map addCHannelGroupToConditionMap(Map map){
        map.put(CustomQueryConfigManager.channel_group_param_name, getQueryChaannelGroupStr());
       return map;
    }
    /**
     * 单点库各级连接转化率&5级率_按user_id计数
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> getSSOConversionFiveByUserId(Date currentDate, boolean isCamel) throws Exception{
        String definString = 
            ReportCommon.getAssignDate(
                            (String)ReportCommon.getParamsDate("","yyyy-MM-dd","date1").get("@@date1"), "day", 9, false,"yyyy-MM-dd");
        Map conditionMap = ReportCommon.getParamsDate(definString,"yyyy-MM-dd","date2");
        conditionMap.put("@@date1", definString);
        Map mapDeviceDAU = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing22)),"", addCHannelGroupToConditionMap(conditionMap),false);
        List<Map> result = (List<Map>) ReportCommon.getMapformat(mapDeviceDAU);
        System.out.println(result.toString());
        return result;
    }
    public List<Map> getSSOConversionFiveByafId(Date currentDate, boolean isCamel) throws Exception{
        String definString = 
            ReportCommon.getAssignDate(
                            (String)ReportCommon.getParamsDate("","yyyy-MM-dd","date1").get("@@date1"), "day", 9, false,"yyyy-MM-dd");
        Map conditionMap = ReportCommon.getParamsDate(definString,"yyyy-MM-dd","date2");
        conditionMap.put("@@date1", definString);
        Map mapDeviceDAU = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing23)),"", addCHannelGroupToConditionMap(conditionMap),false);
        List<Map> result = (List<Map>) ReportCommon.getMapformat(mapDeviceDAU);
        System.out.println(result.toString());
        return result;
    }
    
    
    
    /**
     * 在线时间
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> getUserOnlineTiem(Date currentDate, boolean isCamel) throws Exception {
        String serverid = getAllServerIdNotContainMerage(false);
        
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing16)),serverid, addCHannelGroupToConditionMap( new HashMap()),false);
        Map mapUidTal = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing20)),serverid,  addCHannelGroupToConditionMap(new HashMap()),false);
        List keyList = (List) map.get("column");
        
        
        
        List<Map> listUidTalSum = (List<Map>) ReportCommon.sumAllServersToDate(mapUidTal, "date_id", "server_id");
        
        List<List> valueList = (List<List>) map.get("data");
        List<Map> result = new ArrayList<Map>();
        List<Map> resultMost = new ArrayList<Map>();
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){
              String valueString = (String) listV.get(j);
              String key = (String) keyList.get(j);
              mapTemp.put(key, valueString);
          }
          result.add(mapTemp);
        }
        List<String> date = new LinkedList<String>();
        for(Map map2 :result){
            String dateId = (String) map2.get("date_id");
            if(!date.contains(dateId)){
                date.add(dateId);
            }
        }
        
        
        for(String dateIdString:date){
            Map resultMostMap = new LinkedHashMap();
            for(Map map4 : result){
                String dateMap = (String) map4.get("date_id");
                if(dateIdString.equals(dateMap)){
                    int user30min =Integer.valueOf((String) map4.get("30min"));
                    int user30min_1h = Integer.valueOf((String) map4.get("30min-1h"));
                    int user1h_3h = Integer.valueOf((String) map4.get("1h-3h"));
                    int user3h_5h = Integer.valueOf((String) map4.get("3h-5h"));
                    int user5h_7h = Integer.valueOf((String) map4.get("5h-7h"));
                    int user7h_10h = Integer.valueOf((String) map4.get("7h-10h"));
                    int user10h_20h = Integer.valueOf((String) map4.get("10h-20h"));
                    int userOver20h = Integer.valueOf((String) map4.get("20h+"));
                    int user30minMap =  (Integer) (resultMostMap.get("user30min") == null? 0: resultMostMap.get("user30min"));
                    int user30min_1hMap = (Integer) (resultMostMap.get("user30min_1h") == null? 0: resultMostMap.get("user30min_1h"));
                    int user1h_3hMap = (Integer) (resultMostMap.get("user1h_3h") == null? 0: resultMostMap.get("user1h_3h"));
                    int user3h_5hMap =(Integer) (resultMostMap.get("user3h_5h") == null? 0: resultMostMap.get("user3h_5h"));
                    int user5h_7hMap = (Integer) (resultMostMap.get("user5h_7h") == null? 0: resultMostMap.get("user5h_7h"));
                    int user7h_10hMap = (Integer) (resultMostMap.get("user7h_10h") == null? 0: resultMostMap.get("user7h_10h"));
                    int user10h_20hMap = (Integer) (resultMostMap.get("user10h_20h") == null? 0: resultMostMap.get("user10h_20h"));
                    int userOver20hMap = (Integer) (resultMostMap.get("userOver20h") == null? 0: resultMostMap.get("userOver20h"));
                    resultMostMap.put("date_id", dateMap);
                    resultMostMap.put("user30min",user30minMap+=user30min);
                    resultMostMap.put("user30min_1h", user30min_1hMap+=user30min_1h);
                    resultMostMap.put("user1h_3h", user1h_3hMap+=user1h_3h);
                    resultMostMap.put("user3h_5h", user3h_5hMap+=user3h_5h);
                    resultMostMap.put("user5h_7h", user5h_7hMap+=user5h_7h);
                    resultMostMap.put("user7h_10h", user7h_10hMap+=user7h_10h);
                    resultMostMap.put("user10h_20h", user10h_20hMap+=user10h_20h);
                    resultMostMap.put("userOver20h", userOver20hMap+=userOver20h);
                }
            }
            resultMost.add(resultMostMap);
        }
        System.out.println(resultMost.toString());
        for(Map<String, Object> map2 : resultMost){
            String data2 = (String) map2.get("date_id");
            for(Map map3 :listUidTalSum){
                String data3 = (String) map3.get("date_id");
              //  int uid_total = (Long) (map3.get("uid_total"));
                int uid_total  = Integer.parseInt(String.valueOf((map3.get("uid_total")))); 
                if (data2.equals(data3)) {
                    for(Entry<String, Object> entry : map2.entrySet()){
                        String key = entry.getKey();
                        if(!key.contains("date_id")){
                            int value = (Integer) entry.getValue();
                            double resultPre = Double.valueOf(value) / Double.valueOf(uid_total);
                            map2.put(key, ReportCommon.getNumberPrecent((String.valueOf(resultPre))));
                        }
                       
                    }
                }
            }
        }
        
        return resultMost;
    }
    /**
     * 自动日报分块1 
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> getTotalStatDate(Date currentDate, boolean isCamel) throws Exception {
        QueryData data = CustomQueryService.instance.queryData(Integer.parseInt(queryProp.getProperty(isCamel ? report_basic_everday_1Id : report_basic_everday_1Id)), "", addCHannelGroupToConditionMap(new HashMap()));
        List<Map> dataList = new LinkedList<Map>();
        List<Map> result = new ArrayList<Map>();
        String[] tietle = {"累计新增","累计付费","近7日日均付费","近30日日均付费","本月累计","本月日均","每日总DAU"};
        String[] dataSource = {"nu_count","currency","currencySeven","currencythirty","mon_currency","mon_day_currency","dau"};
        int num = data.size() ;
        if (data != null){
            for(int i = 0; i < num ; i++){
                Map values = new HashMap();
                Map valuesResult = new HashMap();
                values.put("type", data.getvalue(i, "type"));
                String nu_count =  (String) (data.getvalue(i, "nu_count") == null ? "0" :String.valueOf(data.getvalue(i, "nu_count")));
                values.put("nu_count", parseDoubleValue(new BigDecimal(nu_count).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                values.put("currency", parseDoubleValue(new BigDecimal((String) data.getvalue(i, "currency")== null ? "0" :(String) data.getvalue(i, "currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                //values.put("every_DAU", parseDoubleValue(new BigDecimal(data.getvalue(0, "every_DAU")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                values.put("currencySeven", parseDoubleValue(new BigDecimal((String) data.getvalue(i, "7currency") == null ? "0" : (String) data.getvalue(i, "7currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                values.put("currencythirty", parseDoubleValue(new BigDecimal((String)data.getvalue(i, "30currency")== null ? "0" :(String) data.getvalue(i, "30currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                values.put("mon_currency", parseDoubleValue(new BigDecimal((String)data.getvalue(i, "mon_currency") == null ? "0" :(String)data.getvalue(i, "mon_currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                values.put("mon_day_currency", parseDoubleValue(new BigDecimal((String)data.getvalue(i, "mon_day_currency") == null ? "0":(String)data.getvalue(i, "mon_day_currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                values.put("dau", parseDoubleValue(new BigDecimal((String)data.getvalue(i, "dau") == null ? "0" :(String)data.getvalue(i, "dau")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                dataList.add(values);
               
            }  
           
            for(int j = 0;j<tietle.length;j++){
                Map resultMap = new HashMap();
                resultMap.put("titile", tietle[j]);
                for(int i = 0;i<dataList.size();i++){
                    Map map = dataList.get(i);
                    String valueKey = dataSource[j];
                    String value = (String) map.get(valueKey);
                    if(map.get("type").equals("total")){
                        resultMap.put("total", value);
                    }else if(map.get("type").equals("agent")){
                        resultMap.put("agent",value);
                    }else if(map.get("type").equals("support")){
                        resultMap.put("support",value);
                    }
                }
                result.add(resultMap);
               // resultMap.clear();
            }
        }else{
            return null;
        }
        return result;
    } 
    /**
     * 自动日报分块1 2_日常基础日报
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */   
    public List<Map> getTotalStatDate2(Date currentDate, boolean isCamel) throws Exception {
        QueryData data = CustomQueryService.instance.queryData(Integer.parseInt(queryProp.getProperty(isCamel ? report_basic_everday_2Id : report_basic_everday_2Id)), "", addCHannelGroupToConditionMap(new HashMap()));
        List<Map> dataList = new LinkedList<Map>();
        List<Map> result = new ArrayList<Map>();
        List<Map> resultSort = new ArrayList<Map>();
        List<Integer> serverIds = new ArrayList<Integer>();
        List<Integer> serverIdsResult = new ArrayList<Integer>();
        int num = data.size() ;
        if (data != null){
            for(int i = 0; i < num ; i++){
                Map values = new HashMap();
                values.put("type", data.getvalue(i, "type"));
                values.put("server_id", parseDoubleValue(new BigDecimal(data.getvalue(i, "server_id")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                values.put("nu_count", parseDoubleValue(new BigDecimal(data.getvalue(i, "nu_count")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                values.put("currency", parseDoubleValue(new BigDecimal(data.getvalue(i, "currency")).setScale(2, BigDecimal.ROUND_HALF_EVEN).doubleValue()));
                dataList.add(values);
                String server_idString = data.getvalue(i, "server_id");
                int serverid = Integer.parseInt(server_idString);
                serverIds.add(serverid);
            }
            Set<Integer> set = new HashSet<Integer>();
            for(Integer serverid : serverIds){
                if(set.add(serverid)){
                    serverIdsResult.add(serverid);
                }
            }
            for(int j = 0; j < serverIdsResult.size();j++){
                Map resultMap = new HashMap();
                resultMap.put("server_id", serverIdsResult.get(j));
                for(int i = 0;i<dataList.size();i++){
                    Map map = dataList.get(i);
                    int server_id = serverIdsResult.get(j);
                    String server_idMapString = (String) map.get("server_id");
                    int server_idMap = Integer.parseInt(server_idMapString);
                    if((map.get("type").equals("total"))&& (server_id == server_idMap)){
                        resultMap.put("nu_count_Total", map.get("nu_count"));
                        resultMap.put("currency_Total", map.get("currency"));
                    }else if((map.get("type").equals("agent")) && (server_id == server_idMap)){
                        resultMap.put("nu_count_Agent", map.get("nu_count"));
                        resultMap.put("currency_Agent", map.get("currency"));
                    }else if((map.get("type").equals("support")) && (server_id == server_idMap)){
                        resultMap.put("nu_count_support", map.get("nu_count"));
                        resultMap.put("currency_support", map.get("currency"));
                    }
                }
                result.add(resultMap);
            }
        }
        List<Integer> sortServerId = new ArrayList<Integer>();
        for(int i = 0;i<result.size();i++){
            Map map3 = result.get(i);
            int serverIdIn = (Integer) map3.get("server_id");
           // int serverid = Integer.valueOf(serverIdIn);
            sortServerId.add(serverIdIn);
        }
        Collections.sort(sortServerId);
        for(int i= 0; i < result.size(); i++){
            int serverid = sortServerId.get(i);
            for(int j = 0; j < result.size(); j++){
                Map map = result.get(j);
                int serverId = (Integer)map.get("server_id");
                if(serverid == serverId){
                    resultSort.add(map);
                }
            }
        }
        return resultSort;
        
    }
    
    /**
     * 自动日报分块2 -----3_汇总每日报告
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> reportBasicEverdaySummarizing3 (Date currentDate, boolean isCamel) throws Exception {
       // QueryData data = CustomQueryService.instance.queryData(isCamel ? report_basic_everday_summarizing : report_basic_everday_summarizing, "", new HashMap());
        List<Map> result = new ArrayList<Map>();
        String serverid = "";
        String definString = 
            ReportCommon.getAssignDate(
                            (String)ReportCommon.getParamsDate("","yyyyMMdd","date").get("@@date"), "day", 15, false);
        Map conditionMap = ReportCommon.getParamsDate(definString,"yyyyMMdd","start","end");
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing,serverid)),"", addCHannelGroupToConditionMap(new HashMap()),false);
        Map map2 = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing15,serverid)),"", new HashMap(),false);
        
        Map mapDeviceDAU = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing17)),"", addCHannelGroupToConditionMap(new HashMap()),false);
        Map map27DOU = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing18)),"", addCHannelGroupToConditionMap(new HashMap()),false);
        Map mapPayDAU = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing19)),getAllServerIdNotContainMerage(false), addCHannelGroupToConditionMap(conditionMap),false);
        List keyList = (List) map.get("column");
        List<List> valueList = (List<List>) map.get("data");
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){
              String valueString = (String) listV.get(j);
              String key = (String) keyList.get(j);
              if(key.equals("r_rate")){
                  mapTemp.put(key, getNumberPrecent(valueString));
              }else if(key.equals("DAU_ARPU")){
                  mapTemp.put(key, getNumberPrecent(valueString));
              }else{
                  mapTemp.put(key, valueString);
              }
             
          }
          result.add(mapTemp);
        }
        for(Map map3 : result){
            String date = (String) map3.get("stat_date");
            List newColoum = (List) map2.get("data");
            for(int i =0;i < newColoum.size();i++){
                List data = (List) newColoum.get(i);
                if(data.get(0).equals(date)){
                    map3.put("d7dayLoginLog", data.get(1));
                    break;
                }
            }
        }
        List<Map> mapDeviceDAUList = (List<Map>) ReportCommon.getMapformat(mapDeviceDAU);
        List<Map> map27DOUList = (List<Map>) ReportCommon.getMapformat(map27DOU);
        List<Map> mapPayDAUList = (List<Map>) ReportCommon.getMapformat(mapPayDAU);
        List<Map> mapPayDAUListMeage =  ReportCommon.merageDateValue(mapPayDAUList, "instell_date", "PAU");
        ReportCommon.merageList(mapDeviceDAUList,  result, "login_date", "stat_date");
        ReportCommon.merageList(map27DOUList,  result, "login_date", "stat_date");
        ReportCommon.merageList(mapPayDAUListMeage,  result, "install_date", "stat_date");
        System.out.println(result.toString());
        return result;
    }
    
    
    
    
    
    
    /**
     * 自动日报分块2 -----4_汇总每日报告
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    @SuppressWarnings("unused")
    public List<Map> reportBasicEverdaySummarizing4 (Date currentDate, boolean isCamel) throws Exception {
         List<Map> result = new ArrayList<Map>();
         String serverid = "";
         Map conditions = new HashMap();
         conditions.put("@@server_id", server_id());
        // QueryData data = CustomQueryService.instance.queryData(isCamel ? report_basic_everday_summarizing4 : report_basic_everday_summarizing4, "", conditions);
         Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing4)),serverid, addCHannelGroupToConditionMap(conditions),false);
         List keyList = (List) map.get("column");
         List<List> valueList = (List<List>) map.get("data");
         for(List listV : valueList){
             Map mapTemp = new HashMap();
           for(int j = 0;j < listV.size();j++){
               String valueString = (String) listV.get(j);
               String key = (String) keyList.get(j);
               mapTemp.put(key, valueString);
           }
           result.add(mapTemp);
         }
         return result;
     
    }
    /**
     * 自动日报分块2 -----5_汇总每日报告
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    @SuppressWarnings("unused")
    public List<Map> reportBasicEverdaySummarizing5 (Date currentDate, boolean isCamel) throws Exception {
        List<Map> serverLoopOpenTimestimeList = ActivityService.instance.loadServerLoopOpenTime(1);
        List<Map> resultTemp = new ArrayList<Map>();
        List<Map> result = new ArrayList<Map>();
        String serverid = "";
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing5)),serverid, addCHannelGroupToConditionMap(new HashMap()),false);
        List keyList = (List) map.get("column");
        List<List> valueList = (List<List>) map.get("data");
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){
              String valueString = (String) listV.get(j);
              String key = (String) keyList.get(j);
              if(key.equals("PAY_RATE")){
                  mapTemp.put(key, getNumberPrecent(valueString));
              }else{
                  mapTemp.put(key, valueString);
              }
            
          }
          resultTemp.add(mapTemp);
        }
        
        for(int i = 0; i < resultTemp.size(); i++){
            Map map2 = resultTemp.get(i);
            String serverIdGm = (String) map2.get("server_id");
            int serverID = Integer.valueOf(serverIdGm);
            for(int j = 0;j < serverLoopOpenTimestimeList.size(); j++){
                Map serverStartMap = serverLoopOpenTimestimeList.get(j);
                int serverStart = (Integer) serverStartMap.get("server_id");
                String serverStartString = String.valueOf(serverStart);
                if(serverIdGm.equals(serverStartString)){
                    map2.put("token", serverIdGm);
                    map2.put("startDate", serverStartMap.get("server_startTime"));
                    map2.put("starDays", serverStartMap.get("server_timeT"));
                    break;
                }
               
            }
            int num = serverLoopOpenTimestimeList.size();
            if(serverID > num){
                map2.put("token", serverIdGm);
                map2.put("startDate", "还没开服");
                map2.put("starDays", "/");
                
            }
            result.add(map2);
        }
         List<Map> resultSort = new ArrayList<Map>();
         List<Integer> sortServerId = new ArrayList<Integer>();
         for(int i = 0;i<result.size();i++){
             Map map3 = result.get(i);
             String serverIdIn = (String) map3.get("server_id");
             int serveridOut = Integer.valueOf(serverIdIn);
             sortServerId.add(serveridOut);
           }
               Collections.sort(sortServerId);
               for(int i= 0; i < result.size(); i++){
                   int serverid1 = sortServerId.get(i);
                   for(int j = 0; j < result.size(); j++){
                       Map map4 = result.get(j);
                       String serverIdString = (String)map4.get("server_id");
                       int serverId = Integer.valueOf(serverIdString);
                       if(serverid1 == serverId){
                           resultSort.add(map4);
                       }
                   }
               }
        String serverids = ReportCommon.getAllServerIdNotContainMerage(false);      
        Map mapdau = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing24)),serverids, addCHannelGroupToConditionMap(new HashMap()),false);
        List<Map> mapduaList = (List<Map>) ReportCommon.getMapformat(mapdau);
        for(Map map2 : resultSort){
            String id  = (String) map2.get("server_id").toString();
            for(Map map3 : mapduaList){
                String id3 = (String) map3.get("server_id").toString();
                if(StringUtils.equals(id, id3)){
                    map2.put("dau_pay", map3.get("dau_pay"));
                    map2.put("device_dau", map3.get("device_dau"));
                }
            }
        }
        return resultSort;
    }
    
    /**
     * 自动日报分块3 -----6_付费率
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> reportBasicEverdaySummarizing6 (Date currentDate, boolean isCamel) throws Exception {
        List<Map> result = new ArrayList<Map>();
        String serverid = "";
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing6)),serverid, addCHannelGroupToConditionMap(new HashMap()),false);
      
        List keyList = (List) map.get("column");
        List<List> valueList = (List<List>) map.get("data");
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){
              String valueString = (String) listV.get(j);
              String key = (String) keyList.get(j);
              if(valueString.contains(".")){
                  mapTemp.put(key, getNumberPrecent(valueString));
              }else{
                  mapTemp.put(key, valueString);
              }
              
          }
          result.add(mapTemp);
        }
        return result;
    }
    /**
     *  自动日报分块3 -----6.1_留存率
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> reportBasicEverdaySummarizing6_1 (Date currentDate, boolean isCamel) throws Exception {
        List<Map> result = new ArrayList<Map>();
        String serverid = "";
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing6_1)),serverid, addCHannelGroupToConditionMap(new HashMap()),false);
      
        List keyList = (List) map.get("column");
        List<List> valueList = (List<List>) map.get("data");
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){
              String valueString = (String) listV.get(j);
              String key = (String) keyList.get(j);
              if(valueString.contains(".")){
                  mapTemp.put(key, getNumberPrecent(valueString));
              }else{
                  mapTemp.put(key, valueString);
              }
          }
          result.add(mapTemp);
        }
        return result;
    }
    /**
     * 自动日报分块3 -----6.2_留存率
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> reportBasicEverdaySummarizing6_2 (Date currentDate, boolean isCamel) throws Exception {
        List<Map> result = new ArrayList<Map>();
        String serverid = "";
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing6_2)),serverid, addCHannelGroupToConditionMap(new HashMap()),false);
      
        List keyList = (List) map.get("column");
        List<List> valueList = (List<List>) map.get("data");
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){
              String valueString = (String) listV.get(j);
              String key = (String) keyList.get(j);
              if(valueString.contains(".")){
                  mapTemp.put(key, getNumberPrecent(valueString));
              }else{
                  mapTemp.put(key, valueString);
              }
          }
          result.add(mapTemp);
        }
        return result;
    }
    /**
     * 自动日报分块3 6.3_用户价值
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> reportBasicEverdaySummarizing6_3 (Date currentDate, boolean isCamel) throws Exception {
        List<Map> result = new ArrayList<Map>();
        String serverid = "";
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing6_3)),serverid, addCHannelGroupToConditionMap(new HashMap()),false);
      
        List keyList = (List) map.get("column");
        List<List> valueList = (List<List>) map.get("data");
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){
              String valueString = (String) listV.get(j);
              String key = (String) keyList.get(j);
              mapTemp.put(key, valueString);
          }
          result.add(mapTemp);
        }
        return result;
    }
    
    /**
     * table3 - 7_付费率
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> reportBasicEverdaySummarizing7 (Date currentDate, boolean isCamel) throws Exception {
        List<Map> result = new ArrayList<Map>();
        String serverid = "";
        Map conditions = new HashMap();
        conditions.put("@@server_id", server_id());
       // QueryData data = CustomQueryService.instance.queryData(isCamel ? report_basic_everday_summarizing4 : report_basic_everday_summarizing4, "", conditions);
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing7)),serverid, addCHannelGroupToConditionMap(conditions),false);
        List keyList = (List) map.get("column");
        List<List> valueList = (List<List>) map.get("data");
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){
              String valueString = (String) listV.get(j);
              String key = (String) keyList.get(j);
              mapTemp.put(key, valueString);
          }
          result.add(mapTemp);
        }
        return result;
    }
    
    
    /**
     * table3 - 7.1_付费留存
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> reportBasicEverdaySummarizing7_1 (Date currentDate, boolean isCamel) throws Exception {
        List<Map> result = new ArrayList<Map>();
        String serverid = "";
        Map conditions = new HashMap();
        conditions.put("@@server_id", server_id());
       // QueryData data = CustomQueryService.instance.queryData(isCamel ? report_basic_everday_summarizing4 : report_basic_everday_summarizing4, "", conditions);
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing7_1)),serverid, addCHannelGroupToConditionMap(conditions),false);
        List keyList = (List) map.get("column");
        List<List> valueList = (List<List>) map.get("data");
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){
              String valueString = (String) listV.get(j);
              String key = (String) keyList.get(j);
              mapTemp.put(key, valueString);
          }
          result.add(mapTemp);
        }
        return result;
    }
    
    /**
     * table3 - 7.2_留存率
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> reportBasicEverdaySummarizing7_2 (Date currentDate, boolean isCamel) throws Exception {
        List<Map> result = new ArrayList<Map>();
        String serverid = "";
        Map conditions = new HashMap();
        conditions.put("@@server_id", server_id());
       // QueryData data = CustomQueryService.instance.queryData(isCamel ? report_basic_everday_summarizing4 : report_basic_everday_summarizing4, "", conditions);
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing)),serverid, addCHannelGroupToConditionMap(conditions),false);
        List keyList = (List) map.get("column");
        List<List> valueList = (List<List>) map.get("data");
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){
              String valueString = (String) listV.get(j);
              String key = (String) keyList.get(j);
              mapTemp.put(key, valueString);
          }
          result.add(mapTemp);
        }
        return result;
    }
    
    /**
     * table3 - 7.3_用户价值
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> reportBasicEverdaySummarizing7_3 (Date currentDate, boolean isCamel) throws Exception {
        List<Map> result = new ArrayList<Map>();
        String serverid = "";
        Map conditions = new HashMap();
        conditions.put("@@server_id", server_id());
       // QueryData data = CustomQueryService.instance.queryData(isCamel ? report_basic_everday_summarizing4 : report_basic_everday_summarizing4, "", conditions);
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing7_3)),serverid, addCHannelGroupToConditionMap(conditions),false);
        List keyList = (List) map.get("column");
        List<List> valueList = (List<List>) map.get("data");
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){
              String valueString = (String) listV.get(j);
              String key = (String) keyList.get(j);
              mapTemp.put(key, valueString);
          }
          result.add(mapTemp);
        }
        return result;
    }
    
    
    
    
    /**
     * table4-8_付费水平/DAU
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> reportBasicEverdaySummarizing8 (Date currentDate, boolean isCamel) throws Exception{
        List<Map> serverLoopOpenTimestimeList = ActivityService.instance.loadServerLoopOpenTime(1);
        List<Map> resultTemp = new ArrayList<Map>();
        List<Map> result = new ArrayList<Map>();
        String serverid = "";
        DecimalFormat df = new DecimalFormat("0.00");
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing8)),serverid, addCHannelGroupToConditionMap(new HashMap()),false);
        List keyList = (List) map.get("column");
        List<List> valueList = (List<List>) map.get("data");
        //从查询出来变成map格式
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){
              String valueString = (String) listV.get(j);
              String key = (String) keyList.get(j);
              mapTemp.put(key, valueString);
          }
          resultTemp.add(mapTemp);
        }
        //攒日报要求的格式，有重复的数据
      
        for(int i = 0;i < resultTemp.size();i++){
            Map dauMap = new HashMap();
            Map map1 = resultTemp.get(i);
            String date = (String) map1.get("stat_date");
            String channel = (String) map1.get("os");
            int num = result.size();
            for(int j = 0; j < resultTemp.size(); j++){
                Map dataMap = resultTemp.get(j);
                String server_idString = (String) dataMap.get("server_id");
                int server_id = Integer.valueOf(server_idString);
                String dateIn = (String) dataMap.get("stat_date");
                String channelIn = (String) dataMap.get("os");
                String dau = (String) dataMap.get("DAU");
                String pay = (String) dataMap.get("pay");
                
               if((channelIn.equals(channel)) && (dateIn.equals(date))){
                   if(dauMap.containsKey("date")){
                       dauMap.put("serverid_" + server_id + "_Dau",dau);
                       dauMap.put("serverid_" + server_id + "_Pay",df.format(Double.valueOf(pay)));
                   }else{
                       dauMap.put("date",dateIn);
                       dauMap.put("channel",channelIn);
                       dauMap.put("serverid_" + server_id + "_Dau",dau);
                       dauMap.put("serverid_" + server_id + "_Pay",df.format(Double.valueOf(pay)));
                   } 
                }else{
                    
                }
            }
        result.add(dauMap);
        }
        //去重
        List<Map> temp = new LinkedList<Map>();
        for(int i=0;i<result.size();i++){
            if(!temp.contains(result.get(i))){  
                temp.add(result.get(i));  
            }    
        }
        
        //添加total，在list中的每个map
        List<Map> resultFished = new LinkedList<Map>();
       
        for(int i = 0;i < temp.size(); i ++){
            HashMap<String, Object> map2 = (HashMap<String, Object>) temp.get(i);
            Map map3 = new HashMap();
            double totalPay = 0.00;
            int totalDau = 0;
            for(Map.Entry<String, Object> entry : map2.entrySet()){
                String key = entry.getKey();
                if(key.endsWith("Pay")){
                    String value = (String) entry.getValue();
                    double valueNumberPay = Double.parseDouble(value);
                    totalPay = valueNumberPay + totalPay;
                    //String totalDauString = String.valueOf(totalPay);
                    map3.put("totalPay", df.format(totalPay));
                    map3.put(key, value);
                } else if(key.endsWith("Dau")){
                    String value = (String) entry.getValue();
                    int valueNumberDau = Integer.parseInt(value);
                    totalDau = valueNumberDau + totalDau;
                    String totalDauString = String.valueOf(totalDau);
                    map3.put("totalDau", totalDauString);
                    map3.put(key, value);
                }else {
                    String value = (String) entry.getValue();
                    map3.put(key, value);
                }
                
            }
            resultFished.add(map3);
        }
        //取合并数据
        double totalservidPay = 0.00;
        List<Map> resultFishedF = new LinkedList<Map>();
        for(int i = 0 ;i < resultFished.size(); i++){
            Map<String,Object> map4 = new HashMap<String,Object>();
            if(i == resultFished.size()-1){
                break;
            }
            HashMap<String, Object> map2 = (HashMap) resultFished.get(i);
            HashMap<String, Object> map3 = (HashMap) resultFished.get(i + 1);
            String date2 = (String)map2.get("date");
            String date3 = (String)map3.get("date");
            for(Map.Entry<String, Object> entry2 : map2.entrySet()){
                String key2 = entry2.getKey();
                String value2 ="";
                double valueNumberPay2 =0.00;
                int valuNumerDau = 0;
                if(key2.endsWith("Pay")){
                    value2= (String) entry2.getValue();
                    if(value2 =="" || value2 == null || value2 == " "){
                        value2 = "0.0";
                    }
                    valueNumberPay2 = Double.parseDouble(value2);
                }else if(key2.endsWith("Dau")){
                    value2= (String) entry2.getValue();
                    if(value2 =="" || value2 == null || value2 == " "){
                        value2 = "0";
                    }
                    valueNumberPay2 = Double.parseDouble(value2); 
                }
                for(Map.Entry<String, Object> entry3 : map3.entrySet()){
                    String key3 = entry3.getKey();
                    String value3 = "";
                    double valueNumberPay3 = 0.00;
                    if(key3.endsWith("Pay")){
                        value3= (String) entry3.getValue();
                        if(value3 =="" || value3 == null || value3 == " "){
                            value3 = "0.0";
                        }
                        valueNumberPay3 = Double.parseDouble(value3);
                    }else if(key3.endsWith("Dau")){
                        value3= (String) entry3.getValue();
                        if(value3 =="" || value3 == null || value3 == " "){
                            value3 = "0.0";
                        }
                        valueNumberPay3 = Double.parseDouble(value3);
                    }
                    if(date2.equals(date3)){
                        if(key2.endsWith("Pay") && key2.equals(key3)){
                            totalservidPay = valueNumberPay2 + valueNumberPay3;
                            map4.put("total_" + key3, df.format(totalservidPay));
                            map4.put("date", date3);
                            map4.put("channel", "total");
                        } else if(key2.endsWith("Dau") && key2.equals(key3)){
                            valuNumerDau = Integer.valueOf((int) (valueNumberPay2 + valueNumberPay3)) ;
                            map4.put("total_" + key3, valuNumerDau);
                            map4.put("date", date3);
                            map4.put("channel", "total");
                        }
                    }
                }
            }
           if(map4.size() != 0){
               resultFishedF.add(map4);   
           }
        }
        //合并为一个list
        resultFished.addAll(resultFishedF);
        //System.out.println(resultFished.toString());
        //System.out.println(resultFished.toString());
        List<String> date = new ArrayList<String>() ;
        for(int i=0;i<resultTemp.size();i++){
            Map map3 = resultTemp.get(i);
            String dateIn = (String) map3.get("stat_date");
            date.add(dateIn);
        }
        List<String> datetemp = new ArrayList<String>() ;
        for(int i=0;i<date.size();i++){
            if(!datetemp.contains(date.get(i))){  
                datetemp.add(date.get(i));  
            }    
        }
        Collections.sort(datetemp);
        List<Map> resultFinal = new ArrayList<Map>();
        for(int j= 0;j<datetemp.size();j++){
            String dateOut = datetemp.get(j);
            for(int i = 0;i < resultFished.size();i++){
                Map map2 = resultFished.get(i);
                String dateIn = (String) map2.get("date");
                if(dateOut.equals(dateIn)){
                    resultFinal.add(map2);
                }
            }
        }
        //System.out.println(resultFinal.toString());
        return resultFinal;
    }
    public int reportBasicEverdaySummarizing8_Titile (Date currentDate, boolean isCamel) throws Exception{
        List<Map> serverLoopOpenTimestimeList = ActivityService.instance.loadServerLoopOpenTime(1);
        int num = serverLoopOpenTimestimeList.size();
        return num;
    }
    public List<Map> dauAllServer() throws Exception{
        List<Map> serverLoopOpenTimestimeList = ActivityService.instance.loadServerLoopOpenTime(1);
        List<Map> resultTemp = new ArrayList<Map>();
        List<Map> result = new ArrayList<Map>();
        String serverid = "";
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing8)),serverid, addCHannelGroupToConditionMap(new HashMap()),false);
        List keyList = (List) map.get("column");
        List<List> valueList = (List<List>) map.get("data");
        //从查询出来变成map格式
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){
              String valueString = (String) listV.get(j);
              String key = (String) keyList.get(j);
              mapTemp.put(key, valueString);
          }
          resultTemp.add(mapTemp);
        }
        
        
        /**
         * 单独把日期和服务器都拿出来
         */
        List<Integer> sortServerId = new ArrayList<Integer>();
        List<String> date = new ArrayList<String>() ;
        for(int i=0;i<resultTemp.size();i++){
            Map map3 = resultTemp.get(i);
            String serverIdIn = (String) map3.get("server_id");
            String dateIn = (String) map3.get("stat_date");
            int serveridInt = Integer.valueOf(serverIdIn);
            sortServerId.add(serveridInt);
            date.add(dateIn);
        }
        List<Integer> serverIdtemp = new ArrayList<Integer>();
        List<String> datetemp = new ArrayList<String>();
        for(int i=0;i<sortServerId.size();i++){
            if(!serverIdtemp.contains(sortServerId.get(i))){  
                serverIdtemp.add(sortServerId.get(i));  
            }    
        }
        for(int i=0;i<date.size();i++){
            if(!datetemp.contains(date.get(i))){  
                datetemp.add(date.get(i));  
            }    
        }
        Collections.sort(serverIdtemp);
        Collections.sort(datetemp);
       /**
        * 重新排序按照日期和serverId
        */
       List<Map> resultSortTemp = new ArrayList<Map>(); 
       for(int i = 0;i < datetemp.size();i++){
           String dateout = datetemp.get(i);
           for(int j = 0;j<serverIdtemp.size();j++){
              int serverIdOut = serverIdtemp.get(j);
              for(int k =0;k<resultTemp.size();k++){
                  Map map2 = resultTemp.get(k);
                  String serverIdIn = (String) map2.get("server_id");
                  String dataIn = (String) map2.get("stat_date");
                  if((Integer.valueOf(serverIdIn)) == serverIdOut && dataIn.equals(dateout)){
                      resultSortTemp.add(map2);
                  }
              }
           }
           
       }
        
        
        
        
        
        
        //System.out.println(resultSortTemp.toString());
        List<Map> resultSort = new ArrayList<Map>();
        for(int j=0;j<datetemp.size();j++){
            String channel = "";
            HashMap mapOut = new HashMap();
            List dauGoogle = new ArrayList();
            List dauios = new ArrayList();
            String dateOut = datetemp.get(j);
            for(int i = 0;i<resultSortTemp.size();i++){
                Map map2 = resultSortTemp.get(i);
                int dauOne = Integer.valueOf((String)map2.get("DAU"));
                String dataIn = (String) map2.get("stat_date");
                channel = (String) map2.get("os");
                if(dateOut.equals(dataIn) && channel.contains("google")){
                    dauGoogle.add(dauOne);
                } else if(dateOut.equals(dataIn) && channel.contains("ios")){
                    dauios.add(dauOne);
                }
              
            }
            mapOut.put("date", dateOut);
            
            mapOut.put("dauGoogle", dauGoogle);
            mapOut.put("dauios", dauios);
            resultSort.add(mapOut);
        }
        
      
        return resultSort;


        
    }
    /**
     * table5-9_新服留存数据
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> reportBasicEverdaySummarizing9 (Date currentDate, boolean isCamel) throws Exception{
        List<Map> resultTemp = new ArrayList<Map>();
        String serverid = "";
        Map conditons = new HashMap();
        conditons.put("@@server_id", server_id());
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing9)),serverid, addCHannelGroupToConditionMap(conditons),false);
        List keyList = (List) map.get("column");
        List<List> valueList = (List<List>) map.get("data");
        //从查询出来变成map格式
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){
              String valueString = (String) listV.get(j);
              String key = (String) keyList.get(j);
              mapTemp.put(key, valueString);
          }
          resultTemp.add(mapTemp);
        }
        return resultTemp;
    }
    
    /**
     * table5-10_全部/次新/新服
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> reportBasicEverdaySummarizing10 (Date currentDate, boolean isCamel) throws Exception{
        List<Map> resultTemp = new ArrayList<Map>();
        List<Map> result = new ArrayList<Map>();
        String serverid = "";
        Map conditons = new HashMap();
        conditons.put("@@server_id2", server_id2());
        conditons.put("@@server_id", server_id());
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing10)),serverid, addCHannelGroupToConditionMap(conditons),false);
        List keyList = (List) map.get("column");
        List<List> valueList = (List<List>) map.get("data");
        //从查询出来变成map格式
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){
              String valueString = (String) listV.get(j);
              String key = (String) keyList.get(j);
              mapTemp.put(key, valueString);
          }
          resultTemp.add(mapTemp);
        }
        for(int i = 0;i < resultTemp.size(); i++){
            Map dauMap = new HashMap();
            Map map1 = resultTemp.get(i);
            String date = (String) map1.get("stat_date");
            String channel = (String) map1.get("os");
            for(int j = 0; j < resultTemp.size(); j++){
                Map dataMap = resultTemp.get(j);
                String dateIn = (String) dataMap.get("stat_date");
                String channelIn = (String) dataMap.get("os");
                String days = (String) dataMap.get("days");
                String type = (String) dataMap.get("type");
                String dau = (String) dataMap.get("dnu");
                String r2 = (String) dataMap.get("r2");
                String r3 = (String) dataMap.get("r3");
                String r7 = (String) dataMap.get("r7");
                String r15 = (String) dataMap.get("r15");
                String r30 = (String) dataMap.get("r30");
                String r60 = (String) dataMap.get("r60");
               if((channelIn.equals(channel)) && (dateIn.equals(date))){
                   if(dauMap.containsKey("date")){
                       dauMap.put(type + "_Dau",dau);
                       dauMap.put(type + "_r2",getNumberPrecent(r2));
                       dauMap.put(type + "_r3",getNumberPrecent(r3));
                       dauMap.put(type + "_r7",getNumberPrecent(r7));
                       dauMap.put(type + "_r15",getNumberPrecent(r15));
                       dauMap.put(type + "_r30",getNumberPrecent(r30));
                       dauMap.put(type + "_r60",getNumberPrecent(r60));
                   }else{
                       dauMap.put("date",dateIn);
                       dauMap.put("channel",channelIn);
                       dauMap.put("days",days);
                       dauMap.put(type + "_Dau",dau);
                       dauMap.put(type + "_r2",getNumberPrecent(r2));
                       dauMap.put(type + "_r3",getNumberPrecent(r3));
                       dauMap.put(type + "_r7",getNumberPrecent(r7));
                       dauMap.put(type + "_r15",getNumberPrecent(r15));
                       dauMap.put(type + "_r30",getNumberPrecent(r30));
                       dauMap.put(type + "_r60",getNumberPrecent(r60));
                   } 
                }else{
                    
                }
            }
        result.add(dauMap);
        }
        
        //去重
        List<Map> temp = new LinkedList<Map>();
        for(int i=0;i<result.size();i++){
            if(!temp.contains(result.get(i))){  
                temp.add(result.get(i));  
            }    
        }
        return temp;
    }
    /**
     * 11_全服LTV
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> reportBasicEverdaySummarizing11(Date currentDate, boolean isCamel) throws Exception{
        List<Map> result = new ArrayList<Map>();
        List<Map> resultTemp = new ArrayList<Map>();
        List<Map> resultPerson = new ArrayList<Map>();
        String serverid = "";
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing11)),serverid, addCHannelGroupToConditionMap(new HashMap()),false);
        List keyList = (List) map.get("column");
        List<List> valueList = (List<List>) map.get("data");
        //从查询出来变成map格式
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){
              String valueString = (String) listV.get(j);
              String key = (String) keyList.get(j);
              if(valueString.equals("total_uid")){
                  mapTemp.put(key, "总人数");
              }else if(valueString.equals("total_pay")){
                  mapTemp.put(key, "总付费");
              }else{
                  mapTemp.put("T"+key,valueString);
              }
             
          }
          resultTemp.add(mapTemp);
        }
        
        for(int i = 0; i < resultTemp.size(); i ++){
            if(i == resultTemp.size()-1){
                break;
            }
            Map<String,Object> map2 = resultTemp.get(i);
            Map<String,Object> map3 = resultTemp.get(i+1); 
            String type2 = (String) map2.get("type");
            String type3 = (String) map3.get("type");
            Map<String,Object> resultMap =  new HashMap<String,Object> ();
            for(Map.Entry<String, Object> entry2 : map2.entrySet()){
                String key2 = entry2.getKey();
                String value2 = "".equals((String) entry2.getValue()) ? "0" : (String) entry2.getValue();
                for(Map.Entry<String, Object> entry3 : map3.entrySet()){
                    String key3 = entry3.getKey();
                    String value3 = (String) entry3.getValue();
                    double personValue= 0.00;
                    double personvalue3 = 0.00;
                    if(type3.contains("总付费")){
                        if(key3.equals(key2) && (!key3.equals("type"))) {
                            if(Integer.valueOf(value2) != 0){
                               personValue = Double.valueOf(value3) / Double.valueOf(value2);
                               personvalue3 =new BigDecimal(personValue).setScale(3,BigDecimal.ROUND_HALF_UP).doubleValue();
                            }
                            resultMap.put(key3, personvalue3);
                        }else{
                            resultMap.put("type", "单人价值");
                        }
                       
                    }
                    
                }
            
            }
            resultPerson.add(resultMap);
        }
        for(int i = 0 ; i < resultPerson.size();i++){
            Map map2 = resultPerson.get(i);
            resultTemp.add(map2);
        }
        return resultTemp;
        

    }
    /**
     * table8-12_LTV趋势
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> reportBasicEverdaySummarizing12(Date currentDate, boolean isCamel) throws Exception{
        List<Map> result = new ArrayList<Map>();
        List<Map> resultTemp = new ArrayList<Map>();
        List<Map> resultPerson = new ArrayList<Map>();
        String serverid = "";
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing12)),serverid, addCHannelGroupToConditionMap(new HashMap()),false);
        List<Map> serverLoopOpenTimestimeList = ActivityService.instance.loadServerLoopOpenTime(1);
        List keyList = (List) map.get("column");
        List<List> valueList = (List<List>) map.get("data");
        //从查询出来变成map格式
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){
              String valueString = (String) listV.get(j);
              String key = (String) keyList.get(j);
              mapTemp.put(key, valueString);
          }
          resultTemp.add(mapTemp);
        }
        for(int i=0; i < resultTemp.size(); i++){
            Map map2 = resultTemp.get(i);
            String serverId = (String) map2.get("server_id");
            int serverID = Integer.valueOf(serverId);
            for(int j = 0;j < serverLoopOpenTimestimeList.size(); j++){
                Map map3 = serverLoopOpenTimestimeList.get(j);
                int serverIdOffi = (Integer) map3.get("server_id");
                String serverIdOfficial = String.valueOf(serverIdOffi);
                String serverStartTime = (String) map3.get("server_startTime");
                String serverDays = (String) map3.get("server_timeT");
                if(serverId.equals(serverIdOfficial)){
                    map2.put("token", serverIdOfficial);
                    map2.put("startTime", serverStartTime);
                    map2.put("serverDays", serverDays);
                }
            }
            int num = serverLoopOpenTimestimeList.size();
            if(serverID > num){
                map2.put("token", serverId);
                map2.put("startTime", "还没开服");
                map2.put("serverDays", "/");
                
            }
        }
        
        List<Map> resultSort = new ArrayList<Map>();
        List<Integer> sortServerId = new ArrayList<Integer>();
        for(int i = 0;i<resultTemp.size();i++){
           Map map3 = resultTemp.get(i);
           String serverIdIn = (String) map3.get("server_id");
           int serveridInt = Integer.valueOf(serverIdIn);
           sortServerId.add(serveridInt);
        }
        Collections.sort(sortServerId);
        for(int i= 0; i < resultTemp.size(); i++){
           int serverid1 = sortServerId.get(i);
           for(int j = 0; j < resultTemp.size(); j++){
               Map map4 = resultTemp.get(j);
               int serverId = Integer.valueOf((String)map4.get("server_id"));
               if(serverid1 == serverId){
                   resultSort.add(map4);
               }
           }
        }
        return resultSort;
    }
    
    /**
     * table8-13_分服留存数据
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> reportBasicEverdaySummarizing13(Date currentDate, boolean isCamel) throws Exception{
        List<Map> result = new ArrayList<Map>();
        List<Map> resultTemp = new ArrayList<Map>();
        List<Map> resultPerson = new ArrayList<Map>();
        String serverid = "";
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing13)),serverid, addCHannelGroupToConditionMap(new HashMap()),false);
        List<Map> serverLoopOpenTimestimeList = ActivityService.instance.loadServerLoopOpenTime(1);
        List keyList = (List) map.get("column");
        List<List> valueList = (List<List>) map.get("data");
        //从查询出来变成map格式
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){
              String valueString = (String) listV.get(j);
              String key = (String) keyList.get(j);
              if(valueString.contains(".")){
                  mapTemp.put(key, getNumberPrecent(valueString));
              }else{
                  mapTemp.put(key, valueString);
              }
             
          }
          resultTemp.add(mapTemp);
        }
        
        for(int i=0; i < resultTemp.size(); i++){
            Map map2 = resultTemp.get(i);
            String serverId = (String) map2.get("server_id");
            int serverID = Integer.valueOf(serverId);
            for(int j = 0;j < serverLoopOpenTimestimeList.size(); j++){
                Map map3 = serverLoopOpenTimestimeList.get(j);
                int serverIdOffi = (Integer) map3.get("server_id");
                String serverIdOfficial = String.valueOf(serverIdOffi);
                String serverStartTime = (String) map3.get("server_startTime");
                String serverDays = (String) map3.get("server_timeT");
                if(serverId.equals(serverIdOfficial)){
                    map2.put("token", serverIdOfficial);
                    map2.put("startTime", serverStartTime);
                    map2.put("serverDays", serverDays);
                    break;
                }
            }
            int num = serverLoopOpenTimestimeList.size();
            if(serverID > num){
                map2.put("token", serverId);
                map2.put("startTime", "还没开服");
                map2.put("serverDays", "/");
                
            }
        }
        
        List<Map> resultSort = new ArrayList<Map>();
        List<Integer> sortServerId = new ArrayList<Integer>();
        for(int i = 0;i<resultTemp.size();i++){
           Map map3 = resultTemp.get(i);
           String serverIdIn = (String) map3.get("server_id");
           int serveridInt = Integer.valueOf(serverIdIn);
           sortServerId.add(serveridInt);
        }
        Collections.sort(sortServerId);
        for(int i= 0; i < resultTemp.size(); i++){
           int serverid1 = sortServerId.get(i);
           for(int j = 0; j < resultTemp.size(); j++){
               Map map4 = resultTemp.get(j);
               int serverId = Integer.valueOf((String)map4.get("server_id"));
               if(serverid1 == serverId){
                   resultSort.add(map4);
               }
           }
        }
        return resultSort;
        
        
        
        
        
    }
    
    
    
    
    public List<Map> reportBasicEverdaySummarizing14(Date currentDate, boolean isCamel) throws Exception{
        List<Map> result = new ArrayList<Map>();
        List<Map> resultTemp = new ArrayList<Map>();
        List<Map> resultPerson = new ArrayList<Map>();
        String serverid = "";
        Map map = CustomQueryService.instance.query(Integer.parseInt(queryProp.getProperty(report_basic_everday_summarizing14)),serverid, addCHannelGroupToConditionMap(new HashMap()),false);
        List<Map> serverLoopOpenTimestimeList = ActivityService.instance.loadServerLoopOpenTime(1);
        List keyList = (List) map.get("column");
        List<List> valueList = (List<List>) map.get("data");
        //从查询出来变成map格式
        for(List listV : valueList){
            Map mapTemp = new HashMap();
          for(int j = 0;j < listV.size();j++){//14days_avg_currency
              String valueString = (String) listV.get(j);
            //  if(valueString)
              String key = (String) keyList.get(j);
              if(key.equals("14days_avg_currency")){
                  mapTemp.put("R" + key, valueString);
              }else if(key.equals("PAY_RATE")){
                  mapTemp.put(key, getNumberPrecent(valueString));
              }else{
                  mapTemp.put(key, valueString);
              }
              
          }
          resultTemp.add(mapTemp);
        }
        
        for(int i=0; i < resultTemp.size(); i++){
            Map map2 = resultTemp.get(i);
            String serverId = (String) map2.get("server_id");
            int serverID = Integer.valueOf(serverId);
            String total_pay = (String) map2.get("total_pay");
            for(int j = 0;j < serverLoopOpenTimestimeList.size(); j++){
                Map map3 = serverLoopOpenTimestimeList.get(j);
                int serverIdOffi = (Integer) map3.get("server_id");
                String serverIdOfficial = String.valueOf(serverIdOffi);
                String serverStartTime = (String) map3.get("server_startTime");
                String serverDays = (String) map3.get("server_timeT");
                String dayAvePay = "";
                String dayAvePay2 = "";
                DecimalFormat    df   = new DecimalFormat("######0.00"); 
                if((Integer.valueOf(serverDays)) != 0){
                    dayAvePay = String.valueOf((Double.valueOf(total_pay)) / (Integer.valueOf(serverDays))) ;
                    //dayAvePay2 =new BigDecimal(Double.valueOf(dayAvePay)).setScale(2,BigDecimal.ROUND_HALF_UP).doubleValue();
                    dayAvePay2 =df.format(Double.valueOf(dayAvePay));
                }else{
                    dayAvePay = "\\";
                }
               
                if(serverId.equals(serverIdOfficial)){
                    map2.put("token", serverIdOfficial);
                    map2.put("startTime", serverStartTime);
                    map2.put("serverDays", serverDays);
                    map2.put("dayAvePay", dayAvePay2);
                }
            }
            
            int num = serverLoopOpenTimestimeList.size();
            if(serverID > num){
                map2.put("token", serverId);
                map2.put("startTime", "还没开服");
                map2.put("serverDays", "/");
                
            }
        }
        
        
        List<Map> resultSort = new ArrayList<Map>();
        List<Integer> sortServerId = new ArrayList<Integer>();
        for(int i = 0;i<resultTemp.size();i++){
           Map map3 = resultTemp.get(i);
           String serverIdIn = (String) map3.get("server_id");
           int serveridInt = Integer.valueOf(serverIdIn);
           sortServerId.add(serveridInt);
        }
        Collections.sort(sortServerId);
        for(int i= 0; i < resultTemp.size(); i++){
           int serverid1 = sortServerId.get(i);
           for(int j = 0; j < resultTemp.size(); j++){
               Map map4 = resultTemp.get(j);
               int serverId = Integer.valueOf((String)map4.get("server_id"));
               if(serverid1 == serverId){
                   resultSort.add(map4);
               }
           }
        }
        return resultSort;
      //  return resultTemp;
    
    }
    /**
     * 查询最新的server_id
     * @return
     * @throws Exception 
     */
    public List server_id() throws Exception{
        List result = new ArrayList();
        List<Map> dataList = new LinkedList<Map>();
        List<Integer> serverIds = new ArrayList<Integer>();
        List<Integer> serverIdsResult = new ArrayList<Integer>();
        boolean isCamel = true;
        String serverIdString = "";
        List<Map> serverLoopOpenTimestimeList = ActivityService.instance.loadServerLoopOpenTime(1);
       // QueryData data = CustomQueryService.instance.queryData(isCamel ? report_basic_everday_2Id : report_basic_everday_2Id, "", new HashMap());
        if (serverLoopOpenTimestimeList != null){
            for(int i = 0; i < serverLoopOpenTimestimeList.size() ; i++){
                Map map = serverLoopOpenTimestimeList.get(i);
                Map values = new HashMap();
                int server = (Integer) map.get("server_id");
                serverIds.add(server);
            }
            int max = Collections.max(serverIds);
            serverIdString = String.valueOf(max);
            result.add(serverIdString);
        }
        return result;
    }
    
    /**
     * 查询次新服的server_id
     * @return
     * @throws Exception 
     */
    public List server_id2() throws Exception{
        List result = new ArrayList();
        List<Integer> serverIds = new ArrayList<Integer>();
        String serverIdString = "";
        List<Map> serverLoopOpenTimestimeList = ActivityService.instance.loadServerLoopOpenTime(1);
       // QueryData data = CustomQueryService.instance.queryData(isCamel ? report_basic_everday_2Id : report_basic_everday_2Id, "", new HashMap());
        if (serverLoopOpenTimestimeList != null){
            for(int i = 0; i < serverLoopOpenTimestimeList.size() ; i++){
                Map map = serverLoopOpenTimestimeList.get(i);
                int server = (Integer) map.get("server_id");
                serverIds.add(server);
            }
            int max = Collections.max(serverIds) -1;
            serverIdString = String.valueOf(max);
            result.add(serverIdString);
        }
        return result;
    }
    
    
    
    
    
    
    
    
    
    
    
    private BigDecimal getBigDecimal(Object obj) {
        if (obj == null) {
            return new BigDecimal(0);
        } else if (obj instanceof String && StringUtils.isEmpty((String) obj)) {
            return new BigDecimal("0");
        }
        return new BigDecimal(obj.toString());
    }

    /**
     * 小数变成百分数，并保留2位小数
     * @param map
     * @param parentKey
     * @param key
     * @param value
     */
    private String getNumberPrecent(String obj) {
        if ((obj != null) && (obj !="") &&(obj != "")) {
            BigDecimal bigdec = new BigDecimal(obj).multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP);
            return String.valueOf(bigdec) + "%";
        } 
        return null;
       
    }
    private void setSubMapValue(Map<String, Map> map, String parentKey, String key, String value) {
        if (map.containsKey(parentKey)) {
            map.get(parentKey).put(key, value);
        } else {
            Map subMap = new HashMap();
            subMap.put(key, value);
            map.put(parentKey, subMap);

        }
    }

  
    
    public static String getAllServerIdNotContainMerage(boolean merage) throws Exception{
        JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(1);
        StringBuffer result = null ;
        LinkedHashMap<String, Object> server = null;
        int i =0;
        if(merage == true){
            server = (LinkedHashMap) jdbcTemplate.query("select id from server_info where  merge_server_id = 0 and status =1 and zone_id  = 1", new Object[] {  }, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    Map server = new LinkedHashMap();
                    while (rs.next()) {
                        server.put("id"+rs.getInt("id"), rs.getInt("id"));
                    }
                    return server;
                }
            });
        }else{
            server = (LinkedHashMap) jdbcTemplate.query("select id from server_info where id!=0 and zone_id  = 1", new Object[] {  }, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    Map server = new LinkedHashMap();
                    while (rs.next()) {
                        server.put("id"+rs.getInt("id"), rs.getInt("id"));
                    }
                    return server;
                }
            }); 
        }
       
        for(Map.Entry<String, Object> entry : server.entrySet()){
            StringBuffer valule = new StringBuffer(String.valueOf(entry.getValue())) ;
            if(i == 0){
                result = valule;
                i++;
            }else if(i > 0){
                result = result.append(","+valule);
            }else if (i == server.size()){
                result = result.append(valule);;
            }
         
        }
        return result.toString();
    }
    
    public String  createReport(Date currentDate) throws Exception {
        
        
        
        
        
        
      
        
        
        
        
        LoggerService.debug("create report start report1...");
        //if(html3!=null){return html3;}
        TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
        templateWrapper.setTemplateDiretoryPath("WEB-INF/template");
        templateWrapper.init();
        
        LoggerService.debug("create report  report1 start");
        Map pageData = new HashMap();
        
        
        List<Map> totalValue5 = this.reportBasicEverdaySummarizing5(currentDate, true);
        pageData.put("totalValue5", totalValue5);
        LoggerService.debug("create report  report1 Sheet2 finished=5_汇总每日报告");
        
        
        
        
        //自动日报分块1   1_日常基础日报
        LoggerService.debug("create report：aoz自动日报");
        LoggerService.debug("create report  report1 Sheet1");
       
        List<Map> ssoConversionFiveByUserId = this.getSSOConversionFiveByUserId(currentDate, true);
        pageData.put("ssoConversionFiveByUserId", ssoConversionFiveByUserId);
        LoggerService.debug("create report  report 单点库各级连接转化率&5级率_按user_id计数");
        
        
      
        
        List<Map> ssoConversionFiveByafId = this.getSSOConversionFiveByafId(currentDate, true);
        pageData.put("ssoConversionFiveByafId", ssoConversionFiveByafId);
        LoggerService.debug("create report  report 单点库各级连接转化率&5级率_按af_device_id计数");
        
       
        
        
        
        
        
        
        
        
        
        List<Map> totalValues = this.getTotalStatDate(currentDate, true);
        pageData.put("totalValue", totalValues);
        LoggerService.debug("create report  report1 Sheet1 finished=1_日常基础日报");
        
        
        List<Map> userOnlineTiem = this.getUserOnlineTiem(currentDate, true);
        pageData.put("userOnlineTiem", userOnlineTiem);
      //自动日报分块1  2_日常基础日报
        List<Map> totalValue2 = this.getTotalStatDate2(currentDate, true);
        pageData.put("totalValue2", totalValue2);
        LoggerService.debug("create report  report1 Sheet1 finished=2_日常基础日报");
        LoggerService.debug("create report  report1 Sheet1 finished"); 
        LoggerService.debug("create report  report1 Sheet2");
        
        
       //自动日报分块2  3_汇总每日报告
        List<Map> totalValue3 = this.reportBasicEverdaySummarizing3(currentDate, true);
        pageData.put("totalValue3", totalValue3);
        LoggerService.debug("create report  report1 Sheet2 finished=3_汇总每日报告");
        
        
        
        
        
       /* 
        //自动日报分块2  4_汇总每日报告
        List<Map> totalValue4 = this.reportBasicEverdaySummarizing4(currentDate, true);
        pageData.put("totalValue4", totalValue4);
        LoggerService.debug("create report  report1 Sheet2 finished=4_汇总每日报告");*/
        
        
       
       //自动日报分块2  5_汇总每日报告
       
        
        
     
        //自动日报分块3  6_汇总每日报告
        LoggerService.debug("create report  report1 Sheet3");
        List<Map> totalValue6 = this.reportBasicEverdaySummarizing6(currentDate, true);
        pageData.put("totalValue6", totalValue6);
        LoggerService.debug("create report  report1 Sheet3 finished=6_付费率");
        
        List<Map> totalValue6_1 = this.reportBasicEverdaySummarizing6_1(currentDate, true);
        pageData.put("totalValue6_1", totalValue6_1);
        LoggerService.debug("create report  report1 Sheet3 finished=6.1_留存率");
        List<Map> totalValue6_2 = this.reportBasicEverdaySummarizing6_2(currentDate, true);
        pageData.put("totalValue6_2", totalValue6_2);
        LoggerService.debug("create report  report1 Sheet3 finished=6.2_留存率");
         
        List<Map> totalValue6_3 = this.reportBasicEverdaySummarizing6_3(currentDate, true);
        pageData.put("totalValue6_3", totalValue6_3);
        LoggerService.debug("create report  report1 Sheet3 finished=6.3_用户价值");
        
      
        
        
       /* List<Map> totalValue7 = this.reportBasicEverdaySummarizing7(currentDate, true);
        pageData.put("totalValue7", totalValue7);
        LoggerService.debug("create report  report1 Sheet3 finished=7_付费率");
        List<Map> totalValue7_1 = this.reportBasicEverdaySummarizing7_1(currentDate, true);
        pageData.put("totalValue7_1", totalValue7_1);
        LoggerService.debug("create report  report1 Sheet3 finished=7.1_付费留存");
        List<Map> totalValue7_2 = this.reportBasicEverdaySummarizing7_2(currentDate, true);
        pageData.put("totalValue7_2", totalValue7_2);
        LoggerService.debug("create report  report1 Sheet3 finished=7.2_留存率");
        List<Map> totalValue7_3 = this.reportBasicEverdaySummarizing7_3(currentDate, true);
        pageData.put("totalValue7_3", totalValue7_3);
        LoggerService.debug("create report  report1 Sheet3 finished=7.3_用户价值");*/
        
        LoggerService.debug("create report  report1 Sheet4");
       
        /*原来位置*/
        List<Map> totalValue8 = this.reportBasicEverdaySummarizing8(currentDate, true); //页面没弄
        pageData.put("totalValue8", totalValue8);
        pageData.put("totalValue8_1", totalValue8);
        int titleNum = this.reportBasicEverdaySummarizing8_Titile(currentDate, true);
        pageData.put("num", titleNum);
        String mostCurrentServerId = (String) (this.server_id()).get(0);
        String mostCurrentServerId2 =(String)  (this.server_id2()).get(0);
        pageData.put("mostCurrentServerId", mostCurrentServerId);
        pageData.put("mostCurrentServerId2", mostCurrentServerId2);
       /* List<Map> totalValue8Dau = this.dauAllServer();
        pageData.put("totalValue8Dau", totalValue8Dau);*/
        LoggerService.debug("create report  report1 Sheet3 finished=8_付费水平/DAU");
      
       /* LoggerService.debug("create report  report1 Sheet5");
        List<Map> totalValue9 = this.reportBasicEverdaySummarizing9(currentDate, true); //页面没弄
        pageData.put("totalValue9", totalValue9);
        LoggerService.debug("create report  report1 Sheet5 finished=9_新服留存数据");*/
       
        LoggerService.debug("create report  report1 Sheet6");
        List<Map> totalValue10 = this.reportBasicEverdaySummarizing10(currentDate, true); 
        pageData.put("totalValue10", totalValue10);
        LoggerService.debug("create report  report1 Sheet6 finished=10_全部/次新/新服"); 
      
       
        LoggerService.debug("create report  report1 Sheet7");
        List<Map> totalValue11 = this.reportBasicEverdaySummarizing11(currentDate, true); //页面没弄
        pageData.put("totalValue11", totalValue11);
        LoggerService.debug("create report  report1 Sheet7 finished=11_全服LTV");
       
        LoggerService.debug("create report  report1 Sheet8");
        List<Map> totalValue12 = this.reportBasicEverdaySummarizing12(currentDate, true); //页面没弄
        pageData.put("totalValue12", totalValue12);
        
        LoggerService.debug("create report  report1 Sheet7 finished=12_LTV趋势");
        List<Map> totalValue13 = this.reportBasicEverdaySummarizing13(currentDate, true); //页面没弄
        pageData.put("totalValue13", totalValue13);
        LoggerService.debug("create report  report1 Sheet7 finished=13_分服留存数据");
        List<Map> totalValue14 = this.reportBasicEverdaySummarizing14(currentDate, true); //页面没弄
        pageData.put("totalValue14", totalValue14); 
        LoggerService.debug("create report  report1 Sheet7 finished=14_服务器累计回收数据"); 
        String html = templateWrapper.transform("aozAutoReport.html", pageData);
        System.out.println(""+html);
       // cacheMap  = pageData;
        LoggerService.debug("cacheMap已经缓存数据");
        if (html == null) {
            throw new Exception("report stat error,trans html is null");
        } 
        Autohtml = html;
        
        
        /**
        
        String userName = "yilv@camel4u.com;yezhen@camel4u.com;kai@camel4u.com;sunbeibei@camel4u.com;zhanghua@camel4u.com;jason@camel4u.com;shaxue@camel4u.com;wangjianhua@camel4u.com;guomiao@camel4u.com;longailin@camel4u.com;lijingjing@camel4u.com";
        String cUserName = "jiangwen@camel4u.com;liming@camel4u.com;zhanglong@camel4u.com;yansiqi@camelu4u.com;yangjing@camel4u.com;shangjiashuo@camel4u.com;wangfengjuan@camel4u.com";
        LoggerService.debug("给各位大佬发送邮件");
        sentReportMailMany(userName,html,cUserName);
        //UcloudMailSender.getInstance().sendMail(recipients, cc, subject, content, type);
        LoggerService.debug("邮件发送完成");
        */
       sentReportMailForOne("zhanglong@camel4u.com", html);
       
        
 
        return html;
        
    }
    
    
    
    public Map aozAutoDate(Date currentDate) throws Exception{

        
        LoggerService.debug("create report start report1...");
        
        Map pageData = new HashMap();
       
        
        List<Map> userOnlineTiem = this.getUserOnlineTiem(currentDate, true);
        pageData.put("userOnlineTiem", userOnlineTiem);
        
        
        /*
        //自动日报分块1   1_日常基础日报
        LoggerService.debug("create report：aoz自动日报");
        LoggerService.debug("create report  report1 Sheet1");
        List<Map> totalValues = this.getTotalStatDate(currentDate, true);
        pageData.put("totalVale", totalValues);
        
        
        LoggerService.debug("create report  report1 Sheet1 finished=1_日常基础日报");
       
      //自动日报分块1  2_日常基础日报
        List<Map> totalValue2 = this.getTotalStatDate2(currentDate, true);
        pageData.put("totalValue2", totalValue2);
        LoggerService.debug("create report  report1 Sheet1 finished=2_日常基础日报");
        LoggerService.debug("create report  report1 Sheet1 finished"); 
        LoggerService.debug("create report  report1 Sheet2");
        
        
       //自动日报分块2  3_汇总每日报告
        List<Map> totalValue3 = this.reportBasicEverdaySummarizing3(currentDate, true);
        pageData.put("totalValue3", totalValue3);
        LoggerService.debug("create report  report1 Sheet2 finished=3_汇总每日报告");
        
        
        
        
        
     
        
       
       //自动日报分块2  5_汇总每日报告
        List<Map> totalValue5 = this.reportBasicEverdaySummarizing5(currentDate, true);
        pageData.put("totalValue5", totalValue5);
        LoggerService.debug("create report  report1 Sheet2 finished=5_汇总每日报告");
        
        
     
        //自动日报分块3  6_汇总每日报告
        LoggerService.debug("create report  report1 Sheet3");
        List<Map> totalValue6 = this.reportBasicEverdaySummarizing6(currentDate, true);
        pageData.put("totalValue6", totalValue6);
        LoggerService.debug("create report  report1 Sheet3 finished=6_付费率");
        
        List<Map> totalValue6_1 = this.reportBasicEverdaySummarizing6_1(currentDate, true);
        pageData.put("totalValue6_1", totalValue6_1);
        LoggerService.debug("create report  report1 Sheet3 finished=6.1_留存率");
        List<Map> totalValue6_2 = this.reportBasicEverdaySummarizing6_2(currentDate, true);
        pageData.put("totalValue6_2", totalValue6_2);
        LoggerService.debug("create report  report1 Sheet3 finished=6.2_留存率");
         
        List<Map> totalValue6_3 = this.reportBasicEverdaySummarizing6_3(currentDate, true);
        pageData.put("totalValue6_3", totalValue6_3);
        LoggerService.debug("create report  report1 Sheet3 finished=6.3_用户价值");
        
      
        
        
    
 
        List<Map> totalValue8 = this.reportBasicEverdaySummarizing8(currentDate, true); //页面没弄
        pageData.put("totalValue8", totalValue8);
        pageData.put("totalValue8_1", totalValue8);
        int titleNum = this.reportBasicEverdaySummarizing8_Titile(currentDate, true);
        pageData.put("num", titleNum);
        String mostCurrentServerId = (String) (this.server_id()).get(0);
        String mostCurrentServerId2 =(String)  (this.server_id2()).get(0);
        pageData.put("mostCurrentServerId", mostCurrentServerId);
        pageData.put("mostCurrentServerId2", mostCurrentServerId2);
  
       
        LoggerService.debug("create report  report1 Sheet6");
        List<Map> totalValue10 = this.reportBasicEverdaySummarizing10(currentDate, true); 
        pageData.put("totalValue10", totalValue10);
        LoggerService.debug("create report  report1 Sheet6 finished=10_全部/次新/新服"); 
      
       
        LoggerService.debug("create report  report1 Sheet7");
        List<Map> totalValue11 = this.reportBasicEverdaySummarizing11(currentDate, true); //页面没弄
        pageData.put("totalValue11", totalValue11);
        LoggerService.debug("create report  report1 Sheet7 finished=11_全服LTV");
       
        LoggerService.debug("create report  report1 Sheet8");
        List<Map> totalValue12 = this.reportBasicEverdaySummarizing12(currentDate, true); //页面没弄
        pageData.put("totalValue12", totalValue12);
        
        LoggerService.debug("create report  report1 Sheet7 finished=12_LTV趋势");
        List<Map> totalValue13 = this.reportBasicEverdaySummarizing13(currentDate, true); //页面没弄
        pageData.put("totalValue13", totalValue13);
        LoggerService.debug("create report  report1 Sheet7 finished=13_分服留存数据");
        List<Map> totalValue14 = this.reportBasicEverdaySummarizing14(currentDate, true); //页面没弄
        pageData.put("totalValue14", totalValue14); 
        LoggerService.debug("create report  report1 Sheet7 finished=14_服务器累计回收数据"); 
        
        */
        return pageData;
        
    
    }
   
    /**
     * 多人发送邮件，抄送
     * @param doubleValue
     * @return
     * @throws IOException 
     * @throws ParseException 
     */
    public void sentReportMailMany(String username,String html,String ccUserName) throws ParseException, IOException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.CHINESE);
        String week = sdf.format(new Date(System.currentTimeMillis() - 3600 * 24 * 1000));
        String title = "AOZ日报表：" + week + " 数据汇总";
       
        LoggerService.debug("report  report send mail to 多人发送" );
        UcloudMailSender.getInstance().sentHttpemailCC(username, html,ccUserName, title);
        LoggerService.debug("report  report send mail to 发送完成" );

    }
    
    /**
     * 多人发送邮件，抄送
     * @param doubleValue
     * @return
     * @throws IOException 
     * @throws ParseException 
     */
    public void sentReportMailForOne(String username,String html) throws ParseException, IOException {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.CHINESE);
        String week = sdf.format(new Date(System.currentTimeMillis() - 3600 * 24 * 1000));
        String title = "AOZ日报表：" + week + " 数据汇总";
       
        LoggerService.debug("report  report send mail to 多人发送" );
        UcloudMailSender.getInstance().sentHttpemail(username, html, title);
        LoggerService.debug("report  report send mail to 发送完成" );

    }
    public static String parseDoubleValue(Object doubleValue) {
        if (doubleValue == null) {
            return null;
        }
        if (StringUtils.isEmpty(doubleValue.toString())) {
            return null;
        }
        try {
            Double.valueOf(doubleValue.toString());
        } catch (Exception e) {
            LoggerService.logError("report parse double value error", e);
            return "0.00";
        }
        DecimalFormat df = new DecimalFormat("#,###.##");
        return df.format(Double.valueOf(doubleValue.toString()));
    }

    @Override
    protected String handleHtml(String resourceId) throws Exception {
        return FreeMarkerManager.getInstance().transform(template_file, handle(null,false));
    }

    @Override
    protected Map<String, Object> handle(String projectId, boolean clearCache) throws Exception {
        
        LoggerService.debug("通过新方式发送自动日报");
        LoggerService.debug("create report start report1...");
        Date currentDate = new Date();
        this.dataMap=new HashMap<String,Object>();
        
        LoggerService.debug("create report  report1 start");
        
        LoggerService.debug("create report：aoz自动日报");
        LoggerService.debug("create report  report1 Sheet1");
       
        List<Map> ssoConversionFiveByUserId = this.getSSOConversionFiveByUserId(currentDate, true);
        dataMap.put("ssoConversionFiveByUserId", ssoConversionFiveByUserId);
        LoggerService.debug("create report  report 单点库各级连接转化率&5级率_按user_id计数");
        
        List<Map> ssoConversionFiveByafId = this.getSSOConversionFiveByafId(currentDate, true);
        dataMap.put("ssoConversionFiveByafId", ssoConversionFiveByafId);
        LoggerService.debug("create report  report 单点库各级连接转化率&5级率_按af_device_id计数");
        
        List<Map> totalValues = this.getTotalStatDate(currentDate, true);
        dataMap.put("totalValue", totalValues);
        LoggerService.debug("create report  report1 Sheet1 finished=1_日常基础日报");
        
        
        List<Map> userOnlineTiem = this.getUserOnlineTiem(currentDate, true);
        dataMap.put("userOnlineTiem", userOnlineTiem);
      //自动日报分块1  2_日常基础日报
        List<Map> totalValue2 = this.getTotalStatDate2(currentDate, true);
        dataMap.put("totalValue2", totalValue2);
        LoggerService.debug("create report  report1 Sheet1 finished=2_日常基础日报");
        LoggerService.debug("create report  report1 Sheet1 finished"); 
        LoggerService.debug("create report  report1 Sheet2");
        
       //自动日报分块2  3_汇总每日报告
        List<Map> totalValue3 = this.reportBasicEverdaySummarizing3(currentDate, true);
        dataMap.put("totalValue3", totalValue3);
        LoggerService.debug("create report  report1 Sheet2 finished=3_汇总每日报告");
       
       //自动日报分块2  5_汇总每日报告
        List<Map> totalValue5 = this.reportBasicEverdaySummarizing5(currentDate, true);
        dataMap.put("totalValue5", totalValue5);
        LoggerService.debug("create report  report1 Sheet2 finished=5_汇总每日报告");
        
        //自动日报分块3  6_汇总每日报告
        LoggerService.debug("create report  report1 Sheet3");
        List<Map> totalValue6 = this.reportBasicEverdaySummarizing6(currentDate, true);
        dataMap.put("totalValue6", totalValue6);
        LoggerService.debug("create report  report1 Sheet3 finished=6_付费率");
        
        List<Map> totalValue6_1 = this.reportBasicEverdaySummarizing6_1(currentDate, true);
        dataMap.put("totalValue6_1", totalValue6_1);
        LoggerService.debug("create report  report1 Sheet3 finished=6.1_留存率");
        List<Map> totalValue6_2 = this.reportBasicEverdaySummarizing6_2(currentDate, true);
        dataMap.put("totalValue6_2", totalValue6_2);
        LoggerService.debug("create report  report1 Sheet3 finished=6.2_留存率");
        List<Map> totalValue6_3 = this.reportBasicEverdaySummarizing6_3(currentDate, true);
        dataMap.put("totalValue6_3", totalValue6_3);
        LoggerService.debug("create report  report1 Sheet3 finished=6.3_用户价值");
        LoggerService.debug("create report  report1 Sheet4");
        List<Map> totalValue8 = this.reportBasicEverdaySummarizing8(currentDate, true); 
        dataMap.put("totalValue8", totalValue8);
        dataMap.put("totalValue8_1", totalValue8);
        int titleNum = this.reportBasicEverdaySummarizing8_Titile(currentDate, true);
        dataMap.put("num", titleNum);
        String mostCurrentServerId = (String) (this.server_id()).get(0);
        String mostCurrentServerId2 =(String)  (this.server_id2()).get(0);
        dataMap.put("mostCurrentServerId", mostCurrentServerId);
        dataMap.put("mostCurrentServerId2", mostCurrentServerId2);
        LoggerService.debug("create report  report1 Sheet3 finished=8_付费水平/DAU");
        LoggerService.debug("create report  report1 Sheet6");
        List<Map> totalValue10 = this.reportBasicEverdaySummarizing10(currentDate, true); 
        dataMap.put("totalValue10", totalValue10);
        LoggerService.debug("create report  report1 Sheet6 finished=10_全部/次新/新服"); 
        LoggerService.debug("create report  report1 Sheet7");
        List<Map> totalValue11 = this.reportBasicEverdaySummarizing11(currentDate, true); //页面没弄
        dataMap.put("totalValue11", totalValue11);
        LoggerService.debug("create report  report1 Sheet7 finished=11_全服LTV");
        LoggerService.debug("create report  report1 Sheet8");
        List<Map> totalValue12 = this.reportBasicEverdaySummarizing12(currentDate, true); //页面没弄
        dataMap.put("totalValue12", totalValue12);
        LoggerService.debug("create report  report1 Sheet7 finished=12_LTV趋势");
        List<Map> totalValue13 = this.reportBasicEverdaySummarizing13(currentDate, true); //页面没弄
        dataMap.put("totalValue13", totalValue13);
        LoggerService.debug("create report  report1 Sheet7 finished=13_分服留存数据");
        List<Map> totalValue14 = this.reportBasicEverdaySummarizing14(currentDate, true); //页面没弄
        dataMap.put("totalValue14", totalValue14); 
        LoggerService.debug("create report  report1 Sheet7 finished=14_服务器累计回收数据"); 
        return dataMap;
    }

    @Override
    protected String getTitle() {
        return "【AGE of Z】自动日报表";
    }

}
