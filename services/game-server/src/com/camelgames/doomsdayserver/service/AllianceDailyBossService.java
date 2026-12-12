package com.camelgames.doomsdayserver.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.GameEnums.CityBattleRole;
import com.camelgames.doomsdayserver.GameEnums.OperateBattleType;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.ServerEnums.DailyTaskType;
import com.camelgames.doomsdayserver.bean.AllianceDailyBigBossAlli;
import com.camelgames.doomsdayserver.bean.AllianceDailyBossProgress;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserAllianceDailyBoss;
import com.camelgames.doomsdayserver.bean.UserAllianceDailyBossHistory;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.AllianceDailyBossHpConf;
import com.camelgames.doomsdayserver.configs.AllianceDailyBossIndexConf;
import com.camelgames.doomsdayserver.configs.AllianceDailyBossRankRewardConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleArmyData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleWarriorData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFightAllianceDailyBoss;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.battle.NpcBattleResult;
import com.camelgames.doomsdayserver.service.battle.TroopFormation;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.tools.Time;

public class AllianceDailyBossService {

    public static AllianceDailyBossService instance;

    private GameStorageManager storageManager;

    public AllianceDailyBossService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void updateUserAllianceDailyBoss(UserAllianceDailyBoss boss) {
        this.storageManager.update(boss);
        CommonResponse.getMessage(boss.getUserId()).getUpdate().allianceDailyBossTodayTimes = boss.getFightCount();
    }

    public int getFightCount(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (user != null && user.hasAlliance()) {
            AllianceDailyBigBossAlli bossAlli = AllianceDailyBigBossService.instance.findNearestBossAlli(user.getAllianceId());
            if (bossAlli != null && bossAlli.isWait()) {
                return GlobalConf.instance.getAllianceDailyBossAttackCount();
            }
            return this.getUserAllianceDailyBoss(userId).getFightCount();
        }
        return 0;
    }

    public UserAllianceDailyBoss getUserAllianceDailyBoss(long userId) {
        UserAllianceDailyBoss boss = storageManager.getCross(UserAllianceDailyBoss.class, userId);
        long timeNow = Time.nowLong();
        if (boss == null) {
            boss = new UserAllianceDailyBoss();
            boss.setUserId(userId);
            boss.setRefreshTime(timeNow);
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            boss.setAllianceId(user != null ? user.getAllianceId() : 0);
            storageManager.create(boss);
        } else if (!Time.isSameDay(boss.getRefreshTime(), timeNow)) {
            boss.setRefreshTime(timeNow);
            boss.setFightCount(0);
            this.updateUserAllianceDailyBoss(boss);
        }
        return boss;
    }

    public AllianceDailyBossProgress getAllianceDailyBossProgress(long allianceId) {
        AllianceDailyBossProgress progress = storageManager.getCross(AllianceDailyBossProgress.class, allianceId);
        if (progress == null) {
            progress = new AllianceDailyBossProgress();
            progress.setAllianceId(allianceId);
            progress.setHpPercent(1);
            List<AllianceDailyBossIndexConf> confs = ConfigManager.getInstance().getAllianceDailyBossConfs();
            progress.setCurrentIndex(confs.get(0).getIndex());
            storageManager.create(progress);
        }
        return progress;
    }

    public void update(AllianceDailyBossProgress progress) {
        this.storageManager.update(progress);
    }

    public void update(UserAllianceDailyBoss dailyBoss) {
        this.storageManager.update(dailyBoss);
    }

    public void fight(UserInfo user, Map<Integer, Integer> soldiers, Long fighterId, AllianceDailyBossProgress progress, RPCFightAllianceDailyBoss.Response response) {
        AllianceDailyBossIndexConf conf = ConfigManager.getInstance().getAllianceDailyBossConfs().get(progress.getCurrentIndex() - 1);
        BattleData battleData = createBattle(user, soldiers, fighterId, conf, progress.getHpPercent());
        RPCBattleFight.Response fightResponse = BattleService.instance.fight(battleData, 0);
        BattleData finalBattleData = fightResponse.finalBattleData;

        boolean isAttackWin = finalBattleData.attackerWin;
        double leftHpPercent = isAttackWin ? 0 : finalBattleData.leftBossHpRate;
        double userDamagePercent = progress.getHpPercent() - leftHpPercent;
        response.battle = battleData;
        UserAllianceDailyBoss userDailyBoss = this.getUserAllianceDailyBoss(user.getId());
        userDailyBoss.setFightCount(userDailyBoss.getFightCount() + 1);
        userDailyBoss.setAllianceId(user.getAllianceId());
        this.addBattleLog(user.getId(), user.getAllianceId(), progress.getCurrentIndex(), isAttackWin, progress.getHpPercent(), leftHpPercent);
        if (!isAttackWin && leftHpPercent <= 0) {
            LoggerService.error("AllianceDailyBoss fight error! user=" + user.getId() + ", allianceid=" + user.getAllianceId(), new RuntimeException());
        }

        if (userDamagePercent >= 0) {
            WarriorConf wConf = WarriorConfManager.getInstance().getWarriorConf(conf.getBossId());
            int damageHp = (int)(wConf.getHp() * userDamagePercent);
            List<Reward> damageFixAndBaseRewards = conf.getDamageFixAndBaseRewards(damageHp);
            List<Reward> damageRandomRewards = conf.getDamageRandomRewards(damageHp);
            List<Reward> personRewards = RewardUtil.combine(damageFixAndBaseRewards, damageRandomRewards);
            response.rewards = personRewards;
            response.randomRewardDamage = conf.getRandomRewardDamage();
            response.randomRewards = damageRandomRewards;
            RewardService.getInstance().giveRewards(user, personRewards);
            userDailyBoss.setDamagePercent(userDailyBoss.getDamagePercent() + userDamagePercent);

            progress.addBattleUser(user.getId());
            if (!isAttackWin && leftHpPercent <= 0) {
                leftHpPercent = 0.00000001;
            }
            calculateRankRewards(conf, user.getAllianceId(), progress.getBattleUsers(), progress.getHpPercent(), leftHpPercent, wConf.getHp());
            if (isAttackWin) {
                List<UserAllianceDailyBoss> userDailyBossList = findAndSortUserAllianceDailyBossList(user.getAllianceId(), progress.getBattleUsers());
                int count = Math.min(userDailyBossList.size(), 10);
                Mails.sendAllianceDailyBossWin(user.getAllianceId(), conf.getIndex(), conf.getBossId(), wConf.getHp(), userDailyBossList.subList(0, count));
                for (UserAllianceDailyBoss boss : userDailyBossList) {
                    boss.setDamagePercent(0);
                    this.updateUserAllianceDailyBoss(boss);
                }
                int oldIndex = progress.getCurrentIndex();
                progress.reset(conf.getNextIndex());
                OperateLogService.instance.logBattle(user.getId(), OperateBattleType.KillAllianceDailyBoss);
                AllianceDailyBigBossService.instance.tryInitBigBossAlli(oldIndex, progress.getAllianceId());
            } else {
                progress.setHpPercent(leftHpPercent);
            }
            RankingManager.instance.recordRanking(RankInfoType.AllianceDailyBoss, progress.getAllianceId());
        }
        UserDailyTaskService.instance.record(user, DailyTaskType.AllianceDailyBoss, 1);
        OperateLogService.instance.logBattle(user.getId(), OperateBattleType.AttackAllianceDailyBoss);
        this.updateUserAllianceDailyBoss(userDailyBoss);
        this.update(progress);
    }

    public void addBattleLog(long userId, long allianceId, int bossIndex, boolean win, double oldHpPercent, double leftHpPercent) {
        try {
            RewardLog log = new RewardLog(bossIndex, 0, 0, String.valueOf(allianceId), String.valueOf(oldHpPercent), String.valueOf(leftHpPercent),
                    String.valueOf(win));
            log.setLogName("alliance_daily_boss_fight");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add alliance daily boss fight error!");
        }
    }

    private void calculateRankRewards(AllianceDailyBossIndexConf conf, long allianceId, List<Long> battleUsers, double oldDamagePercent,
                                      double newDamagePercent, long bossMaxHp) {
        List<AllianceDailyBossHpConf> hpConfs = conf.getAvailableHpConfs(oldDamagePercent, newDamagePercent);
        if (hpConfs.size() > 0) {
            List<UserAllianceDailyBoss> userDailyBossList = findAndSortUserAllianceDailyBossList(allianceId, battleUsers);
            for (AllianceDailyBossHpConf hpConf : hpConfs) {
                int allianceDamage = (int) Math.round((1 - hpConf.getHpPercent()) * bossMaxHp);
                for (AllianceDailyBossRankRewardConf rankRewardConf : hpConf.getRankRewards()) {
                    if (rankRewardConf.getMinRank() > userDailyBossList.size()) {
                        break;
                    }
                    for (int index = rankRewardConf.getMinRank(); index <= Math.min(rankRewardConf.getMaxRank(), userDailyBossList.size()); index++) {
                        UserAllianceDailyBoss userAllianceDailyBoss = userDailyBossList.get(index - 1);
                        if (userAllianceDailyBoss.getDamagePercent() > 0) {
                            UserInfo user = AccountService.instance.getUserInfo(userAllianceDailyBoss.getUserId());
                            Mails.sendAllianceDailyBossUserRank(user.getId(), conf.getBossId(), index, hpConf.getHpPercent() == 0,
                                    (int) (userAllianceDailyBoss.getDamagePercent() * bossMaxHp), allianceDamage, rankRewardConf.getRewards());
                        }
                    }
                }
            }
        }
    }

    public List<UserAllianceDailyBoss> findAndSortUserAllianceDailyBossList(long allianceId, List<Long> battleUsers) {
        List<UserAllianceDailyBoss> list = new ArrayList<UserAllianceDailyBoss>();
        for (long userId : battleUsers) {
            if (WorldUserManager.getInstance().isLocalUser(userId)) {
                UserAllianceDailyBoss userBoss = this.getUserAllianceDailyBoss(userId);
                if (userBoss.getAllianceId() == allianceId) {
                    list.add(userBoss);
                }
            } else {
                LoggerService.debug("findAndSortUserAllianceDailyBossList uid:{} not local user.", userId);
            }
        }
        Collections.sort(list, new Comparator<UserAllianceDailyBoss>() {
            @Override
            public int compare(UserAllianceDailyBoss o1, UserAllianceDailyBoss o2) {
                if (o1.getDamagePercent() > o2.getDamagePercent()) {
                    return -1;
                } else if (o1.getDamagePercent() < o2.getDamagePercent()) {
                    return 1;
                }
                if (o1.getUserId() < o2.getUserId()) {
                    return -1;
                } else {
                    return o1.getUserId() > o2.getUserId() ? 1 : 0;
                }
            }
        });

        return list;
    }

    public BattleData createBattle(UserInfo user, Map<Integer, Integer> soldiers, Long fighterId, AllianceDailyBossIndexConf conf, double hpPercent) {
        BattleData battleData = new BattleData();
        battleData.attacker = user.getId();
        battleData.defender = UserInfo.NPC_USER;
        battleData.marchingTroops.add(createUserTroop(user, soldiers, fighterId));


        BattleTroopData npcBattleTroop = createNpcTroop(conf, hpPercent);
        battleData.marchingTroops.add(npcBattleTroop);
        battleData.users.put(npcBattleTroop.userView.id, npcBattleTroop.userView);
        battleData.users.put(user.getId(), ViewService.instance.createBattleUserView(user.getId(), CityBattleRole.none, false, fighterId));
        battleData.setArmySourceId();
        battleData.id = user.getId(); //这个主要是在保存战斗录像日志的时候方便检查
        battleData.createRandomSeed();
        return battleData;
    }

    private BattleTroopData createNpcTroop(AllianceDailyBossIndexConf conf, double hp) {
        Map<Integer, Double> soldiers = new HashMap<Integer, Double>();
        soldiers.put(conf.getBossId(), hp);
        TroopFormation formation = TroopFormation.createFloatNpcFormation(UserInfo.NPC_USER, soldiers);
        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = TroopInfo.NPC_TROOP_ID;
        troopData.userId = UserInfo.NPC_USER;
        troopData.armyId = -1;
        troopData.armySourceId = UserInfo.NPC_USER;
        troopData.arriveTime = 0;
        troopData.arriveFrame = 0;
        troopData.userView = new ViewUserSimple();
        troopData.userView.id = UserInfo.NPC_USER;
        troopData.userView.name = conf.getBossId() + "";
        troopData.userView.armySourceId = 0L;
        troopData.userView.power = (int) conf.getPower();
        troopData.userView.x = 0;
        troopData.userView.y = 0;
        troopData.userView.armySourceId = UserInfo.NPC_USER;
        formation.buildData(troopData, BattleFieldPosition.top);
        return troopData;
    }

    public BattleTroopData createUserTroop(UserInfo user, Map<Integer, Integer> soldierMap, Long fighterId) {
        TroopFormation formation = new TroopFormation(user.getId(), soldierMap);
        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = user.getId();
        troopData.userId = user.getId();
        troopData.armyId = -1;
        troopData.arriveTime = 0;
        troopData.arriveFrame = 0;
        troopData.userView = ViewService.instance.createBattleUserView(user.getId(), CityBattleRole.none, false, fighterId);
        troopData.userView.titanPveRatio = BattleService.instance.computeTitanPveRatio(user.getId());
        troopData.userView.fighterPveRatio = BattleService.instance.computeFighterPveRatio(user.getId());
        troopData.armySourceId = troopData.userView.armySourceId;
        formation.buildData(troopData, BattleFieldPosition.bottom);
        return troopData;
    }

    public void changeAlliance(long userId, long allianceId) {
        UserAllianceDailyBoss userBoss = this.getUserAllianceDailyBoss(userId);
        userBoss.setAllianceId(allianceId);
        userBoss.setDamagePercent(0);
        LoggerService.debug("user {} change to alliance {} , dailyboss damage to zero!", userId, allianceId);
        storageManager.update(userBoss);
    }

    public void dismissAlliance(long allianceId) {
        AllianceDailyBossProgress progress = this.storageManager.getCross(AllianceDailyBossProgress.class, allianceId);
        if (progress != null) {
            this.storageManager.delete(progress);
        }
    }

    public NpcBattleResult processActivityNpcResult(BattleData finalBattleData, int bossId) {
        //Map<Integer, Double> bossLeftHpMap = getNpcLeftHp(finalBattleData);

        Map<Long, Double> userDamageMap = getNpcBattleUserDamageMap(finalBattleData);
        WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(bossId);
        Map<Long, Long> damageScoreMap = getScoreMap(userDamageMap, warriorConf);

        NpcBattleResult npcBattleResult = new NpcBattleResult();
        //npcBattleResult.bossLeftHpMap = bossLeftHpMap;
        npcBattleResult.userDamageMap = userDamageMap;
        npcBattleResult.wrriorConf = warriorConf;
        npcBattleResult.damageScoreMap = damageScoreMap;
        return npcBattleResult;
    }

    private Map<Long, Long> getScoreMap(Map<Long, Double> killMap, WarriorConf warriorConf) {
        Map<Long, Long> retMap = new HashMap<Long, Long>();
        for (Long userId : killMap.keySet()) {
            if (userId.equals(UserInfo.NPC_USER)) {
                continue;
            } else {
                double dps = killMap.get(userId);
                // boss总血量
                long bossTotalHp = warriorConf.getHp();
                long addScore = 0;
                if (dps > 1) {
                    addScore = (long) bossTotalHp;
                } else if (dps > 0) {
                    addScore = (long) (bossTotalHp * dps);
                } else {
                    addScore = 0l;
                }
                if (!retMap.containsKey(userId)) {
                    retMap.put(userId, 0l);
                }
                retMap.put(userId, retMap.get(userId) + addScore);
            }
        }
        return retMap;
    }

    private Map<Long, Double> getNpcBattleUserDamageMap(BattleData finalBattleData) {
        Map<Long, Double> killMap = new HashMap<Long, Double>();
        for (Map.Entry<Long, Map<Integer, List<Double>>> entry : finalBattleData.scores.entrySet()) {
            long userId = entry.getKey();
            Map<Integer, List<Double>> scores = entry.getValue();
            double totalScore = 0;
            for (Map.Entry<Integer, List<Double>> scoreItem : scores.entrySet()) {
                totalScore += scoreItem.getValue().get(0);
            }
            killMap.put(userId, totalScore);
        }
        return killMap;
    }

    protected Map<Integer, Double> getNpcLeftHp(BattleData battleData) {
        Map<Integer, Double> retMap = new HashMap<Integer, Double>();
        for (BattleArmyData armyData : battleData.snapData.armies) {
            for (BattleWarriorData warriorData : armyData.warriors) {
                for (Map.Entry<Long, Map<Integer, Double>> entry : warriorData.soldiers.entrySet()) {
                    long userId = entry.getKey();
                    if (userId == UserInfo.NPC_USER) {
                        for (Map.Entry<Integer, Double> entry2 : entry.getValue().entrySet()) {
                            int gid = entry2.getKey();
                            double leftHp = entry2.getValue();
                            retMap.put(gid, leftHp);
                        }
                    }
                }
            }
        }
        return retMap;
    }

    public void createHistory(long userId, int confIndex, int bossId, int damageHp, long palyBackId, boolean isAttackWin) {
        UserAllianceDailyBossHistory his = new UserAllianceDailyBossHistory();
        his.setUserId(userId);
        his.setBossIndex(confIndex);
        his.setBossId(bossId);
        his.setDamageHp(damageHp);
        his.setPlayBackId(palyBackId);
        his.setAttackerWin(isAttackWin);
        this.storageManager.create(his);
    }

    public List<UserAllianceDailyBossHistory> findHistoryList(long userId) {
        List<UserAllianceDailyBossHistory> list = this.storageManager.query(UserAllianceDailyBossHistory.class, userId);
        for (UserAllianceDailyBossHistory l : list) {
            if (l.isExpire()) {
                this.storageManager.delete(l);
            }
        }
        Collections.sort(list, new Comparator<UserAllianceDailyBossHistory>() {
            @Override
            public int compare(UserAllianceDailyBossHistory arg0, UserAllianceDailyBossHistory arg1) {
                return Long.compare(arg1.getId(), arg0.getId());
            }
        });
        return list;
    }
}
