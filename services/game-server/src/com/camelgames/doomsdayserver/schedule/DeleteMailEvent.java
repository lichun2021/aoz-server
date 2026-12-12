package com.camelgames.doomsdayserver.schedule;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.MailCo;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.MailManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class DeleteMailEvent extends ScheduleEvent {

    private long userId;
    private List<Long> mails = Lists.newArrayList();

    public DeleteMailEvent(long userId, List<Long> mails) {
        this.userId = userId;
        if (mails != null)
            this.mails = mails;
    }

    @Override
    public void exec() {
        try {
            Map<Long, MailCo> mailCoMap = Maps.newHashMap();
            List<MailCo> mailCos = MailService.instance.findByOwnerId(MailCo.class, userId);
            for (MailCo m : mailCos) {
                mailCoMap.put(m.getId(), m);
            }

            Map<Long, MailBasic> mailBasicMap = Maps.newHashMap();
            for (Class<? extends MailBasic> clazz : MailManager.MailClazzCo) {
                List<? extends MailBasic> mails = MailService.instance.findByOwnerId(clazz, userId);
                for (MailBasic m : mails)
                    mailBasicMap.put(m.getId(), m);
            }

            List<Reward> rewards = Lists.newArrayList();

            for (long mailId : mails) {
                MailCo mailCo = mailCoMap.get(mailId);
                MailBasic mailBasic = mailBasicMap.get(mailId);

                if (mailCo != null && mailBasic != null && mailCo.isCanReward()) {
                    rewards.addAll(RewardUtil.fromList(mailBasic.getReward()));
                }
                if (mailCo != null)
                    MailService.instance.delete(mailCo);
                if (mailBasic != null)
                    MailService.instance.deleteMail(mailBasic);
            }

            List<Reward> combinedRewards = RewardUtil.combine(rewards);
            if (combinedRewards.size() > 0) {
                UserInfo user = AccountService.instance.getUserInfo(userId);
                RewardService.getInstance().giveRewards(user, combinedRewards);
            }
        } catch (Exception e) {
            LoggerService.error(this.getClass() + " error!", e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.userId + "_" + Time.nowLong();
    }

}
