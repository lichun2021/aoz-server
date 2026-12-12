package com.camelgames.slg.gmtools.service.report;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.tools.FileUtils;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.TextTemplateWrapper;
import com.simba.athena.shaded.apache.commons.codec.binary.StringUtils;
import commontools.UcloudMailSender;

public class BussinessReportService {
    private static String[][] media_source = new String[][] { { "FaceBook", "Facebook Ads" } };
    private static String dateFormat = "yyyy-MM-dd";
    private static String ios_platform = "ios";
    private static String android_platform = "android";
    @SuppressWarnings("deprecation")
    public String report1(String dateParam) throws Exception {
        String dateStr = null;
        if (dateParam != null) {
            new SimpleDateFormat(dateFormat).parse(dateParam);
            dateStr = dateParam;
        }else{
            Date dateTime = new Date();
            dateTime.setTime(System.currentTimeMillis() - (3600 * 24 * 1000));
            if (dateTime.getTimezoneOffset() == 0 && dateTime.getHours() < 16) {
                dateTime.setTime(System.currentTimeMillis());
            }    
            dateStr = new SimpleDateFormat(dateFormat).format(dateTime);            
        }
        Map data = getReportData(dateStr,"Facebook Ads");
        FileUtils.writeAllText("logs/test.txt", JsonUtils.toString(data));
        TextTemplateWrapper templateWrapper = new TextTemplateWrapper();
        templateWrapper.setTemplateDiretoryPath("WEB-INF/template");
        templateWrapper.init();
        String html = templateWrapper.transform("bus_fb_stat.html", data);
        if (html == null) {
            throw new Exception("report stat bus_fb_stat error,trans html is null");
        }
        sendReportMail(html);
        return html;
    }
/*
 * country varchar(200) 
cost double 
time int(50) 
installs int(10)   //Facebook Ads
rate
 * */
    public List<Map> getBusinessData(String dateStr,String mediaSourceName, String platform) throws Exception {
        String sql =null;
        Object[] params = null;
        if(StringUtils.equals(ios_platform, platform) || StringUtils.equals(android_platform, platform) ){
          //  sql = "select date,mediaSource, platform,agency, country,sum(impressions) as impressions,sum(clicks) as clicks, sum(cost) as amount,sum(installs) as installs,sum(rate) as rate from `business-report`.bus_data_Int where mediaSource=? and date=? and platform=? group by date,mediaSource,platform,agency,country ;";
           // params = new Object[]{mediaSourceName,dateStr, platform};
            sql ="select mediaSource,agency,platform,country,sum(impressions) as impressions,sum(clicks) as clicks, sum(cost) as amount,sum(installs) as installs  from"
            +"(select date,'"+mediaSourceName+"' as mediaSource, substring_index(campaign_name, '_', 1) as agency, '"+platform+"' as platform, country, impressions,clicks, cost, installs from fb_country_report where  date=? and lower(campaign_name) like '%"+platform+"%') a group by date,mediaSource,agency,country ;";
            params = new Object[]{dateStr};  
            
        }else{
//            sql = "select date,mediaSource,agency, '"+platform+"' as platform, country,sum(impressions) as impressions,sum(clicks) as clicks, sum(cost) as amount,sum(installs) as installs,sum(rate) as rate from `business-report`.bus_data_Int where mediaSource=? and date=? group by date,mediaSource,agency,country ;";
//            params = new Object[]{mediaSourceName,dateStr};
            sql ="select mediaSource,agency,platform,country,sum(impressions) as impressions,sum(clicks) as clicks, sum(cost) as amount,sum(installs) as installs  from"
                +"(select date,'"+mediaSourceName+"' as mediaSource, substring_index(campaign_name, '_', 1) as agency, '"+platform+"' as platform, country, impressions,clicks, cost, installs from fb_country_report where  date=? ) a group by date,mediaSource,agency,country ;";
                params = new Object[]{dateStr};  
        }
        JdbcTemplate template = CustomQueryGroupManager.instance.getActivityDbTemplate();
        return (List<Map>) template.query(sql, params, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                List<Map> infos = new ArrayList<Map>();
                while (rs.next()) {
                    Map info = new HashMap();
                    info.put("date", rs.getString("date"));
                    info.put("platform", rs.getString("platform"));
                    info.put("media_source", rs.getString("mediaSource"));
                    info.put("agency", rs.getString("agency"));
                    info.put("country", rs.getString("country"));
                    info.put("impressions", rs.getInt("impressions"));
                    info.put("clicks", rs.getInt("clicks"));
                    info.put("amount",rs.getFloat("amount"));
                    info.put("installs",rs.getInt("installs"));
                 //   info.put("rate",rs.getFloat("rate"));
                    infos.add(info);
                }
                return infos;
            }
        });
    }
    
    public List<Map> getAppsflyerData(String dateStr,String mediaSourceName, String platform) throws Exception{
        String sql =null;
        Object[] params = null;
        if(StringUtils.equals(ios_platform, platform) || StringUtils.equals(android_platform, platform) ){
            sql = "SELECT  date, platform, media_source, agency, country,"
                +"SUM(CASE WHEN event_name = 'install' THEN 1  ELSE 0  END) AS install,"
                +"SUM(CASE WHEN event_name = 'Pay' THEN CAST(event_value AS DECIMAL (10 , 2 )) ELSE 0 END) AS amount,"
                +"SUM(CASE WHEN event_name = 'Level' AND event_value = '5' THEN 1 ELSE 0 END) AS lv5,"
                +"count(DISTINCT CASE  WHEN event_name='Pay' THEN appsflyer_device_id ELSE null end) AS pay_user " 
                +"FROM `appsflyer`.appsflyer_business_report_raw where media_source = 'Facebook Ads' AND date = ? AND SUBSTRING_INDEX(install_time, ' ', 1) = date AND SUBSTRING_INDEX(event_time, ' ', 1) = date AND platform=? GROUP BY date , platform , media_source , agency, country;";
            params = new Object[]{mediaSourceName,dateStr, platform};  
            
        }else{
            sql = "SELECT  date, '"+platform+"' as platform, media_source, agency, country,"
                +"SUM(CASE WHEN event_name = 'install' THEN 1  ELSE 0  END) AS install,"
                +"SUM(CASE WHEN event_name = 'Pay' THEN CAST(event_value AS DECIMAL (10 , 2 )) ELSE 0 END) AS amount,"
                +"SUM(CASE WHEN event_name = 'Level' AND event_value = '5' THEN 1 ELSE 0 END) AS lv5,"
                +"count(DISTINCT CASE  WHEN event_name='Pay' THEN appsflyer_device_id ELSE null end) AS pay_user " 
                +"FROM `appsflyer`.appsflyer_business_report_raw where media_source = ? AND date = ? AND SUBSTRING_INDEX(install_time, ' ', 1) = date AND SUBSTRING_INDEX(event_time, ' ', 1) = date GROUP BY date , media_source , agency, country;";
            params = new Object[]{mediaSourceName,dateStr};
            
        }        
         JdbcTemplate template = CustomQueryGroupManager.instance.getSsoDbTemplate();
         return (List<Map>) template.query(sql, new Object[] {mediaSourceName,params}, new ResultSetExtractor() {
             @Override
             public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                 List<Map> infos = new ArrayList<Map>();
                 while (rs.next()) {
                     Map info = new HashMap();
                     info.put("date", rs.getString("date"));
                     info.put("platform", rs.getString("platform"));
                     info.put("media_source", rs.getString("media_source"));
                     info.put("agency", rs.getString("agency"));
                     info.put("country", rs.getString("country"));
                     info.put("installs",rs.getInt("install"));
                     info.put("amount",rs.getInt("amount"));
                     info.put("lv5",rs.getFloat("lv5"));
                     info.put("pay_user",rs.getFloat("pay_user"));
                     infos.add(info);
                 }
                 return infos;
             }
         }); 
    }
    
    public List<Map> mergeData(List<Map> businessData,List<Map> afData){
        List<Map> mergeData = new ArrayList<Map>();
        LinkedHashMap<String,Map> appsDataMap = new LinkedHashMap<String,Map>();
        for(Map map:afData){
            String key = (String)map.get("media_source")+"_"+((String)map.get("agency"))+"_"+(String)map.get("country");
            appsDataMap.put(key, map);
         }
        for(Map busmap :businessData){
            Map map = new HashMap();
            map.putAll(busmap);
            map.put("fb_cpi", ((Integer)map.get("installs"))==0?0:new BigDecimal((Float)map.get("amount")).divide(new BigDecimal((Integer)map.get("installs")),2, BigDecimal.ROUND_HALF_EVEN).floatValue());
            map.put("ctr", ((Integer)map.get("impressions"))==0?0:new BigDecimal((Float)map.get("clicks")).multiply(new BigDecimal(100)).divide(new BigDecimal((Integer)map.get("impressions")),2, BigDecimal.ROUND_HALF_EVEN).floatValue());
            map.put("cvr", ((Integer)map.get("clicks"))==0?0:new BigDecimal((Float)map.get("installs")).multiply(new BigDecimal(100)).divide(new BigDecimal((Integer)map.get("clicks")),2, BigDecimal.ROUND_HALF_EVEN).floatValue());
            String key = (String)map.get("media_source")+"_"+((String)map.get("agency"))+"_"+(String)map.get("country");
            if(appsDataMap.containsKey(key)){
                Map appsMap = (Map)appsDataMap.get(key);
                map.put("af_install", appsMap.get("installs"));
                map.put("af_amount", appsMap.get("amount"));
                map.put("af_lv5", appsMap.get("lv5"));
                map.put("af_pay_user", appsMap.get("pay_user"));

                float afcpi = ((Integer)appsMap.get("install"))==0?0f:new BigDecimal((Float)map.get("cost")).divide(new BigDecimal((Integer)appsMap.get("installs")),2, BigDecimal.ROUND_HALF_EVEN).floatValue();
                float afltv = ((Integer)appsMap.get("install"))==0?0f:new BigDecimal((Float)appsMap.get("amount")).divide(new BigDecimal((Integer)appsMap.get("installs")),2, BigDecimal.ROUND_HALF_EVEN).floatValue();
                map.put("af_cpi", afcpi);
               
                map.put("af_ltv", afltv);
                map.put("af_lv5_per", ((Integer)appsMap.get("installs"))==0?0f:new BigDecimal((Float)appsMap.get("lv5")).multiply(new BigDecimal(100)).divide(new BigDecimal((Integer)appsMap.get("installs")),2, BigDecimal.ROUND_HALF_EVEN).floatValue());
                map.put("af_roi", afltv==0?0f:new BigDecimal(afltv).multiply(new BigDecimal(100)).divide(new BigDecimal(afcpi),2, BigDecimal.ROUND_HALF_EVEN).floatValue());
                map.put("af_pay_per", ((Integer)appsMap.get("installs"))==0?0f:new BigDecimal((Float)appsMap.get("pay_user")).multiply(new BigDecimal(100)).divide(new BigDecimal((Integer)appsMap.get("installs")),2, BigDecimal.ROUND_HALF_EVEN).floatValue());
                appsDataMap.remove(key);
            }else{
                map.put("af_install", 0);
                map.put("af_amount", 0.0);
                map.put("af_lv5", 0);
                map.put("af_pay_user", 0);

                map.put("af_cpi", 0);
               
                map.put("af_ltv", 0);
                map.put("af_lv5_per", 0.0);
                map.put("af_roi", 0.0);
                map.put("af_pay_per", 0.0);
               
            }
           mergeData.add(map);
        }
        
        for(Map appsMap:appsDataMap.values()){
            Map map = new HashMap();
            map.put("date", appsMap.get("date"));
            map.put("platform", appsMap.get("platform"));
            map.put("media_source", appsMap.get("mediaSource"));
            map.put("agency", appsMap.get("agency"));
            map.put("country", appsMap.get("country"));
            map.put("cost",0f);
            map.put("installs",0);
         //   map.put("rate",0);
            map.put("fb_cpi", 0f);
            map.put("ctr", 0f);
            map.put("cvr", 0f);
            //af数据
            map.put("af_install", appsMap.get("installs"));
            map.put("af_amount", appsMap.get("amount"));
            map.put("af_lv5", appsMap.get("lv5"));
            map.put("af_pay_user", appsMap.get("pay_user"));

            float afcpi = ((Integer)appsMap.get("install"))==0?0f:new BigDecimal((Float)map.get("cost")).divide(new BigDecimal((Integer)appsMap.get("installs")),2, BigDecimal.ROUND_HALF_EVEN).floatValue();
            float afltv = ((Integer)appsMap.get("install"))==0?0f:new BigDecimal((Float)appsMap.get("amount")).divide(new BigDecimal((Integer)appsMap.get("installs")),2, BigDecimal.ROUND_HALF_EVEN).floatValue();
            map.put("af_cpi", afcpi);
           
            map.put("af_ltv", afltv);
            map.put("af_pay_per", ((Integer)appsMap.get("installs"))==0?0f:new BigDecimal((Float)appsMap.get("lv5")).multiply(new BigDecimal(100)).divide(new BigDecimal((Integer)appsMap.get("installs")),2, BigDecimal.ROUND_HALF_EVEN).floatValue());
            map.put("af_roi", afltv==0?0f:new BigDecimal(afltv).multiply(new BigDecimal(100)).divide(new BigDecimal(afcpi),2, BigDecimal.ROUND_HALF_EVEN).floatValue());
            map.put("af_pay_per", ((Integer)appsMap.get("installs"))==0?0f:new BigDecimal((Float)appsMap.get("pay_user")).multiply(new BigDecimal(100)).divide(new BigDecimal((Integer)appsMap.get("installs")),2, BigDecimal.ROUND_HALF_EVEN).floatValue());
            mergeData.add(map);
        }
        return mergeData;
    }
    
    public Map getReportData(String dateStr,String media_source) throws Exception{
          List<Map> totals= mergeData(getBusinessData(dateStr,media_source, "汇总"),getAppsflyerData(dateStr,media_source, "汇总"));
          List<Map> androids= mergeData(getBusinessData(dateStr,media_source, android_platform),getAppsflyerData(dateStr,media_source, android_platform));
          List<Map> ios= mergeData(getBusinessData(dateStr,media_source, ios_platform),getAppsflyerData(dateStr,media_source, ios_platform));
        Map result = new HashMap();
        result.put("total", totals);
        result.put("android", androids);
        result.put("ios", ios);
        return result;
    }
    
   
    public String sendReportMail(String html) throws Exception {
        List<String> recipients=new ArrayList<String>(Arrays.asList(new String[]{"liuhaiming@camel4u.com"}));//收件人
        List<String> cc=new ArrayList<String>(Arrays.asList(new String[]{}));//抄送人
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd EEEE", Locale.CHINESE);
        String week = sdf.format(new Date(System.currentTimeMillis() - 3600 * 24 * 1000));
        String title = "海外市场日报：" + week ;

        LoggerService.debug(" send report title"+ "        "+html);
        
        UcloudMailSender.getInstance().send(recipients,cc,title,html);
        return html;
    }
  
    
}
