 package com.camelgames.slg.gmtools.bean;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;

import com.camelgames.slg.gmtools.log.LoggerService;
import com.google.common.collect.Lists;
import com.simba.athena.shaded.apache.http.cookie.SM;


 public class SameIpContainsUserBean {
     
     private static SameIpContainsUserBean intanceBean;
     public static boolean clearFlag = true;
     public static List<SameIpContainsUserBean> cacheData = Lists.newArrayList();
     public static SameIpContainsUserBean getInstacne() {
         intanceBean = new SameIpContainsUserBean();
         return intanceBean;
     }
     private String serverId;
     private String allianceId;
     private int count;
     
     public long time;
    public String getServerId() {
        return serverId;
    }
    public void setServerId(String serverId) {
        this.serverId = serverId;
    }
    public String getAllianceId() {
        return allianceId;
    }
    public void setAllianceId(String allianceId) {
        this.allianceId = allianceId;
    }
    public int getCount() {
        return count;
    }
    public void setCount(int count) {
        this.count = count;
    }
    public List<SameIpContainsUserBean> sameIpContainsUserBeans(List<Map> data){
        if(clearFlag){
            clearCache();
            clearFlag = false;
        }
        List<SameIpContainsUserBean> result = new ArrayList<SameIpContainsUserBean>();
        for(Map map :data){
            SameIpContainsUserBean sameIpContainsUserBean = new SameIpContainsUserBean();
            sameIpContainsUserBean.setServerId((String)map.get("server_id"));
            sameIpContainsUserBean.setAllianceId((String)map.get("联盟id"));
            sameIpContainsUserBean.setCount(Integer.valueOf((String)map.get("账号数")));
            result.add(sameIpContainsUserBean);
        }
        return result;
    }
    public String allianceIds( List<SameIpContainsUserBean> sameIpContainsUserBeans) {
       
        StringBuilder stringBuilder = new StringBuilder();
        for(SameIpContainsUserBean sameIpContainsUserBean : sameIpContainsUserBeans){
            if(!cacheData.contains(sameIpContainsUserBean)){
                cacheData.add(sameIpContainsUserBean);
                stringBuilder.append(sameIpContainsUserBean.getAllianceId() + ",");
            }else {
                LoggerService.debug("{},之前已经存在,现在存在的数量{}",sameIpContainsUserBean.toString(),cacheData.size());
            }
           
        }
        return  stringBuilder.toString().indexOf(",",stringBuilder.toString().length()-1) == -1 ? 
                stringBuilder.toString()   :
                    stringBuilder.toString().substring(0, stringBuilder.toString().length()-1); 
    }
    public void clearCache(){
        new Timer("clear SameIp dataCache").schedule(new TimerTask() {
            @Override
            public void run() {
                clearFlag = false;
                LoggerService.debug("即将清理相同ip不同账号数据缓存,清理的数据{}",cacheData.size());
                cacheData.clear();
            }
        }, 1000 * 60 * 60, 1000 * 60 * 60);
    }
    @Override
    public String toString() {
        return "SameIpContainsUserBean [serverId=" + serverId + ", allianceId=" + allianceId + ", count=" + count + "]";
    }
    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + ((allianceId == null) ? 0 : allianceId.hashCode());
        result = prime * result + count;
        result = prime * result + ((serverId == null) ? 0 : serverId.hashCode());
        return result;
    }
    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        SameIpContainsUserBean other = (SameIpContainsUserBean) obj;
        if (allianceId == null) {
            if (other.allianceId != null)
                return false;
        } else if (!allianceId.equals(other.allianceId))
            return false;
        if (count != other.count)
            return false;
        if (serverId == null) {
            if (other.serverId != null)
                return false;
        } else if (!serverId.equals(other.serverId))
            return false;
        return true;
    }
    
    

}
