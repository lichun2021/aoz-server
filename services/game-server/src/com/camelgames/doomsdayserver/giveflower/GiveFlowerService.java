package com.camelgames.doomsdayserver.giveflower;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.user.UserFifthAnniversaryGiveFlowerActivity;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.bean.mail.FifthAnniversaryGiveFlowerMail;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.configs.fifthanniversary.FifthAnniversaryGiveFlowerConf;
import com.camelgames.doomsdayserver.giveflower.centerdb.GiveFlowerUser;
import com.camelgames.doomsdayserver.giveflower.centerdb.GiveFlowerUserScore;
import com.camelgames.doomsdayserver.giveflower.schedule.RefreshCrossDataEvent;
import com.camelgames.doomsdayserver.giveflower.schedule.UpdateGiveFlowerActivityEvent;
import com.camelgames.doomsdayserver.giveflower.schedule.UpdateGiveFlowerUserEvent;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.fifthAnniversary.RPCFifthAnniversaryGiveFlowerUpdateCrossUser;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShareGiveFlower;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.FifthAnniversaryGiveFlowerService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.UserIconService;
import com.camelgames.doomsdayserver.service.activity.common.FifthAnniversaryGiveFlowerActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.Map;

public class GiveFlowerService {

    public static GiveFlowerService instance = new GiveFlowerService();

    public void onBootStrap() {
        ScheduleEventManager.instance.submitWithFixedDelay(new UpdateGiveFlowerActivityEvent(), Time.Minute, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new RefreshCrossDataEvent(), 10 * Time.Second, 10 * Time.Second);
    }

    public void sendGiveFlowerMail(FifthAnniversaryGiveFlowerConf conf) {
        GiveFlowerDBToolManager.instance.refreshGiveFlowerActivityView(conf.id(), conf.getGroupId());
        List<ViewUserSimple> flowerRank = GiveFlowerDBToolManager.instance.queryFlowerRank(conf.getSendPoint(), conf.getPersonalRankMax());
        String[] flowerTop10Names = new String[10];
        String[] giveFlowerTop10Names = new String[10];
        int idx = 0;
        for (ViewUserSimple viewUserSimple : flowerRank) {
            List<Reward> rewards = conf.getFlowerRankReward(viewUserSimple.commonRankIndex);
            if (!rewards.isEmpty()) {
                UserInfo user = AccountService.instance.getUserInfo(viewUserSimple.id);
                Mails.sendFifthAnniversaryGiveFlowerRewardMail(user, RewardUtil.combine(rewards), GameEnums.MailType.FifthAnniversaryFlowerReward, conf, FifthAnniversaryGiveFlowerConf.mail_flower_title, FifthAnniversaryGiveFlowerConf.mail_flower_content, viewUserSimple.commonRankIndex);
                FifthAnniversaryGiveFlowerService.getInstance().addGiveFlowerRankLog(conf.id(), user, viewUserSimple.commonRankIndex, 0);

                if (viewUserSimple.commonRankIndex <= 10) {
                    String serverIdStr = GameUtility.transferServerIdStrByDataServerId(user.getFromServerId());
                    if (!StringUtils.isEmpty(viewUserSimple.allianceShortName)) {
                        flowerTop10Names[idx++] = String.format("(%s) (%s)%s", serverIdStr, viewUserSimple.allianceShortName, viewUserSimple.name);
                    } else {
                        flowerTop10Names[idx++] = String.format("(%s) %s", serverIdStr, viewUserSimple.name);
                    }
                }
            }
        }
        idx = 0;
        List<ViewUserSimple> giveFlowerRank = GiveFlowerDBToolManager.instance.queryGiveFlowerRank(conf.getSendPoint(), conf.getPersonalRankMax());
        for (ViewUserSimple viewUserSimple : giveFlowerRank) {
            List<Reward> rewards = conf.getGiveFlowerRankReward(viewUserSimple.commonRankIndex);
            if (!rewards.isEmpty()) {
                UserInfo user = AccountService.instance.getUserInfo(viewUserSimple.id);
                Mails.sendFifthAnniversaryGiveFlowerRewardMail(user, RewardUtil.combine(rewards), GameEnums.MailType.FifthAnniversaryGiveFlowerReward, conf, FifthAnniversaryGiveFlowerConf.mail_give_flower_title, FifthAnniversaryGiveFlowerConf.mail_give_flower_content, viewUserSimple.commonRankIndex);
                FifthAnniversaryGiveFlowerService.getInstance().addGiveFlowerRankLog(conf.id(), user,0, viewUserSimple.commonRankIndex);

                if (viewUserSimple.commonRankIndex <= 10) {
                    String serverIdStr = GameUtility.transferServerIdStrByDataServerId(user.getFromServerId());
                    if (!StringUtils.isEmpty(viewUserSimple.allianceShortName)) {
                        giveFlowerTop10Names[idx++] = String.format("(%s) (%s)%s", serverIdStr, viewUserSimple.allianceShortName, viewUserSimple.name);
                    } else {
                        giveFlowerTop10Names[idx++] = String.format("(%s) %s", serverIdStr, viewUserSimple.name);
                    }
                }
            }
        }
        sendActivityEndRewardMail(conf);
        top10BroadcastMail(conf, flowerTop10Names, giveFlowerTop10Names);
        LoggerService.debug("send give flower activity reward success.");
    }

    private void sendActivityEndRewardMail(FifthAnniversaryGiveFlowerConf conf) {
        List<Long> userIds = FifthAnniversaryGiveFlowerService.getInstance().getStorageManager().getDbTool().getJdbcTemplate().queryForList(
                "select user_id from " + UserFifthAnniversaryGiveFlowerActivity.EntryTableName + " where activity_id=? and finish = 0",
                new Object[] { conf.id() }, Long.class);
        for (Long userId : userIds) {
            UserFifthAnniversaryGiveFlowerActivity activity = FifthAnniversaryGiveFlowerService.instance.getUserFifthAnniversaryGiveFlowerActivity(userId, conf.id());
            List<Reward> takeRewards = Lists.newArrayList();
            List<FifthAnniversaryGiveFlowerConf.SubRewardConf> taskConfs = conf.getMileStoneRewards();
            taskConfs.forEach((e) -> {
                if (activity.getTaskLevel() > e.getDataLevel()) {
                    if (!activity.isTaskRewarded(e.getLevel())) {
                        takeRewards.addAll(e.getLevelRewards());
                        activity.rewardLevel(e.getLevel());
                    }
                }
            });
            GiveFlowerUserScore giveFlowerUserScore = GiveFlowerDBToolManager.instance.getGiveFlowerUserScore(userId, conf.id());
            if (giveFlowerUserScore != null) {
                Map<Integer, FifthAnniversaryGiveFlowerConf.CharmRewardConf> charmRewardConfs = conf.getCharmRewardConfMap();
                charmRewardConfs.values().forEach(e -> {
                    if (giveFlowerUserScore.getFlowerScore() >= e.getCharmNum()) {
                        if (!activity.isCharmRewarded(e.getLevel())) {
                            takeRewards.addAll(e.getCharmRewards());
                            activity.charmRewardLevel(e.getLevel());
                        }
                    }
                });
            }
            if (!takeRewards.isEmpty()) {
                UserInfo user = AccountService.instance.getUserInfo(activity.getUserId());
                Mails.sendFifthAnniversaryGiveFlowerRewardMail(user, RewardUtil.combine(takeRewards), GameEnums.MailType.FifthAnniversaryFlowerEndReward, conf, FifthAnniversaryGiveFlowerConf.mail_flower_end_reward_title, FifthAnniversaryGiveFlowerConf.mail_flower_end_reward_content);
            }
            activity.setFinish(true);
            FifthAnniversaryGiveFlowerService.instance.update(activity);
        }
    }

    private void top10BroadcastMail(FifthAnniversaryGiveFlowerConf actConf, String[] flowerTop10Names, String[] giveFlowerTop10Names) {
        int now = Time.nowInt();
        BroadcastMail broadcast = new BroadcastMail();
        broadcast.setActivityId(actConf.id());
        broadcast.setTitleId(-1L);
        broadcast.setContentId(-1L);
        broadcast.setSendTime(now);
        broadcast.setStart(now);
        broadcast.setEnd(actConf.getBase().getEndTime() + Time.DailyTime);
        broadcast.setMailType(GameEnums.MailType.FifthAnniversaryFlowerTop10);
        Map<String, String> extData = Maps.newHashMap();
        extData.put("flowerTop10Names", JsonUtils.toString(flowerTop10Names));
        extData.put("giveFlowerTop10Names", JsonUtils.toString(giveFlowerTop10Names));
        broadcast.setExtData(extData);
        MailService.instance.create(broadcast);
    }

    public void sendTop10Mail(UserInfo user, BroadcastMail broadcast) {
        FifthAnniversaryGiveFlowerConf conf = FifthAnniversaryGiveFlowerActivityManager.instance.getActById(broadcast.getActivityId());
        if (conf == null) {
            LoggerService.debug("user {} aid {} actConf is null.", user.getId(), broadcast.getActivityId());
            return;
        }
        List<String> flowerTop10Names = (List<String>) JsonUtils.fromStringToList(broadcast.getExtData().get("flowerTop10Names"));
        List<String> giveFlowerTop10Names = (List<String>) JsonUtils.fromStringToList(broadcast.getExtData().get("giveFlowerTop10Names"));
        String title = conf.getBase().getl10nTextNull(FifthAnniversaryGiveFlowerConf.mail_top10_flower_title, user.getLanguage());
        String content = conf.getBase().getl10nTextNull(FifthAnniversaryGiveFlowerConf.mail_top10_flower_content, user.getLanguage(),
                giveFlowerTop10Names.get(0), giveFlowerTop10Names.get(1), giveFlowerTop10Names.get(2), giveFlowerTop10Names.get(3), giveFlowerTop10Names.get(4),
                giveFlowerTop10Names.get(5), giveFlowerTop10Names.get(6), giveFlowerTop10Names.get(7), giveFlowerTop10Names.get(8), giveFlowerTop10Names.get(9),
                flowerTop10Names.get(0), flowerTop10Names.get(1), flowerTop10Names.get(2), flowerTop10Names.get(3), flowerTop10Names.get(4),
                flowerTop10Names.get(5), flowerTop10Names.get(6), flowerTop10Names.get(7), flowerTop10Names.get(8), flowerTop10Names.get(9));

        FifthAnniversaryGiveFlowerMail mail = new FifthAnniversaryGiveFlowerMail();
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

    public ViewUserSimple searchUser(UserInfo queryUser, long activityId) {
        ViewUserSimple viewUser = GiveFlowerDBToolManager.instance.getUserFlowerView(queryUser.getId());
        if (viewUser == null) {
            GiveFlowerUser crossUser = GiveFlowerDBToolManager.instance.getGiveFlowerCrossUser(queryUser.getId());
            GiveFlowerUserScore userScore = GiveFlowerDBToolManager.instance.getGiveFlowerUserScore(queryUser.getId(), activityId);
            if (crossUser != null) {
                viewUser = GiveFlowerDBToolManager.instance.createViewUser(userScore, crossUser, false);
            } else {
                queryUser.setFromServerId(GameStorageManager.getInstance().getUserServerId(queryUser.getId()));
                UserIcon userIcon = UserIconService.instance.findUserIcon(queryUser.getId());
                AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(queryUser.getAllianceId());
                crossUser = createCrossUser(queryUser, allianceInfo, userIcon);
                viewUser = GiveFlowerDBToolManager.instance.createViewUser(userScore, crossUser, false);
            }
        }
        return viewUser;
    }

    public List<ViewUserSimple> searchUser(long userId, String queryNickName, int serverId, long activityId) {
        List<ViewUserSimple> view = Lists.newArrayList();
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);
        String sql = "select * from " + UserInfo.EntryTableName + " where name like ? limit 100";
        String queryItem = "%" + queryNickName + "%";
        List<UserInfo> userInfoList = dbTool.queryList(sql, UserInfo.class, new Object[]{ queryItem });
        for (UserInfo userInfo : userInfoList) {
            if (userInfo.getId() != userId) {
                view.add(searchUser(userInfo, activityId));
            }
        }
        return view;
    }

    private GiveFlowerUser createCrossUser(UserInfo userInfo, AllianceInfo allianceInfo, UserIcon userIcon) {
        GiveFlowerUser user = new GiveFlowerUser();
        user.setId(userInfo.getId());
        user.setName(userInfo.getName());
        user.setLanguage(userInfo.getLanguage());
        user.setAllianceId(userInfo.getAllianceId());
        user.setSystemIcon(userIcon.getSystemIcon());
        user.setCustomIcon(userIcon.getCustomIcon());
        user.setServerId(userInfo.getFromServerId());
        user.setIconBox(userIcon.getIconBox());
        if (allianceInfo != null) {
            user.setAllianceName(allianceInfo.getName());
            user.setAllianceShortName(allianceInfo.getShortName());
        }
        return user;
    }

    public void updateCrossUserInfo(FifthAnniversaryGiveFlowerConf conf, ViewUserSimple view) {
        RPCFifthAnniversaryGiveFlowerUpdateCrossUser.Request r = new RPCFifthAnniversaryGiveFlowerUpdateCrossUser.Request();
        r.updateUser = view;
        if (r.updateUser != null) {
            UpdateGiveFlowerUserEvent ent = new UpdateGiveFlowerUserEvent(Time.Second * 5, view.id, r);
            if (!ScheduleEventManager.instance.hasFuture(ent.getId())) {
                ScheduleEventManager.instance.submit(ent);
            }
        }
    }

    public ViewUserSimple getUserView(long userId, long activityId) {
        ViewUserSimple view = new ViewUserSimple();
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        if (wu != null) {
            view.id = wu.getId();
            view.name = wu.getName();
            view.serverId = wu.getFromServerId();
            view.icon = wu.getSystemIcon();
            view.customIcon = wu.getCustomIcon();
            view.iconBox = wu.getIconBox();
            if (wu.hasAlliance()) {
                WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(wu.getAllianceId());
                if (wa != null) {
                    view.allianceFullName = wa.getName();
                    view.allianceShortName = wa.getShortName();
                }
            }
        } else {
            UserInfo queryUser = AccountService.instance.getUserInfo(userId);
            if (queryUser != null) {
                view = searchUser(queryUser, activityId);
            }
        }
        return view;
    }

    public ViewShareGiveFlower createViewShareGiveFlower(long score, int rank) {
        ViewShareGiveFlower view = new ViewShareGiveFlower();
        view.score = score;
        view.rank = rank;
        return view;
    }
}
