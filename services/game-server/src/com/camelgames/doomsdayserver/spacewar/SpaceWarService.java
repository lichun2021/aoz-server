package com.camelgames.doomsdayserver.spacewar;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.STWarDisplayType;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarResult;
import com.camelgames.doomsdayserver.GameEnums.SpaceWarStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.HeroActiveSkill;
import com.camelgames.doomsdayserver.bean.SpaceWarHospital;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserSkill;
import com.camelgames.doomsdayserver.bean.items.ItemInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.cross.AlliBattleDataManager;
import com.camelgames.doomsdayserver.cross.client.CrossServerProxy;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarDataManager;
import com.camelgames.doomsdayserver.crosskingdomwar.CrossKingdomWarService;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarHieronProtect;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarUpdateAlliUserData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarUpdateEnemy;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSTWarSimpleInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSTWarStatus;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSpaceAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSpaceUserInfo;
import com.camelgames.doomsdayserver.raid.manager.AllianceRaidUserManager;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.rank.Ranking;
import com.camelgames.doomsdayserver.service.skills.SkillService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServerCycleGroup;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceServerExt;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWarAllianceScore;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWarUserScore;
import com.camelgames.doomsdayserver.spacewar.schedules.LoadSpaceWarDataEvent;
import com.camelgames.doomsdayserver.spacewar.schedules.LoadSpaceWarOfficerEvent;
import com.camelgames.doomsdayserver.spacewar.schedules.RevengWarFinishEvent;
import com.camelgames.doomsdayserver.spacewar.schedules.SpaceWarCheckFlagEvent;
import com.camelgames.doomsdayserver.spacewar.schedules.SpaceWarKickEnemyEvent;
import com.camelgames.doomsdayserver.spacewar.schedules.SpaceWarUpdateEvent;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.supercarnival.centerdb.SuperCarnivalWar;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class SpaceWarService {

    public static SpaceWarService instance = new SpaceWarService();

    public void onBootstrap() {
        SpaceWarDataManager.instance.loadCycleGroup();
        SpaceWarDataManager.instance.loadServer();
        SpaceWarDataManager.instance.loadServerExt();
        SpaceWarDataManager.instance.loadWar();
        SpaceWarOpenServerManager.instance.loadWarServer();
        SpaceWarOfficerManager.instance.loadOtherSvrMembers();
        SpaceWarOfflineMessageManager.instance.onBootstrap();

        CrossKingdomWarDataManager.instance.loadServerConf();

        ScheduleEventManager.instance.submitWithFixedDelay(new LoadSpaceWarDataEvent(), Time.Minute, 5 * Time.Second);
        ScheduleEventManager.instance.submitWithFixedDelay(new SpaceWarUpdateEvent(), Time.Minute, 5 * Time.Second);
        ScheduleEventManager.instance.submitWithFixedDelay(new SpaceWarCheckFlagEvent(), Time.Minute, 5 * Time.Second);
        ScheduleEventManager.instance.submitWithFixedDelay(new LoadSpaceWarOfficerEvent(), Time.Minute, 5 * Time.Second);
        ScheduleEventManager.instance.submitWithFixedDelay(new SpaceWarKickEnemyEvent(), Time.Second, Time.Second);
    }

    public void processLogin(long userId) {
        SpaceWar war = SpaceWarService.instance.getCurrentWar();
        if (war != null && war.isFight()) {
            refreshSWHospital(war, userId);
        }
    }

    public SpaceWarHospital refreshSWHospital(SpaceWar war, long userId) {
        SpaceWarHospital hospital = getSWHospital(userId);
        long now = Time.startOfDay(Time.nowLong());
        if (hospital == null) {
            hospital = new SpaceWarHospital();
            hospital.setUserId(userId);
            hospital.setWarId(war.getId());
            hospital.setEnterTime(now);
            GameStorageManager.getInstance().create(hospital);
        } else {
            if (hospital.getWarId() != war.getId()) {
                hospital.setEnterTime(now);
                hospital.setWarId(war.getId());
                hospital.setRewarded(false);
                hospital.setDeadMap(Maps.newHashMap());
                GameStorageManager.getInstance().update(hospital);
            }
        }
        return hospital;
    }

    public void dismissSpaceWarHospitalSoldier(long userId, Map<Integer, Integer> map) {
        SpaceWarHospital hospital = getSWHospital(userId);
        Assertion.notNull(hospital, RPCErrorType.ErrorDataError, "user %d SpaceWar Hospital null", userId);
        hospital.removeSoldier(map);
        updateHospital(hospital);
        CommonResponse.getUpdate(userId).spaceWarHospital = ViewService.instance.createSpaceWarHospitalView(userId);
    }



    public SpaceWarHospital getSWHospital(long userId) {
        return GameStorageManager.getInstance().getCross(SpaceWarHospital.class, userId);
    }

    public void updateHospital(SpaceWarHospital hospital) {
        GameStorageManager.getInstance().update(hospital);
    }

    public SpaceWar getCurrentWar() {
        for (SpaceWar war : SpaceWarDataManager.instance.getWarMap().values()) {
            if (war.getStatus() == SpaceWarStatus.Fight) { // 特殊处理:周日24:00结束,检查战斗的event大概是5秒钟执行一次,有可能会跨周期
                return war;
            }
        }
        long now = Time.nowLong();
        long monday = SpaceWarTimeManager.monday(now);
        SpaceWar resultWar = null;//这个修改主要用于调试，用来处理一天有多场多时间时空的场景
        for (SpaceWar war : SpaceWarDataManager.instance.getWarMap().values()) {
            if (war.getWeekStart() == monday && (war.getStatus() == SpaceWarStatus.Waitting || war.getStatus() == SpaceWarStatus.Fight)) {
                if (resultWar == null) {
                    resultWar = war;
                }
                if (war.getStartTime() < resultWar.getStartTime()) {
                    resultWar = war;
                }
            }
        }
        return resultWar;
    }

    public SpaceWar getCurrentOrNextWar() {
        SpaceWar curWar = getCurrentWar();
        if (curWar != null) {
            return curWar;
        }
        long monday = SpaceWarTimeManager.monday(Time.nowLong());
        for (SpaceWar war : SpaceWarDataManager.instance.getWarMap().values()) {
            if (war.getWeekStart() == monday + Time.Week) {
                return war;
            }
        }
        return null;
    }

    /**
     * 获取当前或者刚刚完成的时空战斗
     * 
     * @param finishDay:
     *            完成的天数
     * @return
     */
    public SpaceWar getCurrentAndJustFinishedWar(int finishDay) {
        SpaceWar resultWar = getCurrentWar();
        if (resultWar != null) {
            return resultWar;
        }
        long minFinishTime = Time.nowLong() - Time.Day * finishDay;
        for (SpaceWar war : SpaceWarDataManager.instance.getWarMap().values()) {
            if (war.getStatus() == SpaceWarStatus.Finish && war.getFinishTime() > minFinishTime) {
                if (resultWar == null) {
                    resultWar = war;
                } else if (resultWar.getFinishTime() < war.getFinishTime()) {
                    resultWar = war;
                }
            }
        }
        return resultWar;
    }

    /**
     * 获取当前或者刚刚完成的时空战斗
     * 
     * @return
     */
    public SpaceWar getCurrentAndJustFinishedWar() {
        return getCurrentAndJustFinishedWar(1);
    }

    /**
     * aoz的临时修改，主要解决没有自动匹配的时候的时空显示问题
     * 
     * @return
     */
    public ViewSTWarStatus getSTWarStatus() {
        if (SpaceWarDataManager.instance.isCurrentSvrOpenSpaceWar()) {
            SpaceWar currentWar = this.getCurrentAndJustFinishedWar();
            if (currentWar != null) {
                ViewSTWarStatus view = new ViewSTWarStatus();
                long now = Time.nowLong();
                view.status = STWarDisplayType.Waitting.id();
                view.warId = currentWar.getId();
                if (currentWar.getStatus() == SpaceWarStatus.Waitting) {
                    view.status = STWarDisplayType.Prepare.id();
                    view.timeLeft = (int) ((currentWar.getStartTime() - now) / Time.Second);
                    view.stWarEnemySvrId = currentWar.getOtherSvr();
                    view.stWarTime = (int) (currentWar.getStartTime() / Time.Second);
                } else if (currentWar.getStatus() == SpaceWarStatus.Fight) {
                    view.status = STWarDisplayType.Fight.id();
                    view.timeLeft = (int) ((currentWar.getFinishTime() - now) / Time.Second);
                    view.stWarEnemySvrId = currentWar.getOtherSvr();
                    view.stWarTime = (int) (currentWar.getFinishTime() / Time.Second);
                } else if (currentWar.getStatus() == SpaceWarStatus.Finish) {
                    view.status = STWarDisplayType.Finish.id();
                    view.timeLeft = 0;
                    view.stWarEnemySvrId = currentWar.getOtherSvr();
                    view.stWarTime = (int) (currentWar.getFinishTime() / Time.Second);
                }
                return view;
            }
        }
        return null;
    }

    public ViewSTWarStatus getSTWarStatusOld() {
        ViewSTWarStatus view = null;
        if (SpaceWarDataManager.instance.isCurrentSvrOpenSpaceWar()) {
            view = new ViewSTWarStatus();
            long now = Time.nowLong();
            view.status = STWarDisplayType.Waitting.id();

            long loopWarTime = SpaceWarTimeManager.getCurrentLoopStartTime(now) + SpaceWarTimeManager.getLoopInterval();
            SpaceServerCycleGroup cycleGroup = SpaceWarDataManager.instance.getCycleGroup();
            if (cycleGroup != null) {
                long cycleTime = Time.startOfDay(cycleGroup.getStartTime() * Time.Second) / Time.Second * Time.Second;
                int weekIdx = 0;
                long initLoopTime = SpaceWarTimeManager.getInitLoopStartTime();
                for (long time = initLoopTime; time <= cycleTime + SpaceWarTimeManager.getLoopInterval() * 20; time += SpaceWarTimeManager.getLoopInterval()) {
                    List<Long> list = Lists.newArrayList();
                    for (int i = 0; i < GlobalConf.instance.getStWarIntervalWeek(); i++) {
                        list.add(time + Time.Week * (i));
                    }
                    if (list.contains(cycleTime)) {
                        weekIdx = list.indexOf(cycleTime);
                        break;
                    }
                }
                loopWarTime = SpaceWarTimeManager.getCurrentLoopStartTime(now) + Time.Day * (GlobalConf.instance.getStWarPrepareStartTime() - 1) + (weekIdx % 2) * Time.Week;
                if (loopWarTime < now) {
                    loopWarTime += SpaceWarTimeManager.getLoopInterval();
                }
            }
            view.timeLeft = (int) ((loopWarTime - now) / Time.Second);
            view.stWarTime = (int) ((loopWarTime) / Time.Second);

            SpaceWar revengeWar = RevengeWarService.instance.getRevengeWar();
            if (revengeWar != null) {
                view.status = STWarDisplayType.Revenge.id();
                view.timeLeft = (int) ((revengeWar.getFinishTime() + GlobalConf.instance.getStRevengeTime() * Time.Second - Time.nowLong()) / Time.Second);
                view.stWarTime = (int) ((revengeWar.getFinishTime() + GlobalConf.instance.getStRevengeTime() * Time.Second) / Time.Second);
                RevengWarFinishEvent.submitEvent(revengeWar);
            }

            SpaceWar currentWar = this.getCurrentWar();
            if (currentWar != null) {
                view.warId = currentWar.getId();
                if (currentWar.getStatus() == SpaceWarStatus.Waitting) {
                    view.status = STWarDisplayType.Prepare.id();
                    view.timeLeft = (int) ((currentWar.getStartTime() - now) / Time.Second);
                    view.stWarEnemySvrId = currentWar.getOtherSvr();
                    view.stWarTime = (int) (currentWar.getStartTime() / Time.Second);
                } else if (currentWar.getStatus() == SpaceWarStatus.Fight) {
                    view.status = STWarDisplayType.Fight.id();
                    view.timeLeft = (int) ((currentWar.getFinishTime() - now) / Time.Second);
                    view.stWarEnemySvrId = currentWar.getOtherSvr();
                    view.stWarTime = (int) (currentWar.getFinishTime() / Time.Second);
                }
            }
        }
        return view;
    }

    public void saveUserScore(SpaceWarUserScore score) {
        SpaceWarDbToolManager.instance.getDbTool().save(score);
    }

    public void updateUserScore(SpaceWarUserScore score) {
        SpaceWarDbToolManager.instance.getDbTool().update(score);
    }

    public void saveAlliScore(SpaceWarAllianceScore score) {
        SpaceWarDbToolManager.instance.getDbTool().save(score);
    }

    public void updateAlliScore(SpaceWarAllianceScore score) {
        SpaceWarDbToolManager.instance.getDbTool().update(score);
    }

    public void updateWar(SpaceWar war) {
        SpaceWarDbToolManager.instance.getDbTool().update(war);
    }

    public void updateServerExt(SpaceServerExt ext) {
        SpaceWarDbToolManager.instance.getDbTool().update(ext);
    }

    public ViewSTWarSimpleInfo createViewSTWarSimpleInfo(SpaceWar war, int serverId) {
        ViewSTWarSimpleInfo view = new ViewSTWarSimpleInfo();
        view.serverId = serverId;
        view.serverFlag = SpaceWarDataManager.instance.getKingdomFlag(serverId);
        view.kingdomName = "#" + serverId;
        view.score = war.getAttackServerId() == serverId ? war.getAttackScore() : war.getDefendScore();
        return view;
    }

    public void joinWar(UserInfo user, SpaceWar war, int x, int y) {
        long nodeId = MapNode.toId(x, y);
        MapNodeManager.getInstance().lockNode(nodeId);
        user.setJumpedServerId(ConstantConfig.server_id);
        user.setJumpedCrossWar(true);
        user.setJumpedCityNodeId(MapNode.toId(x, y));
        AccountService.instance.update(user);
        CityService.instance.createCityNode(user);

        {
            ItemInfo ticket = ItemService.instance.getItem(user.getId(), GlobalType.itemSpaceWarTicket.id(), 0);
            if (ticket != null) {
                RewardService.getInstance().pay(user, GlobalType.itemSpaceWarTicket.id(), 1);
                LoggerService.debug("join space war, cost ticket!user={}, war={}", user.getId(), war.getId());
            } else {
                ItemService.instance.costItemMoveCityAdvance(user);
                LoggerService.debug("join space war, cost move city item!user={}, war={}", user.getId(), war.getId());
            }
        }
        List<CityBuff> buffs = GameStorageManager.getInstance().query(CityBuff.class, user.getId());
        for (CityBuff buff : buffs) {
            if (!buff.isPermanentSkin()) {
                ScheduleEventManager.instance.submit(new FinishCityBuffEvent(buff.getUserId(), buff.getGid(), buff.getExpireTime()));
                CityBuffService.instance.startFinishProtectCityOfflineEvent(buff);
            }
        }
        List<UserSkill> skills = SkillService.instance.findByUserId(user.getId());
        for (UserSkill skill : skills) {
            SkillService.instance.loadSkillEvent(skill);
        }
        
        List<HeroActiveSkill> heroSkills = HeroService.instance.getUserHeroActiveSkills(user.getId());
        for (HeroActiveSkill skill : heroSkills) {
            HeroService.instance.loadSkillEvent(skill);
        }
        SpaceWarFlagService.instance.moveInOtherSvr(war.getId(), user.getId(), user.getAllianceId(), nodeId);
        CrossKingdomWarService.instance.syncJumpData(user.getId());
        //OpDailyService.instance.logEvent(user.getId(), OpDailyEventType.spaceWar, 1);
    }

    public boolean isJoinSpaceWar(long userId) {
        if (isWarInFightTime()) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            return user.isJumpedCrossWar();
        }
        return false;
    }

    public boolean getCityNodeShieldInOldSvr(long userId) {
        if (isJoinSpaceWar(userId)) {
            WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
            return ConstantConfig.server_id == user.getFromServerId();
        }
        return false;
    }

    public boolean isWarInFightTime() {
        SpaceWar war = this.getCurrentWar();
        return war != null && war.isFight();
    }

    public void checkAllianceOpLimitInWarTime(long allianceId) {
        SpaceWar war = getCurrentWar();
        if (war != null && war.isFight()) {
            int joinNum = GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForInt("select count(1) from " + UserInfo.EntryTableName + " where alliance_id=" + allianceId
                    + " and jumped_crosswar=1");
            Assertion.isTrue(joinNum == 0, RPCErrorType.ErrorSTWarAllianceLimit, "alliance %d is join stwar , not allowed to do this op", allianceId);
        }
    }

    public void checkJoinSpecialWarLimit2(UserInfo user) {
        Assertion.isFalse(AlliBattleDataManager.instance.isJoinWar(user.getId()), RPCErrorType.ErrorJoinSpecialWarLimit2, "user %d leave or join special war error", user.getId());
        Assertion.isFalse(AllianceRaidUserManager.instance.isJoinRaid(user.getId()), RPCErrorType.ErrorJoinSpecialWarLimit2, "user %d leave or join special war error", user.getId());
    }

    public void checkJoinSpecialWarLimit1(UserInfo user) {
        Assertion.isFalse(user.isJumpedCrossWar(), RPCErrorType.ErrorJoinSpecialWarLimit1, "user %d leave or join special war error", user.getId());
    }

    public long getShowSTWarPackTime() {
        if (SpaceWarDataManager.instance.isCurrentSvrOpenSpaceWar()) {
            SpaceWar currentWar = this.getCurrentWar();
            return currentWar == null ? 0 : SpaceWarTimeManager.getMatchStartTime(Time.nowLong());
        }
        return 0;
    }

    public void updateSpaceAlliUserData(UserInfo user) {
        SpaceWar war = SpaceWarService.instance.getCurrentWar();
        if (user.isLocalUser() && war != null && war.isFight()
                && CityService.instance.getCityLevel(user.getId()) >= GlobalConf.instance.getStWarMinRewradCityLevelLimit()) {
            final long allianceId = user.getAllianceId();
            final long userId = user.getId();
            ScheduleEventManager.instance.submit(new ScheduleEvent() {

                @Override
                public void exec() {
                    ViewSpaceAlliInfo viewAlli = createViewSpaceAlliInfo(allianceId);
                    ViewSpaceUserInfo viewUser = createViewSpaceUserInfo(userId);

                    RPCSTWarUpdateAlliUserData.Request req = new RPCSTWarUpdateAlliUserData.Request();
                    req.viewAlli = viewAlli;
                    req.viewUser = viewUser;
                    routeToRaceSvr(userId, req, "space_war_server");
                }

                @Override
                public String getId() {
                    return "UpdateSpaceAllianceUserDataEvent_" + userId + "_" + allianceId;
                }
            });
        }
    }

    public void routeToRaceSvr(long userId, CrossRequestMessage request, String serverName) {
        int sid = request.commonRequest.sid;
        request.toServerId = CrossKingdomWarDataManager.instance.getMinRaceServerId();
        request.userId = userId;
        request.fromServerId = ConstantConfig.server_id;

        boolean active = CrossServerProxy.instance.isActive(request.toServerId);
        boolean success = CrossServerProxy.instance.sendMessage(request);
        if (!success) {
            LoggerService.debug("routeMsg error {} server:{},userId:{},sid:{},request:{} inactive:{}", serverName, request.toServerId, userId, sid, request,
                    active);
        }
    }

    public ViewSpaceAlliInfo createViewSpaceAlliInfo(long allianceId) {
        ViewSpaceAlliInfo view = null;
        if (allianceId != AllianceInfo.NO_ALLIANCE) {
            AllianceInfo allianceInfo = AllianceService.instance.getAllianceInfo(allianceId);
            if (allianceInfo != null) {
                WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(allianceId);

                view = new ViewSpaceAlliInfo();
                view.id = allianceInfo.getId();
                view.name = allianceInfo.getName();
                view.shortName = allianceInfo.getShortName();
                view.language = allianceInfo.getLanguage().id();
                view.flag = allianceInfo.getFlag();
                view.customFlag = allianceInfo.getCustomFlag();
                view.customFlagEffect = allianceInfo.getCustomFlagEffect();
                view.power = worldAlliance.getPower();
                view.serverId = allianceInfo.getFromServerId();
                view.memberCount = AllianceService.instance.getAllianceMembers(allianceId).size();
                view.dismiss = false;
                view.powerRank = RankingManager.instance.get(RankInfoType.AlliancePower).findById(allianceInfo.getId()).getIndex();
                AllianceMember chief = AllianceService.instance.getAllianceChief(allianceId);
                view.chiefId = chief != null ? chief.getUserId() : 0;
                AllianceBuildingInfo build = AllianceBuildingService.instance.getAllianceBuilding(allianceId, GlobalType.mapAllianceCity);
                view.demolish = build != null && !build.isDemolished() ? false : true;
            }
        }
        return view;
    }

    public ViewSpaceUserInfo createViewSpaceUserInfo(long userId) {
        ViewSpaceUserInfo view = null;
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        if (wu != null) {
            view = new ViewSpaceUserInfo();
            view.id = wu.getId();
            view.name = wu.getName();
            view.language = wu.getLanguage().id();
            view.allianceId = wu.getAllianceId();
            view.systemIcon = wu.getSystemIcon();
            view.customIcon = wu.getCustomIcon();
            view.serverId = wu.getFromServerId();
            view.kingdomMemberGid = KingdomService.instance.getKingdomMemberGid(userId);
            view.power = wu.getPower();
            view.iconBox = wu.getIconBox();
        }
        return view;
    }

    public void updateEnemy(SpaceWar war) {
        if (war.getRevengeWar() == 0) {
            final long warId = war.getId();
            final int winServerId = war.getResult() == SpaceWarResult.AtkWin ? war.getAttackServerId() : war.getDefendServerId();
            final int loseServerId = war.getResult() == SpaceWarResult.AtkWin ? war.getDefendServerId() : war.getAttackServerId();

            ScheduleEventManager.instance.submit(new ScheduleEvent() {

                @Override
                public void exec() {
                    RPCSTWarUpdateEnemy.Request req = new RPCSTWarUpdateEnemy.Request();
                    req.toServerId = CrossKingdomWarDataManager.instance.getMinRaceServerId();
                    req.fromServerId = ConstantConfig.server_id;
                    req.winServerId = winServerId;
                    req.loseServerId = loseServerId;
                    routeToRaceSvr(0, req, "space_war_server");
                }

                @Override
                public String getId() {
                    return "UpdateRevengeEnemyData" + warId;
                }
            });
        }
    }

    public long getTop100UserPower() {
        Ranking ranking = RankingManager.instance.get(RankInfoType.UserPower);

        List<RankUnit> units = ranking.topN(100);
        long total = 0;
        for (RankUnit u : units) {
            total += u.getScore();
        }
        return total;
    }

    public boolean inSpaceWarFightTime() {
        for (SpaceWar war : SpaceWarDataManager.instance.getWarMap().values()) {
            if (war.getStartTime() <= Time.nowLong() && Time.nowLong() < war.getFinishTime()) {
                return true;
            }
        }
        return false;
    }

    public void useHieronProtect(UserInfo user) {
        if (user.isJumpedCrossWar() && user.isLocalUser()) {
            RPCSTWarHieronProtect.Request request = new RPCSTWarHieronProtect.Request();
            request.fromServerId = ConstantConfig.server_id;
            request.toServerId = user.getJumpedServerId();
            request.protectUserIds = Lists.newArrayList(user.getId());
            GSService.instance.sendCrossRequest(request);
        }
    }

    public Set<Integer> getValidServerIds(long now) {
        Set<Integer> validServerIds = new HashSet<Integer>();
        for (SpaceWar war : SpaceWarDataManager.instance.getWarMap().values()) {
            if (war.getStatus() == SpaceWarStatus.Fight && now >= war.getStartTime() && now < war.getFinishTime()) {
                validServerIds.add(war.getOtherSvr());
            }
        }
        SuperCarnivalWar war = SuperCarnivalService.instance.getCurrentWar();
        if (war != null && war.isFight()) {
            for (int serverId : war.getRealmMap().keySet()) {
                if (serverId != ConstantConfig.server_id) {
                    validServerIds.add(serverId);
                }
            }
        }
        return validServerIds;
    }
}
