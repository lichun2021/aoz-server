package com.camelgames.doomsdayserver.supercycle;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarNoticeType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.MailTextType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.SpaceWarFlagTicket;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.SuperCarnivalActivityConf;
import com.camelgames.doomsdayserver.bean.mail.MailText;
import com.camelgames.doomsdayserver.bean.mail.SpaceWarMail;
import com.camelgames.doomsdayserver.bean.mail.SuperCarnivalWarTicketMail;
import com.camelgames.doomsdayserver.bean.supercarnival.SuperCarnivalWarFlagTicket;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TextService;
import com.camelgames.doomsdayserver.service.activity.common.SuperCarnivalActivityManager;
import com.camelgames.doomsdayserver.service.activity.common.SuperCarnivalIndependentActivityManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDataManager;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalDbToolManager;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRealm;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.Time;

public class SuperCycleTicketService {

    public static SuperCycleTicketService instance = new SuperCycleTicketService();

    public GameStorageManager getStorageManager() {
        return AccountService.instance.getStorageManager();
    }

    /**
     * 时空门票
     */
    public void logSpaceWarTicket(long userId, long warId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null || !user.isLocalUser()) {
            return;
        }
        SpaceWarFlagTicket ticket = new SpaceWarFlagTicket();
        ticket.setUserId(userId);
        ticket.setWarId(warId);
        this.getStorageManager().create(ticket);
    }

    public void giveSpaceWarTicket(SpaceWarFlagTicket ticket) {
        if (ticket.getTicketTime() > 0) {
            return;
        }
        ticket.setTicketTime(Time.nowLong());
        this.getStorageManager().update(ticket);

        SpaceWar war = SpaceWarDataManager.instance.getWarMap().get(ticket.getWarId());
        if (war == null) {
            return;
        }
        String attackStr = SpaceWarDataManager.instance.getKingdomStr(war.getAttackServerId());
        String defendStr = SpaceWarDataManager.instance.getKingdomStr(war.getDefendServerId());

        UserInfo user = AccountService.instance.getUserInfo(ticket.getUserId());
        if (user == null || !user.isLocalUser()) {
            return;
        }
        SpaceWarMail mail = new SpaceWarMail();
        mail.setMailType(MailType.STWar);
        mail.setReceiver(ticket.getUserId());
        mail.setUserId(ticket.getUserId());
        mail.setWarId(ticket.getWarId());
        mail.setAttackServerId(war.getAttackServerId());
        mail.setDefendServerId(war.getDefendServerId());
        mail.setAttackStr(attackStr);
        mail.setDefendStr(defendStr);
        mail.setNoticeType(SpaceWarNoticeType.FreeTicket);
        mail.setCityLevel(GlobalConf.instance.getStWarCityLevel());
        mail.setReward(RewardUtil.toList(GlobalConf.instance.getStWarFreeTicket()));
        MailService.instance.createNewMail(mail);

        RewardService.getInstance().giveRewards(user, GlobalConf.instance.getStWarFreeTicket());
    }

    /**
     * 跨服激战门票
     */
    public void logSuperCarnivalWarTicket(long userId, long warId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null || !user.isLocalUser()) {
            return;
        }
        SuperCarnivalWarFlagTicket ticket = new SuperCarnivalWarFlagTicket();
        ticket.setUserId(userId);
        ticket.setWarId(warId);
        this.getStorageManager().create(ticket);
    }

    public void giveSuperCarnivalWarTicket(SuperCarnivalWarFlagTicket ticket) {
        if (ticket.getTicketTime() > 0) {
            return;
        }
        ticket.setTicketTime(Time.nowLong());
        this.getStorageManager().update(ticket);

        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        if (war == null || !war.isFight()) {
            return;
        }
        SuperCarnivalActivityConf conf = war.isIndependent() ? SuperCarnivalIndependentActivityManager.instance.getCurAct()
                : SuperCarnivalActivityManager.instance.getCurAct();
        if (conf == null) {
            return;
        }
        SuperCarnivalWarRealm realm = SuperCarnivalDbToolManager.instance.findWarRealm(war.getId(), ConstantConfig.server_id);
        if (realm == null) {
            return;
        }
        UserInfo user = AccountService.instance.getUserInfo(ticket.getUserId());
        if (user == null || !user.isLocalUser()) {
            return;
        }
        SuperCarnivalWarTicketMail mail = new SuperCarnivalWarTicketMail();

        String title = conf.getBase().getContent3("1", user.getLanguage());
        String content = conf.getBase().getContent3("12", user.getLanguage());

        List<Reward> rewards = GlobalConf.instance.getSuperCarnivalWarFreeTicket();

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

        mail.setMailType(MailType.SuperCarnivalWarTicket);
        mail.setReceiver(user.getId());
        mail.setUserId(user.getId());
        mail.setReward(RewardUtil.toList(rewards));
        mail.setCityLevel(GlobalConf.instance.getSuperCarnivalWarCityLevel());
        MailService.instance.createNewMail(mail);

        RewardService.getInstance().giveRewards(user, rewards);
    }
}
