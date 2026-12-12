package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.WebPaymentLotteryActivityConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPaymentLotteryActivity;
import com.camelgames.doomsdayserver.bean.activity.user.UserWebPaymentLotteryRecord;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.SysMail;
import com.camelgames.doomsdayserver.configs.blackfriday.TaskTypeEnum;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWebPaymentLottery;
import com.camelgames.doomsdayserver.service.activity.common.WebPaymentLotteryActivityManager;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

import java.util.Collection;
import java.util.List;
import java.util.Map;

public class WebPaymentLotteryActivityService {

    public static WebPaymentLotteryActivityService instance;
    private GameStorageManager storageManager;

    public WebPaymentLotteryActivityService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void processWebPayment(long userId, int purchaseCount) {
        WebPaymentLotteryActivityConf conf = WebPaymentLotteryActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            UserWebPaymentLotteryActivity userActivity = getUserWebPaymentLotteryActivity(userId, conf.id());
            if (userActivity == null) {
                createUserWebPaymentLotteryActivity(userId, conf.id(), purchaseCount);
            } else {
                userActivity.setCurrentPurchaseScore(userActivity.getCurrentPurchaseScore() + purchaseCount);
                getStorageManager().update(userActivity);
            }
        }
    }

    public List<Reward> processDraw(UserInfo user, boolean ten) {
        WebPaymentLotteryActivityConf conf = WebPaymentLotteryActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            UserWebPaymentLotteryActivity userActivity = getUserWebPaymentLotteryActivity(user.getId(), conf.id());
            if (userActivity != null) {
                int leftCount = (userActivity.getCurrentPurchaseScore() - userActivity.getCurrentDrawScore()) / conf.getDrawPerPurchase();
                if (leftCount > 0) {
                    int drawCount;
                    List<Reward> rewards = Lists.newArrayList();
                    if (ten) {
                        if (leftCount >= 10) {
                            drawCount = 10;
                        } else {
                            drawCount = leftCount;
                        }
                    } else {
                        drawCount = 1;
                    }

                    int iterateCount = drawCount;
                    int totalDrawCount = userActivity.getCurrentDrawCount();
                    while (iterateCount > 0) {
                        RandomElementFactory<Reward> factory = refreshRewardFactory(conf.getSubItemConfs().values(), userActivity.getDrawCount(), totalDrawCount);
                        Reward reward;
                        if (conf.getMustGetGid().containsKey(totalDrawCount)) {
                            int gid = conf.getMustGetGid().get(totalDrawCount);
                            if (!userActivity.getDrawCount().containsKey(gid)) {
                                reward = conf.getSubItemConfs().get(gid).getBonusRewards().get(0);
                            } else {
                                reward = factory.get();
                            }
                        } else {
                            reward = factory.get();
                        }
                        rewards.add(reward);
                        iterateCount--;
                        totalDrawCount++;
                        userActivity.drawReward(reward);
                        if (conf.isJackPot(reward.getId())) {
                            int luckPoint =  999;
                            createUserWebPaymentLotteryRecord(user.getId(), conf.id(), totalDrawCount, Lists.newArrayList(reward), true, luckPoint);
                        } else {
                            int luckPoint = userActivity.getDrawCount().containsKey(conf.getSpecialReward().getId()) ? 999 : totalDrawCount * conf.getPoint();
                            createUserWebPaymentLotteryRecord(user.getId(), conf.id(), totalDrawCount, Lists.newArrayList(reward), false, luckPoint);
                        }
                    }
                    sendRewardMail(user, conf, rewards);
                    userActivity.setCurrentDrawScore(userActivity.getCurrentDrawScore() + drawCount * conf.getDrawPerPurchase());
                    userActivity.setCurrentDrawCount(userActivity.getCurrentDrawCount() + drawCount);
                    getStorageManager().update(userActivity);
                    SurpriseBoxService.getInstance().recordTaskProgress(user.getId(), TaskTypeEnum.DrawWebPaymentLottery, drawCount);
                    return rewards;
                }
            }
        }
        return Lists.newArrayList();
    }

    private RandomElementFactory<Reward> refreshRewardFactory(Collection<WebPaymentLotteryActivityConf.SubItemConf> subItemConfs, Map<Integer, Integer> drawCount, int totalDrawCount) {
        RandomElementFactory<Reward> factory = new RandomElementFactory<>();
        for (WebPaymentLotteryActivityConf.SubItemConf subItemConf : subItemConfs) {
            int drawGidCount = drawCount.getOrDefault(subItemConf.getBonusRewards().get(0).getId(), 0);
            if (totalDrawCount >= subItemConf.getJoinRewardNum()) {
                if (subItemConf.getMaxNum() < 0  || (subItemConf.getMaxNum() >= 0 && subItemConf.getMaxNum() > drawGidCount)) {
                    factory.add(subItemConf.getBonusRewards().get(0), subItemConf.getWeight());
                }
            }
        }
        return factory;
    }

    public List<ViewWebPaymentLottery> getUserViewLottery(long userId) {
        List<ViewWebPaymentLottery> viewList = Lists.newArrayList();
        List<UserWebPaymentLotteryRecord> recordList = getUserWebPaymentLotteryRecord(userId);
        int count = 100;
        for (UserWebPaymentLotteryRecord record : recordList) {
            ViewWebPaymentLottery view = record.toView();
            if (viewList.size() + 1 <= count) {
                viewList.add(view);
            } else {
                break;
            }
        }
        return viewList;
    }

    public UserWebPaymentLotteryActivity getUserWebPaymentLotteryActivity(long userId, long activityId) {
        List<UserWebPaymentLotteryActivity> activities = getStorageManager().query(UserWebPaymentLotteryActivity.class, userId);
        for (UserWebPaymentLotteryActivity activity : activities) {
            if (activity.getActivityId() == activityId) {
                return activity;
            }
        }
        return null;
    }

    public List<UserWebPaymentLotteryRecord> getUserWebPaymentLotteryRecord(long userId) {
        List<UserWebPaymentLotteryRecord> recordList = Lists.newArrayList();
        WebPaymentLotteryActivityConf conf = WebPaymentLotteryActivityManager.instance.getCurrentActConf();
        if (conf != null) {
            List<UserWebPaymentLotteryRecord> records = getStorageManager().query(UserWebPaymentLotteryRecord.class, userId);
            records.sort((r1, r2) -> Long.compare(r2.getDrawTimestamp(), r1.getDrawTimestamp()));
            for (UserWebPaymentLotteryRecord record : records) {
                if (record.getActivityId() == conf.id()) {
                    recordList.add(record);
                }
            }
        }
        return recordList;
    }

    public void createUserWebPaymentLotteryActivity(long userId, long activityId, int purchaseScore) {
        UserWebPaymentLotteryActivity activity = new UserWebPaymentLotteryActivity();
        activity.setUserId(userId);
        activity.setActivityId(activityId);
        activity.setCurrentPurchaseScore(purchaseScore);
        activity.setCurrentDrawScore(0);
        activity.setCurrentDrawCount(0);
        getStorageManager().create(activity);
    }

    public void createUserWebPaymentLotteryRecord(long userId, long activityId, int drawCount, List<Reward> rewards, boolean jackPotTag, int luckPoint) {
        UserWebPaymentLotteryRecord record = new UserWebPaymentLotteryRecord();
        record.setUserId(userId);
        record.setActivityId(activityId);
        record.setDrawCount(drawCount);
        record.setDrawRewards(RewardUtil.toList(rewards));
        record.setJackPotTag(jackPotTag);
        record.setLuckPoint(luckPoint);
        record.setDrawTimestamp(Time.nowLong());
        getStorageManager().create(record);
    }

    private void sendRewardMail(UserInfo user, WebPaymentLotteryActivityConf conf, List<Reward> rewards) {
        if (!user.isLocalUser()) {
            return;
        }
        SysMail mail = new SysMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(GameEnums.MailType.SysAnno);
        String title = conf.getBase().getTitle(user.getLanguage());
        String content = conf.getBase().getDesc(user.getLanguage());
        MailText titleText = TextService.instance.createMailText(ServerEnums.MailTextType.Title, user.getLanguage(), title);
        mail.setTitle(titleText.getId());
        MailText contentText = TextService.instance.createMailText(ServerEnums.MailTextType.Content, user.getLanguage(), content);
        mail.setContent(contentText.getId());
        mail.setStart(0);
        mail.setEnd(0);
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createRewardMail(mail);
    }

}
