package com.camelgames.doomsdayserver.race;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.AlliRaceWarStatus;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.mail.AlliVsApplyMail;
import com.camelgames.doomsdayserver.bean.mail.AlliVsInfoMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.race.bean.AlliVs;
import com.camelgames.doomsdayserver.race.bean.AlliVsFlagAlliance;
import com.camelgames.doomsdayserver.race.bean.AlliVsFlagWar;
import com.camelgames.doomsdayserver.race.schedule.BroadcastCancelMailEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;

public class AlliVsMailManager {

    public static void checkAndSendCancelMail(long warId) {
        AlliVs war = AlliVsDataManager.instance.getAllivsMap().get(warId);
        if (war == null || !war.openInServer(ConstantConfig.server_id) || war.getStage() != AlliRaceWarStatus.Cancel)
            return;
        AlliVsFlagWar flag = AlliVsFlagService.instance.tryCreateFlagWar(warId);
        if (flag == null || flag.isCancel())
            return;

        BroadcastCancelMailEvent event = new BroadcastCancelMailEvent(warId);
        send(event);
    }

    public static void sendStartMail(AlliVs war) {
        if (war != null && war.openInServer(ConstantConfig.server_id)) {
            AlliVsFlagWar flag = AlliVsFlagService.instance.tryCreateFlagWar(war.getId());
            if (flag != null && !flag.isStart()) {
                List<Long> activeUser = AlliVsService.instance.findActiveUser();
                for (long userId : activeUser) {
                    AlliVsInfoMail mail = new AlliVsInfoMail();
                    mail.setMailType(MailType.AlliVsInfo);
                    mail.setUserId(userId);
                    mail.setReceiver(userId);
                    mail.setNoticeType(0);
                    mail.setWarIndex(war.getWarIndex());
                    mail.setWarGroup(war.getWarGroup());
                    mail.setMinServer(war.minServer());
                    mail.setMaxServer(war.maxServer());
                    MailService.instance.createNewMail(mail);
                }
                flag.setStart(true);
                AlliVsFlagService.instance.updateFlag(flag);
            }
        }
    }

    public static void sendTop1Mail(AlliVs war) {
        if (war != null && war.openInServer(ConstantConfig.server_id) && war.getStage() == AlliRaceWarStatus.Finished) {
            AlliVsFlagWar flag = AlliVsFlagService.instance.tryCreateFlagWar(war.getId());
            if (flag != null && !flag.isStage1()) {
                List<Long> activeUser = AlliVsService.instance.findActiveUser();
                for (long userId : activeUser) {
                    AlliVsInfoMail mail = new AlliVsInfoMail();
                    mail.setMailType(MailType.AlliVsInfo);
                    mail.setUserId(userId);
                    mail.setReceiver(userId);
                    mail.setNoticeType(3);
                    mail.setWarIndex(war.getWarIndex());
                    mail.setWinner(war.getWinStr());
                    mail.setWarGroup(war.getWarGroup());
                    mail.setMinServer(war.minServer());
                    mail.setMaxServer(war.maxServer());
                    MailService.instance.createNewMail(mail);
                }
                flag.setStage1(true);
                AlliVsFlagService.instance.updateFlag(flag);
            }
        }
    }

    public static void sendTop32Mail(AlliVs war) {
        if (war != null && war.openInServer(ConstantConfig.server_id) && war.getStage() == AlliRaceWarStatus.Prepare16) {
            AlliVsFlagWar flag = AlliVsFlagService.instance.tryCreateFlagWar(war.getId());
            if (flag != null && !flag.isStage32()) {
                List<Long> activeUser = AlliVsService.instance.findActiveUser();
                for (long userId : activeUser) {
                    AlliVsInfoMail mail = new AlliVsInfoMail();
                    mail.setMailType(MailType.AlliVsInfo);
                    mail.setUserId(userId);
                    mail.setReceiver(userId);
                    mail.setNoticeType(2);
                    mail.setWarIndex(war.getWarIndex());
                    mail.setWarGroup(war.getWarGroup());
                    mail.setMinServer(war.minServer());
                    mail.setMaxServer(war.maxServer());
                    MailService.instance.createNewMail(mail);
                }
                flag.setStage32(true);
                AlliVsFlagService.instance.updateFlag(flag);
            }
        }
    }

    public static void checkAnSendAllianceApplyMail(long warId, long allianceId) {
        AlliVsFlagAlliance flag = AlliVsFlagService.instance.tryCreateFlagAlliance(warId, allianceId);
        AlliVs war = AlliVsDataManager.instance.getAllivsMap().get(warId);
        if (war != null && war.openInServer(ConstantConfig.server_id) && !flag.isJoined()) {
            int warIndex = war.getWarIndex();
            List<AllianceMember> members = AllianceService.instance.getAllianceMembers(allianceId);
            for (AllianceMember mem : members) {
                AlliVsApplyMail mail = new AlliVsApplyMail();
                mail.setMailType(MailType.AlliVsApply);
                mail.setReceiver(mem.getUserId());
                mail.setUserId(mem.getUserId());

                mail.setWarId(warId);
                mail.setAllianceId(allianceId);
                mail.setWarIndex(warIndex);
                MailService.instance.createNewMail(mail);
            }
            flag.setJoined(true);
            AlliVsFlagService.instance.updateFlag(flag);
        }
    }

    private static void send(ScheduleEvent event) {
        if (ScheduleEventManager.instance.hasFuture(event.getId()))
            return;
        ScheduleEventManager.instance.submit(event);
    }

}
