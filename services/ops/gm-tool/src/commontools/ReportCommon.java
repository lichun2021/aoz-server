package commontools;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
 import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.service.ActivityService;
import com.camelgames.tools.TextTemplateWrapper;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.sun.mail.handlers.multipart_mixed;
import com.sun.org.apache.bcel.internal.generic.NEW;



/**
 * 此类封装一些日报的常用方法
 * @author Zhanglong
 *
 */
public class ReportCommon {
    private static String serveridAll = "";
    private static int ground = 1;
    
    
    
    
    /**
     * 获取没有合服的serverId
     * 格式1,2,4
     */
    public static String getServerAllIds(){
        StringBuffer stringBuffer = new StringBuffer();
        List<Integer> serverIdList = WorkingGroupManager.instance.getUSGameServerId(ground);
        //List<Integer> serverIdList = TestAoz.workingGroupManager.getCNGameServerId(ground);
        for(Integer i : serverIdList){
            if(i > 30){
                break;
            }
            if(i == serverIdList.get(serverIdList.size() -1) ){
                stringBuffer.append(i);
            }else{
                stringBuffer.append(i+",");
            }            
        }
        return stringBuffer.toString().substring(0,stringBuffer.toString().length() -1);
    }
    
    /**
     * 获取所有serverId(不包括合服)
     * 格式为1,6,7,9,16,19,20,37,41,49,54,59,65,66,67,68,69
     * @return
     * @param merage true 包含合服
     *               false 不包含合服
     * @throws Exception 
     */
    public static String getAllServerIdNotContainMerage(boolean merage) throws Exception{
        JdbcTemplate jdbcTemplate = CustomQueryGroupManager.instance.getSsoDbTemplate();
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
    
    
    public static String getAllServerIdTypeContainMerge(int type) throws Exception{
        JdbcTemplate jdbcTemplate = CustomQueryGroupManager.instance.getSsoDbTemplate();
        StringBuffer result = null ;
        LinkedHashMap<String, Object> server = null;
        int i =0;
        server = (LinkedHashMap) jdbcTemplate.query("select id from server_info where id>0 and id<9000 and zone_id  = 1 and is_cn_group=?", new Object[] {type }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                Map server = new LinkedHashMap();
                while (rs.next()) {
                    server.put("id"+rs.getInt("id"), rs.getInt("id"));
                }
                return server;
            }
        }); 
        
       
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
    
    
    
    public static String getTyeServer(int type){
        List<GameServer> getGameServers = WorkingGroupManager.instance.getGameServers(1);
        StringBuilder stringBuilder = new StringBuilder();
        for(GameServer gameServer : getGameServers){
            if(gameServer.getGameServerId()>0&&gameServer.getGameServerId()<9998){
                if(gameServer.getGameServerType()==type ){
                    stringBuilder.append(gameServer.getGameServerId()+",");
                }
            }
           
        }
        String string = "";
        if(",".equals(stringBuilder.substring(stringBuilder.toString().length()-1,stringBuilder.toString().length()))){
            string =  stringBuilder.substring(0,stringBuilder.toString().length()-1);
        }else{
            string =stringBuilder.toString();
        }
        return string;
        
    }
    /**
     * 获取最新服
     */
    public static String getLastServerId() throws Exception{
        List result = new ArrayList();
        List<Integer> serverIds = new ArrayList<Integer>();
        String serverIdString = "";
        List<Map> serverLoopOpenTimestimeList = ActivityService.instance.loadServerLoopOpenTime(1);
        if (serverLoopOpenTimestimeList != null){
            for(int i = 0; i < serverLoopOpenTimestimeList.size() ; i++){
                Map map = serverLoopOpenTimestimeList.get(i);
                int server = (Integer) map.get("server_id");
                serverIds.add(server);
            }
            int max = Collections.max(serverIds) -1;
            serverIdString = String.valueOf(max);
        }
        return serverIdString;
    }
    /**
     * 获取当前时间的的查询参数
     * 输出"@@date2":"20190528","@@date1":"20190528"
     * 返回的是当前日期
     * @param formatdate 日期格式
     * @param key 
     * @return
     * @throws ParseException 
     */
    public static Map replaceGetParamsDate(String formatdate,String keyFormate,String  key,
            int count,String type,int IntervalTime) throws ParseException{
        Map<String,Object> myMultimap = Maps.newHashMap();
        String currentTimeFormate = new SimpleDateFormat(formatdate).format(new Date());
        if(count == 1){
            myMultimap.put(keyFormate + key, currentTimeFormate);
        }else{
            for(int i = 1; i <= count;i++){
                String interVal = getAssignDate(currentTimeFormate, type, IntervalTime, false,formatdate);
                if(i ==1 ){
                    myMultimap.put(keyFormate + key+i, interVal);
                }else{
                    myMultimap.put(keyFormate + key+i, currentTimeFormate);
                }
            }
        }
        return  myMultimap;
        
    }
    /**
     * 获取当前时间的的查询参数
     * 输出"@@date2":"20190528","@@date1":"20190528"
     * @param key
     * @return
     */
    @Deprecated
    public static Map getParamsDate(String definedTime,String formatdate,String ... keys){
        Map result = new HashMap<String, Object>();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat(formatdate);
        String value = simpleDateFormat.format(new Date());
        if(keys.length == 1){
            result.put("@@"+keys[0], value);
        }else{
            for(int i = 1 ;i <= keys.length;i++){
                if(keys[0].equals(keys[1])){
                    result.put("@@"+keys[i-1]+i, value);
                }else{
                    result.put("@@"+keys[i-1]+1, definedTime);
                    result.put("@@"+keys[i]+1, value);
                    break;
                }
                
            }  
        }
        return result;
    }
   
    /**
     * 获取当前时间的的查询参数
     * 输出"@@date2":"20190528","@@date1":"20190528"
     * @param key
     * @return
     */
    public static Map getParamsDate(String definedTime,boolean token, String ... keys){
        Map result = new HashMap<String, Object>();
        SimpleDateFormat simpleDateFormat = new SimpleDateFormat("yyyyMMdd");
        String value = simpleDateFormat.format(new Date());
        if(keys.length == 1){
            result.put("@@"+keys[0], value);
        }else{
            for(int i = 1 ;i <= keys.length;i++){
                if(keys[0].equals(keys[1])){
                    if(token == false){
                        result.put("@@"+keys[i-1]+i, definedTime);
                        result.put("@@"+keys[i]+(i+1), value);
                        break;
                    }else{
                        result.put("@@"+keys[i-1]+i, value);
                    }
                 
                }else{
                    result.put("@@"+keys[i-1]+1, definedTime);
                    result.put("@@"+keys[i]+1, value);
                    break;
                }
                
            }  
        }
        return result;
    }
    
    /**
     * 从查询出来转成List格式
     * @param map
     * @return
     */
    public static List<?> getMapformat(Map map){
        List<Map> resultTemp = new ArrayList<Map>();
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
     * 小数变成百分数，并保留2位小数
     * @param map
     * @param parentKey
     * @param key
     * @param value
     */
    public static String getNumberPrecent(String obj) {
        if ((obj != null) && (obj !="") &&(obj != "")) {
            BigDecimal bigdec = new BigDecimal(obj).multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP);
            return String.valueOf(bigdec) + "%";
        } 
        return null;
       
    }
    public static String getNumberPrecent(double obj) {
        BigDecimal bigdec = new BigDecimal(obj).multiply(new BigDecimal(100)).setScale(2, BigDecimal.ROUND_HALF_UP);
        return String.valueOf(bigdec) + "%";
    }
    public static double getNumberPointTwo(double obj) {
        BigDecimal bigdec = new BigDecimal(obj).setScale(2, BigDecimal.ROUND_HALF_UP);
        return bigdec.doubleValue();
    }
    /**
     * 获取当前日期指定的前后
     * @param date 当前日期
     * @param typeTime 种类,是获取,天 月 还是小时
     * @param time 具体几天,几个小,几小时
     * @return
     * @throws ParseException 
     */
    public static String getAssignDate(String date,String typeTime,int time,Boolean flag) throws ParseException {
        SimpleDateFormat format = new SimpleDateFormat("yyyyMMdd");
        Calendar c = Calendar.getInstance();
        Date nowDate = format.parse(date);
        c.setTime(nowDate);
        if(typeTime.equals("day")){
            if(flag == true){
                c.add(Calendar.DATE, + time);
            }else{
                c.add(Calendar.DATE, - time);
            }
        }else if(typeTime.equals("mounth")){
            if(flag == true){
                c.add(Calendar.MONTH, + time);
            }else{
                c.add(Calendar.MONTH, - time);
            }
        }else if(typeTime.equals("year")){
            if(flag == true){
                c.add(Calendar.YEAR, + time);
            }else{
                c.add(Calendar.YEAR, - time);
            }
        }
        Date d = c.getTime();
        String day = format.format(d);
        return day;
    }
    
    /**
     * 获取当前日期指定的前后
     * @param date 当前日期
     * @param typeTime 种类,是获取,天 月 还是小时
     * @param time 具体几天,几个小,几小时
     * @param formatDate 格式 "yyyymmdd" "yyyy-mm-dd"
     * @return
     * @throws ParseException 
     */
    public static String getAssignDate(String date,String typeTime,int time,Boolean flag,String formatDate) throws ParseException {
        SimpleDateFormat format = new SimpleDateFormat(formatDate);
        Calendar c = Calendar.getInstance();
        Date nowDate = format.parse(date);
        c.setTime(nowDate);
        if(typeTime.equals("day")){
            if(flag == true){
                c.add(Calendar.DATE, + time);
            }else{
                c.add(Calendar.DATE, - time);
            }
        }else if(typeTime.equals("mounth")){
            if(flag == true){
                c.add(Calendar.MONTH, + time);
            }else{
                c.add(Calendar.MONTH, - time);
            }
        }else if(typeTime.equals("year")){
            if(flag == true){
                c.add(Calendar.YEAR, + time);
            }else{
                c.add(Calendar.YEAR, - time);
            }
        }
        Date d = c.getTime();
        String day = format.format(d);
        return day;
    }
    public static String getHtml(String tmeFile,Map pageData){
        TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
        templateWrapper.setTemplateDiretoryPath("WEB-INF/template");
        templateWrapper.init();
        String html = templateWrapper.transform(tmeFile, pageData);
        return html;
    }
    /**
     * 根据日tMap 
     * @param join期把一个listMap加入到另一个lis
     * @param reuslt
     * @param date 日期的key
     * @return
     */
    public static void merageList (List<Map> join,List<Map> result,String dateJoin,String dateResult){
        System.out.println("开始合并:" + result.get(1).size());
        for(Map map :result){
            String dateString = (String) map.get(dateResult);
            for(Map<String, Object> map2 : join){
                String dateString2 = (String) map2.get(dateJoin);
                if(dateString.equals(dateString2)){
                    for(Map.Entry<String, Object> entry : map2.entrySet()){
                        map.put(entry.getKey(), entry.getValue());
                    }
                }
            }
        }
        System.out.println("合并完成:" +result.get(1).size());
    }
    /**
     * 把里面的map根据日期,求出总和
     * 目前只是使用一列,以后在增加
     * @param result
     * @return
     */
    public static List<Map> merageDateValue(List<Map> result,String date,String key){
        List<String> dateList = new LinkedList<String>();
        List<Map> resultMost = new ArrayList<Map>();
        for(Map map : result){
            String dateMap = (String) map.get(date);
            if(!dateList.contains(dateMap)){
                dateList.add(dateMap);
            }
        }
        
        for(String dateNeed : dateList){
            Map resultMostMap = new LinkedHashMap();
            for(Map map :result){
                String dateMap = (String) map.get(date); 
                if(dateNeed.equals(dateMap)){
                    int keyInt =Integer.valueOf((String) map.get(key));
                    int keyIntMap =  (Integer) (resultMostMap.get(key) == null? 0: resultMostMap.get(key));
                    resultMostMap.put("install_date", dateMap);
                    resultMostMap.put(key,keyIntMap+=keyInt);
                }
            }
            resultMost.add(resultMostMap);
        }
        return resultMost;
        
    }
    
    /**
     * 把里面的map根据日期,求出总和
     * 目前只是使用一列,以后在增加
     * @param result
     * @return
     */
    public static List<Map> merageDateValue(List<Map> result,String date,String... keys){
        List<String> dateList = new LinkedList<String>();
        List<Map> resultMost = new ArrayList<Map>();
        for(Map map : result){
            String dateMap = (String) map.get(date);
            if(!dateList.contains(dateMap)){
                dateList.add(dateMap);
            }
        }
        
        for(String dateNeed : dateList){
            Map resultMostMap = new LinkedHashMap();
                for(Map map :result){
                    for(String key:keys){
                    String dateMap = (String) map.get(date); 
                    if(dateNeed.equals(dateMap)){
                        try {
                            float keyInt =Float.valueOf((String) (map.get(key).equals("")? 0f :  map.get(key)));
                            float keyIntMap =  (Float) (resultMostMap.get(key) == null? 0f: resultMostMap.get(key));
                            resultMostMap.put("install_date", dateMap);
                            resultMostMap.put(key,keyIntMap+=keyInt);
                        } catch (Exception e) {
                            System.out.println("map::::::"+ map.toString());
                            System.out.println("key::::::"+ key);
                        }
                        
                    }
                }
            }
            resultMost.add(resultMostMap);
            
        }
        return resultMost;
        
    }
    
    /**
     * 通过日期,把查出来的所有服的数据求和
     * @param map 根据id,查询出来
     * @param install_date 日期
     * @param keys 求和的列
     * @return
     */
    public static List<Map> sumAllServersToDate(Map map,String install_date,String serverId){
        List<Map> list = (List<Map>) getMapformat(map);
        List<String> date = new LinkedList<String>();
        Map<String, List<Map>> dateCollection = new HashMap<String,List<Map>>(); 
        List<String> mapKeyNotConServerAndTime = new LinkedList<String>();
        Map<String,Object> getKeysNotConServerAndTime = list.get(0);
        List<Map> result = new ArrayList<Map>();
        
        
        for(Entry<String, Object> entry1 : getKeysNotConServerAndTime.entrySet()){
            String key = entry1.getKey();
            if(!key.contains(serverId) && !key.contains(install_date)){
                mapKeyNotConServerAndTime.add(key);
            }
        }
        
        for(Map map2 :list){
            String dateId = (String) map2.get(install_date);
            if(!date.contains(dateId)){
                date.add(dateId);
            }
        }
        
        for(String dateItem : date){
            List<Map> dateDataList = new LinkedList<Map>();
            for(Map map2 :list){
                String dateString = (String) map2.get(install_date);
                if(dateItem.equals(dateString)){
                    dateDataList.add(map2);
                    
                }
            }
            dateCollection.put(dateItem, dateDataList);
        }
      
       for(Entry<String, List<Map>> entry : dateCollection.entrySet()){
           String key = entry.getKey();
           List<Map> dateList = entry.getValue();
           Map sumMap = new HashMap();
           for(String keySum :mapKeyNotConServerAndTime){
               long count = 0l;
               for(Map map2 : dateList){
                   long sumCount = Long.valueOf((String)map2.get(keySum));
                   count += sumCount;
              }
               sumMap.put(keySum, count);
               sumMap.put(install_date, key);
           }
           result.add(sumMap);
       }
       
        return result;
        
    }
    /**
     * 添加色阶
     * @param html
     * @return
     */
    public static String getColor(Element table,int number,int rgbBiggerStart,int rgbBiggerEnd,int rgbSmallerStart,int rgbSmalllerEnd){
        for(int i = 0;i < number;i++){
            Elements eds = table.getElementsByClass("C_"+i);
            if(eds == null || eds.size() == 0){
                continue;
            }
            Collections.sort(eds, new Comparator<Element>(){
                @Override
                public int compare(Element o1, Element o2) {
                    String one = doAwaySymbolNumber(o1.text().trim());
                    String two = doAwaySymbolNumber(o2.text().trim());
                    float f1=Float.valueOf("".equals(one)?"0":one);
                    float f2=Float.valueOf("".equals(two)?"0":two);
                    return f1-f2 < 0? 1 : (f1-f2 == 0? 0 : -1);
                }
               });
            //去掉eds的0
            LinkedList<String> edsRemoveZero = new LinkedList<String>();
            for(int j = 0; j < eds.size(); j++){
                String txt = doAwaySymbolNumber(eds.get(j).text().trim());
                if(!txt.equals("0") && !txt.equals("0.0") && !txt.equals("") &&  !txt.equals(" ")){
                    edsRemoveZero.add(txt);
                }
            }
            //获取中间的值
            
            int num = edsRemoveZero.size();
            if(num == 0){
                continue;
            }
            String middleNumber = "";
            if(num % 2 ==0){
                if(edsRemoveZero.get(num/2).indexOf(".") != -1){
                    middleNumber = String.valueOf(
                            (Double.valueOf(edsRemoveZero.get(num/2)) 
                                       +  Double.valueOf(edsRemoveZero.get(num/2 - 1))) / 2);  
                }else{
                    middleNumber = String.valueOf(
                            (Integer.valueOf(edsRemoveZero.get(num/2)) 
                                       +  Integer.valueOf(edsRemoveZero.get(num/2 - 1))) / 2);  
                }
                                               
            }else{
                middleNumber = edsRemoveZero.get(num/2);
            }
            float midTd =Float.valueOf(middleNumber);
            int maxStep = 0;
            int minStep = 0;
            for(int j = 0; j < eds.size();j++ ){
                String crurenTdString = doAwaySymbolNumber(eds.get(j).text());
                if(crurenTdString.equals("")){
                    continue;
                }
                float current =  Float.valueOf(crurenTdString);
                if(current >= midTd){
                    maxStep++;
                }else{
                    minStep++;
                }
            }
            int color = 0;
            double colorYello = 255.0;
            int colorBigger = 0;
            int colorSmall = 0;
            boolean flag = true;
            for(Element td:eds){
                String currentText = doAwaySymbolNumber(td.text().trim());
                float currentValue = Float.valueOf("".equals(currentText)?"0":currentText);
                if(currentValue==0){
                    continue;
                    }
                if(currentValue >= midTd){
                    double g =0.0;
                    if(maxStep > 255){
                        g = (Double) 255.0 * 2.5/maxStep;
                    }else{
                         g = (Double) 255.0/maxStep;
                    }
                    
                    colorBigger = (int) (colorBigger + (color + g));
                    td.attr("style", "background-color: rgb("+rgbBiggerStart+","+ colorBigger +","+rgbBiggerEnd+");");
                    continue;
                }else{
                    double g = 0.0;
                    if(minStep > 255){
                        g = (Double) 255.0 * 2.5/minStep;
                    }else{
                         g = (Double) 255.0/minStep;
                    }
                    if(flag){
                        colorSmall = (int) (colorYello - g) ;
                        flag = false;
                    }else{
                        colorSmall = (int) (colorSmall -g);
                    }
                    td.attr("style", "background-color: rgb(" +(colorSmall)+","+rgbSmallerStart+" ,"+rgbSmalllerEnd+");");
                    continue;
                }
            }
        }
        
        return null;
        
    }
    /**
     * 去掉数字钟的逗号,百分号,或者美元
     * @param date
     * @return
     */
    public static String doAwaySymbolNumber(String date){
        String currentText = date;
        if(currentText.contains(",") || currentText.contains("%") || currentText.contains("$")){
            currentText = currentText.replaceAll(",", "");
            currentText = currentText.indexOf("%")==-1 ? currentText : currentText.substring(0,currentText.indexOf("%"));
            currentText = currentText.indexOf("$")==-1 ? currentText : currentText.substring(currentText.indexOf("$")+1,currentText.length());
        }
        return currentText;
    }
    /**
     * 通过日期,把第二个list中的map添加到第一个listMap
     * @param frist
     * @param second
     * @param date
     * @return
     */
    public static List<Map> mergerListMap(List<Map> frist,List<Map> second,String fristDate,String secondDate){
        for(Map map : frist){
            String date = (String) map.get(fristDate);
            for(Map map2 : second){
                String date2 = (String) map2.get(secondDate);
                if(date.equals(date2)){
                    map.putAll(map2);
                }
            }
        }
        return frist;
    }
    /**
     * 增加map中的某些结果
     * @param frist
     * @param second
     * @param date
     * @return
     */
    public static List<Map> addDivisionMap(List<Map> frist,String field,String fields){
        for(Map map : frist){
         // long element  = Long.valueOf((String)map.get(field)) ;
          //BigDecimal eleBigDecimal =(BigDecimal)map.get(field);
          float eleBigDecimal = (Float)map.get(field);
          float denominator = (Float) map.get(fields);
          float avenResourceLose = eleBigDecimal  / Float.valueOf(denominator);
          map.put("avenResourceLose", avenResourceLose);
        }
        return frist;
    }
    
    public static List<String> dateCurrent(int days){
        List<String> date = new ArrayList<String>();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd");
        Calendar c = Calendar.getInstance();
        for(int i = 1;i<=days;i++){
            c.setTime(new Date());
            c.add(Calendar.DATE, - i);
            Date d = c.getTime();
            String day = format.format(d);
            date.add(day);
        }
        return date;
    }
    
    
    /**
     * 获取一共有多少服(不包含合服)
     * @return
     * @throws Exception
     */
    public static int getServerIdNum(){
        int i = 0;
        try {
            JdbcTemplate jdbcTemplate = WorkingGroupManager.instance.getWorkingGroupSsoDbTemplate(1);
            i = (Integer) jdbcTemplate.query("select count(1)  from server_info where  merge_server_id = 0  and zone_id  = 1", new Object[] {  }, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    int i = rs.getInt("count(1)");
                    return i;
                }
            });
        } catch (Exception e) {
            // TODO: handle exception
        }
        return i;
    
       
    }
    /**
     * 得到倒数服务器,比如输入2,得到最新服和次新服
     * 格式156,157
     * @return
     */
    public static String getMostNewAndSecond(int number){
        StringBuilder serveridString = new StringBuilder();
        List<GameServer>  gmGameServers = CustomQueryGroupManager.instance.getDefaultWorkingGroup().getGameServers();
        Collections.sort(gmGameServers, new Comparator<GameServer>() {
            @Override
            public int compare(GameServer w1, GameServer w2) {
                return new Integer(w2.getGameServerId()).compareTo(w1.getGameServerId()); 
            }
        });
        if(number == 1){
            return gmGameServers.get(0).getGameServerId()+"";
        }else{
            for(int i = 0;i < number; i++){
             
                int zoonId = gmGameServers.get(i).getZoneId();
                if(zoonId == 1){
                    int serverId = gmGameServers.get(i).getGameServerId();
                    serveridString.append(serverId+",");
                }else{
                    number ++;
                }
                
            }
        }
        return  serveridString.toString().indexOf(",",serveridString.toString().length()-1) == -1 ? 
                serveridString.toString()   :
                    serveridString.toString().substring(0, serveridString.toString().length()-1);
        
    }
    /**
     * 返回当前日期得近一个小时
     * 格式{ "@@date1":"2020-05-08 6","@@date2":"2020-05-08 7"}
     * @return
     */
    public static Map getDatehour(){
        Map map = new HashMap();
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd h");
        Calendar c = Calendar.getInstance();
        c.setTime(new Date());
        c.add(Calendar.HOUR, - 1);
        map.put("@@date1", format.format(c.getTime()));
        map.put("@@date2", format.format(new Date()));
        return map;
        
    }
    public static String getServeridAll() {
        return serveridAll;
    }

    public static void setServeridAll(String serveridAll) {
        ReportCommon.serveridAll = serveridAll;
    }
}
