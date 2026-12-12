package com.camelgames.slg.gmtools.impl;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;

import org.apache.commons.lang.StringUtils;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCError;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.Constants;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfig;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfig.QueryServerType;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfigManager;
import com.camelgames.slg.gmtools.service.AuthorizeService;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.tools.JsonUtils;

@RPCAnnotation
public class CustomQueryHandler {
    @RPCMethodAnnotation(name = "custom_query", params = "id;sql_condition;server_id;download?;fromCache?",auth=false)
    public Map queryReport(int sqlId, String conditionStr, String serverId,boolean isDownload,boolean fromCache) throws Exception {
        Map conditions = JsonUtils.fromStringToMap(conditionStr);
        return CustomQueryService.instance.query(sqlId, serverId, conditions,isDownload,fromCache);
    }

    @RPCMethodAnnotation(name = "get_all_custom_query_config")
    public Map getAllReportQueryConfig() {
        Map ret = new HashMap();
        ret.put("report", CustomQueryConfigManager.instance.getAllQueryConfigsView());
        return ret;
    }
    /**
     * “统计查询编辑---保存”
     * */
    @RPCMethodAnnotation(name = "add_custom_query_config", params = "name;sql;type;column;sql_condition;server_type;gid_convert?;desc?")
    public Map addCustomQueryConfig(String name, String sql, String type, String columns, String sqlCondition, String serverType, String gid_convert,String desc) throws Exception {
        CustomQueryConfig config = CustomQueryConfigManager.instance.getConfigByName(name);
        if (config != null) throw new Exception("This query is already exists");
        
        if (!CustomQueryConfigManager.instance.checkSqlOnlySelect(sql)) throw new Exception("This query contains Restricted text");
        

        config = new CustomQueryConfig();
        config.name = name;
        config.sql = sql;
        config.type = type;
        config.column = columns;
        config.gid_convert = gid_convert;
        config.serverType = QueryServerType.getByName(serverType);
        config.desc=desc;
        config.createName=AuthorizeService.instance.getCurrencyUser().getName();
        config.createTime=new Date().getTime();
        
        if (!StringUtils.isEmpty(sqlCondition)) {
            List<Map> conditionsData = JsonUtils.fromStringToList(sqlCondition);
            config.setConditions(conditionsData);
        } else {
            config.conditions = new ArrayList();
        }
        CustomQueryConfigManager.instance.addCustomQueryConfig(config);

        Map ret = new HashMap();
        ret.put("report", CustomQueryConfigManager.instance.getAllQueryConfigsView());
        return ret;
    }

    @RPCMethodAnnotation(name = "modify_custom_query_config", params = "id;name;sql;type;column;sql_condition;server_type;gid_convert?;desc?")
    public Map modifyReportQueryConfig(int configId, String name, String sql, String type, String columns, String sqlCondition, String serverType, String gid_convert,String desc) throws Exception {
        CustomQueryConfig config = CustomQueryConfigManager.instance.getReportQueryConfigById(configId);
        if (config == null) throw new RPCError(Constants.error_report_query_not_exists);
        if (!CustomQueryConfigManager.instance.checkSqlOnlySelect(sql)) throw new RPCError(Constants.error_report_query_have_update);
        
        config = new CustomQueryConfig();
        config.name = name;
        config.sql = sql;
        config.type = type;
        config.column = columns;
        config.gid_convert =gid_convert;
        config.serverType = QueryServerType.getByName(serverType);
        config.desc=desc;
        
        if (!StringUtils.isEmpty(sqlCondition)) {
            List<Map> conditionsData = JsonUtils.fromStringToList(sqlCondition);
            config.setConditions(conditionsData);
        } else {
            config.conditions = new ArrayList();
        }
        CustomQueryConfigManager.instance.modifyCustomQueryConfig(configId, config);
        Map ret = new HashMap();
        ret.put("report", CustomQueryConfigManager.instance.getAllQueryConfigsView());
        return ret;
    }

    @RPCMethodAnnotation(name = "remove_custom_query_config", params = "id")
    public Map removeCustomQueryConfig(int configId) throws Exception {
        CustomQueryConfig config = CustomQueryConfigManager.instance.getConfigById(configId);
        if (config == null) {
            throw new RPCError(Constants.error_report_query_not_exists);
        }

        CustomQueryConfigManager.instance.deleteReportQueryConfig(configId);
        Map ret = new HashMap();
        ret.put("report", CustomQueryConfigManager.instance.getAllQueryConfigsView());
        return ret;
    }
    
    @RPCMethodAnnotation(name = "query_soldier_number", params = "server_id;uid;codes")
    public Map<String, Integer> querySoldiersNums(int serverId,long uid,String codes) throws Exception{
        return CustomQueryService.instance.calculateSoldierNum(serverId, uid, codes);
    }
    @RPCMethodAnnotation(name = "query_soldier_number_many", params = "server_id;uid;codes")
    public List<Map<String, Long>> querySoldiersNums(int serverId,String uids,String codes) throws Exception{
        List<Map<String, Long>>result=new ArrayList<Map<String,Long>>();
        String[] arr = uids.split(",");
        for (String string : arr) {
            long uid=Long.valueOf(string.trim());
            Map<String, Integer> map = CustomQueryService.instance.calculateSoldierNum(serverId, uid, codes);
            Map<String, Long>temp=new HashMap<String, Long>();
            temp.put("userId", uid);
            temp.put("total", map.get("total").longValue());
            result.add(temp);
        }
        return result;
    }
    
    //神秘学院查询
    @RPCMethodAnnotation(name = "query_magical_college", params = "server_ids;group_id")
    public List<Map> queryMagicalCollegeInfo(String serverIds,int groupId) throws Exception{
        return CustomQueryService.instance.queryMagicalCollegeInfo(serverIds);
    }
    
    //参展联盟人数均值查询
    @RPCMethodAnnotation(name = "query_alliance_user_number_avg", params = "group_id;")
    public Map queryAllianceUserNum(int groupId) throws Exception{
        Map result=new HashMap();
        Map<Long, Integer> map=CustomQueryService.instance.queryUsersNum(groupId);
        Set<Entry<Long, Integer>> entries = map.entrySet();
        Iterator<Entry<Long, Integer>> iters = entries.iterator();
        List<Map> list=new ArrayList<Map>();
        while(iters.hasNext()){
            Entry<Long, Integer> entry = iters.next();
            if(0==entry.getValue()){continue;}
            Map tem=new HashMap();
            tem.put("allianceId", entry.getKey());
            tem.put("avg", entry.getValue());
            list.add(tem);
        }
        result.put("data", list);
        return result;
    }
}
