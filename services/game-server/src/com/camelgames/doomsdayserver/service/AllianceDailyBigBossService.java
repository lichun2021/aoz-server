package com.camelgames.doomsdayserver.service;

import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums;
import com.camelgames.doomsdayserver.bean.AllianceDailyBigBossAlli;
import com.camelgames.doomsdayserver.bean.AllianceDailyBigBossTime;
import com.camelgames.doomsdayserver.bean.AllianceDailyBigBossUser;
import com.camelgames.doomsdayserver.bean.AllianceDailyBossProgress;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserAllianceDailyBoss;
import com.camelgames.doomsdayserver.bean.UserAllianceDailyBossHistory;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.AllianceDailyBigBossConstantConf;
import com.camelgames.doomsdayserver.configs.AllianceDailyBigBossDamageConf;
import com.camelgames.doomsdayserver.configs.AllianceDailyBossIndexConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCFightAllianceDailyBoss;
import com.camelgames.doomsdayserver.schedule.CheckAllianceDailyBigBossTimeEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.battle.BattleResultService;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.battle.NpcBattleResult;
import com.camelgames.doomsdayserver.service.battle.TroopFormation;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

/**
 * AllianceDailyBigBossTime 创建规则:单独开启event每秒钟检查一次,创建本轮和下轮数据
 * <p>
 * AllianceDailyBigBossAlli, 联盟是否进入bigboss以AllianceDailyBigBossAlli为准
 * 首次创建规则:如果下轮有AllianceDailyBigBossTime,首次击杀最高级(25级)boss时创建
 * 再次创建规则:玩家打开板子时创建(锁盟主点)
 */
public class AllianceDailyBigBossService {

    /**
     * 注意BOSS_TIME一定是小于功能上线的时间NOW,这样getCurBossTime就不会小于0
     * <p>
     * 比如说:2020-11-10号更新,BOSS_TIME=2020-11-09
     */
    public static final long BOSS_TIME = Time.getYYYYMMDDTime("2020-11-16");

    public long getCurBossTime() {
        AllianceDailyBigBossConstantConf conf = ConfigManager.getInstance().getAllianceDailyBigBossConstantConf();
        return BOSS_TIME + (Time.nowLong() - BOSS_TIME) / conf.getLoopCD() * conf.getLoopCD();
    }

    public static AllianceDailyBigBossService instance = new AllianceDailyBigBossService();

    public GameStorageManager getStorageManager() {
        return AccountService.instance.getStorageManager();
    }

    /************************************************************************************************************************
     * AllianceDailyBigBossTime
     ************************************************************************************************************************/
    public void createBossTime(AllianceDailyBigBossTime b) {
        this.getStorageManager().create(b);
    }

    public void updateBossTime(AllianceDailyBigBossTime b) {
        this.getStorageManager().update(b);
    }

    public List<AllianceDailyBigBossTime> findBossTimeList() {
        List<AllianceDailyBigBossTime> list = this.getStorageManager().query(AllianceDailyBigBossTime.class, AllianceDailyBigBossTime.DefaultOwnerId);
        Collections.sort(list, new Comparator<AllianceDailyBigBossTime>() {
            @Override
            public int compare(AllianceDailyBigBossTime o1, AllianceDailyBigBossTime o2) {
                return Long.compare(o1.getStartTime(), o2.getStartTime());
            }
        });
        return list;
    }

    public AllianceDailyBigBossTime findBossTime(long startTime) {
        List<AllianceDailyBigBossTime> list = this.findBossTimeList();
        for (AllianceDailyBigBossTime l : list) {
            if (l.getStartTime() == startTime) {
                return l;
            }
        }
        return null;
    }

    /************************************************************************************************************************
     * AllianceDailyBigBossAlli
     ************************************************************************************************************************/
    public void createBossAlli(AllianceDailyBigBossAlli b) {
        this.getStorageManager().create(b);
    }

    public void updateBossAlli(AllianceDailyBigBossAlli b) {
        this.getStorageManager().update(b);
    }

    private List<AllianceDailyBigBossAlli> findBossAlliList(long allianceId) {
        List<AllianceDailyBigBossAlli> list = this.getStorageManager().query(AllianceDailyBigBossAlli.class, allianceId);
        Collections.sort(list, new Comparator<AllianceDailyBigBossAlli>() {
            @Override
            public int compare(AllianceDailyBigBossAlli o1, AllianceDailyBigBossAlli o2) {
                return Long.compare(o1.getStartTime(), o2.getStartTime());
            }
        });
        return list;
    }

    public AllianceDailyBigBossAlli findBossAlli(long allianceId, long startTime) {
        List<AllianceDailyBigBossAlli> list = this.findBossAlliList(allianceId);
        for (AllianceDailyBigBossAlli l : list) {
            if (l.getStartTime() == startTime) {
                return l;
            }
        }
        return null;
    }

    public boolean isOpenBigBoss(long allianceId) {
        return this.findBossAlliList(allianceId).size() > 0;
    }

    /**
     * 根据联盟查找出来最近的一场正在打的,或者还没打的数据
     */
    public AllianceDailyBigBossAlli findNearestBossAlli(long allianceId) {
        List<AllianceDailyBigBossAlli> list = this.findBossAlliList(allianceId);
        for (AllianceDailyBigBossAlli l : list) {
            if (l.isWait() || l.isFight()) {
                return l;
            }
        }
        return null;
    }

    /************************************************************************************************************************
     * AllianceDailyBigBossUser
     ************************************************************************************************************************/
    public void createBossUser(AllianceDailyBigBossUser b) {
        this.getStorageManager().create(b);
    }

    public void updateBossUser(AllianceDailyBigBossUser b) {
        this.getStorageManager().update(b);
    }

    public List<AllianceDailyBigBossUser> findBossUserList(long userId) {
        return this.getStorageManager().query(AllianceDailyBigBossUser.class, userId);
    }

    public AllianceDailyBigBossUser findBossUser(long userId, long allianceId, long startTime) {
        List<AllianceDailyBigBossUser> list = findBossUserList(userId);
        for (AllianceDailyBigBossUser l : list) {
            if (l.getAllianceId() == allianceId && l.getStartTime() == startTime) {
                return l;
            }
        }
        return null;
    }

    public List<Map> findBossUserList(long allianceId, long startTime) {
        return this.getStorageManager().getDbTool().getList("select user_id, damage from " + AllianceDailyBigBossUser.EntryTableName + " where alliance_id=" + allianceId + " and start_time="
                + startTime + " order by damage desc, user_id asc", new Object[]{});
    }

    public void onBootstrap() {
        ScheduleEventManager.instance.submitWithFixedDelay(new CheckAllianceDailyBigBossTimeEvent(), Time.Second, Time.Second);
    }

    public int getMaxIndex() {
        List<AllianceDailyBossIndexConf> waveConfs = ConfigManager.getInstance().getAllianceDailyBossConfs();
        List<Integer> waveIdxs = Lists.newArrayList();
        for (AllianceDailyBossIndexConf conf : waveConfs) {
            waveIdxs.add(conf.getIndex());
        }
        return GameUtility.max(waveIdxs);
    }

    /************************************************************************************************************************
     * 只有在击杀25级boss后调用,联盟进入等待开启26级boss的CD
     ************************************************************************************************************************/
    public void tryInitBigBossAlli(int killBossIndex, long allianceId) {
        if (killBossIndex != getMaxIndex()) {
            return;
        }
        long bossTime = getCurBossTime();
        // 周六,周日杀死boss后,下周一开启26级
        int dayOfWeek = Time.calendar(Time.nowLong()).get(Calendar.DAY_OF_WEEK);

        if (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY) {
            bossTime += ConfigManager.getInstance().getAllianceDailyBigBossConstantConf().getLoopCD();
        }
        AllianceDailyBigBossTime firstTime = this.findBossTime(bossTime);
        if (firstTime == null) {
            return;
        }
        AllianceDailyBigBossAlli firstAlli = this.findBossAlli(allianceId, firstTime.getStartTime());
        if (firstAlli != null) {
            return;
        }
        firstAlli = new AllianceDailyBigBossAlli();
        firstAlli.setAllianceId(allianceId);
        firstAlli.setStartTime(firstTime.getStartTime());
        firstAlli.setEndTime(firstTime.getEndTime());
        this.createBossAlli(firstAlli);
    }

    /************************************************************************************************************************
     * 联盟进入开启26级boss后刷新CD
     ************************************************************************************************************************/
    public void tryRefreshBigBossAlli(long allianceId) {
        List<AllianceDailyBigBossAlli> list = this.findBossAlliList(allianceId);
        if (list.isEmpty()) {
            return;
        }
        AllianceDailyBigBossAlli firstAlli = list.get(0);
        if (Time.nowLong() <= firstAlli.getStartTime()) {
            return;
        }
        long curBossST = getCurBossTime();
        AllianceDailyBigBossTime bossTime = this.findBossTime(curBossST);
        AllianceDailyBigBossAlli bossAlli = this.findBossAlli(allianceId, bossTime.getStartTime());
        if (bossAlli != null) {
            return;
        }
        bossAlli = new AllianceDailyBigBossAlli();
        bossAlli.setAllianceId(allianceId);
        bossAlli.setStartTime(bossTime.getStartTime());
        bossAlli.setEndTime(bossTime.getEndTime());
        this.createBossAlli(bossAlli);
    }

    public void fight(UserInfo user, Map<Integer, Integer> soldiers, Long fighterId, RPCFightAllianceDailyBoss.Response response) {
        long curBossST = getCurBossTime();
        AllianceDailyBigBossTime bossTime = this.findBossTime(curBossST);
        AllianceDailyBigBossAlli bossAlli = this.findBossAlli(user.getAllianceId(), bossTime.getStartTime());

        AllianceDailyBigBossConstantConf bossConf = ConfigManager.getInstance().getAllianceDailyBigBossConstantConf();


        BattleData battleData = createBattle(user, soldiers, fighterId);
        RPCBattleFight.Response fightResponse = BattleService.instance.fight(battleData, 0);
        BattleData finalBattleData = fightResponse.finalBattleData;

        boolean isAttackWin = finalBattleData.attackerWin;
        double leftHpPercent = isAttackWin ? 0 : finalBattleData.leftBossHpRate;
        response.battle = battleData;
        UserAllianceDailyBoss userDailyBoss = AllianceDailyBossService.instance.getUserAllianceDailyBoss(user.getId());
        AllianceDailyBossService.instance.addBattleLog(user.getId(), user.getAllianceId(), 26, isAttackWin, 1, leftHpPercent);
        if (!isAttackWin && leftHpPercent <= 0) {
            LoggerService.error("AllianceDailyBoss fight error! user=" + user.getId() + ", allianceid=" + user.getAllianceId(), new RuntimeException());
        }

        NpcBattleResult npcBattleResult = AllianceDailyBossService.instance.processActivityNpcResult(finalBattleData,
                ConfigManager.getInstance().getAllianceDailyBigBossConstantConf().getBossId());

        double bossLeftHp = leftHpPercent;
        double totalHp = npcBattleResult.wrriorConf.getHp();
        response.battle = battleData;
        userDailyBoss.setFightCount(userDailyBoss.getFightCount() + 1);
        userDailyBoss.setAllianceId(user.getAllianceId());
        AllianceDailyBossService.instance.updateUserAllianceDailyBoss(userDailyBoss);

        BattleReport battleReport = BattleResultService.instance.createBattleReport(0, Time.nowInt(), Time.nowInt() + 10, battleData);

        int damageHp = (int) (totalHp - totalHp * bossLeftHp);
        AllianceDailyBigBossDamageConf conf = ConfigManager.getInstance().getAllianceDailyBigBossDamageConf();
        List<Reward> damageFixAndBaseRewards = conf.getDamageFixAndBaseRewards(damageHp);
        List<Reward> damageRandomRewards = conf.getDamageRandomRewards(damageHp);
        List<Reward> personRewards = RewardUtil.combine(damageFixAndBaseRewards, damageRandomRewards);
        response.rewards = personRewards;
        response.randomRewardDamage = conf.getRandomRewardDamage();
        response.randomRewards = damageRandomRewards;
        RewardService.getInstance().giveRewards(user, personRewards);
        response.rewards = personRewards;
        RewardService.getInstance().giveRewards(user, personRewards);

        AllianceDailyBigBossUser bossUser = this.findBossUser(user.getId(), user.getAllianceId(), bossAlli.getStartTime());
        if (bossUser == null) {
            bossUser = new AllianceDailyBigBossUser();
            bossUser.setUserId(user.getId());
            bossUser.setAllianceId(user.getAllianceId());
            bossUser.setStartTime(bossAlli.getStartTime());
            this.createBossUser(bossUser);
        }
        bossUser.setDamage(bossUser.getDamage() + damageHp);
        this.updateBossUser(bossUser);

        UserDailyTaskService.instance.record(user, ServerEnums.DailyTaskType.AllianceDailyBoss, 1);
        OperateLogService.instance.logBattle(user.getId(), GameEnums.OperateBattleType.AttackAllianceDailyBoss);

        AllianceDailyBossService.instance.createHistory(user.getId(), this.getMaxIndex() + 1, bossConf.getBossId(), damageHp, battleReport.getId(), false);
    }

    private BattleData createBattle(UserInfo user, Map<Integer, Integer> soldiers, Long fighterId) {
        BattleData battleData = new BattleData();
        battleData.attacker = user.getId();
        battleData.defender = UserInfo.NPC_USER;
        battleData.marchingTroops.add(AllianceDailyBossService.instance.createUserTroop(user, soldiers, fighterId));

        BattleTroopData npcBattleTroop = createNpcTroop();
        battleData.marchingTroops.add(npcBattleTroop);
        battleData.users.put(npcBattleTroop.userView.id, npcBattleTroop.userView);
        battleData.users.put(user.getId(), ViewService.instance.createBattleUserView(user.getId(), GameEnums.CityBattleRole.attacker,
                false, fighterId));
        battleData.id = user.getId();
        battleData.createRandomSeed();
        return battleData;
    }

    private BattleTroopData createNpcTroop() {
        AllianceDailyBigBossConstantConf conf = ConfigManager.getInstance().getAllianceDailyBigBossConstantConf();
        Map<Integer, Double> soldiers = new HashMap<Integer, Double>();
        soldiers.put(conf.getBossId(), 1.0d);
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
        troopData.userView.power = conf.getBossPower();
        troopData.userView.x = 0;
        troopData.userView.y = 0;
        troopData.userView.armySourceId = UserInfo.NPC_USER;
        formation.buildData(troopData, GameEnums.BattleFieldPosition.top);
        troopData.userView.battleTechs = conf.getBossBuff();
        return troopData;
    }

    /**********************************************************************************************************************************************************
     * 以下为测试方法
     **********************************************************************************************************************************************************/
    public int testRestAllianceBoss(long uid, long allianceId) {
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(allianceId);
        if (alliance == null) {
            return -1;
        }

        AllianceDailyBossProgress progress = AllianceDailyBossService.instance.getAllianceDailyBossProgress(alliance.getId());
        if (progress == null) {
            return -2;
        }

        progress.setHpPercent(0.00000001D);
        progress.setCurrentIndex(25);

        UserAllianceDailyBoss userDailyBoss = AllianceDailyBossService.instance.getUserAllianceDailyBoss(uid);
        userDailyBoss.setFightCount(0);

        AllianceDailyBossService.instance.update(userDailyBoss);

        AllianceDailyBossService.instance.update(progress);

        List<AllianceDailyBigBossAlli> bigBossList = this.findBossAlliList(allianceId);
        if (bigBossList != null) {
            this.getStorageManager().getDbTool().executeUpdate("delete from " + AllianceDailyBigBossAlli.EntryTableName + " where alliance_id = ?",
                    new Object[]{alliance.getId()});
            this.getStorageManager().getDbTool().executeUpdate("delete from " + AllianceDailyBigBossUser.EntryTableName + " where alliance_id = ?",
                    new Object[]{alliance.getId()});
        }


        return 1;
    }

    public int testResetBigBossFightTimeAndUserHistoryData() {

        this.getStorageManager().getDbTool().executeUpdate("delete from " + AllianceDailyBigBossTime.EntryTableName, new Object[]{});
        this.getStorageManager().getDbTool().executeUpdate("delete from " + AllianceDailyBigBossUser.EntryTableName, new Object[]{});
        this.getStorageManager().getDbTool().executeUpdate("delete from " + UserAllianceDailyBossHistory.EntryTableName, new Object[]{});
        return 1;
    }

    public int testSetAllianceServerSendRewardTime(int seconds) {
        AllianceDailyBigBossTime firstTime = this.findBossTime(getCurBossTime());
        if (firstTime != null) {
            firstTime.setEndTime(System.currentTimeMillis() + Time.Second * seconds - Time.Minute * 3);
            this.getStorageManager().update(firstTime);
        }
        return 1;
    }

}