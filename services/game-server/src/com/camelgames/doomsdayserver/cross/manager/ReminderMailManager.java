package com.camelgames.doomsdayserver.cross.manager;

import java.util.Set;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleFlagAlliance;
import com.camelgames.doomsdayserver.bean.mail.CrossWarReminderMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.service.CrossWarDeclareService;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.service.AlliBattleFlagService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.google.common.collect.Lists;

public class ReminderMailManager {

    public static synchronized void sendReminderMail(long warId) {
        AlliBattle war = AlliBattleDataManager.instance.findAlliBattle(warId);
        if (war != null) {
            LoggerService.debug("sync war_id:{} reminder mail", warId);
            if (war.getAttackServerId() == ConstantConfig.server_id) {
                AlliBattleFlagAlliance ext = AlliBattleFlagService.instance.findAllianceFlag(war.getId(), war.getAttackAllianceId());
                if (ext != null && !ext.isReminderMail()) {
                    sendCrossWarReminderMail(war, true);
                    ext.setReminderMail(true);
                    AlliBattleFlagService.instance.updateFlag(ext);
                    LoggerService.debug("sync war_id:{} reminder mail, alliance {}", warId, ext.getAllianceId());
                }
                CrossWarDeclareService.instance.syncWar(warId, war.getAttackAllianceId());
            }

            if (war.getDefendServerId() == ConstantConfig.server_id) {
                AlliBattleFlagAlliance ext = AlliBattleFlagService.instance.findAllianceFlag(war.getId(), war.getDefendAllianceId());
                if (ext != null && !ext.isReminderMail()) {
                    sendCrossWarReminderMail(war, false);
                    ext.setReminderMail(true);
                    AlliBattleFlagService.instance.updateFlag(ext);
                    LoggerService.debug("sync war_id:{} reminder mail, alliance {}", warId, ext.getAllianceId());
                }
                CrossWarDeclareService.instance.syncWar(warId, war.getDefendAllianceId());
            }
        }
    }

    private static void sendCrossWarReminderMail(AlliBattle war, boolean isAttack) {
        ViewAlliance attack = AlliBattleService.instance.createViewAlliance(war.getAttackAllianceId());
        attack.crossWarTime = war.getDeclareTimeInt();

        ViewAlliance defend = AlliBattleService.instance.createViewAlliance(war.getDefendAllianceId());
        defend.crossWarTime = war.getDeclareTimeInt();

        long allianceId = isAttack ? attack.id : defend.id;
        Set<Long> members = AllianceService.instance.getAllianceMemberIdList(allianceId);
        for (long uid : members) {
            CrossWarReminderMail mail = new CrossWarReminderMail();
            mail.setReceiver(uid);
            mail.setUserId(uid);
            mail.setMailType(MailType.CrossWarReminder);
            mail.setDeclareId(war.getId());
            mail.setAttackerInfo(attack);
            mail.setAttack(isAttack);
            mail.setDefenderInfo(defend);
            mail.setDeclareTime(war.getDeclareTime());

            MailService.instance.createNewMail(mail);

            if (isAttack) {
                OfflineMsgService.instance.recordMessage(uid, NoticeType.AlliBattleReminder, defend.serverId, defend.name);
            } else {
                OfflineMsgService.instance.recordMessage(uid, NoticeType.AlliBattleReminder, attack.serverId, attack.name);
            }
        }
        LoggerService.debug("sync war_id:{} reminder mail, alliance {} users:{}", war.getId(), allianceId, GameUtility.convertListToString(Lists.newArrayList(members)));
    }
    
    public static void sendReminder20Push(long warId){
        AlliBattle war = AlliBattleDataManager.instance.findAlliBattle(warId);
        if (war != null) {
            LoggerService.debug("sync war_id:{} reminder20 ", warId);
            ViewAlliance attack = AlliBattleService.instance.createViewAlliance(war.getAttackAllianceId());
            ViewAlliance defend = AlliBattleService.instance.createViewAlliance(war.getDefendAllianceId());
            if (war.getAttackServerId() == ConstantConfig.server_id) {
                AlliBattleFlagAlliance ext = AlliBattleFlagService.instance.findAllianceFlag(war.getId(), war.getAttackAllianceId());
                if (ext != null && !ext.isReminder20()) {
                    Set<Long> members = AllianceService.instance.getAllianceMemberIdList(war.getAttackAllianceId());
                    for (long uid : members) {
                        OfflineMsgService.instance.recordMessage(uid, NoticeType.AlliBattleReminder, defend.serverId, defend.name);
                    }
                    ext.setReminder20(true);
                    AlliBattleFlagService.instance.updateFlag(ext);
                    LoggerService.debug("sync war_id:{} reminder20, alliance {}", warId, ext.getAllianceId());
                }
            }

            if (war.getDefendServerId() == ConstantConfig.server_id) {
                AlliBattleFlagAlliance ext = AlliBattleFlagService.instance.findAllianceFlag(war.getId(), war.getDefendAllianceId());
                if (ext != null && !ext.isReminder20()) {
                    Set<Long> members = AllianceService.instance.getAllianceMemberIdList(war.getDefendAllianceId());
                    for (long uid : members) {
                        if(members != null && members.size() > 0){
                            OfflineMsgService.instance.recordMessage(uid, NoticeType.AlliBattleReminder, attack.serverId, attack.name);
                        }
                    }
                    ext.setReminder20(true);
                    AlliBattleFlagService.instance.updateFlag(ext);
                    LoggerService.debug("sync war_id:{} reminder20, alliance {}", warId, ext.getAllianceId());
                }
            }
        }
    }

}
