package com.camelgames.doomsdayserver.supercarnival;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.CarnivalWarStatus;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserSkill;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.bean.supercarnival.SuperCarnivalWarFlagUser;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.supercarnivalwar.RPCSuperCarnivalWarHieronProtect;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSuperCarnivalWarStatus;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidUserManager;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FrequencyManager;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.service.skills.SkillService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalMatch;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWarRealm;
import com.camelgames.doomsdayserver.supercarnival.schedules.LoadSuperCarnivalDataEvent;
import com.camelgames.doomsdayserver.supercarnival.schedules.LoadSuperCarnivalOfficerEvent;
import com.camelgames.doomsdayserver.supercarnival.schedules.SuperCarnivalCreateCityEvent;
import com.camelgames.doomsdayserver.supercarnival.schedules.SuperCarnivalIndependentMatchEvent;
import com.camelgames.doomsdayserver.supercarnival.schedules.SuperCarnivalKickEnemyEvent;
import com.camelgames.doomsdayserver.supercarnival.schedules.SuperCarnivalRobScoreEvent;
import com.camelgames.doomsdayserver.supercarnival.schedules.SuperCarnivalScoreEvent;
import com.camelgames.doomsdayserver.supercarnival.schedules.SuperCarnivalSyncStatusEvent;
import com.camelgames.doomsdayserver.supercarnival.schedules.SuperCarnivalWarTickerEvent;
import com.camelgames.doomsdayserver.supercarnival.schedules.SyncCrossUserEffectEvent;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.concurrent.ConcurrentMap;

public class SuperCarnivalService {

    public static SuperCarnivalService instance = new SuperCarnivalService();

    /**
     * 加载最近一段时间内所有服务器的所有CarnivalWar
     */
    private ConcurrentMap<Long, SuperCarnivalWar> warMap = Maps.newConcurrentMap();

    public void onBootstrap() {
        loadInitData();
        SuperCarnivalOfficerManager.instance.loadOtherSvrMembers();

        ScheduleEventManager.instance.submitWithFixedDelay(new LoadSuperCarnivalDataEvent(), Time.Minute, 5 * Time.Second);
        ScheduleEventManager.instance.submitWithFixedDelay(new LoadSuperCarnivalOfficerEvent(), Time.Minute, 5 * Time.Second);
        ScheduleEventManager.instance.submitWithFixedDelay(new SuperCarnivalScoreEvent(), Time.Second, Time.Second);
        ScheduleEventManager.instance.submitWithFixedDelay(new SuperCarnivalKickEnemyEvent(), Time.Second, Time.Second);
        ScheduleEventManager.instance.submitWithFixedDelay(new SuperCarnivalSyncStatusEvent(), Time.Second * 5, 5 * Time.Second);
        ScheduleEventManager.instance.submitWithFixedDelay(new SuperCarnivalWarTickerEvent(), Time.Minute, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new SuperCarnivalIndependentMatchEvent(), Time.Minute * 5, Time.Minute * 5);
        ScheduleEventManager.instance.submitWithFixedDelay(new SuperCarnivalRobScoreEvent(), Time.Minute * 2, Time.Second * 60);
        ScheduleEventManager.instance.submitWithFixedDelay(new SuperCarnivalCreateCityEvent(), Time.Minute * 2, Time.Second * 5);
        ScheduleEventManager.instance.submitWithFixedDelay(new SyncCrossUserEffectEvent(), Time.Minute, Time.Minute);
    }

    public void loadInitData() {
        this.warMap = findAllWar(ConstantConfig.server_id);
    }

    public ConcurrentMap<Long, SuperCarnivalWar> findAllWar(int serverId) {
        List<Long> warIds = SuperCarnivalDbToolManager.instance.getReadDbTool().getJdbcTemplate()
                .queryForList("select distinct war_id from " + SuperCarnivalWarRealm.EntryTableName + " where server_id=" + serverId, Long.class);
        return SuperCarnivalDbToolManager.instance.loadSpecifyWars(warIds);
    }

    /**
     * 跨服激战战斗时间是周五,周六,周日,展示时间是下周一(让玩家主动收获伤兵)
     * 
     * 所以会优先判断本周是否有跨服激战,然后判断上周是否有跨服激战
     */
    public SuperCarnivalWar getCurrentWar() {
        for (SuperCarnivalWar war : this.getWarMap().values()) {
            if (war.isFight()) { // 特殊处理:周日24:00结束,检查战斗的event大概是5秒钟执行一次,有可能会跨周期
                return war;
            }
        }
        long now = Time.nowLong();
        SuperCarnivalWar currentWar = null;
        for (SuperCarnivalWar war : getWarMap().values()) {
            if (war.getStartTime() - 2 * Time.Day <= now && now <= war.getStartTime()) {
                if (currentWar == null || war.getStartTime() < currentWar.getStartTime()) {
                    currentWar = war;
                }
            }
        }

        if (currentWar != null) {
            return currentWar;
        }

        for (SuperCarnivalWar war : getWarMap().values()) {
            if (war.getFinishTime() <= now && now <= war.getFinishTime() + Time.Day) {
                if (currentWar == null || war.getFinishTime() > currentWar.getFinishTime()) {
                    currentWar = war;
                }
            }
        }
        return currentWar;
    }

    public ConcurrentMap<Long, SuperCarnivalWar> getWarMap() {
        return warMap;
    }

    public SuperCarnivalWar getWar(long id) {
        return warMap.get(id);
    }

    public boolean isWarInFightTime() {
        SuperCarnivalWar war = this.getCurrentWar();
        return war != null && war.isFight();
    }

    public void checkAllianceOpLimitInWarTime(long allianceId) {
        SuperCarnivalWar war = getCurrentWar();
        if (war != null && war.isFight()) {
            int joinNum = GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + UserInfo.EntryTableName + " where alliance_id=" + allianceId
                    + " and jumped_crosswar=1");
            Assertion.isTrue(joinNum == 0, RPCErrorType.ErrorLegendWarLimit, "alliance %d is join stwar , not allowed to do this op", allianceId);
        }
    }

    public void checkJoinSpecialWarLimit1(UserInfo user) {
        Assertion.isFalse(user.isJumpedCrossWar(), RPCErrorType.ErrorJoinSpecialWarLimit1, "user %d leave or join special war error", user.getId());
    }

    public void checkJoinSpecialWarLimit2(UserInfo user) {
        Assertion.isFalse(AlliBattleDataManager.instance.isJoinWar(user.getId()), RPCErrorType.ErrorJoinSpecialWarLimit2, "user %d leave or join special war error", user.getId());
        Assertion.isFalse(AllianceRaidUserManager.instance.isJoinRaid(user.getId()), RPCErrorType.ErrorJoinSpecialWarLimit2, "user %d leave or join special war error", user.getId());
    }

    public void joinWar(UserInfo user, SuperCarnivalWar war, int x, int y) {
        long nodeId = MapNode.toId(x, y);
        FrequencyManager.checkFreq("MoveCity" + nodeId, user.getId());
        MapNodeManager.getInstance().lockNode(nodeId);
        user.setJumpedServerId(ConstantConfig.server_id);
        user.setJumpedCrossWar(true);
        user.setJumpedCityNodeId(MapNode.toId(x, y));
        AccountService.instance.update(user);
        CityService.instance.createCityNode(user);

        {
            ItemInfo ticket = ItemService.instance.getItem(user.getId(), GlobalType.itemSuperCarnivalWarTicket.id(), 0);
            if (ticket != null) {
                RewardService.getInstance().pay(user, GlobalType.itemSuperCarnivalWarTicket.id(), 1);
            } else {
                ItemService.instance.costItemMoveCityAdvance(user);
            }
        }
        List<CityBuff> buffs = GameStorageManager.getInstance().query(CityBuff.class, user.getId());
        for (CityBuff buff : buffs) {
            ScheduleEventManager.instance.submit(new FinishCityBuffEvent(buff.getUserId(), buff.getGid(), buff.getExpireTime()));
            CityBuffService.instance.startFinishProtectCityOfflineEvent(buff);
        }
        List<UserSkill> skills = SkillService.instance.findByUserId(user.getId());
        for (UserSkill skill : skills) {
            SkillService.instance.loadSkillEvent(skill);
        }
        moveInOtherSvr(war.getId(), user.getId(), user.getAllianceId(), nodeId);

        CrossKingdomWarService.instance.syncJumpData(user.getId());
        //OpDailyService.instance.logEvent(user.getId(), OpDailyEventType.superCarnivalWar, 1);
    }

    private void moveInOtherSvr(long warId, long userId, long allianceId, long nodeId) {
        SuperCarnivalWarFlagUser flag = this.findUserFlag(warId, userId);
        if (flag == null) {
            flag = new SuperCarnivalWarFlagUser();
            flag.setWarId(warId);
            flag.setUserId(userId);
            flag.setAllianceId(allianceId);
            flag.setNodeId(nodeId);
            AccountService.instance.getStorageManager().create(flag);
        }
    }

    public SuperCarnivalWarFlagUser findUserFlag(long warId, long userId) {
        List<SuperCarnivalWarFlagUser> list = AccountService.instance.getStorageManager().query(SuperCarnivalWarFlagUser.class, userId);
        for (SuperCarnivalWarFlagUser l : list) {
            if (l.getWarId() == warId) {
                return l;
            }
        }
        return null;
    }

    public ViewSuperCarnivalWarStatus getStatusView() {
        long now = Time.nowLong();
        ViewSuperCarnivalWarStatus view = new ViewSuperCarnivalWarStatus();
        view.status = CarnivalWarStatus.Waitting.id();
        view.warId = 0l;
        view.timeLeft = 0;
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        if (war != null) {
            if (now < war.getStartTime()) {
                view.warId = war.getId();
                view.timeLeft = (int) ((war.getStartTime() - now) / Time.Second);
                view.status = CarnivalWarStatus.Waitting.id();
            } else if (now < war.getFinishTime()) {
                view.warId = war.getId();
                view.timeLeft = (int) ((war.getFinishTime() - now) / Time.Second);
                view.status = CarnivalWarStatus.Fight.id();
            } else if (now < war.getFinishTime() + Time.Day) {
                view.warId = war.getId();
                view.timeLeft = (int) ((war.getFinishTime() + Time.Day - now) / Time.Second);
                view.status = CarnivalWarStatus.Finish.id();
            }
        }
        return view;
    }

    public void useHieronProtect(UserInfo user) {
        if (user.isJumpedCrossWar() && user.isLocalUser()) {
            SuperCarnivalWar war = this.getCurrentWar();
            if (war == null || !war.isFight()) {
                return;
            }
            RPCSuperCarnivalWarHieronProtect.Request request = new RPCSuperCarnivalWarHieronProtect.Request();
            request.fromServerId = ConstantConfig.server_id;
            request.toServerId = user.getJumpedServerId();
            request.protectUserIds = Lists.newArrayList(user.getId());
            GSService.instance.sendCrossRequest(request);
        }
    }

    public void createMatchInfo(long weekStartTime) {
        SuperCarnivalMatch match = new SuperCarnivalMatch();
        match.setServerId(ConstantConfig.server_id);
        match.setWeekStartTime(weekStartTime);
        Ranking ranking = RankingManager.instance.get(RankInfoType.UserPower);
        List<RankUnit> units = ranking.topN(300);
        match.setTopUserPowerSum(units.stream().map(x -> x.getScore()).reduce(0L, Long::sum));
        match.setLastFightServer(-1);

        List<SuperCarnivalWar> lastWars = SuperCarnivalDbToolManager.instance.getReadDbTool().getList(
                "select * from super_carnival_war where independent=1 and start_time < ? and id in (select war_id from super_carnival_war_realm where server_id=?) order by start_time desc limit 1",
                new Object[] { Time.nowLong(), ConstantConfig.server_id }, SuperCarnivalWar.class);
        if (lastWars.size() > 0) {
            List<SuperCarnivalWarRealm> realms = SuperCarnivalDbToolManager.instance.getReadDbTool().getList(
                    "select * from super_carnival_war_realm where server_id<>? and war_id=?",
                    new Object[] { ConstantConfig.server_id, lastWars.get(0).getId() }, SuperCarnivalWarRealm.class);
            if (realms.size() > 0) {
                match.setLastFightServer(realms.get(0).getServerId());
            }
        }

        SuperCarnivalDbToolManager.instance.createMatch(match);
    }

}
