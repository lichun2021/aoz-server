package com.camelgames.crossmineserver.service;

import com.camelgames.Assertion;
import com.camelgames.crossmineserver.GameStorageManager;
import com.camelgames.crossmineserver.bean.CrossMineServerUserBattle;
import com.camelgames.crossmineserver.bean.MaintainceEventInfo;
import com.camelgames.crossmineserver.schedule.CrossMineScheduleEvent;
import com.camelgames.crossmineserver.schedule.CrossMineScheduleEventManager;
import com.camelgames.crossmineserver.schedule.FinishFarmCrossMineNodeEvent;
import com.camelgames.crossmineserver.schedule.MaintainceHarvestEvent;
import com.camelgames.crossmineserver.schedule.RefreshServerMaintainceEvent;
import com.camelgames.doomsdayserver.GameEnums.CrossMineMaintainceType;
import com.camelgames.doomsdayserver.bean.SystemConfig;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.crossmine.bean.CrossMineServerUserBase;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import org.apache.commons.lang.StringUtils;

import java.text.MessageFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ServerMaintainceService {

    public static ServerMaintainceService instance;

    protected GameStorageManager storageManager;

    protected JdbcDBTool dbTool;

    protected JdbcDBTool crossMineReadDbTool;

    protected ConcurrentHashMap<Integer, ServerMaintainceInfo> serverMap = new ConcurrentHashMap<Integer, ServerMaintainceInfo>();

    private volatile ConcurrentHashMap<String, SystemConfig> cacheMap = new ConcurrentHashMap<String, SystemConfig>();

    public ServerMaintainceService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public JdbcDBTool getCrossMineReadDbTool() {
        return crossMineReadDbTool;
    }

    public void setCrossMineReadDbTool(JdbcDBTool crossMineReadDbTool) {
        this.crossMineReadDbTool = crossMineReadDbTool;
    }

    public void onBootstrap() {
        addNormalMaintainceEvent();
        refreshServerStatus(true);
        reloadConfig();
        CrossMineScheduleEventManager.instance.submitWithFixedDelay(new RefreshServerMaintainceEvent(), 2 * Time.Minute, 1 * Time.Minute);
        CrossMineScheduleEventManager.instance.submitWithFixedDelay(new CrossMineScheduleEvent() {
            @Override
            public void exec() {
                reloadConfig();
            }
        }, 2 * Time.Minute, 1 * Time.Minute);
    }

    public void reloadConfig() {
        List<SystemConfig> list = crossMineReadDbTool.findAll(SystemConfig.class);
        ConcurrentHashMap<String, SystemConfig> map = new ConcurrentHashMap<>();
        for (SystemConfig conf : list) {
            map.put(conf.getName(), conf);
        }
        this.cacheMap = map;
    }

    public boolean isOpenJavaBattleEngine() {
        SystemConfig conf = cacheMap.get("enable_java_battle_engine");
        return conf != null && conf.getIntValue1() == 1;
    }

    /**
     * 是否在服务器环境打开Java/Lua战斗引擎计算校验
     * @return
     */
    public boolean enableDebugBattleEngineTest() {
        SystemConfig conf = cacheMap.get("enable_debug_battle_engine_test");
        return conf != null && conf.getIntValue1() == 1;
    }

    /**
     * 开启战斗结果优化
     * @return
     */
    public boolean enableBattleResultOptimizer() {
        SystemConfig conf = cacheMap.get("enable_battle_result_optimizer");
        return conf != null && conf.getIntValue1() == 1;
    }

    /**
     * @param forceMaintainceHarvest:
     *            对于需要自动收获的维护事件，是否需要根据是否收获过做强制收获处理，只有在启动的时候才需要做强制收获处理
     */
    public synchronized void refreshServerStatus(boolean forceMaintainceHarvest) {
        long now = Time.nowLong();
        List<Integer> servers = CrossMineService.instance.findAllServerIds();
        CrossMineLoggerService.debug("start refresh server maintaince status! server={}", JsonUtils.toString(servers));

        Map<Integer, MaintainceEventInfo> serverEventMap = loadServerEventMap(now, servers);
        ConcurrentHashMap<Integer, ServerMaintainceInfo> serverMaintainceMap = new ConcurrentHashMap<Integer, ServerMaintainceInfo>();
        Set<MaintainceEventInfo> needHarvestEvent = new HashSet<>();
        
        for (Integer serverId: servers) {
            ServerMaintainceInfo info = new ServerMaintainceInfo();
            info.setServerId(serverId);
            serverMaintainceMap.put(serverId, info);
        }
        for (Entry<Integer, MaintainceEventInfo> entry : serverEventMap.entrySet()) {
            int serverId = entry.getKey();
            MaintainceEventInfo event = entry.getValue();
            
            ServerMaintainceInfo info = serverMaintainceMap.get(serverId);
            if (event.getStartTime() < now && now < event.getFinishTime()) {
                info.setMaintaince(true);
                info.setCurrentMaitainceType(event.getEventType());
                info.setCurrentFinishTime(event.getFinishTime());
                if (event.isHarvestFarm() && (forceMaintainceHarvest || event.getHarvestTime() == 0)) {
                    CrossMineScheduleEventManager.instance.submit(new MaintainceHarvestEvent(serverId, 30 * Time.Second));
                    if (event.getHarvestTime() == 0) {
                        needHarvestEvent.add(event);
                    }
                }
            } else {
                info.setMaintaince(false);
                info.setNextStartTime(event.getStartTime());
                info.setNextMaintainceType(event.getEventType());
            }
        }
        for (MaintainceEventInfo event : needHarvestEvent) {
            event.setHarvestTime(now);
            this.dbTool.update(event);
        }
        this.serverMap = serverMaintainceMap;
    }

    public int getMaintainceDay() {
        List<Map> list = this.crossMineReadDbTool.getList("select int_value1 from system_conf where name='maintaince_day'", new Object[] {});
        if (list.size() == 0) {
            return 0;
        }
        return (Integer) list.get(0).get("int_value1");
    }

    public synchronized void addNormalMaintainceEvent() {
        int day = getMaintainceDay();
        if (day == 0) {
            LoggerService.debug("can not find maintaince day config!");
        } else {
            if (day < 1 || day > 7) {
                LoggerService.error("maintaince day config error! day={}", day);
            } else {
                long now = Time.nowLong();
                long startTime = Time.mondayOfCurrentWeek(now) + (day - 1) * Time.Day;
                long finishTime = startTime + Time.Day;
                if (now > finishTime) {
                    startTime += Time.Week;
                    finishTime += Time.Week;
                }
                List<MaintainceEventInfo> events = this.crossMineReadDbTool.getList(
                        "select * from " + MaintainceEventInfo.EntryTableName + " where start_time=? and finish_time=? and event_type=? and mine_server_id=?",
                        new Object[] { startTime, finishTime, CrossMineMaintainceType.NormalUpdate.id(), ConstantConfig.server_id }, MaintainceEventInfo.class);
                if (events.size() == 0) {
                    MaintainceEventInfo event = new MaintainceEventInfo();
                    event.setStartTime(startTime);
                    event.setFinishTime(finishTime);
                    event.setHarvestFarm(true);
                    event.setValid(true);
                    event.setMineServerId(ConstantConfig.server_id);
                    event.setServerId(-1);
                    event.setEventType(CrossMineMaintainceType.NormalUpdate.id());
                    this.dbTool.save(event);
                    LoggerService.debug("create normal update maintaince event! startTime={}, finishTime={}", new Date(startTime).toString(),
                            new Date(finishTime).toString());
                }
            }
        }
    }

    public void harvestServerUsers(int serverId) {
        long now = Time.nowLong();
        List<Integer> servers = CrossMineService.instance.findServerIdsWithMerge(serverId);
        String sql = MessageFormat.format("select * from {0} where node_id > 0 and user_id in (select user_id from {1} where server_id in ({2}))",
                new Object[] { CrossMineServerUserBattle.EntryTableName, CrossMineServerUserBase.EntryTableName, StringUtils.join(servers, ",") });
        List<CrossMineServerUserBattle> userBattles = this.crossMineReadDbTool.queryList(sql, CrossMineServerUserBattle.class, new Object[] {});
        CrossMineLoggerService.debug("harvest server users! server id={}, user count={}", serverId, userBattles.size());
        for (CrossMineServerUserBattle battle : userBattles) {
            CrossMineScheduleEventManager.instance.submit(new FinishFarmCrossMineNodeEvent(battle.getUserId(), battle.getNodeId(), now));
        }
    }

    private Map<Integer, MaintainceEventInfo> loadServerEventMap(long now, List<Integer> servers) {
        if (servers.size() == 0) {
            return new HashMap<>();
        }
        List<MaintainceEventInfo> events = this.crossMineReadDbTool.queryList("select * from " + MaintainceEventInfo.EntryTableName
                + " where valid = 1 and ((start_time < ? and finish_time > ?) or (start_time> ? and start_time < ?)) and (server_id=-1 or server_id in ("
                + StringUtils.join(servers, ",") + ")) and (mine_server_id=?) order by start_time ", MaintainceEventInfo.class,
                new Object[] { now, now, now, now + 7 * Time.Day, ConstantConfig.server_id });

        Map<Integer, MaintainceEventInfo> map = new HashMap<>();
        for (MaintainceEventInfo event : events) {
            if (event.getServerId() == -1) {
                for (Integer serverId : servers) {
                    if (!map.containsKey(serverId)) {
                        map.put(serverId, event);
                    }
                }
            } else {
                if (!map.containsKey(event.getServerId())) {
                    map.put(event.getServerId(), event);
                }
            }
        }
        return map;
    }

    public void checkMaintainceStatus(int serverId) {
        ServerMaintainceInfo info = this.serverMap.get(serverId);
        if (info != null) {
            Assertion.isFalse(info.isMaintaince(), RPCErrorType.ErrorAllianceBattleServerMaintain, "server %d is maintaince!", serverId);
        }
    }

    public ServerMaintainceInfo getMaintanceInfo(int serverId) {
        return this.serverMap.get(serverId);
    }

}
