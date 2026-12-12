package com.camelgames.doomsdayserver.rpc.impl;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.AchieveCate;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.Rect;
import com.camelgames.doomsdayserver.ServerEnums.DailyTaskType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.DecorateBuilding;
import com.camelgames.doomsdayserver.bean.DecorateDock;
import com.camelgames.doomsdayserver.bean.DecorateItem;
import com.camelgames.doomsdayserver.bean.UserAchieve;
import com.camelgames.doomsdayserver.bean.UserDailyTaskLog;
import com.camelgames.doomsdayserver.bean.UserIcon;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserInfoExt;
import com.camelgames.doomsdayserver.configs.DecorateConf;
import com.camelgames.doomsdayserver.configs.DecorateConfManager;
import com.camelgames.doomsdayserver.configs.DecorateDockConf;
import com.camelgames.doomsdayserver.configs.DecorateLevelupConf;
import com.camelgames.doomsdayserver.configs.DecoratePatchConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate.RPCDecorateBuild;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate.RPCDecorateBuildingMove;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate.RPCDecorateBuildingRecycle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate.RPCDecorateBuildingUpgrade;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate.RPCDecorateDisassemble;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate.RPCDecorateDockUpgrade;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate.RPCDecorateGuide;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate.RPCDecoratePatchCompose;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate.RPCDecorateShow;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.decorate.RPCDecorateUnit;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewDecorateItem;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AccountExtService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.DecorateService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.UserAchieveService;
import com.camelgames.doomsdayserver.service.UserDailyTaskService;
import com.camelgames.doomsdayserver.service.UserIconService;
import com.camelgames.doomsdayserver.service.UserStatisticService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RPCAnnotation
public class DecorateHandler {
    @RPCMethodAnnotation
    public RPCDecorateUnit.Response decorateUnit(RequestContext context, RPCDecorateUnit.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        List<Long> ids = request.ids;
        Map<Long, DecorateBuilding> buildings = DecorateService.instance.getDecorateBuildings(user.getId()).stream().collect(Collectors.toMap(d -> d.getId(), d -> d));
        List<DecorateBuilding> baseBuildings = Lists.newArrayList();
        List<Long> unitIds = Lists.newArrayList();
        for (long id : ids) {
            DecorateBuilding building = buildings.get(id);
            DecorateConf conf = DecorateConfManager.getDecorateConf(building.getGid());
            Assertion.isTrue(conf.isSuitBase(), RPCErrorType.ErrorDataError, "user %d gid %d not a suit base", user.getId(), building.getGid());
            for (DecorateBuilding b : buildings.values()) {
                if (b.getId() == id || b.isInUnits() || b.isBase()) {
                    continue;
                }
                DecorateConf bConf = DecorateConfManager.getDecorateConf(b.getGid());
                if (bConf.getSuitGid() == conf.getSuitGid()) {
                    building.getUnits().add(b.getId());
                    b.setBaseId(building.getId());
                    DecorateService.instance.update(b);
                }
            }
            DecorateService.instance.update(building);
            baseBuildings.add(building);
        }
        RPCDecorateUnit.Response resp = new RPCDecorateUnit.Response();
        for (DecorateBuilding building : baseBuildings) {
            resp.buildings.add(building.toView());
        }
        resp.units = unitIds;
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDecorateShow.Response decorateShow(RequestContext context, RPCDecorateShow.Request request) {
        UserInfo user = context.getUser();
        long userId = user.getId();
        if (request.showUserId != null) {
            userId = request.showUserId;
        }
        if (userId == user.getId()) {
            DecorateService.instance.checkUnlock(userId);
            DecorateService.instance.checkInit(user);
        } else {
            DecorateService.instance.checkOpen();
            UserDailyTaskService.instance.record(user, DailyTaskType.VisitIsland, UserDailyTaskLog.DefaultTimes);
        }
        List<DecorateBuilding> buildings = DecorateService.instance.getDecorateBuildings(userId);
        if (userId == user.getId()) {
            DecorateService.instance.checkInvalidBuilding(user, buildings);
        }
        RPCDecorateShow.Response resp = new RPCDecorateShow.Response();
        for (DecorateBuilding building : buildings) {
            resp.buildings.add(building.toView());
        }
        List<DecorateDock> docks = DecorateService.instance.getDecorateDocks(userId);
        for (DecorateDock dock : docks) {
            resp.docks.add(dock.toView());
        }
        
        UserInfo uInfo = AccountService.instance.getUserInfo(userId);
        ViewUserSimple view = new ViewUserSimple();
        view.id = uInfo.getId();
        view.name = uInfo.getName();
        UserIcon icon = UserIconService.instance.findById(userId);
        if (icon != null) {
            view.icon = icon.getSystemIcon();
            view.customIcon = icon.getCustomIcon();
            int iconBox = icon.getIconBox();
            List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, userId);
            for (CityBuff buff : buffs) {
                if (GlobalType.isIconBoxSkin(buff.getGid()) && buff.isTakeEffect() && buff.isDefaultSkin()) {
                    iconBox = buff.getGid();
                }
            }
            view.iconBox = iconBox;
        }
        view.serverId = user.getServerId();
        if (uInfo.hasAlliance()) {
            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(uInfo.getAllianceId());
            if (alliance != null) {
                view.allianceId = uInfo.getAllianceId();
                view.allianceFullName = alliance.getName();
                view.allianceShortName = alliance.getShortName();
            }
        }
        resp.user = view;
        UserAchieve ach = UserAchieveService.instance.findAchieve(userId, AchieveCate.SilverIsland);
        if (ach != null) {
            resp.silverAchieve = ach.getStarCount();
        }
        ach = UserAchieveService.instance.findAchieve(userId, AchieveCate.GoldIsland);
        if (ach != null) {
            resp.goldAchieve = ach.getStarCount();
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDecorateBuild.Response decorateBuild(RequestContext context, RPCDecorateBuild.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        DecorateService.instance.checkUnlock(user.getId());
        int gid = request.gid;
        int x = request.x;
        int y = request.y;
        DecorateConf conf = DecorateConfManager.getDecorateConf(gid);
        int buildingCount = DecorateService.instance.getDecorateBuildingCount(user.getId(), gid);
        if (conf.isSuit()) {
            Assertion.isTrue(buildingCount == 0, RPCErrorType.ErrorDataError, "user %d gid %d is suit, can not put more", user.getId(), gid);
        }
        int itemCount = DecorateService.instance.getDecorateItemCount(user.getId(), gid);
        if (conf.isLimitBuilding()) {
            if (itemCount == 0) {
                Assertion.isTrue(buildingCount < conf.getBuildLimit(), RPCErrorType.ErrorDecorateBuildingLimit,
                        "user %d build gid %d limit! building count %d, item count %d", user.getId(), gid, buildingCount,
                        itemCount);
                ItemService.instance.useItems(user, request.resItems);
                if (request.useMojo) {
                    RewardService.getInstance().payBuyNotEnoughResource(user, conf.getCost());
                } else {
                    RewardService.getInstance().pay(user, conf.getCost());
                }
                
            } else {
                RewardService.getInstance().pay(user, gid, 1, request.level);
            }
        } else {
            RewardService.getInstance().pay(user, gid, 1, request.level);
        }
        Rect rect = new Rect(x, y + conf.getHeight(), x + conf.getWidth(), y);
        List<DecorateBuilding> buildings = DecorateService.instance.getDecorateBuildings(user.getId());
        DecorateService.instance.checkOverlap(buildings, rect);
        DecorateBuilding building = DecorateService.instance.createBuilding(user.getId(), gid, request.level,
                DecorateBuilding.toId(x, y));
        UserStatisticService.instance.refreshDecorate(user.getId());
        CityService.instance.refreshUserEffects(user);
        RankingManager.instance.recordRanking(RankInfoType.UserDecorate, user.getId());
        RPCDecorateBuild.Response resp = new RPCDecorateBuild.Response();
        resp.building = building.toView();
        CommonResponse.getUpdate(user.getId()).bDecoCanBuild = DecorateService.instance.checkBuilding(user.getId());
        CommonResponse.getUpdate(user.getId()).bDecoCanUpgrade = DecorateService.instance.checkUpgrade(user.getId());
        DecorateService.instance.recordLuxury(user.getId());
        UserAchieve ach = UserAchieveService.instance.findAchieve(user.getId(), AchieveCate.SilverIsland);
        if (ach != null) {
            resp.silverAchieve = ach.getStarCount();
        }
        ach = UserAchieveService.instance.findAchieve(user.getId(), AchieveCate.GoldIsland);
        if (ach != null) {
            resp.goldAchieve = ach.getStarCount();
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDecorateBuildingUpgrade.Response decorateBuildingUpgrade(RequestContext context,
            RPCDecorateBuildingUpgrade.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        DecorateService.instance.checkUnlock(user.getId());
        DecorateBuilding building = DecorateService.instance.getDecorateBuilding(user.getId(), request.id);
        Assertion.notNull(building, RPCErrorType.ErrorDataError, "decorate building is null! user %d id %d",
                user.getId(), request.id);
        DecorateConf conf = DecorateConfManager.getDecorateConf(building.getGid());
        Assertion.isTrue(building.getLevel() < conf.getMaxLevel(),
                "decorate building is max level user %d id %d level %d", user.getId(), request.id, building.getLevel());
        DecorateLevelupConf lvConf = DecorateConfManager.getDecorateLevelupConf(building.getGid(), building.getLevel());
        building.setLevel(building.getLevel() + 1);
        DecorateService.instance.update(building);
        RewardService.getInstance().pay(user, building.getGid(), lvConf.getCost());
        RPCDecorateBuildingUpgrade.Response resp = new RPCDecorateBuildingUpgrade.Response();
        resp.building = building.toView();
        UserStatisticService.instance.refreshDecorate(user.getId());
        CityService.instance.refreshUserEffects(user);
        RankingManager.instance.recordRanking(RankInfoType.UserDecorate, user.getId());
        DecorateService.instance.recordLuxury(user.getId());
        CommonResponse.getUpdate(user.getId()).decorateLevels = DecorateService.instance.getDecorateLevel(user.getId());
        UserAchieve ach = UserAchieveService.instance.findAchieve(user.getId(), AchieveCate.SilverIsland);
        if (ach != null) {
            resp.silverAchieve = ach.getStarCount();
        }
        ach = UserAchieveService.instance.findAchieve(user.getId(), AchieveCate.GoldIsland);
        if (ach != null) {
            resp.goldAchieve = ach.getStarCount();
        }
        return resp;
    }

    @RPCMethodAnnotation
    public RPCDecorateBuildingMove.Response decorateBuildingMove(RequestContext context,
            RPCDecorateBuildingMove.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        DecorateService.instance.checkUnlock(user.getId());
        List<Long> ids = request.ids;
        List<DecorateBuilding> buildings = DecorateService.instance.getDecorateBuildings(user.getId());
        List<DecorateBuilding> moveBuilding = Lists.newArrayList();
        List<DecorateBuilding> otherBuilding = Lists.newArrayList();
        buildings.forEach(b -> {
            if (ids.contains(b.getId())) {
                moveBuilding.add(b);
            } else {
                otherBuilding.add(b);
            }
        });
        RPCDecorateBuildingMove.Response resp = new RPCDecorateBuildingMove.Response();
        int offsetX = request.offsetX;
        int offsetY = request.offsetY;
        for (DecorateBuilding building : moveBuilding) {
            if (building.isInUnits()) {
                continue;
            }
            DecorateConf conf = DecorateConfManager.getDecorateConf(building.getGid());
            int nodeId = building.getNodeId();
            int left = DecorateBuilding.x(nodeId) + offsetX;
            int bottom = DecorateBuilding.y(nodeId) + offsetY;
            Rect rect = new Rect(left, bottom + conf.getHeight(), left + conf.getWidth(), bottom);
            DecorateService.instance.checkOverlap(otherBuilding, rect);
            building.setNodeId(DecorateBuilding.toId(left, bottom));
            DecorateService.instance.update(building);
            resp.buildings.add(building.toView());
        }
        return resp;
    }

    @RPCMethodAnnotation
    public void decorateBuildingRecycle(RequestContext context, RPCDecorateBuildingRecycle.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        DecorateService.instance.checkUnlock(user.getId());
        List<Long> ids = request.ids;
        Map<Long, DecorateBuilding> buildings = DecorateService.instance.getDecorateBuildings(user.getId()).stream().collect(Collectors.toMap(d -> d.getId(), d -> d));
        for (long id : ids) {
            DecorateBuilding b = buildings.get(id);
            if (b != null) {
                if (b.isInUnits()) continue;
                if (b.isBase()) {
                    for (long uid : b.getUnits()) {
                        DecorateBuilding unit = buildings.get(uid);
                        if (unit != null) {
                            RewardService.getInstance().giveReward(user, unit.getGid(), 1, unit.getLevel());
                            DecorateService.instance.delete(unit);
                            buildings.remove(uid);
                        }
                    }
                }
                RewardService.getInstance().giveReward(user, b.getGid(), 1, b.getLevel());
                DecorateService.instance.delete(b);
            }
        }
        UserStatisticService.instance.refreshDecorate(user.getId());
        CityService.instance.refreshUserEffects(user);
        RankingManager.instance.recordRanking(RankInfoType.UserDecorate, user.getId());
        CommonResponse.getUpdate(user.getId()).bDecoCanBuild = DecorateService.instance.checkBuilding(user.getId());
        CommonResponse.getUpdate(user.getId()).bDecoCanUpgrade = DecorateService.instance.checkUpgrade(user.getId());
    }

    @RPCMethodAnnotation
    public void decorateDisassemble(RequestContext context, RPCDecorateDisassemble.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        DecorateService.instance.checkUnlock(user.getId());
        DecorateItem item = DecorateService.instance.getDecorateItem(user.getId(), request.gid, request.level);
        Assertion.notNull(item, RPCErrorType.ErrorDataError, "decorate item is null user %d gid %d level %d",
                user.getId(), request.gid, request.level);
        DecorateConf conf = DecorateConfManager.getDecorateConf(request.gid);
        Assertion.isTrue(conf.getLevels() != null && conf.getLevels().size() > 0, RPCErrorType.ErrorDataError,
                "decorate item can't disassemble user %d gid %d", user.getId(), request.gid);
        Assertion.isTrue(item.getLevel() > 0, RPCErrorType.ErrorDataError,
                "decorate item level = 0 user %d gid %d level %d", user.getId(), request.gid, request.level);
        int level = request.level - 1;
        int count = 1;
        while (level >= 0) {
            DecorateLevelupConf lvConf = DecorateConfManager.getDecorateLevelupConf(request.gid, level);
            count += lvConf.getCost();
            level--;
        }
        count *= request.count;
        RewardService.getInstance().giveReward(user, request.gid, count, 0, false);
        RewardService.getInstance().pay(user, request.gid, request.count, request.level);
    }

    @RPCMethodAnnotation
    public void decorateGuide(RequestContext context, RPCDecorateGuide.Request request) {
        UserInfo user = context.getUser();
        UserInfoExt userInfoExt = AccountExtService.instance.findUserInfoExt(user.getId());
        userInfoExt.setDecoGuide(request.step);
        AccountExtService.instance.update(userInfoExt);
        CommonResponse.getUpdate(user.getId()).decoGuide = userInfoExt.getDecoGuide();
    }

    @RPCMethodAnnotation
    public RPCDecorateDockUpgrade.Response decorateDockUpgrade(RequestContext context, RPCDecorateDockUpgrade.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        DecorateService.instance.checkUnlock(user.getId());
        DecorateDock dock = DecorateService.instance.getDecorateDock(user.getId(), request.gid);
        int level = dock != null ? dock.getLevel() + 1 : 0;
        DecorateDockConf conf = DecorateConfManager.getDecorateDockConf(request.gid, level);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "decorate dock conf null, gid %d, level %d", request.gid, level);
        Assertion.notNull(conf.getCost(), RPCErrorType.ErrorDataError, "decorate dock gid %d does not need upgrade", request.gid);
        List<Integer> annexes = Lists.newArrayList(GlobalType.decorateLighthouse.id(), GlobalType.decoratePark.id(), GlobalType.decorateShip.id());
        if (request.gid == GlobalType.decorateDock.id() && conf.getNeedLv() > DecorateDockConf.NO_NEED_ANNEX_LV) {
            for (int gid : annexes) {
                DecorateDock annex = DecorateService.instance.getDecorateDock(user.getId(), gid);
                Assertion.isTrue(annex.getLevel() >= conf.getNeedLv(), RPCErrorType.ErrorDataError,
                        "user %d decorate dock %d upgrade need annex %d level %d now %d",
                        user.getId(), request.gid, gid, conf.getNeedLv(), annex.getLevel());
            }
        }
        RewardService.getInstance().pay(user, conf.getCost());
        if (dock == null) {
            dock = new DecorateDock();
            dock.setUserId(user.getId());
            dock.setGid(request.gid);
            DecorateService.instance.create(dock);
        } else {
            dock.setLevel(level);
            DecorateService.instance.update(dock);
        }
        RPCDecorateDockUpgrade.Response response = new RPCDecorateDockUpgrade.Response();
        response.building = dock.toView();
        if (conf.unlock()) {
            int gid = conf.getUnlockDecorate();
            DecorateDock unlock = new DecorateDock();
            unlock.setUserId(user.getId());
            unlock.setGid(gid);
            DecorateService.instance.create(unlock);
            response.unlockBuilding = unlock.toView();
        }
        UserStatisticService.instance.refreshDecorate(user.getId());
        CityService.instance.refreshUserEffects(user);
        RankingManager.instance.recordRanking(RankInfoType.UserDecorate, user.getId());
        DecorateService.instance.recordLuxury(user.getId());
        CommonResponse.getUpdate(user.getId()).bDecoCanUpgrade = DecorateService.instance.checkUpgrade(user.getId());
        UserAchieve ach = UserAchieveService.instance.findAchieve(user.getId(), AchieveCate.SilverIsland);
        if (ach != null) {
            response.silverAchieve = ach.getStarCount();
        }
        ach = UserAchieveService.instance.findAchieve(user.getId(), AchieveCate.GoldIsland);
        if (ach != null) {
            response.goldAchieve = ach.getStarCount();
        }
        return response;
    }

    @RPCMethodAnnotation
    public RPCDecoratePatchCompose.Response patchCompose(RequestContext context, RPCDecoratePatchCompose.Request request) {
        UserInfo user = context.getUser();
        MapNodeManager.getInstance().lockUser(user.getId());
        DecorateService.instance.checkUnlock(user.getId());
        DecoratePatchConf conf = DecorateConfManager.getDecoratePatchConf(request.gid);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d pieces gid %d conf error!", user.getId(), request.gid);
        int pieceCount = ItemService.instance.getItemCount(user.getId(), request.gid, 0);
        int count = pieceCount / conf.getQuantity();
        Assertion.isTrue(count > 0, RPCErrorType.ErrorDataError, "user %d pieces gid %d count %d compose quantity %d",
                user.getId(), request.gid, pieceCount, conf.getQuantity());
        RewardService.getInstance().pay(user, request.gid, conf.getQuantity() * count);
        RewardService.getInstance().giveReward(user, conf.getGid(), count);
        CommonResponse.getUpdate(user.getId()).bDecoPatchCompose = DecorateService.instance.checkPatchCompose(user.getId());
        RPCDecoratePatchCompose.Response resp = new RPCDecoratePatchCompose.Response();
        ViewDecorateItem view = new ViewDecorateItem();
        view.gid = conf.getGid();
        view.level = 0;
        view.count = count;
        resp.item = view;
        return resp;
    }
}
