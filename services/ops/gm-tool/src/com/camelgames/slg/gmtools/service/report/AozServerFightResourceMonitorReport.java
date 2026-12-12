package com.camelgames.slg.gmtools.service.report;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.CustomQueryService;

import commontools.ReportCommon;
import commontools.UcloudMailSender;

public class AozServerFightResourceMonitorReport {
    private static String Autohtml=null;
    private JdbcTemplate reportJdbc;
    String htmlTemp = "aozResouceFightServer.html";
    public static String getAutohtml() {
        return Autohtml;
    }

    public static void setAutohtml(String autohtml) {
        Autohtml = autohtml;
    }

    public static final int working_root_id = 1;
    private static final int report_basic_everday_1Id = 10301;//日报1.1
    private static final int report_basic_everday_2Id = 10302;//日报2.2
    private static final int report_basic_everday_3Id = 10303;//日报2.3
    private static final int report_basic_everday_4Id = 10246;//设备DAU
    private static final int report_basic_everday_5Id = 10247;//7日DAU
    private static final int report_basic_everday_6Id = 10254;//付费DAU-登录渠道
    private static final int report_basic_everday_7Id = 10304;//日报3.1
    private static final int report_basic_everday_8Id = 10308;//日报3.2
    private static final int report_basic_everday_9Id = 10309;//日报3.3
    private static final int report_basic_everday_10Id = 10311; //日报3.5  //需要server   
    private static final int report_basic_everday_14Id = 10310;
    
    private static final int report_basic_everday_11Id = 10314;//资源_战斗_近10天汇总数据 需要server
    private static final int report_basic_everday_12Id = 10315; //背包获得量快照
    private static final int report_basic_everday_13Id = 10319; //背包获得量快照
    private static final int report_basic_everday_15Id = 10348; //日报3.5.1
    private static final int report_basic_everday_16Id = 10347; //日报2.2.1
    
    
    /**
     * 在线时间
     * @param currentDate
     * @param isCamel
     * @return
     * @throws Exception
     */
    public List<Map> getResultData() throws Exception {
      String definString = 
            ReportCommon.getAssignDate(
                            (String)ReportCommon.getParamsDate("","yyyyMMdd","date").get("@@date"), "day", 15, false);
        Map conditionThreePointThree = ReportCommon.getParamsDate(definString,false,"date","date");
        Map reportThreePointThreeMap = CustomQueryService.instance.query(report_basic_everday_9Id,ReportCommon.getAllServerIdNotContainMerage(false),conditionThreePointThree,false);
        Map conditionMap = ReportCommon.getParamsDate(definString,"yyyyMMdd","start","end");
      
        Map reportOnePointOneMap = CustomQueryService.instance.query(report_basic_everday_1Id,"", new HashMap(),false);
        
        Map reportTwoPointTwoMap = CustomQueryService.instance.query(report_basic_everday_2Id,"", new HashMap(),false);
        Map reportTwoPointTwoOneMap = CustomQueryService.instance.query(report_basic_everday_16Id,"", new HashMap(),false);
        Map reportTwoPointThreeMap = CustomQueryService.instance.query(report_basic_everday_3Id,"", new HashMap(),false);
        Map deviceDauMap = CustomQueryService.instance.query(report_basic_everday_4Id,"", new HashMap(),false);
        Map sevenDouMap = CustomQueryService.instance.query(report_basic_everday_5Id,"", new HashMap(),false);
        Map mapPayDAU = CustomQueryService.instance.query(report_basic_everday_6Id,ReportCommon.getAllServerIdNotContainMerage(false), conditionMap,false);
        
        Map reportThreePointOneMap = CustomQueryService.instance.query(report_basic_everday_7Id,"", new HashMap(),false);
        Map reportThreePointTwoMap = CustomQueryService.instance.query(report_basic_everday_8Id,"", new HashMap(),false);
        Map reportThreePointFourMap = CustomQueryService.instance.query(report_basic_everday_14Id,"", new HashMap(),false);
        Map reportThreePointFiveMap = CustomQueryService.instance.query(report_basic_everday_10Id,ReportCommon.getAllServerIdNotContainMerage(false), new HashMap(),false);
        
        Map reporthreePointFiveOneMap = CustomQueryService.instance.query(report_basic_everday_15Id,ReportCommon.getAllServerIdNotContainMerage(false), conditionMap,false);
        
        List<Map> reportOnePointOneList = (List<Map>) ReportCommon.getMapformat(reportOnePointOneMap);
        List<Map> reportTwoPointTwoList = (List<Map>) ReportCommon.getMapformat(reportTwoPointTwoMap);
        List<Map> reportTwoPointTwoOneList = (List<Map>) ReportCommon.getMapformat(reportTwoPointTwoOneMap);
        
        List<Map> reportTwoPointThreeList = (List<Map>) ReportCommon.getMapformat(reportTwoPointThreeMap);
        List<Map> deviceDauList = (List<Map>) ReportCommon.getMapformat(deviceDauMap);
        List<Map> sevenDouList = (List<Map>) ReportCommon.getMapformat(sevenDouMap);
        List<Map> mapPayDAUList = (List<Map>) ReportCommon.getMapformat(mapPayDAU);
        List<Map> reportThreePointOneList = (List<Map>) ReportCommon.getMapformat(reportThreePointOneMap);
        List<Map> reportThreePointTwoList = (List<Map>) ReportCommon.getMapformat(reportThreePointTwoMap);
        List<Map> reportThreePointThreeList = (List<Map>) ReportCommon.getMapformat(reportThreePointThreeMap);
        List<Map> reportThreePointFiveList = (List<Map>) ReportCommon.getMapformat(reportThreePointFiveMap);
        List<Map> reportThreePointFourList = (List<Map>) ReportCommon.getMapformat(reportThreePointFourMap);
        List<Map> reportThreePointFiveOneList = (List<Map>) ReportCommon.getMapformat(reporthreePointFiveOneMap);
        
        List<Map>reportThreePointFiveListSum = ReportCommon.merageDateValue(reportThreePointFiveList,"date1","total_pvp","losePower_5k","losePower_raio","losePower_5w"); ///看结果
      
        List<Map> mapPayDAUListSum = ReportCommon.merageDateValue(mapPayDAUList,"instell_date","PAU"); ///看结果
        List<Map> reportThreePointThreeSum = (List<Map>) ReportCommon.sumAllServersToDate(reportThreePointThreeMap, "date1", "server_id");
        
        List<Map> reportThreePointFiveOneListSum = ReportCommon.merageDateValue(reportThreePointFiveOneList,"date1","total_pvp","total_losePower"); ///看结果
        List<Map> reportThreePointFiveOneListSumDivision  = ReportCommon.addDivisionMap(reportThreePointFiveOneListSum,"total_losePower","total_pvp");
        
        
        
        
        List<Map> result1 = ReportCommon.mergerListMap(reportOnePointOneList, reportTwoPointTwoList, "stat_date", "date1");
        List<Map> result2 = ReportCommon.mergerListMap(result1, reportTwoPointThreeList, "stat_date", "date1");
        List<Map> result3 = ReportCommon.mergerListMap(result2, deviceDauList, "stat_date", "login_date");
        List<Map> result4 = ReportCommon.mergerListMap(result3, sevenDouList, "stat_date", "login_date");
        List<Map> result5 = ReportCommon.mergerListMap(result4, reportThreePointOneList, "stat_date", "log_date");
        List<Map> result6 = ReportCommon.mergerListMap(result5, reportThreePointTwoList, "stat_date", "date1");
        List<Map> result7 = ReportCommon.mergerListMap(result6, reportThreePointTwoList, "stat_date", "date1");
        List<Map> result8 = ReportCommon.mergerListMap(result7, mapPayDAUListSum, "stat_date", "install_date");
        List<Map> result9 = ReportCommon.mergerListMap(result8, reportThreePointFiveListSum, "stat_date", "install_date");
        List<Map> result10 = ReportCommon.mergerListMap(result9, reportThreePointThreeSum, "stat_date", "date1");
        List<Map> result11 = ReportCommon.mergerListMap(result10, reportThreePointFourList, "stat_date", "stat_date");
        List<Map> result12 = ReportCommon.mergerListMap(result11, reportThreePointFiveOneListSumDivision, "stat_date", "install_date");
        List<Map> result13 = ReportCommon.mergerListMap(result12, reportTwoPointTwoOneList, "stat_date", "cr_date1");
        
        for(Map map : result13){
            try {
                float lv5Raio = ((map.get("cost1")==null? 0l:Float.valueOf((String)map.get("cost1"))));
                long newUid = ((map.get("lv5_count")==null? 0l:Long.valueOf((map.get("lv5_count")).toString())));
                long totalMojo = ((Long) (map.get("total_mojo")==null? 0l:map.get("total_mojo")));
                long mojo1 = ((map.get("mojo1")==null? 0l:Long.valueOf((String)map.get("mojo1"))));
                long mojoBag = ( (map.get("mojo_bag")==null? 0l:Long.valueOf((String)map.get("mojo_bag"))));
                long addRes = ((map.get("add_res")==null? 0l:((Long)map.get("add_res"))));
                long regBag = ( (map.get("reg_bag")==null? 0l:Long.valueOf((String)map.get("res_bag"))));//
                long loginUid =((map.get("login_uid")==null? 0l:((Long)map.get("login_uid"))));
                float totalPvp = ((Float) (map.get("total_pvp")==null? 0f:map.get("total_pvp")));
                long loginUidCount =((map.get("login_uid_count")==null? 0l:Long.valueOf((String)map.get("login_uid_count"))));
                map.put("freeJewel", totalMojo-mojo1+mojoBag);
                if(newUid==0){
                    map.put("lv5Cost",0);
                }else{
                    double lv5Cost = Double.valueOf(String.valueOf(lv5Raio))/Double.valueOf(String.valueOf(newUid));
                    map.put("lv5Cost",ReportCommon.getNumberPointTwo(lv5Cost)); 
                }
                if(loginUid ==0){
                    map.put("userAvenResource", 0);
                }else{
                    double userAvenResource = Double.valueOf(String.valueOf((addRes + regBag)))/Double.valueOf(String.valueOf(loginUid));
                   // double userAvenResource = (addRes + regBag) / loginUid;
                    map.put("userAvenResource", ReportCommon.getNumberPointTwo(userAvenResource));
                }
                if(loginUidCount == 0){
                    map.put("joinFrightProportion", 0);
                    
                }else{
                    double joinFrightProportion = Double.valueOf(String.valueOf((totalPvp)))/Double.valueOf(String.valueOf(loginUidCount));
                    //double joinFrightProportion =  totalPvp / loginUidCount;
                    map.put("joinFrightProportion", ReportCommon.getNumberPointTwo(joinFrightProportion));
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
            
          
           
           
        }
      
        Collections.sort(result11, new Comparator<Map>(){
            @Override
            public int compare(Map o1, Map o2) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                String one = (String) o1.get("stat_date");
                String two = (String) o2.get("stat_date");
                long f1 = 0L;
                long f2 = 0L;
                try {
                    f1 = sdf.parse(one).getTime();
                    f2 = sdf.parse(two).getTime();;
                } catch (ParseException e) {
                    // TODO Auto-generated catch block
                    e.printStackTrace();
                }
               
                return f1-f2 < 0? 1 : (f1-f2 == 0? 0 : -1);
            }
           });
        System.out.println(result13.toString());
        //return result11;
        return result13;
    }
    
    
    
    
    
    
    
    
    
    
    
    
    /**?2.2 日期有问题
     */
    public List<Map> fiveLevelCost(List<Map> list) throws Exception{
        Map reportTwoPointTwoMap = CustomQueryService.instance.query(report_basic_everday_2Id,"", new HashMap(),false);
        List<Map> reportTwoPointTwoList = (List<Map>) ReportCommon.getMapformat(reportTwoPointTwoMap);   
        List<Map> resultList = new ArrayList<Map>();
        for(Map map : reportTwoPointTwoList){
            Map mapResult = new HashMap();
            String date = (String) map.get("date1");
            double lv5_raio = Double.valueOf((String)map.get("lv5_raio"));
            for(Map new_uidOnePointOne : list){
                String new_uidDate = (String) new_uidOnePointOne.get("stat_date");
                if(date.equals(new_uidDate)){
                    double new_uid = Double.valueOf((String)new_uidOnePointOne.get("new_uid"));
                    double result = lv5_raio / new_uid;
                    mapResult.put("lvfiveCost", result);
                    resultList.add(mapResult);
                }
            }
        }
        return resultList;
    }
    
    public List<Map> resourceFight() throws Exception{
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        String serverIdS = ReportCommon.getAllServerIdNotContainMerage(false);
        Map reportThreePointOneMap = CustomQueryService.instance.query(report_basic_everday_12Id,"", new HashMap(),false);
        List<Map> resourceHaveList = (List<Map>) ReportCommon.getMapformat(reportThreePointOneMap);
        List<Map> resultMap = new ArrayList<Map>();
        Map resourceFightMap = CustomQueryService.instance.query(report_basic_everday_11Id, serverIdS,new HashMap(),false);
        List<Map> resourceFightList = (List<Map>) ReportCommon.getMapformat(resourceFightMap);
        
        Map resourceRemainFightMap = CustomQueryService.instance.query(report_basic_everday_13Id, "",new HashMap(),false);
        List<Map> resourceRemainList = (List<Map>) ReportCommon.getMapformat(resourceRemainFightMap);
        
        for(Map map : resourceHaveList) {
            String serverIdMap = (String) map.get("server_id");
            String date = (String) map.get("stat_date");
            for(Map map2:resourceRemainList){
                String serverIdMap1 = (String) map2.get("server_id");
                String date1 = (String) map2.get("stat_date");
                if(StringUtils.equals(serverIdMap, serverIdMap1) && StringUtils.equals(date, date1)){
                    map.putAll(map2);
                }else if(StringUtils.equals(serverIdMap, serverIdMap1) && !StringUtils.equals(date, date1)){
                    map.put("bag_res1", "0");
                }
            }
        }
        for(int i = 0; i < serverIdS.split(",").length;i++){
            String serverId  = serverIdS.split(",")[i];
            for(Map map : resourceFightList) {
                String serverIdMap = (String) map.get("server_id");
                String date = (String) map.get("date1");
                Date dateDate = sdf.parse(date);
                if(serverIdMap.equals(serverId)){
                    for(Map map2 : resourceHaveList){
                        String serverIdMap2 = (String) map2.get("server_id");
                        String date2 = (String) map2.get("stat_date");
                        Date date2Date = sdf.parse(date2);
                        double aveUidCount = Double.valueOf((String)map.get("mojo_times")) + Double.valueOf((String)map.get("food_times")) 
                                            + Double.valueOf((String)map.get("oil_times")) + Double.valueOf((String)map.get("iron_times")) 
                                            + Double.valueOf((String)map.get("rare_times")) ;
                        double userResouceAdd = (
                                Double.valueOf((String)map.get("food_add1")) + (
                                        Double.valueOf((String)map.get("food_add1")) +  Double.valueOf((String)map.get("oil_add1"))  +
                                        Double.valueOf((String)map.get("rare_earth_add1")) * 10 +  Double.valueOf((String)map.get("iron_add1")) * 5 +
                                        Double.valueOf((String)map2.get("bag_res1"))
                                )    
                        );
                        if(StringUtils.equals(serverIdMap, serverIdMap2) && StringUtils.equals(date, date2)){
                            map.put("total_uid_countDivisionDau", ReportCommon.getNumberPrecent(Double.valueOf((String)map.get("total_uid_count")) / Double.valueOf((String)map2.get("dau"))));
                            map.put("aveUidCount", ReportCommon.getNumberPrecent(aveUidCount / Double.valueOf((String)map.get("total_uid_count"))));
                            map.put("userResouceAdd", ReportCommon.getNumberPrecent(userResouceAdd / Double.valueOf((String)map2.get("dau"))));
                            map.putAll(map2);
                            map.put("pvp_userDivisionDau", ReportCommon.getNumberPrecent(Double.valueOf((String)map.get("pvp_user")) / Double.valueOf((String)map2.get("dau"))));
                            resultMap.add(map);
                        }else if(StringUtils.equals(serverIdMap, serverIdMap2) && !StringUtils.equals(date, date2)){
                            if(dateDate.before(date2Date)){
                                if(!resultMap.contains(map)){
                                    resultMap.add(map);
                                }
                            }
                        }
                    }
                }
            }
        }
        return resultMap;
    }
    public String createReport(Date currentDate) throws Exception {
        Map dataMap = new HashMap();
      /*  List<Map> getResultDataSheetOne = this.getResultData();
        dataMap.put("getResultDataSheetOne",getResultDataSheetOne);*/
        
        
        List<Map> resourceFight = this.resourceFight();
        dataMap.put("resourceFight", resourceFight);
        
        
        String html = ReportCommon.getHtml(htmlTemp, dataMap);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.CHINESE);
        String  html2 = htmlColor(html);
        LoggerService.debug("AOZ服务器战斗&资源监控日报(细节)已经生成");
        String week = sdf.format(new Date(System.currentTimeMillis() - 3600 * 24 * 1000));
        String title = "AOZ服务器战斗&资源监控日报(细节)：" + week + " 数据汇总";
        UcloudMailSender.getInstance().sendMail(new String[]{"zhanglong@camel4u.com","yangjing@camel4u.com","shangjiashuo@camel4u.com"}
                            , null, title, html2, "http");
        LoggerService.debug("AOZ服务器战斗&资源监控日报(细节)已经生成邮件已经发送");
      
        return "success";
    }
    
    public String createReportFightResource(Date currentDate) throws Exception {
        Map dataMap = new HashMap();
        List<Map> getResultDataSheetOne = this.getResultData();
        dataMap.put("getResultDataSheetOne",getResultDataSheetOne);
        LoggerService.debug("getResultDataSheetOne:" + getResultDataSheetOne.toString());
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy年MM月dd日 EEEE", Locale.CHINESE);
        String html = ReportCommon.getHtml("aozResouceFightServerTotal.html", dataMap);
        String week = sdf.format(new Date(System.currentTimeMillis() - 3600 * 24 * 1000));
        String title = "AOZ简明日报：" + week + " 数据汇总";
        String htmStringlString = htmlColorTotal(html);
        LoggerService.debug("AOZ简明日报已经生成");
        UcloudMailSender.getInstance().sendMail(new String[]{"zhanglong@camel4u.com","yangjing@camel4u.com","shangjiashuo@camel4u.com"
                 ,"lijingjing@camel4u.com","sunbeibei@camel4u.com","wangfengjuan@camel4u.com"}
                            , null, title, htmStringlString, "http");
        
       /* UcloudMailSender.getInstance().sendMail(new String[]{"zhanglong@camel4u.com","shangjiashuo@camel4u.com"}
                           , null, title, htmStringlString, "http");*/
        LoggerService.debug("AOZ简明日报已经生成");
        return "success";//hovertable
    }
    public String htmlColor(String html) throws Exception{
        Document doc = Jsoup.parse(html);
        Elements table9s = doc.getElementsByClass("hovertable"); 
        Iterator<Element> monitorIter8s = table9s.iterator();
        while(monitorIter8s.hasNext()){
            Element monitor = monitorIter8s.next();
            ReportCommon.getColor(monitor,39,200,120,240,100);
        }
        Elements table2s = doc.getElementsByClass("hovertable1");
        Iterator<Element> monitorIter2s = table2s.iterator();
        while(monitorIter2s.hasNext()){
            Element monitor = monitorIter2s.next();
            ReportCommon.getColor(monitor,19,200,120,240,100);
        }
        return doc.outerHtml();
    }
    public String htmlColorTotal(String html) throws Exception{
        Document doc = Jsoup.parse(html);
        Elements table9s = doc.getElementsByClass("hovertable"); 
        Iterator<Element> monitorIter8s = table9s.iterator();
        while(monitorIter8s.hasNext()){
            Element monitor = monitorIter8s.next();
            ReportCommon.getColor(monitor,28,200,120,240,100);
        }
        return doc.outerHtml();
    }
}