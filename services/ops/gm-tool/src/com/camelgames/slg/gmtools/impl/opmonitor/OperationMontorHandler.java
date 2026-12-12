package com.camelgames.slg.gmtools.impl.opmonitor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.commons.lang.StringUtils;

import com.camelgames.api.RPCAnnotation;
import com.camelgames.api.RPCMethodAnnotation;
import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.RequestContext;
import com.camelgames.slg.gmtools.bean.UserAccount;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.slg.gmtools.service.GameUserService;
import com.camelgames.tools.JsonUtils;

@RPCAnnotation
public class OperationMontorHandler {

    @RPCMethodAnnotation(name = "monitor", params = "id;template?;params?;servers?", returnRaw = true, returnRawContentType = "text/html", auth = false)
    public String monitor(int queryId, String template, String params, String servers) throws Exception {
        if (template == null) {
            template = "common";
        }
        Map conditions = JsonUtils.fromStringToMap(params);
        if (conditions == null) {
            conditions = new HashMap();
        }
        Map<String, Object> httpParams = new HashMap(RequestContext.getCurrent().getRequestParameters());
        httpParams.remove("id");
        httpParams.remove("template");
        for (Entry entry : httpParams.entrySet()) {
            conditions.put(entry.getKey(), entry.getValue());
            conditions.put("@@" + entry.getKey() + ";", entry.getValue());
        }
        if(queryId==1255){
            return queryYunClean(queryId, template,conditions);
        }
        if (StringUtils.startsWith(servers, "group_") || StringUtils.isEmpty(servers)) {
            int serverType = -1;
            if (StringUtils.startsWith(servers, "group_")) {
                serverType = Integer.parseInt(servers.replace("group_", ""));
            }
            List<Integer> serverIds = new ArrayList<Integer>();
            for (GameServer gameServer : CustomQueryGroupManager.instance.getQueryGroup().getGameServers()) {
                if (serverType == -1 || serverType == gameServer.getGameServerType()) {
                    serverIds.add(gameServer.getGameServerId());
                }
            }
            if (serverIds.size() == 0) {
                serverIds.add(-1);
            }
            servers = StringUtils.join(serverIds, ",");

        }
        conditions.put("@@server_id;", servers);

        return PageBuilder.newInstance(template + ".html").set("data", CustomQueryService.instance.query(queryId, servers, conditions, false)).set("params", conditions).build();
    }
    
    public String queryYunClean(int queryId, String template,Map conditions) throws Exception {
             
        Map<String, Object> httpParams = new HashMap(RequestContext.getCurrent().getRequestParameters());
        httpParams.remove("id");
        httpParams.remove("template");
        List<Long> userIds=new ArrayList<Long>();
        String uids = (String)httpParams.get("uid");
        for (String v : uids.split(",")) {
            Long id = Long.parseLong(v);
            if(id>200){
                userIds.add(id);
            }

        }
        List<UserAccount> userList = GameUserService.instance.getUserAccount(1, userIds);
        List<Integer> serverIds = new ArrayList<Integer>();
        for(UserAccount account : userList){
            if(!serverIds.contains(account.getServerId())){
                serverIds.add(account.getServerId());
            }
        }
        String servers="";
        for(Integer sid:serverIds){
            if(servers.length()>0){
                servers = servers+",";
            }
            servers = servers+sid;
        }
      
        return PageBuilder.newInstance(template + ".html").set("data", CustomQueryService.instance.query(queryId, servers, conditions, false)).set("params", conditions).build();
    }
}
