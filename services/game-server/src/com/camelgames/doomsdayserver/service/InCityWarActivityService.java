package com.camelgames.doomsdayserver.service;

import com.alibaba.fastjson.JSON;
import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInCityTDInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityInCitywarState;
import com.camelgames.doomsdayserver.bean.activity.common.InCityWarActivityConf;
import com.camelgames.doomsdayserver.bean.activity.incitywar.ClientBattleData;
import com.camelgames.doomsdayserver.bean.activity.user.UserInCityWarActivityBattleData;
import com.camelgames.doomsdayserver.bean.activity.user.UserInCitywarActivityBattleLog;
import com.camelgames.doomsdayserver.bean.activity.user.UserIncityWarActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserIncityWarCoreChip;
import com.camelgames.doomsdayserver.bean.activity.user.UserIncityWarEnhanceChip;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.bean.mail.InCitywarActivityFinalRankMail;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.InCityWarActivityCoreChipConf;
import com.camelgames.doomsdayserver.configs.InCityWarActivityEnhanceChipConf;
import com.camelgames.doomsdayserver.configs.InCityWarActivityLevelRewardConf;
import com.camelgames.doomsdayserver.configs.InCityWarActivityMonsterConf;
import com.camelgames.doomsdayserver.configs.InCityWarActivityStageConf;
import com.camelgames.doomsdayserver.configs.InCityWarActivityWaveConf;
import com.camelgames.doomsdayserver.configs.InCityWarActivityWeaponLevelConf;
import com.camelgames.doomsdayserver.cross.bean.IncityWarGlobalScore;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFinishInCityWarActivityBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetInCityWarActivityRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEnhanceChip;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewInCityWarActivityLevelReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewInCitywarActivityRank;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.FinishInCitywarActivityDailyRewardEvent;
import com.camelgames.doomsdayserver.schedule.FinishInCitywarActivityFinalRankEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.activity.common.InCityWarActivityManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.hash.Hashing;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.nio.charset.StandardCharsets;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.DecimalFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InCityWarActivityService {
    public static InCityWarActivityService instance;
    public GameStorageManager storageManager;

    ConcurrentHashMap<Long, List<IncityWarGlobalScore>> rankCacheMap = new ConcurrentHashMap<>();

    private static final int TOP_10 = 10;
    private static final int BROADCAST_VALID_TIME = 3600 * 24;
    private static final String TOP_10_KEY = "inCityWarTop10";

    public InCityWarActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void update(UserIncityWarActivity info) {
        this.storageManager.update(info);
    }

    public void update(ActivityInCitywarState state) {
        this.storageManager.update(state);
    }

    public UserIncityWarActivity findOrCreateUserIncityWarActivity(long userId, long activityId, boolean refresh) {
        List<UserIncityWarActivity> list = this.storageManager.query(UserIncityWarActivity.class, userId);
        UserIncityWarActivity userActivity = null;
        for (UserIncityWarActivity a : list) {
            if (a.getActivityId() == activityId) {
                userActivity = a;
                break;
            }
        }
        long now = Time.nowLong();
        if (userActivity == null) {
            userActivity = new UserIncityWarActivity();
            userActivity.setActivityId(activityId);
            userActivity.setUserId(userId);
            userActivity.setEnterTime(now);
            userActivity.setRefreshTime(now);
            userActivity.setEnterCityLevel(CityService.instance.getCityLevel(userId));
            this.storageManager.create(userActivity);
        } else if (refresh) {
            if (!Time.isSameDay(now, userActivity.getRefreshTime())) {
                int remainBuyCount = Math.min(getRemainFightCount(userActivity), userActivity.getBuyCount());
                userActivity.setBuyCount(remainBuyCount);
                userActivity.setFightCount(0);
                userActivity.setRefreshTime(now);
                userActivity.setTodayBestScore(0);
                this.update(userActivity);
            }
        }
        //        if (!userActivity.isRefund()) {
        //            refundUserInCityWarActivity(userActivity, list);
        //        }
        return userActivity;
    }

    public int getAndRefreshRefundCount(UserIncityWarActivity userActivity) {
        List<UserIncityWarActivity> list = this.storageManager.query(UserIncityWarActivity.class, userActivity.getUserId());
        UserIncityWarActivity preActivity = null; //离当前活动最近的一次活动数据
        for (UserIncityWarActivity a : list) {
            if (a.getId() < userActivity.getId()) {
                if (preActivity == null || a.getId() > preActivity.getId()) {
                    preActivity = a;
                }
            }
        }

        int refundCount = 0;
        if (preActivity != null) {
            int preCost = preActivity.getWeaponExp();
            List<InCityWarActivityWeaponLevelConf> confs = ConfigManager.getInstance().getInCityWarActivityWeaponLevelConfs();
            for (int i = 0; i < preActivity.getWeaponLevel(); i++) {
                preCost += confs.get(i).getExp();
            }
            float[] params = GlobalConf.instance.getInCityWarActivityRefundParams();
            refundCount = (int) (Math.ceil(Math.pow(preCost, params[0]) * params[1]));
        }
        if (refundCount == 0) {
            userActivity.setRefund(true);
            userActivity.setRefundCount(refundCount);
            this.update(userActivity);
            return 0;
        } else {
            return refundCount;
        }
    }
    
    public ActivityInCitywarState findOrCreateInCityWarState(long activityId, int groupId) {
        ActivityInCitywarState state = this.storageManager.get(ActivityInCitywarState.class, activityId);
        if (state == null) {
            state = new ActivityInCitywarState();
            state.setActivityId(activityId);
            state.setGroupId(groupId);
            this.storageManager.create(state);
        }
        return state;
    }
    
    public List<UserIncityWarActivity> findNotReceiveAllLevelRewardUser(long aid) {
        String sql = "SELECT * FROM user_incity_war_activity WHERE activity_id = ? AND level_reward_time = ?";
        return storageManager.getDbTool().queryList(sql, UserIncityWarActivity.class, new Object[] { aid, 0 });
    }

    public List<Reward> refundUserActivity(UserIncityWarActivity userActivity) {
        int refundCount = 0;
        boolean alreadyRefund = userActivity.isRefund();
        if (userActivity.isRefund()) {
            refundCount = userActivity.getRefundCount();
        } else {
            refundCount = getAndRefreshRefundCount(userActivity);
            userActivity.setRefund(true);
            userActivity.setRefundCount(refundCount);
            this.update(userActivity);
        }
        List<Reward> r = Lists.newArrayList();
        if (refundCount > 0) {
            r.add(new Reward(GlobalType.itemInCityWarActivityItem2.getId(), refundCount));
            if (!alreadyRefund) {
                RewardService.getInstance().giveRewards(AccountService.instance.getUserInfo(userActivity.getUserId()), r);
            }
        }

        return r;
    }

    @Deprecated
    private void refundUserInCityWarActivity(UserIncityWarActivity userActivity, List<UserIncityWarActivity> userActivityList) {
        UserIncityWarActivity preActivity = null; //离当前活动最近的一次活动数据
        for (UserIncityWarActivity a : userActivityList) {
            if (a.getId() < userActivity.getId()) {
                if (preActivity == null || a.getId() > preActivity.getId()) {
                    preActivity = a;
                }
            }
        }

        int refundCount = 0;
        if (preActivity != null) {
            int preCost = preActivity.getWeaponExp();
            List<InCityWarActivityWeaponLevelConf> confs = ConfigManager.getInstance().getInCityWarActivityWeaponLevelConfs();
            for (int i = 0; i < preActivity.getWeaponLevel(); i++) {
                preCost += confs.get(i).getExp();
            }
            float[] params = GlobalConf.instance.getInCityWarActivityRefundParams();
            refundCount = (int) (Math.ceil(Math.pow(preCost, params[0]) * params[1]));
        }
        userActivity.setRefund(true);
        userActivity.setRefundCount(refundCount);
        if (refundCount > 0) {
            Mails.sendInCityWarActivityRefundReward(userActivity.getUserId(), userActivity.getActivityId(), refundCount);
        }
        this.update(userActivity);
    }

    public UserIncityWarCoreChip findOrCreateUserIncityWarCoreChip(long userId, boolean init) {
        UserIncityWarCoreChip coreChip = this.storageManager.getCross(UserIncityWarCoreChip.class, userId);
        if (coreChip == null && init) {
            coreChip = new UserIncityWarCoreChip();
            coreChip.setUserId(userId);
            this.storageManager.create(coreChip);
        }
        return coreChip;
    }

    public UserIncityWarCoreChip upgradeCoreChip(UserIncityWarCoreChip userCoreChip, int goodsNum) {
        int oldlevel = userCoreChip.getLevel();
        int curExp = userCoreChip.getExp() + goodsNum;
        int curLevel = userCoreChip.getLevel();
        int curPoint = userCoreChip.getPoint();
        for (int lev = userCoreChip.getLevel(); lev < ConfigManager.getInstance().getInCityWarActivityCupLevelConfMap().size() - 1; lev++) {
            InCityWarActivityCoreChipConf levelConf = ConfigManager.getInstance().getInCityWarActivityCupLevelConfMap().get(lev);
            if (curExp >= levelConf.getExp()) {
                curExp -= levelConf.getExp();
                curLevel += 1;
                curPoint += 1;
                LoggerService.debug("user %d updated core chip level, from %d to %d, cost exp %d, get point %d", userCoreChip.getUserId(), oldlevel,
                        userCoreChip.getLevel(), levelConf.getExp(), curPoint);
            } else {
                break;
            }
        }
        userCoreChip.setUpgradeCostSum(userCoreChip.getUpgradeCostSum() + goodsNum);

        userCoreChip.setLevel(curLevel);
        userCoreChip.setPoint(curPoint);
        if (isCoreChipLevelFull(userCoreChip)) {
            userCoreChip.setExp(0);
        } else {
            userCoreChip.setExp(curExp);
        }


        this.storageManager.update(userCoreChip);


        List<UserIncityWarEnhanceChip> list = findOrInitUserIncityWarEnhanceChipList(userCoreChip.getUserId(), false);
        if (list != null && list.size() > 0) {
            reInitUserEnhanceChip(userCoreChip.getUserId(), list);
        }
        return userCoreChip;
    }


    public List<ViewEnhanceChip> enhanceChip(UserIncityWarCoreChip userCoreChip, int gid) {
        List<UserIncityWarEnhanceChip> enhancedChipList = findOrInitUserIncityWarEnhanceChipList(userCoreChip.getUserId(), false);
        UserIncityWarEnhanceChip userEnhanceChip = null;
        Map<Integer, UserIncityWarEnhanceChip> userEnhanceChipMap = Maps.newHashMap();

        for (UserIncityWarEnhanceChip chip : enhancedChipList) {
            userEnhanceChipMap.put(chip.getGid(), chip);
            if (chip.getGid() == gid && chip.getLevel() >= 0) {
                userEnhanceChip = chip;
            }
        }
        Assertion.isTrue(userEnhanceChip != null, RPCErrorType.ErrorDataError, "user : %d have not this %d chip!", userCoreChip.getUserId(), gid);
        InCityWarActivityEnhanceChipConf conf = ConfigManager.getInstance().getInCityWarActivityEnhanceChipMap().get(userEnhanceChip.getGid());

        Assertion.isTrue(userCoreChip.getLevel() >= ConfUtil.getDataLevel(conf.getNeedCoreChipLevel()), RPCErrorType.ErrorDataError, "user : %d have not " +
                "enough core chip level , need level  %d  cur level %d", userCoreChip.getUserId(), conf.getNeedCoreChipLevel(), userCoreChip.getLevel());
        if (conf.getNeedGid() > 0) {
            UserIncityWarEnhanceChip preEnhanceChip = userEnhanceChipMap.get(conf.getNeedGid());
            Assertion.isTrue(preEnhanceChip != null && preEnhanceChip.getLevel() >= 1, RPCErrorType.ErrorDataError, "user : %d have not this %d chip,or level " +
                    "not enough :0 lv,need 1 lv!", userCoreChip.getUserId(), gid);
        }

        List<InCityWarActivityEnhanceChipConf.NeedPoint> levConfs = conf.getLevConfs();

        Assertion.isTrue(userEnhanceChip.getLevel() < levConfs.size(), RPCErrorType.ErrorDataError, "user enhance chip level is %d, top level is %d",
                userEnhanceChip.getLevel(), levConfs.size());
        int lvUpNeedPoint = 0;
        for (InCityWarActivityEnhanceChipConf.NeedPoint needPoint : levConfs) {
            if (needPoint.getIdx() == userEnhanceChip.getLevel()) {
                lvUpNeedPoint = needPoint.getPointValue();
                break;
            }
        }
        Assertion.isTrue(userCoreChip.getPoint() >= lvUpNeedPoint, RPCErrorType.ErrorDataError, "user : %d have not enough %d point!", userCoreChip.getUserId(),
                userCoreChip.getPoint());

        boolean canEnhance = true;
        if (conf.getNeedGid() != 0) {
            UserIncityWarEnhanceChip tmpUserEnhanceChip = userEnhanceChipMap.get(conf.getNeedGid());
            if (tmpUserEnhanceChip.getLevel() < 1) {
                canEnhance = false;
            }
        }

        Assertion.isTrue(canEnhance, RPCErrorType.ErrorDataError, "user : %d have not need gid %d point!", userCoreChip.getUserId(), conf.getNeedGid());


        int oldLevel = userEnhanceChip.getLevel();
        int curPoint = userCoreChip.getPoint() - lvUpNeedPoint;
        userCoreChip.setPoint(curPoint);
        userEnhanceChip.setLevel(userEnhanceChip.getLevel() + 1);

        LoggerService.debug("user %d enhance chip %d, cost point %d, from %d to %d", userEnhanceChip.getUserId(), userEnhanceChip.getGid(), lvUpNeedPoint,
                oldLevel, userEnhanceChip.getLevel());

        //检查受到影响的前置的内容
        InCityWarActivityEnhanceChipConf changedEnhanceChipConf = ConfigManager.getInstance().getInCityWarActivityNeedEnhanceChipMap().get(gid);
        if (changedEnhanceChipConf != null) {
            UserIncityWarEnhanceChip targetUserEnhanceChip = userEnhanceChipMap.get(changedEnhanceChipConf.getGid());
            if (targetUserEnhanceChip != null && userCoreChip.getLevel() >= changedEnhanceChipConf.getNeedCoreChipLevel() && targetUserEnhanceChip.getLevel() == -1) {
                targetUserEnhanceChip.setLevel(0);
                userEnhanceChipMap.put(changedEnhanceChipConf.getGid(), targetUserEnhanceChip);
                this.storageManager.update(targetUserEnhanceChip);
            }
        }
        this.storageManager.update(userEnhanceChip);
        this.storageManager.update(userCoreChip);

        List<ViewEnhanceChip> viewEnhanceChips = Lists.newArrayList();
        for (UserIncityWarEnhanceChip chip : userEnhanceChipMap.values()) {
            ViewEnhanceChip chipView = new ViewEnhanceChip();
            chipView.level = chip.getLevel();
            chipView.gid = chip.getGid();
            chipView.id = chip.getId();
            viewEnhanceChips.add(chipView);
        }

        return viewEnhanceChips;
    }

    public UserIncityWarCoreChip resetCoreChipPoint(long userId) {
        List<UserIncityWarEnhanceChip> userEnhancedChipList = findOrInitUserIncityWarEnhanceChipList(userId, false);
        UserIncityWarCoreChip userCoreChip = findOrCreateUserIncityWarCoreChip(userId, false);

        Assertion.isTrue(userCoreChip != null, RPCErrorType.ErrorDataError, "user %d has no core chip for reset", userId);
        Assertion.isTrue(userEnhancedChipList != null, RPCErrorType.ErrorDataError, "user %d has no enhance chip list for reset", userId);

        boolean canReset = false;
        for (UserIncityWarEnhanceChip chip : userEnhancedChipList) {
            if (chip.getLevel() > 0) {
                canReset = true;
                break;
            }
        }
        Assertion.isTrue(canReset, RPCErrorType.ErrorDataError, "user %d has no enhance level need reset", userId);

        int returnPoint = 0;
        for (UserIncityWarEnhanceChip chip : userEnhancedChipList) {
            if (chip.getLevel() >= 0) {
                InCityWarActivityEnhanceChipConf conf = ConfigManager.getInstance().getInCityWarActivityEnhanceChipMap().get(chip.getGid());
                if (chip.getLevel() > 0) {
                    List<InCityWarActivityEnhanceChipConf.NeedPoint> levConfs = conf.getLevConfs();
                    for (InCityWarActivityEnhanceChipConf.NeedPoint needPoint : levConfs) {
                        returnPoint += needPoint.getPointValue();
                        if (needPoint.getIdx() >= ConfUtil.getDataLevel(chip.getLevel())) {
                            break;
                        }
                    }
                    if (conf.getNeedGid() > 0) {
                        chip.setLevel(-1);
                    } else {
                        if (userCoreChip.getLevel() >= conf.getNeedCoreChipLevel()) {
                            chip.setLevel(0);
                        } else {
                            chip.setLevel(-1);
                        }
                    }
                    this.storageManager.update(chip);
                } else {
                    if (conf.getNeedGid() > 0) {
                        chip.setLevel(-1);
                        this.storageManager.update(chip);
                    }
                }
            }
        }

        int oldPoint = userCoreChip.getPoint();
        int curPoint = userCoreChip.getPoint() + returnPoint;
        userCoreChip.setPoint(curPoint);
        this.storageManager.update(userCoreChip);

        LoggerService.debug("user %d reset core chip point , from %d to %d", userCoreChip.getUserId(), oldPoint, userCoreChip.getPoint());

        return userCoreChip;
    }

    public List<UserIncityWarEnhanceChip> findOrInitUserIncityWarEnhanceChipList(long userId, boolean init) {
        List<UserIncityWarEnhanceChip> list = this.storageManager.query(UserIncityWarEnhanceChip.class, userId);
        int chipOpenNum = 0;
        for (InCityWarActivityEnhanceChipConf conf : ConfigManager.getInstance().getInCityWarActivityEnhanceChipMap().values()) {
            if (!conf.isLock()) {
                chipOpenNum++;
            }
        }

        if ((list == null || list.size() == 0) && init) {
            initUserEnhanceChip(userId, list);
        } else if (list != null && list.size() != chipOpenNum) {
            reInitUserEnhanceChip(userId, list);
        }
        return list;
    }

    private void reInitUserEnhanceChip(long userId, List<UserIncityWarEnhanceChip> list) {
        UserIncityWarCoreChip userCoreChip = findOrCreateUserIncityWarCoreChip(userId, false);

        Assertion.isTrue(userCoreChip != null, RPCErrorType.ErrorDataError, "user %d has no core chip for reinit enhance list", userId);

        for (InCityWarActivityEnhanceChipConf conf : ConfigManager.getInstance().getInCityWarActivityEnhanceChipMap().values()) {
            if (!conf.isLock()) {
                UserIncityWarEnhanceChip enhanceChip = gidAlreadyInUserData(list, conf);
                boolean isNew = false;
                if (enhanceChip == null) {
                    isNew = true;
                    enhanceChip = new UserIncityWarEnhanceChip();
                    enhanceChip.setGid(conf.getGid());
                    enhanceChip.setUserId(userId);

                    if (conf.getNeedGid() == 0 || canOpenEnhanceChip(list, conf, userCoreChip)) {
                        enhanceChip.setLevel(0);
                    } else {
                        enhanceChip.setLevel(-1);
                    }
                } else {
                    if (enhanceChip.getLevel() == -1) {
                        if (canOpenEnhanceChip(list, conf, userCoreChip)) {
                            enhanceChip.setLevel(0);
                        }
                    }
                }


                if (isNew) {
                    this.storageManager.create(enhanceChip);
                    list.add(enhanceChip);
                } else {
                    this.storageManager.update(enhanceChip);
                }

            }
        }
    }


    private void initUserEnhanceChip(long userId, List<UserIncityWarEnhanceChip> list) {
        UserIncityWarCoreChip userCoreChip = findOrCreateUserIncityWarCoreChip(userId, false);

        Assertion.isTrue(userCoreChip != null, RPCErrorType.ErrorDataError, "user %d has no core chip for init enhance chip list", userId);

        for (InCityWarActivityEnhanceChipConf conf : ConfigManager.getInstance().getInCityWarActivityEnhanceChipMap().values()) {
            if (!conf.isLock()) {
                UserIncityWarEnhanceChip enhanceChip = new UserIncityWarEnhanceChip();
                enhanceChip.setGid(conf.getGid());
                enhanceChip.setUserId(userId);
                if (conf.getNeedGid() == 0 && userCoreChip.getLevel() >= conf.getNeedCoreChipLevel()) {
                    enhanceChip.setLevel(0);
                } else {
                    enhanceChip.setLevel(-1);
                }

                this.storageManager.create(enhanceChip);
                list.add(enhanceChip);
            }
        }
    }

    private UserIncityWarEnhanceChip gidAlreadyInUserData(List<UserIncityWarEnhanceChip> list, InCityWarActivityEnhanceChipConf conf) {
        for (UserIncityWarEnhanceChip enhanceChip : list) {
            if (conf.getGid() == enhanceChip.getGid()) {
                return enhanceChip;
            }
        }
        return null;
    }

    private boolean canOpenEnhanceChip(List<UserIncityWarEnhanceChip> list, InCityWarActivityEnhanceChipConf conf, UserIncityWarCoreChip userCoreChip) {
        if (conf.getNeedGid() == 0 && userCoreChip.getLevel() >= conf.getNeedCoreChipLevel()) {
            return true;
        }
        for (UserIncityWarEnhanceChip userEnhanceChip : list) {
            if (userEnhanceChip.getGid() == conf.getNeedGid() && userCoreChip.getLevel() >= conf.getNeedCoreChipLevel() && userEnhanceChip.getLevel() >= 1) {
                return true;
            }
        }
        return false;
    }

    public boolean isCoreChipLevelFull(UserIncityWarCoreChip userCoreChip) {
        return userCoreChip.getLevel() >= ConfigManager.getInstance().getInCityWarActivityCupLevelConfMap().size() - 1;
    }

    /**
     * 此方法为gm工具使用的方法，不要调用
     *
     * @param userId
     * @return
     */
    public boolean clearCoreChip(long userId) {
        List<UserIncityWarEnhanceChip> enhancedChipList = this.storageManager.query(UserIncityWarEnhanceChip.class, userId);
        for (UserIncityWarEnhanceChip chip : enhancedChipList) {
            this.storageManager.delete(chip);
        }

        UserIncityWarCoreChip coreChip = this.storageManager.getCross(UserIncityWarCoreChip.class, userId);
        this.storageManager.delete(coreChip);

        return true;
    }


    public int getRemainFightCount(UserIncityWarActivity userActivity) {
        return Math.max(0, userActivity.getBuyCount() + GlobalConf.instance.getInCityWarActivityFreeCount() - userActivity.getFightCount());
    }

    public UserInCityTDInfo findById(long id) {
        return this.storageManager.getCross(UserInCityTDInfo.class, id);
    }
    
    public List<ViewInCityWarActivityLevelReward> levelRewardState(UserIncityWarActivity userActivity, InCityWarActivityConf conf) {
        List<ViewInCityWarActivityLevelReward> levelRewardConfs = Lists.newArrayList();
        if (conf == null) {
            return levelRewardConfs;
        }
        for (InCityWarActivityLevelRewardConf levelRewardConf : conf.getLevelRewardConfs()) {
            ViewInCityWarActivityLevelReward viewLevelReward = levelRewardConf.toView();
            levelRewardConfs.add(viewLevelReward);
            if (userActivity == null) {
                continue;
            }
            if (userActivity.hasLevelReward(viewLevelReward.level)) {
                viewLevelReward.state = GameEnums.RewardStatus.received.id();
            } else if (userActivity.getWeaponLevel() + 1 >= viewLevelReward.level) {
                viewLevelReward.state = GameEnums.RewardStatus.notReceived.id();
            }
        }
        return levelRewardConfs;
    }

    public void upgradeWeapon(UserIncityWarActivity userActivity, int addExp) {
        List<InCityWarActivityWeaponLevelConf> confs = ConfigManager.getInstance().getInCityWarActivityWeaponLevelConfs();
        int level = userActivity.getWeaponLevel();
        int xp = userActivity.getWeaponExp();
        if (level >= confs.size() - 1) {
            return;
        }
        int cost = 0;
        while (level < confs.size() - 1 && addExp > 0) {
            InCityWarActivityWeaponLevelConf conf = confs.get(level);
            if (xp + addExp >= conf.getExp()) {
                int deltaExp = conf.getExp() - xp;
                addExp -= deltaExp;
                cost += deltaExp;

                level += 1;
                xp = 0;
            } else {
                xp += addExp;
                cost += addExp;
                addExp = 0;
            }
        }
        if (cost > 0) {
            UserInfo user = AccountService.instance.getUserInfo(userActivity.getUserId());
            RewardService.getInstance().pay(user, GlobalType.itemInCityWarActivityItem1.id(), cost);
        }
        userActivity.setWeaponExp(xp);
        userActivity.setWeaponLevel(level);
        this.update(userActivity);
    }

    public String createFightKey(long userId, long activityId) {
        UserIncityWarActivity userActivity = this.findOrCreateUserIncityWarActivity(userId, activityId, true);
        int remainFightCount = this.getRemainFightCount(userActivity);
        Assertion.isTrue(remainFightCount > 0, RPCErrorType.ErrorDataError, "user fight count not enought!user=%d, activityId=%d, remianFightCount=%d", userId,
                activityId, remainFightCount);
        String key = UUID.randomUUID().toString().replaceAll("-", "");
        userActivity.setSecretKey(key);
        this.update(userActivity);
        return key;
    }

    public void checkData(UserInfo user, InCityWarActivityConf activityConf, String key, String summary, String checksum) {
        UserIncityWarActivity userActivity = this.findOrCreateUserIncityWarActivity(user.getId(), activityConf.id(), false);
        //Assertion.isTrue(key.equals(userActivity.getSecretKey()), "checkInCityWar user %d key not match! required key=%s, input key=%s", user.getId(), userActivity.getSecretKey(), key);
        
        ClientBattleData clientBattleData = new ClientBattleData(user.getId(), summary);
        
        String myCheckSum = clientBattleData.getMyCheckSum();
        Assertion.isTrue(myCheckSum.equals(checksum), "checkInCityWar user %d checksum error! summary=%s, myChecksum=%s, input checksum=%s", user.getId(), summary, myCheckSum, checksum);
        String killRecord = String.valueOf(clientBattleData.getKillRecord());
        UserInCityWarActivityBattleData userBattleData = this.getOrCreateBattleData(user.getId());
        float point = clientBattleData.getScore();
        if (killRecord != null && killRecord.length() > 4) {
            checkKillDataStep(user.getId(), point, clientBattleData, userBattleData.getData());
        }
        if (point > 0) {
            checkProperty(userActivity, clientBattleData.getCoreLevel(), clientBattleData.getWeaponLevel(), clientBattleData.getCoreDetail());
        }
        String dataChecksum = clientBattleData.getDataCheckSum();
        Assertion.isTrue(dataChecksum.equals(userBattleData.getDataChecksum()), "checkInCityWar user %d. monster data checksum not same! checksum db: %s checksum client: %s", user.getId(), userBattleData.getDataChecksum(), dataChecksum);
    }

    public RPCFinishInCityWarActivityBattle.Response finishBattle(UserInfo user, InCityWarActivityConf conf, String key, String summary, String checksum) {
        long activityId = conf.getBase().getId();
        String myCheckSum = Hashing.sha256().hashString(summary, StandardCharsets.UTF_8).toString();
        Assertion.isTrue(myCheckSum.equals(checksum), "checksum error! summary=%s, mychecksum=%s, inputchecksum=%s", summary, myCheckSum,
                checksum);
        UserIncityWarActivity userActivity = this.findOrCreateUserIncityWarActivity(user.getId(), activityId, true);
        Assertion.isTrue(key.equals(userActivity.getSecretKey()), "key not match! requiredkey=%s, inputkey=%s", userActivity.getSecretKey(), key);

        Map m = JsonUtils.fromStringToMap(summary);
        Assertion.isTrue(m != null, "summary invalid!summary=%s", summary);

        //LoggerService.error("Summary={}", summary);

        String keyInSummary = m.get("key").toString();
        Assertion.isTrue(key.equals(keyInSummary), "key in summary not match! keyInRequest=%s, keyInSummary=%s", key, keyInSummary);

        int remainFightCount = this.getRemainFightCount(userActivity);
        Assertion.isTrue(remainFightCount > 0, RPCErrorType.ErrorDataError, "user fight count not enought!user=%d, activityId=%d, remianFightCount=%d", user.getId(),
                activityId, remainFightCount);

        float pointF = Float.parseFloat(m.get("point").toString());
        int point = (int) pointF;
        int killCount = Integer.parseInt(m.get("killCount").toString());

        Object killRecordJson = m.get("killRecord");
        String killRecordJsonStr = String.valueOf(killRecordJson);
        int weaponLevel = Integer.parseInt(m.get("level").toString());
        UserInCityWarActivityBattleData battleData = this.getOrCreateBattleData(user.getId());
        LoggerService.debug("killRecordJsonStr={}", killRecordJsonStr);
        if (killRecordJsonStr != null && killRecordJsonStr.length() > 2) {
            if (ValveManager.instance.checkInCityWarFinishKillData()) {
                Map<Integer, Integer> killRecord = parseKillRecord((Map<Object, Object>) killRecordJson);
                //Assertion.isTrue(killRecord != null, "can not find killRecord in summary!maybe cheat user!");
                checkKillData(user.getId(), weaponLevel, pointF, killCount, killRecord, battleData.getData());
            }
        } else {
            Assertion.isTrue(point == 0, "there is no kill record, have point is illegal, maybe cheat user:%d, point:%d", user.getId(), point);
        }

        if (ValveManager.instance.checkInCityWarFinish()) {
            checkScoreValidation(user.getId(), point, conf);
            //Integer maxScore = conf.getLevelScoreLimitMap().get(userActivity.getWeaponLevel() + 1);
            //if (maxScore != null) {
            //    Assertion.isTrue(point < maxScore.intValue(), "incitywar level limit - user point invalid , user point %d, server max %d", point, maxScore);
            //    LoggerService.debug("incitywar level limit - check ok, user point {}, server max {}", point, maxScore);
            //} else {
            //    LoggerService.debug("incitywar level limit - check not work, user point {}, server max", point);
            //}
        } else {
            LoggerService.debug("incitywar level limit - not open");
        }

        int coreLevel = Integer.parseInt(m.get("coreLevel").toString());
        Object coreDetail = m.get("coreDetail");
        if (ValveManager.instance.checkInCityWarFinishProp() && point > 0) {
            checkProperty(userActivity, coreLevel, weaponLevel, coreDetail);
        }
        String dataChecksum = m.get("datachecksum").toString();
        Assertion.isTrue(dataChecksum.equals(battleData.getDataChecksum()), "monster data checksum not same!checksum database: %s  checksum client: %s",
                battleData.getDataChecksum(), dataChecksum);

        if (point > userActivity.getTodayBestScore()) {
            userActivity.setTodayBestScore(point);
        }
        long battleTime = Math.min(Time.nowLong(), conf.getBase().getEndTime() * Time.Second - 1); //这个主要是处理跨天的一些极端情况        
        if (point > userActivity.getBestScore()) {
            userActivity.setBestScore(point);
            userActivity.setBestScoreTime(battleTime);
            if (userActivity.getBestScore() >= conf.getRankScoreLimit()) {
                addGlobalScore(user, conf, userActivity.getBestScore(), battleTime);
            }
        }
        userActivity.setFightCount(userActivity.getFightCount() + 1);
        userActivity.setSecretKey("");
        this.update(userActivity);
        boolean freeFight = userActivity.getFightCount() <= GlobalConf.instance.getInCityWarActivityFreeCount();

        float costTime = m.containsKey("time") ? Float.parseFloat(m.get("time").toString()) : 0f;
        addBattleLog(user.getId(), activityId, summary, point, freeFight, battleTime, costTime, userActivity.getCurStage());
        RPCFinishInCityWarActivityBattle.Response response = new RPCFinishInCityWarActivityBattle.Response();
        response.fightCount = this.getRemainFightCount(userActivity);
        response.rewards = conf.computeScoreReward(point, userActivity.getEnterCityLevel());
        CommonResponse.getUpdate(user.getId()).inCityWarActivityRemind = this.getRemainFightCount(userActivity) > 0;
        return response;
    }

    // 每隔一段时间检查一下客户端的杀敌数据
    private void checkKillDataStep(final long userId, final float point, ClientBattleData clientBattleData, final List<Integer> userBattleData) {
        final int killCount = clientBattleData.getKillCount();
        final Object clientKillRecord = clientBattleData.getKillRecord();
        Map<Integer, Map<Integer, Integer>> killRecordMap = parseKillRecord((List<Object>) clientKillRecord);
        Map<Integer, Map<Integer, Integer>> userMonsterMap = parseUserMonsterData(userBattleData);
        InCityWarActivityWeaponLevelConf weaponLevelConf = ConfigManager.getInstance().getInCityWarActivityWeaponLevelConf(clientBattleData.getWeaponLevel());
        Map<Integer, InCityWarActivityMonsterConf> monsterConfMap = ConfigManager.getInstance().getInCityWarActivityMonsterConfMap();
        int killCountFromData = 0;
        float scoreFromData = 0.0f;
        DecimalFormat df = new DecimalFormat("0.000");
        for (Entry<Integer, Map<Integer, Integer>> killRecord : killRecordMap.entrySet()) {
            Integer time = killRecord.getKey();
            Map<Integer, Integer> userCountMap = userMonsterMap.get(time);
            Assertion.notNull(userCountMap, "checkKillDataStep user %d point %f time %d is invalid.", userId, point, time);
            for (Entry<Integer, Integer> ent : killRecord.getValue().entrySet()) {
                Integer gid = ent.getKey();
                Assertion.isTrue(userCountMap.containsKey(gid), "checkKillDataStep user %d point %f time %d monster gid %d is invalid. client0=%s, user=%s",
                        userId, point, time, gid, JsonUtils.toString(killRecord.getValue()), JsonUtils.toString(userCountMap));
                InCityWarActivityMonsterConf conf = monsterConfMap.get(gid);
                Assertion.notNull(conf, "checkInCityWar user %d point %f time %d InCityWarActivityMonsterConf gid %d is null.", userId, point, time, gid);
                Integer count = userCountMap.get(gid);
                killCountFromData += ent.getValue();
                for (int i = 0; i < ent.getValue(); i++) {
                    scoreFromData += Float.valueOf(df.format(conf.getPoints() * weaponLevelConf.getScoreRate() / 1000.0f));
                }
                Assertion.isTrue(ent.getValue() <= count, "checkKillDataStep user %d point %f time %d monster %d client-count %d count %d is invalid. client0=%s, user=%s",
                        userId, point, time, gid, ent.getValue(), count, clientKillRecord, JsonUtils.toString(userMonsterMap));
            }
        }
        Assertion.isTrue(killCountFromData == killCount, "checkKillDataStep user %d kill count=%d, client kill count=%d.", userId, killCountFromData, killCount);
        Assertion.isTrue(Math.abs((int) scoreFromData - (int) point) <= 100, "checkKillDataStep user %d point=%f, client point=%f.", userId, scoreFromData, point);
    }
    
    private Map<Integer, Map<Integer, Integer>> parseUserMonsterData(List<Integer> userBattleData) {
        final int flag = -10000;
        Map<Integer, Map<Integer, Integer>> userBattleDataMap = Maps.newTreeMap();
        //数据格式是 -10000,t, hpRate, gid, count, area, gid, count, area, .... , -10000,.....
        for (int idx = 0; idx < userBattleData.size(); ) {
            if (userBattleData.get(idx) != flag) {
                break;
            }
            idx++;
            Map<Integer, Integer> countMap = userBattleDataMap.computeIfAbsent(userBattleData.get(idx), v -> Maps.newHashMap());
            idx++;
            idx++;
            for (; idx < userBattleData.size(); ) {
                int gid = userBattleData.get(idx);
                if (gid == flag) {
                    break;
                }
                int count = userBattleData.get(idx + 1);
                countMap.merge(gid, count, Integer::sum);
                idx += 3;
            }
        }
        Map<Integer, InCityWarActivityMonsterConf> monsterConfMap = ConfigManager.getInstance().getInCityWarActivityMonsterConfMap();
        Map<Integer, Map<Integer, Integer>> resultMap = Maps.newTreeMap();
        for (Entry<Integer, Map<Integer, Integer>> entry : userBattleDataMap.entrySet()) {
            int time = entry.getKey();
            Map<Integer, Integer> monsterMap = resultMap.computeIfAbsent(time, v -> Maps.newHashMap());
            for (Entry<Integer, Integer> monsters : entry.getValue().entrySet()) {
                int gid = monsters.getKey();
                int count = monsters.getValue();
                monsterMap.merge(gid, count, Integer::sum);
                InCityWarActivityMonsterConf conf = monsterConfMap.get(gid);
                if (conf.getTotalDeathCallData() != null) {
                    List<Integer> totalDeathCallData = conf.getTotalDeathCallData();
                    for (int i = 0; i < totalDeathCallData.size(); i += 2) {
                        int deathCallGid = totalDeathCallData.get(i);
                        int deathCallCount = totalDeathCallData.get(i + 1);
                        monsterMap.merge(deathCallGid, deathCallCount * count, Integer::sum);
                    }
                }
            }
        }
        return resultMap;
    }

    /**
     * 校验战斗数据是不是正确
     *
     * @param point
     * @param killCount
     * @param killRecord
     * @param data
     */
    private void checkKillData(long userId, int weaponLevel, float point, int killCount, Map<Integer, Integer> killRecord, List<Integer> data) {
        int serverKillCount = 0;
        float serverPoint = 0.0f;
        InCityWarActivityWeaponLevelConf weaponLevelConf = ConfigManager.getInstance().getInCityWarActivityWeaponLevelConf(weaponLevel);
        Map<Integer, InCityWarActivityMonsterConf> monsterConfMap = ConfigManager.getInstance().getInCityWarActivityMonsterConfMap();
        Map<Integer, Integer> monsterRecord = parseMonsterData(data);
        DecimalFormat df = new DecimalFormat("0.000");
        for (Entry<Integer, Integer> entry : killRecord.entrySet()) {
            int gid = entry.getKey();
            int count = entry.getValue();
            serverKillCount += count;
            InCityWarActivityMonsterConf conf = monsterConfMap.get(gid);
            for (int i = 0; i < count; i++) {
                serverPoint += Float.valueOf(df.format(conf.getPoints() * weaponLevelConf.getScoreRate() / 1000.0f));
            }
            int serverMaxCount = monsterRecord.containsKey(gid) ? monsterRecord.get(gid) : 0;
            Assertion.isTrue(count <= serverMaxCount, "client monster kill count exceed server max count! user %d gid=%d, client kill count=%d, server max count=%d", userId, gid, count, serverMaxCount);
        }
        Assertion.isTrue(serverKillCount == killCount, "server kill count not equal killCount! user %d server kill count=%d, client kill count=%d", userId, serverKillCount, killCount);
        Assertion.isTrue(Math.abs((int)serverPoint -(int)point) <= 100, "server point not equal client point! user %d server point=%f, client point=%f", userId, serverPoint, point);

    }

    /**
     * 校验参与玩家战斗数据是否与后端对应的上
     *
     * @param userActivity
     * @param coreLevel
     * @param weawonLevel
     * @param coreDetail
     */
    private void checkProperty(UserIncityWarActivity userActivity, int coreLevel, int weawonLevel, Object coreDetail) {
        UserIncityWarCoreChip userIncityWarCoreChip = findOrCreateUserIncityWarCoreChip(userActivity.getUserId(), false);

        Assertion.isTrue(userIncityWarCoreChip != null, RPCErrorType.ErrorDataError, "user %d has no core chip for check battle data", userActivity.getUserId());
        Assertion.isTrue(userIncityWarCoreChip.getLevel() == coreLevel, "core chip level not match : client = %d, server = %d",
                coreLevel, userIncityWarCoreChip.getLevel());
        Assertion.isTrue(userActivity.getWeaponLevel() == weawonLevel, "weapon level not match : client = %d, server = %d",
                weawonLevel, userActivity.getWeaponLevel());

        if (coreDetail != null && String.valueOf(coreDetail).length() > 2) {
            Map<Object, Object> enhanceChipMap = (Map<Object, Object>) coreDetail;
            Map<Integer, ClientUploadEnhanceChip> clientUploadEnhanceChipMap = Maps.newHashMap();
            for (Entry entry : enhanceChipMap.entrySet()) {
                int gid = Integer.parseInt(entry.getKey().toString());
                ClientUploadEnhanceChip clientChip = JSON.parseObject(entry.getValue().toString(), ClientUploadEnhanceChip.class);
                clientUploadEnhanceChipMap.put(gid, clientChip);
            }
            List<UserIncityWarEnhanceChip> userEnhanceChips = findOrInitUserIncityWarEnhanceChipList(userActivity.getUserId(), false);

            for (UserIncityWarEnhanceChip userEnhanceChip : userEnhanceChips) {
                if (userEnhanceChip.getLevel() > 0) {
                    ClientUploadEnhanceChip clientUploadEnhanceChip = clientUploadEnhanceChipMap.get(userEnhanceChip.getGid());
                    Assertion.isTrue(clientUploadEnhanceChip != null && clientUploadEnhanceChip.getLevel() == userEnhanceChip.getLevel(), "User %d client " +
                            "enhance chip %d level %d not match " +
                            "server level %d", userActivity.getUserId(), userEnhanceChip.getGid(), clientUploadEnhanceChip != null ? clientUploadEnhanceChip.getLevel() : 0, userEnhanceChip.getLevel());

                    InCityWarActivityEnhanceChipConf enhanceChipConf =
                            ConfigManager.getInstance().getInCityWarActivityEnhanceChipMap().get(userEnhanceChip.getGid());
                    List<Double> serverEffects = null;
                    for (InCityWarActivityEnhanceChipConf.NeedPoint needed : enhanceChipConf.getLevConfs()) {
                        if (needed.getIdx() == ConfUtil.getDataLevel(userEnhanceChip.getLevel())) {
                            serverEffects = needed.getEffectValues();
                            break;
                        }
                    }
                    Assertion.isTrue(serverEffects != null, "user %d has no level %d effect", userActivity.getUserId(), clientUploadEnhanceChip.getLevel());
                    compareEffects(userActivity.getUserId(), userEnhanceChip.getGid(), clientUploadEnhanceChip.getEffect(), serverEffects);

                }
            }
        }

    }

    private void compareEffects(Long userId, int chipGid, List<Double> clientEffects, List<Double> serverEffects) {
        Assertion.isTrue(clientEffects.size() == serverEffects.size(), "User %d client enhance chip %d effects %s not match server effects %s", userId,
                chipGid, clientEffects.toString(), serverEffects.toString());

        int size = serverEffects.size();
        for (int i = 0; i < size; i++) {
            double differentValue = Math.abs(serverEffects.get(i) - serverEffects.get(i));
            Assertion.isTrue(differentValue <= 0.000001f, "user %d client value %s not equals server effect value %s", userId, clientEffects.toString(),
                    serverEffects.toString());
        }

    }


    private static class ClientUploadEnhanceChip {
        private int level;
        private List<Double> effect;

        public int getLevel() {
            return level;
        }

        public void setLevel(int level) {
            this.level = level;
        }

        public List<Double> getEffect() {
            return effect;
        }

        public void setEffect(List<Double> effect) {
            this.effect = effect;
        }
    }

    private Map<Integer, Integer> parseMonsterData(List<Integer> data) {
        int index = 0;
        Map<Integer, Integer> m = new HashMap<>();
        //数据格式是 -10000,t, hpRate, gid, count, area, gid, count, area, .... , -10000,.....
        while (index < data.size()) {
            if (data.get(index) != -10000) {
                break;
            }
            index++; //跳过-10000这个表示符号

            index++; //跳过 t这个时间标识符号

            index++; //跳过 hpRate这个血量符号
            while (index < data.size()) {
                int gid = data.get(index);
                if (gid == -10000) {
                    break;
                }
                int count = data.get(index + 1);
                addCount(m, gid, count);
                index += 3;
            }
        }
        Map<Integer, InCityWarActivityMonsterConf> monsterConfMap = ConfigManager.getInstance().getInCityWarActivityMonsterConfMap();
        Map<Integer, Integer> resultMap = new HashMap<>();
        for (Entry<Integer, Integer> entry : m.entrySet()) {
            int gid = entry.getKey();
            int count = entry.getValue();
            addCount(resultMap, gid, count);
            InCityWarActivityMonsterConf conf = monsterConfMap.get(gid);
            if (conf.getTotalDeathCallData() != null) {
                List<Integer> totalDeathCallData = conf.getTotalDeathCallData();
                for (int i = 0; i < totalDeathCallData.size(); i += 2) {
                    int deathCallGid = totalDeathCallData.get(i);
                    int deathCallCount = totalDeathCallData.get(i + 1);
                    addCount(resultMap, deathCallGid, deathCallCount * count);
                }
            }
        }
        return resultMap;
    }

    private void addCount(Map<Integer, Integer> map, int gid, int count) {
        if (map.containsKey(gid)) {
            map.put(gid, map.get(gid) + count);
        } else {
            map.put(gid, count);
        }
    }
    
    private Map<Integer, Map<Integer, Integer>> parseKillRecord(List<Object> killRecoredList) {
        Map<Integer, Map<Integer, Integer>> monsters = Maps.newTreeMap();
        if (killRecoredList == null) {
            return monsters;
        }
        for (Object rec : killRecoredList) {
            List<Integer> monster = (List<Integer>) rec;
            Map<Integer, Integer> countMap = monsters.computeIfAbsent(monster.get(1), n -> Maps.newHashMap());
            countMap.merge(monster.get(0), 1, Integer::sum);
        }
        return monsters;
    }

    private Map<Integer, Integer> parseKillRecord(Map<Object, Object> map) {
        if (map == null) {
            return null;
        }
        Map<Integer, Integer> killRecord = new HashMap<>();
        for (Entry<Object, Object> entry : map.entrySet()) {
            int gid = Integer.parseInt(entry.getKey().toString());
            int count = Integer.parseInt(entry.getValue().toString());
            killRecord.put(gid, count);
        }

        return killRecord;
    }


    private void addGlobalScore(final UserInfo user, final InCityWarActivityConf conf, final int bestScore, final long battleTime) {
        ScheduleEventManager.instance.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                JdbcDBTool dbTool = storageManager.getWriteCrossMineDbTool();
                long userId = user.getId();
                long activityId = conf.getBase().getId();
                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                String userName = user.getName();
                long allianceId = user.getAllianceId();
                String allianceName = null;
                String allianceShortName = null;
                if (user.hasAlliance()) {
                    WorldAlliance alliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);
                    if (alliance != null) {
                        allianceName = alliance.getName();
                        allianceShortName = alliance.getShortName();
                    }
                }

                List<IncityWarGlobalScore> list = dbTool.queryList("select * from " + IncityWarGlobalScore.EntryTableName + " where user_id=? and activity_id=?", IncityWarGlobalScore.class, new Object[]{userId, activityId});
                boolean update = list.size() > 0;
                IncityWarGlobalScore scoreRecord = update ? list.get(0) : new IncityWarGlobalScore();
                scoreRecord.setUserId(userId);
                scoreRecord.setActivityId(activityId);
                scoreRecord.setGroupId(conf.getGroupId());
                scoreRecord.setUserName(userName);
                scoreRecord.setIcon(user.getSystemIcon());
                scoreRecord.setCustomIcon(user.getCustomIcon());
                scoreRecord.setIconBox(user.getIconBox());
                scoreRecord.setAllianceId(allianceId);
                scoreRecord.setAllianceName(allianceName);
                scoreRecord.setAllianceShortName(allianceShortName);
                scoreRecord.setScore(bestScore);
                scoreRecord.setFightTime(battleTime);
                scoreRecord.setServerId(ConstantConfig.server_id);
                if (update) {
                    dbTool.update(scoreRecord);
                } else {
                    dbTool.save(scoreRecord);
                }
            }
        });

    }

    private void addBattleLog(long userId, long activityId, String summary, int score, boolean freeFight, long battleTime, float costTime, int curStage) {
        UserInCitywarActivityBattleLog battleLog = new UserInCitywarActivityBattleLog();
        battleLog.setUserId(userId);
        battleLog.setActivityId(activityId);
        battleLog.setSummary(summary);
        battleLog.setScore(score);
        battleLog.setFreeFight(freeFight);
        battleLog.setCreateTime(battleTime);
        battleLog.setCostTime(costTime);
        battleLog.setCurStage(curStage);
        this.storageManager.create(battleLog);
    }

    @Deprecated
    public boolean addDailyRewardEvent(InCityWarActivityConf conf, long dailyScoreRewardTime) {
        String sql = "select user_id, max(score) as bestscore from " + UserInCitywarActivityBattleLog.EntryTableName
                + " where create_time >= ? and create_time < ? group by user_id";
        final Map<Long, Integer> userScoreMap = new HashMap<>();
        this.storageManager.getDbTool().getJdbcTemplate().query(sql, new Object[]{dailyScoreRewardTime - Time.Day, dailyScoreRewardTime}, new ResultSetExtractor() {

            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    long userId = rs.getLong("user_id");
                    int bestscore = rs.getInt("bestscore");
                    userScoreMap.put(userId, bestscore);
                }
                return null;
            }
        });
        LoggerService.debug("add FinishInCitywarActivityDailyRewardEvent! size={}", userScoreMap.size());
        if (userScoreMap.size() > 0) {
            ScheduleEventManager.instance.submit(new FinishInCitywarActivityDailyRewardEvent(conf.getBase().getId(), userScoreMap, dailyScoreRewardTime));
        }
        return userScoreMap.size() > 0;

    }

    @Deprecated
    public void giveDailyReward(long activityId, long rewardTime, long userId, int score) {
        if (!WorldUserManager.getInstance().isLocalUser(userId)) {
            LoggerService.debug("InCityWarActivity daily reward, not local user!user={}", userId);
            return;
        }

        UserIncityWarActivity userActivity = this.findOrCreateUserIncityWarActivity(userId, activityId, false);
        if (userActivity.getDailyRewardTime() < rewardTime) {
            userActivity.setDailyRewardTime(rewardTime);
            this.update(userActivity);
            InCityWarActivityConf conf = InCityWarActivityManager.instance.getActivity(activityId);
            if (conf == null) {
                LoggerService.debug("InCityWarActivity daily reward, give failed!can not find activity !user={}, score={}, rewardTime={}, activtyId={}", userId,
                        score, rewardTime, activityId);
            } else {
                Mails.sendIncityWarActivityDailyReward(userId, activityId, score, rewardTime, conf.computeScoreReward(score, userActivity.getEnterCityLevel()));
                LoggerService.debug("InCityWarActivity daily reward, give success!user={}, score={}, rewardTime={}", userId, score, rewardTime);
            }
        } else {
            LoggerService.debug("InCityWarActivity daily reward, already give reward!user={}, score={}, rewardTime={}", userId, score, rewardTime);
        }

    }

    public void addFinalRankRewardEvent(final InCityWarActivityConf conf) {
        String sql = "select user_id, server_id ,score from " + IncityWarGlobalScore.EntryTableName
                + " where activity_id=? and group_id=? order by score desc, fight_time asc";
        final Map<Long, int[]> userRankMap = new HashMap<>();
        this.storageManager.getReadCrossMineDbTool().getJdbcTemplate().query(sql, new Object[]{conf.getBase().getId(), conf.getGroupId()},
                new ResultSetExtractor() {

                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        int rank = 1;
                        while (rs.next()) {
                            int serverId = rs.getInt("server_id");
                            if (serverId == ConstantConfig.server_id) {
                                long userId = rs.getLong("user_id");
                                int score = rs.getInt("score");
                                int[] rankAndScore = new int[2];
                                rankAndScore[0] = rank;
                                rankAndScore[1] = score;
                                userRankMap.put(userId, rankAndScore);
                            }
                            rank++;
                        }
                        return null;
                    }
                });
        LoggerService.debug("add FinishInCitywarActivityFinalRankEvent! size={}", userRankMap.size());
        if (userRankMap.size() > 0) {
            ScheduleEventManager.instance.submit(new FinishInCitywarActivityFinalRankEvent(conf.getBase().getId(), userRankMap));
        }
    }

    public void giveFinalReward(long activityId, long userId, int rank, int score) {
        if (!WorldUserManager.getInstance().isLocalUser(userId)) {
            LoggerService.debug("InCityWarActivity final rank, not local user!user={}", userId);
            return;
        }

        UserIncityWarActivity userActivity = this.findOrCreateUserIncityWarActivity(userId, activityId, false);
        if (userActivity.getFinalRewardTime() == 0) {
            userActivity.setFinalRewardTime(Time.nowLong());
            this.update(userActivity);
            InCityWarActivityConf conf = InCityWarActivityManager.instance.getActivity(activityId);
            if (conf != null) {
                List<Reward> rankRewards = conf.getRankReward(rank);
                if (rankRewards != null) {
                    Mails.sendIncityWarActivityFinalRankReward(userId, activityId, rank, score, rankRewards);
                    LoggerService.debug("InCityWarActivity final rank, send rank rewards!user={}, activityId={}, rank={}, score={}", userId, activityId, rank,
                            score);
                } else {
                    LoggerService.debug("InCityWarActivity final rank, can not find rank reward config!user={}, activityId={}, rank={}, score={}", userId,
                            activityId, rank, score);
                }
            } else {
                LoggerService.error("InCityWarActivity final rank, can not find activity conf!user={}, activityId={}, rank={}, score={}", userId, activityId,
                        rank, score);
            }
        } else {
            LoggerService.debug("InCityWarActivity final rank, user already give reward!user={}, activityId={}, rank={}, score={}, oldrewardtime={}", userId,
                    activityId, rank, score, userActivity.getFinalRewardTime());

        }

    }

    public Integer queryUserRank(UserIncityWarActivity userActivity, InCityWarActivityConf conf) {
        if (userActivity.getBestScore() == 0) {
            return null;
        }
        JdbcDBTool dbtool = this.storageManager.getReadCrossMineDbTool();
        int rank = dbtool.getJdbcTemplate().queryForInt(
                "select count(*) from " + IncityWarGlobalScore.EntryTableName
                        + " where activity_id=? and group_id=? and (score > ? or (score = ? and fight_time < ?))",
                new Object[]{conf.getBase().getId(), conf.getGroupId(), userActivity.getBestScore(), userActivity.getBestScore(),
                        userActivity.getBestScoreTime()});
        rank += 1;
        return rank;
    }

    public List<ViewUserSimple> queryRankList(long activityId, int count) {
        List<IncityWarGlobalScore> list = rankCacheMap.get(activityId);
        if (list == null) {
            return Lists.newArrayList();
        } else {
            List<ViewUserSimple> views = Lists.newArrayList();
            for (int i = 0; i < Math.min(count, list.size()); ++i) {
                IncityWarGlobalScore score = list.get(i);
                ViewUserSimple viewUser = new ViewUserSimple();
                viewUser.id = score.getUserId();
                viewUser.name = score.getUserName();
                viewUser.iconBox = score.getIconBox();
                viewUser.icon = score.getIcon();
                viewUser.customIcon = score.getCustomIcon();
                viewUser.allianceId = score.getAllianceId();
                viewUser.allianceFullName = score.getAllianceName();
                viewUser.allianceShortName = score.getAllianceShortName();
                viewUser.serverId = score.getServerId();
                int cnServerId = GameUtility.transferServerIdByDataServerId(score.getServerId());
                viewUser.cnServerId = cnServerId > 0 ? cnServerId : null;

                viewUser.commonRankIndex = i + 1;
                viewUser.commnRankScore = (long) score.getScore();
                views.add(viewUser);
            }
            return views;
        }
    }
    
    public ViewUserSimple queryUserRank(long userId, long activityId) {
        List<ViewUserSimple> rankInfoList = queryRankList(activityId, 100);
        Optional<ViewUserSimple> userRankInfo = rankInfoList.stream().filter(rank -> {
            return rank.id == userId;
        }).findFirst();
        ViewUserSimple userRank = null;
        if (userRankInfo.isPresent()) {
            userRank = userRankInfo.get();
        } else {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            userRank = new ViewUserSimple();
            if (user == null) {
                return userRank;
            }
            userRank.id = user.getId();
            userRank.name = user.getName();
            userRank.icon = user.getSystemIcon();
            userRank.customIcon = user.getCustomIcon();
            userRank.iconBox = user.getIconBox();
            if (user.hasAlliance()) {
                WorldAlliance allianceRead = WorldAllianceManager.getInstance().getAllianceRead(user.getAllianceId());
                if (allianceRead != null) {
                    userRank.allianceId = user.getAllianceId();
                    userRank.allianceShortName = allianceRead.getShortName();
                    userRank.allianceFullName = allianceRead.getName();
                }
            }
            userRank.serverId = ConstantConfig.server_id;
            int cnServerId = GameUtility.transferServerIdByDataServerId(userRank.serverId);
            userRank.cnServerId = cnServerId > 0 ? cnServerId : null;
            userRank.commonRankIndex = 0;
            userRank.commnRankScore = 0l;
            UserIncityWarActivity userActivity = findOrCreateUserIncityWarActivity(userId, activityId, true);
            if (userActivity != null) {
                userRank.commnRankScore = (long) userActivity.getBestScore();
            }
        }
        return userRank;
    }

    public void refreshGlobalScoreRankCache(long currentActivityId, int currentGroupId) {
        queryGlobalScoreRankFromDb(currentActivityId, currentGroupId, InCityWarActivityManager.CURRENT_ACTIVITY_CACHE_RANK_COUNT);
        List<ActivityInCitywarState> states = this.storageManager.getDbTool().queryList(
                "select * from " + ActivityInCitywarState.EntryTableName + " where activity_id < ? limit 10", ActivityInCitywarState.class,
                new Object[]{currentActivityId});
        for (ActivityInCitywarState state : states) {
            if (!rankCacheMap.containsKey(state.getActivityId())) {
                queryGlobalScoreRankFromDb(state.getActivityId(), state.getGroupId(), InCityWarActivityManager.HISTORY_ACTIVITY_CACHE_RANK_COUNT);
            }
        }
    }

    private List<IncityWarGlobalScore> queryGlobalScoreRankFromDb(long activityId, int groupId, int count) {
        JdbcDBTool dbtool = this.storageManager.getReadCrossMineDbTool();
        List<IncityWarGlobalScore> scores = dbtool.queryList(
                "select * from " + IncityWarGlobalScore.EntryTableName + " where activity_id=? and group_id=? order by score desc, fight_time asc limit ?",
                IncityWarGlobalScore.class, new Object[]{activityId, groupId, count});
        rankCacheMap.put(activityId, scores);
        return scores;
    }

    public RPCGetInCityWarActivityRank.Response getInCitywarActivityRank(long userId, InCityWarActivityConf activityConf) {
        RPCGetInCityWarActivityRank.Response response = new RPCGetInCityWarActivityRank.Response();
        response.currentRank = new ViewInCitywarActivityRank();
        response.currentRank.activityId = activityConf.id();
        response.currentRank.myRank = queryUserRank(userId, activityConf.id());
        response.currentRank.ranks = queryRankList(activityConf.id(), InCityWarActivityManager.CURRENT_ACTIVITY_CACHE_RANK_COUNT);
        response.historyRanks = Lists.newArrayList();
        response.rankScoreLimit = activityConf.getRankScoreLimit();
        return response;
    }

    public boolean getRemindStatus(UserInfo user) {
        InCityWarActivityConf conf = InCityWarActivityManager.instance.getCurrentActivityConf();
        if (conf == null) {
            return false;
        }
        int userCityLevel = CityService.instance.getCityLevel(user.getId());
        if (userCityLevel < conf.getUserMinCityLevel()) {
            return false;
        }
        UserIncityWarActivity userActivity = InCityWarActivityService.instance.findOrCreateUserIncityWarActivity(user.getId(), conf.getBase().getId(), true);
        return this.getRemainFightCount(userActivity) > 0;
    }

    public void processCityUpgrade(long userId, int nextLevel) {
        InCityWarActivityConf conf = InCityWarActivityManager.instance.getCurrentActivityConf();
        if (conf != null && conf.getUserMinCityLevel() == nextLevel) {
            CommonResponse.getUpdate(userId).inCityWarActivityRemind = true;
            ActivityExhibitionItem item = conf.toExhibitonItem(userId);
            CommonResponse.addCreateView(userId, item);
        }
    }

    public int getActivityFinalCdTime(InCityWarActivityConf actConf, InCityWarActivityStageConf stageConf) {
        int nowBetweenSeconds = Time.nowInt() - actConf.getBase().getBeginTime();
        return stageConf.getCdTime() * 3600 - nowBetweenSeconds;
    }

    public UserInCityWarActivityBattleData getOrCreateBattleData(long userId) {
        UserInCityWarActivityBattleData battleData = storageManager.getCross(UserInCityWarActivityBattleData.class, userId);
        if (battleData == null) {
            battleData = new UserInCityWarActivityBattleData();
            battleData.setUserId(userId);
            battleData.setData(Lists.newArrayList());
            battleData.setMaxPoint(0);
            storageManager.create(battleData);
        }
        return battleData;
    }

    public UserInCityWarActivityBattleData generateBattleData(long userId, int stageLevel) {
        UserInCityWarActivityBattleData battleData = getOrCreateBattleData(userId);
        List<Integer> data = Lists.newArrayList();
        List<InCityWarActivityWaveConf> waveConfs = ConfigManager.getInstance().getInCityWarActivityWaveConfMap().get(stageLevel);
        for (InCityWarActivityWaveConf waveConf : waveConfs) {
            waveConf.addMonsterData(data);
        }
        battleData.setData(data);
        String checksum = Hashing.sha256().hashString(GameUtility.convertListToString(data), StandardCharsets.UTF_8).toString();
        battleData.setDataChecksum(checksum);

        int maxPoints = 0;
        int index = 0;
        Map<Integer, InCityWarActivityMonsterConf> monsterConfMap = ConfigManager.getInstance().getInCityWarActivityMonsterConfMap();

        while (index < data.size()) {
            if (data.get(index) == -10000) {
                if (index == data.size() - 1) {
                    throw new RuntimeException("Generate InCityWarActivity battledata error!data=" + JsonUtils.toString(data));
                }
                index += 3; //跳过time字段，hpRate字段
                while (index + 2 < data.size()) {
                    int gid = data.get(index);
                    if (gid == -10000) {
                        break;
                    }
                    int count = data.get(index + 1);
                    InCityWarActivityMonsterConf conf = monsterConfMap.get(gid);
                    if (conf == null) {
                        throw new RuntimeException(
                                "Generate InCityWarActivity battledata error!can not find monster conf!gid=" + gid + ",data=" + JsonUtils.toString(data));
                    }
                    maxPoints += conf.getTotalPoints() * count;
                    index += 3;
                }
            } else {
                break;
            }
        }
        if (index != data.size()) {
            throw new RuntimeException("Generate InCityWarActivity battledata error!data=" + JsonUtils.toString(data));
        }
        battleData.setMaxPoint(maxPoints);
        storageManager.update(battleData);
        return battleData;
    }

    public void broadcast(long actId) {
        List<IncityWarGlobalScore> firstThreeUserScore = rankCacheMap.get(actId);
        if (firstThreeUserScore == null || firstThreeUserScore.size() < 3) {
            return;
        }

        String userName1 = String.format("(%s)%s", GameUtility.transferServerIdStrByDataServerId(firstThreeUserScore.get(0).getServerId()),
                firstThreeUserScore.get(0).getUserName());
        String userName2 = String.format("(%s)%s", GameUtility.transferServerIdStrByDataServerId(firstThreeUserScore.get(1).getServerId()),
                firstThreeUserScore.get(1).getUserName());
        String userName3 = String.format("(%s)%s", GameUtility.transferServerIdStrByDataServerId(firstThreeUserScore.get(2).getServerId()),
                firstThreeUserScore.get(2).getUserName());
        TickerNoticeService.instance.addIncityWarTicker(userName1, userName2, userName3);
    }

    public void createTop10MailInfo(long aid) {
        InCityWarActivityConf actConf = InCityWarActivityManager.instance.getActivity(aid);
        if (actConf == null) {
            LoggerService.debug("InCityWar createTop10MailInfo activity id error {}", aid);
            return;
        }
        List<IncityWarGlobalScore> incityWarGlobalScores = queryGlobalScoreRankFromDb(actConf.id(), actConf.getGroupId(), TOP_10);
        String[] top10Names = new String[TOP_10];
        int idx = 0;
        for (IncityWarGlobalScore user : incityWarGlobalScores) {
            String serverIdStr = GameUtility.transferServerIdStrByDataServerId(user.getServerId());
            if (!StringUtils.isEmpty(user.getAllianceShortName())) {
                top10Names[idx++] = String.format("(%s) (%s)%s", serverIdStr, user.getAllianceShortName(), user.getUserName());
            } else {
                top10Names[idx++] = String.format("(%s) %s", serverIdStr, user.getUserName());
            }
        }
        top10BroadcastMail(actConf, top10Names);
    }

    private void top10BroadcastMail(InCityWarActivityConf actConf, String[] top10Names) {
        int now = Time.nowInt();
        BroadcastMail broadcast = new BroadcastMail();
        broadcast.setActivityId(actConf.id());
        broadcast.setTitleId(-1L);
        broadcast.setContentId(-1L);
        broadcast.setSendTime(now);
        broadcast.setStart(now);
        broadcast.setEnd(actConf.getBase().getEndTime() + BROADCAST_VALID_TIME);
        broadcast.setMailType(GameEnums.MailType.InCityWarActivityTop10);
        Map<String, String> extData = Maps.newHashMap();
        extData.put(TOP_10_KEY, JsonUtils.toString(top10Names));
        broadcast.setExtData(extData);
        MailService.instance.create(broadcast);
    }

    public void sendTop10Mail(UserInfo user, BroadcastMail broadcast) {
        InCityWarActivityConf actConf = InCityWarActivityManager.instance.getActivity(broadcast.getActivityId());
        if (actConf == null) {
            LoggerService.debug("inCityWar sendTop10Mail user {} aid {} actConf is null.", user.getId(), broadcast.getActivityId());
            return;
        }
        List<String> top10Names = (List<String>) JsonUtils.fromStringToList(broadcast.getExtData().get(TOP_10_KEY));
        String title = actConf.getBase().getl10nTextNull(InCityWarActivityConf.mail_title_top10, user.getLanguage());
        String content = actConf.getBase().getl10nTextNull(InCityWarActivityConf.mail_content_top10, user.getLanguage(),
                top10Names.get(0), top10Names.get(1), top10Names.get(2), top10Names.get(3), top10Names.get(4),
                top10Names.get(5), top10Names.get(6), top10Names.get(7), top10Names.get(8), top10Names.get(9));
        InCitywarActivityFinalRankMail mail = new InCitywarActivityFinalRankMail();
        mail.setMailType(broadcast.getMailType());
        mail.setSender(UserInfo.ADMIN_USER);
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setActivityId(broadcast.getActivityId());
        if (StringUtils.isNotBlank(title)) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(ServerEnums.MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        if (StringUtils.isNotBlank(content)) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(ServerEnums.MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        MailService.instance.createNewMail(mail);
    }

    public void checkScoreValidation(long userId, int score, InCityWarActivityConf conf) {
        if (conf == null) {
            LoggerService.debug("InCityWarActivityConf is null, user {} score {}, check score validity false.", userId, score);
            return;
        }
        UserIncityWarActivity userActInfo = findOrCreateUserIncityWarActivity(userId, conf.id(), true);
        int weaponLevel = 1;
        if (userActInfo != null) {
            weaponLevel = userActInfo.getWeaponLevel() + 1;
        }
        UserIncityWarCoreChip userCoreChip = findOrCreateUserIncityWarCoreChip(userId, false);
        int coreChipLevel = 0;
        if (userCoreChip != null) {
            coreChipLevel = userCoreChip.getLevel();
        }
        int totalPower = calcTotalPower(weaponLevel, coreChipLevel);
        Integer maxScore = conf.getMaxScore(totalPower);
        Assertion.isTrue(score <= maxScore, 
                "check InCityWar score. user %d score %d maxScore %d. weaponLevel=%d chipLevel=%d totalPower=%d.",
                userId, score, maxScore, weaponLevel, coreChipLevel, totalPower);
    }

    /**
     * 计算战力 防作弊专用, 和客户端显示的战力不是一回事
     * 
     * @param weaponLevel 炮塔等级
     * @param coreChipLevel 芯片等级
     * @return 战力
     */
    public int calcTotalPower(int weaponLevel, int coreChipLevel) {
        double totalPower = (960 + weaponLevel * 40) * (1 + weaponLevel / 3 * 0.125) * (1 + coreChipLevel * 0.006);
        return (int) totalPower;
    }

    /**
     * 计算战力 用的客户端的计算公式
     * @param weaponLevel 炮塔等级
     * @param coreChipLevel 芯片等级
     * @param log TestHandler的log
     * @return 战力
     */
    public int calcValidPower(int weaponLevel, int coreChipLevel, String[] log) {
        InCityWarActivityWeaponLevelConf weaponLevelConf = ConfigManager.getInstance().getInCityWarActivityWeaponLevelConf(weaponLevel);
        InCityWarActivityCoreChipConf chipConf = ConfigManager.getInstance().getInCityWarActivityCupLevelConfMap().get(coreChipLevel);
        float weaponRate = 0.0f;
        if (weaponLevelConf != null) {
            weaponRate = weaponLevelConf.getAttackRatio() / 1000.0f;
        }
        float chipRate = 0.0f;
        if (chipConf != null) {
            chipRate = chipConf.getAttackRastio() / 1000.0f;
        }
        double totalAttack = Math.floor(weaponLevelConf.getAttackShow().get(0) * (1 + weaponRate + chipRate));
        if (log != null && log.length > 0) {
            log[0] = String.format("weapon-power %d. conf: base-power=%d weaponRate=%f chipRate=%f",
                    (int) totalAttack, weaponLevelConf.getAttackShow().get(0), weaponRate, chipRate);
        }
        return (int) totalAttack;
    }
}