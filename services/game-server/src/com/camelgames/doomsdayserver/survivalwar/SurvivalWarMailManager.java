package com.camelgames.doomsdayserver.survivalwar;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.SurvivalMailCate;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.BroadcastMail;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.bean.mail.SurvivalWarMail;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailPvp;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.battle.BattleResultService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;

import java.util.Collection;
import java.util.List;

public class SurvivalWarMailManager {
    public static void sendMail(Collection<Long> userIds, SurvivalMailCate cate) {
        sendMail(userIds, cate, null, null, null, null, null, null, null, null, null, null);
    }

    public static void sendMail(Collection<Long> userIds, SurvivalMailCate cate, String v1) {
        sendMail(userIds, cate, v1, null, null, null, null, null, null, null, null, null);
    }

    public static void sendMail(Collection<Long> userIds, SurvivalMailCate cate, String v1, String v2) {
        sendMail(userIds, cate, v1, v2, null, null, null, null, null, null, null, null);
    }

    public static void sendMail(Collection<Long> userIds, SurvivalMailCate cate, String v1, String v2, String v3) {
        sendMail(userIds, cate, v1, v2, v3, null, null, null, null, null, null, null);
    }

    public static void sendMail(Collection<Long> userIds, SurvivalMailCate cate, String v1, String v2, String v3, String v4) {
        sendMail(userIds, cate, v1, v2, v3, v4, null, null, null, null, null, null);
    }
    
    public static void sendMail(Collection<Long> userIds, SurvivalMailCate cate, String v1, String v2, String v3, String v4,String v5) {
        sendMail(userIds, cate, v1, v2, v3, v4, v5, null, null, null, null, null);
    }

    public static void sendSeasonStartMail(long userId, BroadcastMail broadcast) {
        String seasonId = broadcast.getExtData().get("seasonId");
        String allianceName = broadcast.getExtData().get("allianceName");
        sendMail(Lists.newArrayList(userId), SurvivalMailCate.SeasonStart, seasonId, allianceName);
    }

    public static void sendMail(Collection<Long> userIds, SurvivalMailCate cate, String v1, String v2, String v3, String v4, String v5, String v6, String v7, String v8, String v9, String v10) {
        for (long userId : userIds) {
            if (! WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
            SurvivalWarMail mail = new SurvivalWarMail();
            mail.setUserId(userId);
            mail.setReceiver(userId);
            mail.setMailType(MailType.SurvivalWar);
            mail.setCate(cate);
            if (! Strings.isNullOrEmpty(v1)) {
                mail.setV1(v1);
            }
            if (!Strings.isNullOrEmpty(v2)) {
                mail.setV2(v2);
            }
            if (!Strings.isNullOrEmpty(v3)) {
                mail.setV3(v3);
            }
            if (!Strings.isNullOrEmpty(v4)) {
                mail.setV4(v4);
            }
            if (!Strings.isNullOrEmpty(v5)) {
                mail.setV5(v5);
            }
            if (!Strings.isNullOrEmpty(v6)) {
                mail.setV6(v6);
            }
            if (!Strings.isNullOrEmpty(v7)) {
                mail.setV7(v7);
            }
            if (!Strings.isNullOrEmpty(v8)) {
                mail.setV8(v8);
            }
            if (!Strings.isNullOrEmpty(v9)) {
                mail.setV9(v9);
            }
            if (!Strings.isNullOrEmpty(v10)) {
                mail.setV10(v10);
            }
            MailService.instance.createNewMail(mail);
        }
    }

    public static void sendMatchFailedMail(Collection<Long> userIds) {
        for (long userId : userIds) {
//            SurvivalWarMail mail = new SurvivalWarMail();
//            mail.setUserId(userId);
//            mail.setReceiver(userId);
//            mail.setMailType(MailType.SurvivalWar);
//            mail.setCate(SurvivalMailCate.MatchFail);
//            if (ConfigManager.getInstance().getSurvivalWarConstantConf().getSurvialWarRegisterFailed().isEmpty()) {
//                MailOptimizeService.instance.createOptimize(mail, false);
//            } else {
//                mail.setReward(RewardUtil.toList(ConfigManager.getInstance().getSurvialWarConstantConf().getSurvialWarRegisterFailed()));
//                MailOptimizeService.instance.createOptimize(mail, true);
//            }
        }
    }
    
    
    public static void sendReturnItemMail(long userId, List<Reward> rewards) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null || !user.isLocalUser()) {
            return;
        }
        SurvivalWarMail mail = new SurvivalWarMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.SurvivalWar);
        mail.setCate(SurvivalMailCate.ReturnItem);
        mail.setReward(RewardUtil.toList(rewards));
        MailService.instance.createNewMail(mail);
    }
    
    public static void sendPayRewardMail(long userId, List<Reward> rewards, int season, int round, int coin) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null || !user.isLocalUser()) {
            return;
        }
        SurvivalWarMail mail = new SurvivalWarMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.SurvivalWarPayRewardMail);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setV1(String.valueOf(season));
        mail.setV2(String.valueOf(round));
        mail.setV3(String.valueOf(coin));
        MailService.instance.createRewardMail(mail);
    }
    
    public static void createPvpMail(long nodeId, int startTime, int finishTime, BattleData battleData, List<ViewLWMailPvp> pvps) {
        long battleReportId = 0l;
        if (battleData != null) {
            BattleReport report = BattleResultService.instance.createBattleReport(nodeId, startTime, finishTime, battleData);
            battleReportId = report.getId();
        }
        for (ViewLWMailPvp mail : pvps) {
            long oldMailId = mail.id;
            PvpMail pvpMail = PvpMail.fromLw(mail);
            pvpMail.setId(0);
            pvpMail.setLegendReportId(oldMailId);
            pvpMail.setPlayBackId(battleReportId);
            MailService.instance.createNewMail(pvpMail);
        }
    }

    public static void sendRecycleS0ItemMail(long userId, List<Reward> rewards, int gid, int count) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user == null || !user.isLocalUser()) {
            return;
        }
        SurvivalWarMail mail = new SurvivalWarMail();
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(MailType.SurvivalWar);
        mail.setCate(SurvivalMailCate.RecycleS0Item);
        mail.setReward(RewardUtil.toList(rewards));
        mail.setV1(Integer.toString(gid));
        mail.setV2(Integer.toString(count));
        MailService.instance.createRewardMail(mail);
    }
}
