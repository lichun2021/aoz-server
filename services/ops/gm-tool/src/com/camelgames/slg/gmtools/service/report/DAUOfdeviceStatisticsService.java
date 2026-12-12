package com.camelgames.slg.gmtools.service.report;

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
import java.util.Set;
import java.util.TimeZone;
import org.apache.commons.lang.StringUtils;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.tools.TextTemplateWrapper;

public class DAUOfdeviceStatisticsService {
    public static Set<Integer> validServerIds=new HashSet<Integer>();
    public static DAUOfdeviceStatisticsService instance;
    private JdbcTemplate reportJdbcTemplate;
    private static TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
    static{
        templateWrapper.setTemplateDiretoryPath("WEB-INF");
        templateWrapper.init();
    }
    public DAUOfdeviceStatisticsService(){ instance=this;}
    
    public void getResult(final String resourceId){
        new Thread(new Runnable(){
            @Override
            public void run() {
                try {
                    getDAUOfdeviceStatistics(resourceId);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }
    
    
    //DAU排重
    public String getDAUOfdeviceStatistics(String resourceId) throws Exception{
        LinkedHashMap<String,Map<String, List<Map>>> dataMap=new LinkedHashMap<String,Map<String, List<Map>>>();
        DataHandle handle=new DataHandle();
        dataMap.put("GS", Wrap.wrapT(handle.getGSMap()));
        dataMap.put("SSO", Wrap.wrapT(handle.getSSOMap()));
        dataMap.put("Pay", Wrap.wrapT(handle.getPayMap()));
        dataMap.put("LoginGS", Wrap.wrapT(handle.getLoginGSMap()));
        dataMap.put("RegisterGS", Wrap.wrapT(handle.getRegisterGSMap()));
        dataMap.put("DAUPayment", Wrap.wrapT(handle.getDAUPaymentMap()));
        dataMap.put("LoginSSO", Wrap.wrapT(handle.getLoginSSOMap()));
        
        String html=praseHtml(templateWrapper.transform("dauReport.html", new HashMap<String, Object>()),dataMap);
        if(resourceId!=null){new Thread(ReportDataBase.getInstance(Integer.valueOf(resourceId),html,new Date().getTime(),reportJdbcTemplate)).start();}
        new Stat1(null).sentReportMail(
                new String[]{"jiangwen@camel4u.com","liming@camel4u.com","guomiao@camel4u.com","yangjing@camel4u.com"},
                new String[] {"sunbeibei@camel4u.com","lijingjing@camel4u.com","shangjiashuo@camel4u.com","yansiqi@camel4u.com","baochaofan@camel4u.com"},
//                new String[]{"baochaofan@camel4u.com"},
//                new String[]{"shangjiashuo@camel4u.com"},
                html,"【AGE of Z】基础监控——新增&活跃&付费");
        
        return html;
    }
    public String praseHtml(String html,LinkedHashMap<String,Map<String, List<Map>>> dataMap) throws Exception{
        Document dom = Jsoup.parse(html);
        Set<Entry<String, Map<String, List<Map>>>> entrys = dataMap.entrySet();
        Iterator<Entry<String, Map<String, List<Map>>>> items = entrys.iterator();
        while(items.hasNext()){
            Entry<String, Map<String, List<Map>>> entry = items.next();
            createDom(entry.getValue(),dom.getElementsByTag("body").get(0));
        }
        //删除多余行
        Elements tables = dom.getElementsByTag("table");
        for (Element table : tables) {
            Elements trs = table.getElementsByTag("tr");
            for (Element tr : trs) {
                if(tr.getElementsByTag("th").size()>0){continue;}
                Element td = tr.getElementsByTag("td").get(0);
                if(!td.hasText()){td.parent().remove();}
            }
        }
        revise(dom);
        return dom.toString();
    }
    /**
     * 行按照特定规则（camel_google为第一行，camel_ios第二行，camel_amazon第三行，camel_taiqi最后一行，其他随意）排序
     * */
    public void revise(Document dom){
        Elements tables = dom.getElementsByTag("table");
        List<Element> temList=new ArrayList<Element>();
        Map<Integer,Element> temMap=new HashMap<Integer,Element>();
        for (Element table : tables) {
            temList.clear();
            Elements trs = table.getElementsByTag("tbody").get(0).getElementsByTag("tr");
            Element lastTr=null;
            for (Element tr : trs) {
                String text=tr.getElementsByTag("td").get(0).text();
                if("camel_google".equals(text.trim())){
                    temMap.put(0, tr); continue;
                }else if("camel_ios".equals(text.trim())){
                    temMap.put(1, tr); continue;
                }else if("camel_amazon".equals(text.trim())){
                    temMap.put(2, tr); continue;
                }else if ("camel_taiqi".equals(text.trim())){
                    lastTr=tr;continue;
                }
                temList.add(tr);
            }
            
            if(temMap.get(Integer.valueOf(0))!=null){temList.add(0, temMap.get(Integer.valueOf(0)));}
            if(temMap.get(Integer.valueOf(1))!=null){temList.add(1, temMap.get(Integer.valueOf(1)));}
            if(temMap.get(Integer.valueOf(2))!=null){temList.add(2, temMap.get(Integer.valueOf(2)));}
            if(lastTr!=null){temList.add(lastTr);}
            Element tbody=table.getElementsByTag("tbody").get(0);
            tbody.getElementsByTag("tr").remove();
            System.out.println("temList:"+temList.size()+"|"+"tbody"+tbody.html());
            for (Element tr : temList) {
                System.out.println(tr.getElementsByTag("td").get(0).text());
                tr.appendTo(tbody);
            }
        }
    }
    
    
    public void createDom(Map<String, List<Map>> gs,Element body){
        Element table = body.appendElement("table");
        Element tr = table.appendElement("thead").appendElement("tr");
        //创建表头
        List<Map> header=gs.get("header");
        Set<String> channels = gs.keySet();
        for (Map map : header) {
            tr.appendElement("th").text(map.get("head").toString());
        }
        //创建表内容
        Element tbody = table.appendElement("tbody");
        for (String channel : channels) {
            if(channel=="header"){continue;}
            tr=tbody.appendElement("tr");
            List<Map> tds = gs.get(channel);
            if(tds.size()==(header.size()-1)){
                for (int i = 0; i < tds.size(); i++) {
                    Map td=tds.get(i);
                    if(i==0){
                        tr.appendElement("td").text(channel);
                        tr.appendElement("td").text(td.get("value").toString());
                        continue;
                    }
                    tr.appendElement("td").text(td.get("value").toString());
                }
            }else if(tds.size()<(header.size()-1)){
                for (int i = 0; i < header.size(); i++) {
                    if(i==0){
                        tr.appendElement("td").text(channel);
                        continue;
                    }
                    String date = header.get(i).get("head").toString();
                    Map selected=null;
                    for (Map map : tds) {
                        if(date.equals(map.get("date").toString())){
                            selected=map;break;
                        }
                    }
                    if(selected==null){
                        tr.appendElement("td").text("");
                    }else{
                        tr.appendElement("td").text(selected.get("value").toString());
                    }
                }
            }
        }
    }
    //排序
    public <T>void sort(Map<String, List<T>> data){
        Set<String> keys = data.keySet();
        for (String key : keys) {
            List<T> list = data.get(key);
            Collections.sort(list,new Comparator<T>() {
                @Override
                public int compare(T o1, T o2) {
                    BeanInterface o11=(BeanInterface)o1;
                    BeanInterface o22=(BeanInterface)o2;
                    String dateStr1 = o11.dateFlag();
                    String dateStr2 = o22.dateFlag();
                    Calendar cal1=Calendar.getInstance(TimeZone.getTimeZone("GMT+8"));
                    Calendar cal2=Calendar.getInstance(TimeZone.getTimeZone("GMT+8"));
                    try {
                        if(dateStr1.contains("-")){
                            cal1.setTime(DateHandle.yyyyMMddByHyphen.parse(dateStr1));
                            cal2.setTime(DateHandle.yyyyMMddByHyphen.parse(dateStr2));
                        }else if(dateStr1.contains("/")){
                            cal1.setTime(DateHandle.yyyyMMddByForwardSlash.parse(dateStr1));
                            cal2.setTime(DateHandle.yyyyMMddByForwardSlash.parse(dateStr2));
                        }
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                    if(cal1.before(cal2)){
                        return -1;
                    }else if(cal1.after(cal2)){
                        return 1;
                    }else{
                        return 0;
                    }
                }
            });
        }
    }
    
    static interface BeanInterface{
        public String getComparisonFlag();//获取比较标志
        public String dateFlag();//日期标志
        public String getName();
        public String getValue();
        public String getFlag();
        public Map toMap();//转map
    }
    //数据请求及初步处理类
    class DataHandle{
        //新增-GS库分包体新增的bean
        public Map<String, List<GSBean>> getGSMap() throws Exception{
            Map conditions=new HashMap();
            conditions.put(GSBean.beginFlag, DateHandle.getBeginTimeStr_yyMMdd());
            conditions.put(GSBean.endFlag, DateHandle.getEndTimeStr_yyMMdd());
            Map map = CustomQueryService.instance.query(10045, getAllGameServerIdsByComma(), conditions, false);
            List<GSBean> data = Wrap.wrapGSBean(Wrap.wrap(map));
            
            //合并
            String key=null;
            Map<String,GSBean> temData=new HashMap<String, DAUOfdeviceStatisticsService.GSBean>();
            for (GSBean gsBean : data) {
                key=gsBean.registerChannel+gsBean.dayTime;
                if(!temData.containsKey(key)){
                    temData.put(key, gsBean);
                    continue;
                }
                GSBean gs=temData.get(key);
                gs.idCnt+=gsBean.idCnt;
            }
            
            data=new ArrayList<GSBean>(temData.values());
            
            Map<String, List<GSBean>> result=getMap(data);
            
            return result;
        }
        //新增-单点库分包体新增
        public Map<String, List<SSOBean>> getSSOMap() throws Exception{
            Map conditions=new HashMap();
            conditions.put(SSOBean.beginFlag, DateHandle.getBeginTimeStr_yyMMdd());
            conditions.put(SSOBean.endFlag, DateHandle.getEndTimeStr_yyMMdd());
            Map map = CustomQueryService.instance.query(10046, null, conditions, false);
            List<SSOBean> data = Wrap.wrapSSOBean(Wrap.wrap(map));
            return getMap(data);
        }
        //付费走势-付费渠道-支付库
        public Map<String, List<PayBean>> getPayMap() throws Exception{
            Map conditions=new HashMap();
            conditions.put(PayBean.beginFlag, DateHandle.getBeginTimeStr_yyMMdd());
            conditions.put(PayBean.endFlag, DateHandle.getEndTimeStr_yyMMdd());
            Map map = CustomQueryService.instance.query(10047, null, conditions, false);
            List<PayBean> data = Wrap.wrapPayBean(Wrap.wrap(map));
            return getMap(data);
        }
        //活跃-登录渠道-GS库
        public Map<String, List<LoginGSBean>> getLoginGSMap() throws Exception{
            Map conditions=new HashMap();
            conditions.put(LoginGSBean.beginFlag, DateHandle.getBeginTimeStr_yyyyMMdd());
            conditions.put(LoginGSBean.endFlag, DateHandle.getEndTimeStr_yyyyMMdd());
            Map map = CustomQueryService.instance.query(10048, getAllGameServerIdsByComma(), conditions, false);
            List<LoginGSBean> data = Wrap.wrapLoginGSBean(Wrap.wrap(map));
            //合并
            String key=null;
            Map<String,LoginGSBean> temData=new HashMap<String, DAUOfdeviceStatisticsService.LoginGSBean>();
            for (LoginGSBean loginGSBean : data) {
                key=loginGSBean.loginChannel+loginGSBean.loginDate;
                if(!temData.containsKey(key)){
                    temData.put(key, loginGSBean);
                    continue;
                }
                LoginGSBean gs=temData.get(key);
                gs.loginCnt+=loginGSBean.loginCnt;
            }
            return getMap(new ArrayList<LoginGSBean>(temData.values()));
        }
        //活跃-注册渠道-GS库
        public Map<String, List<RegisterGSBean>> getRegisterGSMap() throws Exception{
            Map conditions=new HashMap();
            conditions.put(RegisterGSBean.beginFlag, DateHandle.getBeginTimeStr_yyyyMMdd());
            conditions.put(RegisterGSBean.endFlag, DateHandle.getEndTimeStr_yyyyMMdd());
            Map map = CustomQueryService.instance.query(10052, getAllGameServerIdsByComma(), conditions, false);
            List<RegisterGSBean> data = Wrap.wrapRegisterGSBean(Wrap.wrap(map));
            //合并
            String key=null;
            Map<String,RegisterGSBean> temData=new HashMap<String, DAUOfdeviceStatisticsService.RegisterGSBean>();
            for (RegisterGSBean registerGSBean : data) {
                key=registerGSBean.registerChannel+registerGSBean.loginDate;
                if(!temData.containsKey(key)){
                    temData.put(key, registerGSBean);
                    continue;
                }
                RegisterGSBean gs=temData.get(key);
                gs.loginCnt+=registerGSBean.loginCnt;
            }
            
            return getMap(new ArrayList<RegisterGSBean>(temData.values()));
        }
        //付费DAU-登录渠道
        public Map<String, List<DAUPaymentBean>> getDAUPaymentMap() throws Exception{
            Map conditions=new HashMap();
            conditions.put(DAUPaymentBean.beginFlag, DateHandle.getBeginTimeStr_yyyyMMdd());
            conditions.put(DAUPaymentBean.endFlag, DateHandle.getEndTimeStr_yyyyMMdd());
            Map map = CustomQueryService.instance.query(10049, getAllGameServerIdsByComma(), conditions, false);
            List<DAUPaymentBean> data = Wrap.wrapDAUPaymentBean(Wrap.wrap(map));
            //合并
            String key=null;
            Map<String,DAUPaymentBean> temData=new HashMap<String, DAUOfdeviceStatisticsService.DAUPaymentBean>();
            for (DAUPaymentBean daupPaymentBean : data) {
                key=daupPaymentBean.loginChannel+daupPaymentBean.date;
                if(!temData.containsKey(key)){
                    temData.put(key, daupPaymentBean);
                    continue;
                }
                DAUPaymentBean gs=temData.get(key);
                gs.pau+=daupPaymentBean.pau;
            }
            return getMap(new ArrayList<DAUPaymentBean>(temData.values()));
        }
        //单点设备登录快照查询
        public Map<String, List<LoginSSOBean>> getLoginSSOMap() throws Exception{
            Map conditions=new HashMap();
            Map map = CustomQueryService.instance.query(10050, null, conditions, false);
            List<LoginSSOBean> data = Wrap.wrapLoginSSOBean(Wrap.wrap(map));
            return getMap(data);
        }
        
        public <T>Map<String, List<T>> getMap(List<T> data) throws Exception{
            Map<String, List<T>> result=new HashMap<String, List<T>>();
            Set<String> channels=new HashSet<String>();
            for (T t : data) {
                BeanInterface bean=(BeanInterface)t;
                channels.add(bean.getComparisonFlag());
            }
            for (String channel : channels) {
                if(!result.containsKey(channel)){
                    result.put(channel, new ArrayList<T>());
                }
                List<T> list=result.get(channel);
                for (T t : data) {
                    BeanInterface bean=(BeanInterface)t;
                    if(channel.equals(bean.getComparisonFlag())){
                        list.add(t);
                    }
                }
            }
            sort(result);
            return result;
        }
        
        public String getAllGameServerIdsByComma(){
            return StringUtils.join(getAllGameServerIds(), ",");
        }
        public Set<Integer> getAllGameServerIds(){
            validServerIds.clear();
            List<GameServer> servers = CustomQueryGroupManager.instance.getDefaultWorkingGroup().getGameServers();
            for (GameServer gameServer : servers) {
                if(0==gameServer.getGameServerId()){continue;}
                validServerIds.add(gameServer.getGameServerId());
            }
            return validServerIds;
        }
    }
    //日期处理类
    static class DateHandle{
        static SimpleDateFormat yyMMdd;
        static SimpleDateFormat yyyyMMdd;
        static SimpleDateFormat yyyyMMddByForwardSlash;
        static SimpleDateFormat yyyyMMddByHyphen;
        static{
            yyMMdd=new SimpleDateFormat("yyMMdd");
            yyyyMMdd=new SimpleDateFormat("yyyyMMdd");
            yyyyMMddByForwardSlash=new SimpleDateFormat("yyyy/MM/dd");
            yyyyMMddByHyphen=new SimpleDateFormat("yyyy-MM-dd");
            yyMMdd.setTimeZone(TimeZone.getTimeZone("GMT"));
            yyyyMMdd.setTimeZone(TimeZone.getTimeZone("GMT"));
            yyyyMMddByForwardSlash.setTimeZone(TimeZone.getTimeZone("GMT"));
            yyyyMMddByHyphen.setTimeZone(TimeZone.getTimeZone("GMT"));
        }
        public static String getEndTimeStr_yyMMdd(){
            return yyMMdd.format(new Date());
        }
        public static String getBeginTimeStr_yyMMdd(){
            long endTime=new Date().getTime()-30*24*3600*1000l;
            return yyMMdd.format(new Date(endTime));
        }
        public static String getEndTimeStr_yyyyMMdd(){
            return yyyyMMdd.format(new Date());
        }
        public static String getBeginTimeStr_yyyyMMdd(){
            long endTime=new Date().getTime()-30*24*3600*1000l;
            return yyyyMMdd.format(new Date(endTime));
        }
    }
    //数据封装类
    static class Wrap{
        //新增-GS库分包体新增的bean
        public static List<GSBean> wrapGSBean(List<Map> list){
            List<GSBean> result=new ArrayList<GSBean>();
            for (Map map : list) {
                GSBean gsBean=new GSBean();
                gsBean.dayTime=map.get("day_time").toString();
                gsBean.idCnt=Integer.valueOf(map.get("id_cnt").toString());
                gsBean.registerChannel=map.get("register_channel").toString();
                result.add(gsBean);
            }
            return result;
        }
        //新增-单点库分包体新增的bean
        public static List<SSOBean> wrapSSOBean(List<Map> list){
            List<SSOBean> result=new ArrayList<SSOBean>();
            for (Map map : list) {
                SSOBean sSOBean=new SSOBean();
                sSOBean.dayTime=map.get("day_time").toString();
                sSOBean.idCnt=Integer.valueOf(map.get("id_cnt").toString());
                sSOBean.registerChannel=map.get("register_channel").toString();
                result.add(sSOBean);
            }
            return result;
        }
        //付费走势-付费渠道-支付库
        public static List<PayBean> wrapPayBean(List<Map> list){
            List<PayBean> result=new ArrayList<DAUOfdeviceStatisticsService.PayBean>();
            for (Map map : list) {
                PayBean payBean=new PayBean();
                payBean.statDate=map.get("stat_date").toString();
                payBean.pay=Double.valueOf(map.get("pay").toString());
                payBean.paymentChannel=map.get("payment_channel").toString();
                result.add(payBean);
            }
            return result;
        }
        //活跃-登录渠道-GS库
        public static List<LoginGSBean> wrapLoginGSBean(List<Map> list){
            List<LoginGSBean> result=new ArrayList<DAUOfdeviceStatisticsService.LoginGSBean>();
            for (Map map : list) {
                LoginGSBean loginGSBean=new LoginGSBean();
                loginGSBean.loginDate=map.get("login_date").toString();
                loginGSBean.loginCnt=Integer.valueOf(map.get("login_cnt").toString());
                loginGSBean.loginChannel=map.get("login_channel").toString();
                result.add(loginGSBean);
            }
            return result;
        }
        //活跃-注册渠道-GS库
        public static List<RegisterGSBean> wrapRegisterGSBean(List<Map> list){
            List<RegisterGSBean> result=new ArrayList<DAUOfdeviceStatisticsService.RegisterGSBean>();
            for(Map map:list){
                RegisterGSBean registerGSBean=new RegisterGSBean();
                registerGSBean.loginCnt=Integer.valueOf(map.get("login_cnt").toString());
                registerGSBean.loginDate=map.get("login_date").toString();
                registerGSBean.registerChannel=map.get("register_channel").toString();
                result.add(registerGSBean);
            }
            return result;
        }
        //付费DAU-登录渠道
        public static List<DAUPaymentBean> wrapDAUPaymentBean(List<Map> list){
            List<DAUPaymentBean> result=new ArrayList<DAUOfdeviceStatisticsService.DAUPaymentBean>();
            for(Map map:list){
                DAUPaymentBean dauPaymentBean=new DAUPaymentBean();
                dauPaymentBean.pau=Integer.valueOf(map.get("PAU").toString());
                dauPaymentBean.loginChannel=map.get("login_channel").toString();
                dauPaymentBean.date=map.get("DATE_FORMAT(paylogin.login_date, '%Y/%m/%d')").toString();
                result.add(dauPaymentBean);
            }
            return result;
        }
        //单点设备登录快照查询
        public static List<LoginSSOBean> wrapLoginSSOBean(List<Map> list){
            List<LoginSSOBean> result=new ArrayList<DAUOfdeviceStatisticsService.LoginSSOBean>();
            for(Map map:list){
                LoginSSOBean loginSSOBean=new LoginSSOBean();
                loginSSOBean.camelChannel=map.get("camel_channel").toString();
                loginSSOBean.loginDate=map.get("login_date").toString();
                loginSSOBean.ssoAllDeviceLogin=Integer.valueOf(map.get("sso_all_device_login").toString());
                loginSSOBean.ssoLv2DeviceLogin=Integer.valueOf(map.get("sso_lv2_device_login").toString());
                loginSSOBean.ssoOldDeviceLogin=Integer.valueOf(map.get("sso_old_device_login").toString());
                loginSSOBean.uidCount=Integer.valueOf(map.get("uid_count").toString());
                result.add(loginSSOBean);
            }
            return result;
        }
        public static List<Map> wrap(Map map){
            return GiftReportService.Wrap.wrap(map);
        }
        public static <T> Map<String, List<Map>> wrapT(Map<String, List<T>> data){
            Map<String, List<Map>> result=new HashMap<String, List<Map>>();
            Set<String> keys = data.keySet();
            Set<String> head=new HashSet<String>();//表头
            BeanInterface tem1=null;
            for (String key : keys) {
                List<T> items = data.get(key);
                List<Map> list=new ArrayList<Map>();
                for (T t : items) {
                    BeanInterface it=(BeanInterface)t;
                    list.add(it.toMap());
                    tem1=it;
                    head.add(it.dateFlag());
                }
                result.put(key, list);
            }
            List<String> headList=new ArrayList<String>(head);
            Collections.sort(headList, new Comparator<String>() {//排序表头
                @Override
                public int compare(String o1, String o2) {
                    Calendar cal1=Calendar.getInstance(TimeZone.getTimeZone("GMT+8"));
                    Calendar cal2=Calendar.getInstance(TimeZone.getTimeZone("GMT+8"));
                    try {
                        if(o1.contains("-")){
                            cal1.setTime(DateHandle.yyyyMMddByHyphen.parse(o1));
                            cal2.setTime(DateHandle.yyyyMMddByHyphen.parse(o2));
                        }else if(o1.contains("/")){
                            cal1.setTime(DateHandle.yyyyMMddByForwardSlash.parse(o1));
                            cal2.setTime(DateHandle.yyyyMMddByForwardSlash.parse(o2));
                        }
                    } catch (ParseException e) {
                        e.printStackTrace();
                    }
                    if(cal1.before(cal2)){
                        return -1;
                    }else if(cal1.after(cal2)){
                        return 1;
                    }else{
                        return 0;
                    }
                }
            });
            List<Map>headMapList=new ArrayList<Map>();
            for (int i = 0; i < headList.size(); i++) {
                Map m=new HashMap();
                m.put("head", headList.get(i));
                headMapList.add(m);
            }
            Map m=new HashMap();
            m.put("head", tem1.getFlag());
            headMapList.add(0, m);
            result.put("header", headMapList);
            return result;
        }
    }
    //新增-GS库分包体新增的bean
    static class GSBean implements BeanInterface{
        static String flag="新增-GS库分包体新增";
        String dayTime;
        String registerChannel;
        int idCnt;
        static String beginFlag="@@start";
        static String endFlag="@@end";
        @Override
        public String getComparisonFlag() {
            return registerChannel;
        }
        @Override
        public String dateFlag() {
            return dayTime;
        }
        @Override
        public Map toMap() {
            Map map=new HashMap();
            map.put("date", dayTime);
            map.put("channel", registerChannel);
            map.put("value", idCnt);
            return map;
        }
        @Override
        public String getName() {
            return "idCnt";
        }
        @Override
        public String getValue() {
            return registerChannel;
        }
        @Override
        public String getFlag() {
            return flag;
        }
    }
    //新增-单点库分包体新增的bean
    static class SSOBean implements BeanInterface{
        static String flag="新增-单点库分包体新增";
        String dayTime;
        String registerChannel;
        int idCnt;
        static String beginFlag="@@start";
        static String endFlag="@@end";
        @Override
        public String getComparisonFlag() {
            // TODO Auto-generated method stub
            return registerChannel;
        }
        @Override
        public String dateFlag() {
            // TODO Auto-generated method stub
            return dayTime;
        }
        @Override
        public Map toMap() {
            Map map=new HashMap();
            map.put("date", dayTime);
            map.put("channel", registerChannel);
            map.put("value", idCnt);
            return map;
        }
        @Override
        public String getName() {
            // TODO Auto-generated method stub
            return "idCnt";
        }
        @Override
        public String getValue() {
            return registerChannel;
        }
        @Override
        public String getFlag() {
            // TODO Auto-generated method stub
            return flag;
        }
    }
    //付费走势-付费渠道-支付库
    static class PayBean implements BeanInterface{
        static String flag="付费走势-付费渠道-支付库";
        String statDate;
        double pay;
        String paymentChannel;
        static String beginFlag="@@start1";
        static String endFlag="@@end1";
        @Override
        public String getComparisonFlag() {
            // TODO Auto-generated method stub
            return paymentChannel;
        }
        @Override
        public String dateFlag() {
            // TODO Auto-generated method stub
            return statDate;
        }
        @Override
        public Map toMap() {
            Map map=new HashMap();
            map.put("date", statDate);
            map.put("channel", paymentChannel);
            map.put("value", pay);
            return map;
        }
        @Override
        public String getName() {
            // TODO Auto-generated method stub
            return "pay";
        }
        @Override
        public String getValue() {
            // TODO Auto-generated method stub
            return paymentChannel;
        }
        @Override
        public String getFlag() {
            // TODO Auto-generated method stub
            return flag;
        }
    }
    //活跃-登录渠道-GS库
    static class LoginGSBean implements BeanInterface{
        static String flag="活跃-登录渠道-GS库";
        int loginCnt;
        String loginDate;
        String loginChannel;
        static String beginFlag="@@start1";
        static String endFlag="@@end1";
        
        public int getLoginCnt() {
            return loginCnt;
        }
        public void setLoginCnt(int loginCnt) {
            this.loginCnt = loginCnt;
        }
        public String getLoginDate() {
            return loginDate;
        }
        public void setLoginDate(String loginDate) {
            this.loginDate = loginDate;
        }
        public String getLoginChannel() {
            return loginChannel;
        }
        public void setLoginChannel(String loginChannel) {
            this.loginChannel = loginChannel;
        }
        
        @Override
        public String getComparisonFlag() {
            // TODO Auto-generated method stub
            return loginChannel;
        }
        @Override
        public String dateFlag() {
            // TODO Auto-generated method stub
            return loginDate;
        }
        @Override
        public Map toMap() {
            Map map=new HashMap();
            map.put("date", loginDate);
            map.put("channel", loginChannel);
            map.put("value", loginCnt);
            return map;
        }
        @Override
        public String getName() {
            // TODO Auto-generated method stub
            return "loginCnt";
        }
        @Override
        public String getValue() {
            // TODO Auto-generated method stub
            return loginChannel;
        }
        @Override
        public String getFlag() {
            // TODO Auto-generated method stub
            return flag;
        }
    }
    //活跃-注册渠道-GS库
    static class RegisterGSBean implements BeanInterface{
        static String flag="活跃-注册渠道-GS库";
        int loginCnt;
        String loginDate;
        String registerChannel;
        static String beginFlag="@@start1";
        static String endFlag="@@end1";
        @Override
        public String getComparisonFlag() {
            // TODO Auto-generated method stub
            return registerChannel;
        }
        @Override
        public String dateFlag() {
            // TODO Auto-generated method stub
            return loginDate;
        }
        @Override
        public Map toMap() {
            Map map=new HashMap();
            map.put("date", loginDate);
            map.put("channel", registerChannel);
            map.put("value", loginCnt);
            return map;
        }
        @Override
        public String getName() {
            // TODO Auto-generated method stub
            return "loginCnt";
        }
        @Override
        public String getValue() {
            // TODO Auto-generated method stub
            return registerChannel;
        }
        @Override
        public String getFlag() {
            // TODO Auto-generated method stub
            return flag;
        }
    }
    //付费DAU-登录渠道
    static class DAUPaymentBean implements BeanInterface{
        static String flag="付费DAU-登录渠道";
        int pau;
        String loginChannel;
        String date;
        static String beginFlag="@@start1";
        static String endFlag="@@end1";
        @Override
        public String getComparisonFlag() {
            // TODO Auto-generated method stub
            return loginChannel;
        }
        @Override
        public String dateFlag() {
            // TODO Auto-generated method stub
            return date;
        }
        @Override
        public Map toMap() {
            Map map=new HashMap();
            map.put("date", date);
            map.put("channel", loginChannel);
            map.put("value", pau);
            return map;
        }
        @Override
        public String getName() {
            // TODO Auto-generated method stub
            return "pau";
        }
        @Override
        public String getValue() {
            // TODO Auto-generated method stub
            return loginChannel;
        }
        @Override
        public String getFlag() {
            // TODO Auto-generated method stub
            return flag;
        }
    }
    //单点设备登录快照查询
    static class LoginSSOBean implements BeanInterface{
        static String flag="单点设备登录快照查询";
        String camelChannel;
        String loginDate;
        int uidCount;
        int ssoAllDeviceLogin;
        int ssoOldDeviceLogin;
        int ssoLv2DeviceLogin;
        int total=0;
        static String beginFlag=null;
        static String endFlag=null;
        @Override
        public String getComparisonFlag() {
            return camelChannel;
        }
        @Override
        public String dateFlag() {
            // TODO Auto-generated method stub
            return loginDate;
        }
        @Override
        public Map toMap() {
            Map map=new HashMap();
            map.put("date", loginDate);
            map.put("channel", camelChannel);
            map.put("uidCount", uidCount);
            map.put("value", ssoOldDeviceLogin);
            map.put("ssoOldDeviceLogin", ssoOldDeviceLogin);
            map.put("ssoLv2DeviceLogin", ssoLv2DeviceLogin);
            map.put("total", (ssoAllDeviceLogin+ssoOldDeviceLogin+ssoLv2DeviceLogin));
            return map;
        }
        @Override
        public String getName() {
            // TODO Auto-generated method stub
            return "ssoOldDeviceLogin";
        }
        @Override
        public String getValue() {
            // TODO Auto-generated method stub
            return camelChannel;
        }
        @Override
        public String getFlag() {
            // TODO Auto-generated method stub
            return flag;
        }
    }
    
//    static class ReportDataBase implements Runnable{
//        private String html;
//        private JdbcTemplate jdbcTemplate;
//        private int resourceId;
//        private long time;
//        private ReportDataBase(int resourceId,String html,long time,JdbcTemplate jdbcTemplate){
//            this.resourceId=resourceId;this.html=html;this.time=time;this.jdbcTemplate=jdbcTemplate;
//        }
//        public static ReportDataBase getInstance(int resourceId,String html,long time,JdbcTemplate jdbcTemplate){
//            return new ReportDataBase(resourceId,html,time,jdbcTemplate);
//        }
//        @Override
//        public void run() {
//            jdbcTemplate.update("insert into history_report(resourceid,content,createtime) values(?,?,?)", new Object[]{resourceId,html,time});
//        }
//    }
    public void setReportJdbcTemplate(JdbcTemplate reportJdbcTemplate) {
        this.reportJdbcTemplate = reportJdbcTemplate;
    }
    
}
