package com.camelgames.doomsdayserver.race.schedule;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;

import com.camelgames.doomsdayserver.GameEnums.AlliRaceWarStatus;
import com.camelgames.doomsdayserver.GameEnums.AlliVsBetStatus;
import com.camelgames.doomsdayserver.GameEnums.AlliVsFight;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.AlliVsBetMail;
import com.camelgames.doomsdayserver.bean.mail.AlliVsStageMail;
import com.camelgames.doomsdayserver.configs.AlliVsRewardConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.race.AlliVsDataManager;
import com.camelgames.doomsdayserver.race.AlliVsFlagService;
import com.camelgames.doomsdayserver.race.AlliVsMailManager;
import com.camelgames.doomsdayserver.race.AlliVsService;
import com.camelgames.doomsdayserver.race.bean.AlliVs;
import com.camelgames.doomsdayserver.race.bean.AlliVsBet;
import com.camelgames.doomsdayserver.race.bean.AlliVsFlagBet;
import com.camelgames.doomsdayserver.race.bean.AlliVsFlagUser;
import com.camelgames.doomsdayserver.race.bean.AlliVsRoundResult;
import com.camelgames.doomsdayserver.race.bean.AlliVsTeam;
import com.camelgames.doomsdayserver.race.bean.AlliVsTroop;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class LoadAlliVsDataEvent extends ScheduleEvent {

    private static final int rank0 = 0;
    private static final int rank1 = 1;
    private static final int rank2 = 2;
    private static final int rank4 = 4;
    private static final int rank8 = 8;
    private static final int rank16 = 16;
    private static final int rank32 = 32;
    private static final int rank64 = 64;

    @Override
    public void exec() {
        try {
            AlliVsDataManager.instance.loadAlliVsMap();
            AlliVsDataManager.instance.loadAlliVsTeam();
            AlliVsDataManager.instance.loadAlliVsRoundResult();
            AlliVsDataManager.instance.loadAlliVsTroop();
            AlliVsDataManager.instance.loadAlliVsBet();

            checkRewardMail();
            checkBetMail();
            checkApplyMail();

            checkStartMail();
            checkTop32Mail();
            checkTop1Mail();
        } catch (Throwable e) {
            LoggerService.error(this.getId() + " error", e);
        }
    }

    private void checkStartMail() {
        for (AlliVs war : AlliVsDataManager.instance.getAllivsMap().values()) {
            AlliVsMailManager.sendStartMail(war);
        }
    }

    private void checkTop1Mail() {
        for (AlliVs war : AlliVsDataManager.instance.getAllivsMap().values()) {
            AlliVsMailManager.sendTop1Mail(war);
        }
    }

    private void checkTop32Mail() {
        for (AlliVs war : AlliVsDataManager.instance.getAllivsMap().values()) {
            AlliVsMailManager.sendTop32Mail(war);
        }
    }

    private void checkApplyMail() {
        ConcurrentMap<Long, AlliVsTeam> teams = AlliVsDataManager.instance.getTeamMap();
        for (AlliVsTeam team : teams.values()) {
            if (team.getServerId() == ConstantConfig.server_id && team.getJoinTime() - Time.nowLong() >= Time.Minute) {
                AlliVsMailManager.checkAnSendAllianceApplyMail(team.getWarId(), team.getAllianceId());
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getName();
    }

    private void promote32Failed(AlliVs war, List<AlliVsFlagUser> flags, int promoteRank, int rewardRank) {
        for (AlliVsFlagUser flag : flags) {
            if (flag.isSettle32()) {
                continue;
            }
            AlliVsTeam team = AlliVsDataManager.instance.findTeam(war.getId(), flag.getAllianceId());
            AlliVsTroop troop = AlliVsDataManager.instance.findTroop(war.getId(), flag.getUserId());
            if (team == null || troop == null)
                continue;
            if (team.getStage() == AlliRaceWarStatus.Apply) {
                List<Reward> rewards = Lists.newArrayList();
                rewards = calcReward(rewardRank, troop.isBattled());
                flag.setSettle32(true);
                flag.setSettle16(true);
                flag.setSettle8(true);
                flag.setSettle4(true);
                flag.setSettle2(true);
                flag.setSettle1(true);
                AlliVsFlagService.instance.updateFlag(flag);
                AlliVsService.instance.addPromoteLog(flag.getUserId(), flag.getWarId(), rewards, "promote_failed", rank32);
                sendMail(flag.getWarId(), flag.getUserId(), flag.getAllianceId(), false, promoteRank, rewards);
            }
        }
    }

    private void promote16Failed(AlliVs war, List<AlliVsFlagUser> flags, int promoteRank, int rewardRank) {
        for (AlliVsFlagUser flag : flags) {
            if (flag.isSettle16()) {
                continue;
            }
            AlliVsTeam team = AlliVsDataManager.instance.findTeam(war.getId(), flag.getAllianceId());
            AlliVsTroop troop = AlliVsDataManager.instance.findTroop(war.getId(), flag.getUserId());
            if (team == null || troop == null)
                continue;
            if (team.getStage() == AlliRaceWarStatus.Fight32) {
                List<Reward> rewards = Lists.newArrayList();
                rewards = calcReward(rewardRank, troop.isBattled());
                flag.setSettle16(true);
                flag.setSettle8(true);
                flag.setSettle4(true);
                flag.setSettle2(true);
                flag.setSettle1(true);
                AlliVsFlagService.instance.updateFlag(flag);
                AlliVsService.instance.addPromoteLog(flag.getUserId(), flag.getWarId(), rewards, "promote_failed", rank16);
                sendMail(flag.getWarId(), flag.getUserId(), flag.getAllianceId(), false, promoteRank, rewards);
            }
        }
    }

    private void promote8Failed(AlliVs war, List<AlliVsFlagUser> flags, int promoteRank, int rewardRank) {
        for (AlliVsFlagUser flag : flags) {
            if (flag.isSettle8()) {
                continue;
            }
            AlliVsTeam team = AlliVsDataManager.instance.findTeam(war.getId(), flag.getAllianceId());
            AlliVsTroop troop = AlliVsDataManager.instance.findTroop(war.getId(), flag.getUserId());
            if (team == null || troop == null)
                continue;
            if (team.getStage() == AlliRaceWarStatus.Fight16) {
                List<Reward> rewards = Lists.newArrayList();
                rewards = calcReward(rewardRank, troop.isBattled());
                flag.setSettle8(true);
                flag.setSettle4(true);
                flag.setSettle2(true);
                flag.setSettle1(true);
                AlliVsFlagService.instance.updateFlag(flag);
                AlliVsService.instance.addPromoteLog(flag.getUserId(), flag.getWarId(), rewards, "promote_failed", rank8);
                sendMail(flag.getWarId(), flag.getUserId(), flag.getAllianceId(), false, promoteRank, rewards);
            }
        }
    }

    private void promote4Failed(AlliVs war, List<AlliVsFlagUser> flags, int promoteRank, int rewardRank) {
        for (AlliVsFlagUser flag : flags) {
            if (flag.isSettle4()) {
                continue;
            }
            AlliVsTeam team = AlliVsDataManager.instance.findTeam(war.getId(), flag.getAllianceId());
            AlliVsTroop troop = AlliVsDataManager.instance.findTroop(war.getId(), flag.getUserId());
            if (team == null || troop == null)
                continue;
            if (team.getStage() == AlliRaceWarStatus.Fight8) {
                List<Reward> rewards = Lists.newArrayList();
                rewards = calcReward(rewardRank, troop.isBattled());
                flag.setSettle4(true);
                flag.setSettle2(true);
                flag.setSettle1(true);
                AlliVsFlagService.instance.updateFlag(flag);
                AlliVsService.instance.addPromoteLog(flag.getUserId(), flag.getWarId(), rewards, "promote_failed", rank4);
                sendMail(flag.getWarId(), flag.getUserId(), flag.getAllianceId(), false, promoteRank, rewards);
            }
        }
    }

    private void promote2Failed(AlliVs war, List<AlliVsFlagUser> flags, int promoteRank, int rewardRank) {
        for (AlliVsFlagUser flag : flags) {
            if (flag.isSettle2()) {
                continue;
            }
            AlliVsTeam team = AlliVsDataManager.instance.findTeam(war.getId(), flag.getAllianceId());
            AlliVsTroop troop = AlliVsDataManager.instance.findTroop(war.getId(), flag.getUserId());
            if (team == null || troop == null)
                continue;
            if (team.getStage() == AlliRaceWarStatus.Fight4) {
                List<Reward> rewards = Lists.newArrayList();
                rewards = calcReward(rewardRank, troop.isBattled());
                flag.setSettle2(true);
                flag.setSettle1(true);
                AlliVsFlagService.instance.updateFlag(flag);
                AlliVsService.instance.addPromoteLog(flag.getUserId(), flag.getWarId(), rewards, "promote_failed", rank2);
                sendMail(flag.getWarId(), flag.getUserId(), flag.getAllianceId(), false, promoteRank, rewards);
            }
        }
    }

    private void promote1Failed(AlliVs war, List<AlliVsFlagUser> flags, int promoteRank, int rewardRank) {
        for (AlliVsFlagUser flag : flags) {
            if (flag.isSettle1()) {
                continue;
            }
            AlliVsTeam team = AlliVsDataManager.instance.findTeam(war.getId(), flag.getAllianceId());
            AlliVsTroop troop = AlliVsDataManager.instance.findTroop(war.getId(), flag.getUserId());
            if (team == null || troop == null)
                continue;
            if (team.getStage() == AlliRaceWarStatus.Fight2) {
                List<Reward> rewards = Lists.newArrayList();
                rewards = calcReward(rewardRank, troop.isBattled());
                flag.setSettle1(true);
                AlliVsFlagService.instance.updateFlag(flag);
                AlliVsService.instance.addPromoteLog(flag.getUserId(), flag.getWarId(), rewards, "promote_failed", rank1);
                sendMail(flag.getWarId(), flag.getUserId(), flag.getAllianceId(), false, promoteRank, rewards);
            }
        }
    }

    private void promote32Success(AlliVs war, List<AlliVsFlagUser> flags, int promoteRank, int rewardRank) {
        for (AlliVsFlagUser flag : flags) {
            if (flag.isSettle32())
                continue;
            AlliVsTeam team = AlliVsDataManager.instance.findTeam(war.getId(), flag.getAllianceId());
            AlliVsTroop troop = AlliVsDataManager.instance.findTroop(war.getId(), flag.getUserId());
            if (team == null || troop == null)
                continue;
            if (team.getStage() == AlliRaceWarStatus.Fight32) {
                List<Reward> rewards = calcReward(rewardRank, troop.isBattled());
                flag.setSettle32(true);
                AlliVsFlagService.instance.updateFlag(flag);
                AlliVsService.instance.addPromoteLog(flag.getUserId(), flag.getWarId(), rewards, "promote_success", rank32);
                sendMail(flag.getWarId(), flag.getUserId(), flag.getAllianceId(), true, promoteRank, rewards);
            }
        }
    }

    private void promote16Success(AlliVs war, List<AlliVsFlagUser> flags, int promoteRank, int rewardRank) {
        for (AlliVsFlagUser flag : flags) {
            if (flag.isSettle16())
                continue;
            AlliVsTeam team = AlliVsDataManager.instance.findTeam(war.getId(), flag.getAllianceId());
            AlliVsTroop troop = AlliVsDataManager.instance.findTroop(war.getId(), flag.getUserId());
            if (team == null || troop == null)
                continue;
            if (team.getStage() == AlliRaceWarStatus.Fight16) {
                List<Reward> rewards = calcReward(rewardRank, troop.isBattled());
                flag.setSettle16(true);
                AlliVsFlagService.instance.updateFlag(flag);
                AlliVsService.instance.addPromoteLog(flag.getUserId(), flag.getWarId(), rewards, "promote_success", rank16);
                sendMail(flag.getWarId(), flag.getUserId(), flag.getAllianceId(), true, promoteRank, rewards);
            }
        }
    }

    private void promote8Success(AlliVs war, List<AlliVsFlagUser> flags, int promoteRank, int rewardRank) {
        for (AlliVsFlagUser flag : flags) {
            if (flag.isSettle8())
                continue;
            AlliVsTeam team = AlliVsDataManager.instance.findTeam(war.getId(), flag.getAllianceId());
            AlliVsTroop troop = AlliVsDataManager.instance.findTroop(war.getId(), flag.getUserId());
            if (team == null || troop == null)
                continue;
            if (team.getStage() == AlliRaceWarStatus.Fight8) {
                List<Reward> rewards = calcReward(rewardRank, troop.isBattled());
                flag.setSettle8(true);
                AlliVsFlagService.instance.updateFlag(flag);
                AlliVsService.instance.addPromoteLog(flag.getUserId(), flag.getWarId(), rewards, "promote_success", rank8);
                sendMail(flag.getWarId(), flag.getUserId(), flag.getAllianceId(), true, promoteRank, rewards);
            }
        }
    }

    private void promote4Success(AlliVs war, List<AlliVsFlagUser> flags, int promoteRank, int rewardRank) {
        for (AlliVsFlagUser flag : flags) {
            if (flag.isSettle4())
                continue;
            AlliVsTeam team = AlliVsDataManager.instance.findTeam(war.getId(), flag.getAllianceId());
            AlliVsTroop troop = AlliVsDataManager.instance.findTroop(war.getId(), flag.getUserId());
            if (team == null || troop == null)
                continue;
            if (team.getStage() == AlliRaceWarStatus.Fight4) {
                List<Reward> rewards = calcReward(rewardRank, troop.isBattled());
                flag.setSettle4(true);
                AlliVsFlagService.instance.updateFlag(flag);
                AlliVsService.instance.addPromoteLog(flag.getUserId(), flag.getWarId(), rewards, "promote_success", rank4);
                sendMail(flag.getWarId(), flag.getUserId(), flag.getAllianceId(), true, promoteRank, rewards);
            }
        }
    }

    private void promote2Success(AlliVs war, List<AlliVsFlagUser> flags, int promoteRank, int rewardRank) {
        for (AlliVsFlagUser flag : flags) {
            if (flag.isSettle2())
                continue;
            AlliVsTeam team = AlliVsDataManager.instance.findTeam(war.getId(), flag.getAllianceId());
            AlliVsTroop troop = AlliVsDataManager.instance.findTroop(war.getId(), flag.getUserId());
            if (team == null || troop == null)
                continue;
            if (team.getStage() == AlliRaceWarStatus.Fight2) {
                List<Reward> rewards = calcReward(rewardRank, troop.isBattled());
                flag.setSettle2(true);
                AlliVsFlagService.instance.updateFlag(flag);
                AlliVsService.instance.addPromoteLog(flag.getUserId(), flag.getWarId(), rewards, "promote_success", rank2);
                sendMail(flag.getWarId(), flag.getUserId(), flag.getAllianceId(), true, promoteRank, rewards);
            }
        }
    }

    private void promote1Success(AlliVs war, List<AlliVsFlagUser> flags, int promoteRank, int rewardRank) {
        for (AlliVsFlagUser flag : flags) {
            if (flag.isSettle1())
                continue;
            AlliVsTeam team = AlliVsDataManager.instance.findTeam(war.getId(), flag.getAllianceId());
            AlliVsTroop troop = AlliVsDataManager.instance.findTroop(war.getId(), flag.getUserId());
            if (team == null || troop == null)
                continue;
            if (team.getStage() == AlliRaceWarStatus.Fight1) {
                List<Reward> rewards = calcReward(rewardRank, troop.isBattled());
                flag.setSettle1(true);
                AlliVsFlagService.instance.updateFlag(flag);
                AlliVsService.instance.addPromoteLog(flag.getUserId(), flag.getWarId(), rewards, "promote_success", rank1);
                sendMail(flag.getWarId(), flag.getUserId(), flag.getAllianceId(), true, promoteRank, rewards);
            }
        }
    }

    // 检查奖励是否发送
    public void checkRewardMail() {
        Map<Long, AlliVs> warMap = AlliVsDataManager.instance.getAllivsMap();
        for (AlliVs war : warMap.values()) {
            if (war.openInServer(ConstantConfig.server_id) && war.getStage() != AlliRaceWarStatus.Cancel) {
                List<AlliVsFlagUser> flags = AlliVsFlagService.instance.findByWarId(AlliVsFlagUser.class, war.getId());
                if (war.isComplete(AlliRaceWarStatus.Fight32, AlliVsFight.next)) {// 32强晋级
                    promote32Failed(war, flags, rank64, rank64);
                    if (war.getStage().id() >= AlliRaceWarStatus.Prepare16.id()) {
                        promote32Success(war, flags, rank64, rank0);
                    }
                }
                if (war.isComplete(AlliRaceWarStatus.Fight16, AlliVsFight.next) && war.getStage().id() >= AlliRaceWarStatus.Prepare8.id()) {// 16强晋级
                    promote16Failed(war, flags, rank32, rank32);
                    promote16Success(war, flags, rank32, rank0);
                }
                if (war.isComplete(AlliRaceWarStatus.Fight8, AlliVsFight.next) && war.getStage().id() >= AlliRaceWarStatus.Prepare4.id()) { // 8强晋级
                    promote8Failed(war, flags, rank16, rank16);
                    promote8Success(war, flags, rank16, rank0);
                }
                if (war.isComplete(AlliRaceWarStatus.Fight4, AlliVsFight.next) && war.getStage().id() >= AlliRaceWarStatus.Prepare2.id()) { // 4强晋级
                    promote4Failed(war, flags, rank8, rank8);
                    promote4Success(war, flags, rank8, rank0);
                }
                if (war.isComplete(AlliRaceWarStatus.Fight2, AlliVsFight.next) && war.getStage().id() >= AlliRaceWarStatus.Prepare1.id()) { // 2强晋级
                    promote2Failed(war, flags, rank4, rank4);
                    promote2Success(war, flags, rank4, rank0);
                }
                if (war.isComplete(AlliRaceWarStatus.Fight1, AlliVsFight.next) && war.getStage() == AlliRaceWarStatus.Finished) { // 1强
                    promote1Failed(war, flags, rank2, rank2);
                    promote1Success(war, flags, rank2, rank1);
                }
            }
        }
    }

    private List<Reward> calcReward(int rank, boolean joinBattle) {
        List<Reward> list = Lists.newArrayList();
        for (AlliVsRewardConf conf : ConfigManager.getInstance().getAlliVsRewardConfMap().values()) {
            if (rank == conf.getRank()) {
                if (joinBattle) {
                    list.addAll(conf.getRewardForPlayers());
                } else {
                    list.addAll(conf.getRewardForOthers());
                }
            }
        }
        return list;
    }

    private String enemyString(long warId, long allianceId, boolean win) {
        String enemyStr = "";
        long max = 0;
        Map<Long, AlliVsRoundResult> map = AlliVsDataManager.instance.getRoundMap();
        for (AlliVsRoundResult r : map.values()) {
            if (r.getWarId() == warId && r.getAllianceId() == allianceId && r.isWin() == win && r.getId() > max) {
                enemyStr = r.enemyStr();
                max = r.getId();
            }
        }
        return enemyStr;
    }

    private String enemyAllString(long warId, long allianceId, boolean win) {
        StringBuilder sb = new StringBuilder();
        boolean onlyOne = true; // 为了换行,在邮件中显示格式整齐
        Map<Long, AlliVsRoundResult> map = AlliVsDataManager.instance.getRoundMap();
        for (AlliVsRoundResult r : map.values()) {
            if (r.getWarId() == warId && r.getAllianceId() == allianceId && r.isWin() == win) {
                if (sb.length() == 0) {
                    sb.append(r.enemyStr());
                } else if (sb.length() > 800) {
                    break;
                } else {
                    onlyOne = false;
                    sb.append("\r\n    " + r.enemyStr());
                }
            }
        }
        return onlyOne ? sb.toString() : "\r\n    " + sb.toString();
    }

    private void sendMail(long warId, long userId, long allianceId, boolean promoted, int stage, List<Reward> rewards) {
        AlliVs war = AlliVsDataManager.instance.getAllivsMap().get(warId);
        if (war == null)
            return;
        AlliVsStageMail mail = new AlliVsStageMail();
        mail.setMailType(MailType.AlliVsStage);
        mail.setUserId(userId);
        mail.setReceiver(userId);
        mail.setLostStr(enemyString(warId, allianceId, false));
        if (stage == rank64) {
            mail.setWinStr(enemyAllString(warId, allianceId, true));
        } else {
            mail.setWinStr(enemyString(warId, allianceId, true));
        }
        mail.setStage(stage);
        mail.setPromoted(promoted);
        mail.setWarIndex(war.getWarIndex());
        if (rewards != null && rewards.size() > 0) {
            mail.setReward(RewardUtil.toList(rewards));
            MailService.instance.createRewardMail(mail);
        } else {
            MailService.instance.createNewMail(mail);
        }
    }

    private void checkBetMail() {
        Map<Long, AlliVs> warMap = AlliVsDataManager.instance.getAllivsMap();
        Map<Long, AlliVsBet> betMap = AlliVsDataManager.instance.getBetMap();
        for (AlliVs war : warMap.values()) {
            List<AlliVsFlagBet> flags = AlliVsFlagService.instance.findByWarId(AlliVsFlagBet.class, war.getId());
            for (AlliVsFlagBet flag : flags) {
                if (flag.isSettle())
                    continue;
                if (Time.nowLong() - flag.getCreateTime() <= Time.Minute * 5) {
                    continue;
                }
                UserInfo user = AccountService.instance.getUserInfo(flag.getUserId());
                AlliVsBet bet = null;
                for (AlliVsBet b : betMap.values()) {
                    if (b.getFlagId() == flag.getId()) {
                        bet = b;
                        break;
                    }
                }

                if (bet == null) {// 调用争霸赛服务器失败了，返还扣除的赌注
                    AlliVsFlagService.instance.updateBet(flag, flag.getMojo());

                    AlliVsBetMail mail = new AlliVsBetMail();
                    mail.setUserId(user.getId());
                    mail.setReceiver(user.getId());
                    mail.setMailType(MailType.AlliVsBet);
                    mail.setBetType(2);
                    mail.setReward(Lists.newArrayList(GlobalType.freeMojo.id(), 0, flag.getMojo()));
                    MailService.instance.createRewardMail(mail);

                    AlliVsService.instance.addBetLog(flag, "bet_failed");
                } else {
                    if (bet.getStatus() == AlliVsBetStatus.wait)
                        continue;
                    if (bet.getStatus() == AlliVsBetStatus.cancel) {
                        AlliVsBetMail mail = new AlliVsBetMail();
                        mail.setUserId(user.getId());
                        mail.setReceiver(user.getId());
                        mail.setMailType(MailType.AlliVsBet);
                        mail.setBetType(1);
                        mail.setReward(Lists.newArrayList(GlobalType.freeMojo.id(), 0, bet.getCancelMojo()));
                        MailService.instance.createRewardMail(mail);

                        AlliVsFlagService.instance.updateBet(flag, bet.getCancelMojo());
                        AlliVsService.instance.addBetLog(flag, "bet_cancel");
                    } else {
                        if (bet.getRewardTime() >= Time.nowLong())
                            continue;
                        AlliVsBetMail mail = new AlliVsBetMail();
                        mail.setUserId(user.getId());
                        mail.setReceiver(user.getId());
                        mail.setMailType(MailType.AlliVsBet);
                        mail.setSupportStr(bet.getSupportStr());
                        mail.setOpposeStr(bet.getOpposeStr());
                        mail.setWin(bet.isWin());
                        mail.setBetType(0);
                        if (bet.getWinMojo() > 0) {
                            mail.setReward(Lists.newArrayList(GlobalType.freeMojo.id(), 0, bet.getWinMojo()));
                            MailService.instance.createRewardMail(mail);
                        } else {
                            MailService.instance.createNewMail(mail);
                        }

                        AlliVsFlagService.instance.updateBet(flag, bet.getWinMojo());
                        AlliVsService.instance.addBetLog(flag, "bet_finish");
                    }
                }
            }
        }
    }

}
