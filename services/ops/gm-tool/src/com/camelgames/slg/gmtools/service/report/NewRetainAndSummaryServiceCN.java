package com.camelgames.slg.gmtools.service.report;

import java.io.FileInputStream;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Properties;
import java.util.Set;

import org.apache.commons.lang.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.jdbc.core.RowMapper;

import com.alibaba.fastjson.JSON;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfigManager;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.tools.TextTemplateWrapper;
import commontools.UcloudMailSender;

public class NewRetainAndSummaryServiceCN {
    
    final static String QUERY_SUMMARY_SQL="QUERY_SUMMARY_SQL";//分服汇总
    final static String QUERY_RETAIN_SQL="QUERY_RETAIN_SQL";//留存数据
    final static String QUERY_LTV_SQL="QUERY_LTV_SQL";//分服分天新增价值
    private static String template_file="report/new_retain_summary_report.html";
    
    private Properties queryProp;
    private String channelGroup;

    private  TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
    
    public NewRetainAndSummaryServiceCN(String channelGroup) throws Exception{
            this.channelGroup = channelGroup;
            Properties prop = new Properties();
            prop.load(new FileInputStream("conf/AozAutoReportCn.properties"));
        this.queryProp = prop;
        templateWrapper.setTemplateDiretoryPath("WEB-INF/template");
        templateWrapper.init();
        if(!StringUtils.isEmpty(queryProp.getProperty("template_file"))){
            template_file =  queryProp.getProperty("template_file");
        }
        
    }
    private String getQueryChannelGroupStr(){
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
    
    private String getQueryOSGroupStr(){
        String[] channels = channelGroup.split(",");
        String str = "";
        for(String channel:channels){
           if(str.length()>0){
               str =str + ",";
           }
            str=str + "'"+channel.replace("camel_", "")+"'";
            
        }
        return str;
    }
    private List<String> getQueryChannelGroupList(){
        String[] channels = channelGroup.split(",");
        List<String> list =new ArrayList<String>();
        for(String channel:channels){
           list.add(channel);
            
        }
        return list;
    }
    
    private Map addCHannelGroupToConditionMap(Map map){
        map.put(CustomQueryConfigManager.channel_group_param_name, getQueryChannelGroupStr());
        map.put(CustomQueryConfigManager.os_group_param_name, getQueryOSGroupStr());
       return map;
    }
    
    
    //留存率
    public void queryRetainData(Map<String,Object> dataMap) throws Exception{
        List<Map<String, Long>> typeAndOpenTimes = Tools.getTypeAndOpenTimeOfServices();
        new RetainHandle(dataMap,typeAndOpenTimes).run();
        new LTVHandle(dataMap,typeAndOpenTimes).run();
        new HistoryHandle(dataMap,typeAndOpenTimes).run();
        new TotalHandle( (List<Map<String,String>>)((Map<String,Object>)dataMap.get("ltv")).get("totalData"), (List<Map<String,String>>)((Map<String,Object>)dataMap.get("history")).get("data"), dataMap).run();
        //System.out.println("====>|"+JSON.toJSONString(dataMap));
    }
    
    //分服ltv统计——国内、国外
    
    /**
     * 工具类：负责提供公用数据及工具方法
     * */
    public static class Tools{
        public static SimpleDateFormat format=new SimpleDateFormat("yyyy-MM-dd");
        /**
         * 计算n天前的日期
         * @param n 天数,为非负自然数
         * @param format,日期格式化器
         * */
        public static String getDate(int n,SimpleDateFormat format){
            if(n<0)return null;
            Calendar cal = Calendar.getInstance();
            cal.setTime(new Date());
            cal.add(Calendar.DAY_OF_MONTH, -n);
            return format.format(cal.getTime());
        }
        /**
         * 复制简单map集合
         * */
        public static <T>Map<String,T>copy(Map<String,T> map){
            Map<String,T> item=new HashMap<String,T>();
            Iterator<Entry<String, T>> iters = map.entrySet().iterator();
            while(iters.hasNext()){
                Entry<String, T> entry = iters.next();
                item.put(entry.getKey(), entry.getValue());
            }
            return item;
        }
        /**
         * 计算开服天数
         * @param openTimes 开服时间
         * */
        public static void calculateDaysOfOpenServer(List<Map<String,Long>> openTimes){
            Calendar end=Calendar.getInstance();
            end.setTime(new Date());
            for(Map<String,Long> map:openTimes){
                Calendar start = Calendar.getInstance();
                start.setTimeInMillis(map.get("open_time"));
                if(Tools.format.format(end.getTime()).equals(Tools.format.format(start.getTime()))){
                    map.put("open_days", 1l);
                }else{
                    long days=1;
                    while(!Tools.format.format(end.getTime()).equals(Tools.format.format(start.getTime()))){
                        start.add(Calendar.DAY_OF_MONTH, 1);
                        days++;
                    }
                    map.put("open_days", days);
                }
            }
        }
        
        /**
         * 获取开服时间
         * */
        public static List<Map<String,Long>> getOpenServerTime() throws Exception{
            final List<Map<String,Long>> openTimes=new ArrayList<Map<String,Long>>();
            JdbcTemplate activityTemplate =CustomQueryGroupManager.instance.getActivityDbTemplate();
            activityTemplate.query("SELECT server_id,open_time FROM activity.server_loop_open_time", new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    while(rs.next()){
                        Map<String,Long> item=new HashMap<String,Long>();
                        item.put("open_server_id",Long.valueOf(rs.getInt("server_id")));
                        item.put("open_time", rs.getLong("open_time"));
                        openTimes.add(item);
                    }
                    return null;
                }
            });
            return openTimes;
        }
        
        /**
         * 获取服务器类型
         * */
        public static List<Map<String,Integer>> getTypeOfServers(List<Integer> serverIds){
            List<Map<String,Integer>> result=new ArrayList<Map<String,Integer>>();
            for(Integer serverId:serverIds){
                Map<String,Integer> map=new HashMap<String,Integer>();
                GameServer gameServer = CustomQueryGroupManager.instance.getGameServer(serverId);
                if(gameServer!= null){
                map.put("server_id", gameServer.getGameServerId());
                map.put("type", gameServer.getGameServerType());
                result.add(map);
                }
            }
            return result;
        }
    
        /**
         * 获取开服时间及服务器类型
         * @throws Exception 
         * */
        public static List<Map<String,Long>> getTypeAndOpenTimeOfServices() throws Exception{
            List<Map<String,Long>> result=new ArrayList<Map<String,Long>>();
            List<Map<String, Long>> opentimes = getOpenServerTime();
            Tools.calculateDaysOfOpenServer(opentimes);
            List<Integer> serverIds=new ArrayList<Integer>();
            for(Map<String, Long> map:opentimes)serverIds.add(Integer.valueOf(map.get("open_server_id").toString()));
            List<Map<String, Integer>> serverTypes = getTypeOfServers(serverIds);
            //合并
            for(Map<String, Long> map:opentimes){
                for(Map<String, Integer> types:serverTypes){
                    if(map.get("open_server_id").longValue()==Long.valueOf(types.get("server_id").longValue())){
                        Map<String,Long> item=Tools.copy(map);
                        Iterator<Entry<String, Integer>> iters = types.entrySet().iterator();
                        while(iters.hasNext()){
                            Entry<String, Integer> entry = iters.next();
                            item.put(entry.getKey(), Long.valueOf(entry.getValue()));
                        }
                        result.add(item);
                    }
                } 
            }
            calculateDaysOfOpenServer(result);
            return result;
        }
        
        /**
         * 添加色阶
         * */
        public static void createColorGradation(Element table,int[]columns){
            for(int column:columns){
                //排序
                Elements tds = table.getElementsByClass("column_"+column);
                Collections.sort(tds, new Comparator<Element>(){
                    @Override
                    public int compare(Element o1, Element o2) {
                        String text1=o1.text().trim();
                        String text2=o2.text().trim();
                        if(text1.contains("%")){text1=text1.substring(0,text1.indexOf("%"));}
                        if(text2.contains("%")){text2=text2.substring(0,text2.indexOf("%"));}
                        
                        if(text1.contains("$")){
                            text1=text1.substring(text1.indexOf("$")+1).trim();
                        }
                        if(text2.contains("$")){
                            text2=text2.substring(text2.indexOf("$")+1).trim();
                        }
                        
                        if(text1.contains(",")){text1=text1.replaceAll(",", "");}
                        if(text2.contains(",")){text2=text2.replaceAll(",", "");}
                        float f1=0,f2=0;
                        try{
                            f1=Float.valueOf("".equals(text1)?"0":text1);
                            f2=Float.valueOf("".equals(text2)?"0":text2);
                        }catch(Exception e){
                            System.out.println(text1+"|"+text2);
                        }
                        
                        
                        return f1-f2<0?1:(f1-f2==0?0:-1);
                    }
                });
                //排除空值或者0值对象
                Elements deleted=new Elements();
                for(Element td:tds){
                    String text=td.text().trim();
                    text=text.contains("%")?text.substring(0,text.indexOf("%")):text;
                    text=text.contains("$")?text.substring(text.indexOf("$")+1).trim():text;
                    text=text.contains(",")?text.replaceAll(",", ""):text;
                    
                    if("".equals(text.trim())){
                        deleted.add(td);
                    }else if(0==Float.valueOf(text.trim()).floatValue()){
                        deleted.add(td);
                    }
                }
                for(Element td:deleted){tds.remove(td);}
                //计算色阶
                if(tds.size()==1){tds.get(0).attr("style", "background-color: rgb(255, 0, 150); ");return;}else if(tds.size()<1){return;}
                String maxText=tds.get(0).text().trim();
                maxText=maxText.contains("%")?maxText.substring(0, maxText.indexOf("%")):maxText;
                maxText=maxText.contains("$")?maxText.substring(maxText.indexOf("$")+1).trim():maxText;
                maxText=maxText.contains(",")?maxText.replaceAll(",", ""):maxText;
                
                if("".equals(maxText)){continue;}
                float maxValue=Float.valueOf(maxText);
                
                float minValue=0;
                int minIndex=0;
                for(int i=tds.size()-1;i>=0;i--){
                    String text=tds.get(i).text().trim();
                    if(text.contains("%")){text=text.substring(0,text.indexOf("%"));}
                    if(text.contains("$")){text=text.substring(text.indexOf("$")+1).trim();}
                    if(text.contains(",")){text=text.replaceAll(",", "");}
                    
                    if(!"".equals(text)){minValue=Float.valueOf(text);break;}
                    ++minIndex;
                }
                
                
                String mediumText=tds.get((tds.size()-minIndex)/2).text().trim();
                if(mediumText.contains("%")){mediumText=mediumText.substring(0,mediumText.indexOf("%"));}
                if(mediumText.contains("$")){mediumText=mediumText.substring(mediumText.indexOf("$")+1).trim();}
                if(mediumText.contains(",")){mediumText=mediumText.replaceAll(",", "");}
                
                float mediumValue=Float.valueOf(mediumText);
                
                
                for(Element td:tds){
                    String currentText=td.text().trim();
                    if(currentText.contains("%")){currentText=currentText.substring(0,currentText.indexOf("%"));}
                    if(currentText.contains("$")){currentText=currentText.substring(currentText.indexOf("$")+1).trim();}
                    if(currentText.contains(",")){currentText=currentText.replaceAll(",", "");}
                    
                    float currentValue=Float.valueOf("".equals(currentText)?"0":currentText);
                    if(currentValue==0){continue;}
                    
                    if(currentValue>mediumValue){
                        int g=(int)((currentValue-mediumValue)*(255/(maxValue-mediumValue))*0.85);
                        td.attr("style", "background-color: rgb(255, "+(int)((255-g)*0.85)+", 150); ");continue;
                    }else if(currentValue==mediumValue){
                        td.attr("style", "background-color: rgb("+(int)(255*0.95)+", "+(int)(255*0.95)+", 160); ");continue;
                    }else{
                        int r=(int)((currentValue-minValue)*(255/(mediumValue-minValue))*0.85);
                        td.attr("style", "background-color: rgb("+(r)+", "+((int)(255*0.85))+",150); ");continue;
                    }
                }
            }
        }
        /**
         * 处理html文档
         * */
        public static String parseHtml(String html){
            if(html==null){ return null;}
            Document doc = Jsoup.parse(html);
            //给分服ltv统计表格添加色阶
            Elements ltv_tables = doc.getElementsByClass("ltv-js");
            for(Element table:ltv_tables){
                createColorGradation(table,new int[]{5,6,7,8,9,10,11,12,13,14,15,16});
            }
            //给分服留存数据表格添加色阶
            Elements retain_tables = doc.getElementsByClass("retain-js");
            for(Element table:retain_tables){
                createColorGradation(table,new int[]{5,6,7,8,9,10,11,12,13,14});
            }
            //给历史回收数据表格添加色阶
            Elements history_recovery_tables = doc.getElementsByClass("history-recovery-js");
            for(Element table:history_recovery_tables){
                createColorGradation(table,new int[]{6,9,13});
            }
            //给服务器整体回收对比表格添加色阶
            Elements recovery_contrast_tables = doc.getElementsByClass("recovery-contrast-js");
            for(Element table:recovery_contrast_tables){
                createColorGradation(table,new int[]{4,5,6,7,8,9,10,12,13,14,15,16,17,18,19,20,21,22,23});
            }
            return html=doc.outerHtml();
        }
    }
    
    /**
     * 留存数据计算类
     * */
     class RetainHandle{
        private Map<String,Object>result=new HashMap<String,Object>();//存储本类的计算结果
        private List<Map<String, String>> source;//原始数据
        private Map<String,Object> dataMap;//
        
        private List<Integer> suggestIds=new ArrayList<Integer>();//新服及次新服id
        private List<Map<String,String>> suggestRetain;//新服及次新服留存信息，一个中间量
        private Map<String, Map<String, String>> sumMap;//经过分类求和之后的结果，一个中间量
        private List<Map<String,String>> sumMap_new;
        private List<Map<String,String>> mergedList;//经过合并之后的表，一个中间量
        
        private List<Integer> us_servers;
        private List<Integer> cn_servers;
        //private Map<Integer, Map<String, String>>sumServerMap;//经过分类求和之后的结果，一个中间量
        private List<Map<String, Long>> typeAndOpenTimes;//包含服务器id，类型，开服时间，开服日期,开服天数
        
        
        public RetainHandle(Map<String,Object> dataMap,List<Map<String, Long>> typeAndOpenTimes){
            this.dataMap=dataMap;
            this.typeAndOpenTimes=typeAndOpenTimes;
        }
        /**
         * 计算各种留存率
         * */
        public void run(){
            try{
                calculateTotalRetain();
                calculateRetainOfMonth();
                result.put("isSuccess", true);
                dataMap.put("retain", result);
            }catch(Exception e){
                result.put("isSuccess", false);
                LoggerService.logError("calculate retain failed", e);
            }
        }
        /**
         * 留存率计算
         * @throws Exception 
         * */
        public void calculateTotalRetain() throws Exception{
            getSourceData();
            getSuggestServerId(0);
            calculateRetain();
        }
        
        /**
         * 获取原始数据
         * @throws Exception 
         * */
        public void getSourceData() throws Exception{
            source = CustomQueryService.instance.queryData(Integer.parseInt(queryProp.getProperty(QUERY_RETAIN_SQL)), null, addCHannelGroupToConditionMap(new  HashMap())).getMapList();
        }
        
        /**
         * 获取不同类型的新服及次新服的服务器id
         * @throws Exception 
         * */
        public void getSuggestServerId(int type) throws Exception{//1国服  0国际服
            LoggerService.debug("start method getSuggestServerId");
            JdbcTemplate ssoTemplate=null;
            JdbcTemplate activityTemplate=null;
            
            ssoTemplate = CustomQueryGroupManager.instance.getSsoDbTemplate();
            activityTemplate=CustomQueryGroupManager.instance.getActivityDbTemplate();
            
            List<Map<String,Long>> serverInfo = ssoTemplate.query("select id as server_id  from server_info where is_cn_group="+type+" and status=1 group by id", new RowMapper(){
                @Override
                public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
                    Map<String,Long> map=new HashMap<String,Long>();
                    map.put("server_id", Long.valueOf(rs.getInt("server_id")));
                    return map;
                }
            });
            List<Map<String,Long>> openTimes = activityTemplate.query("select * from server_loop_open_time", new RowMapper(){
                @Override
                public Object mapRow(ResultSet rs, int rowNum) throws SQLException {
                    Map<String,Long> map=new HashMap<String,Long>();
                    map.put("server_id", Long.valueOf(rs.getInt("server_id")));
                    map.put("open_time", rs.getLong("open_time"));
                    return map;
                }
            });
            List<Map<String,Long>> servers=new ArrayList<Map<String,Long>>();
            for(Map<String,Long> info:serverInfo){
                for(Map<String,Long> open:openTimes){
                    if(info.get("server_id").longValue()==open.get("server_id").longValue()){
                        info.putAll(open);break;
                    }
                }
            }
            long nowZeroTime=0l;
            try {
                nowZeroTime=Tools.format.parse(Tools.format.format(new Date())).getTime();
            } catch (ParseException e) {
                e.printStackTrace();
            }
            Collections.sort(serverInfo, new Comparator<Map<String,Long>>(){
                @Override
                public int compare(Map<String, Long> o1, Map<String, Long> o2) {
                    return (o1.get("server_id")-o2.get("server_id")<0?1:(o1.get("server_id").longValue()==o2.get("server_id").longValue()?0:-1));
                }
            });
            
            for(int i=0;i<serverInfo.size();i++){
                if(serverInfo.get(i).get("open_time")<nowZeroTime){
                    suggestIds.add(Integer.valueOf(serverInfo.get(i).get("server_id").toString()));
                }
                if(suggestIds.size()==2)break;
            }
        }
        
        /**
         * 服务器归类
         * */
        public void clazz(){
            Set<Integer> serverIds=new HashSet<Integer>();
            us_servers=new ArrayList<Integer>();
            cn_servers=new ArrayList<Integer>();
            List<GameServer> servers=new ArrayList<GameServer>();
            for(Map<String,String> map:source)serverIds.add(Integer.valueOf(map.get("server_id")));
            Iterator<Integer> iters = serverIds.iterator();
            while(iters.hasNext())servers.add(CustomQueryGroupManager.instance.getGameServer(iters.next()));
            for(GameServer server:servers){
                if(server == null){
                    continue;
                }
                if(server.getGameServerType()==0){//us
                    us_servers.add(server.getGameServerId());
                }else if(server.getGameServerType()==1){//cn
                    cn_servers.add(server.getGameServerId());
                }else{//暂不做处理
                    
                }
            }
        }
        
        /**
         * 计算开服32天内的服务器的留存率
         * @throws Exception 
         * */
        public void calculateRetainOfMonth() throws Exception{
            clazz();
            sumGroupByServer_new();
            mergeServerRetain();
        }
        
        /**
         * 合并服务器留存率
         * */
        public void mergeServerRetain(){
            List<Map<String,Object>> tmpList=new ArrayList<Map<String,Object>>();
            for(Map<String, Long> item:typeAndOpenTimes){
                Map<String,Object> new_item=new HashMap<String,Object>(item);
                for(Map<String, String> it:sumMap_new){
                    if(Integer.valueOf(item.get("server_id").toString()).intValue()==Integer.valueOf(it.get("server_id")).intValue()){
                        new_item.putAll(it);
                        tmpList.add(new_item);
                    }
                }
            }
            
            List<Map<String,String>> data=new ArrayList<Map<String,String>>();
            for(Map<String,Object> map:tmpList){
                map.put("open_date", Tools.format.format(new Date(Long.valueOf(map.get("open_time").toString()))));
                Map<String,String>new_item=new HashMap<String,String>();
                Iterator<Entry<String, Object>> iters = map.entrySet().iterator();
                while(iters.hasNext()){
                    Entry<String, Object> entry = iters.next();
                    new_item.put(entry.getKey(),entry.getValue().toString());
                }
                data.add(new_item);
            }
            result.put("us_retain", data);
        }
        /**
         * 以服务器分组对各列求和
         * */
        public void sumGroupByServer_new(){
          //获取相应的日期字符串
            Integer[] days=new Integer[]{2,3,4,5,6,7,15,30,60,90};
            Map<Integer,List<String>> dateMap=new HashMap<Integer,List<String>>();
            for(Integer day:days){
                List<String> dates=new ArrayList<String>();
                for(int i=1;i<=(day-1);i++) dates.add(Tools.getDate(i, Tools.format));
                dateMap.put(day, dates);
            }
            
            //按照服务器分组
            Map<String,List<Map<String,String>>> groupByServer=new HashMap<String,List<Map<String,String>>>();
            for(Map<String, String> item:source){
                String key=item.get("server_id");
                if(groupByServer.containsKey(key)){
                    groupByServer.get(key).add(item);
                }else{
                    List<Map<String,String>> list=new ArrayList<Map<String,String>>();
                    list.add(item);
                    groupByServer.put(key, list);
                }
            }
            //计算数据
            Iterator<Entry<String, List<Map<String, String>>>> iters = groupByServer.entrySet().iterator();
            List<Map<String,String>> data=new ArrayList<Map<String,String>>();
            while(iters.hasNext()){
                Map<String,String> new_item=new HashMap<String,String>();
                Entry<String, List<Map<String, String>>> entry = iters.next();
                new_item.put("server_id", entry.getKey());
                List<Map<String, String>> list = entry.getValue();
                Long total_dnu=0l;
                for(Map<String,String> map:list)total_dnu+=Long.valueOf(StringUtils.isEmpty(map.get("dnu"))?"0":map.get("dnu"));
                new_item.put("dnu", total_dnu.toString());
                //计算次留-90留
                for(Integer day:days){
                    List<String> dates = dateMap.get(day);
                    Long dnu=0l;Double d=0.0;
                    for(Map<String,String> map:list){
                        Long dnu_tmp = Long.valueOf(StringUtils.isEmpty(map.get("dnu"))?"0":map.get("dnu"));
                        if(!dates.contains(map.get("create_date"))){
                            dnu+=dnu_tmp;
                            d+=Double.valueOf(StringUtils.isEmpty(map.get("d"+(day)))?"0":map.get("d"+(day)));
                        }
                    }
                    new_item.put("d"+(day), (dnu==0)?"0.0":Double.toString(d*100/dnu));
                    new_item.put("dxd"+(day), d.toString());
                    new_item.put("dxdnu"+(day), dnu.toString());
                }
                new_item.put("dnu", total_dnu.toString());
                data.add(new_item);
            }
            //System.out.println("sumMap_new<========|"+JSON.toJSONString(data));
            sumMap_new=data;
        }
        
        /**
         * 计算总留存率，次新服及新服留存率
         * */
        public void calculateRetain(){
            Map<String,Object> retainData=new HashMap<String,Object>();
            getSuggestRetain();
            if(suggestIds.size()>0)retainData.put("last1Server", suggestIds.get(0));
            if(suggestIds.size()>1)retainData.put("last2Server", suggestIds.get(1));
            sumGroupByDateAndChannel();
            mergeTable();
            sort();
            retainData.put("data", filter());
            result.put("retainData", retainData);
        }
        /**
         *获取新服及次新服的留存数据
         * */
        public void getSuggestRetain(){
            suggestRetain=new ArrayList<Map<String,String>>();
            for(Integer id:suggestIds){
                for(Map<String,String> map:source){
                    if(id.intValue()==Integer.valueOf(map.get("server_id")).intValue())suggestRetain.add(Tools.copy(map));
                }
            }
        } 
        
        /**
         * 按照日期和渠道分类求和
         * */
        public void sumGroupByDateAndChannel(){
            sumMap=new HashMap<String,Map<String,String>>();
            for(Map<String,String> map:source){
                String key=map.get("create_date")+map.get("register_channel");
                if(sumMap.containsKey(key)){
                    Map<String, String> row = sumMap.get(key);
                    row.put("dnu",Long.toString(Long.valueOf(StringUtils.isEmpty(row.get("dnu"))?"0":row.get("dnu"))+Long.valueOf(StringUtils.isEmpty(map.get("dnu"))?"0":map.get("dnu"))));
                    row.put("d2",Long.toString(Long.valueOf(StringUtils.isEmpty(row.get("d2"))?"0":row.get("d2"))+Long.valueOf(StringUtils.isEmpty(map.get("d2"))?"0":map.get("d2"))));
                    row.put("d3",Long.toString(Long.valueOf(StringUtils.isEmpty(row.get("d3"))?"0":row.get("d3"))+Long.valueOf(StringUtils.isEmpty(map.get("d3"))?"0":map.get("d3"))));
                    row.put("d4",Long.toString(Long.valueOf(StringUtils.isEmpty(row.get("d4"))?"0":row.get("d4"))+Long.valueOf(StringUtils.isEmpty(map.get("d4"))?"0":map.get("d4"))));
                    row.put("d5",Long.toString(Long.valueOf(StringUtils.isEmpty(row.get("d5"))?"0":row.get("d5"))+Long.valueOf(StringUtils.isEmpty(map.get("d5"))?"0":map.get("d5"))));
                    row.put("d6",Long.toString(Long.valueOf(StringUtils.isEmpty(row.get("d6"))?"0":row.get("d6"))+Long.valueOf(StringUtils.isEmpty(map.get("d6"))?"0":map.get("d6"))));
                    row.put("d7",Long.toString(Long.valueOf(StringUtils.isEmpty(row.get("d7"))?"0":row.get("d7"))+Long.valueOf(StringUtils.isEmpty(map.get("d7"))?"0":map.get("d7"))));
                    row.put("d15",Long.toString(Long.valueOf(StringUtils.isEmpty(row.get("d15"))?"0":row.get("d15"))+Long.valueOf(StringUtils.isEmpty(map.get("d15"))?"0":map.get("d15"))));
                    row.put("d30",Long.toString(Long.valueOf(StringUtils.isEmpty(row.get("d30"))?"0":row.get("d30"))+Long.valueOf(StringUtils.isEmpty(map.get("d30"))?"0":map.get("d30"))));
                    row.put("d60",Long.toString(Long.valueOf(StringUtils.isEmpty(row.get("d60"))?"0":row.get("d60"))+Long.valueOf(StringUtils.isEmpty(map.get("d60"))?"0":map.get("d60"))));
                    row.put("d90",Long.toString(Long.valueOf(StringUtils.isEmpty(row.get("d90"))?"0":row.get("d90"))+Long.valueOf(StringUtils.isEmpty(map.get("d90"))?"0":map.get("d90"))));
                }else{
                    sumMap.put(key, Tools.copy(map));
                }
            }
        }
        /**
         * 合并总留存与新服留存和次新服留存三张表为一张
         * */
        public void mergeTable(){
            mergedList=new ArrayList<Map<String,String>>();
            Set<Entry<String, Map<String, String>>> entries = sumMap.entrySet();
            Iterator<Entry<String, Map<String, String>>> iters = entries.iterator();
            while(iters.hasNext()){
                Entry<String, Map<String, String>> entry = iters.next();
                Map<String,String> map=entry.getValue();
                String key=entry.getKey();
                Long odnu=Long.valueOf(StringUtils.isEmpty(map.get("dnu"))?"0":map.get("dnu"));
                for(int i=0;i<suggestRetain.size();i++){
                        Map<String,String> sugest=suggestRetain.get(i);
                        Integer server_id1=Integer.valueOf(sugest.get("server_id"));
                        Long dau=Long.valueOf(StringUtils.isEmpty(sugest.get("dnu"))?"0":sugest.get("dnu"));
                        if(suggestIds.size()>0&&server_id1.intValue()==suggestIds.get(0).intValue()&&key.equals(sugest.get("create_date")+sugest.get("register_channel"))){//新服
                            map.put("s1dnu", sugest.get("dnu"));
                            map.put("s1d2", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d2"))*100/dau));
                            map.put("s1d3", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d3"))*100/dau));
                            map.put("s1d4", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d4"))*100/dau));
                            map.put("s1d5", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d5"))*100/dau));
                            map.put("s1d6", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d6"))*100/dau));
                            map.put("s1d7", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d7"))*100/dau));
                            map.put("s1d15", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d15"))*100/dau));
                            map.put("s1d30", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d30"))*100/dau));
                            map.put("s1d60", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d60"))*100/dau));
                            map.put("s1d90", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d90"))*100/dau));
                        }else if(suggestIds.size()>1&&server_id1.intValue()==suggestIds.get(1).intValue()&&key.equals(sugest.get("create_date")+sugest.get("register_channel"))){//次新服
                            map.put("s2dnu", sugest.get("dnu"));
                            map.put("s2d2", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d2"))*100/dau));
                            map.put("s2d3", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d3"))*100/dau));
                            map.put("s2d4", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d4"))*100/dau));
                            map.put("s2d5", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d5"))*100/dau));
                            map.put("s2d6", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d6"))*100/dau));
                            map.put("s2d7", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d7"))*100/dau));
                            map.put("s2d15", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d15"))*100/dau));
                            map.put("s2d30", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d30"))*100/dau));
                            map.put("s2d60", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d60"))*100/dau));
                            map.put("s2d90", dau==0?null:String.valueOf(Double.valueOf(sugest.get("d90"))*100/dau));
                        }
                }
                map.put("d2", odnu==0?null:String.valueOf(Double.valueOf(map.get("d2"))*100/odnu));
                map.put("d3", odnu==0?null:String.valueOf(Double.valueOf(map.get("d3"))*100/odnu));
                map.put("d4", odnu==0?null:String.valueOf(Double.valueOf(map.get("d4"))*100/odnu));
                map.put("d5", odnu==0?null:String.valueOf(Double.valueOf(map.get("d5"))*100/odnu));
                map.put("d6", odnu==0?null:String.valueOf(Double.valueOf(map.get("d6"))*100/odnu));
                map.put("d7", odnu==0?null:String.valueOf(Double.valueOf(map.get("d7"))*100/odnu));
                map.put("d15", odnu==0?null:String.valueOf(Double.valueOf(map.get("d15"))*100/odnu));
                map.put("d30", odnu==0?null:String.valueOf(Double.valueOf(map.get("d30"))*100/odnu));
                map.put("d60", odnu==0?null:String.valueOf(Double.valueOf(map.get("d60"))*100/odnu));
                map.put("d90", odnu==0?null:String.valueOf(Double.valueOf(map.get("d90"))*100/odnu));
                mergedList.add(map);
            }
        }
        /**
         * 按照日期排序合并之后的表
         * */
        public void sort(){
            Collections.sort(mergedList, new Comparator<Map<String,String>>(){
                @Override
                public int compare(Map<String, String> o1, Map<String, String> o2) {
                    Calendar cal1 = Calendar.getInstance();
                    Calendar cal2 = Calendar.getInstance();
                    try {
                        cal1.setTime(Tools.format.parse(o1.get("create_date")));
                        cal2.setTime(Tools.format.parse(o2.get("create_date")));
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                    return cal1.before(cal2)?-1:(cal1.after(cal2)?1:0);
                }
            });
        }
        /**
         * 过滤数据
         * */
        public List<Map<String,String>> filter(){
            List<String> dates=Arrays.asList(new String[]{
                    Tools.getDate(60, Tools.format),
                    Tools.getDate(30, Tools.format),
                    Tools.getDate(15, Tools.format),
                    Tools.getDate(7, Tools.format),
                    Tools.getDate(3, Tools.format),
                    Tools.getDate(2, Tools.format)});
            List<Map<String,String>>tmpList=new ArrayList<Map<String,String>>();
            for(Map<String,String> map:mergedList){
                if(dates.contains(map.get("create_date")))tmpList.add(map);
            }
            return tmpList;
        }

    }
    
    /**
     * ltv计算类
     * */
     class LTVHandle{
        private Map<String,Object> reuslt=new HashMap<String,Object>();
        private List<Map<String,String>> source;//原始数据
        private Map<String,Object>dataMap;//
        private List<Map<String,Long>> typeAndOpenTime;//中间量
        private List<Map<String,String>> sumMap;//
        public LTVHandle(Map<String,Object> dataMap,List<Map<String, Long>> typeAndOpenTime){
            this.dataMap=dataMap;
            this.typeAndOpenTime=typeAndOpenTime;
        }
        public void run(){
            try {
                getSourceData();
                mergeGroupByServerIdAndDate();
                merge();
                filter();
                reuslt.put("isSuccess", true);
                dataMap.put("ltv", reuslt);
            } catch (Exception e) {
                reuslt.put("isSuccess", false);
                LoggerService.logError("calculate ltv  failed", e);
            }
        }
        /**
         * 获取源数据
         * @throws Exception 
         * */
        public void getSourceData() throws Exception{
            source = CustomQueryService.instance.queryData(Integer.parseInt(queryProp.getProperty(QUERY_LTV_SQL)), null, addCHannelGroupToConditionMap(new  HashMap())).getMapList();
        }
        /**
         * 获取服务器类型
         * */
        /**
         * 合并同日期同服务器的数据
         * */
        public void mergeGroupByServerIdAndDate(){
            //获取相应的日期字符串
            Integer[] days=new Integer[]{1,2,3,4,5,6,7,15,30,60,90,120};
            Map<Integer,List<String>> dateMap=new HashMap<Integer,List<String>>();
            for(Integer day:days){
                List<String> dates=new ArrayList<String>();
                for(int i=1;i<=(day-1);i++){
                    dates.add(Tools.getDate(i, Tools.format));
                }
                dateMap.put(day, dates);
            }
            
            //按照服务器分组
            Map<String,List<Map<String,String>>> groupByServer=new HashMap<String,List<Map<String,String>>>();
            for(Map<String, String> item:source){
                String key=item.get("server_id");
                if(groupByServer.containsKey(key)){
                    groupByServer.get(key).add(item);
                }else{
                    List<Map<String,String>> list=new ArrayList<Map<String,String>>();
                    list.add(item);
                    groupByServer.put(key, list);
                }
            }
            //计算数据
            
            Iterator<Entry<String, List<Map<String, String>>>> iters = groupByServer.entrySet().iterator();
            List<Map<String,String>> data=new ArrayList<Map<String,String>>();
            while(iters.hasNext()){
                Map<String,String> new_item=new HashMap<String,String>();
                Entry<String, List<Map<String, String>>> entry = iters.next();
                new_item.put("server_id", entry.getKey());
                List<Map<String, String>> list = entry.getValue();
                Long total_dnu=0l;
                for(Map<String,String> map:list)total_dnu+=Long.valueOf(map.get("dnu"));
                new_item.put("dnu", total_dnu.toString());
                //计算ltv1~ltv120
                for(Integer day:days){
                    List<String> dates = dateMap.get(day);
                    Long dnu=0l;Double d=0.0;
                    for(Map<String,String> map:list){
                        Long dnu_tmp = Long.valueOf(map.get("dnu"));
                        if(!dates.contains(map.get("stat_date"))){
                            dnu+=dnu_tmp;
                            d+=Double.valueOf(StringUtils.isEmpty(map.get("d"+(day)))?"0":map.get("d"+(day)));
                        }
                    }
                    new_item.put("d"+(day), (dnu==0)?"0.0":Double.toString(d/dnu));
                    new_item.put("dxd"+(day), d.toString());
                    new_item.put("dxdnu"+(day), dnu.toString());
                }
                new_item.put("dnu", total_dnu.toString());
                data.add(new_item);
            }
            //System.out.println("<========|"+JSON.toJSONString(data));
            sumMap=data;
        }
       
        /**
         * 合并表
         * */
        public void merge(){
            LoggerService.debug("typeAndOpenTime is {} ,sumMap is {}",JSON.toJSONString(typeAndOpenTime),JSON.toJSONString(sumMap));
            
            List<Map<String,Object>>data=new ArrayList<Map<String,Object>>();
            List<Map<String,String>>data1=new ArrayList<Map<String,String>>();
            for(Map<String,Long> map:typeAndOpenTime){
                for(Map<String,String> item:sumMap){
                    if(map.get("server_id").toString().equals(item.get("server_id"))){
                        Map<String,Object> it=new HashMap<String,Object>(map);
                        it.putAll(item);
                        data.add(it);
                    }
                }
            }
            for(Map<String,Object> map:data){
                map.put("open_date", Tools.format.format(new Date(Long.valueOf(map.get("open_time").toString()))));
                Iterator<Entry<String, Object>> iters = map.entrySet().iterator();
                Map<String,String> new_item=new HashMap<String,String>();
                while(iters.hasNext()){
                    Entry<String, Object> entry = iters.next();
                    new_item.put(entry.getKey(), entry.getValue().toString());
                }
                data1.add(new_item);
            }
            reuslt.put("data",data1);
        }
        
        /**
         * 过滤开服天数小于32天的数据
         * */
        public void filter(){
            List<Map<String,Object>> data=(List<Map<String,Object>>)this.reuslt.get("data");
            List<Map<String,Object>> tmp=new ArrayList<Map<String,Object>>();
            for(Map<String,Object> map:data){
                int type=Integer.valueOf(map.get("type").toString());
                map.put("type", type==0?"":(type==1?"cn":"other"));
                if(Integer.valueOf(map.get("open_days").toString())<32)tmp.add(map);
            }
            reuslt.put("totalData", data);
            reuslt.put("data", tmp);
        }
    }
    
    /**
     * 历史回收数据计算类
     * */
     class HistoryHandle{
        private Map<String,Object> result=new HashMap<String,Object>();
        private Map<String,Object> dataMap;
        private List<Map<String,String>>source;
        private List<Map<String, Long>> typeAndOpenTimes;
        public HistoryHandle(Map<String,Object> dataMap,List<Map<String, Long>> typeAndOpenTimes){
            this.dataMap=dataMap;
            this.typeAndOpenTimes=typeAndOpenTimes;
        }
        public void run(){
            try {
                getSourceData();
                merge();
                result.put("isSuccess", true);
                dataMap.put("history", result);
            } catch (Exception e) {
                result.put("isSuccess", false);
                LoggerService.logError("calculate ltv  failed", e);
            }
        }
        /**
         * 获取原始数据
         * @throws Exception 
         * */
        public void getSourceData() throws Exception{
            source = CustomQueryService.instance.queryData(Integer.parseInt(queryProp.getProperty(QUERY_SUMMARY_SQL)), null, addCHannelGroupToConditionMap(new  HashMap())).getMapList();
            result.put("data", source);
        }
        /**
         * 合并数据
         * */
        public void merge(){
            List<Map<String,Object>> data=new ArrayList<Map<String,Object>>();
            List<Map<String,String>> data1=new ArrayList<Map<String,String>>();
            for(Map<String, Long> typeTime: typeAndOpenTimes){
                for(Map<String, String> info:source){
                    if(Integer.valueOf(info.get("server_id")).intValue()==Integer.valueOf(typeTime.get("server_id").toString()).intValue()){
                        Map<String,Object> item=new HashMap<String,Object>(typeTime);
                        item.putAll(info);
                        item.put("avg", Double.toString(Double.valueOf(item.get("total_currency").toString())/Integer.valueOf(item.get("open_days").toString())));
                        item.put("open_date", Tools.format.format(new Date(Long.valueOf(item.get("open_time").toString()))));
                        data.add(item);
                    }
                }
            }
            for(Map<String, Object> item:data){
                Iterator<Entry<String, Object>> iters = item.entrySet().iterator();
                Map<String,String> new_item=new HashMap<String,String>();
                while(iters.hasNext()){
                    Entry<String, Object> entry = iters.next();
                    String key=entry.getKey(),value=StringUtils.isEmpty(entry.getValue().toString())?"0.0":entry.getValue().toString();
                    if("type".equals(key)){
                        int type=Integer.valueOf(value);
                        value=type==0?"":(type==1?"cn":"other");
                    }else if("14days_avg_currency".equals(entry.getKey())){
                        key="avg_currency";
                    }else if("last_pay_rate".equals(key)){
                        value=Double.toString(Double.valueOf(value)*100);
                    }
                    new_item.put(key, value);
                }
                data1.add(new_item);
            }
            result.put("data", data1);
        }
        
    }
    
    /**
     * 服务器整体回收对比数据计算类
     * */
    static class TotalHandle{
        private Map<String,Object>result=new HashMap<String,Object>();
        private Map<String,Object>dataMap;
        private List<Map<String,String>> ltv;
        private List<Map<String,String>> history;
        public TotalHandle(List<Map<String,String>> ltv,List<Map<String,String>> history,Map<String,Object>dataMap){
            this.ltv=ltv;
            this.history=history;
            this.dataMap=dataMap;
        }
        
        public void run(){
            try{
                merge();
                result.put("isSuccess", true);
                dataMap.put("total", result);
            }catch(Exception e){
                result.put("isSuccess", false);
                LoggerService.logError("calculate ltv  failed", e);
            }
        }
        
        /**
         * 合并数据
         * */
        public void merge(){
            List<Map<String,String>> data=new ArrayList<Map<String,String>>();
            List<Map<String,String>> data1=new ArrayList<Map<String,String>>();
            for(Map<String,String> map:history){
                Map<String,String> new_item=new HashMap<String,String>(map);
                for(Map<String,String> item:ltv){
                   if(Integer.valueOf(map.get("server_id")).intValue()==Integer.valueOf(item.get("server_id")).intValue()){
                       Iterator<Entry<String, String>> iters = item.entrySet().iterator();
                       while(iters.hasNext()){
                           Entry<String, String> entry = iters.next();
                           new_item.put(entry.getKey(), entry.getValue());
                       }
                       data.add(new_item);
                   }
                }
            }
            for(Map<String,String> map:data){
                Iterator<Entry<String, String>> iters = map.entrySet().iterator();
                Map<String,String> new_item=new HashMap<String,String>();
                while(iters.hasNext()){
                    Entry<String, String> entry = iters.next();
                    String key=entry.getKey();
                    if("server_id".equals(key)){
                        new_item.put("server_name", "server"+entry.getValue());
                    }else if("type".equals(key)){
                        new_item.put("server_type", "".equals(entry.getValue())?"国际":entry.getValue());continue;
                    }else if("total_user".equals(key)){
                        key="user_count";
                    }else if("last_pay_rate".equals(key)){
                        new_item.put("pay_rate", Double.toString((Double.valueOf(map.get("total_pay_user"))/Long.valueOf(map.get("total_user")))*100));continue;
                    }else if("".equals(key)){
                        
                    }
                    new_item.put(key, entry.getValue());
                }
                data1.add(new_item);
            }
            
            result.put("data", data1);
        }
    }
    
    //手动执行接口
    public void getResult(String resourceId) throws Exception{
        LoggerService.debug("ltv report start......    resourceId={}", resourceId);
        Map<String,Object> dataMap=new LinkedHashMap<String,Object>();
        queryRetainData(dataMap);
        
        String html=templateWrapper.transform("report/new_retain_summary_report.html", dataMap);
        html=Tools.parseHtml(html);
        UcloudMailSender.getInstance().sendMail(
                getMailRecipients(),
                getMailCC(),
//                new String[]{"baochaofan@camel4u.com"},
//                null,
                "【AGE of Z】回收&留存&LTV数据汇总", html, "http");
        if(resourceId!=null){
            LoggerService.debug("start save report ....    resourceId={}", resourceId);
            new Thread(ReportDataBase.getInstance(Integer.valueOf(resourceId),html,new Date().getTime(),NewRetainAndSummaryService.instance.getReportJdbcTemplate())).start();
        }
        LoggerService.debug("end ltv report ....");
    }
    //自动执行接口
    public void getResult_auto(final String resourceId){
        LoggerService.debug("ltv report auto start......    resourceId={}", resourceId);
        new Thread(new Runnable(){
            @Override
            public void run() {
                try {
                    getResult(resourceId);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }
    
  
    private String[]  getMailRecipients(){
        if(this.queryProp== null ||  queryProp.getProperty("mail_recipients","").length() ==0 ){
            return new String[]{};
        }
        return queryProp.getProperty("mail_recipients").split(",");
        
    }
    
    private String[]  getMailCC(){
        if(this.queryProp== null ||  queryProp.getProperty("mail_cc","").length() ==0 ){
            return new String[]{};
        }
        return queryProp.getProperty("mail_cc").split(",");
        
    }
    public static void main(String[]args) throws ParseException{
        System.out.println(Tools.format.parse("2019-01-22").getTime());
        
    }

}
