package com.camelgames.doomsdayserver.schedule;

import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.AllianceRaidStatus;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaid;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidArmy;
import com.camelgames.doomsdayserver.bean.alliraid.AllianceRaidFlagUser;
import com.camelgames.doomsdayserver.raid.AllianceRaidArmyService;
import com.camelgames.doomsdayserver.raid.AllianceRaidFlagService;
import com.camelgames.doomsdayserver.raid.AllianceRaidService;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidMailManager;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidProtectManager;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidUserManager;
import com.camelgames.doomsdayserver.service.LoggerService;

public class LoadAlliRaidDataEvent extends ScheduleEvent {

    @Override
    public void exec() {
        try {
            AllianceRaidService.instance.loadRanks();
            AllianceRaidUserManager.instance.loadJoinRaids();
            AllianceRaidService.instance.loadHealEvent();

            // 检查flag
            checkFlagUser();

            // 检查邮件flag
            checkProtect();
            checkSettle();
        } catch (Exception e) {
            LoggerService.error(this.getId() + " error");
        }
    }

    @Override
    public String getId() {
        return this.getClass().getName();
    }

    private void checkFlagUser() {
        try {
            List<AllianceRaidArmy> armys = AllianceRaidArmyService.instance.findAll();
            for (AllianceRaidArmy army : armys) {
                if (army.getWarId() == 0)
                    continue;
                AllianceRaid raid = AllianceRaidService.instance.getRaidById(army.getWarId());
                if (raid == null || raid.getStatus() == AllianceRaidStatus.finish)
                    continue;
                AllianceRaidFlagService.instance.createUserFlag(army);
            }
        } catch (Exception e) {
            LoggerService.error(this.getId() + " check flag user error" + e.getMessage());
        }
    }

    private void checkProtect() {
        try {
            List<AllianceRaidFlagUser> flags = AllianceRaidFlagService.instance.unProtect();
            for (AllianceRaidFlagUser flag : flags) {
                AllianceRaid current = AllianceRaidService.instance.getCurrentRaid(flag.getAllianceId());
                if (current != null && current.getId() == flag.getWarId()) {
                    AllianceRaidProtectManager.protect(current, flag.getUserId());
                }
            }
        } catch (Exception e) {
            LoggerService.error(this.getId() + " check protect error" + e.getMessage());
        }
    }

    private void checkSettle() {
        try {
            List<AllianceRaidFlagUser> flags = AllianceRaidFlagService.instance.unSettle();
            for (AllianceRaidFlagUser flag : flags)
                AllianceRaidMailManager.sendAllianceRaidRewardMail(flag.getWarId());
        } catch (Exception e) {
            LoggerService.error(this.getId() + " check protect error" + e.getMessage());
        }
    }

}
