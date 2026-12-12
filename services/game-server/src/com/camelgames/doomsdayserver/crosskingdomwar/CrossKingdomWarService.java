package com.camelgames.doomsdayserver.crosskingdomwar;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.AllianceRelationType;
import com.camelgames.doomsdayserver.GameEnums.CrossKingdomWarDisplayType;
import com.camelgames.doomsdayserver.GameEnums.CrossKingdomWarResult;
import com.camelgames.doomsdayserver.GameEnums.KingdomWarStatus;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceRelation;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.HeroActiveSkill;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserSkill;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.CrossKingdomWarXpConf;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServer;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomServerExt;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.crosskingdomwar.schedule.ClearBlackLandEvent;
import com.camelgames.doomsdayserver.crosskingdomwar.schedule.CrossKingdomWarChatChannelEvent;
import com.camelgames.doomsdayserver.crosskingdomwar.schedule.CrossKingdomWarUpdateEvent;
import com.camelgames.doomsdayserver.crosskingdomwar.schedule.UpdateCrossKingdomAllianceUserEvent;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSyncMapData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossKingdomWarStatus;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMapNode;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AlliBattleService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.service.skills.SkillService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldMessageManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class CrossKingdomWarService {

    public static CrossKingdomWarService instance = new CrossKingdomWarService();

    /**
     * 周五凌晨确定本周是否打跨服王战
     */
    public CrossKingdomWar getCurrentWar() {
        long now = Time.nowLong();
        long friday = CrossKingdomWarTimeManager.friday(now);
        long monday = CrossKingdomWarTimeManager.monday(now);
        if (ConstantConfig.openCrossKingdomWarDebug || friday <= now) {
            for (CrossKingdomWar war : CrossKingdomWarDataManager.instance.getWarMap().values()) {
                if (war.getWeekStart() == monday) {
                    return war;
                }
            }
        }
        return null;
    }

    public boolean hasCrossWar() {
        return getCurrentWar() != null;
    }

    public void joinWar(UserInfo user, CrossKingdomWar war, int x, int y) {
        long nodeId = MapNode.toId(x, y);
        MapNodeManager.getInstance().lockNode(nodeId);
        user.setJumpedServerId(war.getDefendServerId());
        user.setJumpedCrossWar(true);
        user.setJumpedCityNodeId(MapNode.toId(x, y));
        AccountService.instance.update(user);
        CityService.instance.createCityNode(user);

        ItemService.instance.costItemMoveCityAdvance(user);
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
        CrossKingdomWarFlagService.instance.moveInBlackland(war.getId(), user.getId(), user.getAllianceId());
        syncJumpData(user.getId());
    }

    public void onBootstrap() {
        CrossKingdomWarOpenServerManager.instance.loadWarServer();
        CrossKingdomWarDataManager.instance.loadServer();
        CrossKingdomWarDataManager.instance.loadServerConf();
        CrossKingdomWarDataManager.instance.loadWar();
        CrossKingdomWarDataManager.instance.clearAllianceMap();

        ScheduleEventManager.instance.submitWithFixedDelay(new UpdateCrossKingdomAllianceUserEvent(), Time.Minute * 5, Time.Minute * 5);
        //        ScheduleEventManager.instance.submitWithFixedDelay(new LoadCrossKingdomWarDataEvent(), Time.Minute, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new ClearBlackLandEvent(), Time.Minute, Time.Minute);
        ScheduleEventManager.instance.submitWithFixedDelay(new CrossKingdomWarUpdateEvent(), 0, 5 * Time.Second);
        ScheduleEventManager.instance.submitWithFixedDelay(new CrossKingdomWarChatChannelEvent(), Time.Minute, 5 * Time.Second);
    }

    public int getXp() {
        long power = 0;
        List<RankUnit> topN = RankingManager.instance.get(RankInfoType.AlliancePower).topN(GlobalConf.instance.getKingdomCrossWarAlliNum());
        for (RankUnit ru : topN) {
            WorldAlliance worldAlliance = WorldAllianceManager.getInstance().getAllianceRead(ru.getId());
            if (worldAlliance != null) {
                power += worldAlliance.getPower();
            }
        }

        for (CrossKingdomWarXpConf conf : ConfigManager.getInstance().getCrossKingdomWarXpConfMap().values()) {
            if (conf.getMin() <= power && power <= conf.getMax()) {
                return conf.getXp();
            }
        }
        return 0;
    }

    /**
     * 获取上一届本服的国王
     */
    public KingdomInfo getLastKingdomInfo(int serverId) {
        List<KingdomInfo> kingdoms = GameStorageManager.getInstance().getDbToolByServerId(serverId).queryList("select * from " + KingdomInfo.EntryTableName
                + " where (cross_war=0 and alliance_id>0) or (cross_war=1 and alliance_id>0 and cross_war_result=? and cross_war_attack_server_id=?) or (cross_war=1 and alliance_id>0 and cross_war_result=?)  order by id desc limit 1",
                KingdomInfo.class, new Object[] { CrossKingdomWarResult.AtkWin.id(), serverId, CrossKingdomWarResult.DefWin.id() });
        return kingdoms.size() == 0 ? null : kingdoms.get(0);
    }

    public List<Long> getKingFamilys(int serverId) {
        List<Long> ret = Lists.newArrayList();
        KingdomInfo last = this.getLastKingdomInfo(serverId);
        if (last != null) {
            ret.add(last.getAllianceId());
            if (last.getAllianceId() != AllianceInfo.NO_ALLIANCE) {
                List<Long> list = GameStorageManager.getInstance().getDbToolByServerId(serverId).getJdbcTemplate().queryForList("select target_alliance_id from " + AllianceRelation.EntryTableName
                        + " where alliance_id=" + last.getAllianceId() + " and relation=" + AllianceRelationType.family.id(), Long.class);
                for (long aid : list) {
                    if (ret.contains(aid))
                        continue;
                    ret.add(aid);
                }
            }
        }
        return ret;
    }

    public CrossKingdomWarDisplayType getCurrentCrossKingdomWarDisplayType() {
        CrossKingdomServer svr = CrossKingdomWarDataManager.instance.findServer(ConstantConfig.server_id);
        CrossKingdomServerExt svrExt = CrossKingdomWarDataManager.instance.findServerExt(ConstantConfig.server_id);
        if (svr == null || svrExt == null || !svrExt.isOpenCrossWar())
            return null;
        CrossKingdomWar currentWar = this.getCurrentWar();
        if (currentWar != null) {
            if (currentWar.inFightStage()) {
                return CrossKingdomWarDisplayType.fight;
            } else if (currentWar.inPreviewStage()) {
                return CrossKingdomWarDisplayType.prepare;
            }
        }
        long now = Time.nowLong();
        // 宣战周期内的第三周, 永远返回normal状态
        if (CrossKingdomWarTimeManager.loopIndex(now) == 3) {
            return CrossKingdomWarDisplayType.truce;
        } else {
            long friday = CrossKingdomWarTimeManager.friday(now);
            if (now <= friday) {
                return CrossKingdomWarDisplayType.declare;
            } else {
                return CrossKingdomWarDisplayType.normal;
            }
        }
    }

    /**
     * 宣战时段：周一0:00---周四24:00
     * 
     * 战斗准备：战斗开始前8小时----战斗开始（前提：本周有远征战斗）
     * 
     * 战斗中：周六预设时间点持续5小时（前提：本周有远征战斗）
     * 
     * 战斗结果展示：战斗结束后持续1小时（前提：本周有远征战斗）
     * 
     * 常规状态：剩余时间段
     */
    public ViewCrossKingdomWarStatus getCrossKingdomWarStatus() {
        CrossKingdomServer svr = CrossKingdomWarDataManager.instance.findServer(ConstantConfig.server_id);
        CrossKingdomServerExt svrExt = CrossKingdomWarDataManager.instance.findServerExt(ConstantConfig.server_id);
        if (svr == null || svrExt == null || !svrExt.isOpenCrossWar())
            return null;
        long now = Time.nowLong();

        long endTime = 0;
        long curMonday = CrossKingdomWarTimeManager.monday(now);
        long friday = CrossKingdomWarTimeManager.friday(now);

        CrossKingdomWar currentWar = this.getCurrentWar();
        CrossKingdomWarDisplayType vt = this.getCurrentCrossKingdomWarDisplayType();
        switch (vt) {
        case declare:
            endTime = friday;
            break;
        case fight:
            endTime = currentWar.getFinishTime();
            break;
        case prepare:
            endTime = currentWar.getStartTime();
            break;
        case normal:
        case truce:
            endTime = curMonday + Time.Week;
            break;
        }

        ViewCrossKingdomWarStatus view = new ViewCrossKingdomWarStatus();
        view.status = vt.id();
        view.timeLeft = (int) ((endTime - now) / Time.Second);
        if (currentWar != null) {
            view.attacker = currentWar.getAttackServerId() == ConstantConfig.server_id ? 1 : 0;
            view.serverId = currentWar.getDefendServerId();
            if (currentWar.getStatus() != KingdomWarStatus.waitingNext) {
                view.warId = currentWar.getId();
                if (currentWar.getStatus() == KingdomWarStatus.waitingFirst) {
                    view.timeLeft = (int) ((currentWar.getStartTime() - now) / Time.Second);
                } else if (currentWar.getStatus() == KingdomWarStatus.crownFight) {
                    view.timeLeft = (int) ((currentWar.getFinishTime() - now) / Time.Second);
                }
            }
        }
        return view;
    }

    public boolean canMoveInBlackLand(long userId) {
        int cityLevel = CityService.instance.getCityLevel(userId);
        if (cityLevel >= GlobalConf.instance.getKingdomCrossWarMinCityLevel()) {
            long now = Time.nowLong();
            CrossKingdomWar war = this.getCurrentWar();
            if (war != null && war.getMoveCityStage() <= now && now <= war.getFinishTime()) {
                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                return war.isAllianceInWar(user.getAllianceId());
            }
        }
        return false;
    }

    public boolean isCanUserJoinWarInPrepareStage(long userId) {
        int cityLevel = CityService.instance.getCityLevel(userId);
        if (cityLevel >= GlobalConf.instance.getKingdomCrossWarMinCityLevel()) {
            long now = Time.nowLong();
            CrossKingdomWar war = this.getCurrentWar();
            if (war != null && war.getPreviewTime() <= now && now <= war.getFinishTime()) {
                WorldUser user = WorldUserManager.getInstance().getUserRead(userId);
                return war.isAllianceInWar(user.getAllianceId());
            }
        }
        return false;
    }

    public boolean isWarInFightTime() {
        CrossKingdomWar war = this.getCurrentWar();
        return war != null && war.inMoveCityStage();
    }

    public void routeToSvr(RequestContext context, int toServer, CrossRequestMessage request) {
        UserInfo user = context.getUser();
        int sid = request.commonRequest.sid;
        request.toServerId = toServer;
        request.userId = context.getUser().getId();
        request.fromServerId = ConstantConfig.server_id;

        boolean success = GSService.instance.sendCrossRequest(request);
        if (!success) {
            LoggerService.debug("routeMsg error crosswar server:{},userId:{},sid:{},request:{} ", request.toServerId, user.getId(), sid, request);
            WorldMessageManager.instance.send(user.getId(), AlliBattleService.instance.getTcpForwardErrorResponse(sid, request.getAction(), Time.nowLong(),
                    RPCErrorType.ErrorAllianceBattleServerMaintain));
        }
    }

    public void checkMoveInDefBlackLandCondition(UserInfo user, long moveTo) {
        CrossKingdomWar war = CrossKingdomWarService.instance.getCurrentWar();
        if (war != null && war.inMoveCityStage()) {
            boolean toBlackland = WorldMapManager.instance.isCityRectInBlacklanRect(moveTo);
            if (user.isJumpedCrossWar()) {
                Assertion.isTrue(toBlackland, RPCErrorType.ErrorDataError, "user %d is joining the cross war", user.getId());
                Assertion.isTrue(war.isDefSvrInWar(), RPCErrorType.ErrorDataError, "user %d is joining the cross war", user.getId());
            } else if (user.isLocalUser() && war.isDefSvrInWar() && toBlackland) {
                boolean canJoinCross = CrossKingdomWarService.instance.canMoveInBlackLand(user.getId());
                Assertion.isTrue(canJoinCross, RPCErrorType.ErrorDataError, "user %d is joining the cross war", user.getId());
                CrossKingdomWarFlagService.instance.moveInBlackland(war.getId(), user.getId(), user.getAllianceId());
            }
            if (user.isLocalUser()) {
                WorldUserManager.getInstance().refreshUser(user.getId());
                CommonResponse.updateUserSimpleView(user.getId());
            }
        }
    }

    public void syncJumpData(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        WorldUserManager.getInstance().refreshUser(userId);

        RPCSyncMapData.Response response = new RPCSyncMapData.Response();
        response.commonResponse.getUpdate().userInfo = ViewService.instance.createSimplestUserInfoView(userId);
        response.commonResponse.getUpdate().x = MapNode.idToX(user.getJumpedCityNodeId());
        response.commonResponse.getUpdate().y = MapNode.idToY(user.getJumpedCityNodeId());
        response.mapData = ViewService.instance.createViewportMapData(user.getId(), user.getCityNodeId());
        MapNode cityNode = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
        ViewMapNode view = ViewService.instance.createMapNodeView(userId, cityNode);
        if (view != null)
            response.mapData.getNodes().add(view);
        response.success = true;
        response.sid = 0;
        WorldMessageManager.instance.send(userId, response);
    }

    /**
     * [开始清空黑土,结束时间]内不允许刷新黑土上的采集点
     */
    public boolean frozenBlacklandRegion() {
        CrossKingdomWar war = this.getCurrentWar();
        return war != null && war.isDefSvrInWar() && war.getStartTime() - GlobalConf.instance.getKingdomCrossWarClearBlackLandTime() <= Time.nowLong() && Time.nowLong() <= war.getFinishTime();
    }

    /**
     * 战斗开始前8小时参战联盟不允许进行相关操作
     */
    public void checkAllianceOpLimitInWarTime(long allianceId) {
        long now = Time.nowLong();
        CrossKingdomWar war = this.getCurrentWar();
        if (war != null && war.getPreviewTime() <= now && now <= war.getFinishTime()) {
            Assertion.isFalse(war.isAllianceInWar(allianceId), RPCErrorType.ErrorCrossKingdomWarAllianceLimit, "alliance %d is joining cross war", allianceId);
        }
    }

    public boolean isJoinCrossWarInAtkSvr(long userId) {
        CrossKingdomWar war = this.getCurrentWar();
        if (war != null && war.inMoveCityStage() && !war.isDefSvrInWar()) {
            UserInfo user = AccountService.instance.getUserInfo(userId);
            return user.isJumpedCrossWar();
        }
        return false;
    }

    public void processLogin(UserInfo user) {
        if (user.isCrossWarJumpedOutUser()) {
            return;
        }
        backToLocalServer(user);
        LoggerService.debug("back to local server user {} in login", user.getId());
    }

    public void backToLocalServer(UserInfo user) {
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
        MapNodeManager.getInstance().syncCityNodeView(user);
        CityService.instance.refreshUserEffects(user);
        LoggerService.debug("back to local server user schedule data {} ", user.getId());
    }

    public void attackersBackToLocalServer(CrossKingdomWar war) {
        //        String sql = "select user_id from " + CrossKingdomWarUserFlag.EntryTableName + " where war_id=" + war.getId();
        //        final List<Long> atkSvrUsers = GameStorageManager.getInstance().getDbTool().getJdbcTemplate().queryForList(sql, Long.class);
        //
        //        for (long uid : atkSvrUsers) {
        //            UserInfo user = AccountService.instance.getUserInfo(uid);
        //            backToLocalServer(user);
        //            LoggerService.debug("back to local server user {} in attackersBackToLocalServer", user.getId());
        //        }
    }

    public boolean isLastKing(long userId) {
        KingdomInfo lastKing = getLastKingdomInfo(ConstantConfig.server_id);
        return lastKing != null && lastKing.getKingId() == userId;
    }

}
