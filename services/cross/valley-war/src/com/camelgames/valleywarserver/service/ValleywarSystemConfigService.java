package com.camelgames.valleywarserver.service;

import com.camelgames.doomsdayserver.bean.SystemConfig;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.camelgames.valleywarserver.schedule.ScheduleEvent;
import com.camelgames.valleywarserver.schedule.ScheduleEventManager;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class ValleywarSystemConfigService {
    public static ValleywarSystemConfigService instance;
    private ConcurrentHashMap<String, SystemConfig> cacheMap = new ConcurrentHashMap<String, SystemConfig>();
    private JdbcDBTool dbTool;

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public ValleywarSystemConfigService() {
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

    public boolean isDebugOpen(){
        SystemConfig conf = cacheMap.get("is_debug_open");
        return conf!= null && conf.getIntValue1() ==1;
    }

    public int getGenPointWarNum(){
        SystemConfig conf = cacheMap.get("is_debug_gen_point_war_num");
        if(conf==null){
            return 1;
        }else {
            return conf.getIntValue1();
        }
    }

    public boolean isTKPowerAdjustOpen() {
        SystemConfig conf = cacheMap.get("tk_power_adjust_open");
        return conf != null && conf.getIntValue1() == 1;
    }

    public int getTKReviseNumber() {
        SystemConfig conf = cacheMap.get("tk_revise_number");
        return conf != null ? conf.getIntValue1() : 100;
    }

    public int getTKReviseLimit() {
        SystemConfig conf = cacheMap.get("tk_revise_limit");
        return conf != null ? conf.getIntValue1() : 200;
    }

    public int getRefreshDebugRadio(){
        if(isDebugOpen()){
            return 30;
        }
        return 1;
    }

    public void onBootstrap() {
        reloadConfig();
        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {

            @Override
            public void exec() {
                reloadConfig();
            }
        }, 2 * Time.Minute, 1 * Time.Minute);
    }
}
