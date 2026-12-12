package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.SystemConfig;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.googlecloudtranslate.CamelCloudTranslator;
import com.camelgames.doomsdayserver.schedule.RefreshSystemConfEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.common.dungeonexplorer.DungeonExplorerActivityManager;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.ServerUtility;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import org.apache.commons.lang.StringUtils;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class SystemConfigService {
    public static SystemConfigService instance;

    protected GameStorageManager storageManager;
    private static final String iosNotification = "ios_notification";
    private static final String killMonsterTicker = "kill_monster_ticker";
    private static final String randomTaskCycle = "random_task_cycle";
    private static final String serverOpenTime = "server_open_time";
    private static final String googleCloudTranslate = "google_cloud_translate";
    private static final String serverCloseTime = "server_close_time";
    private ConcurrentHashMap<String, SystemConfig> cacheMap = new ConcurrentHashMap<String, SystemConfig>();

    public SystemConfigService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(SystemConfig systemConf) {
        storageManager.create(systemConf);
    }

    public void update(SystemConfig systemConf) {
        storageManager.update(systemConf);
    }

    public void delete(SystemConfig systemConf) {
        storageManager.delete(systemConf);

    }

    public void onBootstrap() {
        this.reloadConfig();
        ScheduleEventManager.instance.submitWithFixedDelay(new RefreshSystemConfEvent(), 2 * Time.Minute, 2 * Time.Minute);
    }

    public void reloadConfig() {
        List<SystemConfig> configs = this.storageManager.getMysqlStorageProvider().getDbTool().findAll(SystemConfig.class);
        ConcurrentHashMap<String, SystemConfig> m = new ConcurrentHashMap<String, SystemConfig>();
        for (SystemConfig conf: configs) {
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

    public SystemConfig getSystemConfig(String name) {
        List<SystemConfig> confs = this.storageManager.getMysqlStorageProvider().getDbTool().findBy(SystemConfig.class, new String[] { "name" }, new Object[] { name });
        return confs.size() == 0 ? null : confs.get(0);
    }

    public SystemConfig getSystemConfigWithCache(String name) {
        return this.cacheMap.get(name);
    }

    public long getIOSNotificationMaxId() {
        SystemConfig conf = getSystemConfig(iosNotification);
        if (conf == null) {
            conf = new SystemConfig();
            conf.setName(iosNotification);
            conf.setLongValue1(0);
        }
        return conf.getLongValue1();
    }

    public void setIOSNotificationMaxId(long id) {
        SystemConfig conf = getSystemConfig(iosNotification);
        if (conf == null) {
            conf = new SystemConfig();
            conf.setName(iosNotification);
            conf.setLongValue1(id);
            this.create(conf);
        } else {
            conf.setLongValue1(id);
            this.update(conf);
        }

    }

    public long getKillMonsterTickerCount(int level) {
        SystemConfig conf = getSystemConfig(killMonsterTicker);
        if (conf == null) {
            return 0;
        }
        String values = conf.getStringValue1();
        if (values == null) {
            return 0;
        }
        Map<String, Integer> smap = JsonUtils.fromStringToMap(values);
        if (!smap.containsKey(String.valueOf(level))) {
            return 0;
        } else {
            return smap.get(String.valueOf(level));
        }

    }

    public void addKillMonsterTickerCount(int level) {
        SystemConfig conf = getSystemConfig(killMonsterTicker);
        if (conf == null) {
            conf = new SystemConfig();
            conf.setName(killMonsterTicker);
            Map<String, Integer> smap = new HashMap<String, Integer>();
            smap.put(String.valueOf(level), 1);
            conf.setStringValue1(JsonUtils.toString(smap));
            this.create(conf);
        } else {
            String values = conf.getStringValue1();
            Map<String, Integer> smap = null;
            if (values == null) {
                smap = new HashMap<String, Integer>();
            } else {
                smap = JsonUtils.fromStringToMap(values);
            }
            if (smap.containsKey(String.valueOf(level))) {
                smap.put(String.valueOf(level), smap.get(String.valueOf(level)) + 1);
            } else {
                smap.put(String.valueOf(level), 1);
            }
            conf.setStringValue1(JsonUtils.toString(smap));
            this.update(conf);
        }
    }

    public String getGoogleTransUrl() {
        SystemConfig conf = getSystemConfig("gg_trans_url");
        return conf == null ? "http://translate.google.com/translate_a/single?client=gtx&sl=auto&dt=t" : conf.getStringValue1();
    }

    public String getGoogleCNTransUrl() {
        SystemConfig conf = getSystemConfig("gg_cn_trans_url");
        return conf == null ? "http://translate.google.cn/translate_a/single?client=gtx&sl=auto&dt=t" : conf.getStringValue1();
    }

    public String getBaiduTransUrl() {
        SystemConfig conf = getSystemConfig("baidu_trans_url");
        return conf == null ? "http://fanyi.baidu.com/v2transapi?from=auto" : conf.getStringValue1();
    }

    public int getSystemMailSyncMaxTime() {
        SystemConfig conf = getSystemConfig("sys_mail_sync_time");
        if (conf == null) {
            conf = new SystemConfig();
            conf.setName("sys_mail_sync_time");
            conf.setIntValue1(0);
        }
        return conf.getIntValue1();
    }

    public void setSystemMailSyncTime(int time) {
        SystemConfig conf = getSystemConfig("sys_mail_sync_time");
        if (conf == null) {
            conf = new SystemConfig();
            conf.setName("sys_mail_sync_time");
            conf.setIntValue1(time);
            this.create(conf);
        } else {
            conf.setIntValue1(time);
            this.update(conf);
        }
    }

    public boolean setAndCheckMaintenanceShield() {
        SystemConfig conf = getSystemConfig("shield_update_time");
        if (conf == null) {
            conf = new SystemConfig();
            conf.setName("shield_update_time");
            conf.setIntValue1(0);
            this.create(conf);
        }
        if (conf.getIntValue1() < SSOService.instance.getMaintenanceShieldUpdateTime()) {
            conf.setIntValue1(SSOService.instance.getMaintenanceShieldUpdateTime());
            this.update(conf);
            return true;
        } else {
            return false;
        }

    }

    public List<Integer> getCaptchaPushDay() {
        List<Integer> captchaPushDayList;
        SystemConfig conf = getSystemConfig("captcha_push_day");
        if (conf == null) {
            captchaPushDayList = Lists.newArrayList(2, 3, 5, 8, 11, 14);
        } else {
            captchaPushDayList = ServerUtility.splitAsIntegerList(conf.getStringValue1(), ",");
        }
        return captchaPushDayList;
    }

    public long getBanSimTime() {
        SystemConfig conf = getSystemConfig("ban_sim_time");
        if (conf == null) {
            return 0;
        } else {
            return conf.getLongValue1();
        }
    }

    public int getLastSyncAppsflyerDataTime() {
        SystemConfig conf = getSystemConfig("last_sync_appsflyer_time");
        if (conf == null) {
            conf = new SystemConfig();
            conf.setName("last_sync_appsflyer_time");
            conf.setIntValue1(0);
            this.create(conf);
            return 0;
        } else {
            return conf.getIntValue1();
        }
    }

    public void setLastSyncAppsflyerDataTime(int time) {
        SystemConfig conf = getSystemConfig("last_sync_appsflyer_time");
        if (conf != null) {
            conf.setIntValue1(time);
            this.update(conf);
        }
    }

    public int getLastSyncTalkingDataTime() {
        SystemConfig conf = getSystemConfig("last_sync_talking_time");
        if (conf == null) {
            conf = new SystemConfig();
            conf.setName("last_sync_talking_time");
            conf.setIntValue1(0);
            this.create(conf);
            return 0;
        } else {
            return conf.getIntValue1();
        }
    }

    public void setLastSyncTalkingDataTime(int time) {
        SystemConfig conf = getSystemConfig("last_sync_talking_time");
        if (conf != null) {
            conf.setIntValue1(time);
            this.update(conf);
        }
    }

    public SystemConfig getRandomTaskCycle() {
        SystemConfig conf = getSystemConfig(randomTaskCycle);
        return conf;
    }

    public SystemConfig createRandomTaskCycle() {
        SystemConfig conf = getSystemConfig(randomTaskCycle);
        if (conf == null) {
            conf = new SystemConfig();
            conf.setName(randomTaskCycle);
            int currentTime = Time.nowInt();
            conf.setIntValue1(currentTime - currentTime % (3600 * 24));
            this.create(conf);
        }
        return conf;
    }

    public void updateRandomTaskCycle(SystemConfig conf) {
        this.update(conf);
    }

    public int getGlobalSystemMailSyncMaxTime() {
        SystemConfig conf = getSystemConfig("global_sys_mail_sync_time");
        if (conf == null) {
            conf = new SystemConfig();
            conf.setName("global_sys_mail_sync_time");
            conf.setIntValue1(0);
        }
        return conf.getIntValue1();
    }

    public void setGlobalSystemMailSyncTime(int time) {
        SystemConfig conf = getSystemConfig("global_sys_mail_sync_time");
        if (conf == null) {
            conf = new SystemConfig();
            conf.setName("global_sys_mail_sync_time");
            conf.setIntValue1(time);
            this.create(conf);
        } else {
            conf.setIntValue1(time);
            this.update(conf);
        }
    }

    public List<Long> getCusomPushNotificationList() {
        SystemConfig conf = getSystemConfig("cusom_push_id");
        if (conf == null) {
            conf = new SystemConfig();
            conf.setName("cusom_push_id");
            conf.setStringValue1("");

        }
        return GameUtility.splitAsLongList(conf.getStringValue1(), ",");
    }

    public void setCusomPushNotificationList(List<Long> pushList) {
        SystemConfig conf = getSystemConfig("cusom_push_id");
        if (conf == null) {
            conf = new SystemConfig();
            conf.setName("cusom_push_id");
            conf.setStringValue1(GameUtility.convertListToString(pushList));
            this.create(conf);
        } else {
            conf.setStringValue1(GameUtility.convertListToString(pushList));
            this.update(conf);
        }
    }

    public boolean isTDEndlessOpen() {
        SystemConfig conf = getSystemConfig("is_td_endless_open");
        return conf == null || conf.getIntValue1() == 1;
    }

    public boolean isOpeningCG() {
        SystemConfig conf = getSystemConfig("opening_cg");
        return conf != null && conf.getIntValue1() == 1;
    }

    public boolean isCityWarOpen() {
        SystemConfig conf = getSystemConfig("is_city_war_open");
        return conf != null && conf.getIntValue1() == 1;
    }
    
    public boolean isCityWarABTest() {
        SystemConfig conf = getSystemConfig("is_city_war_open");
        return conf != null && conf.getIntValue1() == 2;
    }
    
    public boolean isZombiePetOpen() {
        SystemConfig conf = getSystemConfig("is_zombie_open");
        return conf == null || conf.getIntValue1() == 1;
    }
    
    public boolean isZombiePetABTest() {
        SystemConfig conf = getSystemConfig("is_zombie_open");
        return conf != null && conf.getIntValue1() == 2;
    }


    public boolean isAllianceAIInviteOpen() {
        SystemConfig conf = getSystemConfig("is_alli_ai_invite_open");
        return conf != null && conf.getIntValue1() == 1;
    }
    
    public boolean isAdditiveScene(long userId) {
        SystemConfig conf = getSystemConfig("is_additive_scene");
        if (conf == null) {
            return true;
        } else if (conf.getIntValue1() == 1) {
            return true;
        } else if (conf.getIntValue1() == 2) {
            return userId % 2 == 1;
        } else {
            return false;
        }
    }

    public boolean enableDownloadSound(long userId) {
        SystemConfig conf = getSystemConfigWithCache("enable_download_sound");
        return conf == null || conf.getIntValue1() == 1;
    }

    public boolean isAllianceBossOpen() {//为了怕出问题，加了数据库参数控制，只开放少数服务器，后来测试完成以后就默认都打开了
        return true;
        //        SystemConfig conf = getSystemConfig("open_alliance_boss");
        //        return conf != null && conf.getIntValue1() != 0;
    }
    
    public boolean isAppNameServiceOpen() {
        SystemConfig conf = getSystemConfig("is_appname_service_open"); //多开的appname检查，开启后，会检查渠道名和包名是否匹配
        return conf == null || conf.getIntValue1() == 1;
    }

    /**
     * 当前服务器是否开启客户端blackUI
     * @return true：开着，false：没开
     */
    public boolean isBlackUIOpen() {
        SystemConfig conf = getSystemConfig("is_black_ui_open");
        return conf != null && conf.getIntValue1() == 1;
    }

    /**
     * 当前服务器是否开启客户端大地图内存池
     *
     * @return true：开着，false：没开
     */
    public boolean isLargeMapMemeryPoolOpen() {
        SystemConfig conf = getSystemConfig("is_large_map_memory_pool_open");
        return conf == null || conf.getIntValue1() == 1;
    }

    /**
     * 获取测试状态的默认上一期的层级数,一般测试服需要设置,正式服不需要设置
     *
     * @return
     */
    public int getDungeonDefaultLayer() {
        SystemConfig conf = getSystemConfig("default_dungeon_layer_when_last_period_none");
        return conf != null ? conf.getIntValue1() : 0;
    }


    public Integer getTkCheckSecond() {
        SystemConfig conf = getSystemConfig("tk_check_interval");
        return conf != null ? conf.getIntValue1() : null;
    }

    /**
     * 设置地牢自动刷新排行榜的间隔时间,默认10S
     *
     * @return
     */
    public int getDungeonLoadRangingIntervalSecond() {
        SystemConfig conf = getSystemConfig("dungeon_load_rank_interval");
        return conf != null ? conf.getIntValue1() : 10;
    }

    /**
     * 设
     *
     * @return
     */
    public int getDungeonExplorerRankCacheNum() {
        SystemConfig conf = getSystemConfig("dungeon_rank_cache_num");
        return conf != null ? conf.getIntValue1() : DungeonExplorerActivityManager.CURRENT_ACTIVITY_CACHE_RANK_COUNT;
    }

    /**
     * 设置赛车自动刷新排行榜的间隔时间
     *
     * @return
     */
    public int getTeamRacingLoadRangingIntervalSecond() {
        SystemConfig conf = getSystemConfig("team_racing_load_rank_interval");
        return conf != null ? conf.getIntValue1() : 10;
    }

    /**
     * 设置赛车刷新跨服组队的时间间隔
     *
     * @return
     */
    public int getTeamRacingLoadCrossTeamIntervalSecond() {
        SystemConfig conf = getSystemConfig("team_racing_load_cross_team_interval");
        return conf != null ? conf.getIntValue1() : 30;
    }

    /**
     * 设置赛车刷新本服组队的时间间隔
     *
     * @return
     */
    public int getTeamRacingLoadLocalTeamIntervalSecond() {
        SystemConfig conf = getSystemConfig("team_racing_load_local_team_interval");
        return conf != null ? conf.getIntValue1() : 10;
    }

    public int getTeamRacingLoadFaultTolerant() {
        SystemConfig conf = getSystemConfig("team_racing_load_fault_tolerant_value");
        return conf != null ? conf.getIntValue1() : 500;
    }

    /**
     * 设置赛车load跨服数据打开关闭
     *
     * @return true:打开.false关闭
     */
    public boolean getTeamRacingLoadCrossTeamOnAndOff() {
        SystemConfig conf = getSystemConfig("team_racing_load_cross_team");
        if (conf == null) {
            return true;
        }
        return conf.getIntValue1() == 1;
    }

    /**
     * @return
     */
    public boolean getTeamRacingCheckScoreONOFF() {
        SystemConfig conf = getSystemConfig("team_racing_check_score");
        if (conf == null) {
            return true;
        }
        return conf.getIntValue1() == 1;
    }

    /**
     * 控制客户端是否启用战斗录像非场景化
     *
     * @return
     */
    public boolean isBattleReplayGo() {
        SystemConfig conf = getSystemConfig("battle_replay_go");
        return conf == null || conf.getIntValue1() == 1;
    }

    /**
     * 判断无尽塔防的处理逻辑的内容
     * @return 数据设置为打开时返回true
     */
    public boolean isEndLessTechCheckOnOFF() {
        SystemConfig conf = getSystemConfig("endless_tech_check_onoff");
        if (conf == null) {
            return true;
        }
        return conf == null || (conf != null && conf.getIntValue1() == 1);
    }

    /**
     * 判断无尽塔防client-server限额值
     * @return 限定大于这个值时会执行抛异常，玩家表现为掉线
     */
    public int clientLArgeServerIntervalValue() {
        SystemConfig conf = getSystemConfig("endless_tower_client_server_interval");
        if (conf == null) {
            return 999;
        }
        return conf == null ? Integer.MAX_VALUE : conf.getIntValue1();
    }
    
    /**
     * 客户端是否登录时播放CG
     * @return
     */
    public boolean isLoginCG() {
        SystemConfig conf = getSystemConfig("login_cg");
        return conf != null && conf.getIntValue1() == 1;
    }
    
    public void setServerLoopOpenTime() {
        ScheduleEventManager.instance.submit(new ScheduleEvent() {

            @Override
            public void exec() {
                int openServerTime = ActivityConfManager.instance.getServerLoopOpenTime();
                SystemConfig conf = getSystemConfig(serverOpenTime);
                if (conf == null) {
                    conf = new SystemConfig();
                    conf.setName(serverOpenTime);
                    conf.setIntValue1(openServerTime);
                    create(conf);
                } else {
                    conf.setIntValue1(openServerTime);
                    update(conf);
                }
            }

            @Override
            public String getId() {
                return "setServerLoopOpenTime";
            }
        });
    }
    
    public boolean doGoogleCloudTranslate(long userId) {
        long now = Time.nowLong();
        SystemConfig conf = getSystemConfig(googleCloudTranslate);
        if (conf == null) {
            conf = new SystemConfig();
            conf.setName(googleCloudTranslate);
            conf.setLongValue1(now);
            conf.setIntValue1(0);
            this.create(conf);
        }
        if (!Time.isSameDay(now, conf.getLongValue1())) {
            conf.setIntValue1(0);
            conf.setLongValue1(now);
            this.update(conf);
        }
        if (conf.getIntValue1() < CamelCloudTranslator.instance.getApiCount()) {
            conf.setIntValue1(conf.getIntValue1() + 1);
            this.update(conf);
            return true;
        }
        return false;
    }

    public boolean isStageTaskUpdateOpen() {
        SystemConfig conf = getSystemConfig("stage_task_update_open");
        return conf != null && conf.getIntValue1() == 1;
    }
    
    
    public int getStageTaskVersion() {
        SystemConfig conf = getSystemConfig("stage_task_version");
        if(conf != null){
            return conf.getIntValue1();
        }
        return 0;
    }
    
    public void updateStageTaskVersion() {
        SystemConfig conf = getSystemConfig("stage_task_version");
        if (conf == null) {
            conf = new SystemConfig();
            conf.setName("stage_task_version");
            conf.setLongValue1(Time.nowLong());
            conf.setIntValue1(1);
            this.create(conf);
        }else{
            conf.setIntValue1(1);
            this.update(conf);
        }
    }
    
    public boolean isStageTaskInitNewOpen() {
        SystemConfig conf = getSystemConfig("stage_task_init_new_open");
        return conf != null && conf.getIntValue1() == 1;
    }
    
    public int getStageTaskInitNewVersion() {
        SystemConfig conf = getSystemConfig("stage_task_init_new_version");
        if(conf != null){
            return conf.getIntValue1();
        }
        return 0;
    }
    
    public void updateStageTaskInitNewVersion() {
        SystemConfig conf = getSystemConfig("stage_task_init_new_version");
        if (conf == null) {
            conf = new SystemConfig();
            conf.setName("stage_task_init_new_version");
            conf.setLongValue1(Time.nowLong());
            conf.setIntValue1(1);
            this.create(conf);
        }else{
            conf.setIntValue1(1);
            this.update(conf);
        }
    }

    public Boolean isCheckEmulator() {
        SystemConfig conf = getSystemConfig("check_emulator");
        if (conf == null) {
            return true;
        } else {
            return conf.getIntValue1() == 1;
        }
    }

    public int getMessageAuditMethod() {
        SystemConfig conf = getSystemConfig("message_audit_method");
        return conf != null ? conf.getIntValue1() : 0; // 字段不存在的话默认智滤宝过滤关闭
    }
    
    public void setMessageAuditMethod(int value) {
        SystemConfig conf = getSystemConfig("message_audit_method");
        if (conf == null) {
            conf = new SystemConfig();
            conf.setName("message_audit_method");
            conf.setIntValue1(value);
            this.create(conf);
        } else {
            conf.setIntValue1(value);
            this.update(conf);
        }
    }
    
    public int getMessageAuditTimeoutDuration() {
        SystemConfig conf = getSystemConfig("message_audit_timeout_duration");
        return conf != null ? conf.getIntValue1() : 300; // 字段不存在的话默认300秒
    }
    
    public int getMessageAuditTimeoutRestart() {
        SystemConfig conf = getSystemConfig("message_audit_timeout_restart");
        return conf != null ? conf.getIntValue1() : 600; // 字段不存在的话默认600秒
    }
    
    public int getMessageAuditTimeoutCount() {
        SystemConfig conf = getSystemConfig("message_audit_timeout_count");
        return conf != null ? conf.getIntValue1() : 10; // 字段不存在的话默认10次
    }
    
    public long getMessageAuditSlowMilliSecond() {
        SystemConfig conf = getSystemConfig("message_audit_slow_milli_second");
        return conf != null ? conf.getLongValue1() : 1000; // 字段不存在的话默认1000毫秒
    }
    
    public long getMessageAuditErrorMilliSecond() {
        SystemConfig conf = getSystemConfig("message_audit_error_milli_second");
        return conf != null ? conf.getLongValue1() : 3000; // 字段不存在的话默认3000毫秒
    }
    /**
     * 个人宣言和联盟宣言审核标志位
     */
    public boolean isManualAuditOpen() {
        SystemConfig conf = getSystemConfigWithCache("manual_audit_open");
        return conf == null || conf.getIntValue1() == 1;
    }
    
    public boolean canClearSpecialRewardMail() {
        SystemConfig conf = getSystemConfig("clear_special_reward_mail");
        return conf == null || conf.getIntValue1() == 1;
    }

    /**
     * 验证码机制开关
     */
    public boolean enableAntiBotCaptcha() {
        SystemConfig conf = getSystemConfigWithCache("anti_bot_captcha");
        return conf == null || conf.getIntValue1() == 1;
    }

    /**
     * 是否记录时空跨服调用相关的时间消耗
     * 
     * @return
     */
    public boolean isLogCrossMessageTime() {
        SystemConfig conf = getSystemConfigWithCache("log_cross_message_time");
        return conf == null || conf.getIntValue1() == 1;
    }

    /**
     * 记录时空相关跨服调用消息内容
     * 
     * @return
     */
    public boolean isLogCrossMessageTimeData() {
        SystemConfig conf = getSystemConfigWithCache("log_cross_message_data");
        return conf != null && conf.getIntValue1() == 1;
    }

    /**
     * 是否记录schedule event执行记录
     * @return
     */
    public boolean isLogScheduleEventTime() {
        SystemConfig conf = getSystemConfigWithCache("log_schedule_event_time");
        return conf != null && conf.getIntValue1() == 1;
    }

    public boolean isLogDBOperation() {
        SystemConfig conf = getSystemConfigWithCache("log_db_operation");
        return conf != null && conf.getIntValue1() == 1;
    }

    public boolean isLogDBOperationDetail(String contextName) {
        if (!ConstantConfig.is_allow_test_api || contextName == null) {
            return false;
        }
        SystemConfig conf = getSystemConfigWithCache("log_db_operation_detail_name");
        return conf != null && contextName.equalsIgnoreCase(conf.getStringValue1());
    }

    /**
     * 
     * 在秘境里面启动Java战斗引擎计算
     * @return
     */
    public boolean isOpenJavaBattleEngineInAlliancePve() {
        SystemConfig conf = getSystemConfigWithCache("enable_java_battle_engine_alliance_pve");
        return conf == null || conf.getIntValue1() == 1;
    }

    /**
     * 在游戏服普通PvE战斗中使用Java战斗引擎
     * 
     * @return
     */
    public boolean isOpenJavaBattleEngineInNormalPvE() {
        SystemConfig conf = getSystemConfigWithCache("enable_java_battle_engine_normal_pve");
        return conf == null || conf.getIntValue1() == 1;
    }

    /**
     * 在游戏服普通PvP战斗中使用Java战斗引擎
     * 
     * @return
     */
    public boolean isOpenJavaBattleEngineInNormalPvP() {
        SystemConfig conf = getSystemConfigWithCache("enable_java_battle_engine_normal_pvp");
        return conf == null || conf.getIntValue1() == 1;
    }

    /**
     * 是否在服务器环境打开Java/Lua战斗引擎计算校验
     * @return
     */
    public boolean enableDebugBattleEngineTest() {
        if (ConstantConfig.is_allow_gm_api) {
            SystemConfig conf = getSystemConfigWithCache("enable_debug_battle_engine_test");
            return conf != null && conf.getIntValue1() == 1;
        } else {
            return false;
        }
    }

    /**
     * 
     * 是否强制转为中文
     * 
     * @return
     */
    public boolean isForceTranslateCN() {
        if (GSService.instance.isCNGroup(ConstantConfig.server_id)) {
            SystemConfig conf = getSystemConfigWithCache("force_translate_cn");
            return conf != null && conf.getIntValue1() == 1;
        } else {
            return false;
        }
    }

    /**
     * 是否强制屏蔽掉非中文玩家的发言
     * 
     * @return
     */
    public boolean isForceForbiddenCN() {
        if (GSService.instance.isCNGroup(ConstantConfig.server_id)) {
            SystemConfig conf = getSystemConfigWithCache("force_forbidden_cn");
            return conf != null && conf.getIntValue1() == 1;
        } else {
            return false;
        }
    }
    
    /**
     * 泰坦皮肤宣传弹版开关
     * @return
     */
    public boolean isOpenTitanSkinPopup() {
        SystemConfig conf = getSystemConfigWithCache("enable_titan_skin_popup");
        return conf != null && conf.getIntValue1() == 1;
    }
    /*赛车活动泰坦女王皮肤的弹窗开关*/
    public boolean isOpenTitanSkinQueenPopup() {
        SystemConfig conf = getSystemConfigWithCache("enable_titan_skin_queen_popup");
        return conf != null && conf.getIntValue1() == 1;
    }

    public Set<Integer> titanAdPopup() {
        SystemConfig conf = getSystemConfigWithCache("titan_ad_popup");
        if (conf == null || StringUtils.isBlank(conf.getStringValue1())) {
            return Sets.newHashSet();
        }
        return GameUtility.convertStringToSet(conf.getStringValue1(), Integer.class);
    }
    
    public boolean isCheckJumpPrologue() {
        SystemConfig conf = getSystemConfigWithCache("jump_prologue");
        if (conf == null) {
            return false;
        } else {
            return conf.getIntValue1() == 1;
        }
    }
    
    /*是否开启战力评估*/
    public boolean isEnablePowerAssess() {
        SystemConfig conf = getSystemConfigWithCache("enable_power_assess");
        return conf == null || conf.getIntValue1() == 1;
    }
    
    public boolean isDebugCrossServerBean(String classSimpleName) {
        SystemConfig conf = getSystemConfigWithCache("debug_cross_server_bean");
        return conf != null && StringUtils.equalsIgnoreCase(conf.getStringValue1(), classSimpleName);
    }

    /**
     * 在迁城的时候修改相关玩家的viewport,从wao开始的历史代码 新的分析发现这个操作是错误，会出现问题
     * 
     * 老的逻辑： 返回true
     * 
     * 新的逻辑：返回false，不修改，经过一段时间测试没有问题，默认采用新逻辑返回false
     * 
     * 
     * @return
     */
    public boolean isMoveCityViewPort() {
        SystemConfig conf = getSystemConfigWithCache("move_city_viewport");
        return conf != null && conf.getIntValue1() == 1;
    }

    public void setServerLoopCloseTime() {
        ScheduleEventManager.instance.submit(new ScheduleEvent() {

            @Override
            public void exec() {
                int closeServerTime = ActivityConfManager.instance.getServerLoopCloseTime();
                SystemConfig conf = getSystemConfig(serverCloseTime);
                if (conf == null) {
                    conf = new SystemConfig();
                    conf.setName(serverCloseTime);
                    conf.setIntValue1(closeServerTime);
                    create(conf);
                } else {
                    conf.setIntValue1(closeServerTime);
                    update(conf);
                }
            }

            @Override
            public String getId() {
                return "setServerLoopCloseTime";
            }
        });
    }

    public boolean isDebugOpen() {
        SystemConfig conf = getSystemConfig("is_debug_open");
        return conf != null && conf.getIntValue1() == 1;
    }
    
    public long getServerMergeTime() {
        SystemConfig conf = getSystemConfig("server_merge_time");
        return conf != null ? conf.getLongValue1() : 0;
    }

    public boolean isAsyncMarchingLine() {
        SystemConfig conf = getSystemConfig("async_marching_line");
        return conf != null && conf.getIntValue1() == 1;
    }
    
    public boolean isAsyncMarchingSoldier() {
        SystemConfig conf = getSystemConfig("async_marching_soldier");
        return conf != null && conf.getIntValue1() == 1;
    }
    
    public int getWorldMissionNewLogicTimestamp() {
        SystemConfig conf = getSystemConfig("world_mission_new_logic");
        if (conf == null) {
            return 0;
        }
        return conf.getIntValue1();
    }

    public boolean isWatchBattleOptimize() {
        SystemConfig conf = getSystemConfig("watch_battle_optimize");
        return conf == null || conf.getIntValue1() == 1;
    }

    /**
     * 2022.01.25 标志位确认可以去掉
     * 
     * @return
     */
    @Deprecated
    public boolean fixAllianceBattleEnemyDefendingTroops() {
        SystemConfig conf = getSystemConfigWithCache("fix_alliance_battle_enemy_defending_troops");
        return conf != null && conf.getIntValue1() == 1;
    }

    public long getNewHeroRecruitTime() {
        SystemConfig conf = getSystemConfig("new_hero_recruit_time");
        return conf != null ? conf.getLongValue1() : 0;
    }

    public int getTutorialIndexStatus() {
        SystemConfig conf = getSystemConfigWithCache("enable_tutorial_index");
        return conf != null ? conf.getIntValue1() : 2;
    }
    
    public Set<String> getNewTutorialCountry() {
        SystemConfig conf = getSystemConfigWithCache("new_tutorial_country");
        if (conf == null || StringUtils.isBlank(conf.getStringValue1())) {
            return Sets.newHashSet();
        }
        return GameUtility.convertStringToStringSet(conf.getStringValue1());
    }
    
    public Set<String> getNewTutorialChannel() {
        SystemConfig conf = getSystemConfigWithCache("new_tutorial_channel");
        if (conf == null || StringUtils.isBlank(conf.getStringValue1())) {
            return Sets.newHashSet();
        }
        return GameUtility.convertStringToStringSet(conf.getStringValue1());
    }
    
    public int getNewServerDays() {
        SystemConfig conf = getSystemConfigWithCache("new_server_days");
        return conf != null ? conf.getIntValue1() : 7;
    }
    
    public int getUserGroupChatLimit() {
        SystemConfig conf = getSystemConfigWithCache("user_group_chat_limit");
        return conf != null ? conf.getIntValue1() : 2;
    }
    
    public int getUserGroupChatSeconds() {
        SystemConfig conf = getSystemConfigWithCache("user_group_chat_seconds");
        return conf != null ? conf.getIntValue1() : 60* 60;
    }
    
    public int getAllianceDailyGroupChatLimit() {
        SystemConfig conf = getSystemConfigWithCache("alliance_daily_group_chat_limit");
        return conf != null ? conf.getIntValue1() : 4;
    }
    
    public int getUserSingleChatSeconds() {
        SystemConfig conf = getSystemConfigWithCache("user_single_chat_seconds");
        return conf != null ? conf.getIntValue1() : 30 * 60;
    }
    
    public int getUserSingleChatLimit() {
        SystemConfig conf = getSystemConfigWithCache("user_single_chat_limit");
        return conf != null ? conf.getIntValue1() : 10;
    }
    
    public int getUserSingleChatBanSeconds() {
        SystemConfig conf = getSystemConfigWithCache("user_single_chat_ban_seconds");
        return conf != null ? conf.getIntValue1() : 24 * 60 * 60;
    }

    /**
     * 检测地图扫描外挂查看地图的间隔，如果两次syncMapData低于这个时间，则开启外挂检查机制
     * 
     * 单位毫秒
     * 
     * @return
     */
    public int getScanBotTimeInterval() {
        SystemConfig conf = getSystemConfigWithCache("scan_bot_time_interval");
        return conf != null ? conf.getIntValue1() : 500;
    }

    /**
     * 地图扫描外挂 扫描地图的次数阈值，如果玩家连续扫描地图次数达到阈值并且平均间隔时间低于scan_bot_time_interval，
     * 则被识别为外挂
     * 
     * @return
     */
    public int getScanBotCountThreshold() {
        SystemConfig conf = getSystemConfigWithCache("scan_bot_count_threshold");
        return conf != null ? conf.getIntValue1() : 50;
    }

    /**
     * 地图扫描外挂 是否自动封禁
     * 
     * @return
     */
    public boolean isScanBotAutoForbidden() {
        SystemConfig conf = getSystemConfigWithCache("scan_bot_auto_forbidden");
        return conf == null || conf.getIntValue1() == 1;
    }

    /**
     * 第二版的地图扫描外挂检测参数
     * 
     * 针对坐标x,y有规律的玩家，确认外挂的平均时间间隔，单位毫秒，如果这个值为0会屏蔽掉这个功能
     * 
     * 期望的参数是30000 (相当于平均间隔30秒，只要x,y有规律也能捕获)
     * 
     * @return
     */
    public int getScanBotV2TimeInterval() {
        SystemConfig conf = getSystemConfigWithCache("scan_bot_v2_time_interval");
        return conf != null ? conf.getIntValue1() : 30000;
    }

    /**
     * 第二版的地图扫描外挂参数
     * 
     * 针对坐标x，y有规律的玩家，确认是否是外挂的连续地图扫描次数阈值
     * 
     * 期望的参数是30
     * 
     * @return
     */
    public int getScanBotV2CountThreshold() {
        SystemConfig conf = getSystemConfigWithCache("scan_bot_v2_count_threshold");
        return conf != null ? conf.getIntValue1() : 30;
    }

    /**
     * 第二版的地图扫描外挂参数，是否开启自动封禁
     * 
     * @return
     */
    public boolean isScanBotV2AutoForbidden() {
        SystemConfig conf = getSystemConfigWithCache("scan_bot_v2_auto_forbidden");
        return conf == null || conf.getIntValue1() == 1;
    }

    /**
     * 第三版的地图扫描外挂检测参数，基于IP来进行范围封禁
     * 
     * 针对坐标x,y有规律的玩家，确认外挂的平均时间间隔，单位毫秒，如果这个值为0会屏蔽掉这个功能
     * 
     * 期望的参数是30000 (相当于平均间隔30秒，只要x,y有规律也能捕获)
     * 
     * @return
     */
    public int getScanBotV3TimeInterval() {
        SystemConfig conf = getSystemConfigWithCache("scan_bot_v3_time_interval");
        return conf != null ? conf.getIntValue1() : 30000;
    }

    /**
     * 第三版的地图扫描外挂参数
     * 
     * 针对坐标x，y有规律的请求，确认来自某个IP是否有可能是外挂的连续地图扫描次数阈值
     * 
     * 期望的参数是50
     * 
     * @return
     */
    public int getScanBotV3CountPerIpThreshold() {
        SystemConfig conf = getSystemConfigWithCache("scan_bot_v3_count_per_ip_threshold");
        return conf != null ? conf.getIntValue1() : 50;
    }

    /**
     * 第三版的地图扫描外挂参数
     * 
     * 针对坐标x，y有规律的请求，在IP有外挂可能性的前提下，确认某个用户是外挂的连续地图扫描次数阈值
     * 
     * 期望的参数是5
     * 
     * @return
     */
    public int getScanBotV3CountPerUserThreshold() {
        SystemConfig conf = getSystemConfigWithCache("scan_bot_v3_count_per_user_threshold");
        return conf != null ? conf.getIntValue1() : 5;
    }

    /**
     * 第三版的地图扫描外挂参数，是否开启自动封禁
     * 
     * @return
     */
    public boolean isScanBotV3AutoForbidden() {
        SystemConfig conf = getSystemConfigWithCache("scan_bot_v3_auto_forbidden");
        return conf == null || conf.getIntValue1() == 1;
    }

    /**
     * 超级大循环结束以后展示的天数
     * 
     * @return
     */
    public int getSuperCycleFinishViewDay() {
        SystemConfig conf = getSystemConfigWithCache("super_cycle_finish_view_day");
        return conf != null ? Math.min(conf.getIntValue1(), 6) : 1; //最多只能展示6天，怕有什么逻辑问题
    }
    
    public Boolean isPlatformBindLoginChannelOpen(String loginChannel,String channel,String userOpenChannels){
    	SystemConfig config = getSystemConfig("bindPlatform_"+loginChannel);
    	if(config == null)
    		return false;
    	if(StringUtil.isNullOrTrimEmpty(config.getStringValue1()))
    		return false;
    	if(StringUtil.isNullOrTrimEmpty(userOpenChannels))
    		return false;
    	List<String> openChannels = GameUtility.convertStringToListString(config.getStringValue1());
    	
    	return openChannels.contains(channel) && userOpenChannels.contains(channel);
    }
    
    public List<String> getOpenedPlatformBindLoginChannels(String loginChannel){
    	List<String> opendLoginChannels = Lists.newArrayList();
    	SystemConfig config = getSystemConfig("bindPlatform_"+loginChannel);
    	if(config != null) {
    		opendLoginChannels = GameUtility.convertStringToListString(config.getStringValue1());
    	}
    	return opendLoginChannels;
    }
    
    /**
     * 是否打开重复订单校验
     * @return
     */
    public boolean isOpenPay3PartyReceiptCheck() {
        SystemConfig conf = getSystemConfigWithCache("enable_pay_3party_receipt");
        return conf == null || conf.getIntValue1() == 1;
    }

    /**
     * 是否打开检查塔防作弊开关
     *
     * @return
     */
    public boolean isOpenTDCheaterDetect() {
        SystemConfig conf = getSystemConfigWithCache("td_cheater_detect");
        return conf != null && conf.getIntValue1() == 1;
    }

    /**
     * 是否打开检查塔防战力变动开关
     *
     * @return
     */
    public boolean isOpenTDTeacPowerDetect() {
        SystemConfig conf = getSystemConfigWithCache("td_cheater_tech_power_detect");
        return conf != null && conf.getIntValue1() == 1;
    }

    /**
     * 是否打开战机开关
     * 默认开启
     */
    public boolean isFighterOpen() {
        SystemConfig conf = getSystemConfigWithCache("td_fighter_open");
        return conf == null || conf.getIntValue1() == 1;
    }

    /**
     * 用于内部测试的参数，去掉所有战斗中的伤亡，方便客户端做性能测试
     * 这个参数
     * @return
     */
    public boolean isNoCasualties() {
        if (ConstantConfig.is_allow_gm_api) {
            SystemConfig conf = getSystemConfigWithCache("no_casualties");
            return conf != null && conf.getIntValue1() == 1;
        } else {
            return false;
        }
    }

    public long getLogOnlineTimeUserId() {
        SystemConfig conf = getSystemConfigWithCache("log_online_time_user_id");
        return conf != null ? conf.getLongValue1() : 0;
    }

    /**
     * 割草作弊校验开关
     * 默认开启
     */
    public boolean isUnrivaledMonthlyCheatCheck() {
        SystemConfig conf = getSystemConfigWithCache("unrivaled_cheat_check");
        return conf == null || conf.getIntValue1() == 1;
    }

    public boolean isTestServer() {
        SystemConfig conf = getSystemConfigWithCache("test_server");
        return conf == null || conf.getIntValue1() == 1;
    }

    /**
     * reward log
     *
     */
    public boolean isRewardLogCombineMode() {
        SystemConfig conf = getSystemConfigWithCache("reward_log_combine_mode");
        return conf != null && conf.getIntValue1() == 1;
    }

    public boolean isEWPrepareAozJumpToWeb() {
        SystemConfig conf = getSystemConfigWithCache("ew_prepare_aoz_jump_web");
        return conf != null && conf.getIntValue1() == 1;
    }

}
