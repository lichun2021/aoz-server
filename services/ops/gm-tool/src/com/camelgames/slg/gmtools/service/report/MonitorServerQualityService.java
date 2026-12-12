package com.camelgames.slg.gmtools.service.report;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.apache.commons.lang.StringUtils;
import org.apache.commons.lang.math.NumberUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.tools.JsonUtils;
import commontools.DateUtil;
import commontools.FreeMarkerManager;
import commontools.UcloudMailSender;

public class MonitorServerQualityService {
    public static MonitorServerQualityService instance;
    private static ExecutorService  pool=Executors.newFixedThreadPool(6);   
    private JdbcTemplate reportJdbcTemplate;
    public MonitorServerQualityService(){
        if(null==instance){instance=this;}
    }
    
    public String getHtml() throws Exception{
        LoggerService.debug("start + getHtml");
        Map<String, Object> dataMap = wrap(getMonitorServerQualityData()); 
        LoggerService.debug("dataMap getHtml is {}",JsonUtils.toString(dataMap));
        String html=FreeMarkerManager.getInstance().transform("report/monitor_server_quality.html", dataMap);
        LoggerService.debug("html is {}",html);
        LoggerService.debug("end + getHtml");
        return parseHtml(dataMap,html);
    }
    //包装数据
    private Map<String, Object> wrap(Map<String, Object> dataMap){
        LoggerService.debug("start + getWarp");
        Map<String, Object> result=new LinkedHashMap();
        result.put("us",new LinkedHashMap());
        result.put("cn",new LinkedHashMap());
        Map<String,List<Map>> pays =(Map<String,List<Map>>)dataMap.get("pay");
        Set<Entry<String, List<Map>>> entrys = pays.entrySet();
        Iterator<Entry<String, List<Map>>> iters = entrys.iterator();
        while(iters.hasNext()){
            Entry<String, List<Map>> entry = iters.next();
            if("camel_zh_ios".equals(entry.getKey())||"camel_cn_google".equals(entry.getKey())){
                Map item = (Map)result.get("cn");
                if(!item.containsKey("pay")){ item.put("pay", new LinkedHashMap());}
                Map pay =(Map)item.get("pay");
                pay.put(entry.getKey(), entry.getValue());
            }else if("camel_ios".equals(entry.getKey())||"camel_google".equals(entry.getKey())){
                Map item = (Map)result.get("us");
                if(!item.containsKey("pay")){ item.put("pay", new LinkedHashMap());}
                Map pay =(Map)item.get("pay");
                pay.put(entry.getKey(), entry.getValue());
            }
        }
        dataMap.remove("pay");
        Set<Entry<String, Object>> entry1s = dataMap.entrySet();
        Iterator<Entry<String, Object>> iter1s = entry1s.iterator();
        while(iter1s.hasNext()){
            Entry<String, Object> entry = iter1s.next();
            if("cn".equals(entry.getKey())){
                Map cn = (Map)result.get("cn");cn.putAll((Map)entry.getValue());
            }else if("us".equals(entry.getKey())){
                Map us = (Map)result.get("us");us.putAll((Map)entry.getValue());
            }
        }
        LoggerService.debug("end + getWarp");
        return result;
    }
    
    //解析html
    public static String parseHtml(Map<String, Object> dataMap,String html){
        LoggerService.debug("start + parseHtml");
        if(html==null){ return null;}
        Document doc = Jsoup.parse(html);
        //30天服务器付费走势
        Elements trends = doc.getElementsByClass("trend-js");
        Iterator<Element> iters = trends.iterator();
        while(iters.hasNext()){
            Element trend = iters.next();
            Elements ths = trend.getElementsByTag("thead").get(0).getElementsByTag("th");
            Elements trs = trend.getElementsByTag("tbody").get(0).getElementsByTag("tr");
            int y=trs.size();
            for(int i=0;i<y;i++){
                Element tr=trs.get(i);
                Elements tds=tr.getElementsByTag("td");
                int openDay=0;
                for(int j=0;j<tds.size();j++){
                    if(j<2){continue;}
                    if(j==2){openDay=Integer.valueOf(tds.get(j).text().trim());}
                    if(j>2){
                        String day = ths.get(j).text().trim().split("_")[0].substring(1);
                        if((openDay)<Integer.valueOf(day)){tds.get(j).text("");}
                    }
                }
            }
            createColorGradation(trend,new int[]{3,4,5,6,7,8,9,10,11,12,13,14,15});
        }
        
        //渠道付费
        Elements pays = doc.getElementsByClass("pay-table-js");
        Iterator<Element> payIters = pays.iterator();
        while(payIters.hasNext()){
            Element pay = payIters.next();
            Elements tds = pay.getElementsByTag("td");
            for(Element td:tds){
                String text=td.text().trim();
                if("0".equals(text)){td.text("");}
            }
            createColorGradation(pay,new int[]{1,2,3,4,5,6,7,8,9});
        }
        //
        Elements monitors = doc.getElementsByClass("monitor-js");
        Iterator<Element> monitorIters = monitors.iterator();
        while(monitorIters.hasNext()){
            Element monitor = monitorIters.next();
            createColorGradation(monitor,new int[]{7,14,16,18,19});
        }
        
        html=doc.outerHtml();
        //FileUtils.writeAllText("F:\\test\\report\\test.html", html, Charset.forName("utf-8"));
        LoggerService.debug("end + parseHtml");
        return html;
    }
    
    //添加色阶
    private static void createColorGradation(Element table,int[]columns){
        LoggerService.debug("start + createColorGradation");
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
                    float f1=Float.valueOf("".equals(text1)?"0":text1);
                    float f2=Float.valueOf("".equals(text2)?"0":text2);
                    return f1-f2<0?1:(f1-f2==0?0:-1);
                }
            });
            //排除空值或者0值对象
            Elements deleted=new Elements();
            for(Element td:tds){
                String text=td.text().trim();
                text=text.contains("%")?text.substring(0,text.indexOf("%")):text;
                if("".equals(text.trim())){
                    deleted.add(td);
                }else if(0==Float.valueOf(text.trim()).floatValue()){
                    deleted.add(td);
                }
            }
            for(Element td:deleted){tds.remove(td);}
            //计算色阶
            if(tds.size()==1){tds.get(0).attr("style", "background-color: rgb(255, 0, 150); ");return;}else if(tds.size()<1){return;}
            String maxText=tds.get(0).text().trim();maxText=maxText.contains("%")?maxText.substring(0, maxText.indexOf("%")):maxText;
            if("".equals(maxText)){continue;}
            float maxValue=Float.valueOf(maxText);
            
            float minValue=0;
            int minIndex=0;
            for(int i=tds.size()-1;i>=0;i--){
                String text=tds.get(i).text().trim();
                if(text.contains("%")){text=text.substring(0,text.indexOf("%"));}
                if(!"".equals(text)){minValue=Float.valueOf(text);break;}
                ++minIndex;
            }
            
            
            String mediumText=tds.get((tds.size()-minIndex)/2).text().trim();
            if(mediumText.contains("%")){mediumText=mediumText.substring(0,mediumText.indexOf("%"));}
            float mediumValue=Float.valueOf(mediumText);
            
            
            for(Element td:tds){
                String currentText=td.text().trim();
                if(currentText.contains("%")){currentText=currentText.substring(0,currentText.indexOf("%"));}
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
        LoggerService.debug("end + createColorGradation");
    }
    
    
    public Map<String, Object> getMonitorServerQualityData() throws Exception{
        LoggerService.debug("start + getMonitorServerQualityData");
        Map<String, Object> result=new LinkedHashMap<String, Object>();
        Future<Map> cn = pool.submit(new Report(1));//国服
        Future<Map> us =pool.submit(new Report(0));//国际服
        //分日付费
        Map<String, List<Map>> pay=payGroupByDay();
        Map cn_dataMap=cn.get();
        Map us_dataMap=us.get();
        result.put("pay", pay);
        if(us_dataMap!=null)result.put("us", us_dataMap);
        if(cn_dataMap!=null)result.put("cn", cn_dataMap);
        LoggerService.debug("end + getMonitorServerQualityData");
        return result;
    }
    
    //获取平台归类信息，可以走配置
    public Map<String, String> classifyChannels(){
        LoggerService.debug("start + classifyChannels");
        Map<String, String>result=new HashMap<String, String>();
        result.put("camel_ios", "camel_ios,camel_ios_arab");
        result.put("camel_google", "camel_google,camel_amazon,camel_google_arab");
        
        result.put("camel_zh_ios", "camel_zh2_ios,camel_zh_ios,camel_ios_cn");
        result.put("camel_cn_google", "camel_cn_talking,camel_google_cn_taptap,camel_google_cn_baidu,camel_google_cn_tencent,camel_google_cn");
        LoggerService.debug("end + classifyChannels");
        return result;
    }
    //分日付费
    public Map<String, List<Map>> payGroupByDay() throws Exception{
        LoggerService.debug("start + payGroupByDay");
        List<Map<String,String>> data = CustomQueryService.instance.queryList(663, null, new HashMap());
        List<Map>camel_ios=new ArrayList<Map>();
        List<Map>camel_google=new ArrayList<Map>();
        List<Map>camel_zh_ios=new ArrayList<Map>();
        List<Map>camel_cn_google=new ArrayList<Map>();
        Map<String, List<Map>>contaier=new LinkedHashMap<String, List<Map>>();
        Map<String, String>chan=classifyChannels();
        contaier.put("camel_zh_ios", camel_zh_ios);
        contaier.put("camel_cn_google", camel_cn_google);
        contaier.put("camel_ios", camel_ios);
        contaier.put("camel_google", camel_google);
        
        LoggerService.debug("contaier  after is {}",JsonUtils.toString(contaier));
        //同类型归类
        Set<String> ckeys = chan.keySet();
        for (Map row : data) {
            String register_channel=row.get("register_channel").toString();
            LoggerService.debug("register_channel is {}",register_channel);
            for (String key : ckeys) {
                String value=chan.get(key);
                if(valueflag(value,register_channel)){
                    contaier.get(key).add(row);
                    break;
                    }
                }
//                if(value.contains(register_channel)){
//                    contaier.get(key).add(row);
//                    break;
//                    }
         //   }
        }
        LoggerService.debug("contaier  after is {}",JsonUtils.toString(contaier));
        
        //同日期求和
        List<Integer>lost=new ArrayList<Integer>();
        Set<String> keys0 = contaier.keySet();
        for (String key0 : keys0) {
            List<Map> list=contaier.get(key0);
            lost.clear();
            for (int i = 0; i < list.size(); i++) {
                if(lost.contains(i)){
                    continue;
                    }//判断是否被统计过
                Map rowMap=list.get(i);
                String date=rowMap.get("install_date").toString();
                for (int j = i+1; j < list.size(); j++){
                    Map rowMap1=list.get(j);
                    String date1=rowMap1.get("install_date").toString();
                    if(date.equals(date1)){
                        Set keys = rowMap.keySet();
                        Iterator items = keys.iterator();
                        while(items.hasNext()){
                            String key = items.next().toString();
                            String value = rowMap.get(key).toString();
                            if(NumberUtils.isNumber(value)){
                                LoggerService.debug("put key is {}",key);
                                rowMap.put(key, Float.toString(Float.valueOf(rowMap.get(key).toString())+Float.valueOf(rowMap1.get(key).toString())));
                            }
                        }
                        lost.add(j);
                    }
                }
            }
            //将被统计过的对象删除
            for (Integer k : lost) {
                list.set(k, null);
            }
        }
        
        //按时间排序
        for (String key : keys0) {
            List<Map> list=contaier.get(key);
            for (int index =0;index<list.size();index++) {
                if(list.get(index)==null){
                    list.remove(index);
                    index--;
                };
               
            }
            sort(list,DateUtil.getInstance().getFormat("yyyy-MM-dd", TimeZone.getTimeZone("Asia/Shanghai")));
        }
        LoggerService.debug("end + payGroupByDay");
        return contaier;
    }
    public void sort(List<Map>list,final SimpleDateFormat format){
        Collections.sort(list, new Comparator<Map>(){
            @Override
            public int compare(Map o1, Map o2) {
                if(o1!=null&&o2==null){return -1;}
                if(o1==null&&o2!=null){return 1;}
                if(o1==null&&o2==null){return 0;}
                Date date1 =null;
                Date date2=null;
                try {
                    date1 = format.parse(o1.get("install_date").toString());
                    date2 = format.parse(o2.get("install_date").toString());
                } catch (ParseException e) {
                    e.printStackTrace();
                }
                long gap=date1.getTime()-date2.getTime();
                return gap==0?0:gap<0?-1:1;
            }
        });
    }
    
    class Report implements Callable<Map>{
        private int is_cn_group;
        public Report(int is_cn_group){
            this.is_cn_group=is_cn_group;
        }
        @Override
        public Map call() throws Exception {
            Map map=getData();
            return map;
        }
        
      //按服务器类型获取数据
        public Map<String, Object> getData() throws Exception{
            LoggerService.debug("start + getData is_cn_group " +is_cn_group);
            Map<String, Object>result=new LinkedHashMap<String, Object>();
            Map<String, String> serverMap = CustomQueryService.instance.getSuggestServerId(is_cn_group);
            //新服
            result.put("newServer", serverMap.size()<1?null:getNewServerData(is_cn_group,Integer.valueOf(serverMap.get(Integer.toString(0))).intValue()));
            //次新服
            result.put("secondServer", serverMap.size()<2?null:getNewServerData(is_cn_group,Integer.valueOf(serverMap.get(Integer.toString(1))).intValue()));
            //30天服务器付费走势表
            result.put("trend", CustomQueryService.instance.queryList(662, StringUtils.join(get30ServerdIds(is_cn_group), ","), new HashMap()));
            LoggerService.debug("end + getData is_cn_group " +is_cn_group);
            return result;
        }
    }
    
    public List<Integer> get30ServerdIds(int is_cn_group) throws Exception{
        LoggerService.debug("start + get30ServerdIds");
        String sql="select Server.id id from server_info Server,activity.server_loop_open_time oTime where Server.id=oTime.server_id and Server.is_cn_group="+is_cn_group+" and Server.status=1 and Server.id < 9000 and (unix_timestamp(now())-oTime.open_time/1000)<30*86401";
        List<Integer>list=(List<Integer>)CustomQueryGroupManager.instance.getSsoDbTemplate().query(sql, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Integer>list=new ArrayList<Integer>();
                while(rs.next()){
                    int serverId = rs.getInt("id");
                    if(serverId == 0){
                        continue;
                    }
                    list.add(serverId);
                }
                return list;
            }
        });
        LoggerService.debug("end + get30ServerdIds");
        return list;
    }
    
    //获取服务器的范围，国建分级，本服，跳服占比、服务器国家监控
    public Map getNewServerData(int is_cn_group,int server_id) throws Exception{
        LoggerService.debug("start + getNewServerData {},{}",is_cn_group,server_id);
        Map result=new LinkedHashMap();
        //服务器范围
        Map<String, String> range = getServerRange(is_cn_group,server_id);
        result.put("range", range);
        //服务器国家监控       
        List<Map<String,String>> monitorList=CustomQueryService.instance.queryList(574,String.valueOf(server_id),new HashMap());
        //国家分级
        Map<String, Map> cLevel=new HashMap<String, Map>();
        if(is_cn_group==0){//如果是美服
            cLevel = getCountryLevelData(monitorList);
        }
        result.put("cLevel", cLevel);
        //本服、跳服占比
        List<Map<String,String>> newJumpList = CustomQueryService.instance.queryList(665,String.valueOf(server_id),new HashMap());
        result.put("newJumpList", newJumpList);
        //开服参考——快照
        Map conditions = new HashMap();
        conditions.put("@@date1", DateUtil.getInstance().getlastDate("yyyy-MM-dd", TimeZone.getTimeZone("GMT+8:00"), -1));
        List<Map<String,String>> snapshot =CustomQueryService.instance.queryList(10199,null,conditions);//249  开服参考——快照
        Map<String,String> selectItem=new HashMap<String,String>();
        for(Map<String,String> item:snapshot){
            if(server_id==Integer.valueOf(item.get("server_id")).intValue()){
                selectItem=item;break;
            }
        }
        result.put("snapshot", selectItem);
        
        
        
        
        result.put("monitorList", monitorList);
        LoggerService.debug("end + getNewServerData getNewServerData {},{}",is_cn_group,server_id);
        return result;
    }
    
    //判断属于哪个级别
    public String isWhichLevel(Map map,List<Map> standard){
        LoggerService.debug("start + isWhichLevel");
        String platform=map.get("注册渠道").toString();
        String country=map.get("国家").toString();
        for (Map st : standard) {
            String sp=st.get("platform").toString();
            String sc=st.get("country_code").toString();
            if(platform.equals(sp)&&country.equals(sc)){
                return st.get("level").toString();
            }
        }
        LoggerService.debug("end + isWhichLevel");
        return "III";
    }
    //获取国家
    public List<Map> getCountryLevel() throws Exception{
        LoggerService.debug("start + getCountryLevel");
        final List<Map> result=new ArrayList<Map>();
        String sql="select `id`, `platform`, `country_code`, `level` from `activity`.`market_country_level`";
        CustomQueryGroupManager.instance.getSsoDbTemplate().query(sql, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while(rs.next()){
                    String platform=rs.getString("platform");
                    String country_code=rs.getString("country_code");
                    String level=rs.getString("level");
                    Map<String,String> map=new HashMap<String, String>();
                    map.put("platform", platform);
                    map.put("country_code", country_code);
                    map.put("level", level);
                    result.add(map);
                }
                return null;
            }
        });
        LoggerService.debug("end + getCountryLevel");
        return result;
    }
    
    public Map<String, Map>getCountryLevelData(List<Map<String,String>> data2) throws Exception{
        LoggerService.debug("start + getCountryLevelData");
        List<Map>temTable=new ArrayList<Map>();
        Map<String, Map>result=new LinkedHashMap<String, Map>();
        List<Map> data1 = getCountryLevel();
        
        for (Map map : data2) {
                String level=isWhichLevel(map,data1);
                if(level==null){throw new Exception("not find suit_level from table market_country_level    "+JsonUtils.toString(map));}
                map.put("level", level);
                temTable.add(map);
        }
        
        
        Map<String,Object> A=new HashMap<String,Object>();
        Map<String,Object> map1=new HashMap<String,Object>();
        Map<String,Object> map2=new HashMap<String,Object>();
        Map<String,Object> map3=new HashMap<String,Object>();
        
        System.out.println(JsonUtils.toString(temTable));
        
        for (Map map : temTable) {
            String level=null;
            try {
                level=map.get("level").toString();
            } catch (Exception e) {
                System.out.println(JsonUtils.toString(map));
            }
            
            if("A".equals(level)){
                if(A.size()<1){
                    A.put("uids", Integer.valueOf(map.get("UID数量").toString()));
                    A.put("five", Integer.valueOf(map.get("满五级").toString()));
                }else{
                    A.put("uids",Integer.valueOf(A.get("uids").toString())+Integer.valueOf(map.get("UID数量").toString()));
                    A.put("five",Integer.valueOf(A.get("five").toString())+Integer.valueOf(map.get("满五级").toString()));
                }
            }else if ("I".equals(level)) {
                if(map1.size()<1){
                    map1.put("uids", Integer.valueOf(map.get("UID数量").toString()));
                    map1.put("five", Integer.valueOf(map.get("满五级").toString()));
                }else{
                    map1.put("uids",Integer.valueOf(map1.get("uids").toString())+Integer.valueOf(map.get("UID数量").toString()));
                    map1.put("five",Integer.valueOf(map1.get("five").toString())+Integer.valueOf(map.get("满五级").toString()));
                }
            }else if ("II".equals(level)) {
                if(map2.size()<1){
                    map2.put("uids", Integer.valueOf(map.get("UID数量").toString())); 
                    map2.put("five", Integer.valueOf(map.get("满五级").toString()));
                }else{
                    map2.put("uids",Integer.valueOf(map2.get("uids").toString())+Integer.valueOf(map.get("UID数量").toString()));
                    map2.put("five",Integer.valueOf(map2.get("five").toString())+Integer.valueOf(map.get("满五级").toString()));
                }
            }else if ("III".equals(level)) {
                if(map3.size()<1){
                    map3.put("uids", Integer.valueOf(map.get("UID数量").toString()));
                    map3.put("five", Integer.valueOf(map.get("满五级").toString()));
                }else{
                    map3.put("uids",Integer.valueOf(map3.get("uids").toString())+Integer.valueOf(map.get("UID数量").toString()));
                    map3.put("five",Integer.valueOf(map3.get("five").toString())+Integer.valueOf(map.get("满五级").toString()));
                }
            }
        }
        
        if(A.get("uids")==null){A.put("uids", 0);A.put("five", 0);}
        if(map1.get("uids")==null){map1.put("uids", 0);map1.put("five", 0);}
        if(map2.get("uids")==null){map2.put("uids", 0);map2.put("five", 0);}
        if(map3.get("uids")==null){map3.put("uids", 0);map3.put("five", 0);}
        int total=Integer.valueOf(A.get("uids").toString())+Integer.valueOf(map1.get("uids").toString())+Integer.valueOf(map2.get("uids").toString())+Integer.valueOf(map3.get("uids").toString());
        A.put("proportion",String.valueOf(Integer.valueOf(A.get("uids").toString())/(total+0.0)));
        map1.put("proportion",String.valueOf(Integer.valueOf(map1.get("uids").toString())/(total+0.0)));
        map2.put("proportion",String.valueOf(Integer.valueOf(map2.get("uids").toString())/(total+0.0)));
        map3.put("proportion",String.valueOf(Integer.valueOf(map3.get("uids").toString())/(total+0.0)));
        
        result.put("A", A);
        result.put("I", map1);
        result.put("II", map2);
        result.put("III", map3);
        LoggerService.debug("end + getCountryLevelData");
        return result;
    }
    //服务器范围
    public Map<String, String> getServerRange(int is_cn_group,int server_id) throws Exception{
        LoggerService.debug("start + getServerRange is_cn_group="+is_cn_group+"   server_id="+server_id);
        //开服时间、统计时间初始化
        Date openTime=CustomQueryService.instance.getOpenServerTime(server_id),date=new Date();
        Map<String,String>result=new HashMap<String, String>();
        //服务器id
        result.put("server_id", String.valueOf(server_id));
        //服务器类型
        result.put("type", (0==is_cn_group)?"US":((1==is_cn_group)?"CN":((2==is_cn_group)?"泰奇":"")));
        result.put("statisticsTime", DateUtil.getInstance().format("yyyy-MM-dd HH:mm:ss", TimeZone.getTimeZone("GMT-0:00"), date));
        //开服时间,显示utc时间
        result.put("openServerTime", DateUtil.getInstance().format("yyyy-MM-dd HH:mm:ss", TimeZone.getTimeZone("GMT-0:00"), openTime));
        //独立ip
        result.put("disnectIPs", getServerDisnectIPs(server_id));
        //开服时长
        result.put("interval", DateUtil.getInstance().calTimeInterval(openTime, date));
        Map<String, Integer> map = getStatisticalData(server_id);
        //自然量
        Integer organic=map==null?null:map.get("organic");
        result.put("organic", map==null?null:String.valueOf(organic));
        //非自然量
        Integer uorganic=map==null?null:map.get("uorganic");
        result.put("uorganic", map==null?null:String.valueOf(uorganic));
        //自然量占比
        result.put("proportion",(organic==null||uorganic==null)?"0":String.valueOf(organic/(organic+uorganic+0.0)*100));
        LoggerService.debug("end + getServerRange");
        return result;
    }
    //获取一个服务器的独立IP数量
    public String getServerDisnectIPs(int server_id) throws Exception{
        LoggerService.debug("start + getServerDisnectIPs");
        Map conditions=new HashMap();
        conditions.put("@@server_id", server_id);
        List<Map<String,String>> list = CustomQueryService.instance.queryList(664,String.valueOf(server_id),conditions);
        LoggerService.debug("end + getServerDisnectIPs");
        return (list==null||list.size()<1)?null:list.get(0).get("count(distinct ip)").toString();
    }
    //获取自然量、非自然量
    public Map<String, Integer> getStatisticalData(int server_id) throws Exception{
        LoggerService.debug("start + getStatisticalData");
        Map conditions=new HashMap();
        conditions.put("@@server_id", String.valueOf(server_id));
        List<Map<String,String>> listRow = CustomQueryService.instance.queryList(666,String.valueOf(server_id),conditions);
        Map<String, Integer> result=new HashMap<String, Integer>();
        for (int i = 0; i < listRow.size(); i++) {           
            if(i==0){result.put("organic", Integer.valueOf(listRow.get(i).get("device_count").toString()));continue;}
            if(i==1){result.put("uorganic", Integer.valueOf(listRow.get(i).get("device_count").toString()));}
        }
        LoggerService.debug("end + getStatisticalData");
        return result;
    }
    
    //获取开服时间
    public Date getOpenServerTime(int server_id) throws Exception{
        LoggerService.debug("start + getOpenServerTime");
        JdbcTemplate activityTemplate = CustomQueryGroupManager.instance.getActivityDbTemplate();
        Long dateStamp=(Long)activityTemplate.query("SELECT open_time FROM activity.server_loop_open_time where server_id="+server_id, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                if(rs.next()){
                    return rs.getLong("open_time");
                }
                return null;
            }
        });
        LoggerService.debug("end + getOpenServerTime");
        return dateStamp==null?null:new Date(dateStamp);
    }
    

    public String getResult(String resourceId) throws Exception {
        LoggerService.debug("start + getResult resourceId" +resourceId);
        String html=getHtml();
        if(resourceId!=null){
            new Thread(ReportDataBase.getInstance(Integer.valueOf(resourceId),html,new Date().getTime(),reportJdbcTemplate)).start();
        }
        LoggerService.debug("start email质量日报");
        UcloudMailSender.getInstance().sendMail(
                new String[]{"yilv@camel4u.com","yezhen@camel4u.com","kai@camel4u.com","sunbeibei@camel4u.com","zhanghua@camel4u.com","jason@camel4u.com","shaxue@camel4u.com","wangjianhua@camel4u.com","guomiao@camel4u.com","longailin@camel4u.com","lijingjing@camel4u.com"},
                new String[]{"jiangwen@camel4u.com","liming@camel4u.com","dubaoxiu@camel4u.com","yansiqi@camel4u.com","data_group@camel4u.com","heyang@camel4u.com","wangfengjuan@camel4u.com","zhanglong@camel4u.com"},
                "【AGE of Z】服务器质量报告", html, "http");
//        UcloudMailSender.getInstance().sendMail(
//               new String[]{"zhanglong@camel4u.com"},
//                new String[]{"data_group@camel4u.com"},
//                "【AGE of Z】服务器质量报告", html, "http");
//        
//        UcloudMailSender.getInstance().sendMail(
//                new String[]{"baochaofan@camel4u.com"},
//                null,
//                "【AGE of Z】服务器质量报告", html, "http");
        LoggerService.debug("end + getResult");
        return html;
    }
    public void setReportJdbcTemplate(JdbcTemplate reportJdbcTemplate) {
        this.reportJdbcTemplate = reportJdbcTemplate;
    }

    public void getResult_auto(final String resourceId) {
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
    public boolean valueflag(String value,String chanel){
        String [] values = value.split(",");
        for (int i = 0; i < values.length; i++) {
            if(values[i].equals(chanel)){
                return true;
            }
        }
        return false;
    }
}
