package com.camelgames.slg.gmtools.service.report;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.slg.gmtools.service.CustomQueryService;
import commontools.ReportCommon;

public class AozAutoReportNew extends ReportService{
    private static final String formatdate= "yyyy-MM-dd"; 
    private static final String params= "@@"; 
    private static final int report_basic_everday_1Id = 634;// 自动日报-1_日常基础日报
    private static final int report_basic_everday_2Id = 635;// 自动日报-2_日常基础日报748
    private static final int report_basic_everday_summarizing = 636;// 自动日报-3_汇总每日报告
    private static final int report_basic_everday_summarizing4 = 637;// 自动日报-4_汇总每日报告
    private static final int report_basic_everday_summarizing5 = 638;// 自动日报-5_汇总每日报告
    private static final int report_basic_everday_summarizing6 = 639;// 自动日报-6_付费率
    private static final int report_basic_everday_summarizing6_1 = 640;// 自动日报-6.1_留存率
    private static final int report_basic_everday_summarizing6_2 = 641;// 自动日报-6.2_留存率
    private static final int report_basic_everday_summarizing6_3 = 642;// 自动日报-6.3_用户价值
    private static final int report_basic_everday_summarizing7 = 643;// 自动日报-7_付费率
    private static final int report_basic_everday_summarizing7_1 = 644;// 自动日报-7.1_付费留存
    private static final int report_basic_everday_summarizing7_2 = 645;// 自动日报-7.2_留存率
    private static final int report_basic_everday_summarizing7_3 = 646;// 自动日报-7.2_留存率
    private static final int report_basic_everday_summarizing8 = 647;//自动日报-8_付费水平/DAU
    private static final int report_basic_everday_summarizing9 = 648;//自动日报-8_付费水平/DAU
    private static final int report_basic_everday_summarizing10 = 649;//自动日报-10_全部/次新/新服
    private static final int report_basic_everday_summarizing11 = 650;//11_全服LTV
    private static final int report_basic_everday_summarizing12 = 651;//12_LTV趋势
    private static final int report_basic_everday_summarizing13 = 652;//13_分服留存数据
    private static final int report_basic_everday_summarizing14 = 653;//14_服务器累计回收数据
    private static final int report_basic_everday_summarizing15 = 10220;//15_服务器
    
    private static final int report_basic_everday_summarizing16 = 10242;//
    private static final int report_basic_everday_summarizing20 = 10295;
    private static final int report_basic_everday_summarizing17 = 10246;//设备DAU
    private static final int report_basic_everday_summarizing18 = 10247;//7日DAU
    private static final int report_basic_everday_summarizing19 = 10254;//付费DAU-登录渠道
    
    private static final int report_basic_everday_summarizing22 = 10454;//单点库各级连接转化率&5级率_按user_id计数
    private static final int report_basic_everday_summarizing23 = 10453;//单点库各级连接转化率&5级率_按af_device_id计数
    private static final int report_basic_everday_summarizing24 = 10538;//dau_pay,设备dau
    
    /**
     * 单点库各级连接转化率&5级率_按user_id计数*/
    public List<Map> getSSOConversionFiveByUserId() throws Exception{
        Map conditionMap =  ReportCommon.replaceGetParamsDate(formatdate,params,"date",2,"day",9);
        Map mapDeviceDAU = CustomQueryService.instance.query(report_basic_everday_summarizing22,"", conditionMap,false);
        List<Map> result = (List<Map>) ReportCommon.getMapformat(mapDeviceDAU);
        return result;
    }
    
    public List<Map> getSSOConversionFiveByafId(Date currentDate, boolean isCamel) throws Exception{
        Map conditionMap =  ReportCommon.replaceGetParamsDate(formatdate,params,"date",2,"day",9);
        Map mapDeviceDAU = CustomQueryService.instance.query(report_basic_everday_summarizing23,"", conditionMap,false);
        List<Map> result = (List<Map>) ReportCommon.getMapformat(mapDeviceDAU);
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
        String serverid = ReportCommon.getServerAllIds();
        Map map = CustomQueryService.instance.query(report_basic_everday_summarizing16,serverid,  new HashMap(),false);
        Map mapUidTal = CustomQueryService.instance.query(report_basic_everday_summarizing20,serverid,  new HashMap(),false);
       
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
    
    @Override
    protected String handleHtml(String resourceId) throws Exception {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    protected Map<String, Object> handle(String projectId, boolean clearCache) throws Exception {
        // TODO Auto-generated method stub
        return null;
    }

    @Override
    protected String getTitle() {
        // TODO Auto-generated method stub
        return null;
    }

}
