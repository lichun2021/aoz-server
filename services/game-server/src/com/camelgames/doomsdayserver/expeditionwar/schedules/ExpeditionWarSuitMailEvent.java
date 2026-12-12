package com.camelgames.doomsdayserver.expeditionwar.schedules;

import java.util.List;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.ExpeditionWarMail;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ExpeditionSuitConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarCate;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDbToolManager;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarSuit;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.google.common.collect.Lists;

public class ExpeditionWarSuitMailEvent extends ScheduleEvent {

    @Override
    public void exec() {
        if (!Bootstrap.isStarted()) {
            return;
        }
        List<ExpeditionWarSuit> suits = ExpeditionWarDbToolManager.instance.findSuits();
        for (ExpeditionWarSuit suit : suits) {
            if (GlobalType.isSunGodSuit(suit.getGid())) {
                continue;
            }
            sendSuitMail(suit);
            
            suit.setMailTip(1);
            ExpeditionWarDbToolManager.instance.updateSuit(suit);
        }
    }

    public static void sendSuitMail(ExpeditionWarSuit suit) {
        ExpeditionSuitConf conf = ConfigManager.getInstance().getExpeditionSuitConfMap().get(suit.getGid());
        if (conf == null) {
            return;
        }
        UserInfo user = AccountService.instance.getUserInfo(suit.getUserId());
        if (user == null || !user.isLocalUser()) {
            return;
        }
        ExpeditionWarMail mail = new ExpeditionWarMail();
        mail.setUserId(user.getId());
        mail.setReceiver(user.getId());
        mail.setMailType(MailType.ExpeditionWar);
        if (GlobalType.isThunderGodSuit(suit.getGid())) {
            mail.setWarCate(ExpeditionWarCate.ThunderGodSuit);
        } else if (GlobalType.isSunGodSuit(suit.getGid())) {
            mail.setWarCate(ExpeditionWarCate.SunGodSuit);
        } else if (GlobalType.isThunderKnightSuit(suit.getGid())) {
            mail.setWarCate(ExpeditionWarCate.ThunderKnightSuit);
        } else if (GlobalType.isSunKnightSuit(suit.getGid())) {
            mail.setWarCate(ExpeditionWarCate.SunKnightSuit);
        }
        List<Reward> rwds = Lists.newArrayList();
        rwds.add(new Reward(suit.getGid(), suit.getLevel(), suit.getCount()));
        mail.setReward(RewardUtil.toList(rwds));
        MailService.instance.createRewardMail(mail);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
