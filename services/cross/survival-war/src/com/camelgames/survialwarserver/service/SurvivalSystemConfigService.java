package com.camelgames.survialwarserver.service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.bean.SystemConfig;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.survialwarserver.schedule.SurvivalScheduleEvent;
import com.camelgames.survialwarserver.schedule.SurvivalScheduleEventManager;
import com.camelgames.tools.Time;

public class SurvivalSystemConfigService {
    public static SurvivalSystemConfigService instance;
    private ConcurrentHashMap<String, SystemConfig> cacheMap = new ConcurrentHashMap<String, SystemConfig>();
    private JdbcDBTool dbTool;

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public SurvivalSystemConfigService() {
        instance = this;
    }

    public void reloadConfig() {
        List<SystemConfig> configs = this.dbTool.findAll(SystemConfig.class);
        ConcurrentHashMap<String, SystemConfig> m = new ConcurrentHashMap<String, SystemConfig>();
        for (SystemConfig conf : configs) {
            if (StringUtils.isEmpty(conf.getName())) {
                LoggerService.error("find system_config with no name!", new RuntimeException());
            } else if (m.containsKey(conf.getName())) {
                LoggerService.error("find duplicate system_config name!name=" + conf.getName(), new RuntimeException());
            } else {
                m.put(conf.getName(), conf);
            }
        }
        LoggerService.debug("reload system config success!");
        this.cacheMap = m;
    }

    /**
     * 是否记录schedule event执行记录
     * 
     * @return
     */
    public boolean isLogScheduleEventTime() {
        SystemConfig conf = cacheMap.get("log_schedule_event_time");
        return conf != null && conf.getIntValue1() == 1;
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

    public boolean isCloseWarEvent() {
        SystemConfig conf = cacheMap.get("close_war_event");
        return conf != null && conf.getIntValue1() == 1;
    }

    public boolean isLogDBOperation() {
        SystemConfig conf = cacheMap.get("log_db_operation" + ConstantConfig.server_id);
        return conf != null && conf.getIntValue1() == 1;
    }

    public boolean isLogDBOperationDetail() {
        SystemConfig conf = cacheMap.get("log_db_operation_detail");
        return conf != null && conf.getIntValue1() == 1;
    }

    /**
     * 在迁城的时候修改相关玩家的viewport,从wao开始的历史代码 新的分析发现这个操作是错误，会出现问题
     * 
     * 老的逻辑： 返回true
     * 
     * 新的逻辑：返回false
     * 
     * 
     * @return
     */
    public boolean isMoveCityViewPort() {
        SystemConfig conf = cacheMap.get("move_city_viewport");
        return conf == null || conf.getIntValue1() == 1;
    }

    public boolean isWatchBattleOptimize() {
        SystemConfig conf = cacheMap.get("survival_watch_battle_optimize");
        return conf != null && conf.getIntValue1() == 1;
    }

    public void onBootstrap() {
        reloadConfig();
        SurvivalScheduleEventManager.instance.submitWithFixedDelay(new SurvivalScheduleEvent() {

            @Override
            public void exec() {
                reloadConfig();
            }
        }, 2 * Time.Minute, 1 * Time.Minute);
    }
}
