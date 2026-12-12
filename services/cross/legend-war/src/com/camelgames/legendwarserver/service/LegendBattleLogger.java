package com.camelgames.legendwarserver.service;

import com.camelgames.legendwarserver.bean.LegendWarPveLog;
import com.camelgames.legendwarserver.bean.LegendWarPvpLog;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.mail.ActivityMonsterMail;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.legendwar.bean.LegendUserInfo;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;

public class LegendBattleLogger {

    public static void recordPve(ActivityMonsterMail pve) {
        LegendUserInfo user = LegendService.instance.findLegendUser(pve.getUserId());
        LegendWar war = LegendService.instance.findLegendWar(pve.getLegendWarId());
        if (user != null && war != null) {
            LegendWarPveLog log = new LegendWarPveLog();
            log.setUserId(user.getId());
            log.setAllianceId(user.getAllianceId());
            log.setServerId(user.getServerId());
            log.setWarId(war.getId());
            log.setStatus(war.getStatus().id());
            log.setPlayBackId(pve.getPlayBackId());
            log.setNodeId(LegendMapNode.toId(pve.getLocX(), pve.getLocY()));
            log.setGid(pve.getLocGid());
            log.setLevel(pve.getMonsterLevel());
            log.setLeftHp(pve.getBossLeftHp());
            log.setDeathSolider(pve.getDeathSolider());
            log.setWoundedSolider(pve.getWoundedSolider());
            log.setKillSolider(pve.getKillSolider());
            log.setSurvivalSolider(pve.getSurvivalSolider());
            log.setTotalPower(pve.getTotalPower());
            log.setLosePower(pve.getLosePower());
            LegendService.instance.getStorageManager().create(log);
        }
    }

    public static void recordPvp(PvpMail pvp) {
        LegendUserInfo user = LegendService.instance.findLegendUser(pvp.getUserId());
        LegendWar war = LegendService.instance.findLegendWar(pvp.getLegendWarId());
        if (user != null && war != null) {
            LegendWarPvpLog log = new LegendWarPvpLog();
            log.setUserId(user.getId());
            log.setAllianceId(user.getAllianceId());
            log.setServerId(user.getServerId());
            log.setWarId(war.getId());
            log.setStatus(war.getStatus().id());
            log.setPlayBackId(pvp.getPlayBackId());
            log.setNodeId(LegendMapNode.toId(pvp.getLocX(), pvp.getLocY()));
            log.setGid(pvp.getLocGid());
            log.setLevel(pvp.getLocLevel());
            log.setAttacker(pvp.getAttackers().containsKey(user.getId()));
            log.setWin(pvp.isWin());

            PvpUser pu = pvp.getAttackers().get(user.getId());
            if (pu == null) {
                pu = pvp.getDefenders().get(user.getId());
            }
            if (pu == null)
                return;
            log.setSurvivals(GameUtility.convertIntMapToStr(pu.getSurvivals()));
            log.setDeaths(GameUtility.convertIntMapToStr(pu.getDeaths()));
            log.setWounded(GameUtility.convertIntMapToStr(pu.getWounded()));
            log.setKills(GameUtility.convertIntMapToStr(pu.getKills()));
            log.setPowerLose(pu.getPowerLose());
            LegendService.instance.getStorageManager().create(log);
        }
    }

}
