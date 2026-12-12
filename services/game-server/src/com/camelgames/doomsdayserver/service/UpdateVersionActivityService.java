package com.camelgames.doomsdayserver.service;

import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.VersionActState;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserUpdateVersionActivity;
import com.camelgames.doomsdayserver.configs.UpdateVersionActivityConf;
import com.camelgames.doomsdayserver.configs.UpdateVersionActivityConf.VersionUpdate;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateVersionGetReward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateVersionGetReward.Response;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.activity.common.UpdateVersionActivityManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class UpdateVersionActivityService {
    
    public static UpdateVersionActivityService instance;
    
    private GameStorageManager storageManager;
    
    public UpdateVersionActivityService() {
        instance = this;
    }
    
    public void processLogin(UserInfo user) {
        
    }
    
    /**
     * 玩家当前的状态
     * 
     * @param user
     * @return
     */
    public VersionActState versionState(UserInfo user) {
        UpdateVersionActivityConf conf = UpdateVersionActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            // 默认2，不让活动展示 
            return VersionActState.RewardReceived;
        }
        VersionActState state = VersionActState.NotUpdate;
        for (VersionUpdate v : conf.getVersionList()) {
            if (!user.getLoginChannel().equals(v.getChannel())) {
                continue;
            }
            if (StringUtils.isBlank(v.getVersion())) {
                LoggerService.debug("user {} act id {} conf version is null.", user.getId(), conf.getBase().getId());
                continue;
            }
            if (userVersionBiggerThanConf(user.getClientVersion(), v.getVersion())) {
                LoggerService.debug("user {} user-V {} >= conf-V {}.", user.getId(), user.getClientVersion(), v.getVersion());
                state = VersionActState.UpdateNotReward;
                break;
            }
        }
        
        long aid = conf.getBase().getId();
        UserUpdateVersionActivity userActInfo = getUserUpdateVersionActivity(user.getId(), aid);
        long now = Time.nowLong();
        if (userActInfo == null) {
            userActInfo = new UserUpdateVersionActivity();
            userActInfo.setUserId(user.getId());
            userActInfo.setActivityId(aid);
            userActInfo.setEnterTime(now);
            userActInfo.setRewardState(state.id());
            create(userActInfo);
            LoggerService.debug("user {} create UserUpdateVersionActivity {}", user.getId(), userActInfo.toString());
        }
        // 玩家若已领取奖励，则不去更新state
        if (userActInfo.getRewardState() != state.id()
                && userActInfo.getRewardState() != VersionActState.RewardReceived.id()) {
            userActInfo.setRewardState(state.id());
            update(userActInfo);
            LoggerService.debug("user {} update UserUpdateVersionActivity {}", user.getId(), userActInfo.toString());
        }
        state = VersionActState.valueOf(userActInfo.getRewardState());
        return state;
    }
    
    /**
     * 判断用户版本是否大于配置的版本
     * 
     * @param clientVersion 三段式版本号
     * @param confVersion 三段式版本号
     * @return
     */
    private boolean userVersionBiggerThanConf(String clientVersion, String confVersion) {
        if (StringUtils.isBlank(clientVersion) || StringUtils.isBlank(confVersion)) {
            return false;
        }
        String[] confArr = confVersion.split("\\.");
        String[] userArr = clientVersion.split("\\.");
        if (Integer.parseInt(userArr[0]) > Integer.parseInt(confArr[0])
                || (Integer.parseInt(userArr[0]) == Integer.parseInt(confArr[0]) && Integer.parseInt(userArr[1]) > Integer.parseInt(confArr[1]))
                || (Integer.parseInt(userArr[0]) == Integer.parseInt(confArr[0]) && Integer.parseInt(userArr[1]) == Integer.parseInt(confArr[1]) && Integer.parseInt(userArr[2]) >= Integer.parseInt(confArr[2]))) {
            return true;
        }
        return false;
    }

    public UpdateVersionActivityConf.VersionUpdate jumpUrl(UserInfo user) {
        UpdateVersionActivityConf conf = UpdateVersionActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            return null;
        }
        VersionActState versionState = versionState(user);
//        if (!versionState.equals(VersionActState.NotUpdate)) {
//            // 已升级了
//            return null;
//        }
        if (versionState.equals(VersionActState.RewardReceived)) {
            return null;
        }
        for (VersionUpdate v : conf.getVersionList()) {
//            if (!v.getChannel().equals(user.getLoginChannel())) {
//                continue;
//            }
//            if (!userVersionBiggerThanConf(user.getClientVersion(), v.getVersion())) {
//                return v;
//            }
            if (v.getChannel().equals(user.getLoginChannel())) {
                return v;
            }
        }
        return null;
    }
    
    /**
     * 领取奖励
     * 
     * @param user
     */
    public RPCUpdateVersionGetReward.Response reward(UserInfo user) {
        UpdateVersionActivityConf conf = UpdateVersionActivityManager.instance.getCurrentActConf();
        Assertion.notNull(conf, RPCErrorType.ErrorActivityEnded, "UpdateVersion Activity Ended.");
        List<Reward> rewardList = conf.getRewardDefaultList();
        Assertion.isFalse(rewardList.isEmpty(), RPCErrorType.ErrorDataError, "user %d take reward. Reward conf is empty.", user.getId());
        VersionActState versionState = versionState(user);
        Assertion.isTrue(versionState.equals(VersionActState.UpdateNotReward), RPCErrorType.ErrorDataError, "user %d can not receive the reward, state is %d", user.getId(), versionState.id());
        long aid = conf.getBase().getId();
        UserUpdateVersionActivity userActInfo = getUserUpdateVersionActivity(user.getId(), conf.getBase().getId());
        Assertion.notNull(userActInfo, RPCErrorType.ErrorDataError, "UserUpdateVersionActivity is null.");
        userActInfo.setRewardState(VersionActState.RewardReceived.id());
        userActInfo.setRewardTime(Time.nowLong());
        userActInfo.setVersionInfo(user.getLoginChannel() + "," + user.getClientVersion());
        update(userActInfo);
        RewardService.getInstance().giveRewards(user, rewardList);
        Response response = new RPCUpdateVersionGetReward.Response();
        response.state = userActInfo.getRewardState();
        CommonResponse.addDeleteView(user.getId(), ActivityExhibitionItem.class, aid);
        CommonResponse.getUpdate(user.getId()).actTips = ActivityTipService.getTips(user.getId());
        return response;
    }
    
    //活动列表上的红点提示
    public List<Long> getTips(UserInfo user) {
        List<Long> tipList = Lists.newArrayList();
        UpdateVersionActivityConf conf = UpdateVersionActivityManager.instance.getCurrentActConf();
        if (conf == null) {
            return tipList;
        }
        VersionActState versionState = versionState(user);
        // 若玩家领取了奖励，活动大厅不会显示此活动
        if (versionState.equals(VersionActState.RewardReceived)) {
            return tipList;
        }
        tipList.add(conf.getBase().getId());
        tipList.add((long) versionState.id());
        LoggerService.debug("user {} update-version state is {}.", user.getId(), versionState.id());
        return tipList;
    }
    
    public void sendUpdateVersionRewards(long aid) {
        UpdateVersionActivityConf conf = UpdateVersionActivityManager.instance.getActConfById(aid);
        if (conf == null || conf.getRewardDefaultList().isEmpty()) {
            LoggerService.debug("UpdateVersionActivityConf reward is empty. activity id is {}", aid);
            return;
        }
        List<UserUpdateVersionActivity> userUnrecList = getUserUnreceivedReward(aid, VersionActState.UpdateNotReward.id());
        if (userUnrecList == null || userUnrecList.isEmpty()) {
            return;
        }
        long now = Time.nowLong();
        List<Long> sentMailUserIdList = Lists.newArrayList();
        for (UserUpdateVersionActivity u : userUnrecList) {
            if (u.getRewardState() != VersionActState.UpdateNotReward.id()
                    || u.getRewardTime() > 0
                    || StringUtils.isNotBlank(u.getVersionInfo()))
            {
                continue;
            }
            sentMail(u, conf);
            u.setRewardState(VersionActState.RewardReceived.id());
            u.setRewardTime(now);
            update(u);
            sentMailUserIdList.add(u.getUserId());
        }
        LoggerService.debug("sendUpdateVersionRewards userIds is {}.", JsonUtils.toString(sentMailUserIdList));
    }
    
    private boolean sentMail(UserUpdateVersionActivity user, UpdateVersionActivityConf conf) {
        Mails.sendUpdateVersionActivityMail(MailType.UserUpdateVersionUnreceived, user.getUserId(), user.getActivityId(), conf.getRewardDefaultList());
        LoggerService.debug("sendUpdateVersionRewards user {}, rewards: {}", user.getUserId(), conf.getRewardDefaultList());
        return true;
    }

    public List<UserUpdateVersionActivity> getUserUnreceivedReward(long aid, int state) {
        String sql = "SELECT * FROM " + UserUpdateVersionActivity.EntryTableName+" WHERE activity_id = ? AND reward_state = ?";
        List<UserUpdateVersionActivity> userActInfoList = storageManager.getDbTool().queryList(sql, UserUpdateVersionActivity.class, new Object[] { aid, state});
        return userActInfoList;
    }
    
    public GameStorageManager getStorageManager() {
        return storageManager;
    }
    
    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }
    
    public void create(UserUpdateVersionActivity userUpdateVersionActivity) {
        storageManager.create(userUpdateVersionActivity);
    }
    
    public void delete(UserUpdateVersionActivity userUpdateVersionActivity) {
        storageManager.delete(userUpdateVersionActivity);
    }
    
    public UserUpdateVersionActivity getUserUpdateVersionActivity(long userId, long actId) {
        List<UserUpdateVersionActivity> entryList = storageManager.query(UserUpdateVersionActivity.class, userId);
        for (UserUpdateVersionActivity ent : entryList) {
            if (ent.getActivityId() == actId) {
                return ent;
            }
        }
        return null;
    }
    
    /**
     * 跳服转数据用，把最近一次活动（开始到结束的6小时内）的数据带到新服
     * 
     * @param userId
     * @return
     */
    public UserUpdateVersionActivity getUserUpdateVersionActivity(long userId) {
        UpdateVersionActivityConf conf = UpdateVersionActivityManager.instance.getCurrentActConfForMail();
        if (conf == null) {
            return null;
        }
        return getUserUpdateVersionActivity(userId, conf.getBase().getId());
    }
    
    /**
     * 跳服时带走所有活动数据
     * 
     * @param userId
     * @return
     */
    public List<UserUpdateVersionActivity> getUserUpdateVersionActList(long userId) {
        List<UserUpdateVersionActivity> entryList = storageManager.query(UserUpdateVersionActivity.class, userId);
        return entryList;
    }
    
    public void update(UserUpdateVersionActivity userUpdateVersionActivity) {
        storageManager.update(userUpdateVersionActivity);
    }
}
