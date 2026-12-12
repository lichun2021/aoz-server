package com.camelgames.slg.gmtools.impl;

import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.sf.json.JSONArray;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.service.InterBusinessService;

@RPCAnnotation
public class InterOprHandler {

    //查询全部mediaSource
    @RPCMethodAnnotation(name = "business_get_mediaSource", params = "", auth = false)
    public List<Map> getMediaSource() throws Exception {
        List<Map> maps =InterBusinessService.instance.getMediaSourceList(); 
        return maps;

    }
    //mediaSource只会返回json对象
    @RPCMethodAnnotation(name = "businessJson_get_mediaSource", params = "", auth = false)
    public JSONArray getMediaSourceJson() throws Exception {
        List<Map> maps =InterBusinessService.instance.getMediaSourceList(); 
        JSONArray json = JSONArray.fromObject(maps);  
        return json;

    }
    //新增MS
    @RPCMethodAnnotation(name = "businessInt_add_mediaSource", params = "agent;name", auth = false)
    public int addMediaSource(String agent,String name) throws Exception {
          int update =  InterBusinessService.instance.createMediaSource(agent,name);
           return   update;
       // return InterBusinessService.instance.getMediaSourceList();

    }
    //修改MS
    @RPCMethodAnnotation(name = "business_update_mediaSourc", params = "id;agent;name", auth = false)
    public void editMediaSource(int id, String agent,String name) throws Exception {
        InterBusinessService.instance.updateMediaSource(id, agent,name);

    }
    //删除
    @RPCMethodAnnotation(name = "business_delete_mediaSourc", params = "id", auth = false)
    public void delMediaSource(String ids) throws Exception {
        InterBusinessService.instance.deleteMediaSource(ids);

    }
    //查询所有Agents()
    @RPCMethodAnnotation(name = "businessInt_get_agent", params = "", auth = false)
    public List<Map> getAgents() throws Exception {
        return InterBusinessService.instance.getAgentIntList();

    }
    //查询所有Agents()的具体一个，关联查询
    @RPCMethodAnnotation(name = "businessInt_get_agentOne", params = "name", auth = false)
    public List<Map> getAgentsOne(String name ) throws Exception {
        List<Map> maps = InterBusinessService.instance.getAgentIntOne(name);
        return maps;

    }

    @RPCMethodAnnotation(name = "business_add_agent", params = "name", auth = false)
    public List<Map> addAgent(String name) throws Exception {
        InterBusinessService.instance.createAgentInt(name);
        return InterBusinessService.instance.getAgentIntList();

    }

    @RPCMethodAnnotation(name = "business_update_agent", params = "id;name", auth = false)
    public List<Map> editAgent(int id, String name) throws Exception {
        InterBusinessService.instance.updateAgentInt(id, name);
        return InterBusinessService.instance.getAgentIntList();

    }

    @RPCMethodAnnotation(name = "business_delete_agent", params = "id", auth = false)
    public List<Map> delAgent(String ids) throws Exception {
        InterBusinessService.instance.deleteAgentInt(ids);
        return InterBusinessService.instance.getAgentIntList();

    }

    

   

    

    
    //添加数据
    @RPCMethodAnnotation(name = "businessInt_add_data", params = "date;platform;mediaSource;agency;country;cost;time;rate", auth = false)
    public void addData(String date,String platform,String mediaSource,String agency,String country,double cost,long time, double rate) throws Exception {
        InterBusinessService.instance.createBusinessInterData(date,platform,mediaSource,agency,country,cost,time,rate);
    }
    //修改数据
    @RPCMethodAnnotation(name = "businessInt_update_data", params = "date;platform;mediaSource;agency;country;cost;time;rate;id", auth = false)
    public void updateData(String date,String platform,String mediaSource,String agency,String country,double cost,long time,double rate,int id) throws Exception {
        InterBusinessService.instance.updateBusinessInterData(date,platform,mediaSource,agency,country,cost,time,rate,id);

    }
    //删除数据
    @RPCMethodAnnotation(name = "businessInt_delete_data", params = "id", auth = false)
    public void deleteData(String id) throws Exception {
        InterBusinessService.instance.deleteBusinessInterData(id);
    }
    
    //删除数据
    @RPCMethodAnnotation(name = "businessInt_delete_dataforChenying", params = "date", auth = false)
    public void deleteDataResult(String date) throws Exception {
        InterBusinessService.instance.deleteBusinessInterDateFor(date);
    }
    //查询全部数据
    @RPCMethodAnnotation(name = "businessInt_query_data", params = "start_time;end_time", auth = false)
    public List<Map> queryData(int startTime, int endTime)  {
        List<Map> maps = null;
        try {
            maps= InterBusinessService.instance.queryDataInterList(startTime, endTime );
        } catch (SecurityException e) {  
            e.printStackTrace();  
        } catch (IllegalArgumentException e) {  
            e.printStackTrace();  
        } catch (NullPointerException e) {
            e.printStackTrace();
        }
        return maps;

    }
}
