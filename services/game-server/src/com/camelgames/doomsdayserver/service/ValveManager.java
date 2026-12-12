package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GeoIp;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.WashDataSqlEvent;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.camelgames.tools.tuple.Tuple2;
import com.camelgames.tools.tuple.Tuples;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mchange.v2.c3p0.ComboPooledDataSource;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 用来控制功能的开关
 * 
 * 作用:假设新功能上线后出问题,可以立即关闭,不用重启服务器,等下个版本修复
 */
public class ValveManager {

    public static ValveManager instance = new ValveManager();

    /**
     * 虚拟号码段,165,167,170,171
     */
    private List<String> virtualPhone = Lists.newArrayList();

    /**
     * 定时洗数据sql,每分钟执行一次, 英文; 分隔,如果新增sql注意先执行几个服务器看数据库锁的情况,防止发生数据库死锁
     */
    private List<String> washDataSql = Lists.newArrayList();
    
    private int nppa = 0;
    String identityAuthUrl = ""; // 实名认证url
    private int identityAuthLvl = ConfUtil.getDataLevel(1); // 实名认证等级,减1
    private int appleSignIn = 0;
    private boolean isLogRallyRecord = false; // 是否记录集结玩家城堡以及联盟建筑的日志

    private List<String> webPayChannels = Lists.newArrayList();
    private List<String> webPayCountry = Lists.newArrayList();
    private int openDecorate = 0; // 装饰系统开启时间
    private String googleTransUrl = ""; // google翻译
    private boolean isOpenAttackFlagChk;//是否开启打旗校验

    @Deprecated
    private boolean isOpenAttackFlagCityLvChk;//是否开启打旗主城等级验证,位置在战力校验之前,和战力校验是同级检查 2022.10.31此开关逻辑上废弃掉了
    private int destoryIos = 0; // ios删除账号逻辑 1:开启 0:关闭
    private int camelAppgalleryDaiChong = 0; // 0:关闭检查appgallery代充,1:开启检查appgallery代充
    private int httpScript;

    private int logGooglePushError;
    private int openSpaceWarHospital; // 开启时空医院

    private int cnPayRmb = 0;
    List<String> aozCoinExPayChannel = Lists.newArrayList();

    private int stackMonitor; // 0:关闭stackMonitor, >1表示超时的毫秒数
    private long ncovType; // 0:不处理, 1:纯CN 2:所有服
    private long ncovStartTime;
    private long ncovEndTime;
    private List<String> ncovIps = Lists.newArrayList();
    private List<String> ncovCountrys = Lists.newArrayList();
    private Map<String, List<String>> bindPlatformChannel = Maps.newHashMap();
    private List<Integer> titanAdPopup = Lists.newArrayList();
    private List<Integer> fighterSkinAdPopup = Lists.newArrayList();

    private int banIpDuration = 24; // 脚本号Ip禁用时长
    private List<Integer> botV4Params = Lists.newArrayList(); // 脱机脚本参数，同一IP登录账号，建筑操作次数，操作时间间隔，是否开启封禁
    private boolean openCheckNormalUser; // 检测脱机脚本用户
    private boolean openCheckNormalUserV2; // 检测脱机脚本用户
    private int refreshNormalUserTime; // 客户端刷新token间隔
    private int detectNoramlUserTime; // 服务器探测token间隔
    private boolean openBanOfflineUser; // 自动封禁脱机脚本用户开关
    private boolean openCheckSession = false; // 开启检测session
    private long trustDeviceTime = 0;
    private List<String> trustDeviceChannel = Lists.newArrayList();
    private long trustCityTime = 0;
    private int checkPaymentOrder = 0;
    private boolean checkPurchaseTime;
    private List<Integer> checkInCityWar = Lists.newArrayList(); // 战斗中校验分数,战斗结束校验总分,战斗结束校验杀敌,战斗结束校验属性
    private List<String> jailBreak = Lists.newArrayList();
    private String osArch = "";
    private int openUnrivaledCheck = 0;
    private int checkSimulatorUser = 0;
    private boolean closeAutocommit = false;
    private String bindPhoneUrl = ""; // 手机号绑定不走海外的地址

    private boolean donateAsync = false; // 联盟捐献异步操作开关

    private int destroyGoogle = 0; // google删除账号逻辑 1:开启 0:关闭
    private Map<String, Integer> newTutorialChannel = Maps.newHashMap();
    private boolean thumbnailShowAllCity = false;
    private List<Integer> showItemRateLan = Lists.newArrayList();
    private List<Integer> showActItemRateLan = Lists.newArrayList();
    private boolean checkAllianceTerritory = false;
    boolean optLoadUser = false;
    
    public void onBootstrap() {
        loadFromDb();

        ScheduleEventManager.instance.submitWithFixedDelay(new ScheduleEvent() {
            @Override
            public void exec() {
                loadFromDb();
            }

            @Override
            public String getId() {
                return "ValveManager";
            }
        }, Time.Second * 30, Time.Second * 5);

        ScheduleEventManager.instance.submitWithFixedDelay(new WashDataSqlEvent(), Time.Minute, Time.Minute);
    }

    private void loadFromDb() {
        List<String> newVirtualPhone = Lists.newArrayList();
        List<String> newWashDataSql = Lists.newArrayList();
        List<String> webPayChannels = Lists.newArrayList();
        List<String> webPayCountry = Lists.newArrayList();
        List<Map> resultItems = GameStorageManager.getInstance().getActivityDBTool().getList("select * from server_valve where server_id=" + ConstantConfig.server_id, new Object[] {});
        int nppa = 0;
        String identityAuthUrl = "";
        int identityAuthLvl = ConfUtil.getDataLevel(1);
        int appleSignIn = 0;
        boolean isLogRallyRecord = false;
        int openDecorate = 0;
        String googleTransUrl = "";
        boolean openAttackFlagChk = false;
        boolean openAttsclFlagCityLvChk = false;
        boolean isTowerElvesOpen = false;
        int destoryIos = 0;
        int camel_appgallery_dai_chong = 0;
        int http_script=0;
        int log_google_push_error = 0;
        int open_space_war_hospital = 1;
        int cn_pay_rmb = 0;
        int stack_monitor = 0;
        List<String> aozCoinExChannel = Lists.newArrayList();
        long ncovType = 0;
        long ncovStartTime = 0;
        long ncovEndTime = 0;
        List<String> ncovIps = Lists.newArrayList();
        List<String> ncovCountrys = Lists.newArrayList();
        Map<String, List<String>> bind_platform_channel = Maps.newHashMap();
        List<Integer> titan_ad_popup = Lists.newArrayList();
        List<Integer> fighterSkinPopup = Lists.newArrayList();
        List<Integer> botV4Params = Lists.newArrayList();
        int banIpDuration = 24;
        boolean openCheckNormalUser = false;
        boolean openCheckNormalUserV2 = false;
        int refreshNormalUserTime = 10;
        int detectNormalUserTime = 15;
        boolean openBanOfflineUser = false;
        boolean openCheckSession = false; // 开启检测session
        long trust_device_time = 0;
        List<String> trust_device_channel = Lists.newArrayList();
        long trust_city_time = 0;
        int check_payment_order = 0;
        boolean check_purchase_time = false;
        List<Integer> check_inCityWar = Lists.newArrayList();
        List<String> jailBreak = Lists.newArrayList();
        String os_arch = "";
        int open_unrivaled_check = 0;
        int check_simulator_user = 0;
        boolean close_autocommit = false;
        String bindPhoneUrl = "";
        boolean donate_async = false;
        int destroyGoogle = 0;
        Map<String, Integer> new_tutorial_channel = Maps.newHashMap();
        boolean thumbnail_show_all = false;
        Set<Integer> showItemRateLan = Sets.newHashSet();
        Set<Integer> showActItemRateLan = Sets.newHashSet();
        boolean check_alli_ter = false;
        boolean optLoadUser = false;

        for (Map row : resultItems) {
            newVirtualPhone = StringUtil.split(row.get("virtual_phone").toString(), ",", true);
            newWashDataSql = StringUtil.split(row.get("wash_data_sql").toString(), ";", true);
            nppa = ((Number) row.get("nppa")).intValue();
            identityAuthUrl = row.get("identity_auth_url").toString();
            identityAuthLvl = ConfUtil.getDataLevel(((Number) row.get("identity_auth_lvl")).intValue());
            appleSignIn = ((Number) row.get("apple_sign_in")).intValue();
            webPayChannels = StringUtil.split(row.get("web_pay_channel").toString(), ",", true);
            webPayCountry = StringUtil.split(row.get("web_pay_country").toString(), ",", true);

            isLogRallyRecord = ((Number) row.get("is_log_rally_record")).intValue() > 0;
            openDecorate = ((Number) row.get("open_deco")).intValue();
            googleTransUrl = row.get("google_trans_url").toString();
            openAttackFlagChk = ((Number)row.get("is_open_attack_flag")).intValue() > 0;
            openAttsclFlagCityLvChk = ((Number)row.get("is_open_attack_flag_city_lv")).intValue() > 0;
            destoryIos = ((Number) row.get("destory_ios")).intValue();
            camel_appgallery_dai_chong = ((Number) row.get("camel_appgallery_dai_chong")).intValue();
            http_script = ((Number) row.get("http_script")).intValue();
            log_google_push_error = ((Number) row.get("log_google_push_error")).intValue();
            open_space_war_hospital = ((Number) row.getOrDefault("open_space_war_hospital", 1)).intValue();
            cn_pay_rmb = ((Number) row.get("cn_pay_rmb")).intValue();
            aozCoinExChannel = StringUtil.split(row.get("aoz_coin_ex_pay_channel").toString(), ",", true);
            stack_monitor = ((Number) row.get("stack_monitor")).intValue();
            ncovType = ((Number) row.get("ncov_type")).longValue();
            ncovStartTime = ((Number) row.get("ncov_start_time")).longValue();
            ncovEndTime = ((Number) row.get("ncov_end_time")).longValue();
            ncovIps = StringUtil.split(row.get("ncov_ips").toString(), ",", true);
            ncovCountrys = StringUtil.split(row.get("ncov_countrys").toString(), ",", true);
            bind_platform_channel = convertPlatform(row.get("bind_platform_channel").toString());
            titan_ad_popup = GameUtility.convertStringToList(row.get("titan_ad_popup").toString(), Integer.class);
            fighterSkinPopup = GameUtility.convertStringToList(row.get("fighter_skin_ad_popup").toString(), Integer.class);
            botV4Params = GameUtility.convertStringToList(row.get("bot_v4_params").toString(), Integer.class);
            banIpDuration = ((Number) row.get("ban_ip_duration")).intValue();
            openCheckNormalUser = ((Number)row.get("open_check_normal_user")).intValue() > 0;
            openCheckNormalUserV2 = ((Number)row.get("open_check_normal_user_v2")).intValue() > 0;
            refreshNormalUserTime = ((Number) row.get("refresh_normal_user_time")).intValue();
            detectNormalUserTime = ((Number) row.get("detect_normal_user_time")).intValue();
            openBanOfflineUser = ((Number)row.get("open_ban_offline_user")).intValue() > 0;
            openCheckSession = ((Number) row.get("open_check_session")).intValue() > 0;
            trust_device_time = ((Number) row.get("trust_device_time")).longValue();
            trust_device_channel = StringUtil.split(row.get("trust_device_channel").toString(), ",", true);
            trust_city_time = ((Number) row.get("trust_city_time")).longValue();
            check_payment_order = ((Number) row.get("check_payment_order")).intValue();
            check_purchase_time = ((Number) row.get("check_purchase_time")).intValue() == 1;
            check_inCityWar = GameUtility.convertStringToList(row.get("incitywar_check").toString(), Integer.class);
            jailBreak = Lists.newArrayList(row.get("jail_break").toString().split(";"));
            os_arch = row.get("os_arch").toString();
            open_unrivaled_check = ((Number) row.get("open_unrivaled_check")).intValue();
            check_simulator_user = ((Number) row.get("check_simulator_user")).intValue();
            close_autocommit = ((Number) row.get("close_autocommit")).intValue() == 1;
            bindPhoneUrl = row.get("bind_phone_url").toString();
            donate_async = ((Number) row.get("donate_async")).intValue() == 1;
            destroyGoogle = ((Number) row.get("destory_google")).intValue();
            new_tutorial_channel = convertNewTutorialChannel(row.get("new_tutorial_channel").toString());
            thumbnail_show_all = ((Number) row.get("thumbnail_show_all")).intValue() == 1;
            showItemRateLan = GameUtility.convertStringToSet(row.get("show_item_rate").toString(), Integer.TYPE);
            showActItemRateLan = GameUtility.convertStringToSet(row.get("show_act_item_rate").toString(), Integer.TYPE);
            check_alli_ter = ((Number) row.get("check_alli_ter")).intValue() == 1;
            optLoadUser = ((Number) row.get("opt_load_user")).intValue() == 1;
        }
        this.virtualPhone = newVirtualPhone;
        this.washDataSql = newWashDataSql;
        this.nppa = nppa;
        this.identityAuthUrl = identityAuthUrl;
        this.identityAuthLvl = identityAuthLvl;
        this.appleSignIn = appleSignIn;
        this.webPayChannels = webPayChannels;
        this.webPayCountry = webPayCountry;

        this.isLogRallyRecord = isLogRallyRecord;
        this.openDecorate = openDecorate;
        this.googleTransUrl = googleTransUrl;
        this.isOpenAttackFlagChk =  openAttackFlagChk;
        this.isOpenAttackFlagCityLvChk = openAttsclFlagCityLvChk;
        this.destoryIos = destoryIos;
        this.camelAppgalleryDaiChong = camel_appgallery_dai_chong;
        this.httpScript = http_script;
        this.logGooglePushError = log_google_push_error;
        this.openSpaceWarHospital = open_space_war_hospital;
        this.cnPayRmb = cn_pay_rmb;
        this.aozCoinExPayChannel = aozCoinExChannel;
        this.stackMonitor = stack_monitor;
        this.ncovType = ncovType;
        this.ncovStartTime = ncovStartTime;
        this.ncovEndTime = ncovEndTime;
        this.ncovIps = ncovIps;
        this.ncovCountrys = ncovCountrys;
        this.bindPlatformChannel = bind_platform_channel;
        this.titanAdPopup = titan_ad_popup;
        this.fighterSkinAdPopup = fighterSkinPopup;
        this.botV4Params = botV4Params;
        this.banIpDuration = banIpDuration;
        this.openCheckNormalUser = openCheckNormalUser;
        this.openCheckNormalUserV2 = openCheckNormalUserV2;
        this.refreshNormalUserTime = refreshNormalUserTime;
        this.detectNoramlUserTime = detectNormalUserTime;
        this.openBanOfflineUser = openBanOfflineUser;
        this.openCheckSession = openCheckSession;
        this.trustDeviceTime = trust_device_time;
        this.trustDeviceChannel = trust_device_channel;
        this.trustCityTime = trust_city_time;
        this.checkPaymentOrder = check_payment_order;
        this.checkPurchaseTime = check_purchase_time;
        this.checkInCityWar = check_inCityWar;
        this.jailBreak = jailBreak;
        this.osArch = os_arch;
        this.openUnrivaledCheck = open_unrivaled_check;
        this.checkSimulatorUser = check_simulator_user;
        this.setCloseAutocommit(close_autocommit);
        this.bindPhoneUrl = bindPhoneUrl;
        this.donateAsync = donate_async;
        this.destroyGoogle = destroyGoogle;
        this.newTutorialChannel = new_tutorial_channel;
        this.thumbnailShowAllCity = thumbnail_show_all;
        this.showItemRateLan = Lists.newArrayList(showItemRateLan);
        this.showActItemRateLan = Lists.newArrayList(showActItemRateLan);
        this.checkAllianceTerritory = check_alli_ter;
        this.optLoadUser = optLoadUser;
    }

    private Map<String, List<String>> convertPlatform(String str) {
        Map<String, List<String>> map = Maps.newHashMap();
        if (Strings.isNullOrEmpty(str)) {
            return map;
        }
        String[] strArr = str.trim().split(";");
        for (String s : strArr) {
            String[] cArr = s.trim().split(",");
            String platform = cArr[0];
            List<String> lst = Lists.newArrayList();
            for (int i = 1; i < cArr.length; i++) {
                lst.add(cArr[i]);
            }
            map.put(platform, lst);
        }
        return map;
    }

    public void check2019nCoV(UserInfo user) {
        long now = Time.nowLong();
        if (user.isLocalUser() && this.ncovStartTime <= now && now <= this.ncovEndTime) {
            RequestContext.setErrorTextLang(user.getLanguage());
            if (this.ncovType == 1) {
                if (user.isCNClient() || user.isDev()) {
                    throw RPCExceptions.error(RPCErrorType.ErrorCustomCommon3012);
                }
                this.ncovCountrys.forEach(l -> {
                    if (l.equalsIgnoreCase(user.getCountryCode())) {
                        throw RPCExceptions.error(RPCErrorType.ErrorCustomCommon3012);
                    }
                });
                String ip = AccountExtService.instance.getUserIp(user.getId());
                this.ncovIps.forEach(l -> {
                    if (GeoIp.instance.isFromCountry(ip, l)) {
                        throw RPCExceptions.error(RPCErrorType.ErrorCustomCommon3012);
                    }
                });
            }
            if (this.ncovType == 2) {
                throw RPCExceptions.error(RPCErrorType.ErrorCustomCommon3012);
            }
        }
    }

    public String getNcovLeftTime() {
        int total = (int) (Math.max(0, ncovEndTime - Time.nowLong()) / Time.Second);
        int day = total / (60 * 60 * 24);// 换成天
        int hour = (total - (60 * 60 * 24 * day)) / 3600;
        int minute = (total - 60 * 60 * 24 * day - 3600 * hour) / 60;
        int second = total - 60 * 60 * 24 * day - 3600 * hour - 60 * minute;
        if (day > 0) {
            return day + "d " + hour + ":" + minute + ":" + second;
        } else {
            return hour + ":" + minute + ":" + second;
        }
    }

    public List<String> getWashDataSql() {
        return washDataSql;
    }
    
    /**
     * Nppa中宣部实名认证接口 0:关闭 1:打开
     */
    public boolean openNppa() {
        return this.nppa > 0;
    }

    public String getBindIdCardUrl() {
        return Strings.isNullOrEmpty(this.identityAuthUrl) ? null : this.identityAuthUrl;
    }
    
    public int getIdentityAuthLvl() {
        return identityAuthLvl;
    }

    public int getAppleSignIn() {
        return appleSignIn;
    }

    public List<String> getWebPayChannels() {
        return webPayChannels;
    }

    public List<String> getWebPayCountry() {
        return webPayCountry;
    }
    

    public boolean isLogRallyRecord() {
        return this.isLogRallyRecord;
    }

    public int getOpenDecorate() {
        return this.openDecorate;
    }

    public String getGoogleTransUrl() {
        return googleTransUrl;
    }

    public boolean isOpenAttackFlagChk() {
        return isOpenAttackFlagChk;
    }

    public boolean isOpenAttackFlagCityLvChk() {
        return isOpenAttackFlagCityLvChk;
    }

    public boolean isOpenDestoryIos(UserInfo user) {
        return this.destoryIos > 0 && (user.isLoginChannelContainIOS() || user.isDev());
    }

    public boolean isOpenCamelAppGalleryDaiChong() {
        return this.camelAppgalleryDaiChong > 0;
    }

    public int getHttpScript() {
        return this.httpScript;
    }

    public int getLogGooglePushError() {
        return this.logGooglePushError;
    }

    public boolean isOpenSpaceWarHospital() {
        return this.openSpaceWarHospital == 1;
    }

    public int getCnPayRmb() {
        return cnPayRmb;
    }

    public List<String> getAozCoinExPayChannel() {
        return aozCoinExPayChannel;
    }

    public int getStackMonitor() {
        return stackMonitor;
    }

    public boolean isPlatformBindLoginChannelOpen(String loginChannel, String channel, String userOpenChannels) {
        if (!bindPlatformChannel.containsKey(loginChannel)) {
            return false;
        }
        if (StringUtil.isNullOrTrimEmpty(userOpenChannels)) {
            return false;
        }
        List<String> channels = bindPlatformChannel.get(loginChannel);
        return channels.contains(channel) && userOpenChannels.contains(channel);
    }

    public List<String> getOpenedPlatformBindLoginChannels(String loginChannel) {
        if (!bindPlatformChannel.containsKey(loginChannel)) {
            return Lists.newArrayList();
        }
        return bindPlatformChannel.get(loginChannel);
    }

    public List<Integer> getTitanAdPopup() {
        return titanAdPopup;
    }

    public List<Integer> getFighterSkinAdPopup() {
        return fighterSkinAdPopup;
    }

    public List<Integer> getBotV4Params() {
        return botV4Params;
    }

    /**
     * 脚本号Ip的禁用时长
     */
    public int getBanIpDuration() {
        return banIpDuration;
    }

    public boolean isOpenCheckNormalUser() {
        return openCheckNormalUser;
    }

    public boolean isOpenCheckNormalUserV2() {
        return openCheckNormalUserV2;
    }

    public int getRefreshNormalUserTime() {
        return refreshNormalUserTime;
    }

    public int getDetectNoramlUserTime() {
        return detectNoramlUserTime;
    }

    public boolean isOpenBanOfflineUser() {
        return openBanOfflineUser;
    }

    public boolean isOpenCheckSession() {
        return openCheckSession;
    }

    public long getTrustDeviceTime() {
        return trustDeviceTime;
    }

    public List<String> getTrustDeviceChannel() {
        return trustDeviceChannel;
    }

    public boolean needCheckTrustDevice(String channel) {
        return trustDeviceChannel.contains(channel);
    }

    public long getTrustCityTime() {
        return trustCityTime;
    }

    public int getCheckPaymentOrder() {
        return checkPaymentOrder;
    }

    public boolean isCheckPurchaseTime() {
        return checkPurchaseTime;
    }
    
    public boolean checkInCityWarStep() {
        if (this.checkInCityWar.size() > 0) {
            return this.checkInCityWar.get(0) > 0;
        }
        return false;
    }
    
    // 城内战战斗结束后校验总分
    public boolean checkInCityWarFinish() {
        if (this.checkInCityWar.size() > 1) {
            return this.checkInCityWar.get(1) > 0;
        }
        return false;
    }

    // 城内战战斗结束后校验杀怪数据
    public boolean checkInCityWarFinishKillData() {
        if (this.checkInCityWar.size() > 2) {
            return this.checkInCityWar.get(2) > 0;
        }
        return false;
    }

    // 城内战战斗结束后校验炮塔和芯片的属性
    public boolean checkInCityWarFinishProp() {
        if (this.checkInCityWar.size() > 3) {
            return this.checkInCityWar.get(3) > 0;
        }
        return false;
    }

    public List<String> getJailBreak() {
        return jailBreak;
    }

    public Tuple2<String, Integer> getOsArch() {
        if (this.osArch.contains("status1;")) {
            return Tuples.of(this.osArch.replace("status1;", ""), 1);
        } else if (this.osArch.contains("status2;")) {
            return Tuples.of(this.osArch.replace("status2;", ""), 2);
        }
        return Tuples.of("", 0);
    }

    public int getOpenUnrivaledCheck() {
        return openUnrivaledCheck;
    }

    public int getCheckSimulatorUser() {
        return checkSimulatorUser;
    }

    public boolean isCheckSimulatorUser() {
        return checkSimulatorUser > 0;
    }

    public boolean isCloseAutocommit() {
        return closeAutocommit;
    }

    public void setCloseAutocommit(boolean closeAutocommit) {
        if (this.closeAutocommit != closeAutocommit) {
            this.closeAutocommit = closeAutocommit;
            ComboPooledDataSource dataSource = (ComboPooledDataSource) GameStorageManager.getInstance().getDbTool().getJdbcTemplate().getDataSource();
            dataSource.setForceIgnoreUnresolvedTransactions(closeAutocommit);
        }
    }

    public String getBindPhoneUrl() {
        return Strings.isNullOrEmpty(bindPhoneUrl) ? null : this.bindPhoneUrl;
    }

    public boolean isDonateAsync() {
        return donateAsync;
    }

    public boolean isOpenDestoryGoogle(UserInfo user) {
        return this.destroyGoogle > 0 && (user.isGooglePurchaseOrder() || user.isVNGoogleClient());
    }

    private Map<String, Integer> convertNewTutorialChannel(String channels) {
        Map<String, Integer> ret = new HashMap<>();
        String[] channelArrays = channels.split(",");
        if (channelArrays.length % 2 != 0) {
            return ret;
        }
        for (int i = 0; i < channelArrays.length; i += 2) {
            String channel = channelArrays[i];
            int index = Integer.valueOf(channelArrays[i + 1]);
            ret.put(channel, index);
        }
        return ret;
    }

    public Map<String, Integer> getNewTutorialChannel() {
        return newTutorialChannel;
    }

    public boolean isThumbnailShowAllCity() {
        return thumbnailShowAllCity;
    }

    public List<Integer> getShowItemRateLan() {
        // 0:全开 1~22:单独控制开启的语言
        return showItemRateLan.contains(0) ? Lists.newArrayList(0) : showItemRateLan;
    }

    public boolean isShowActItemRate(GameLanguage lan) {
        // 0:全开 1~22:单独控制开启的语言
        return showActItemRateLan != null && (showActItemRateLan.contains(0) || showActItemRateLan.contains(lan.id()));
    }

    public boolean isCheckAllianceTerritory() {
        return checkAllianceTerritory;
    }
    
    public boolean isOptLoadUser() {
        return optLoadUser;
    }
}
