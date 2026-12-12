package com.camelgames.doomsdayserver.service;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.apache.commons.lang.StringUtils;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.BattlePassTaskType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInviteInfo;
import com.camelgames.doomsdayserver.bean.UserInvitee;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.InviteConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCGetUserInfo;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.SendTransServerNotificationEvent;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewServerInfo;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class InviteService {

    public static InviteService instance;

    protected GameStorageManager storageManager;

    ExecutorService scheduleExecutor = Executors.newFixedThreadPool(1);

    public InviteService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserInvitee userInvite) {
        this.storageManager.create(userInvite);
    }

    public void update(UserInvitee userInvite) {
        this.storageManager.update(userInvite);
    }

    public List<UserInvitee> getUserInviteList(long userId) {
        return this.storageManager.query(UserInvitee.class, userId);
    }

    public void create(UserInviteInfo userInviteInfo) {
        this.storageManager.create(userInviteInfo);
    }

    public void processLogin(UserInfo user) {
        UserInviteInfo inviteInfo = this.getUserInviteInfo(user.getId());
        if (inviteInfo == null) {
            inviteInfo = new UserInviteInfo();
            inviteInfo.setUserId(user.getId());
            this.create(inviteInfo);
        }

        tryToSendTransNotification(user.getId(), CityService.instance.getCityLevel(user.getId()));
    }

    public void update(UserInviteInfo userInviteInfo) {
        this.storageManager.update(userInviteInfo);
    }

    public UserInviteInfo getUserInviteInfo(long userId) {
        return this.storageManager.getCross(UserInviteInfo.class, userId);
    }

    public UserInvitee getUserInvitee(long invitorId, long inviteeId) {
        List<UserInvitee> list = getUserInviteList(invitorId);
        for (UserInvitee invite : list) {
            if (invite.getInviteeId() == inviteeId) {
                return invite;
            }
        }
        return null;
    }

    public void addInvitee(long invitorId, long inviteeId, String inviteeDeviceId) {
        UserInvitee invite = getUserInvitee(invitorId, inviteeId);
        Assertion.isTrue(invite == null, RPCErrorType.ErrorDataError, "UserInvitee exists, invitorId %s inviteeId %s ", invitorId, inviteeId);
        UserInfo userInfo = AccountService.instance.getUserInfo(invitorId);
        Assertion.isFalse(StringUtils.equals(userInfo.getDeviceId(), inviteeDeviceId), RPCErrorType.ErrorDataError, "Invitee Invitor device id is same, invitorId %s inviteeId %s inviteeDeviceId %s ",
                invitorId, inviteeId, inviteeDeviceId);
        invite = new UserInvitee();
        invite.setInviteeId(inviteeId);
        invite.setUserId(invitorId);
        this.create(invite);
        checkCountReward(invitorId);
        BattlePassService.instance.asynRecord(userInfo, BattlePassTaskType.InviteFriend, 1);
    }

    private void checkCountReward(long userId) {
        UserInviteInfo inviteInfo = getUserInviteInfo(userId);
        int count = getUserInviteList(userId).size();

        for (InviteConf conf : ConfigManager.getInstance().getInviteConfMap().values()) {
            if (conf.getType() == 1 && conf.getTargetCount() <= count) {
                if (!inviteInfo.getInviteeRewardIds().contains(conf.getId())) {
                    sendInviteeCountReward(userId, conf, count);
                    inviteInfo.addInviteeRewardIds(conf.getId());
                }
            }
        }
        update(inviteInfo);
    }

    public void inviteSuccess(final long inviteeId, final long invitorId) {
        scheduleExecutor.submit(new ScheduleEvent() {
            @Override
            public void exec() {
                UserInviteInfo inviteInfo = getUserInviteInfo(inviteeId);
                if (inviteInfo != null && inviteInfo.getInvitor() != UserInfo.NO_USER) {
                    LoggerService.error("add invitee failed, invitee {} invitor {} invitor is exist", inviteeId, invitorId);
                    throw RPCExceptions.error(RPCErrorType.ErrorDataError);
                }
                if (CityService.instance.getCityLevel(inviteeId) > 4) {
                    LoggerService.error("add invitee failed, invitee {} invitor {} invitee city level above 5", inviteeId, invitorId);
                    throw RPCExceptions.error(RPCErrorType.ErrorDataError);
                }
                inviteInfo.setInvitor(invitorId);
                update(inviteInfo);

                UserInfo inviteeUser = AccountService.instance.getUserInfo(inviteeId);
                if (SSOService.instance.getUserCountByDeviceId(inviteeUser.getDeviceId()) > 1) {
                    LoggerService.error("add invitee failed, invitee {} invitor {} more than one user in device ", inviteeId, invitorId);
                    throw RPCExceptions.error(RPCErrorType.ErrorDataError);
                }

                if (WorldUserManager.getInstance().isLocalUser(invitorId)) {
                    addInvitee(invitorId, inviteeId, inviteeUser.getDeviceId());
                } else {
                    ViewServerInfo serverInfo = SSOService.instance.findUserServer(invitorId);
                    GSService.instance.inviteSuccess(invitorId, inviteeId, inviteeUser.getDeviceId(), serverInfo.serverId);
                    // 在后台启动一个任务,将邀请信息拉回来
                }
            }
        });
    }

    public void giveInviteePaymentReward(long userId, ViewUserSimple invitee, int mojo) {
        UserInvitee invite = getUserInvitee(userId, invitee.id);
        if (invite == null) {
            return;
        }
        sendInviteePaymentReward(userId, invitee, mojo);
    }

    public void levelUpInvitee(long invitor, ViewUserSimple invitee, int inviteeCitylevel) {
        UserInvitee invite = getUserInvitee(invitor, invitee.id);
        if (invite == null) {
            return;
        }
        invite.setCityLevel(inviteeCitylevel);
        update(invite);
        checkLevelUpReward(invitor, invite, invitee, inviteeCitylevel);
    }

    private void checkLevelUpReward(long invitor, UserInvitee invite, ViewUserSimple invitee, int level) {
        List<UserInvitee> allUserInviteMsg = getUserInviteList(invitor);
        for (InviteConf conf : ConfigManager.getInstance().getInviteConfMap().values()) {
            if (conf.getType() == 2 && conf.getTargetCount() <= level) {
                if (!invite.hasGotLevelUpReward(conf.getId())) {
                    boolean hasGotManyReward = false;
                    if (allUserInviteMsg.size() >= 20) {
                        int totalCount = 0;
                        for (UserInvitee otherInvitee : allUserInviteMsg) {
                            if (otherInvitee.hasGotLevelUpReward(conf.getId())) {
                                totalCount++;
                            }
                        }
                        hasGotManyReward = totalCount >= 20;
                    }

                    if (!hasGotManyReward) {
                        sendInviteeLevelUpReward(invitor, invitee, conf, level);
                    } else {
                        LoggerService.debug("userId:{},inviteeUserId:{},level:{} got many levelReward", invitor, invite.getInviteeId(), level);
                    }

                    invite.addLevelUpRewardIds(conf.getId());
                }
            }
        }

        update(invite);
    }

    public void levelUpSuccess(long inviteeId, int level) {
        try {
            UserInviteInfo inviteInfo = getUserInviteInfo(inviteeId);
            if (inviteInfo == null || inviteInfo.getInvitor() == UserInfo.NO_USER) {
                return;
            }

            tryToSendTransNotification(inviteeId, level);
            ViewUserSimple userView = ViewService.instance.createSimplestUserInfoView(inviteeId);
            if (inviteInfo.getInvitor() != UserInfo.NO_USER) {
                if (WorldUserManager.getInstance().isLocalUser(inviteInfo.getInvitor())) {
                    UserInfo invitorUser = AccountService.instance.getUserInfo(inviteInfo.getInvitor());
                    levelUpInvitee(inviteInfo.getInvitor(), userView, level);
                    inviteeUserLevelUpRewardMail(inviteInfo, invitorUser, level);
                } else {
                    sendInviteeUserLevelRewardMailASync(inviteInfo, level);
                    int serverId = GameStorageManager.getInstance().getUserServerId(inviteInfo.getInvitor());
                    GSService.instance.levelUpInvitee(inviteInfo.getInvitor(), userView, level, serverId);
                }
            }
        } catch (Exception e) {
            LoggerService.error("invitee level up failed, inviteeId " + inviteeId + ", level" + level, e);
        }
    }

    // 异步方式
    private void sendInviteeUserLevelRewardMailASync(final UserInviteInfo inviteInfo, final int level) {
        if (!inviteInfo.isGetLevelReward() && inviteInfo.getInvitor() > 0) {
            List<Reward> tmpList = null;
            for (InviteConf conf : ConfigManager.getInstance().getInviteConfMap().values()) {
                if (conf.getType() == 3 && conf.getTargetCount() <= (level + 1)) {
                    tmpList = conf.getRewards();
                    break;
                }
            }
            final List<Reward> rewardList = tmpList;
            if (rewardList != null) {
                scheduleExecutor.submit(new ScheduleEvent() {
                    @Override
                    public void exec() {
                        RPCGetUserInfo.Request request = new RPCGetUserInfo.Request();
                        request.userId = inviteInfo.getInvitor();
                        request.needXY = true;
                        RPCGetUserInfo.Response msg = GSService.instance.tryForwardRequestByUserId(inviteInfo.getInvitor(), request, RPCGetUserInfo.Response.class);
                        ViewUserSimple simple = msg.simple;
                        Mails.sendInviteeLevelRewardMail(inviteInfo.getUserId(), simple.name, RewardUtil.toList(rewardList), level, request.serverId);
                        UserInviteInfo modifyInfo = getUserInviteInfo(inviteInfo.getUserId());
                        modifyInfo.setGetLevelReward(true);
                        update(modifyInfo);
                    }
                });
            }
        }

    }

    // 被邀请者达到一定级别后开始得到奖励
    private void inviteeUserLevelUpRewardMail(UserInviteInfo userInviteInfo, UserInfo invitor, int userLevel) {
        if (!userInviteInfo.isGetLevelReward() && userInviteInfo.getInvitor() > 0) {
            for (InviteConf conf : ConfigManager.getInstance().getInviteConfMap().values()) {
                if (conf.getType() == 3 && conf.getTargetCount() <= (userLevel + 1)) {
                    Mails.sendInviteeLevelRewardMail(userInviteInfo.getUserId(), invitor.getName(), RewardUtil.toList(conf.getRewards()), userLevel, ConstantConfig.server_id);
                    userInviteInfo.setGetLevelReward(true);
                    update(userInviteInfo);
                    break;
                }
            }
        }
    }

    public void tryToSendTransNotification(long userId, int cityLevel) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (cityLevel > GlobalConf.instance.getTransferServerLevelLimit() || cityLevel < 5) {
            return;
        }

        if ((Time.nowInt() - user.getCreateTime()) > GlobalConf.instance.getTransferServerTime()) {
            return;
        }

        UserInviteInfo inviteInfo = getUserInviteInfo(userId);
        if (inviteInfo.getInvitor() > 0) {
            if (!WorldUserManager.getInstance().isLocalUser(inviteInfo.getInvitor())) {
                if (!inviteInfo.isPopTransServer()) {
                    ScheduleEventManager.instance.submit(new SendTransServerNotificationEvent(userId, inviteInfo.getInvitor()));
                }
            }
        }
    }

    public void paymentSuccess(long inviteeId, int mojo) {
        try {
            UserInviteInfo inviteInfo = getUserInviteInfo(inviteeId);
            if (inviteInfo == null || inviteInfo.getInvitor() == UserInfo.NO_USER) {
                return;
            }
            ViewUserSimple inviteeView = ViewService.instance.createSimplestUserInfoView(inviteeId);

            if (WorldUserManager.getInstance().isLocalUser(inviteInfo.getInvitor())) {
                giveInviteePaymentReward(inviteInfo.getInvitor(), inviteeView, mojo);
            } else {
                int serverId = GameStorageManager.getInstance().getUserServerId(inviteInfo.getInvitor());
                GSService.instance.InviteePaymentSuccess(inviteInfo.getInvitor(), inviteeView, mojo, serverId);
            }
        } catch (Exception e) {
            LoggerService.error("invitee sennd payment reward failed, inviteeId" + inviteeId + ", mojo" + mojo, e);
        }
    }

    private void sendInviteeCountReward(long userId, InviteConf conf, int count) {
        Mails.sendInviteRewardMail(userId, null, 0, count, 0, conf.getRewards());
    }

    private void sendInviteePaymentReward(long userId, ViewUserSimple invitee, int payMojo) {
        int rewardMojo = (int) (payMojo * 0.05f);
        Mails.sendInviteRewardMail(userId, invitee, 2, payMojo, rewardMojo, Lists.newArrayList(new Reward(GlobalType.freeMojo, rewardMojo)));
    }

    private void sendInviteeLevelUpReward(long invitor, ViewUserSimple invitee, InviteConf conf, int level) {
        Mails.sendInviteRewardMail(invitor, invitee, 1, level, 0, conf.getRewards());
    }

    public void gmInviteSuccess(long inviteeId, long invitorId) {
        UserInviteInfo inviteInfo = getUserInviteInfo(inviteeId);

        if (inviteInfo == null || inviteInfo.getInvitor() != UserInfo.NO_USER) {
            return;
        }
        inviteInfo.setInvitor(invitorId);
        update(inviteInfo);
        UserInfo inviteeUser = AccountService.instance.getUserInfo(inviteeId);
        if (WorldUserManager.getInstance().isLocalUser(invitorId)) {
            addInvitee(invitorId, inviteeId, inviteeUser.getDeviceId());
        } else {
            ViewServerInfo serverInfo = SSOService.instance.findUserServer(invitorId);
            GSService.instance.inviteSuccess(invitorId, inviteeId, inviteeUser.getDeviceId(), serverInfo.serverId);
        }
    }

    // 国外使用google,账号暂时使用的是个人的
    // https://console.developers.google.com/iam-admin/iam/project?project=urlshort-1304
    // key:REDACTED_GOOGLE_API_KEY
    public String createShorterInviteUrl(long userId) {
        String retUrl = "";
        String longUrl = "";
        UserInfo user = AccountService.instance.getUserInfo(userId);
        boolean isChinaPackage = user.isCNClient();
        
        if(!isChinaPackage){
            longUrl = ConstantConfig.invite_server_url;
            if (ConstantConfig.invite_server_url.indexOf('?') >= 0) {
                longUrl = longUrl + "&camel_u_id=" + userId;
            } else {
                longUrl = longUrl + "?camel_u_id=" + userId;
            }
            retUrl = longUrl;
        }else {
            retUrl = makeChinaInviteUrl(userId);
        }
        
        
        if (retUrl.indexOf("http") < 0) {
            retUrl = "http://" + retUrl;
        }
        return retUrl;
    }

    private String makeChinaInviteUrl(long userId) {
        String retUrl = ConstantConfig.china_invite_url;

        if (retUrl.indexOf('?') >= 0) {
            retUrl = retUrl + "&camel_u_id=" + userId;
        } else {
            retUrl = retUrl + "?camel_u_id=" + userId;
        }
        return retUrl;
    }

}
