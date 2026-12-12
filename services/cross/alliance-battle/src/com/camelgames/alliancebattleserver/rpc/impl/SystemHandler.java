package com.camelgames.alliancebattleserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.alliancebattleserver.bean.GlobalBattleFieldWar;
import com.camelgames.alliancebattleserver.rpc.RPCAnnotation;
import com.camelgames.alliancebattleserver.rpc.RPCMethodAnnotation;
import com.camelgames.alliancebattleserver.rpc.RequestContext;
import com.camelgames.alliancebattleserver.service.AllianceBattleTimeChecker;
import com.camelgames.alliancebattleserver.service.AllianceWarService;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCheckAlliBattleServerStatus;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCGetBattleFieldWarId;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;

@RPCAnnotation
public class SystemHandler {
    @RPCMethodAnnotation(auth = false)
    public RPCCheckAlliBattleServerStatus.Response checkServerStatus(RequestContext context, RPCCheckAlliBattleServerStatus.Request request) {
        RPCCheckAlliBattleServerStatus.Response response = new RPCCheckAlliBattleServerStatus.Response();
        JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("dbTool");
        dbTool.checkHeal();

//        List<ViewServerInfo> servers = ServerService.instance.getAllServers();
//        boolean isOk = true;
//        StringBuilder errorMsgBuilder = new StringBuilder();
//        for (ViewServerInfo server : servers) {
//            LoggerService.debug("checkServerStatus serverId:{},status:{}", server.serverId, server.status);
//            if (server.status == 1) {
//                RPCGSCheckAlliBattleStatus.Request checkRequest = new RPCGSCheckAlliBattleStatus.Request();
//                checkRequest.battleServerId = AllianceWarConstantConfig.alli_battle_server_id;
//                try {
//                    RPCGSCheckAlliBattleStatus.Response checkResponse = ServerUtility.call(server.getInternalHttpUrl(), checkRequest, RPCGSCheckAlliBattleStatus.Response.class);
//                    if (!(checkResponse.success && checkResponse.statusOK)) {
//                        errorMsgBuilder.append(String.format("check gameserver allibattle error serverId:%s", server.toString()) + "<br>");
//                        isOk = false;
//                    }
//                } catch (RPCError e) {
//                    LoggerService.error("check gameserver exception serverInfo:{}", server.toString());
//                    errorMsgBuilder.append(String.format("check gameserver allibattle error serverId:%s", server.toString()) + "<br>");
//                    isOk = false;
//                }
//            }
//        }
//        if (isOk) {
//            JdbcTemplate logTemplate = (JdbcTemplate) ApplicationBeanFactory.getBean("logJdbcTemplate");
//            EventLogger requestLogger = (EventLogger) ApplicationBeanFactory.getBean("requestLogger");
//            String tableName = requestLogger.getLogTableName();
//            long logStartTime = Time.nowLong() - 2 * Time.Minute;
//            long logEdnTime = Time.nowLong();
//
//            String sql = "select timestamp,value2 from " + tableName + " where (name = ? or name = ?) and timestamp >=? and timestamp <=?  group by value2;";
//            List<Map> resultMap = logTemplate.queryForList(sql, new Object[] { "alliBattleHeartBeat", "crossHeartBeat", logStartTime, logEdnTime });
//            Set<Integer> successServerSet = new HashSet<Integer>();
//            for (Map resultItem : resultMap) {
//                int gmServerId = MathUtils.parseInt((String) resultItem.get("value2"));
//                successServerSet.add(gmServerId);
//            }
//            for (ViewServerInfo server : servers) {
//                if (server.status == 1) {
//                    if (!successServerSet.contains(new Integer(server.serverId))) {
//                        errorMsgBuilder.append(String.format("check gameserver allibattle in log serverId:%s", server.toString()) + "<br>");
//                        isOk = false;
//                    }
//                }
//            }
//        }
//
//        if (!isOk) {
//            response.errorMsg = errorMsgBuilder.toString();
//        }
        response.statusOK = true;
        return response;
    }

    @RPCMethodAnnotation(auth = false)
    public RPCGetBattleFieldWarId.Response getWarId(RequestContext context, RPCGetBattleFieldWarId.Request request) {
        RPCGetBattleFieldWarId.Response response = new RPCGetBattleFieldWarId.Response();
        long allianceId = request.allianceId;
        int serverId = request.fromServerId;
        Assertion.isTrue(serverId >= 0, RPCErrorType.ErrorDataError, "serverId error serverId:%s,allinaceId:%s", serverId, allianceId);
        // 检查联盟副本的时间和盟战时间是否有冲突
        boolean valid = AllianceBattleTimeChecker.isValidRaidTime(allianceId, request.startTime, request.finishTime);
        if (valid) {
            GlobalBattleFieldWar war = AllianceWarService.instance.createBattleFieldWar(allianceId, allianceId, AlliBattleSyncType.raid, serverId, request.startTime, request.finishTime);
            response.warId = war.getId();
        } else {
            response.warId = 0L;
        }
        return response;
    }

}
