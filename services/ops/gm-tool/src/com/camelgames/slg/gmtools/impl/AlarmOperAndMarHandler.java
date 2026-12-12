package com.camelgames.slg.gmtools.impl;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.ActivityService;
import com.camelgames.slg.gmtools.thread.BusinessAlarmDataEvent;

@RPCAnnotation
public class AlarmOperAndMarHandler {

    //AOZ
    public Map<Integer, String> nameAlarmTranMap = new HashMap<Integer, String>();
    
    //添加告警参数
    @RPCMethodAnnotation(name = "add_AlarmParamas", params = "planNumber;type;platform", auth = true)
    public boolean addActivityWeight(String planNumber,int type,String platform) {
        boolean result = ActivityService.instance.insertAlarmParams(planNumber, type,platform);
        return result;
    }
    @RPCMethodAnnotation(name = "update_AlarmParamas", params = "planNumber;platform?;type;id", auth = true)
    //修改告警参数
    public boolean updateActivityWeight(String planNumber,String platform,String type,int id) {
        LoggerService.debug("planNumber:" + planNumber);
        LoggerService.debug("platfrom:" + platform);
        LoggerService.debug("type:" + type);
        LoggerService.debug("id:" + id);
        int tyid = 0;
        for(Entry<Integer, String> entry : nameAlarmTranMap.entrySet()){
            String value = entry.getValue();
            if(value.equals(type)){
                tyid = entry.getKey();
            }
        }
        
        boolean result = ActivityService.instance.updateAlarmParams(planNumber, platform,tyid,id);
        return result;
    }
    //显示告警参数
    @RPCMethodAnnotation(name = "getAll_AlarmParamas", auth = false)
    public Map getAllActivityWeight() {
        
      
        nameAlarmTranMap.put(1, "开服活动告警");
        nameAlarmTranMap.put(2, "五级率告警");
        nameAlarmTranMap.put(3, "激活率告警");
        nameAlarmTranMap.put(4, "用户突变告警");
        nameAlarmTranMap.put(5, "付费突变告警");
        List<Map> result = ActivityService.instance.getAlarmParams(1);
        Map ret = new HashMap();
        for(Map<String,Object> map : result){
            for(Entry<String,Object> entry : map.entrySet()){
                String key  = entry.getKey();
                if(key.equals("timel")){
                    long tempUnix = (Long) entry.getValue();
                    Date date = new Date(tempUnix);
                    map.put(key,  new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(date));
                }else if(key.equals("type")){
                    map.put(key,  nameAlarmTranMap.get(entry.getValue()));
                }else if(key.equals("platform")){
                    if(entry.getValue() == null || entry.getValue() == "" ||entry.getValue() == " "){
                        map.put(key, "notNeedPlatform");
                    }
                }
            }
        }
        Collections.sort(result, new Comparator<Map>() {
            @Override
            public int compare(Map w1, Map w2) {
                return new Integer((Integer) w1.get("id")).compareTo(new Integer((Integer) w2.get("id")));
            }
        });
        ret.put("result", result);
        return ret;
    }
    
    //删除告警参数
    @RPCMethodAnnotation(name = "remove_AlarmParamas", params = "id", auth = false)
    public Map deleteActivityWeight(int type_id) {
        boolean result = ActivityService.instance.deleteAlarmParams(1,type_id);
        Map ret = new HashMap();
        ret.put("result", result);
        return ret;
    }
    /**
     * 关键活动告警
     * @return
     * @throws Exception 
     */
    @RPCMethodAnnotation(name = "alrarmActivity", params = "activityId?" ,auth = false)
    public Map alrarmActivity(String activityId) throws Exception{
      
        Map<String,Object> result  = new LinkedHashMap<String,Object>();
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");  
        List<Integer> serverOnAct = new ArrayList<Integer>();
        List<Integer> deficiencyAct = new ArrayList<Integer>();
        String startTime = "";
        boolean succ = false;
        int serverNewId = 0;
        if(activityId == null){
            
        }else{
            serverNewId = Integer.valueOf(activityId);
        }
        List<GameServer> gameServers= CustomQueryGroupManager.instance.getDefaultWorkingGroup().getGameServers();
        Collections.sort(gameServers,new Comparator<GameServer>() {
            @Override
            public int compare(GameServer o1, GameServer o2) {
                //升序
                return Integer.valueOf(o1.getGameServerId()).compareTo(Integer.valueOf(o2.getGameServerId()));
            }
        });
        for(int i = gameServers.size() -1;i>=0;i--){
            int serverId = gameServers.get(i).getGameServerId();
            String zoneId = String.valueOf(gameServers.get(i).getZoneId());
            if(zoneId.trim().equals("1")  ){
                if(serverNewId==0){
                    serverNewId = serverId;
                }
                break;
            } 
        }
        String activilyAlarmString = ActivityService.instance.queryActivityIdAlarm(1);
        List<Map> activilyOnServerAlarm = ActivityService.instance.queryActivityOnNewServer(serverNewId,activilyAlarmString);
        for(Map map:activilyOnServerAlarm){
            int id  = (Integer) map.get("id");
            serverOnAct.add(id);
          
        }
        for(int i = 0;i < activilyAlarmString.split(",").length;i++){
            int activedPlan = Integer.valueOf(activilyAlarmString.split(",")[i]);
            if(!serverOnAct.contains(activedPlan) ){
                deficiencyAct.add(activedPlan);
            }
        }
        if(deficiencyAct.size() == 0){
            succ = true;
        }else {
            succ = false;
        }
        result.put("serverId", serverNewId);
        result.put("deficiencyAct", deficiencyAct);
        result.put("succ", succ);
        result.put("planActOnServerId", activilyAlarmString);
        result.put("realActOnServerId", serverOnAct);
        result.put("startTime", startTime);
        return result;
        
    }
    /**
     * 关键商务指标告警---五级率告警
     * @param activityId
     * @return
     * @throws Exception
     */
    @RPCMethodAnnotation(name = "alrarmLevel5UniqueUser", params = "platform;type?" ,auth = false)
    public Map alrarmLevel5UniqueUserAnroid(String platform,String type) throws Exception{
       /* String needParams = ActivityService.instance.queryActivityIdAlarm(2);
        Map queryLoginUser = ActivityService.instance.alrarmLevel5UniqueUser(platform,type);
        String resuslt = (String)queryLoginUser.get("result") ;
        String refenernParm =needParams.substring(0, needParams.indexOf("%"));
        if((Double.valueOf(resuslt)) * 100  >= Double.valueOf(refenernParm)){
            queryLoginUser.put("succ", true);
            queryLoginUser.put("alarmCritical", needParams);
        }else{
            queryLoginUser.put("succ", false);
            queryLoginUser.put("alarmCritical", needParams);
        }
        if(type.equals("all")){
            queryLoginUser.put("media_source", "all");
        }else{
            queryLoginUser.put("media_source", "organic");
        }*/
        if("android".equals(platform) && "organic".equals(type)){
            return  BusinessAlarmDataEvent.alrarmLevel5UniqueUserAndroidOrganic ;
        }else if("ios".equals(platform) && "organic".equals(type)){
            return  BusinessAlarmDataEvent.alrarmLevel5UniqueUseriosOrganic;
        }else if("android".equals(platform) && "all".equals(type)){
            return  BusinessAlarmDataEvent.alrarmLevel5UniqueUserAndroidAll ;
        }else if("ios".equals(platform) && "all".equals(type)){
            return  BusinessAlarmDataEvent.alrarmLevel5UniqueUseriosAll ;
        }
        return null;
       
       
        
       
        
        
    }
    
    /**
     * 关键商务指标告警---激活率水平告警
     * @param activityId
     * @return
     * @throws Exception
     */
    @RPCMethodAnnotation(name = "alrarmLoginUser" ,auth = false)
    public Map alrarmLoginUser( ) throws Exception{
        Map queryLoginUser = ActivityService.instance.queryLoginUser();
        return queryLoginUser;
    }
    
    /**
     * 关键商务指标告警---激活率水平告警
     * @param activityId
     * @return
     * @throws Exception
     */
    @RPCMethodAnnotation(name = "alrarmLoginUserAn" ,auth = false)
    public Map alrarmLoginUserAn( ) throws Exception{
        String needParams = ActivityService.instance.queryActivityIdAlarm(3);
        Map queryLoginUser = ActivityService.instance.queryLoginUser();
        String resuslt = ((String) queryLoginUser.get("result")).substring(0,((String) queryLoginUser.get("result")).indexOf("%"));
        String refenernParm =needParams.substring(0, needParams.indexOf("%"));
        if((Double.valueOf(resuslt))   >= Double.valueOf(refenernParm)){
            queryLoginUser.put("succ", true);
            queryLoginUser.put("alarmCritical", needParams);
        }else{
            queryLoginUser.put("succ", false);
            queryLoginUser.put("alarmCritical", needParams);
        }
        return queryLoginUser;
    }
    /**
     * 关键商务指标告警---新增突变告警
     * @param activityId
     * @return
     * @throws Exception
     */
    @RPCMethodAnnotation(name = "addUserSuddenAlarm" ,auth = false)
    public Map addUserSuddenAlarm( ) throws Exception{
        
       /* String needParams = ActivityService.instance.queryActivityIdAlarm(4);
        String[] params =  needParams.split(",");
        Map queryLoginUser = ActivityService.instance.addUserSuddenAlarmService(Integer.valueOf(params[0]));
        String resuslt = ((String) queryLoginUser.get("result")).substring(0,((String) queryLoginUser.get("result")).indexOf("%"));
        String refenernParm = params[1].substring(0, params[1].indexOf("%"));
        if(Double.valueOf(resuslt) >= Double.valueOf(refenernParm)){
            queryLoginUser.put("succ", true);
        }else{
            queryLoginUser.put("succ", false);
        }
        queryLoginUser.put("intervalTime", params[0]);
        queryLoginUser.put("alarmCritical", params[1]);
        return queryLoginUser;*/
        if(BusinessAlarmDataEvent.addUserSuddenAlarm.size() !=0){
            return BusinessAlarmDataEvent.addUserSuddenAlarm;
        }
        return (Map) new HashMap().put("result", "数据正在跑");
    }
    

    /**
     * 关键商务指标告警---付费突变告警
     * @param activityId
     * @return
     * @throws Exception
     */
    @RPCMethodAnnotation(name = "addPaySuddenAlarm" ,params="type",auth = false)
    public Map addPaySuddenAlarm(String type) throws Exception{
        String needParams = ActivityService.instance.queryActivityIdAlarm(5,type);
        Map queryLoginUser = ActivityService.instance.addpaySuddenAlarmGoogelService(type);
        String resuslt = ((String) queryLoginUser.get("result")).substring(0,((String) queryLoginUser.get("result")).indexOf("%"));
        double  firstaddPay = (Double) queryLoginUser.get("firstaddPay");
        double  secondaddUser = (Double) queryLoginUser.get("secondaddPay") ;
        double   divisor= (Double.valueOf(
                                needParams.substring(0,needParams.indexOf("%")))
                               ) /100;
                               
         double resultPay = secondaddUser * divisor;
        if(firstaddPay > resultPay){
            queryLoginUser.put("succ", true);
        }else{
            queryLoginUser.put("succ", false);
        }
        queryLoginUser.put("type", type);
        queryLoginUser.put("alarmCritical", needParams);
        queryLoginUser.put("avaentPre", resultPay);
        return queryLoginUser;
    }
    
    /**
     * 新服资源告警
     */
    @RPCMethodAnnotation(name = "newServerBundle" ,auth = false)
    public Map addPaySuddenAlarm() throws Exception{
        List<Map> serverBundle = ActivityService.instance.getNewServerBundlet();
        HashMap resut  = new HashMap();
        int idNew = (Integer) serverBundle.get(0).get("host_id");
        int bundleNew = (Integer) serverBundle.get(0).get("bundle_group");
        int subIdNew = (Integer) serverBundle.get(1).get("host_id");
        int subBundleNew = (Integer) serverBundle.get(1).get("bundle_group");
        if(bundleNew != subBundleNew){
            resut.put("succ", false);
        }else{
            resut.put("succ", true);
        }
        resut.put("serverNew:"+idNew, "bundleGroup:"+bundleNew);
        resut.put("serverSubNew:"+subIdNew, "bundleGroup:" + subBundleNew);
        return resut;
    }
}
