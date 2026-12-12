package com.camelgames.doomsdayserver.unrivaledMonthly;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.UnrivaledMonthlyActivityConf;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.UnrivaledMonthlyMail;
import com.camelgames.doomsdayserver.bean.newminigame.UserUnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityRank;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.activity.common.UnrivaledMonthlyActivityManager;
import com.camelgames.doomsdayserver.service.newminigame.UnrivaledMonthlyActivityService;
import com.camelgames.doomsdayserver.unrivaledMonthly.schedule.RefreshUnrivaledMonthlyActivityRankEvent;
import com.camelgames.doomsdayserver.unrivaledMonthly.schedule.UpdateUnrivaledMonthlyActivityEvent;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.JsonUtils;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.util.List;
import java.util.Map;

public class UnrivaledMonthlyService {

    public static UnrivaledMonthlyService instance = new UnrivaledMonthlyService();

    public void onBootStrap() {
        ScheduleEventManager.instance.submitWithFixedDelay(new RefreshUnrivaledMonthlyActivityRankEvent(), 10 * Time.Second, 10 * Time.Second);
        ScheduleEventManager.instance.submitWithFixedDelay(new UpdateUnrivaledMonthlyActivityEvent(), Time.Minute, Time.Minute);
    }

    public void sendMail(UnrivaledMonthlyActivityConf conf) {
        UnrivaledMonthlyDBToolManager.instance.refreshRankMap(conf.getBase().getId(), conf.getGroupId(), conf.getRankMinScore());
        List<ViewUnrivaledMonthlyActivityRank> viewRanks = UnrivaledMonthlyDBToolManager.instance.getUnrivaledMonthlyActivityRanks(conf.getId());
        List<ViewUnrivaledMonthlyActivityRank> rewardRanks = viewRanks.subList(0, Math.min(viewRanks.size(), 100));
        String[] top10Names = new String[10];
        int idx = 0;
        for (ViewUnrivaledMonthlyActivityRank viewRank : rewardRanks) {
            List<Reward> rewards = conf.getRankReward(viewRank.user.commonRankIndex);
            if (!rewards.isEmpty()) {
                UserInfo user = AccountService.instance.getUserInfo(viewRank.user.id);
                if (user == null) {
                    if (viewRank.user.commonRankIndex <= 10) {
                        top10Names[idx++] = "";
                    }
                    continue;
                }
                Mails.sendUnrivaledMonthlyRewardMail(user, RewardUtil.combine(rewards), GameEnums.MailType.UnrivaledMonthlyActivityRank, conf, UnrivaledMonthlyActivityConf.mail_rank_reward_title, UnrivaledMonthlyActivityConf.mail_rank_reward_content, viewRank.user.commonRankIndex);
                UnrivaledMonthlyActivityService.instance.createUnrivaledMonthlyLog(conf.getId(), viewRank.user.id, GameEnums.UnrivaledMonthlyLogType.Rank, viewRank.user.commnRankScore.intValue(), viewRank.user.commonRankIndex, 0, 0);
                if (viewRank.user.commonRankIndex <= 10) {
                    String serverIdStr = GameUtility.transferServerIdStrByDataServerId(user.getFromServerId());
                    if (!StringUtils.isEmpty(viewRank.user.allianceShortName)) {
                        top10Names[idx++] = String.format("(%s) (%s)%s", serverIdStr, viewRank.user.allianceShortName, viewRank.user.name);
                    } else {
                        top10Names[idx++] = String.format("(%s) %s", serverIdStr, viewRank.user.name);
                    }
                }
            }
        }
        createTop10Mail(conf, top10Names);
        sendLeftRewardMail(conf);
        LoggerService.debug("send give flower activity reward success.");
    }

    private void createTop10Mail(UnrivaledMonthlyActivityConf actConf, String[] top10Names) {
        int now = Time.nowInt();
        BroadcastMail broadcast = new BroadcastMail();
        broadcast.setActivityId(actConf.getBase().getId());
        broadcast.setTitleId(-1L);
        broadcast.setContentId(-1L);
        broadcast.setSendTime(now);
        broadcast.setStart(now);
        broadcast.setEnd(actConf.getBase().getEndTime() + Time.DailyTime);
        broadcast.setMailType(GameEnums.MailType.UnrivaledMonthlyActivityTop10);
        Map<String, String> extData = Maps.newHashMap();
        extData.put("top10Names", JsonUtils.toString(top10Names));
        broadcast.setExtData(extData);
        MailService.instance.create(broadcast);
    }

    public void sendTop10Mail(UserInfo user, BroadcastMail broadcast) {
        UnrivaledMonthlyActivityConf conf = UnrivaledMonthlyActivityManager.instance.getActById(broadcast.getActivityId());
        if (conf == null) {
            LoggerService.debug("user {} send unrivaled top10 mail aid {} actConf is null.", user.getId(), broadcast.getActivityId());
            return;
        }
        List<String> top10Names = (List<String>) JsonUtils.fromStringToList(broadcast.getExtData().get("top10Names"));
        String title = conf.getBase().getl10nTextNull(UnrivaledMonthlyActivityConf.mail_top10_title, user.getLanguage());
        String content = conf.getBase().getl10nTextNull(UnrivaledMonthlyActivityConf.mail_top10_content, user.getLanguage(),
                top10Names.get(0), top10Names.get(1), top10Names.get(2), top10Names.get(3), top10Names.get(4),
                top10Names.get(5), top10Names.get(6), top10Names.get(7), top10Names.get(8), top10Names.get(9));

        UnrivaledMonthlyMail mail = new UnrivaledMonthlyMail();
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

    private void sendLeftRewardMail(UnrivaledMonthlyActivityConf conf) {
        List<Long> userIds = UnrivaledMonthlyActivityService.instance.getStorageManager().getDbTool().getJdbcTemplate().queryForList(
                "select user_id from " + UserUnrivaledMonthlyActivity.EntryTableName + " where activity_id=? and finish = 0",
                new Object[] { conf.getBase().getId() }, Long.class);
        for (Long userId : userIds) {
            UserUnrivaledMonthlyActivity activity = UnrivaledMonthlyActivityService.instance.queryUserUnrivaledMonthlyActivity(userId, conf.getBase().getId());
            if (activity != null && !activity.isFinish()) {
                List<Reward> takeRewards = Lists.newArrayList();
                Map<Integer, List<Reward>> taskConfs = conf.getPayRewardMap();
                taskConfs.forEach((k, v) -> {
                    if (activity.getAccumulateScore() >= k) {
                        if (!activity.isAccumulateRewarded(k)) {
                            takeRewards.addAll(v);
                            activity.rewardAccumulate(k);
                        }
                    }
                });
                UserInfo user = AccountService.instance.getUserInfo(activity.getUserId());
                if (!takeRewards.isEmpty()) {
                    Mails.sendUnrivaledMonthlyRewardMail(user, RewardUtil.combine(takeRewards), GameEnums.MailType.UnrivaledMonthlyActivityEndReward, conf,
                            UnrivaledMonthlyActivityConf.mail_end_reward_title, UnrivaledMonthlyActivityConf.mail_end_reward_content);
                }
                activity.setFinish(true);
                UnrivaledMonthlyActivityService.instance.update(activity);
            }
        }
    }
}
