package com.camelgames.doomsdayserver.cross.manager;

import java.util.Set;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.allibattle.AlliBattleFlagAlliance;
import com.camelgames.doomsdayserver.bean.mail.CrossWarDeclareMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.bean.AlliBattle;
import com.camelgames.doomsdayserver.cross.bean.CrossAlliance;
import com.camelgames.doomsdayserver.cross.service.CrossWarDeclareService;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.service.AlliBattleFlagService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.google.common.collect.Lists;

public class DeclareMailManager {

    public static synchronized void sendDeclareMail(long warId) {
        AlliBattle war = AlliBattleDataManager.instance.findAlliBattle(warId);
        if (war != null) {
            LoggerService.debug("sync war_id:{} declare mail", warId);
            CrossAlliance attackAlliance = AlliBattleDataManager.instance.findCrossAlliance(war.getAttackAllianceId());
            CrossAlliance defendAlliance = AlliBattleDataManager.instance.findCrossAlliance(war.getDefendAllianceId());
            if (attackAlliance != null && defendAlliance != null) {
                if (attackAlliance.getServerId() == ConstantConfig.server_id) {
                    AlliBattleFlagAlliance ext = AlliBattleFlagService.instance.findAllianceFlag(war.getId(), attackAlliance.getId());
                    if (ext != null && !ext.isDeclareMail()) {
                        sendCrossWarDeclareMail(war, true);
                        ext.setDeclareMail(true);
                        AlliBattleFlagService.instance.updateFlag(ext);
                        LoggerService.debug("sync war_id:{} declare mail, alliance {}", warId, ext.getAllianceId());
                    }
                    CrossWarDeclareService.instance.syncWar(war.getId(), war.getAttackAllianceId());
                }

                if (defendAlliance.getServerId() == ConstantConfig.server_id) {
                    AlliBattleFlagAlliance ext = AlliBattleFlagService.instance.findAllianceFlag(war.getId(), defendAlliance.getId());
                    if (ext != null && !ext.isDeclareMail()) {
                        sendCrossWarDeclareMail(war, false);
                        ext.setDeclareMail(true);
                        AlliBattleFlagService.instance.updateFlag(ext);
                        LoggerService.debug("sync war_id:{} declare mail, alliance {}", warId, ext.getAllianceId());
                    }
                    CrossWarDeclareService.instance.syncWar(war.getId(), war.getDefendAllianceId());
                }
            } else {
                LoggerService.debug("crossAttackAlli:{},crossDefAlli:{} has null", war.getAttackAllianceId(), war.getDefendAllianceId());
            }
        }
    }

    private static void sendCrossWarDeclareMail(AlliBattle war, boolean isAttack) {
        ViewAlliance attack = AlliBattleService.instance.createViewAlliance(war.getAttackAllianceId());
        attack.crossWarTime = war.getDeclareTimeInt();

        ViewAlliance defend = AlliBattleService.instance.createViewAlliance(war.getDefendAllianceId());
        defend.crossWarTime = war.getDeclareTimeInt();

        long allianceId = isAttack ? attack.id : defend.id;
        Set<Long> members = AllianceService.instance.getAllianceMemberIdList(allianceId);
        for (long uid : members) {
            CrossWarDeclareMail mail = new CrossWarDeclareMail();
            mail.setReceiver(uid);
            mail.setUserId(uid);
            mail.setMailType(MailType.CrossWarDeclare);
            mail.setDeclareId(war.getId());
            mail.setAttackerInfo(attack);
            mail.setAttack(isAttack);
            mail.setDefenderInfo(defend);
            mail.setDeclareTime(war.getDeclareTime());

            MailService.instance.createNewMail(mail);
        }
        LoggerService.debug("sync war_id:{} declare mail, alliance {} users:{}", war.getId(), allianceId, GameUtility.convertListToString(Lists.newArrayList(members)));
    }

}
