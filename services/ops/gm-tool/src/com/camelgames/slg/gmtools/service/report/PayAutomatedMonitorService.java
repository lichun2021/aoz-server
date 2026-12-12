package com.camelgames.slg.gmtools.service.report;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TimeZone;
import org.apache.commons.lang.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.tools.TextTemplateWrapper;

public class PayAutomatedMonitorService {
    public static PayAutomatedMonitorService instance;
    private static TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
    private JdbcTemplate reportJdbcTemplate;
    static{
        templateWrapper.setTemplateDiretoryPath("WEB-INF/template");
        templateWrapper.init();
    }
    
    public PayAutomatedMonitorService(){
        if(instance==null){instance=this;}
    }
    
    public void getResult1(final String start,final String end,final int resourceId){
        new Thread(new Runnable(){
            @Override
            public void run() {
                String html=getHtml(start,end);
                try {
                    new Thread(ReportDataBase.getInstance(resourceId, html, Tools.yyyyMMdd.parse(end).getTime(), reportJdbcTemplate)).start();
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }
    
    public String getHtml(String start,String end){
        List<Map> list =null;
        try {
            list = getResult(start,end);
        } catch (Exception e) {
            e.printStackTrace();
        }
        Map dataMap=new HashMap();
        dataMap.put("dataList", list);
        return templateWrapper.transform("report/pay_auto_monitor.html", dataMap);
    }
    
    public List<Map> getResult(String start,String end) throws Exception{
        List<Map> result=new ArrayList<Map>();
        List<PayBean> baseInfo = getPayBeanList(start,end);
        List<GameServer> gameServers = getGameServerList();
        List<OpenTime> serverOpenTimes = getOpenTimeBeanList();
       
        long now=new Date().getTime();
        for (PayBean payBean : baseInfo) {
            for (OpenTime openTime : serverOpenTimes) {
                if(payBean.serverId==openTime.serverId){
                    //计算开服日期
                    payBean.openDate=Tools.format.format(new Date(openTime.openTime));
                    long difference=now-openTime.openTime;
                    payBean.openDays=String.valueOf(difference/(24*60*60*1000));
                    break;
                }
            }
            for (GameServer gameServer : gameServers) {
                if(payBean.serverId==gameServer.getGameServerId()){
                    int type=gameServer.getGameServerType();
                    String flag=type==0?"海外服":type==1?"国服":"泰奇服";
                    payBean.serverType=flag;
                }
            }
            result.add(payBean.toMap());
        }
        return result;
    }
    
    //数据监控数据获取
    public List<PayBean> getPayBeanList(String start,String end) throws Exception{
        Map conditions=new HashMap();
        conditions.put(PayBean.beginFlag, start);
        conditions.put(PayBean.endFlag, end);
        List<Integer> serverIdsList = getAllGamesServerIdsList();
       
        return wrapPayBean(query(1348,StringUtils.join(serverIdsList, ","),conditions));
    }
    //获取服务器列表（内含服务器类型）
    public List<GameServer> getGameServerList(){
        return CustomQueryGroupManager.instance.getDefaultWorkingGroup().getGameServers();
    }
    
    //开服时间获取
    public List<OpenTime> getOpenTimeBeanList() throws Exception{
        List<OpenTime> result=new ArrayList<PayAutomatedMonitorService.OpenTime>();
        if(GiftReportService.serverOpenTime.size()<1){
            GiftReportService.instance.getServerOpenTime();
        }
        Map<Integer, Long> data = GiftReportService.serverOpenTime;
        Set<Integer> serverIds = data.keySet();
        for (Integer serverId : serverIds) {
            OpenTime openTime=new OpenTime();
            openTime.serverId=serverId;
            openTime.openTime=data.get(serverId);
            result.add(openTime);
        }
        return result;
    }
    
    //获取所有游戏服务器的id
    public List<Integer> getAllGamesServerIdsList(){
        List<Integer> result=new ArrayList<Integer>();
        List<GameServer> serverList = getGameServerList();
        for (GameServer gameServer : serverList) {
            result.add(gameServer.getGameServerId());
        }
        return result;
    }
    //包装为bean
    public List<PayBean> wrapPayBean(Map map){
        List<PayBean> result=new ArrayList<PayAutomatedMonitorService.PayBean>();
        List<Map> data = DAUOfdeviceStatisticsService.Wrap.wrap(map);
        for (Map m : data) {
            PayBean payBean=new PayBean();
            payBean.date=m.get("date").toString();
            payBean.serverId=Integer.valueOf(m.get("server_id").toString());
            if(m.get("当日新增")!=null&&m.get("当日新增").toString().trim().length()>0){
                payBean.addedInNow=Integer.valueOf(m.get("当日新增").toString());
            }
            if(m.get("DAU")!=null&&m.get("DAU").toString().trim().length()>0){
                payBean.dau=Integer.valueOf(m.get("DAU").toString()); 
            }
            if(m.get("总付费用户")!=null&&m.get("总付费用户").toString().trim().length()>0){
                payBean.totalUsers=Integer.valueOf(m.get("总付费用户").toString());  
            }
            if(m.get("当日新增付费用户")!=null&&m.get("当日新增付费用户").toString().trim().length()>0){
                payBean.nowUsers=Integer.valueOf(m.get("当日新增付费用户").toString());
            }
            if(m.get("当日登陆付费")!=null&&m.get("当日登陆付费").toString().length()>0){
                payBean.loginUsers=Integer.valueOf(m.get("当日登陆付费").toString());
            }
            if(m.get("当日付费用户")!=null&&m.get("当日付费用户").toString().trim().length()>0){
                payBean.nowPayUsers=Integer.valueOf(m.get("当日付费用户").toString());
            }
            if(m.get("当日付费量")!=null&&m.get("当日付费量").toString().trim().length()>0){
                payBean.nowPayNum=Double.valueOf(m.get("当日付费量").toString());
            }
            if(m.get("当日交易次数")!=null&&m.get("当日交易次数").toString().trim().length()>0){
                payBean.transactionNum=Integer.valueOf(m.get("当日交易次数").toString());
            }
            if(m.get("付费用户钻石余量")!=null&&m.get("付费用户钻石余量").toString().trim().length()>0){
                payBean.diamondSurplus=Long.valueOf(m.get("付费用户钻石余量").toString());
            }
            if(m.get("付费用户钻石增加")!=null&&m.get("付费用户钻石增加").toString().trim().length()>0){
                payBean.diamondIncrement=Long.valueOf(m.get("付费用户钻石增加").toString());
            }
            if(m.get("付费用户钻石花费")!=null&&m.get("付费用户钻石花费").toString().trim().length()>0){
                payBean.diamondPay=Long.valueOf(m.get("付费用户钻石花费").toString());
            }
            if(m.get("付费用户PVE总次数")!=null&&m.get("付费用户PVE总次数").toString().trim().length()>0){
                payBean.pve=Integer.valueOf(m.get("付费用户PVE总次数").toString());
            }
            if(m.get("付费用户登录总次数")!=null&&m.get("付费用户登录总次数").toString().trim().length()>0){
                payBean.loginNum=Integer.valueOf(m.get("付费用户登录总次数").toString());
            }
            if(m.get("付费用户总战力上升")!=null&&m.get("付费用户总战力上升").toString().trim().length()>0){
                payBean.CombatPowerIncrement=Long.valueOf(m.get("付费用户总战力上升").toString());
            }
            if(m.get("付费用户总战力消耗")!=null&&m.get("付费用户总战力消耗").toString().trim().length()>0){
                payBean.CombatPowerConsumption=Long.valueOf(m.get("付费用户总战力消耗").toString());
            }
            if(m.get("付费用户死兵_123")!=null&&m.get("付费用户死兵_123").toString().trim().length()>0){
                payBean.deadSoldierNum123=Integer.valueOf(m.get("付费用户死兵_123").toString());
            }
            if(m.get("付费用户死兵_456")!=null&&m.get("付费用户死兵_456").toString().trim().length()>0){
                payBean.deadSoldierNum456=Integer.valueOf(m.get("付费用户死兵_456").toString());
            }
            if(m.get("付费用户死兵_789")!=null&&m.get("付费用户死兵_789").toString().trim().length()>0){
                payBean.deadSoldierNum789=Integer.valueOf(m.get("付费用户死兵_789").toString());
            }
            if(m.get("付费用户死兵_1011")!=null&&m.get("付费用户死兵_1011").toString().trim().length()>0){
                payBean.deadSoldierNum1011=Integer.valueOf(m.get("付费用户死兵_1011").toString());
            }
            if(m.get("付费用户伤兵_123")!=null&&m.get("付费用户伤兵_123").toString().trim().length()>0){
                payBean.woundedSoldierNum123=Integer.valueOf(m.get("付费用户伤兵_123").toString());
            }
            if(m.get("付费用户伤兵_456")!=null&&m.get("付费用户伤兵_456").toString().trim().length()>0){
                payBean.woundedSoldierNum456=Integer.valueOf(m.get("付费用户伤兵_456").toString());
            }
            if(m.get("付费用户伤兵_789")!=null&&m.get("付费用户伤兵_789").toString().trim().length()>0){
                payBean.woundedSoldierNum789=Integer.valueOf(m.get("付费用户伤兵_789").toString());
            }
            if(m.get("付费用户伤兵_1011")!=null&&m.get("付费用户伤兵_1011").toString().trim().length()>0){
                payBean.woundedSoldierNum1011=Integer.valueOf(m.get("付费用户伤兵_1011").toString());
            }
           
            result.add(payBean);
        }
        return result;
    }
    //查询
    public Map query(int queryId, String serverId, Map conditions) throws Exception{
        return CustomQueryService.instance.query(1348, serverId, conditions, false);
    }
    
    static class Tools{
        static SimpleDateFormat format=new SimpleDateFormat("yyyy/MM/dd");
        static SimpleDateFormat yyMMdd=new SimpleDateFormat("yyMMdd");
        static SimpleDateFormat yyyyMMdd=new SimpleDateFormat("yyyyMMdd");
        static{
            format.setTimeZone(TimeZone.getTimeZone("GMT+8"));
            yyMMdd.setTimeZone(TimeZone.getTimeZone("GMT+8"));
            yyyyMMdd.setTimeZone(TimeZone.getTimeZone("GMT+8"));
        }
        
        
        
    }
    //开服时间
    static class OpenTime{
        int serverId;
        long openTime;
    }
    //付费用户监控
    static class PayBean{
        static String beginFlag="@@date1";
        static String endFlag="@@date2";
        String openDate;//开服日期
        String date;
        int serverId;//server_id
        String serverType;//服务器类型或者标志
        String openDays;//开服天数
        int addedInNow;//当日新增
        int dau;//DAU
        int totalUsers;//总付费用户
        int nowUsers;//当日新增付费用户
        int loginUsers;//当日登录付费
        int nowPayUsers;//当日付费用户
        double nowPayNum;//当日付费量
        int transactionNum;//当日交易次数
        long diamondSurplus;//付费用户钻石余量
        long diamondIncrement;//付费用户钻石增加
        long diamondPay;//付费用户钻石花费
        int pve;//付费用户PVE总次数
        int loginNum;//付费用户登录总次数
        long CombatPowerIncrement;//付费用户总战力上升
        long CombatPowerConsumption;//付费用户总战力消耗
        int deadSoldierNum123;//付费用户死兵_123
        int deadSoldierNum456;//付费用户死兵_456
        int deadSoldierNum789;//付费用户死兵_789
        int deadSoldierNum1011;//付费用户死兵_1011
        int woundedSoldierNum123;//付费用户伤兵_123
        int woundedSoldierNum456;//付费用户伤兵_456
        int woundedSoldierNum789;//付费用户伤兵_789
        int woundedSoldierNum1011;//付费用户伤兵_1011
        //视图
        public Map toMap(){
            Map map=new HashMap();
            map.put("开服日期", this.openDate);
            map.put("server_id", this.serverId);
            map.put("标识", this.serverType);
            map.put("开服天数", this.openDays);
            map.put("当日新增", this.addedInNow);
            map.put("DAU", this.dau);
            map.put("总付费用户", this.totalUsers);
            map.put("当日新增付费用户", this.nowUsers);
            map.put("当日登陆付费", this.loginUsers);
            map.put("当日付费用户", this.nowPayUsers);
            map.put("当日付费量", this.nowPayNum);
            map.put("当日交易次数", this.transactionNum);
            map.put("付费用户钻石余量", this.diamondSurplus);
            map.put("付费用户钻石增加", this.diamondIncrement);
            map.put("付费用户钻石花费", this.diamondPay);
            map.put("付费用户PVE总次数", this.pve);
            map.put("付费用户登录总次数", this.loginNum);
            map.put("付费用户总战力上升", this.CombatPowerIncrement);
            map.put("付费用户总战力消耗", this.CombatPowerConsumption);
            map.put("付费用户死兵_123", this.deadSoldierNum123);
            map.put("付费用户死兵_456", deadSoldierNum456);
            map.put("付费用户死兵_789", deadSoldierNum789);
            map.put("付费用户死兵_1011", deadSoldierNum1011);
            map.put("付费用户伤兵_123", woundedSoldierNum123);
            map.put("付费用户伤兵_456", woundedSoldierNum456);
            map.put("付费用户伤兵_789", woundedSoldierNum789);
            map.put("付费用户伤兵_1011", woundedSoldierNum1011);
            return map;
        }
    }
    
    public void setReportJdbcTemplate(JdbcTemplate reportJdbcTemplate) {
        this.reportJdbcTemplate = reportJdbcTemplate;
    }
}
