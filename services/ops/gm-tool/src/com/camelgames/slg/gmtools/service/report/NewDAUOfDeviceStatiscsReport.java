package com.camelgames.slg.gmtools.service.report;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.TimeZone;
import org.apache.commons.lang.StringUtils;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.slg.gmtools.service.report.iface.MapDescComparator;
import commontools.DateUtil;
import commontools.FreeMarkerManager;

/**基础日报*/
public class NewDAUOfDeviceStatiscsReport extends ReportService{
    private static ReportService instance=new NewDAUOfDeviceStatiscsReport();
    private static final int increase_gs_by_package_body=10045;
    private static final int increase_sso_by_package_body=10046;
    private static final int trend_pay_by_channel=10047;
    private static final int active_by_login_channel=10048;
    private static final int active_by_register_channel=10052;
    private static final int dau_pay_by_login_channel=10049;
    private static final int snapshot_sso_device_login=10050;
    
    private NewDAUOfDeviceStatiscsReport(){}
    
    public static ReportService getInstance(){
        return instance;
    }
    
    public Map<String,Object> excuteOne(int queryId,List<Integer> serverIds,Map<String,Object> conditions,String channelText,String dateText,String computedText,String computedType,String pattern) throws Exception{
        List<Map<String, String>> data = CustomQueryService.instance.queryList(queryId, StringUtils.join(serverIds, ","), conditions);;
        
        //根据register_channel、day_time分组对id_cnt求和
        Map<String,Map<String,String>> channelDateMap=new HashMap<String,Map<String,String>>();
        for(Map<String, String> map:data){
            String key=map.get(channelText)+map.get(dateText);
            if(!channelDateMap.containsKey(key)){
                channelDateMap.put(key, map);
                continue;
            }
            Map<String,String> item=channelDateMap.get(key);
            String value;
            if("int".equals(computedType)){
                value=Integer.toString(Integer.valueOf(item.get(computedText)).intValue()+Integer.valueOf(map.get(computedText)).intValue());
            }else if("double".equals(computedType)){
                value=Double.toString(Double.valueOf(item.get(computedText)).doubleValue()+Double.valueOf(map.get(computedText)).doubleValue());
            }else{
                throw new RuntimeException("未指定计算类型");
            }
            item.put(computedText,value);
        }
        data=new ArrayList<Map<String,String>>(channelDateMap.values());
        
        //统计最后生成的表格的列
        List<String> columns=new ArrayList<String>();
        for(Map<String,String> item:data){
            if(!columns.contains(item.get(channelText)))columns.add(item.get(channelText));
        }
        //根据day_time分组
        Map<String,List<Map<String,String>>> dateMap=new HashMap<String,List<Map<String,String>>>();
        for(Map<String,String> item:data){
            if(!dateMap.containsKey(item.get(dateText))){
                dateMap.put(item.get(dateText), new ArrayList<Map<String,String>>());
            }
            dateMap.get(item.get(dateText)).add(item);
        }
        
        //生产最后的数据
        data=new ArrayList<Map<String,String>>(); 
        for(Entry<String, List<Map<String, String>>> entry:dateMap.entrySet()){
            Map<String,String> row=new HashMap<String,String>();
            List<Map<String, String>> list = entry.getValue();
            for(Map<String,String> item:list){
                row.put("date", item.get(dateText));
                row.put(item.get(channelText), item.get(computedText));
            }
            data.add(row);
        }
        //按照日期降序排列
        Collections.sort(data, new MapDescComparator("date",DateUtil.getInstance().getFormat(pattern, TimeZone.getTimeZone("GMT")),1));
        
        Map<String,Object> dataMap=new LinkedHashMap<String,Object>();
        dataMap.put("head", columns);
        dataMap.put("data", data);
        return dataMap;
    }
    
    
    /**新增-GS库分包体新增*/
    public Map<String,Object> excuteGS() throws Exception{
        Map<String,Object> conditions=new HashMap<String,Object>();
        Date date = new Date();
        conditions.put("@@start", DateUtil.getInstance().format("yyMMdd", TimeZone.getTimeZone("GMT"), new Date(date.getTime()-30*24*3600*1000l)));
        conditions.put("@@end", DateUtil.getInstance().format("yyMMdd", TimeZone.getTimeZone("GMT"), date));
        return excuteOne(increase_gs_by_package_body,CustomQueryGroupManager.instance.getAllGameServerIdsNotContainZeroOrBackup(),conditions,"register_channel","day_time","id_cnt","int","yyyy-MM-dd");
    }
    /**新增-单点库分包体新增*/
    public Map<String,Object> excuteSSO() throws Exception{
        Map<String,Object> conditions=new HashMap<String,Object>();
        Date date = new Date();
        conditions.put("@@start", DateUtil.getInstance().format("yyMMdd", TimeZone.getTimeZone("GMT"), new Date(date.getTime()-30*24*3600*1000l)));
        conditions.put("@@end", DateUtil.getInstance().format("yyMMdd", TimeZone.getTimeZone("GMT"), date));
        return excuteOne(increase_sso_by_package_body,new ArrayList<Integer>(),conditions,"register_channel","day_time","id_cnt","int","yyyy-MM-dd");
    }
    
    /**付费走势-付费渠道-支付库*/
    public Map<String,Object> excutePay() throws Exception{
        Map<String,Object> conditions=new HashMap<String,Object>();
        Date date = new Date();
        conditions.put("@@start1", DateUtil.getInstance().format("yyMMdd", TimeZone.getTimeZone("GMT"), new Date(date.getTime()-30*24*3600*1000l)));
        conditions.put("@@end1", DateUtil.getInstance().format("yyMMdd", TimeZone.getTimeZone("GMT"), date));
        return excuteOne(trend_pay_by_channel,new ArrayList<Integer>(),conditions,"payment_channel","stat_date","pay","double","yyyy-MM-dd");
    }
    
    /**活跃-登录渠道-GS库*/
    public Map<String,Object> excuteLoginGS() throws Exception{
        Map<String,Object> conditions=new HashMap<String,Object>();
        Date date = new Date();
        conditions.put("@@start1", DateUtil.getInstance().format("yyyyMMdd", TimeZone.getTimeZone("GMT"), new Date(date.getTime()-30*24*3600*1000l)));
        conditions.put("@@end1", DateUtil.getInstance().format("yyyyMMdd", TimeZone.getTimeZone("GMT"), date));
        return excuteOne(active_by_login_channel,CustomQueryGroupManager.instance.getAllGameServerIdsNotContainZeroOrBackup(),conditions,"login_channel","login_date","login_cnt","int","yyyy-MM-dd");
    }
    
    /**活跃-注册渠道-GS库*/
    public Map<String,Object> excuteRegisterGS() throws Exception{
        Map<String,Object> conditions=new HashMap<String,Object>();
        Date date = new Date();
        conditions.put("@@start1", DateUtil.getInstance().format("yyyyMMdd", TimeZone.getTimeZone("GMT"), new Date(date.getTime()-30*24*3600*1000l)));
        conditions.put("@@end1", DateUtil.getInstance().format("yyyyMMdd", TimeZone.getTimeZone("GMT"), date));
        return excuteOne(active_by_register_channel,CustomQueryGroupManager.instance.getAllGameServerIdsNotContainZeroOrBackup(),conditions,"register_channel","login_date","login_cnt","int","yyyy/MM/dd");
    }
    
    /**付费DAU-登录渠道*/
    public Map<String,Object> excuteDauPay() throws Exception{
        Map<String,Object> conditions=new HashMap<String,Object>();
        Date date = new Date();
        conditions.put("@@start1", DateUtil.getInstance().format("yyyyMMdd", TimeZone.getTimeZone("GMT"), new Date(date.getTime()-30*24*3600*1000l)));
        conditions.put("@@end1", DateUtil.getInstance().format("yyyyMMdd", TimeZone.getTimeZone("GMT"), date));
        return excuteOne(dau_pay_by_login_channel,CustomQueryGroupManager.instance.getAllGameServerIdsNotContainZeroOrBackup(),conditions,"login_channel","DATE_FORMAT(paylogin.login_date, '%Y/%m/%d')","PAU","int","yyyy/MM/dd");
    }
    
    /**单点设备登录快照查询*/
    public Map<String,Object> excuteLoginSSO() throws Exception{
        return excuteOne(snapshot_sso_device_login,CustomQueryGroupManager.instance.getAllGameServerIdsNotContainZeroOrBackup(),new HashMap<String,Object>(),"camel_channel","login_date","sso_old_device_login","int","yyyy-MM-dd");
    }
    
    @Override
    protected String handleHtml(String resourceId) throws Exception {
        return FreeMarkerManager.getInstance().transform("report/dau_report_new.html", handle(null,false));
    }
    
    @Override
    protected Map<String, Object> handle(String projectId, boolean clearCache) throws Exception {
        this.dataMap=new HashMap<String,Object>();
        dataMap.put("GS", excuteGS());
        dataMap.put("SSO", excuteSSO());
        dataMap.put("Pay", excutePay());
        dataMap.put("LoginGS", excuteLoginGS());
        dataMap.put("RegisterGS", excuteRegisterGS());
        dataMap.put("DAUPayment", excuteDauPay());
        dataMap.put("LoginSSO", excuteLoginSSO());
        return dataMap;
    }
    
    @Override
    protected String getTitle() {
        return "【AGE of Z】基础监控——新增&活跃&付费";
    }
}
