package com.camelgames.slg.gmtools.service.query;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Future;

import org.apache.commons.lang.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;

import com.camelgames.slg.gmtools.CustomQueryGroupManager;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfig;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfig.QueryServerType;
import com.camelgames.slg.gmtools.bean.configs.CustomQueryConfigManager;
import com.camelgames.slg.gmtools.bean.configs.workingservers.AllianceWarServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.DbConnectConfig;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;
import com.camelgames.slg.gmtools.bean.configs.workingservers.PublicServerBase;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.CustomQueryService;
import com.camelgames.slg.gmtools.thread.ScheduleEventManager;
import com.camelgames.tools.JsonUtils;

public class DataQuery {
    List<Future> futureList = new ArrayList<Future>();
    Map<Future, SQLQueryEvent> taskList = new HashMap<Future, SQLQueryEvent>();
    int queryId;
    String serverId;
    Map conditions;
    long startTime = System.currentTimeMillis();

    public DataQuery(int queryId, String serverId, Map conditions) {
        this.queryId = queryId;
        this.serverId = serverId;
        this.conditions = conditions;
    }

    public void startQuery() throws Exception {
        QueryServerType serverType = CustomQueryConfigManager.instance.getQueryServerTypeById(queryId);
        LoggerService.debug("query queryId={} start get templates serverIds={}, condition={}", queryId, serverId, JsonUtils.toString(conditions));
        if (serverType == QueryServerType.gameserver || serverType == QueryServerType.log) {
            startServerBatchQuery(serverType);
        } else if (serverType == QueryServerType.allianceWar || serverType == QueryServerType.allianceWarLog) {

            startAllianceWarBatchQuery(serverType);
        } else if (serverType == QueryServerType.raceLog || serverType == QueryServerType.race) {
            startChampionServerBatchQuery(serverType);
        } else if (serverType == QueryServerType.kingdomwar || serverType == QueryServerType.kingdomwarLog) {
            startKingdomServerBatchQuery(serverType);
        } else {
            startSingleQuery(serverType);

        }

    }

    private void startServerBatchQuery(QueryServerType serverType) throws Exception {
        CustomQueryConfig reportQueryConfig = CustomQueryConfigManager.instance.getConfigById(queryId);
        String[] ids = serverId.split(",");
        List<Integer> serverIdList = new ArrayList<Integer>();
        for (String idStr : ids) {
            if (!StringUtils.isEmpty(idStr)) {
                serverIdList.add(Integer.parseInt(idStr));
            }
        }
        for (Integer sid : serverIdList) {
            GameServer gameServer =CustomQueryGroupManager.instance.getGameServer(sid);
            if(gameServer == null){
                continue;
            }
            // try {
            JdbcTemplate template = CustomQueryService.instance.getJdbcTemplate(serverType, sid);
            template.setQueryTimeout(50000);
            String sql = CustomQueryConfigManager.instance.getQuerySql(sid, template, queryId, conditions);
            sql = sql.replaceAll("@@server_id;", String.valueOf(sid.intValue()));
            LoggerService.debug("query queryId=" + queryId + " add querty task server=" + sid);
            SQLQueryEvent event = new SQLQueryEvent(queryId, sid.toString(), reportQueryConfig.name, sql, template);
            Future future = ScheduleEventManager.instance.exeuteCallEvent(event);
            futureList.add(future);
            taskList.put(future, event);
            // } catch (Exception e) {
            // LoggerService.logError("start queryId=" + queryId + " name=" +
            // reportQueryConfig.name + " server=" + sid + " error.", e);
            //
            // }

        }

    }

    private void startAllianceWarBatchQuery(QueryServerType serverType) throws Exception {
        CustomQueryConfig reportQueryConfig = CustomQueryConfigManager.instance.getConfigById(queryId);
        List<AllianceWarServer> servers = CustomQueryGroupManager.instance.getAllianceWarServers();

        for (AllianceWarServer alliancewarServer : servers) {
            // try {
            JdbcTemplate template = CustomQueryService.instance.getJdbcTemplate(serverType, alliancewarServer.getId());
            String sql = CustomQueryConfigManager.instance.getQuerySql(alliancewarServer.getId(), template, queryId, conditions);
            LoggerService.debug("query from alliancewar=" + alliancewarServer.getId() + " sql=" + sql);
            SQLQueryEvent event = new SQLQueryEvent(queryId, String.valueOf(alliancewarServer.getId()), reportQueryConfig.name, sql, template);
            Future future = ScheduleEventManager.instance.exeuteCallEvent(event);
            futureList.add(future);
            taskList.put(future, event);
            // } catch (Exception e) {
            // LoggerService.logError("start queryId=" + queryId + " name=" +
            // reportQueryConfig.name + " server=" + sid + " error.", e);
            //
            // }
            break;    
        }

    }

    private void startChampionServerBatchQuery(QueryServerType serverType) throws Exception {
        CustomQueryConfig reportQueryConfig = CustomQueryConfigManager.instance.getConfigById(queryId);
        List<PublicServerBase> servers = CustomQueryGroupManager.instance.getChampionServers();

        for (PublicServerBase championServer : servers) {
            // try {
            JdbcTemplate template = CustomQueryService.instance.getJdbcTemplate(serverType, championServer.getId());
            String sql = CustomQueryConfigManager.instance.getQuerySql(championServer.getId(), template, queryId, conditions);
            LoggerService.debug("query from champion server=" + championServer.getId() + " sql=" + sql);
            SQLQueryEvent event = new SQLQueryEvent(queryId, String.valueOf(championServer.getId()), reportQueryConfig.name, sql, template);
            Future future = ScheduleEventManager.instance.exeuteCallEvent(event);
            futureList.add(future);
            taskList.put(future, event);
            // } catch (Exception e) {
            // LoggerService.logError("start queryId=" + queryId + " name=" +
            // reportQueryConfig.name + " server=" + sid + " error.", e);
            //
            // }

        }

    }

    private void startKingdomServerBatchQuery(QueryServerType serverType) throws Exception {
        CustomQueryConfig reportQueryConfig = CustomQueryConfigManager.instance.getConfigById(queryId);
        List<PublicServerBase> servers = CustomQueryGroupManager.instance.getKingdomwarServers();
        List<String> chamConfigs = new ArrayList<String>();
        LoggerService.debug(" List<PublicServerBase> servers" +servers.toString());
        for (PublicServerBase championServer : servers) {
            // try {
            if(chamConfigs.contains(championServer.getDataDbConfig().getDbUrl())){
                LoggerService.debug("+++++++++++++过滤"+championServer.getDataDbConfig().getDbUrl());
                continue;
            }else{
                LoggerService.debug("+++++++++++++添加"+championServer.getDataDbConfig().getDbUrl());
                chamConfigs.add(championServer.getDataDbConfig().getDbUrl());
            }
           
            LoggerService.debug("serverType:{},id:{}",serverType,championServer.getId());
            JdbcTemplate template = CustomQueryService.instance.getJdbcTemplate(serverType, championServer.getId());
            if(template == null){
                LoggerService.debug("kingDomWar获取db为null--------------");
            }
          
            String sql = CustomQueryConfigManager.instance.getQuerySql(championServer.getId(), template, queryId, conditions);
            LoggerService.debug("query from kingdomwar server=" + championServer.getId() + " sql=" + sql);
            SQLQueryEvent event = new SQLQueryEvent(queryId, String.valueOf(championServer.getId()), reportQueryConfig.name, sql, template);
            Future future = ScheduleEventManager.instance.exeuteCallEvent(event);
            futureList.add(future);
            taskList.put(future, event);
            // } catch (Exception e) {
            // LoggerService.logError("start queryId=" + queryId + " name=" +
            // reportQueryConfig.name + " server=" + sid + " error.", e);
            //
            // }

        }

    }

    private void startSingleQuery(QueryServerType serverType) throws Exception {
        CustomQueryConfig reportQueryConfig = CustomQueryConfigManager.instance.getConfigById(queryId);
        // try {
        JdbcTemplate template = CustomQueryService.instance.getJdbcTemplate(serverType, 0);
        String sql = CustomQueryConfigManager.instance.getQuerySql(-1, template, queryId, conditions);
        SQLQueryEvent event = new SQLQueryEvent(queryId, reportQueryConfig.name, sql, template);
        Future future = ScheduleEventManager.instance.exeuteCallEvent(event);
        futureList.add(future);
        taskList.put(future, event);
        // } catch (Exception e) {
        // LoggerService.logError("start queryId=" + queryId + " name=" +
        // reportQueryConfig.name + " error.", e);
        // }

    }

    public QueryData getData() throws Exception {
        QueryData result = null;
        for (Future future : futureList) {
            QueryData tData = null;
            try {
                tData = (QueryData) future.get();
            } catch (Exception e) {
                LoggerService.logError("get query data error, queryId=" + queryId, e);
            }
            if (tData == null) {
                SQLQueryEvent event = taskList.get(future);
                if (event != null && event.getLastError() != null) {
                    throw new Exception(event.getLastError());
                }
            }
            if (result == null) {
                result = tData;
            } else if (tData != null) {
                result.dataSet.addAll(tData.dataSet);
            }

        }

        return result;

    }

    public void Dispose() {
        this.futureList.clear();
        this.taskList.clear();
    }
}
