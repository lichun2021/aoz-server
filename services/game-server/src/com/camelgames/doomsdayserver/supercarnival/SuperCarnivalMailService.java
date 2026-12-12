package com.camelgames.doomsdayserver.supercarnival;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogSource;
import com.camelgames.doomsdayserver.GameEnums.PopularityLogType;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCarnivalActivityConf;
import com.camelgames.doomsdayserver.bean.mail.ActivityMail;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.PopularityService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.google.common.collect.Lists;

import java.text.MessageFormat;
import java.util.List;

public class SuperCarnivalMailService {

    public static void sendHealMail(SuperCarnivalActivityConf conf, UserInfo user, int totalCnt) {
        if (conf == null) {
            return;
        }
        String title = conf.getBase().getContent3("10", user.getLanguage());
        String content = MessageFormat.format(conf.getBase().getContent3("11", user.getLanguage()), conf.getBase().getContent3("1", user.getLanguage()));

        ActivityMail mail = new ActivityMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(MailType.ActivityAnno);
        mail.setActivityId(conf.getId());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        mail.setValue1(totalCnt);
        MailService.instance.createNewMail(mail);
    }

    public static void sendTargetMail(SuperCarnivalActivityConf conf, WorldUser user, long target, List<Reward> rewards) {
        String title = conf.getBase().getContent3("4", user.getLanguage());
        String content = MessageFormat.format(conf.getBase().getContent3("5", user.getLanguage()), conf.getBase().getContent3("1", user.getLanguage()), target);

        ActivityMail mail = new ActivityMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(MailType.ActivityAnno);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(conf.getId());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        mail.setValue2((int) target);
        if (rewards.size() > 0) {
            MailService.instance.createRewardMail(mail);
        } else {
            MailService.instance.createNewMail(mail);
        }
        int rewardPopularity = PopularityService.instance.getRewardsPopularityCount(rewards);
        if(rewardPopularity > 0) {
        	PopularityService.instance.log(user.getId(), user.getAllianceId(), PopularityLogType.user, PopularityLogSource.IndependentSuperCarnival, rewardPopularity, rewardPopularity);
        }
    }

    public static void sendUserRankRewardMail(SuperCarnivalActivityConf conf, WorldUser user, int rankIdx, List<Reward> rewards) {
        String title = conf.getBase().getContent3("6", user.getLanguage());
        String content = MessageFormat.format(conf.getBase().getContent3("7", user.getLanguage()), conf.getBase().getContent3("1", user.getLanguage()), rankIdx);

        ActivityMail mail = new ActivityMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(MailType.ActivityAnno);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setActivityId(conf.getId());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        mail.setValue2(rankIdx);
        MailService.instance.createRewardMail(mail);
    }

    public static void sendRankMail(SuperCarnivalActivityConf conf, WorldUser user, List<String> top10UserList) {
        if (top10UserList.isEmpty()) {
            return;
        }
        String title = conf.getBase().getContent3("9", user.getLanguage());

        List<String> contentParams = Lists.newArrayList();
        contentParams.add(conf.getBase().getContent3("1", user.getLanguage()));
        contentParams.add(top10UserList.get(0));
        for (int i = 1; i <= 10; i++) {
            contentParams.add(top10UserList.size() >= i ? top10UserList.get(i - 1) : "");
        }
        String content = MessageFormat.format(conf.getBase().getContent3("8", user.getLanguage()), contentParams.toArray(new String[0]));

        ActivityMail mail = new ActivityMail();
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setMailType(MailType.ActivityAnno);
        mail.setActivityId(conf.getId());
        if (title != null) {
            MailText titleText = new MailText();
            titleText.setDefaultLan(user.getLanguage());
            titleText.setText(user.getLanguage(), title);
            titleText.setType(MailTextType.Title);
            TextService.instance.create(titleText);
            mail.setTitle(titleText.getId());
        }
        if (content != null) {
            MailText contentText = new MailText();
            contentText.setDefaultLan(user.getLanguage());
            contentText.setText(user.getLanguage(), content);
            contentText.setType(MailTextType.Content);
            TextService.instance.create(contentText);
            mail.setContent(contentText.getId());
        }
        MailService.instance.createNewMail(mail);
    }

}
