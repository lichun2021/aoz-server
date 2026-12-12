package com.camelgames.slg.gmtools.impl;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.swing.plaf.basic.BasicScrollPaneUI.HSBChangeListener;

import net.sf.json.JSONArray;

import org.apache.commons.io.filefilter.FalseFileFilter;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.Enums.BanEnum;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.impl.opmonitor.OperationMontorHandler;
import com.camelgames.slg.gmtools.impl.opmonitor.PageBuilder;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.slg.gmtools.service.GameUserService;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.TextTemplateWrapper;

@RPCAnnotation
public class MarketDayReportHandler {
    @RPCMethodAnnotation(name="getdataMarket",params="startTime;endTime",auth =  true)
    public List<Map<String, Object>> getdataMarket(String stratTime,String endTime) throws Exception{
        int id = 1280;
        final List<Map<String, Object>>result=new ArrayList<Map<String, Object>>();
        Map conditions = new ConcurrentHashMap();
        conditions.put("@@start_time;", stratTime);
        conditions.put("@@end_time;", endTime);
        Map map = new HashMap<String, Object>();
        Map reMap = CustomQueryService.instance.query(id, null, conditions,false);
        List list = (List) reMap.get("data");
        List listKey = (List) reMap.get("column");
        for(int i = 0; i < list.size(); i ++){
            Map hashMap = new HashMap<String, Object>();;
            List listIn = (List) list.get(i);
            for(int j = 0; j<listIn.size(); j++){
                hashMap.put(listKey.get(j), listIn.get(j));
              
            }
            result.add(hashMap);
        }
        System.out.println(result.toString());
        return result;
    }

    @RPCMethodAnnotation(name="getdataMarket1",params="platform;install_date_utc8;media_source",auth =  false,returnRaw = true)
    public List<Map<String, Object>> getdataMarket1(String platform,String install_date_utc8,String media_source ) throws Exception{
        int id = 1281;
        final List<Map<String, Object>>result=new ArrayList<Map<String, Object>>();
        Map conditions = new ConcurrentHashMap();
        conditions.put("@@platform;", platform);
        conditions.put("@@media_source; ", media_source);
        conditions.put("@@install_date_utc8;", install_date_utc8);
        Map map = new HashMap<String, Object>();
        Map reMap = CustomQueryService.instance.query(id, null, conditions,false);
        List list = (List) reMap.get("data");
        List listKey = (List) reMap.get("column");
        for(int i = 0; i < list.size(); i ++){
            Map hashMap = new HashMap<String, Object>();;
            List listIn = (List) list.get(i);
            for(int j = 0; j<listIn.size(); j++){
                hashMap.put(listKey.get(j), listIn.get(j));
            }
            result.add(hashMap);
        }
        System.out.println(result.toString());
        return result;
    }
    @RPCMethodAnnotation(name="getdataMarket2",params="platform;install_date_utc8;media_source",auth = false,returnRawContentType = "text/html",returnRaw = true)
    public String getdataMarket2(String platform,String install_date_utc8,String media_source) throws Exception{
        int id = 1281;
        Map conditions = new HashMap(); 
        conditions.put("@@platform;", platform);
        conditions.put("@@media_source; ", media_source);
        conditions.put("@@install_date_utc8;", install_date_utc8);
        Map reMap = CustomQueryService.instance.query(id, null, conditions,false);
        return PageBuilder.newInstance("reportMark2" + ".html").set("data",reMap).set("params", conditions).build();
    }
    @RPCMethodAnnotation(name="getdataMarket3",params="platform;media_source;install_date_utc8;agency",auth =  false,returnRawContentType = "text/html",returnRaw = true)
    public String getdataMarket3(String platform,String media_source,String install_date_utc8,String agency ) throws Exception{
        int id = 1282;
        Map conditions = new HashMap(); 
        conditions.put("@@platform;", platform);
        conditions.put("@@media_source;", media_source);
        conditions.put("@@install_date_utc8;", install_date_utc8);
        conditions.put("@@agency;", agency);
        Map reMap = CustomQueryService.instance.query(id, null, conditions,false);
        return PageBuilder.newInstance("reportMark3" + ".html").set("data",reMap).set("params", conditions).build();
    }
    
    @RPCMethodAnnotation(name="getdataMarket4",params="platform;media_source;install_date_utc8;agency;country_code",auth =  false,returnRawContentType = "text/html",returnRaw = true)
    public String getdataMarket4(String platform,String media_source,String install_date_utc8t,String aency,String country_code  ) throws Exception{
        int id = 1283;
        Map conditions = new HashMap(); 
        conditions.put("@@platform;", platform);
        conditions.put("@@media_source;", media_source);
        conditions.put("@@install_date_utc8;", install_date_utc8t);
        conditions.put("@@agency;", aency);
        conditions.put("@@country_code;", country_code);
        Map reMap = CustomQueryService.instance.query(id, null, conditions,false);
        return PageBuilder.newInstance("reportMark4" + ".html").set("data",reMap).set("params", conditions).build();
    }
    @RPCMethodAnnotation(name="getdataMarket5",params="platform;media_source;install_date_utc8;agency;country_code;campaign_name",auth =  false,returnRawContentType = "text/html",returnRaw = true)
    public String getdataMarket5(String platform,String media_source,String install_date_utc8t,String aency,String country_code,String campaign_name ) throws Exception{
        int id = 1284;
        Map conditions = new HashMap(); 
        conditions.put("@@platform;", platform);
        conditions.put("@@media_source;", media_source);
        conditions.put("@@install_date_utc8;", install_date_utc8t);
        conditions.put("@@agency;", aency);
        conditions.put("@@country_code;", country_code);
        conditions.put("@@campaign_name;", campaign_name);
        Map reMap = CustomQueryService.instance.query(id, null, conditions,false);
        return PageBuilder.newInstance("reportMark5" + ".html").set("data",reMap).set("params", conditions).build();
    }
    @RPCMethodAnnotation(name="getdataMarket6",params="install_date_utc8;agency;country_code;campaign_name;fb_adgroup_name",auth =  false,returnRawContentType = "text/html",returnRaw = true)
    public String getdataMarket6(String install_date_utc8,String agency,String country_code,String campaign_name, String fb_adgroup_name ) throws Exception{
        int id = 1285;
        Map conditions = new HashMap(); 
        conditions.put("@@install_date_utc8;", install_date_utc8);
        conditions.put("@@agency;" , agency);
        conditions.put("@@country_code;", country_code);
        conditions.put("@@campaign_name;", campaign_name);
        conditions.put("@@fb_adgroup_name;", fb_adgroup_name);
        Map reMap = CustomQueryService.instance.query(id, null, conditions,false);
        return PageBuilder.newInstance("reportMark6" + ".html").set("data",reMap).set("params", conditions).build();
    }
    //代充监控页面1
    @RPCMethodAnnotation(name="getdataProxyPay",auth =  true)
    public List<Map<String, Object>> getdataProxyPay() throws Exception{
        int id = 1333;
        final List<Map<String, Object>>result=new ArrayList<Map<String, Object>>();
        Map conditions = new HashMap(); 
        Map map = new HashMap<String, Object>();
        Map reMap = CustomQueryService.instance.query(id, null, conditions,false);
        List list = (List) reMap.get("data");
        List listKey = (List) reMap.get("column");
        for(int i = 0; i < list.size(); i ++){
            Map hashMap = new HashMap<String, Object>();;
            List listIn = (List) list.get(i);
            for(int j = 0; j<listIn.size(); j++){
                hashMap.put(listKey.get(j), listIn.get(j));
              
            }
            result.add(hashMap);
        }
       // System.out.println(result.toString());
        return result;
    }
    //代充监控页面2
    @RPCMethodAnnotation(name="getdataProxyPayTail",params="usrid;middtime;server",auth =  true)
    public JSONArray getdataProxyPayTail(String usrid,String middtime,String server) throws Exception{
        int id = 1334;
        final List<Map<String, Object>>result=new ArrayList<Map<String, Object>>();
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("yyMMdd");
        calendar.setTime(sdf.parse(middtime));
        calendar.add(Calendar.DAY_OF_MONTH, -1);
        Date startTimeDate = calendar.getTime();
        String startTime = sdf.format(startTimeDate);
        calendar.add(Calendar.DAY_OF_MONTH, +2);
        Date endTimeDate = calendar.getTime();
        String endTime = sdf.format(endTimeDate);
        Map conditions = new HashMap(); 
        conditions.put("@@log_start;", startTime);
        conditions.put("@@log_end;", endTime);
        conditions.put("@uid", usrid);
        Map map = new HashMap<String, Object>();
        Map reMap = CustomQueryService.instance.query(id, server, conditions,false);
        List list = (List) reMap.get("data");
        List listKey = (List) reMap.get("column");
        for(int i = 0; i < list.size(); i ++){
            Map hashMap = new HashMap<String, Object>();;
            List listIn = (List) list.get(i);
            for(int j = 0; j<listIn.size(); j++){
                hashMap.put(listKey.get(j), listIn.get(j));
            }
            result.add(hashMap);
        }
        System.out.println(result.toString());
        JSONArray json = JSONArray.fromObject(result);  
        return json;
    } 
   //代充监控页面 解除黑名单
    @RPCMethodAnnotation(name = "unban_userProxyPay", params = "group_id;ban_user_type;par_name;par_value;reason;server_id", auth = true)
    public void globalUnbanUser(int groupId, int type, String parName, String parValue, String reason, int serverId ) throws Exception {
        GameUserService.instance.unBanUser(groupId, type, parName, parValue, serverId, reason);
    }
}
