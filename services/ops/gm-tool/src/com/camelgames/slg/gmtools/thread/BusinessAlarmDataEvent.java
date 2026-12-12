package com.camelgames.slg.gmtools.thread;
import java.util.HashMap;
import java.util.Map;

import com.camelgames.slg.gmtools.log.LoggerService;

import com.camelgames.slg.gmtools.service.ActivityService;

public class BusinessAlarmDataEvent extends TransactionScheduleEvent{
    public static Map addUserSuddenAlarm = new HashMap();
    
    public static Map alrarmLevel5UniqueUserAndroidOrganic = new HashMap();
    
    public static Map alrarmLevel5UniqueUseriosOrganic= new HashMap();
    
    public static Map alrarmLevel5UniqueUserAndroidAll = new HashMap();
    
    public static Map alrarmLevel5UniqueUseriosAll = new HashMap();
    public BusinessAlarmDataEvent(){
        
    }
    
    
    
    @Override
    public Object exec() {
        try{
            System.out.println("开始+++++++++++++++++++++++++++++++");
            LoggerService.debug("start addUserSudden...... Time:");
            addUserSuddenAlarm();
            LoggerService.debug("end  addUserSudden...... Time :" + addUserSuddenAlarm.toString());
            
            LoggerService.debug("addUserSuddenAlarm :" +addUserSuddenAlarm.toString());
            
            LoggerService.debug("start aoz五级率安卓买量...... Time:");
            alrarmLevel5UniqueUserAndroidOrganic = alrarmLevel5UniqueUserAnroid("android","organic");
            LoggerService.debug("end  aoz五级率安卓买量...... Time:" + alrarmLevel5UniqueUserAndroidOrganic.toString() );
            
            LoggerService.debug("start aoz五级率ios买量...... Time:");
            alrarmLevel5UniqueUseriosOrganic = alrarmLevel5UniqueUserAnroid("ios","organic");
            LoggerService.debug("end  aoz五级率ios买量...... Time:" +
                    alrarmLevel5UniqueUseriosOrganic.toString());
            
            LoggerService.debug("start aoz五级率安卓全部...... Time:");
            alrarmLevel5UniqueUserAndroidAll = alrarmLevel5UniqueUserAnroid("android","all");
            LoggerService.debug("end  aoz五级率安卓全部...... Time:" + alrarmLevel5UniqueUserAndroidAll.toString());
            
            LoggerService.debug("start aoz五级率ios全部...... Time:");
            alrarmLevel5UniqueUseriosAll = alrarmLevel5UniqueUserAnroid("ios","all");
            LoggerService.debug("end  aoz五级率ios全部...... Time:"+
                    alrarmLevel5UniqueUseriosAll.toString());
            
            System.out.println("结束+++++++++++++++++++++++++++++++");
            
        }catch (Exception e) {
            
        }
       
        return null;
    }

    
    
    
    /**
     * 关键商务指标告警---新增突变告警
     * @param activityId
     * @return
     * @throws Exception
     */
    public Map addUserSuddenAlarm( ) throws Exception{
        String needParams = ActivityService.instance.queryActivityIdAlarm(4);
        String[] params =  needParams.split(",");
        addUserSuddenAlarm = ActivityService.instance.addUserSuddenAlarmService(Integer.valueOf(params[0]));
        String resuslt = ((String) addUserSuddenAlarm.get("result")).substring(0,((String) addUserSuddenAlarm.get("result")).indexOf("%"));
        String refenernParm = params[1].substring(0, params[1].indexOf("%"));
        if(Double.valueOf(resuslt) >= Double.valueOf(refenernParm)){
            addUserSuddenAlarm.put("succ", true);
        }else{
            addUserSuddenAlarm.put("succ", false);
        }
        addUserSuddenAlarm.put("intervalTime", params[0]);
        addUserSuddenAlarm.put("alarmCritical", params[1]);
        return addUserSuddenAlarm;
    }
    
    
    public Map alrarmLevel5UniqueUserAnroid(String platform,String type) throws Exception{
        LoggerService.debug("start query 五级率:" + platform + "," + type);
        String needParams = ActivityService.instance.queryActivityIdAlarm(2);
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
        }
        return queryLoginUser;
    }
    
}
