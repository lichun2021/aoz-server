package com.camelgames.doomsdayserver.crosskingdomwar;

import com.camelgames.doomsdayserver.GameEnums.CrossKingdomWarResult;
import com.camelgames.doomsdayserver.GameEnums.KingdomWarStatus;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfo;
import com.camelgames.doomsdayserver.bean.mail.CrossKingdomWarDeclareMail;
import com.camelgames.doomsdayserver.bean.mail.CrossKingdomWarOccupyEndMail;
import com.camelgames.doomsdayserver.bean.mail.CrossKingdomWarRemindMail;
import com.camelgames.doomsdayserver.bean.mail.CrossKingdomWarRewardMail;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomAlliance;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServer;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWarUserFlag;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 跨服王战所有的邮件,都是在防守方服务器上发,进攻方服务器不处理相关邮件
 */
public class CrossKingdomWarMailManager {

    public static CrossKingdomWarMailManager instance = new CrossKingdomWarMailManager();

    public void checkWar() {
        for (CrossKingdomWar war : CrossKingdomWarDataManager.instance.getWarMap().values()) {
            trySendDeclareMail(war);
            trySendRemindMail(war);
            trySendRewardMail(war);
            trySendOccupyEndMail(war);
        }
    }

    public synchronized void trySendDeclareMail(CrossKingdomWar war) {
        if (war.isDefSvrInWar() && !war.isDeclareMail()) {
            LoggerService.debug("LoadCrossKingdomWarDataEvent declare mail " + war.getId());
            String atkStr = getKingdomAlliStr(war, true);
            String defStr = getKingdomAlliStr(war, false);
            for (int serverId : war.getBattleServers()) {
                List<MailBasic> mailList = Lists.newArrayList();
                List<Long> users = findActiveUserInSvr(serverId);
                for (long userId : users) {
                    if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                        continue;
                    }
                    CrossKingdomWarDeclareMail mail = new CrossKingdomWarDeclareMail();
                    mail.setUserId(userId);
                    mail.setReceiver(userId);
                    mail.setMailType(MailType.CrossKingdomWarDeclare);
                    mail.setWarId(war.getId());
                    mail.setAttackServerId(war.getAttackServerId());
                    mail.setDefendServerId(war.getDefendServerId());
                    mail.setAttackStr(atkStr);
                    mail.setDefendStr(defStr);
                    mail.setWarTime(war.getStartTimeInt());
                    mail.setServerId(serverId);
                    mailList.add(mail);
                }
                if (serverId == ConstantConfig.server_id) {
                    MailService.instance.createLocalMails(mailList, false);
                } else {
                    MailService.instance.createCrossMails(mailList, false, serverId);
                }
            }
            war.setDeclareMail(true);
            CrossKingdomWarDataManager.instance.updateWar(war);
        }
    }

    public synchronized void trySendRemindMail(CrossKingdomWar war) {
        if (war.isDefSvrInWar() && !war.isRemindMail() && war.inMoveCityStage()) {
            LoggerService.debug("LoadCrossKingdomWarDataEvent remind mail " + war.getId());
            String attackStr = getKingdomAlliStr(war, true);
            String defendStr = getKingdomAlliStr(war, false);
            String attackAlliStr = getAlliListingStr(war.getAttackAlliance());
            String defendAlliStr = getAlliListingStr(war.getDefendAlliance());

            for (int serverId : war.getBattleServers()) {
                List<MailBasic> mailList = Lists.newArrayList();
                List<Long> activeUser = Lists.newArrayList();
                activeUser.addAll(findAllJoinWarUserInSvr(war.getId(), serverId).keySet());
                for (long userId : activeUser) {
                    CrossKingdomWarRemindMail mail = new CrossKingdomWarRemindMail();
                    mail.setUserId(userId);
                    mail.setReceiver(userId);
                    mail.setMailType(MailType.CrossKingdomWarRemind);
                    mail.setWarId(war.getId());
                    mail.setAttackServerId(war.getAttackServerId());
                    mail.setDefendServerId(war.getDefendServerId());
                    mail.setWarTime(war.getStartTimeInt());
                    mail.setAttackStr(attackStr);
                    mail.setDefendStr(defendStr);
                    mail.setAttackAlliStr(attackAlliStr);
                    mail.setDefendAlliStr(defendAlliStr);
                    mail.setServerId(serverId);
                    mailList.add(mail);
                }
                if (serverId == ConstantConfig.server_id) {
                    MailService.instance.createLocalMails(mailList, false);
                } else {
                    MailService.instance.createCrossMails(mailList, false, serverId);
                }
            }
            war.setRemindMail(true);
            CrossKingdomWarDataManager.instance.updateWar(war);
        }
    }

    private List<Reward> getReward(CrossKingdomWar war, boolean attackSide, long userId, long allianceId, List<Reward> temp) {
        List<Reward> rewards = Lists.newArrayList();
        long alliScore = war.getAllianceScore(allianceId);
        int serverXp = attackSide ? war.getDefendNewXp() : war.getAttackNewXp();
        for (Reward r : temp) {
            int base = (int) Math.min(GlobalConf.instance.getKingdomCrossWarRewardRatio1(), Math.max(alliScore * GlobalConf.instance.getKingdomCrossWarRewardRatio2() + serverXp
                    * GlobalConf.instance.getKingdomCrossWarRewardRatio3(), 1));
            rewards.add(new Reward(r.getId(), r.getLevel(), r.getCount() * base));
        }
        if (attackSide) {
            rewards.addAll(GlobalConf.instance.getKingdomCrossWarAttackBaseReward());
        } else {
            rewards.addAll(GlobalConf.instance.getKingdomCrossWarDefenceBaseReward());
        }
        return rewards;
    }

    public synchronized void trySendRewardMail(CrossKingdomWar war) {
        if (war.isDefSvrInWar() && !war.isRewardMail() && war.getStatus() == KingdomWarStatus.waitingNext) {
            LoggerService.debug("LoadCrossKingdomWarDataEvent reward mail " + war.getId());
            Map<Long, List<Reward>> atkRewardsMap = Maps.newHashMap();
            Map<Long, Long> attackUsers = findAllJoinWarUserInSvr(war.getId(), war.getAttackServerId());
            for (long uid : attackUsers.keySet()) {
                List<Reward> r = getReward(war, true, uid, attackUsers.get(uid), war.getResult() == CrossKingdomWarResult.AtkWin ? GlobalConf.instance.getKingdomCrossWarRewardWin()
                        : GlobalConf.instance.getKingdomCrossWarRewardLose());
                atkRewardsMap.put(uid, r);
            }

            List<Long> atkMems = findWarAllMembers(war.getAttackServerId(), war.getAttackAlliance());
            for (long uid : atkMems) {
                if (!atkRewardsMap.containsKey(uid)) {
                    List<Reward> rewards = war.getResult() == CrossKingdomWarResult.AtkWin ? GlobalConf.instance.getKingdomCrossWarAlliWinNotJoinReward() : GlobalConf.instance
                            .getKingdomCrossWarAlliLoseNotJoinReward();
                    atkRewardsMap.put(uid, rewards);
                }
            }
            List<Long> atkActs = findActiveUserInSvr(war.getAttackServerId());
            for (long uid : atkActs) {
                if (!atkRewardsMap.containsKey(uid)) {
                    atkRewardsMap.put(uid, new ArrayList<Reward>());
                }
            }

            // 防守方奖励玩家
            Map<Long, List<Reward>> defRewardsMap = Maps.newHashMap();
            Map<Long, Long> defendUsers = findAllJoinWarUserInSvr(war.getId(), war.getDefendServerId());
            for (long uid : defendUsers.keySet()) {
                List<Reward> r = getReward(war, false, uid, defendUsers.get(uid), war.getResult() == CrossKingdomWarResult.DefWin ? GlobalConf.instance.getKingdomCrossWarRewardWin()
                        : GlobalConf.instance.getKingdomCrossWarRewardLose());
                defRewardsMap.put(uid, r);
            }
            List<Long> defMems = findWarAllMembers(war.getDefendServerId(), war.getDefendAlliance());
            List<Reward> rewards = war.getResult() == CrossKingdomWarResult.DefWin ? GlobalConf.instance.getKingdomCrossWarAlliWinNotJoinReward() : GlobalConf.instance
                    .getKingdomCrossWarAlliLoseNotJoinReward();
            for (long uid : defMems) {
                if (!defRewardsMap.containsKey(uid)) {
                    defRewardsMap.put(uid, rewards);
                }
            }
            List<Long> defActs = findActiveUserInSvr(war.getDefendServerId());
            for (long uid : defActs) {
                if (defRewardsMap.containsKey(uid))
                    continue;
                defRewardsMap.put(uid, new ArrayList<Reward>());
            }
            sendRewardMail(war, atkRewardsMap, true, war.getAttackServerId());
            sendRewardMail(war, defRewardsMap, false, war.getDefendServerId());

            war.setRewardMail(true);
            CrossKingdomWarDataManager.instance.updateWar(war);
        }
    }

    private void sendRewardMail(CrossKingdomWar war, Map<Long, List<Reward>> rewardsMap, boolean attack, int serverId) {
        String attackStr = CrossKingdomWarDataManager.instance.getKingdomStr(war.getAttackServerId());
        String defendStr = CrossKingdomWarDataManager.instance.getKingdomStr(war.getDefendServerId());
        String winStr = "";
        CrossKingdomAlliance alli = CrossKingdomWarDataManager.instance.getCrossKingdomAlliance(war.getWinAllianceId(attack));
        if (alli != null) {
            winStr = alli.getAlliStr();
        }
        List<MailBasic> rewardMailList = Lists.newArrayList();
        List<MailBasic> noRewardMailList = Lists.newArrayList();
        for (long userId : rewardsMap.keySet()) {
            if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                continue;
            }
            CrossKingdomWarRewardMail mail = new CrossKingdomWarRewardMail();
            mail.setUserId(userId);
            mail.setReceiver(userId);
            mail.setMailType(MailType.CrossKingdomWarReward);

            mail.setWarId(war.getId());
            mail.setAttackServerId(war.getAttackServerId());
            mail.setDefendServerId(war.getDefendServerId());
            mail.setAttackStr(attackStr);
            mail.setDefendStr(defendStr);
            mail.setWin(war.getResult() == CrossKingdomWarResult.AtkWin);
            mail.setXp(war.getChangeXp(attack));
            mail.setWinStr(winStr);
            mail.setServerId(attack ? war.getAttackServerId() : war.getDefendServerId());

            List<Reward> rewards = rewardsMap.get(userId);
            if (rewards.size() > 0) {
                mail.setReward(RewardUtil.toList(RewardUtil.combine(rewards)));
                rewardMailList.add(mail);
            } else {
                noRewardMailList.add(mail);
            }
        }
        if (serverId == ConstantConfig.server_id) {
            MailService.instance.createLocalMails(rewardMailList, true);
            MailService.instance.createLocalMails(noRewardMailList, false);
        } else {
            MailService.instance.createCrossMails(rewardMailList, true, serverId);
            MailService.instance.createCrossMails(noRewardMailList, false, serverId);
        }
    }

    public synchronized void trySendOccupyEndMail(CrossKingdomWar war) {
        if (war.isDefSvrInWar() && !war.isOccupyMail() && war.getOccupyEndTime() <= Time.nowLong() && war.getResult() == CrossKingdomWarResult.AtkWin) {
            LoggerService.debug("LoadCrossKingdomWarDataEvent occupy end mail " + war.getId());
            CrossKingdomWar nextWar = null;
            for (CrossKingdomWar t : CrossKingdomWarDataManager.instance.getWarMap().values()) {
                if (t.getWeekStart() == war.getWeekStart() + Time.Week) {
                    nextWar = t;
                    break;
                }
            }
            int occupyType = 0;
            String alliStr = "";
            String enemyStr = "";
            if (nextWar != null) {
                occupyType = 1;
                KingdomInfo lastKingdom = CrossKingdomWarService.instance.getLastKingdomInfo(war.getDefendServerId());
                AllianceInfo alliance = AllianceService.instance.getAllianceInfo(lastKingdom.getAllianceId());
                if (alliance != null) {
                    alliStr = alliance.alliStr();
                }
                int enemyServerId = nextWar.getAttackServerId() == war.getDefendServerId() ? nextWar.getDefendServerId() : nextWar.getAttackServerId();
                enemyStr = CrossKingdomWarDataManager.instance.getKingdomStr(enemyServerId);
            }
            CrossKingdomAlliance alli = CrossKingdomWarDataManager.instance.getCrossKingdomAlliance(war.getAttackWinAllianceId());
            String occupierStr = alli == null ? "#" + war.getAttackWinAllianceId() : alli.getAlliStr();
            List<Long> activeUser = findActiveUserInSvr(war.getDefendServerId());
            for (long userId : activeUser) {
                if (!WorldUserManager.getInstance().isLocalUser(userId)) {
                    continue;
                }
                CrossKingdomWarOccupyEndMail mail = new CrossKingdomWarOccupyEndMail();
                mail.setUserId(userId);
                mail.setReceiver(userId);
                mail.setMailType(MailType.CrossKingdomWarOccupyEnd);
                mail.setOccupyType(occupyType);
                mail.setOccupierStr(occupierStr);
                mail.setAlliStr(alliStr);
                mail.setEnemyStr(enemyStr);
                MailService.instance.createNewMail(mail);
            }
            war.setOccupyMail(true);
            CrossKingdomWarDataManager.instance.updateWar(war);
        }
    }

    private String getKingdomAlliStr(CrossKingdomWar war, boolean attacker) {
        int svrId = attacker ? war.getAttackServerId() : war.getDefendServerId();
        CrossKingdomServer svr = CrossKingdomWarDataManager.instance.findServer(svrId);
        if (svr != null) {
            CrossKingdomAlliance atkAlli = CrossKingdomWarDataManager.instance.getCrossKingdomAlliance(svr.getKingdomAllianceId());
            if (atkAlli != null) {
                return atkAlli.alliStr();
            }
        }
        return "#" + svrId;
    }

    private String getAlliListingStr(List<Long> allianceIds) {
        StringBuilder sb = new StringBuilder();
        for (long aid : allianceIds) {
            CrossKingdomAlliance alli = CrossKingdomWarDataManager.instance.getCrossKingdomAlliance(aid);
            if (alli != null) {
                sb.append(alli.getAlliStr() + "\r\n");
            }
        }
        return sb.toString();
    }

    public List<Long> findActiveUserInSvr(int serverId) {
        List<Long> list = Lists.newArrayList();
        int activeTime = (int) ((Time.nowLong() - 4 * Time.Week) / Time.Second);
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);
        if (dbTool != null) {
            list.addAll(dbTool.getJdbcTemplate().queryForList("select id from " + UserInfo.EntryTableName + " where last_sync_time>=" + activeTime, Long.class));
        }
        return list;
    }

    private List<Long> findWarAllMembers(int serverId, List<Long> allianceIds) {
        if (allianceIds.size() > 0) {
            JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(serverId);
            if (dbTool != null) {
                return dbTool.getJdbcTemplate().queryForList("select user_id from " + AllianceMember.EntryTableName + " where alliance_id in (" + GameUtility.convertListToString(allianceIds) + ")",
                        Long.class);
            }
        }
        return new ArrayList<Long>();
    }

    private Map<Long, Long> findAllJoinWarUserInSvr(long warId, int svrId) {
        Map<Long, Long> map = Maps.newHashMap();
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbToolByServerId(svrId);
        if (dbTool != null) {
            List<CrossKingdomWarUserFlag> list = dbTool.queryList("select * from " + CrossKingdomWarUserFlag.EntryTableName + " where war_id=" + warId, CrossKingdomWarUserFlag.class, new Object[] {});
            for (CrossKingdomWarUserFlag l : list) {
                map.put(l.getUserId(), l.getAllianceId());
            }
        }
        return map;
    }

}
