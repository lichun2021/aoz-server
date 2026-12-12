package com.camelgames.doomsdayserver.bean;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.AlliBattleSyncType;
import com.camelgames.doomsdayserver.GameEnums.AlliTaskType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.ReviewPopType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.tools.Time;
import com.google.common.collect.Sets;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@CacheAnnotation(prefix = "uie")
public class UserInfoExt extends EntryObject implements SqlObject {
    private static final long serialVersionUID = 4452899612289376650L;

    public static final String EntryTableName = "user_info_ext";

    public static final String DefaultSignature = "";
    public static final Boolean DefaultOpenAllLanguage = false;

    private long id;
    private String signature = UserInfoExt.DefaultSignature;
    private boolean openAllLanguage = DefaultOpenAllLanguage;
    transient Object[] oldColumnValue;
    private String osVersion;
    private ReviewPopType reviewPopType = ReviewPopType.None;
    private long reviewPopTime;
    private int lastFeedbackUpdateTime;
    private String appflyerId;
    private int welfareTime;
    private String ip;
    private boolean hasSendBindReward;
    private String currentDeviceId;
    private boolean banned;
    private boolean sendAlliBattleStartMail;
    private boolean sendAlliRaidStartMail;
    private int iosJailbreak;
    AlliBattleSyncType battleFileSyncType = AlliBattleSyncType.None;

    private boolean taskScoreReward;
    private boolean taskCityReward;
    private boolean taskKillZombieReward;

    private long battleFieldWarId;
    private long minTowerPower;
    private int alliMissionRefreshTime;
    private String subChannel;
    private int shareLinkTime;
    private boolean openPve;
    private Set<Integer> pveChapters = Sets.newHashSet();
    private boolean pveTip;
    private boolean sendBadgeStartMail;
    private boolean clientErr = false;
    private int lastWorldStage; //上次玩家在线时候的世界阶段
    
    private long minAlliTowerPower;
    private int anonymousSendGift;//是否匿名发送礼包 0是公开 1是匿名
    private int banSim = 0;
    private int banComputer = 0;
    private int licu1;
    
    private Set<Integer> allianceStageTaskFinished = Sets.newHashSet();
    private Set<Integer> allianceStageTaskCanReward = Sets.newHashSet();

	private long lastPackagePopTime;
    private boolean syncAfInfo;
    
    private long ssoUserId;
    private int ssoServerId;
    
    private int sendEquipDiamondOpen;

    private int clientTouch = -1; // 客户端触摸震动标记
    private int clientPower = -1; // 客户端电量*1000标记
    private float paymentSum = 0f; //玩家支付的总金额
    private boolean skinRemind = false; //是否有新的称号皮肤的气泡提醒
    
    private String rewardBindChannels ;
    
    private long legendWarId;
    private int legendWarX;
    private int legendWarY;

    private int antiIndulged;
    
    private long expeditionWarId = 0;
    private int expeditionWarX = 0;
    private int expeditionWarY = 0;
    private boolean initExpeditionWar = false;
    private long goldBuyTitanStaminaTime;
	private int titanSkinPopupRewarded;
    private int fighterSkinPopupRewarded;
	private int titanSkinQueenPopup;
	private boolean miniMapGuide = false;
	private boolean uraniumcardPopup;
	private boolean badgeGuide = false;
    private int tutorialIndex = 0; //玩家使用的引导编号，用于A/B test

    private List<Integer> createGroupChatTime = new ArrayList<>();
    
    private boolean initDecorate = false;
    private int decoGuide = 0;
    private int userNameCD;
    // 副官超凡属性自选引导
    private int heroSelfSelectSuperAttriGuide;
    
    private String openServerAuthChannels ;
    
    private int expeditionRankPopTime;//远征晋级排行弹板时间 用于玩家登陆只弹一次 记录时间不用记录远征赛季
	private int expeditionBetPopTime;//远征下注弹板

    //GVG吃鸡玩法
    private long royalWarId;
    private int royalBattleField;
    private int royalWarX;
    private int royalWarY;
    private boolean joinRoyalWar;
    
    private long survivalWarId;//地格争夺warid
	private long survivalAlliNodeId;//地格争夺联盟基地nodeid
    

    // 消息通知-部队与战斗
    private int attackerPowerLimit;

    private long clientMemory;
    private long signatureChangeTime;
    private int unrivaledMonthlyActivityGuide;
    private long webWelfareCenterUniqueRewardTime;
    private long webWelfareCenterDailyRewardTime;
    
    
	@Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        signature = rs.getString("signature");
        openAllLanguage = rs.getInt("open_all_language") == 1;
        osVersion = rs.getString("os_version");
        reviewPopType = IdEnum.get(ReviewPopType.class, rs.getInt("review_pop_type"));
        reviewPopTime = rs.getLong("review_pop_time");
        lastFeedbackUpdateTime = rs.getInt("feedback_update_time");
        appflyerId = rs.getString("appflyer_id");
        welfareTime = rs.getInt("welfare_time");
        ip = rs.getString("ip");
        hasSendBindReward = rs.getBoolean("has_send_bind_reward");
        currentDeviceId = rs.getString("current_device_id");
        banned = rs.getBoolean("ban");
        sendAlliBattleStartMail = rs.getBoolean("send_alli_battle_start_mail");
        sendAlliRaidStartMail = rs.getBoolean("send_alli_raid_start_mail");
        iosJailbreak = rs.getInt("ios_jb");

        battleFileSyncType = IdEnum.get(AlliBattleSyncType.class, rs.getInt("battle_field_sync_type"));
        battleFieldWarId = rs.getLong("battle_field_war_id");
        taskScoreReward = rs.getBoolean("task_score_reward");
        taskCityReward = rs.getBoolean("task_city_reward");
        taskKillZombieReward = rs.getBoolean("task_flag_reward");
        minTowerPower = rs.getLong("min_tower_power");
        this.alliMissionRefreshTime = rs.getInt("alli_mission_refresh_time");
        this.subChannel = rs.getString("sub_channel");
        this.shareLinkTime = rs.getInt("share_link_time");
        this.openPve = rs.getBoolean("open_pve");
        this.pveChapters = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("pve_chapters"), Integer.class));
        this.pveTip = rs.getBoolean("pve_tip");
        this.sendBadgeStartMail = rs.getBoolean("send_badge_start_mail");
        this.clientErr = rs.getBoolean("client_err");
        this.lastWorldStage = rs.getInt("last_world_stage");
        this.minAlliTowerPower = rs.getLong("min_alli_tower_power");
        this.anonymousSendGift = rs.getInt("anonymous_send_gift");
        this.banSim = rs.getInt("ban_sim");
        this.banComputer = rs.getInt("ban_computer");
        this.licu1 = rs.getInt("licu1");
        this.allianceStageTaskFinished = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("ali_stage_task_finished"), Integer.class));
        this.allianceStageTaskCanReward = Sets.newHashSet(GameUtility.convertStringToList(rs.getString("ali_stage_task_can_reward"), Integer.class));
        this.lastPackagePopTime = rs.getLong("last_package_pop_time");
        this.syncAfInfo = rs.getBoolean("sync_afinfo");
        this.ssoUserId = rs.getLong("sso_user_id");
        this.ssoServerId = rs.getInt("sso_server_id");
        this.sendEquipDiamondOpen = rs.getInt("send_equip_diamond_open");
        
        this.clientTouch = rs.getInt("client_touch");
        this.clientPower = rs.getInt("client_power");
        this.paymentSum = rs.getFloat("payment_sum");
        this.skinRemind = rs.getBoolean("skin_remind");
        
        this.rewardBindChannels = rs.getString("reward_bind_channels");
        this.antiIndulged = rs.getInt("anti_indulged");
        
        this.legendWarId = rs.getLong("legend_war_id");
        this.legendWarX = rs.getInt("legend_war_x");
        this.legendWarY = rs.getInt("legend_war_y");
        
        this.expeditionWarId = rs.getLong("expedition_war_id");
        this.expeditionWarX = rs.getInt("expedition_war_x");
        this.expeditionWarY = rs.getInt("expedition_war_y");
        this.initExpeditionWar = rs.getBoolean("init_expedition_war");
        this.goldBuyTitanStaminaTime = rs.getLong("gold_buy_titan_stamina_time");
        this.titanSkinPopupRewarded = rs.getInt("titan_skin_popup_rewarded");
        this.fighterSkinPopupRewarded = rs.getInt("fighter_skin_popup_rewarded");
        this.titanSkinQueenPopup = rs.getInt("titan_skin_queen_popup");
        this.miniMapGuide = rs.getBoolean("minimap_guide");
        this.uraniumcardPopup = rs.getBoolean("uraniumcard_popup");
        this.badgeGuide = rs.getBoolean("badge_guide");
        this.tutorialIndex = rs.getInt("tutorial_index");
        
        createGroupChatTime = GameUtility.convertStringToList(rs.getString("create_group_chat_time"), Integer.class);
        this.initDecorate = rs.getBoolean("init_deco");
        this.decoGuide = rs.getInt("deco_guide");
        this.userNameCD = rs.getInt("user_name_cd");
        this.heroSelfSelectSuperAttriGuide = rs.getInt("hero_self_select_super_attri_guide");
        this.openServerAuthChannels = rs.getString("open_server_auth_channels");
        this.expeditionRankPopTime = rs.getInt("expedition_rank_pop_time");
        this.expeditionBetPopTime = rs.getInt("expedition_bet_pop_time");
        this.royalWarId = rs.getLong("royal_war_id");
        this.royalBattleField = rs.getInt("royal_battle_field");
        this.royalWarX = rs.getInt("royal_war_x");
        this.royalWarY = rs.getInt("royal_war_y");
        this.joinRoyalWar = rs.getBoolean("join_royal_war");
        this.attackerPowerLimit = rs.getInt("attacker_power_limit");
        this.clientMemory = rs.getLong("client_memory");
        this.signatureChangeTime = rs.getLong("signature_change_time");
        this.survivalWarId = rs.getLong("survival_war_id");
        this.survivalAlliNodeId = rs.getLong("survival_alli_node_id");
        this.unrivaledMonthlyActivityGuide = rs.getInt("unrivaled_monthly_activity_guide");
        this.webWelfareCenterUniqueRewardTime = rs.getLong("web_welfare_center_unique_reward_time");
        this.webWelfareCenterDailyRewardTime = rs.getLong("web_welfare_center_daily_reward_time");
    }


	@Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "signature", "open_all_language", "os_version", "review_pop_type", "review_pop_time", "feedback_update_time", "appflyer_id", "welfare_time", "ip",
                "has_send_bind_reward", "current_device_id", "ban", "send_alli_battle_start_mail", "send_alli_raid_start_mail", "ios_jb", "battle_field_sync_type", "battle_field_war_id",
                "task_score_reward", "task_city_reward", "task_flag_reward", "min_tower_power", "alli_mission_refresh_time", "sub_channel", "share_link_time", "open_pve", "pve_chapters", "pve_tip",
                "send_badge_start_mail", "client_err", "last_world_stage", "min_alli_tower_power", "anonymous_send_gift", "ban_sim", "ban_computer", "licu1",
                "ali_stage_task_finished", "ali_stage_task_can_reward", "last_package_pop_time", "sync_afinfo", "sso_user_id", "sso_server_id", "send_equip_diamond_open", "client_touch",
                "client_power", "payment_sum", "skin_remind" , "reward_bind_channels" ,"anti_indulged",
                 "legend_war_id", "legend_war_x", "legend_war_y", "expedition_war_id", "expedition_war_x", "expedition_war_y", "init_expedition_war","gold_buy_titan_stamina_time",
                "titan_skin_popup_rewarded", "fighter_skin_popup_rewarded", "titan_skin_queen_popup", "minimap_guide", "uraniumcard_popup", "badge_guide", "tutorial_index",
                "create_group_chat_time", "init_deco", "deco_guide", "user_name_cd", "hero_self_select_super_attri_guide" ,
                "open_server_auth_channels","expedition_rank_pop_time","expedition_bet_pop_time", "royal_war_id", "royal_battle_field", "royal_war_x", "royal_war_y", "join_royal_war",
                "attacker_power_limit", "client_memory", "signature_change_time","survival_war_id","survival_alli_node_id", "unrivaled_monthly_activity_guide",
                "web_welfare_center_unique_reward_time", "web_welfare_center_daily_reward_time"
        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, signature, openAllLanguage ? 1 : 0, osVersion, reviewPopType.id(), reviewPopTime, lastFeedbackUpdateTime, appflyerId, welfareTime, ip, hasSendBindReward,
                currentDeviceId, banned, sendAlliBattleStartMail, sendAlliRaidStartMail, iosJailbreak, battleFileSyncType.id(), battleFieldWarId, this.taskScoreReward, this.taskCityReward,
                this.taskKillZombieReward, this.minTowerPower, alliMissionRefreshTime, this.subChannel, this.shareLinkTime, this.openPve, GameUtility.convertListToString(this.pveChapters), this.pveTip,
                this.sendBadgeStartMail, this.clientErr, this.lastWorldStage, this.minAlliTowerPower, this.anonymousSendGift, banSim, banComputer, licu1,
                GameUtility.convertListToString(this.allianceStageTaskFinished), GameUtility.convertListToString(this.allianceStageTaskCanReward), this.lastPackagePopTime, syncAfInfo ,this.ssoUserId, this.ssoServerId,this.sendEquipDiamondOpen,
                this.clientTouch, this.clientPower, this.paymentSum, this.skinRemind ,this.rewardBindChannels,this.antiIndulged,
                 this.legendWarId, this.legendWarX, this.legendWarY,this.expeditionWarId, this.expeditionWarX, this.expeditionWarY, this.initExpeditionWar,this.goldBuyTitanStaminaTime,
                this.titanSkinPopupRewarded, this.fighterSkinPopupRewarded, this.titanSkinQueenPopup, this.miniMapGuide, this.uraniumcardPopup, this.badgeGuide, this.tutorialIndex,
                GameUtility.convertListToString(this.createGroupChatTime), this.initDecorate, this.decoGuide, this.userNameCD,
                this.heroSelfSelectSuperAttriGuide , this.openServerAuthChannels,this.expeditionRankPopTime,this.expeditionBetPopTime,
                this.royalWarId, this.royalBattleField, this.royalWarX, this.royalWarY, this.joinRoyalWar, this.attackerPowerLimit, this.clientMemory, this.signatureChangeTime,this.survivalWarId,this.survivalAlliNodeId, this.unrivaledMonthlyActivityGuide,
                this.webWelfareCenterUniqueRewardTime, this.webWelfareCenterDailyRewardTime
        };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { id };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getSignature() {
        return GameUtility.decodeStr(this.signature);
    }

    public void setSignature(String signature) {
        this.signature = GameUtility.encodeStr(signature);
    }

    public boolean isOpenAllLanguage() {
        return openAllLanguage;
    }

    public void setOpenAllLanguage(boolean openAllLanguage) {
        this.openAllLanguage = openAllLanguage;
    }

    public String getOsVersion() {
        return osVersion;
    }

    public void setOsVersion(String osVersion) {
        this.osVersion = osVersion;
    }

    public ReviewPopType getReviewPopType() {
        return reviewPopType;
    }

    public void setReviewPopType(ReviewPopType reviewPopType) {
        this.reviewPopType = reviewPopType;
    }

    public long getReviewPopTime() {
        return reviewPopTime;
    }

    public void setReviewPopTime(long reviewPopTime) {
        this.reviewPopTime = reviewPopTime;
    }

    public void checkAndResetPop() {
        if (this.reviewPopType == ReviewPopType.Vote)
            return;

        if (Time.isSameDay(this.reviewPopTime, Time.nowLong())) {
            return;
        }
        this.reviewPopType = ReviewPopType.None;
        this.reviewPopTime = Time.nowLong();
    }

    public int getLastFeedbackUpdateTime() {
        return lastFeedbackUpdateTime;
    }

    public void setLastFeedbackUpdateTime(int lastFeedbackUpdateTime) {
        this.lastFeedbackUpdateTime = lastFeedbackUpdateTime;
    }

    public String getAppflyerId() {
        return appflyerId;
    }

    public void setAppflyerId(String appflyerId) {
        this.appflyerId = appflyerId;
    }

    public int getWelfareTime() {
        return welfareTime;
    }

    public void setWelfareTime(int welfareTime) {
        this.welfareTime = welfareTime;
    }

    public String getIp() {
        return ip;
    }

    public void setIp(String ip) {
        this.ip = ip;
    }

    public boolean isHasSendBindReward() {
        return hasSendBindReward;
    }

    public void setHasSendBindReward(boolean hasSendBindReward) {
        this.hasSendBindReward = hasSendBindReward;
    }

    public String getCurrentDeviceId() {
        return currentDeviceId;
    }

    public void setCurrentDeviceId(String currentDeviceId) {
        this.currentDeviceId = currentDeviceId;
    }

    public boolean isBanned() {
        return banned;
    }

    public void setBanned(boolean banned) {
        this.banned = banned;
    }

    public boolean isSendAlliBattleStartMail() {
        return sendAlliBattleStartMail;
    }

    public void setSendAlliBattleStartMail(boolean sendAlliBattleStartMail) {
        this.sendAlliBattleStartMail = sendAlliBattleStartMail;
    }

    public boolean isSendAlliRaidStartMail() {
        return sendAlliRaidStartMail;
    }

    public UserInfoExt setSendAlliRaidStartMail(boolean sendAlliRaidStartMail) {
        this.sendAlliRaidStartMail = sendAlliRaidStartMail;
        return this;
    }

    public int getIosJailbreak() {
        return iosJailbreak;
    }

    public void setIosJailbreak(int iosJailbreak) {
        this.iosJailbreak = iosJailbreak;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public AlliBattleSyncType getBattleFileSyncType() {
        return battleFileSyncType;
    }

    public void enterBattleFieldSyncType(AlliBattleSyncType battleFileSyncType, long warId) {
        this.battleFileSyncType = battleFileSyncType;
        this.battleFieldWarId = warId;
    }

    public long getBattleFieldWarId() {
        return battleFieldWarId;
    }

    public void resetBattleField() {
        this.battleFieldWarId = 0;
        this.battleFileSyncType = AlliBattleSyncType.None;

    }

    public boolean isTaskScoreReward() {
        return taskScoreReward;
    }

    public boolean isTaskCityReward() {
        return taskCityReward;
    }

    public boolean isTaskKillZombieReward() {
        return taskKillZombieReward;
    }

    public void setTaskScoreReward(boolean taskScoreReward) {
        this.taskScoreReward = taskScoreReward;
    }

    public void setTaskCityReward(boolean taskCityReward) {
        this.taskCityReward = taskCityReward;
    }

    public void setTaskFlagReward(boolean taskKillZombieReward) {
        this.taskKillZombieReward = taskKillZombieReward;
    }

    public boolean isRewardAlliTask(AlliTaskType type) {
        switch (type) {
        case donate:
            return this.taskScoreReward;
        case alliCity:
            return this.taskCityReward;
        case killZombie:
            return this.taskKillZombieReward;
        }
        return true;
    }

    public void rewardAlliTask(AlliTaskType type) {
        switch (type) {
        case donate:
            this.taskScoreReward = true;
            break;
        case alliCity:
            this.taskCityReward = true;
            break;
        case killZombie:
            this.taskKillZombieReward = true;
            break;
        }
    }

    public long getMinTowerPower() {
        return minTowerPower;
    }

    public void setMinTowerPower(long minTowerPower) {
        this.minTowerPower = minTowerPower;
    }

    public int getAlliMissionRefreshTime() {
        return alliMissionRefreshTime;
    }

    public void setAlliMissionRefreshTime(int alliMissionRefreshTime) {
        this.alliMissionRefreshTime = alliMissionRefreshTime;
    }

    public String getSubChannel() {
        return subChannel;
    }

    public void setSubChannel(String subChannel) {
        this.subChannel = subChannel;
    }

    public int getShareLinkTime() {
        return shareLinkTime;
    }

    public void setShareLinkTime(int shareLinkTime) {
        this.shareLinkTime = shareLinkTime;
    }

    public boolean isOpenPve() {
        return openPve;
    }

    public void setOpenPve(boolean openPve) {
        this.openPve = openPve;
    }

    public Set<Integer> getPveChapters() {
        return pveChapters;
    }

    public void setPveChapters(Set<Integer> pveChapters) {
        this.pveChapters = pveChapters;
    }

    public void addChapterIndex(int chapterIndex) {
        this.pveChapters.add(chapterIndex);
    }

    public boolean isPveTip() {
        return pveTip;
    }

    public void setPveTip(boolean pveTip) {
        this.pveTip = pveTip;
    }

    public boolean isSendBadgeStartMail() {
        return sendBadgeStartMail;
    }

    public void setSendBadgeStartMail(boolean sendBadgeStartMail) {
        this.sendBadgeStartMail = sendBadgeStartMail;
    }

    public int getLastWorldStage() {
        return lastWorldStage;
    }

    public void setLastWorldStage(int lastWorldStage) {
        this.lastWorldStage = lastWorldStage;
    }
    
    public void setMinAlliTowerPower(long minAlliTowerPower) {
        this.minAlliTowerPower = minAlliTowerPower;
    }
    
    public long getMinAlliTowerPower() {
        return minAlliTowerPower;
    }
    
    public int getAnonymousSendGift() {
        return anonymousSendGift;
    }

    public void setAnonymousSendGift(int anonymousSendGift) {
        this.anonymousSendGift = anonymousSendGift;
    }

    public int getBanSim() {
        return banSim;
    }

    public void setBanSim(int banSim) {
        this.banSim = banSim;
    }

    public int getBanComputer() {
        return banComputer;
    }

    public void setBanComputer(int banComputer) {
        this.banComputer = banComputer;
    }

    public int getLicu1() {
        return licu1;
    }

    public void setLicu1(int licu1) {
        this.licu1 = licu1;
    }

    public boolean isClientErr() {
        return clientErr;
    }

    public void setClientErr(boolean clientErr) {
        this.clientErr = clientErr;
    }
    
    public Set<Integer> getAllianceStageTaskFinished() {
        return allianceStageTaskFinished;
    }

    public void setAllianceStageTaskFinished(Set<Integer> allianceStageTaskFinished) {
        this.allianceStageTaskFinished = allianceStageTaskFinished;
    }

    public void addAllianceStageTaskFinished(int taskGid) {
        this.allianceStageTaskFinished.add(taskGid);
    }
    
    public Set<Integer> getAllianceStageTaskCanReward() {
		return allianceStageTaskCanReward;
	}

	public void setAllianceStageTaskCanReward(Set<Integer> allianceStageTaskCanReward) {
		this.allianceStageTaskCanReward = allianceStageTaskCanReward;
	}
	
	 public void addAllianceStageCanReward(int taskGid) {
	        this.allianceStageTaskCanReward.add(taskGid);
     }
	 

    public long getLastPackagePopTime() {
        return lastPackagePopTime;
    }

    public void setLastPackagePopTime(long lastPackagePopTime) {
        this.lastPackagePopTime = lastPackagePopTime;
    }

    public boolean isSyncAfInfo() {
        return syncAfInfo;
    }

    public void setSyncAfInfo(boolean syncAfInfo) {
        this.syncAfInfo = syncAfInfo;
    }
    
    public long getSsoUserId() {
        return ssoUserId;
    }

    public int getSsoServerId() {
        return ssoServerId;
    }

    public void setSsoUserId(long ssoUserId) {
        this.ssoUserId = ssoUserId;
    }

    public void setSsoServerId(int ssoServerId) {
        this.ssoServerId = ssoServerId;
    }
    
    public int getSendEquipDiamondOpen() {
        return sendEquipDiamondOpen;
    }

    public void setSendEquipDiamondOpen(int sendEquipDiamondOpen) {
        this.sendEquipDiamondOpen = sendEquipDiamondOpen;
    }
    
    public int getClientTouch() {
        return clientTouch;
    }

    public void setClientTouch(int clientTouch) {
        this.clientTouch = clientTouch;
    }

    public int getClientPower() {
        return clientPower;
    }

    public void setClientPower(int clientPower) {
        this.clientPower = clientPower;
    }

    public float getPaymentSum() {
        return paymentSum;
    }

    public void setPaymentSum(float paymentSum) {
        this.paymentSum = paymentSum;
    }

    public boolean isSkinRemind() {
        return skinRemind;
    }

    public void setSkinRemind(boolean skinRemind) {
        this.skinRemind = skinRemind;
    }
    
    public String getRewardBindChannels() {
        return rewardBindChannels;
    }

    public void setRewardBindChannels(String rewardBindChannels) {
        this.rewardBindChannels = rewardBindChannels;
    }
    
    public long getLegendWarId() {
        return legendWarId;
    }

    public int getAntiIndulged() {
        return antiIndulged;
    }

    public void setAntiIndulged(int antiIndulged) {
        this.antiIndulged = antiIndulged;
    }

    public void setLegendWarId(long legendWarId) {
        this.legendWarId = legendWarId;
    }

    public int getLegendWarX() {
        return legendWarX;
    }

    public int getLegendWarY() {
        return legendWarY;
    }

    public void setLegendWarX(int legendWarX) {
        this.legendWarX = legendWarX;
    }

    public void setLegendWarY(int legendWarY) {
        this.legendWarY = legendWarY;
    }
    
    public void clearAllianceStageTaskCanReward(){
    	this.allianceStageTaskCanReward.clear();
    }
    
    public long getExpeditionWarId() {
        return expeditionWarId;
    }

    public void setExpeditionWarId(long expeditionWarId) {
        this.expeditionWarId = expeditionWarId;
    }

    public int getExpeditionWarX() {
        return expeditionWarX;
    }

    public void setExpeditionWarX(int expeditionWarX) {
        this.expeditionWarX = expeditionWarX;
    }

    public int getExpeditionWarY() {
        return expeditionWarY;
    }

    public void setExpeditionWarY(int expeditionWarY) {
        this.expeditionWarY = expeditionWarY;
    }

    public boolean isInitExpeditionWar() {
        return initExpeditionWar;
    }

    public void setInitExpeditionWar(boolean initExpeditionWar) {
        this.initExpeditionWar = initExpeditionWar;
    }
    
    public long getGoldBuyTitanStaminaTime() {
		return goldBuyTitanStaminaTime;
	}

	public void setGoldBuyTitanStaminaTime(long goldBuyTitanStaminaTime) {
		this.goldBuyTitanStaminaTime = goldBuyTitanStaminaTime;
	}
	
	public int getTitanSkinPopupRewarded() {
		return titanSkinPopupRewarded;
	}

	public void setTitanSkinPopupRewarded(int titanSkinPopupRewarded) {
		this.titanSkinPopupRewarded = titanSkinPopupRewarded;
	}

    public int getFighterSkinPopupRewarded() {
        return fighterSkinPopupRewarded;
    }

    public void setFighterSkinPopupRewarded(int fighterSkinPopupRewarded) {
        this.fighterSkinPopupRewarded = fighterSkinPopupRewarded;
    }

    public int getTitanSkinQueenPopup() {
	    return titanSkinQueenPopup;
	}
	
	public void setTitanSkinQueenPopup(int popup) {
	    titanSkinQueenPopup = popup;
	}
	
	public boolean getMiniMapGuide() {
	    return miniMapGuide;
	}
	
	public void setMiniMapGuide(boolean miniMapGuide) {
	    this.miniMapGuide = miniMapGuide;
	}

    public boolean isUraniumcardPopup() {
        return uraniumcardPopup;
    }

    public void setUraniumcardPopup(boolean uraniumcardPopup) {
        this.uraniumcardPopup = uraniumcardPopup;
    }

    public boolean isBadgeGuide() {
        return badgeGuide;
    }


    public void setBadgeGuide(boolean badgeGuide) {
        this.badgeGuide = badgeGuide;
    }

    public int getTutorialIndex() {
        return tutorialIndex;
    }

    public void setTutorialIndex(int tutorialIndex) {
        this.tutorialIndex = tutorialIndex;
    }
    
    public List<Integer> getCreateGroupChatTime() {
        return createGroupChatTime;
    }
    
    public void addCreateGroupChatTime(int t) {
        createGroupChatTime.add(t);
    }

    public boolean isInitDecorate() {
        return initDecorate;
    }

    public void setInitDecorate(boolean initDecorate) {
        this.initDecorate = initDecorate;
    }

    public int getDecoGuide() {
        return decoGuide;
    }

    public void setDecoGuide(int decoGuide) {
        this.decoGuide = decoGuide;
    }

    public int getUserNameCD() {
        return userNameCD;
    }

    public void setUserNameCD(int userNameCD) {
        this.userNameCD = userNameCD;
    }

    public int getHeroSelfSelectSuperAttriGuide() {
        return heroSelfSelectSuperAttriGuide;
    }

    public void setHeroSelfSelectSuperAttriGuide(int heroSelfSelectSuperAttriGuide) {
        this.heroSelfSelectSuperAttriGuide = heroSelfSelectSuperAttriGuide;
    }
    
    public String getOpenServerAuthChannels() {
		return openServerAuthChannels;
	}

	public void setOpenServerAuthChannels(String openServerAuthChannels) {
		this.openServerAuthChannels = openServerAuthChannels;
	}
	
	public int getExpeditionRankPopTime() {
		return expeditionRankPopTime;
	}


	public void setExpeditionRankPopTime(int expeditionRankPopTime) {
		this.expeditionRankPopTime = expeditionRankPopTime;
	}


	public int getExpeditionBetPopTime() {
		return expeditionBetPopTime;
	}


	public void setExpeditionBetPopTime(int expeditionBetPopTime) {
		this.expeditionBetPopTime = expeditionBetPopTime;
	}

    public long getRoyalWarId() {
        return royalWarId;
    }

    public void setRoyalWarId(long royalWarId) {
        this.royalWarId = royalWarId;
    }

    public int getRoyalBattleField() {
        return royalBattleField;
    }

    public void setRoyalBattleField(int royalBattleField) {
        this.royalBattleField = royalBattleField;
    }

    public int getRoyalWarX() {
        return royalWarX;
    }

    public void setRoyalWarX(int royalWarX) {
        this.royalWarX = royalWarX;
    }

    public int getRoyalWarY() {
        return royalWarY;
    }

    public void setRoyalWarY(int royalWarY) {
        this.royalWarY = royalWarY;
    }

    public int getAttackerPowerLimit() {
        return attackerPowerLimit;
    }

    public void setAttackerPowerLimit(int attackerPowerLimit) {
        this.attackerPowerLimit = attackerPowerLimit;
    }

    public boolean isJoinRoyalWar() {
        return joinRoyalWar;
    }

    public void setJoinRoyalWar(boolean joinRoyalWar) {
        this.joinRoyalWar = joinRoyalWar;
    }

    public long getClientMemory() {
        return clientMemory;
    }

    public void setClientMemory(long clientMemory) {
        this.clientMemory = clientMemory;
    }

    public long getSignatureChangeTime() {
        return signatureChangeTime;
    }

    public void setSignatureChangeTime(long signatureChangeTime) {
        this.signatureChangeTime = signatureChangeTime;
    }
    
    public long getSurvivalWarId() {
		return survivalWarId;
	}


	public void setSurvivalWarId(long survivalWarId) {
		this.survivalWarId = survivalWarId;
	}


	public long getSurvivalAlliNodeId() {
		return survivalAlliNodeId;
	}


	public void setSurvivalAlliNodeId(long survivalAlliNodeId) {
		this.survivalAlliNodeId = survivalAlliNodeId;
	}

    public int getUnrivaledMonthlyActivityGuide() {
        return unrivaledMonthlyActivityGuide;
    }

    public void setUnrivaledMonthlyActivityGuide(int unrivaledMonthlyActivityGuide) {
        this.unrivaledMonthlyActivityGuide = unrivaledMonthlyActivityGuide;
    }

    public long getWebWelfareCenterUniqueRewardTime() {
        return webWelfareCenterUniqueRewardTime;
    }

    public void setWebWelfareCenterUniqueRewardTime(long webWelfareCenterUniqueRewardTime) {
        this.webWelfareCenterUniqueRewardTime = webWelfareCenterUniqueRewardTime;
    }

    public long getWebWelfareCenterDailyRewardTime() {
        return webWelfareCenterDailyRewardTime;
    }

    public void setWebWelfareCenterDailyRewardTime(long webWelfareCenterDailyRewardTime) {
        this.webWelfareCenterDailyRewardTime = webWelfareCenterDailyRewardTime;
    }
}