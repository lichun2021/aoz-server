package com.camelgames.doomsdayserver.spacewar.schedules;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarNoticeType;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarResult;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarStatus;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.SpaceWarRewardFlag;
import com.camelgames.doomsdayserver.bean.mail.SpaceWarMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarMailManager;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDataManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarDbToolManager;
import com.camelgames.doomsdayserver.spacewar.SpaceWarFlagService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.spacewar.bean.RevengeWar;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class SpaceWarCheckFlagEvent extends ScheduleEvent {

    private JdbcDBTool dbTool = SpaceWarDbToolManager.instance.getDbTool();

    public SpaceWarCheckFlagEvent() {
        super(0);
    }

    @Override
    public void exec() {
        LoggerService.debug("SpaceWarCheckFlagEvent delcare mail");
        checkDeclared();
        LoggerService.debug("SpaceWarCheckFlagEvent remind mail");
        checkReminded();
        LoggerService.debug("SpaceWarCheckFlagEvent calc reward");
        checkCalcReward();
        LoggerService.debug("SpaceWarCheckFlagEvent send reward mail");
        checkSendReward();
        //        LoggerService.debug("SpaceWarCheckFlagEvent check revenge tip mail");
        //        checkRevengeTip();
        //        LoggerService.debug("SpaceWarCheckFlagEvent check revenge apply mail");
        //        checkRevengeApply();
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

    public void checkDeclared() {
        List<SpaceWar> wars = dbTool.queryList("select * from " + SpaceWar.EntryTableName + " where (attack_server_id=? and attack_declared=0) or (defend_server_id=? and defend_declared=0);",
                SpaceWar.class, new Object[] { ConstantConfig.server_id, ConstantConfig.server_id });
        for (SpaceWar war : wars) {
            int serverId = 0;
            if (war.getAttackServerId() == ConstantConfig.server_id) {
                serverId = war.getAttackServerId();

                war.setAttackDeclared(1);
                dbTool.update(war);
            } else {
                serverId = war.getDefendServerId();

                war.setDefendDeclared(1);
                dbTool.update(war);
            }

            Map<Long, List<Reward>> rewards = Maps.newHashMap();
            List<Long> activeUsers = CrossKingdomWarMailManager.instance.findActiveUserInSvr(serverId);
            for (long userId : activeUsers) {
                rewards.put(userId, new ArrayList<Reward>());
            }
            //sendMail(war, SpaceWarNoticeType.Declare, rewards);
        }
    }

    public void checkReminded() {
        long now = Time.nowLong() + 5 * Time.Minute;
        List<SpaceWar> wars = dbTool.queryList("select * from " + SpaceWar.EntryTableName
                + " where (attack_server_id=? and attack_reminded=0 and start_time<=?) or (defend_server_id=? and defend_reminded=0 and start_time<=?);", SpaceWar.class, new Object[] {
                        ConstantConfig.server_id, now, ConstantConfig.server_id, now });
        for (SpaceWar war : wars) {
            int serverId = 0;
            if (war.getAttackServerId() == ConstantConfig.server_id) {
                serverId = war.getAttackServerId();
                war.setAttackReminded(1);
                dbTool.update(war);
            } else {
                serverId = war.getDefendServerId();
                war.setDefendReminded(1);
                dbTool.update(war);
            }

            Map<Long, List<Reward>> rewards = Maps.newHashMap();
            List<Long> activeUsers = CrossKingdomWarMailManager.instance.findActiveUserInSvr(serverId);
            for (long userId : activeUsers) {
                rewards.put(userId, new ArrayList<Reward>());
            }
            //sendMail(war, SpaceWarNoticeType.Remind, rewards);
        }
    }

    public void checkCalcReward() {
        long now = Time.nowLong();
        List<SpaceWar> wars = dbTool.queryList("select * from " + SpaceWar.EntryTableName
                + " where (status=? and attack_server_id=? and attack_rewarded=0) or (status=? and defend_server_id=? and defend_rewarded=0);", SpaceWar.class, new Object[] { SpaceWarStatus.Finish
                        .id(), ConstantConfig.server_id, SpaceWarStatus.Finish.id(), ConstantConfig.server_id });
        for (SpaceWar war : wars) {
            if (war.getAttackServerId() == ConstantConfig.server_id && war.getAttackRewarded() == 0 && war.getFinishTime() + Time.Minute < now) {
                war.setAttackRewarded(1);
                dbTool.update(war);
                //SpaceWarFightService.instance.calcReward(war);
                LoggerService.debug("spacewar calc attack reward!id={}, attacker={}, defender={}, attackScore={}, defendScore={}, result={}", war.getId(),
                        war.getAttackServerId(), war.getDefendServerId(), war.getAttackScore(), war.getDefendScore(), war.getResult().toString());
            }
            if (war.getDefendServerId() == ConstantConfig.server_id && war.getDefendRewarded() == 0 && war.getFinishTime() + Time.Minute * 2 < now) {
                war.setDefendRewarded(1);
                dbTool.update(war);
                //SpaceWarFightService.instance.calcReward(war);
                LoggerService.debug("spacewar calc defend reward!id={}, attacker={}, defender={}, attackScore={}, defendScore={}, result={}", war.getId(),
                        war.getAttackServerId(), war.getDefendServerId(), war.getAttackScore(), war.getDefendScore(), war.getResult().toString());
            }
        }
    }

    public void checkSendReward() {
        List<SpaceWarRewardFlag> flags = SpaceWarFlagService.instance.findUnsendReward();
        for (SpaceWarRewardFlag flag : flags) {
            if (flag.getRewards().size() > 0) {
                String attackStr = SpaceWarDataManager.instance.getKingdomStr(flag.getAttackServerId());
                String defendStr = SpaceWarDataManager.instance.getKingdomStr(flag.getDefendServerId());
                SpaceWarMail mail = new SpaceWarMail();
                mail.setMailType(MailType.STWar);
                mail.setReceiver(flag.getUserId());
                mail.setUserId(flag.getUserId());
                mail.setWarId(flag.getWarId());
                mail.setAttackServerId(flag.getAttackServerId());
                mail.setDefendServerId(flag.getDefendServerId());
                mail.setAttackStr(attackStr);
                mail.setDefendStr(defendStr);
                mail.setNoticeType(flag.getNotice());
                mail.setStartTime(flag.getStartTime());
                mail.setCityLevel(GlobalConf.instance.getStWarCityLevel());
                mail.setWin(flag.isWin());
                mail.setRank(flag.getRank());
                mail.setReward(RewardUtil.toList(flag.getRewards()));
                MailService.instance.createRewardMail(mail);
                //                switch (flag.getNotice()) {
                //                case RelamRank:
                //                    OperateLogService.instance.logMail(mail, OperateMailType.SpaceWarRelam, mail.getWarId());
                //                    break;
                //                case AlliRank:
                //                    OperateLogService.instance.logMail(mail, OperateMailType.SpaceWarAlli, mail.getWarId());
                //                    break;
                //                case UserRank:
                //                    OperateLogService.instance.logMail(mail, OperateMailType.SpaceWarUser, mail.getWarId());
                //                    break;
                //                }
            }
            flag.setSend(true);
            SpaceWarFlagService.instance.updateRewardFlag(flag);
        }
    }

    private void sendMail(SpaceWar war, SpaceWarNoticeType type, Map<Long, List<Reward>> rewards) {
        if (type == SpaceWarNoticeType.RelamRank || type == SpaceWarNoticeType.AlliRank || type == SpaceWarNoticeType.UserRank)
            return;
        String attackStr = SpaceWarDataManager.instance.getKingdomStr(war.getAttackServerId());
        String defendStr = SpaceWarDataManager.instance.getKingdomStr(war.getDefendServerId());
        for (Entry<Long, List<Reward>> ent : rewards.entrySet()) {
            SpaceWarMail mail = new SpaceWarMail();
            mail.setMailType(MailType.STWar);
            mail.setReceiver(ent.getKey());
            mail.setUserId(ent.getKey());
            mail.setWarId(war.getId());
            mail.setAttackServerId(war.getAttackServerId());
            mail.setDefendServerId(war.getDefendServerId());
            mail.setAttackStr(attackStr);
            mail.setDefendStr(defendStr);
            mail.setNoticeType(type);
            mail.setStartTime(war.getStartTime());
            mail.setCityLevel(GlobalConf.instance.getStWarCityLevel());
            if (type == SpaceWarNoticeType.RelamRank) {
                if (war.getResult() == SpaceWarResult.AtkWin) {
                    mail.setWin(war.getAttackServerId() == ConstantConfig.server_id);
                } else if (war.getResult() == SpaceWarResult.DefWin) {
                    mail.setWin(war.getDefendServerId() == ConstantConfig.server_id);
                }
            }
            if (ent.getValue().size() > 0) {
                mail.setReward(RewardUtil.toList(ent.getValue()));
                MailService.instance.createRewardMail(mail);
            } else {
                MailService.instance.createNewMail(mail);
            }
        }
    }

    public void checkRevengeTip() {
        List<SpaceWar> wars = dbTool.queryList("select * from " + SpaceWar.EntryTableName
                + " where (attack_server_id=? and result=2 and r_m=0 and r_w=0) or (defend_server_id=? and result=1 and r_m=0 and r_w=0);", SpaceWar.class,
                new Object[] { ConstantConfig.server_id, ConstantConfig.server_id });
        if (wars.isEmpty()) {
            return;
        }
        List<Long> activeUsers = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
        for (SpaceWar war : wars) {
            createRevengeMail(activeUsers, SpaceWarNoticeType.RevengeTip, war.getId(), war.getAttackServerId(), war.getDefendServerId());
            war.setRevengeMail(1);
            SpaceWarService.instance.updateWar(war);
        }
    }

    public void checkRevengeApply() {
        List<RevengeWar> revengeWars = this.dbTool.queryList(
                "select * from " + RevengeWar.EntryTableName + " where (atk_svr=? and atk_d=0) or (def_svr=? and def_d=0)", RevengeWar.class,
                new Object[] { ConstantConfig.server_id, ConstantConfig.server_id });
        if (revengeWars.isEmpty()) {
            return;
        }
        List<Long> activeUsers = CrossKingdomWarMailManager.instance.findActiveUserInSvr(ConstantConfig.server_id);
        for (RevengeWar r : revengeWars) {
            if (r.getAttackServer() == ConstantConfig.server_id) {
                this.createRevengeMail(activeUsers, SpaceWarNoticeType.RevengeAttack, 0, r.getAttackServer(), r.getDefendServer());
                r.setAttackDeclared(1);
                SpaceWarDbToolManager.instance.updateRevenge(r);
            } else if (r.getDefendServer() == ConstantConfig.server_id) {
                this.createRevengeMail(activeUsers, SpaceWarNoticeType.RevengeDefend, 0, r.getAttackServer(), r.getDefendServer());
                r.setDefendDeclared(1);
                SpaceWarDbToolManager.instance.updateRevenge(r);
            }
        }
    }

    private void createRevengeMail(List<Long> users, SpaceWarNoticeType type, long warId, int attackServerId, int defendServerId) {
        String attackStr = SpaceWarDataManager.instance.getKingdomStr(attackServerId);
        String defendStr = SpaceWarDataManager.instance.getKingdomStr(defendServerId);

        for (long userId : users) {
            SpaceWarMail mail = new SpaceWarMail();
            mail.setMailType(MailType.STWar);
            mail.setReceiver(userId);
            mail.setUserId(userId);
            mail.setWarId(warId);
            mail.setAttackServerId(attackServerId);
            mail.setDefendServerId(defendServerId);
            mail.setAttackStr(attackStr);
            mail.setDefendStr(defendStr);
            mail.setNoticeType(type);
            mail.setCityLevel(GlobalConf.instance.getStWarCityLevel());
            MailService.instance.createNewMail(mail);
        }
    }

}