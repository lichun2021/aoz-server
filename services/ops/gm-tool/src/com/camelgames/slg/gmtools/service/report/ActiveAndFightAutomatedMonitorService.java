package com.camelgames.slg.gmtools.service.report;

import java.lang.reflect.Field;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TimeZone;

import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.tools.TextTemplateWrapper;

public class ActiveAndFightAutomatedMonitorService {
    public static ActiveAndFightAutomatedMonitorService instance;
    private static TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
    static SimpleDateFormat yyyyMMdd=new SimpleDateFormat("yyyyMMdd");
    
    private JdbcTemplate reportJdbcTemplate;
    static{
        yyyyMMdd.setTimeZone(TimeZone.getTimeZone("GMT+8"));
        templateWrapper.setTemplateDiretoryPath("WEB-INF/template");
        templateWrapper.init();
    }
    
    public ActiveAndFightAutomatedMonitorService(){
        if(instance==null){instance=this;}
    }
    
    public void sendResult(final String start,final String end){
        new Thread(new Runnable(){
            @Override
            public void run() {
                List<Map> list=null;
                try {
                    list=getResult(start,end);
                } catch (Exception e) {
                    e.printStackTrace();
                }
                Map dataMap=new HashMap();
                dataMap.put("dataList", list);
                String html=templateWrapper.transform("", dataMap);
                try {
                    new Thread(ReportDataBase.getInstance(21, html, yyyyMMdd.parse(end).getTime(), reportJdbcTemplate)).start();
                } catch (ParseException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }
    
    public List<Map> getResult(String start,String end) throws Exception{
        if(!isVaild(start)||!isVaild(end)){throw new Exception("日期格式不正确");}
        List<Map> result=new ArrayList<Map>();
        List<BaseInfo> baseInfoList=new ArrayList<BaseInfo>();
        List<ServerType> serverTypeList = DataHandle.getServerTypeList();
        List<ActiveMonitor> activeMonitor = DataHandle.getActiveMonitorList(start, end);
        List<WoundedSoldier> woundedSoldier = DataHandle.getWoundedSoldierList(start, end);
        for (ActiveMonitor activeMonitor2 : activeMonitor) {
            if(activeMonitor2.openDay>10000){continue;}
            BaseInfo baseInfo=new BaseInfo();
            baseInfo.extractActiveMonitor(activeMonitor2);
            baseInfoList.add(baseInfo);
        }
        for (BaseInfo baseInfo : baseInfoList) {
            if(baseInfo.serverId==-1||baseInfo.serverId==0){continue;}
            for (ServerType serverType : serverTypeList) {
                if(baseInfo.serverId==serverType.serverId){
                    baseInfo.extractServerType(serverType);
                }
            }
            for (WoundedSoldier woundedSoldier2 : woundedSoldier) {
                if(baseInfo.serverId==woundedSoldier2.serverId){
                    baseInfo.extractWoundedSoldier(woundedSoldier2);
                }
            }
        }
        
        for (BaseInfo baseInfo : baseInfoList) {
            result.add(baseInfo.toMap());
        }
        
        Collections.sort(result, new Comparator<Map>() {
            @Override
            public int compare(Map o1, Map o2) {
                if(o1.get("serverId")==null||o1.get("serverId").toString().length()<1||o2.get("serverId")==null||o2.get("serverId").toString().length()<1){return 0;}
                int serverId1=Integer.valueOf(o1.get("serverId").toString());
                int serverId2=Integer.valueOf(o2.get("serverId").toString());
                if(serverId1>serverId1){
                    return 1;
                }else if(serverId1<serverId2){
                    return -1;
                }
                return 0;
            }
        });
        return result;
    }
    public boolean isVaild(String date){
        SimpleDateFormat format=new SimpleDateFormat("yyyyMMdd");
        try {
            format.parse(date);
        } catch (Exception e) {
            return false;
        }
        return true;
    }
    
    static class DataHandle{
        //616       开服类型
        public static List<ServerType> getServerTypeList() throws Exception{
            Map conditions=new HashMap();
            Map map = CustomQueryService.instance.query(616, null, conditions, false);
            return Wrap.wrapServerTypes(Wrap.wrap(map));
        }
        //1336      活跃监控
        public static List<ActiveMonitor> getActiveMonitorList(String start,String end) throws Exception{
            Map conditions=new HashMap();
            conditions.put(ActiveMonitor.beginFlag, start);
            conditions.put(ActiveMonitor.endFlag, end);
            com.camelgames.slg.gmtools.service.report.DAUOfdeviceStatisticsService.DataHandle dataHandle=DAUOfdeviceStatisticsService.instance.new DataHandle();
            Map map = CustomQueryService.instance.query(1336, dataHandle.getAllGameServerIdsByComma(), conditions, false);
            return Wrap.wrapActiveMonitors(Wrap.wrap(map));
        }
        //1203      士兵伤亡
        public static List<WoundedSoldier> getWoundedSoldierList(String start,String end) throws Exception{
            Map conditions=new HashMap();
            conditions.put(WoundedSoldier.beginFlag, start);
            conditions.put(WoundedSoldier.endFlag, end);
            com.camelgames.slg.gmtools.service.report.DAUOfdeviceStatisticsService.DataHandle dataHandle=DAUOfdeviceStatisticsService.instance.new DataHandle();
            Map map = CustomQueryService.instance.query(1203, dataHandle.getAllGameServerIdsByComma(), conditions, false);
            return Wrap.wrapWoundedSoldiers(Wrap.wrap(map));
        }
    }
    
    static class Wrap{
        public static List<ServerType> wrapServerTypes(List<Map> list){
            return wrapT(list,new ServerType());
        }
        public static List<ActiveMonitor> wrapActiveMonitors(List<Map> list){
            return wrapT(list,new ActiveMonitor());
        }
        public static List<WoundedSoldier> wrapWoundedSoldiers(List<Map> list){
            return wrapT(list,new WoundedSoldier());
        }
        public static <T>List<T> wrapT(List<Map> list,T t){
            List<T> result=new ArrayList<T>();
            Bean bean=(Bean)t;
            for (Map map : list) {
                Bean obj=(Bean)bean.newInstance();
                obj.toSelf(map);
                result.add((T)obj);
            }
            return result;
        }
        public static List<Map> wrap(Map map){
            return GiftReportService.Wrap.wrap(map);
        }
    }
    interface Bean{
        public void toSelf(Map map);
        public Object newInstance();
    }
    static class ServerType implements Bean{
        int serverId;
        String serverType;
        @Override
        public void toSelf(Map map){
            if(map.get("server_id")!=null&&map.get("server_id").toString().trim().length()>0){
                this.serverId=Integer.valueOf(map.get("server_id").toString().trim());
            }else{
                this.serverId=-1;
            }
            this.serverType=map.get("server_type").toString().trim();
        }
        @Override
        public Object newInstance() {
            return new ServerType();
        }
    }
    static class ActiveMonitor implements Bean{
        static String beginFlag="@@date1";
        static String endFlag="@@date2";
        int serverId;//server_id
        String serverOpenTime;//server_open_time
        int openDay;//open_day
        String date;//date
        int dau;//DAU,
        int deviceDau;//device_dau,
        int payUid;//pay_uid,
        double pay;//pay,
        int login_1_5;//login_1_5,
        int login_6_15;//login_6_15,
        int login_16_30;//login_16_30,
        int login_31;//login_31,
        int pve_10;//pve_10,
        int pve_11_25;//pve_11_25,
        int pve_26_40;//pve_26_40,
        int pve_41;//pve_41,
        int ruins2;//2ruins,
        int rebel2;//2rebel,
        int challenge;//challenge,
        int gather_f;//gather_f, 
        int gather_w;//gather_w, 
        int gather_s;//gather_s,
        int gather_i;//gather_i, 
        int gather_g;//gather_g,
        long alliancePower1;//联盟1战力
        String allianceLanguage1;//联盟1语言
        long alliancePower2;//联盟2战力
        String allianceLanguage2;//联盟2语言
        long alliancePower3;//联盟3战力
        String allianceLanguage3;//联盟3语言
        @Override
        public void toSelf(Map map){
            this.serverId=Integer.valueOf(map.get("server_id").toString());
            this.serverOpenTime=map.get("server_open_time").toString();
            if(map.get("open_day")!=null&&map.get("open_day").toString().trim().length()>0){
                this.openDay=Integer.valueOf(map.get("open_day").toString().trim());
            }
            this.date=map.get("date").toString();
            if(map.get("DAU")!=null&&map.get("DAU").toString().trim().length()>0){
                this.dau=Integer.valueOf(map.get("DAU").toString().trim());
            }
            if(map.get("device_dau")!=null&&map.get("device_dau").toString().trim().length()>0){
                this.deviceDau=Integer.valueOf(map.get("device_dau").toString().trim());
            }
            if(map.get("pay_uid")!=null&&map.get("pay_uid").toString().trim().length()>0){
                this.payUid=Integer.valueOf(map.get("pay_uid").toString().trim());
            }
            if(map.get("pay")!=null&&map.get("pay").toString().trim().length()>0){
                this.pay=Double.valueOf(map.get("pay").toString().trim());
            }
            if(map.get("login_1_5")!=null&&map.get("login_1_5").toString().trim().length()>0){
                this.login_1_5=Integer.valueOf(map.get("login_1_5").toString().trim());
            }
            if(map.get("login_6_15")!=null&&map.get("login_6_15").toString().trim().length()>0){
                this.login_6_15=Integer.valueOf(map.get("login_6_15").toString().trim());
            }
            if(map.get("login_16_30")!=null&&map.get("login_16_30").toString().trim().length()>0){
                this.login_16_30=Integer.valueOf(map.get("login_16_30").toString().trim());
            }
            if(map.get("login_31")!=null&&map.get("login_31").toString().trim().length()>0){
                this.login_31=Integer.valueOf(map.get("login_31").toString().trim());
            }
            if(map.get("pve_10")!=null&&map.get("pve_10").toString().trim().length()>0){
                this.pve_10=Integer.valueOf(map.get("pve_10").toString().trim());
            }
            if(map.get("pve_11_25")!=null&&map.get("pve_11_25").toString().trim().length()>0){
                this.pve_11_25=Integer.valueOf(map.get("pve_11_25").toString().trim());
            }
            if(map.get("pve_26_40")!=null&&map.get("pve_26_40").toString().trim().length()>0){
                this.pve_26_40=Integer.valueOf(map.get("pve_26_40").toString().trim());
            }
            if(map.get("pve_41")!=null&&map.get("pve_41").toString().trim().length()>0){
                this.pve_41=Integer.valueOf(map.get("pve_41").toString().trim());
            }
            if(map.get("2ruins")!=null&&map.get("2ruins").toString().trim().length()>0){
                this.ruins2=Integer.valueOf(map.get("2ruins").toString().trim());
            }
            if(map.get("2rebel")!=null&&map.get("2rebel").toString().trim().length()>0){
                this.rebel2=Integer.valueOf(map.get("2rebel").toString().trim());
            }
            if(map.get("challenge")!=null&&map.get("challenge").toString().trim().length()>0){
                this.challenge=Integer.valueOf(map.get("challenge").toString().trim());
            }
            if(map.get("gather_f")!=null&&map.get("gather_f").toString().trim().length()>0){
                this.gather_f=Integer.valueOf(map.get("gather_f").toString().trim());
            }
            if(map.get("gather_w")!=null&&map.get("gather_w").toString().trim().length()>0){
                this.gather_w=Integer.valueOf(map.get("gather_w").toString().trim());
            }
            if(map.get("gather_s")!=null&&map.get("gather_s").toString().trim().length()>0){
                this.gather_s=Integer.valueOf(map.get("gather_s").toString().trim());
            }
            if(map.get("gather_i")!=null&&map.get("gather_i").toString().trim().length()>0){
                this.gather_i=Integer.valueOf(map.get("gather_i").toString().trim());
            }
            if(map.get("gather_g")!=null&&map.get("gather_g").toString().trim().length()>0){
                this.gather_g=Integer.valueOf(map.get("gather_g").toString().trim());
            }
            if(map.get("联盟1战力")!=null&&map.get("联盟1战力").toString().trim().length()>0){
                this.alliancePower1=Long.valueOf(map.get("联盟1战力").toString().trim());
            }
            if(map.get("联盟1语言")!=null){
                this.allianceLanguage1=map.get("联盟1语言").toString();
            }
            if(map.get("联盟2战力")!=null&&map.get("联盟2战力").toString().trim().length()>0){
                this.alliancePower2=Long.valueOf(map.get("联盟2战力").toString().trim());
            }
            if(map.get("联盟2语言")!=null){
                this.allianceLanguage2=map.get("联盟2语言").toString();
            }
            if(map.get("联盟3战力")!=null&&map.get("联盟3战力").toString().trim().length()>0){
                this.alliancePower3=Long.valueOf(map.get("联盟3战力").toString().trim());
            }
            if(map.get("联盟3语言")!=null){
                this.allianceLanguage3=map.get("联盟3语言").toString();
            }
        }

        @Override
        public Object newInstance() {
            return new ActiveMonitor();
        }
    }
    static class WoundedSoldier implements Bean{
        static String beginFlag="@@start";
        static String endFlag="@@end";
        int serverId;//server_id
        String date;//date_id
        long totalPowerLose;//total_powerLose
        long totalRaisePower;//total_raisePower
        int dead123;//dead_123
        int dead456;//dead_456
        int dead789;//dead_789
        int dead1011;//dead_1011
        int wound123;//wound_123
        int wound456;//wound_456
        int wound789;//wound_789
        int wound1011;//wound_1011
        @Override
        public void toSelf(Map map) {
            if(map.get("server_id")!=null&&map.get("server_id").toString().trim().length()>0){
                this.serverId=Integer.valueOf(map.get("server_id").toString().trim());
            }else{
                this.serverId=-1;
            }
            this.date=String.valueOf(map.get("date_id"));
            if(map.get("total_powerLose")!=null&&map.get("total_powerLose").toString().trim().length()>0){
                this.totalPowerLose=Long.valueOf(map.get("total_powerLose").toString().trim());
            }
            if(map.get("total_raisePower")!=null&&map.get("total_raisePower").toString().trim().length()>0){
                this.totalRaisePower=Long.valueOf(map.get("total_raisePower").toString().trim());
            }
            if(map.get("dead_123")!=null&&map.get("dead_123").toString().trim().length()>0){
                this.dead123=Integer.valueOf(map.get("dead_123").toString().trim());
            }
            if(map.get("dead_456")!=null&&map.get("dead_456").toString().trim().length()>0){
                this.dead456=Integer.valueOf(map.get("dead_456").toString().trim());
            }
            if(map.get("dead_789")!=null&&map.get("dead_789").toString().trim().length()>0){
                this.dead789=Integer.valueOf(map.get("dead_789").toString().trim());
            }
            if(map.get("dead_1011")!=null&&map.get("dead_1011").toString().trim().length()>0){
                this.dead1011=Integer.valueOf(map.get("dead_1011").toString().trim());
            }
            if(map.get("wound_123")!=null&&map.get("wound_123").toString().trim().length()>0){
                this.wound123=Integer.valueOf(map.get("wound_123").toString().trim());
            }
            if(map.get("wound_456")!=null&&map.get("wound_456").toString().trim().length()>0){
                this.wound456=Integer.valueOf(map.get("wound_456").toString().trim());
            }
            if(map.get("wound_789")!=null&&map.get("wound_789").toString().trim().length()>0){
                this.wound789=Integer.valueOf(map.get("wound_789").toString().trim());
            }
            if(map.get("wound_1011")!=null&&map.get("wound_1011").toString().trim().length()>0){
                this.wound1011=Integer.valueOf(map.get("wound_1011").toString().trim());
            }
        }
        @Override
        public Object newInstance() {
            return new WoundedSoldier();
        }
    }
    
    static class BaseInfo{
        int serverId;
        String serverType;
        String serverOpenTime;
        int openDays;
        int dau;//DAU
        int payUser;//付费用户
        double pay;//付费量
        int login_1_5;
        int login_6_15;
        int login_16_30;
        int login_31;
        String pve;//pve活跃度
        int ruins2;
        String ruinActivity;//遗迹活跃度
        int rebel2;
        String rebelActivity;//叛军活跃度
        int king;//王者挑战
        int gather_f;
        int gather_w;
        int gather_s;
        int gather_i;
        int gather_g;
        long total_powerLose;
        long total_raisePower;
        int dead_123;
        int dead_456;
        int dead_789;
        int dead_1011;
        int wound_123;
        int wound_456;
        int wound_789;
        int wound_1011;
        int pve_10;
        int pve_11_25;
        int pve_26_40;
        int pve_41;
        long alliancePower1;
        String allianceLanguage1;
        long alliancePower2;
        String allianceLanguage2;
        long alliancePower3;
        String allianceLanguage3;
        public void extractServerType(ServerType serverType){
            this.serverType=serverType.serverType;
        }
        public void extractActiveMonitor(ActiveMonitor activeMonitor){
            this.serverId=activeMonitor.serverId;
            this.serverOpenTime=activeMonitor.serverOpenTime;
            this.openDays=activeMonitor.openDay;
            this.dau=activeMonitor.dau;
            this.payUser=activeMonitor.payUid;
            this.pay=activeMonitor.pay;
            this.login_1_5=activeMonitor.login_1_5;
            this.login_6_15=activeMonitor.login_6_15;
            this.login_16_30=activeMonitor.login_16_30;
            this.login_31=activeMonitor.login_31;
            this.pve=String.valueOf(100*(activeMonitor.pve_10+activeMonitor.pve_11_25+activeMonitor.pve_26_40)/(activeMonitor.dau+0.0))+"%";
            this.ruins2=activeMonitor.ruins2;
            this.ruinActivity=String.valueOf(100*activeMonitor.ruins2/(activeMonitor.dau+0.0))+"%";
            this.rebel2=activeMonitor.rebel2;
            this.rebelActivity=String.valueOf(100*activeMonitor.rebel2/(activeMonitor.dau+0.0))+"%";
            this.king=activeMonitor.challenge;
            this.gather_f=activeMonitor.gather_f;
            this.gather_w=activeMonitor.gather_w;
            this.gather_s=activeMonitor.gather_s;
            this.gather_i=activeMonitor.gather_i;
            this.gather_g=activeMonitor.gather_g;
            this.pve_10=activeMonitor.pve_10;
            this.pve_11_25=activeMonitor.pve_11_25;
            this.pve_26_40=activeMonitor.pve_26_40;
            this.pve_41=activeMonitor.pve_41;
            this.alliancePower1=activeMonitor.alliancePower1;
            this.allianceLanguage1=activeMonitor.allianceLanguage1;
            this.alliancePower2=activeMonitor.alliancePower2;
            this.allianceLanguage2=activeMonitor.allianceLanguage2;
            this.alliancePower3=activeMonitor.alliancePower3;
            this.allianceLanguage3=activeMonitor.allianceLanguage3;
        }
        public void extractWoundedSoldier(WoundedSoldier woundedSoldier){
            this.total_powerLose=woundedSoldier.totalPowerLose;
            this.total_raisePower=woundedSoldier.totalRaisePower;
            this.dead_123=woundedSoldier.dead123;
            this.dead_456=woundedSoldier.dead456;
            this.dead_789=woundedSoldier.dead789;
            this.dead_1011=woundedSoldier.dead1011;
            this.wound_123=woundedSoldier.wound123;
            this.wound_456=woundedSoldier.wound456;
            this.wound_789=woundedSoldier.wound789;
            this.wound_1011=woundedSoldier.wound1011;
        }
        //视图
        public Map toMap() throws IllegalArgumentException, IllegalAccessException{
            Map map=new HashMap();
            Field[] fields = this.getClass().getDeclaredFields();
            for (Field field : fields) {
                String key=field.getName();
                Object value = field.get(this);
                map.put(key, value);
            }
            return map;
        }
    }
    public void setReportJdbcTemplate(JdbcTemplate reportJdbcTemplate) {
        this.reportJdbcTemplate = reportJdbcTemplate;
    }

    public static void main(String[] args) throws IllegalArgumentException, IllegalAccessException {
        BaseInfo baseInfo=new BaseInfo();
        System.out.println(baseInfo.toMap());
    }
}
