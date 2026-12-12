package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.RealmExciteCate;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.RealmExciteActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.RealmExciteActivityConf.ExciteRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmExciteAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmExciteAlli;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmExciteContribute;
import com.camelgames.doomsdayserver.bean.activity.user.UserRealmExciteUser;
import com.camelgames.doomsdayserver.bean.mail.RealmExciteMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarMailManager;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.UserRealmExciteService;
import com.camelgames.doomsdayserver.service.activity.common.RealmExciteActivityManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.LoggerService;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class CheckRealmExciteRewardEvent extends ScheduleEvent {

    public CheckRealmExciteRewardEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (!Bootstrap.isStarted())
            return;
        JdbcDBTool dbTool = GameStorageManager.getInstance().getMysqlStorageProvider().getDbTool();
        List<Long> activityIds = dbTool.getJdbcTemplate().queryForList("select activity_id from " + UserRealmExciteAct.EntryTableName, Long.class);
        for (long activityId : activityIds) {
            RealmExciteActivityConf conf = RealmExciteActivityManager.instance.getActById(activityId);
            if (conf == null) {
                continue;
            }
            UserRealmExciteAct act = UserRealmExciteService.instance.findAct(activityId);
            if (Time.nowLong() >= act.getStartTime() && !act.isStartTip()) { // 发送通知邮件
                sendStartTipMail();

                act.setStartTip(true);
                UserRealmExciteService.instance.updateAct(act);
            }
            if (Time.nowLong() >= act.getEndTime() && !act.isRewardTip()) {
                sendUserRankMail(conf);
                sendAlliRankMail(conf);

                List<Long> activeUsers = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
                sendTopAlliMail(conf, activeUsers);
                sendTopUserMail(conf, activeUsers);

                act.setRewardTip(true);
                UserRealmExciteService.instance.updateAct(act);
            }
        }
    }

    private void sendStartTipMail() {
        List<Long> activeUsers = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
        for (long userId : activeUsers) {
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
            RealmExciteMail mail = new RealmExciteMail();
            mail.setUserId(userId);
            mail.setReceiver(userId);
            mail.setMailType(MailType.RealmExcite);
            mail.setCate(RealmExciteCate.startTip);
            MailService.instance.createNewMail(mail);
        }
    }

    private void sendUserRankMail(RealmExciteActivityConf conf) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getMysqlStorageProvider().getDbTool();
        List<Long> userIds = dbTool.getJdbcTemplate().queryForList("select user_id from " + UserRealmExciteUser.EntryTableName + " where activity_id=" + conf.getId()
                + " and score>0 order by score desc, user_id asc", Long.class);
        int rank = 1;
        for (long userId : userIds) {
            List<Reward> rwds = conf.findUserRankRewards(rank);
            RealmExciteMail mail = new RealmExciteMail();
            mail.setUserId(userId);
            mail.setReceiver(userId);
            mail.setMailType(MailType.RealmExcite);
            mail.setReward(RewardUtil.toList(rwds));
            mail.setV1("" + rank);
            if (rwds.isEmpty()) {
                mail.setCate(RealmExciteCate.userRankNoReward);
                MailService.instance.createNewMail(mail);
            } else {
                mail.setCate(RealmExciteCate.userRankReward);
                MailService.instance.createRewardMail(mail);
            }
            rank++;
        }
    }

    private void sendAlliRankMail(RealmExciteActivityConf conf) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getMysqlStorageProvider().getDbTool();
        List<Long> allianceIds = dbTool.getJdbcTemplate().queryForList("select alliance_id from " + UserRealmExciteAlli.EntryTableName + " where activity_id=" + conf.getId()
                + " and score>0 order by score desc, alliance_id asc", Long.class);
        Multimap<Long, Long> contributeMap = ArrayListMultimap.create();
        List<Map> rows = dbTool.getList("select user_id as u, alliance_id as a, score as s, min_contribute as c from " + UserRealmExciteContribute.EntryTableName + " where activity_id=" + conf
                .getId(), new Object[] {});
        for (Map row : rows) {
            long userId = ((Number) row.get("u")).longValue();
            long allianceId = ((Number) row.get("a")).longValue();
            long score = ((Number) row.get("s")).longValue();
            long contribute = ((Number) row.get("c")).longValue();
            if (score >= contribute) {
                contributeMap.put(allianceId, userId);
            }
        }
        int rank = 1;
        for (long allianceId : allianceIds) {
            Set<Long> userIds = AllianceService.instance.getAllianceMemberIdList(allianceId);
            if (userIds.size() == 0) {
                continue;
            }
            LoggerService.debug("RealmExciteRewardEvent alliRankMail allianceId {} rank {}", allianceId, rank);
            for (long userId : userIds) {
                ExciteRewardConf rankConf = conf.findAlliRankRewards(rank);
                RealmExciteMail mail = new RealmExciteMail();
                mail.setUserId(userId);
                mail.setReceiver(userId);
                mail.setMailType(MailType.RealmExcite);
                mail.setV1("" + rank);
                if (rankConf == null) {// 没排名没奖励
                    mail.setCate(RealmExciteCate.alliRankNoReward);
                    MailService.instance.createNewMail(mail);
                } else {
                    if (contributeMap.containsEntry(allianceId, userId)) {// 有排名有奖励
                        mail.setReward(RewardUtil.toList(rankConf.getReward()));
                        mail.setCate(RealmExciteCate.alliRankReward);
                        MailService.instance.createRewardMail(mail);
                    } else {
                        mail.setCate(RealmExciteCate.alliRankNoReward2); // 有排名没奖励
                        MailService.instance.createNewMail(mail);
                    }
                }
            }
            rank++;
        }
    }

    private void sendTopAlliMail(RealmExciteActivityConf conf, List<Long> activeUsers) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getMysqlStorageProvider().getDbTool();
        List<Long> allianceIds = dbTool.getJdbcTemplate().queryForList("select alliance_id from " + UserRealmExciteAlli.EntryTableName + " where activity_id=" + conf.getId()
                + " and score>0 order by score desc, alliance_id asc limit 10", Long.class);
        if (allianceIds.isEmpty()) {
            return;
        }
        String v1 = "";
        for (int idx = 0; idx < allianceIds.size(); idx++) {
            WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(allianceIds.get(idx));
            if (wa == null) {
                continue;
            }
            v1 += "(" + wa.getShortName() + ")" + wa.getName() + "\n";
        }
        for (long userId : activeUsers) {
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
            RealmExciteMail mail = new RealmExciteMail();
            mail.setUserId(userId);
            mail.setReceiver(userId);
            mail.setMailType(MailType.RealmExcite);
            mail.setCate(RealmExciteCate.topAlli);
            mail.setV1(v1);
            MailService.instance.createNewMail(mail);
        }
    }

    private void sendTopUserMail(RealmExciteActivityConf conf, List<Long> activeUsers) {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getMysqlStorageProvider().getDbTool();
        List<Long> userIds = dbTool.getJdbcTemplate().queryForList("select user_id from " + UserRealmExciteUser.EntryTableName + " where activity_id=" + conf.getId()
                + " and score>0 order by score desc, user_id asc limit 10", Long.class);
        if (userIds.isEmpty()) {
            return;
        }
        String v1 = new String();
        for (int idx = 0; idx < userIds.size(); idx++) {
            WorldUser wu = WorldUserManager.getInstance().getUserRead(userIds.get(idx));
            if (wu == null) {
                continue;
            }
            String temp = "";
            if (wu.hasAlliance()) {
                WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(wu.getAllianceId());
                if (wa != null) {
                    temp = "(" + wa.getShortName() + ")" + wu.getName();
                }
            }
            if (Strings.isNullOrEmpty(temp)) {
                temp = wu.getName();
            }
            v1 += temp + "\n";
        }
        for (long userId : activeUsers) {
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
            RealmExciteMail mail = new RealmExciteMail();
            mail.setUserId(userId);
            mail.setReceiver(userId);
            mail.setMailType(MailType.RealmExcite);
            mail.setCate(RealmExciteCate.topUser);
            mail.setV1(v1.toString());
            MailService.instance.createNewMail(mail);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
