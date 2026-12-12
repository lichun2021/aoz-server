package com.camelgames.slg.gmtools.bean.Activity;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import com.camelgames.slg.gmtools.log.LoggerService;
import org.dom4j.Document;

import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;

public class ActivityInfo {
    public int id;
    public int type;
    public String name;
    public long beginTime;
    public long endTime;
    public int status;
    public boolean visible;
    public int index;
    public long lastChangeTime;
    public long previewTime;
    public long endviewTime;
    public String fileName;
    public String randomFileName;
    public boolean notice;
    public boolean scrap;
    public boolean serverStatus;
    public boolean recommend;//是否推荐
    public long recommend_begin_time;
    public long recommend_end_time;
    public ActivityInfo(){
        
    }
    public void loadFromMap(Map activityMap) {
        id = (Integer) activityMap.get(GMToolServerProtocol.id);
        type = (Integer) activityMap.get(GMToolServerProtocol.type);
        name = (String) activityMap.get(GMToolServerProtocol.name);
        beginTime = ((Number) activityMap.get(GMToolServerProtocol.begin_time)).longValue();
        endTime = ((Number) activityMap.get(GMToolServerProtocol.end_time)).longValue();
        status = (Integer) activityMap.get(GMToolServerProtocol.status);
        visible = (Boolean) activityMap.get(GMToolServerProtocol.visible);
        index = Integer.parseInt((String) activityMap.get(GMToolServerProtocol.index));
        fileName = (String)activityMap.get(GMToolServerProtocol.file_name);
        randomFileName = (String) activityMap.get(GMToolServerProtocol.random_file_name);
      //  previewTime = ((Number) activityMap.get(GMToolServerProtocol.preview_time)).longValue();
        previewTime = preView(activityMap);
       // endviewTime = (Integer) activityMap.get(GMToolServerProtocol.endview_time);
        endviewTime = endView(activityMap);
        lastChangeTime = activityMap.get(GMToolServerProtocol.last_change_time)!=null?((Number) activityMap.get(GMToolServerProtocol.last_change_time)).longValue():0;
        notice = (Boolean) activityMap.get("notice");
        scrap =activityMap.containsKey("scrap")?(Boolean)activityMap.get("scrap"):false;
        serverStatus = activityMap.containsKey("server_status")?(Boolean)activityMap.get("server_status"):false;
        recommend =activityMap.containsKey("recommend")?(Boolean)activityMap.get("recommend"):false;
        recommend_begin_time = activityMap.containsKey("recommend_begin_time")?((Number) activityMap.get("recommend_begin_time")).longValue():0;
        recommend_end_time = activityMap.containsKey("recommend_end_time")?((Number) activityMap.get("recommend_end_time")).longValue():0;
    }

    public Map toMap() {
        Map activityMap = new HashMap();
        activityMap.put(GMToolServerProtocol.id, id);
        activityMap.put(GMToolServerProtocol.type, type);
        activityMap.put(GMToolServerProtocol.name, name);
        activityMap.put(GMToolServerProtocol.begin_time, beginTime);
        activityMap.put(GMToolServerProtocol.end_time, endTime);
        activityMap.put(GMToolServerProtocol.status, status);
        activityMap.put(GMToolServerProtocol.visible, visible);
        activityMap.put(GMToolServerProtocol.index, index);
        activityMap.put(GMToolServerProtocol.file_name, fileName);
        activityMap.put(GMToolServerProtocol.random_file_name, randomFileName);
        activityMap.put(GMToolServerProtocol.preview_time, this.previewTime);
        activityMap.put(GMToolServerProtocol.endview_time, this.endviewTime);
        activityMap.put(GMToolServerProtocol.last_change_time, this.lastChangeTime);
        activityMap.put("notice", this.notice);
        activityMap.put("scrap", this.scrap);
        activityMap.put("server_status", this.serverStatus);
        activityMap.put("recommend", this.recommend);
        activityMap.put("recommend_begin_time", recommend_begin_time);
        activityMap.put("recommend_end_time", recommend_end_time);
        return activityMap;
    }
    
    public void loadProperty(Document document){
        
        
    }

    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getInt("id");
        this.type = rs.getInt("type");
        this.name = rs.getString("name");
        this.beginTime = rs.getLong("begin_time");
        this.endTime = rs.getLong("end_time");
        this.status = rs.getInt("status");
        this.index = rs.getInt("ind");
        this.fileName = rs.getString("file_name");
        this.randomFileName = rs.getString("random_file_name");
        this.lastChangeTime = rs.getLong("last_change_time");
        this.previewTime = rs.getLong("begin_time")-rs.getLong("preview_time") ;
        this.endviewTime = rs.getLong("endview_time") + rs.getLong("end_time");
        this.notice = rs.getInt("is_notice")==1?true:false;
        this.visible = rs.getBoolean("visible");
        this.scrap =rs.getInt("scrap")==1?true:false;
        this.recommend = rs.getBoolean("recommend");
        this.recommend_begin_time = rs.getLong("recommend_begin_time");
        this.recommend_end_time = rs.getLong("recommend_end_time");
    }
    
    public ActivityInfo parse(ResultSet rs) throws SQLException {
        this.id = rs.getInt("id");
        this.type = rs.getInt("type");
        this.name = rs.getString("name");
        this.beginTime = rs.getLong("begin_time");
        this.endTime = rs.getLong("end_time");
        this.status = rs.getInt("status");
        this.index = rs.getInt("ind");
        this.fileName = rs.getString("file_name");
        this.randomFileName = rs.getString("random_file_name");
        this.lastChangeTime = rs.getLong("last_change_time");
        this.previewTime = rs.getInt("preview_time");
        this.endviewTime = rs.getInt("endview_time");
        this.notice = rs.getInt("is_notice")==1?true:false;
        this.visible = rs.getBoolean("visible");
        this.scrap =rs.getInt("scrap")==1?true:false;
        return this;
    }
    public long endView(Map activityMap){
        long endViewTemp =(activityMap.get("endview_time") == null ? 0L: Long.parseLong(String.valueOf(activityMap.get("endview_time"))));
        if(endViewTemp<1){
        	return 0;
        }
        // long endViewTemp =(activityMap.get("endview_time") == null ? 0L: (Long)activityMap.get("endview_time"));
        long endTemp = Long.parseLong(String.valueOf(activityMap.get(GMToolServerProtocol.end_time)));
        long result = endViewTemp-endTemp;
        if(result < 0){
            result = 0;
        }
        LoggerService.debug("设置的endView{},设置的结束时间{},最后的差值{}",endViewTemp,endTemp,result);
        return result;
    }

    public long preView(Map activityMap){
        long preViewTemp =(activityMap.get("preview_time") == null ? 0L: Long.parseLong(String.valueOf(activityMap.get("preview_time"))));
        if(preViewTemp<1){
        	return 0;
        }
        long startTemp = Long.parseLong(String.valueOf(activityMap.get(GMToolServerProtocol.begin_time)));
        long result = startTemp-preViewTemp;
        if(result < 0){
            result = 0;
        }
        LoggerService.debug("设置的prieView{},设置的结束时间{},最后的差值{}",preViewTemp,startTemp,result);
        return result;
    }
}
