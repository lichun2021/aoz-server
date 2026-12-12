package com.camelgames.doomsdayserver.merge.rpc.impl;

import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.merge.bean.MergeParams;
import com.camelgames.doomsdayserver.merge.bean.MergeResource;
import com.camelgames.doomsdayserver.merge.bean.workingservers.GameServer;
import com.camelgames.doomsdayserver.merge.bean.workingservers.WorkingGroupConfigKeyConstants;
import com.camelgames.doomsdayserver.merge.messagepack.messages.rpc.RPCGMToolMerge;
import com.camelgames.doomsdayserver.merge.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.merge.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.merge.rpc.RequestContext;
import com.camelgames.doomsdayserver.merge.service.DBManager;
import com.camelgames.doomsdayserver.merge.service.LoggerService;
import com.camelgames.doomsdayserver.merge.service.MergeServiceManager;
import com.camelgames.doomsdayserver.merge.service.WorkingGroupManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.test.RPCTestAny;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.util.List;

@RPCAnnotation
public class MergeHandler {
    @RPCMethodAnnotation(auth = false)
    public RPCGMToolMerge.Response startMarge(RequestContext context, RPCGMToolMerge.Request request) {
        if (request.isGetLog) {
            WorkingGroupManager.instance.load();
        } else if (request.check){

        } else {
             String[] sourceIds = request.sourceId.split(",");
             int sourceId = 0;
             for(String tid:sourceIds){
                 if(Integer.parseInt(tid)!=request.targetId){
                     sourceId = Integer.parseInt(tid);
                 }
             }
             if(sourceId<=0){
                 throw RPCExceptions.unknow("merge server the sourceid is null");
             }
             MergeParams mergeParam= new MergeParams();
             if(!StringUtils.isEmpty(request.targetDBUrl)){
              
                 WorkingGroupManager.instance.load();
                 if(null == WorkingGroupManager.instance.getWorkingGroup(WorkingGroupManager.working_root_id)){
                     RPCGMToolMerge.Response response = new RPCGMToolMerge.Response();
                     response.status ="出现错误，获取server 配置出错";  
                     return response;
                 }
                 GameServer server = WorkingGroupManager.instance.getGameServer(WorkingGroupManager.working_root_id, sourceId);
                 MergeResource sourceResource =new  MergeResource(server.gameServerId,server.name,server.dataDbConfig.getDbUrl(),server.dataDbConfig.getUser(),server.dataDbConfig.getPassword());
                 MergeResource targetResource =new  MergeResource(request.targetId,"server"+request.targetId,request.targetDBUrl,request.targetDBUser,request.targetDBPassword);
                 mergeParam.sourceResource = sourceResource;
                 mergeParam.targetResource = targetResource;
                 
             }else{
                 WorkingGroupManager.instance.load();
                 if(null == WorkingGroupManager.instance.getWorkingGroup(WorkingGroupManager.working_root_id)){
                     RPCGMToolMerge.Response response = new RPCGMToolMerge.Response();
                     response.status ="出现错误，获取server 配置出错";  
                     return response;
                 }
                 GameServer server = WorkingGroupManager.instance.getGameServer(WorkingGroupManager.working_root_id, sourceId);
                 MergeResource sourceResource =new  MergeResource(server.gameServerId,server.name,server.dataDbConfig.getDbUrl(),server.dataDbConfig.getUser(),server.dataDbConfig.getPassword());
                 mergeParam.sourceResource = sourceResource;
                
                 GameServer targetServer = WorkingGroupManager.instance.getGameServer(WorkingGroupManager.working_root_id, request.targetId);
                 MergeResource targetResource =new  MergeResource(targetServer.gameServerId,targetServer.name,targetServer.dataDbConfig.getDbUrl(),targetServer.dataDbConfig.getUser(),targetServer.dataDbConfig.getPassword());
                 mergeParam.targetResource = targetResource;
                 
             }

             if (!checkTroop(mergeParam.sourceResource.getJdbcTool())) {
                 RPCGMToolMerge.Response response = new RPCGMToolMerge.Response();
                 response.status ="出现错误，source数据库还有在外的部队";  
                 return response;
             }
             if (!checkTroop(mergeParam.targetResource.getJdbcTool())) {
                 RPCGMToolMerge.Response response = new RPCGMToolMerge.Response();
                 response.status ="出现错误，target数据库还有在外的部队";  
                 return response;
             }
             if (!checkActivity(mergeParam.sourceResource.getServerId())) {
                 RPCGMToolMerge.Response response = new RPCGMToolMerge.Response();
                 response.status ="出现错误，" + mergeParam.sourceResource.getServerId() + "服有不可操作的跨服活动";
                 return response;
             }
             if (!checkActivity(mergeParam.targetResource.getServerId())) {
                 RPCGMToolMerge.Response response = new RPCGMToolMerge.Response();
                 response.status ="出现错误，" + mergeParam.targetResource.getServerId() + "服有不可操作的跨服活动";
                 return response;
             }
             
             MergeServiceManager.instance.addMergeTask(mergeParam);
         }
         RPCGMToolMerge.Response response = new RPCGMToolMerge.Response();
        response.status = JsonUtils.toString(MergeServiceManager.instance.getMergeStatus(request.detail));
         return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCTestAny.Response testAny(RequestContext context, RPCTestAny.Request request) {
        switch (request.v1) {
        case "checkMail":
            int serverId = Integer.parseInt(request.v2);
            return checkMail(serverId);
        default:
            RPCTestAny.Response response = new RPCTestAny.Response();
            response.result = "没有定义相关的处理方法";
            return response;

        }
    }
    
    private boolean checkTroop(JdbcDBTool dbTool) {
        return dbTool.getJdbcTemplate().queryForInt("select count(*) from " + TroopInfo.EntryName) == 0;
    }

    private boolean checkActivity(int serverId) {
        List<Integer> activities = Lists.newArrayList(ActivityType.TeamRacing.id(), ActivityType.ValleyWar.id(), ActivityType.EcorateChrisTree.id());
        JdbcDBTool dbTool = DBManager.instance.getOtherJdbcDBTool(WorkingGroupConfigKeyConstants.activityServer);
        String sql = "select count(*) from activity.activity a, activity.activity_server s where s.activity_id=a.id and s.server_id = "
                + serverId + " and a.type in ( " + GameUtility.convertListToString(activities) +
                " ) and a.begin_time <= unix_timestamp()*1000 and unix_timestamp()*1000 <= a.end_time;";
        return dbTool.getJdbcTemplate().queryForInt(sql) == 0;
    }

    private RPCTestAny.Response checkMail(int serverId) {
        WorkingGroupManager.instance.load();
        RPCTestAny.Response response = new RPCTestAny.Response();

        if (null == WorkingGroupManager.instance.getWorkingGroup(WorkingGroupManager.working_root_id)) {
            response.result = "出现错误，获取server 配置出错";
            return response;
        }
        GameServer server = WorkingGroupManager.instance.getGameServer(WorkingGroupManager.working_root_id, serverId);
        if (server == null) {
            response.result = "没有找到服务器" + serverId + "的数据库配置";
            return response;
        }
        MergeResource sourceResource = new MergeResource(server.gameServerId, server.name, server.dataDbConfig.getDbUrl(), server.dataDbConfig.getUser(),
                server.dataDbConfig.getPassword());
        JdbcDBTool dbTool = sourceResource.getJdbcTool();
        List<EntryObject> objects = MergeServiceManager.instance.getAllExportClass().get(OwnerType.User);
        response.resultList = Lists.newArrayList();

        List<String> idCheckSqlList = Lists.newArrayList();
        for (EntryObject obj : objects) {
            if (obj instanceof MailBasic) {
                String tableName = obj.getEntryTableName();
                idCheckSqlList.add("(id not in (select id from " + tableName + "))");
                int count = dbTool.getJdbcTemplate().queryForInt("select count(*) from mail_co c, " + tableName
                        + " m where (c.id=m.id) and (c.user_id <>m.user_id or c.mail_type <> m.mail_type)");
                if (count == 0) {
                    response.resultList.add("检查 邮件 " + obj.getClass().getName() + " 通过!");
                } else {
                    response.resultList.add("检查 邮件 " + obj.getClass().getName() + " 发现和MailCo有" + count + " 处不匹配!");
                }

                count = dbTool.getJdbcTemplate().queryForInt("select count(*) from " + tableName + " where id not in (select id from mail_co)");
                if (count > 0) {
                    response.resultList.add("检查 邮件" + obj.getClass().getName() + " 发现有 " + count + " 个id在MailCo中不存在!");
                }
            }
        }

        String sql = "select count(*) from mail_co  where ";
        sql += idCheckSqlList.get(0);
        for (int i = 1; i < idCheckSqlList.size(); ++i) {
            sql += " and " + idCheckSqlList.get(i);
        }

        LoggerService.debug("query for mail_co sql: " + sql);
        int count = dbTool.getJdbcTemplate().queryForInt(sql);
        if (count == 0) {
            response.resultList.add("所有MailCo的id都能找到对应关系!");
        } else {
            response.resultList.add("有 " + count + " 个MailCo的id没有找到对应关系");
        }
        return response;
    }
}
