package com.camelgames.slg.gmtools.impl;

import java.util.List;
import java.util.Map;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.service.BusinessService;

@RPCAnnotation
public class BusinessHandler {

    @RPCMethodAnnotation(name = "business_get_channel", params = "", auth = false)
    public List<Map> getChannels() throws Exception {
        return BusinessService.instance.getChannelList();

    }

    @RPCMethodAnnotation(name = "business_add_channel", params = "agent;name;rebate?", auth = false)
    public List<Map> addChannel(String agent,String name,float rebate) throws Exception {
        BusinessService.instance.createChannel(agent,name,rebate);
        return BusinessService.instance.getChannelList();

    }

    @RPCMethodAnnotation(name = "business_update_channel", params = "id;agent;name;rebate?", auth = false)
    public List<Map> editChannel(int id, String agent,String name,float rebate) throws Exception {
        BusinessService.instance.updateChannel(id, agent,name, rebate);
        return BusinessService.instance.getChannelList();

    }

    @RPCMethodAnnotation(name = "business_delete_channel", params = "id", auth = false)
    public List<Map> delChannel(String ids) throws Exception {
        BusinessService.instance.deleteChannel(ids);
        return BusinessService.instance.getChannelList();

    }

    @RPCMethodAnnotation(name = "business_get_agent", params = "", auth = false)
    public List<Map> getAgents() throws Exception {
        return BusinessService.instance.getAgentList();

    }

    @RPCMethodAnnotation(name = "business_add_agent", params = "name", auth = false)
    public List<Map> addAgent(String name) throws Exception {
        BusinessService.instance.createAgent(name);
        return BusinessService.instance.getAgentList();

    }

    @RPCMethodAnnotation(name = "business_update_agent", params = "id;name", auth = false)
    public List<Map> editAgent(int id, String name) throws Exception {
        BusinessService.instance.updateAgent(id, name);
        return BusinessService.instance.getAgentList();

    }

    @RPCMethodAnnotation(name = "business_delete_agent", params = "id", auth = false)
    public List<Map> delAgent(String ids) throws Exception {
        BusinessService.instance.deleteAgent(ids);
        return BusinessService.instance.getAgentList();

    }

    @RPCMethodAnnotation(name = "business_get_adtype", params = "", auth = false)
    public List<Map> getADTypes() throws Exception {
        return BusinessService.instance.getADTypeList();

    }

    @RPCMethodAnnotation(name = "business_add_adtype", params = "name", auth = false)
    public List<Map> addADTypes(String name) throws Exception {
        BusinessService.instance.createADType(name);
        return BusinessService.instance.getADTypeList();

    }

    @RPCMethodAnnotation(name = "business_update_adtype", params = "id;name", auth = false)
    public List<Map> editADTypes(int id, String name) throws Exception {
        BusinessService.instance.updateADType(id, name);
        return BusinessService.instance.getADTypeList();

    }

    @RPCMethodAnnotation(name = "business_delete_adtype", params = "id", auth = false)
    public List<Map> delADTypes(String ids) throws Exception {
        BusinessService.instance.deleteADType(ids);
        return BusinessService.instance.getADTypeList();

    }

    @RPCMethodAnnotation(name = "business_add_data", params = "business_type;adtype;agent;channel;pay_rmb;pay_rmb2;pay_usd;show;click;active;date;time;lv5;rate;rebate", auth = false)
    public void addData(String business_type, String adtype, String agent, String channel, double pay_rmb, double pay_rmb2, double pay_usd, int show, int click, int active, String date, long time,
            int lv5, double rate,double rebate) throws Exception {
        BusinessService.instance.createBusinessData(business_type, adtype, agent, channel, pay_rmb, pay_rmb2, pay_usd, show, click, active, date, time, lv5,rate,rebate);
    }

    @RPCMethodAnnotation(name = "business_update_data", params = "id;business_type;adtype;agent;channel;pay_rmb;pay_rmb2;pay_usd;show;click;active;date;time;lv5;rate;rebate", auth = false)
    public void updateData(long id, String business_type, String adtype, String agent, String channel, double pay_rmb, double pay_rmb2, double pay_usd, int show, int click, int active, String date,
            long time, int lv5, double rate,double rebate) throws Exception {
        BusinessService.instance.updateBusinessData(id, business_type, adtype, agent, channel, pay_rmb, pay_rmb2, pay_usd, show, click, active, date, time, lv5,rate,rebate);

    }

    @RPCMethodAnnotation(name = "business_delete_data", params = "id", auth = false)
    public void deleteData(String ids) throws Exception {
        BusinessService.instance.deleteBusinessData(ids);
    }

    @RPCMethodAnnotation(name = "business_query_data", params = "start_time;end_time", auth = false)
    public List<Map> queryData(int startTime, int endTime) throws Exception {
        return BusinessService.instance.queryDataList(startTime, endTime );

    }
    
    @RPCMethodAnnotation(name = "business_query_adtype_group_data", params = "start_time;end_time", auth = false)
    public List<Map> queryADTypeData(int startTime, int endTime) throws Exception {
        return BusinessService.instance.queryADTypeDataList(startTime, endTime );

    }
}
