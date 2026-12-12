package com.camelgames.slg.gmtools.bean;

import java.io.UnsupportedEncodingException;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.tools.ant.taskdefs.Get;

import com.amazonaws.services.identitymanagement.model.User;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Table;

import commontools.ReportCommon;

public class OperateRepeatChatLogBean {
    private String md5;
    private String defText;
    private List<Long> userId;
    private String dateId;
    private String text;
    private int serverId;
    private int count1;
    private int uidCount;
    private List<Map> allianceInfo;
    private String memberRank;
    private static OperateRepeatChatLogBean intanceBean;
    public static OperateRepeatChatLogBean getInstacne() {
        intanceBean = new OperateRepeatChatLogBean();
        return intanceBean;
       
    }
    
    public String getMemberRank() {
        return memberRank;
    }

    public void setMemberRank(String memberRank) {
        this.memberRank = memberRank;
    }

    public String getMd5() {
        return md5;
    }
    public void setMd5(String md5) {
        this.md5 = md5;
    }
    public String getDefText() {
        return defText;
    }
    public void setDefText(String defText) {
        this.defText = defText;
    }
    public List<Long> getUserId() {
        return userId;
    }
    public void setUserId(List<Long> userId) {
        this.userId = userId;
    }
    public String getDateId() {
        return dateId;
    }
    public void setDateId(String dateId) {
        this.dateId = dateId;
    }
    public String getText() {
        return text;
    }
    public void setText(String text) {
        this.text = text;
    }
    public int getServerId() {
        return serverId;
    }
    public void setServerId(int serverId) {
        this.serverId = serverId;
    }
    public int getCount1() {
        return count1;
    }
    public void setCount1(int count1) {
        this.count1 = count1;
    }
    public int getUidCount() {
        return uidCount;
    }
    public void setUidCount(int uidCount) {
        this.uidCount = uidCount;
    }
    
   
    public List<Map> getAllianceInfo() {
        return allianceInfo;
    }
    public void setAllianceInfo(List<Map> allianceInfo) {
        this.allianceInfo = allianceInfo;
    }
    public static OperateRepeatChatLogBean getIntanceBean() {
        return intanceBean;
    }
    public static void setIntanceBean(OperateRepeatChatLogBean intanceBean) {
        OperateRepeatChatLogBean.intanceBean = intanceBean;
    }
    public List<OperateRepeatChatLogBean> operateRepeatChatLogBeans (List<Map> maps) throws UnsupportedEncodingException{
        List<OperateRepeatChatLogBean> result = new ArrayList<OperateRepeatChatLogBean>();
        for(Map map : maps){
            if(URLDecoder.decode((String)map.get("def_text"),"utf8").length() >= 10){
                OperateRepeatChatLogBean operateRepeatChatLogBean = new OperateRepeatChatLogBean();
                operateRepeatChatLogBean.setCount1(Integer.valueOf((String) map.get("count1")));
                operateRepeatChatLogBean.setDateId( (String) map.get("date1"));
                operateRepeatChatLogBean.setDefText((String) map.get("def_text"));
                operateRepeatChatLogBean.setMd5((String) map.get("md5"));
                operateRepeatChatLogBean.setUidCount(Integer.valueOf((String) map.get("uid_count")));
                operateRepeatChatLogBean.setText(URLDecoder.decode((String)map.get("def_text"),"utf8"));
                operateRepeatChatLogBean.setServerId(Integer.valueOf((String) map.get("server_id")));
              
                result.add(operateRepeatChatLogBean);
            }else{
                continue;
            }
            
        }
        return result;
    }
    /**
     * 得到md5 相应得user_id
     * */
    public void getUserId(List<OperateRepeatChatLogBean> ops) throws Exception{ 
        for(OperateRepeatChatLogBean op : ops){
            List<Long> userIdList = new ArrayList<Long>();
            List<Map> allicane = Lists.newArrayList();
            Map contion = new HashMap();
            contion.put("@@dateid", op.getDateId().replace("-", ""));
            contion.put("@@md5", op.getMd5());
            String serverId = String.valueOf(op.getServerId());
            Map map = CustomQueryService.instance.query(10651,serverId,contion,false);
            List<Map> listMap = (List<Map>) ReportCommon.getMapformat(map);
            for(Map map2 : listMap){
                long userId = Long.valueOf( ((String)map2.get("user_id")));
                Map conditionAlliance = (Map) Maps.newHashMap();
                conditionAlliance.put("@@uid", (String)map2.get("user_id"));
                Map mapAlliance = CustomQueryService.instance.query(10652,serverId,conditionAlliance,false);
                List<List> valueList = (List<List>) mapAlliance.get("data");
                if(valueList.size() == 0){            
                    Map mapSize = Maps.newHashMap();
                    mapSize.put("@n", ((String)map2.get("user_id")));
                    Map userInfo = CustomQueryService.instance.query(671,"",mapSize,false);
                    List<List> userValue = (List<List>) userInfo.get("data");
                    String serverIdNew = (String) userValue.get(0).get(0);
                    Map mapAllianceNew = CustomQueryService.instance.query(10652,serverIdNew,conditionAlliance,false);
                    Map resultAllice = getAllianceInfoByUid(mapAllianceNew);
                    LoggerService.debug("md5空:{},Allice is {}",op.getMd5(),resultAllice);
                    allicane.add(resultAllice);
                    userIdList.add(userId);
                }else{
                    Map resultAllice = getAllianceInfoByUid(mapAlliance);
                    LoggerService.debug("md5:{},Allice is {}",op.getMd5(),resultAllice);
                    allicane.add(resultAllice);
                    userIdList.add(userId);
                }
               
            }
            op.setUserId(userIdList);
            op.setAllianceInfo(allicane);
        }  
     
        
    }
    
    public Map getAllianceInfoByUid(Map mapAlliance){
        Map map = Maps.newHashMap();
        List keyList = (List) mapAlliance.get("column");
        List<List> valueList = (List<List>) mapAlliance.get("data");
        List value = valueList.get(0);
        for(int i = 0; i < keyList.size(); i ++){
            map.put(keyList.get(i), value.get(i));
        }
        return map;
    }
} 
