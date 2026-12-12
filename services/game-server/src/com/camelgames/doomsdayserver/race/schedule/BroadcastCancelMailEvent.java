package com.camelgames.doomsdayserver.race.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.mail.AlliVsInfoMail;
import com.camelgames.doomsdayserver.race.AlliVsDataManager;
import com.camelgames.doomsdayserver.race.AlliVsFlagService;
import com.camelgames.doomsdayserver.race.AlliVsService;
import com.camelgames.doomsdayserver.race.bean.AlliVs;
import com.camelgames.doomsdayserver.race.bean.AlliVsFlagWar;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.tools.Time;

public class BroadcastCancelMailEvent extends ScheduleEvent {

    private long warId;

    public BroadcastCancelMailEvent(long warId) {
        super(Time.Second * 30);
        this.warId = warId;
    }

    @Override
    public void exec() {
        try {
            AlliVs war = AlliVsDataManager.instance.getAllivsMap().get(warId);
            if (war == null)
                return;
            AlliVsFlagWar flag = AlliVsFlagService.instance.tryCreateFlagWar(warId);
            if (flag == null || flag.isCancel())
                return;
            List<Long> activeUser = AlliVsService.instance.findActiveUser();
            for (long userId : activeUser) {
                AlliVsInfoMail mail = new AlliVsInfoMail();
                mail.setMailType(MailType.AlliVsInfo);
                mail.setUserId(userId);
                mail.setReceiver(userId);
                mail.setNoticeType(1);
                mail.setWarIndex(war.getWarIndex());
                mail.setWarGroup(war.getWarGroup());
                mail.setMinServer(war.minServer());
                mail.setMaxServer(war.maxServer());
                MailService.instance.createNewMail(mail);
            }
            flag.setCancel(true);
            AlliVsFlagService.instance.updateFlag(flag);
        } catch (Throwable e) {
            LoggerService.debug(this.getId() + " error" + e);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + warId;
    }

}
