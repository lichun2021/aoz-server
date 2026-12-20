package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserBindChannel;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoAf;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.ViewPackagePaymentItem;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.SyncAppsflyerInfoEvent;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.world.BadWordManager;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

public class AccountExtService {

    private static final long CHANGE_SIGNATURE_CD = 7 * Time.Day;

    public static AccountExtService instance;
    private GameStorageManager storageManager;
    private static volatile Boolean appsflyerTableAvailable = null;
    private static volatile String appsflyerCheckedTable = null;
    private static final AtomicBoolean appsflyerUnavailableLogged = new AtomicBoolean(false);

    public static void resetAppsflyerAvailability() {
        appsflyerTableAvailable = null;
        appsflyerCheckedTable = null;
        appsflyerUnavailableLogged.set(false);
    }

    public AccountExtService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public <T extends EntryObject> void create(T t) {
        this.storageManager.create(t);
    }

    public <T extends EntryObject> void delete(T t) {
        this.storageManager.delete(t);
    }

    public <T extends EntryObject> void update(T t) {
        this.storageManager.update(t);
    }

    public <T extends EntryObject> T findById(Class<T> clazz, long id) {
        return this.storageManager.getCross(clazz, id);
    }

    public UserInfoExt findUserInfoExt(long userId) {
        return this.findById(UserInfoExt.class, userId);
    }

    public void processLogin(UserInfo userInfo) {
        UserInfoExt ext = this.findById(UserInfoExt.class, userInfo.getId());
        if (ext == null) {
            ext = new UserInfoExt();
            ext.setId(userInfo.getId());
            ext.setAnonymousSendGift(1);//默认匿名
            this.create(ext);
        }

        ext.checkAndResetPop();
        if (!GameUtility.isIntTimeSameDate(ext.getWelfareTime(), Time.nowInt())) {
            if (ActivityService.instance.sendWelfareReward(userInfo)) {
                ext.setWelfareTime(Time.nowInt());
            }
        }

        
        List<UserBindChannel> bindList = AccountService.instance.getBindChannel(userInfo.getId());
        if(bindList.size() == 1){
            String channel = bindList.get(0).getChannel();
            String rewardBindChannels = ext.getRewardBindChannels();
            if(StringUtils.isEmpty(rewardBindChannels)){
                ext.setRewardBindChannels(channel);
                AccountExtService.instance.update(ext);
            }
        }else if(bindList.size() >= 2){
            String channel1 = bindList.get(0).getChannel();
            String channel2 = bindList.get(1).getChannel();
            String rewardBindChannels = ext.getRewardBindChannels();
            if(StringUtils.isEmpty(rewardBindChannels)){
                ext.setRewardBindChannels(channel1);
                ext.setRewardBindChannels(ext.getRewardBindChannels() + "," + channel2);
                AccountExtService.instance.update(ext);
                Mails.sendUserChannelDoubleBindReward(ext.getId());
            }
        }
        
        
        AccountExtService.instance.update(ext);

        RankingManager.instance.recordRanking(RankInfoType.UserMilitary, userInfo.getId());
        if (!ext.isSyncAfInfo() && isAppsflyerSyncAvailable()) {
            ScheduleEventManager.instance.submit(new SyncAppsflyerInfoEvent(userInfo.getId(), 5 * Time.Minute));
        }
    }
    
//    public void tryToSendBindChannelReward(UserInfoExt ext) {
//        if (!ext.isHasSendBindReward()) {
//            ext.setHasSendBindReward(true);
//            AccountExtService.instance.update(ext);
//            Mails.sendUserChannelBindReward(ext.getId());
//        }
//    }

    public void tryToSendBindChannelReward(UserInfoExt ext, String channel) {
        String rewardBindChannels = ext.getRewardBindChannels();
        if(StringUtils.isEmpty(rewardBindChannels)){
            ext.setRewardBindChannels(channel);
            AccountExtService.instance.update(ext);
            Mails.sendUserChannelBindReward(ext.getId());
        }else {
            String[]  rewardBindChannelArray = rewardBindChannels.split(",");
            if(rewardBindChannelArray.length >= 2)
                return;
            boolean bound = false;
            for(int i = 0; i < rewardBindChannelArray.length; i++){
                if(StringUtils.equalsIgnoreCase(rewardBindChannelArray[i], channel)){
                    bound = true;
                }
            }
            if(!bound){
                ext.setRewardBindChannels(ext.getRewardBindChannels() + "," + channel);
                AccountExtService.instance.update(ext);
                Mails.sendUserChannelDoubleBindReward(ext.getId());
            }
        }
    }

    public String getSignature(long userId) {
        UserInfoExt ext = this.findUserInfoExt(userId);
        if (ext == null) {
            return UserInfoExt.DefaultSignature;
        }
        return ext.getSignature();
    }
    
    public int getAnonymousSendPackageGift(long userId){
        UserInfoExt ext = this.findUserInfoExt(userId);
        if (ext == null) {
            return 1;
        }
        return ext.getAnonymousSendGift();
    }
    
    public String getBindRewardChannels(long userId){
        UserInfoExt ext = this.findUserInfoExt(userId);
        if (ext == null) {
            return null;
        }
        return ext.getRewardBindChannels();
    }
    
    public void updateAnonymousSendGift(long userId, int anonymous){
        UserInfoExt ext = this.findUserInfoExt(userId);
        if(ext != null){
            ext.setAnonymousSendGift(anonymous);
            AccountExtService.instance.update(ext);

            CommonResponse.updateUserSimpleView(userId);
            CommonResponse.getUpdate(userId).userInfo.anonymousSendPackageGift = ext.getAnonymousSendGift();
        }
    }

    public boolean isOpenAllLanguage(long userId) {
        UserInfoExt ext = this.findUserInfoExt(userId);
        if (ext == null) {
            return UserInfoExt.DefaultOpenAllLanguage;
        }
        return ext.isOpenAllLanguage();
    }

    public void updateUserOSVersion(long userId, String osVersion) {
        if (osVersion == null) {
            return;
        }
        UserInfoExt ext = this.findUserInfoExt(userId);
        if (ext == null) {
            return;
        }
        if (!StringUtils.equals(osVersion, ext.getOsVersion())) {
            if (osVersion.length() > 100) {
                osVersion = osVersion.substring(0, 100);
            }
            ext.setOsVersion(osVersion);
            this.update(ext);
        }
    }

    public void updateSignature(UserInfo user, String newSignature, boolean checkChangeTime) {
        if (newSignature != null) {
            String sig = BadWordManager.instance.removeInvalidWords(user.getId(), newSignature);
            UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
            if (ext != null) {
                if (checkChangeTime) {
                    Assertion.isTrue(ext.getSignatureChangeTime() + CHANGE_SIGNATURE_CD < Time.nowLong(), RPCErrorType.ErrorSignatureChangeInCD, "user %d change signature is in cd.", user.getId());
                }
                ext.setSignature(sig);
                ext.setSignatureChangeTime(Time.nowLong());
                AccountExtService.instance.update(ext);

                WorldUserManager.getInstance().refreshUser(user.getId());

                CommonResponse.updateUserSimpleView(user.getId());
                CommonResponse.getUpdate(user.getId()).userInfo.signature = ext.getSignature();

                MapNodeManager.getInstance().syncCityNodeView(user);
            }
        }
    }

    public long getNextUpdateSignatureTime(long userId) {
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        long leftTime = (ext.getSignatureChangeTime() + CHANGE_SIGNATURE_CD - Time.nowLong()) / Time.Hour + 1;
        return Math.max(Math.min(CHANGE_SIGNATURE_CD / Time.Hour, leftTime), 1);
    }

    public void updateUserIp(long userId, String ip) {
        UserInfoExt ext = this.findUserInfoExt(userId);
        if (ext == null) {
            ext = new UserInfoExt();
            ext.setId(userId);
            ext.setAnonymousSendGift(1);
            this.create(ext);
        }
        if (!StringUtils.equals(ip, ext.getIp())) {
            ext.setIp(ip);
            this.update(ext);
        }
    }

    public String getUserIp(long userId) {
        UserInfoExt ext = this.findUserInfoExt(userId);
        if (ext == null) {
            return null;
        }
        return ext.getIp();
    }

    public void updateUserCurrentDeviceId(long userId, String deviceId) {
        UserInfoExt ext = this.findUserInfoExt(userId);
        if (ext == null) {
            return;
        }
        if (!StringUtils.equals(deviceId, ext.getCurrentDeviceId())) {
            ext.setCurrentDeviceId(deviceId);
            this.update(ext);
        }
    }

    public long getMinTowerPower(long userId) {
        UserInfoExt ext = this.findUserInfoExt(userId);
        return ext == null ? 0l : ext.getMinTowerPower();
    }

    public void updateSubChannel(UserInfo user, String subChannel) {
        if (subChannel != null) {
            UserInfoExt ext = AccountExtService.instance.findUserInfoExt(user.getId());
            if (ext != null && StringUtils.equals(ext.getSubChannel(), subChannel)) {
                ext.setSubChannel(subChannel);
                this.update(ext);
            }
        }
    }

    public boolean hasShareLinkReward(long userId) {
        if (GlobalConf.instance.getShareLinkTime() == 0) {
            return false;
        }
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        return ext != null && Time.nowLong() - ext.getShareLinkTime() * Time.Second >= GlobalConf.instance.getShareLinkTime() * Time.Day;
    }
    
    public long getMinAlliTowerPower(long userId) {
        UserInfoExt ext = this.findUserInfoExt(userId);
        return ext == null ? 0l : ext.getMinAlliTowerPower();
    }
    
    
    public String getCurrentDeviceId(long userId) {
        UserInfoExt ext = this.findUserInfoExt(userId);
        return ext == null || Strings.isNullOrEmpty(ext.getCurrentDeviceId()) ? "" : ext.getCurrentDeviceId();
    }

    public int getClientErr(long userId) {
        UserInfoExt ext = this.findUserInfoExt(userId);
        return ext != null && ext.isClientErr() ? 1 : 0;
    }

    public boolean isAppsflyerSyncAvailable() {
        String mode = ConstantConfig.appsflyerSyncMode == null ? "auto" : ConstantConfig.appsflyerSyncMode.trim();
        String tableSpec = ConstantConfig.appsflyerInfoNewTable == null ? "" : ConstantConfig.appsflyerInfoNewTable.trim();
        if ("false".equalsIgnoreCase(mode) || "0".equals(mode) || "off".equalsIgnoreCase(mode)
                || StringUtils.isEmpty(tableSpec) || "disabled".equalsIgnoreCase(tableSpec)) {
            if (appsflyerUnavailableLogged.compareAndSet(false, true)) {
                LoggerService.info("SyncAppsflyerInfoEvent disabled by config (mode={}, table={}); skipping without SQL queries.", mode, tableSpec);
            }
            appsflyerCheckedTable = tableSpec;
            appsflyerTableAvailable = Boolean.FALSE;
            return false;
        }
        Boolean cached = appsflyerTableAvailable;
        if (cached != null && tableSpec.equals(appsflyerCheckedTable)) {
            return cached.booleanValue();
        }
        if (this.storageManager == null || this.storageManager.getActivityDBTool() == null) {
            return false;
        }
        try {
            int dot = tableSpec.indexOf('.');
            int cnt;
            if (dot > 0 && dot < tableSpec.length() - 1) {
                String schemaName = tableSpec.substring(0, dot).replace("`", "").trim();
                String tableName = tableSpec.substring(dot + 1).replace("`", "").trim();
                cnt = this.storageManager.getActivityDBTool().getJdbcTemplate().queryForInt(
                        "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=? AND table_name=?",
                        new Object[] { schemaName, tableName });
            } else {
                String tableName = tableSpec.replace("`", "").trim();
                cnt = this.storageManager.getActivityDBTool().getJdbcTemplate().queryForInt(
                        "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name=?",
                        new Object[] { tableName });
            }
            boolean exists = cnt > 0;
            appsflyerCheckedTable = tableSpec;
            appsflyerTableAvailable = Boolean.valueOf(exists);
            if (!exists && appsflyerUnavailableLogged.compareAndSet(false, true)) {
                LoggerService.info("Optional AppsFlyer table '{}' not found; SyncAppsflyerInfoEvent will skip silently without SQL errors.", tableSpec);
            }
            return exists;
        } catch (DataAccessException e) {
            appsflyerCheckedTable = tableSpec;
            appsflyerTableAvailable = Boolean.FALSE;
            if (appsflyerUnavailableLogged.compareAndSet(false, true)) {
                LoggerService.info("Optional AppsFlyer table '{}' probe unavailable ({}); SyncAppsflyerInfoEvent will skip silently.",
                        tableSpec, e.getClass().getSimpleName());
            }
            return false;
        }
    }

    public void syncAppsflyerInfo(long userId) {
        if (!isAppsflyerSyncAvailable()) {
            return;
        }
        UserInfoExt ext = this.findById(UserInfoExt.class, userId);
        if (ext == null) {
            return;
        }
        if (!ext.isSyncAfInfo()) {
            UserInfoAf userInfoAf = this.findById(UserInfoAf.class, userId);
            if (userInfoAf == null) {
                userInfoAf = new UserInfoAf();
                userInfoAf.setUserId(userId);
                userInfoAf.setCreateTime(Time.nowInt());
                userInfoAf.setValid(false);
                this.create(userInfoAf);
            }
            if (Time.nowInt() - userInfoAf.getCreateTime() > 7 * 24 * 3600) {
                ext.setSyncAfInfo(true);
                this.update(ext);
                LoggerService.debug("abandon sync appsflyer info , timeout! user={} createtime={} currenttime={}", userId, userInfoAf.getCreateTime(),
                        Time.nowInt());
            } else {
                final UserInfoAf userInfoAfFinal = userInfoAf;
                try {
                    this.storageManager.getActivityDBTool().getJdbcTemplate().query(
                            "select * from " + ConstantConfig.appsflyerInfoNewTable + " where user_id=? order by id desc limit 1", new Object[] { userId },
                            new ResultSetExtractor() {
                                @Override
                                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                                    if (rs.next()) {
                                        userInfoAfFinal.setAdvertisingId(rs.getString("advertising_id"));
                                        userInfoAfFinal.setAfChannel(rs.getString("af_channel"));
                                        userInfoAfFinal.setAgency(rs.getString("agency"));
                                        userInfoAfFinal.setAppsflyerDeviceId(rs.getString("appsflyer_device_id"));
                                        userInfoAfFinal.setIdfa(rs.getString("idfa"));
                                        userInfoAfFinal.setMediaSource(rs.getString("media_source"));
                                        userInfoAfFinal.setPlatform(rs.getString("platform"));
                                        userInfoAfFinal.setValid(true);
                                    }
                                    return null;
                                }
                            });
                } catch (DataAccessException e) {
                    appsflyerTableAvailable = Boolean.FALSE;
                    if (appsflyerUnavailableLogged.compareAndSet(false, true)) {
                        LoggerService.info("Optional AppsFlyer query failed for table '{}' ({}); disabling further SyncAppsflyerInfoEvent queries.",
                                ConstantConfig.appsflyerInfoNewTable, e.getClass().getSimpleName());
                    }
                    return;
                }
                if (userInfoAf.isValid()) {
                    this.update(userInfoAf);
                    ext.setSyncAfInfo(true);
                    this.update(ext);
                    LoggerService.debug("finish sync appsflyer info !user={}", userId);
                }
            }
        }

    }
    
    public void updateSsoUserServer(long userId, int gsServerId, long gsUserId) {
        UserInfoExt ext = this.findUserInfoExt(userId);
        if (ext != null) {
            ext.setSsoServerId(gsServerId);
            ext.setSsoUserId(gsUserId);
            this.update(ext);
        }
    }
    
    public void updateUserTouchPower(long userId, Integer clientTouch, Integer clientPower, Long clientMemory) {
        UserInfoExt ext = this.findUserInfoExt(userId);
        if (ext == null) {
            return;
        }
        if (clientTouch != null) {
            ext.setClientTouch(clientTouch % 10);
            this.update(ext);
        }
        if (clientPower != null) {
            ext.setClientPower(clientPower);
            this.update(ext);
        }
        if (clientMemory != null) {
            ext.setClientMemory(clientMemory);
            this.update(ext);
        }
        if (clientTouch != null && clientPower != null && clientMemory != null) {
            try {
                RewardLog log = new RewardLog(clientTouch % 10, clientPower, 0, "" + clientMemory);
                log.setLogName("touch_power");
                RequestContext.addRewardLog(userId, log);
            } catch (Exception e) {
                LoggerService.error("add touch_power log error");
            }
        }
    }
    
    
    public void updateLegendWar(long userId, long warId, int x, int y) {
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        ext.setLegendWarId(warId);
        ext.setLegendWarX(x);
        ext.setLegendWarY(y);
        update(ext);
        WorldUserManager.getInstance().refreshUser(userId);
    }
    
    public List<Long> queryLegendWarUserList() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + UserInfoExt.EntryTableName + " where legend_war_id>0", Long.class);
    }
    
    public void updateExpeditionWar(long userId, long warId, int x, int y) {
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        ext.setExpeditionWarId(warId);
        ext.setExpeditionWarX(x);
        ext.setExpeditionWarY(y);
        update(ext);
        WorldUserManager.getInstance().refreshUser(userId);
    }

    public List<Long> queryExpeditionWarUserList() {
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + UserInfoExt.EntryTableName + " where expedition_war_id>0", Long.class);
    }

    public int getUserTutorialIndex(long userId) {
        UserInfoExt ext = this.findUserInfoExt(userId);
        return ext != null ? ext.getTutorialIndex() : 0;
    }

    public void updateRoyalWar(long userId, long warId, int battleField, int x, int y) {
        UserInfoExt ext = findUserInfoExt(userId);
        if (ext != null) {
            ext.setRoyalWarId(warId);
            ext.setRoyalBattleField(battleField);
            ext.setRoyalWarX(x);
            ext.setRoyalWarY(y);
            update(ext);
            WorldUserManager.getInstance().refreshUser(userId);
        }
    }

    public void joinRoyalWar(long userId) {
        UserInfoExt ext = findUserInfoExt(userId);
        if (ext != null) {
            ext.setJoinRoyalWar(true);
            update(ext);
            WorldUserManager.getInstance().refreshUser(userId);
        }
    }

    public void afkRoyalWar(long userId) {
        UserInfoExt ext = findUserInfoExt(userId);
        if (ext != null) {
            ext.setJoinRoyalWar(false);
            update(ext);
            WorldUserManager.getInstance().refreshUser(userId);
        }
    }

    public void leaveRoyalWar(long userId) {
        UserInfoExt ext = findUserInfoExt(userId);
        if (ext != null) {
            ext.setRoyalWarId(0);
            ext.setRoyalBattleField(0);
            ext.setRoyalWarX(0);
            ext.setRoyalWarY(0);
            ext.setJoinRoyalWar(false);
            update(ext);
            WorldUserManager.getInstance().refreshUser(userId);
        }
    }

    public Integer popPackGid(long userId, List<List<ViewPackagePaymentItem>> packagePaymentConfList) {
        if (packagePaymentConfList != null && CityService.instance.getCityLevel(userId) >= GlobalConf.instance.getGiftPopLevel()) {
            UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
            if (!Time.isSameDay(Time.nowLong(), ext.getLastPackagePopTime())) {
                ViewPackagePaymentItem popItem = null;
                for (List<ViewPackagePaymentItem> items : packagePaymentConfList) {
                    if (items.size() > 0) {
                        ViewPackagePaymentItem item = items.get(0);
                        if (item.getPopWeight() != null && item.getPopWeight().intValue() > 800) {
                            if (popItem == null) {
                                popItem = item;
                            } else if (item.getPopWeight() > popItem.getPopWeight()) {
                                popItem = item;
                            } else if (item.getPopWeight().equals(popItem.getPopWeight())) {
                                int popItemGid = popItem.getGid() != null ? popItem.getGid():0;
                                int itemGid = item.getGid() != null ? item.getGid():0;
                                if (itemGid > popItemGid) {
                                    popItem = item;
                                }
                            }
                        }
                    }
                }
                if (popItem != null) {
                    return popItem.getGid();
                }
            }
        }
        return null;
    }

    public List<Long> queryRoyalWarUserList() {
        JdbcDBTool jdbTool = this.getStorageManager().getMysqlStorageProvider().getDbTool();
        return jdbTool.getJdbcTemplate().queryForList("select id from " + UserInfoExt.EntryTableName + " where royal_war_id>0", Long.class);
    }
    
    public void updateSurvivalWar(long userId, long warId, long nodeId) {
        UserInfoExt ext = AccountExtService.instance.findUserInfoExt(userId);
        ext.setSurvivalWarId(warId);
        ext.setSurvivalAlliNodeId(nodeId);
        update(ext);
        WorldUserManager.getInstance().refreshUser(userId);
    }
    
    public List<Long> querySurvivalWarUserList(long warId) {
        return this.storageManager.getMysqlStorageProvider().getDbTool().getJdbcTemplate().queryForList("select id from " + UserInfoExt.EntryTableName + " where survival_war_id=" + warId, Long.class);
    }

    public int getUnrivaledMonthlyGuide(long userId) {
        UserInfoExt ext = this.findUserInfoExt(userId);
        if (ext == null) {
            return 0;
        }
        return ext.getUnrivaledMonthlyActivityGuide();
    }
}