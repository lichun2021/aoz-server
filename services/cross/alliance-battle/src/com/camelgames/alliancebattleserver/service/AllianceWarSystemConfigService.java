package com.camelgames.alliancebattleserver.service;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

import org.apache.commons.lang.StringUtils;

import com.camelgames.alliancebattleserver.schedule.ScheduleEvent;
import com.camelgames.alliancebattleserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.bean.SystemConfig;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;

public class AllianceWarSystemConfigService {
    public static AllianceWarSystemConfigService instance;
    private ConcurrentHashMap<String, SystemConfig> cacheMap = new ConcurrentHashMap<String, SystemConfig>();
    private JdbcDBTool dbTool;

    public JdbcDBTool getDbTool() {
        return dbTool;
    }

    public void setDbTool(JdbcDBTool dbTool) {
        this.dbTool = dbTool;
    }

    public AllianceWarSystemConfigService() {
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
