package com.camelgames.doomsdayserver.rpc.impl.dungeonexplorer;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.dungeonexplorer.DungeonExplorerActivityConf;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerActivityState;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerCellObject;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerShopItemData;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonArmy;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonExplorerActivity;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonExplorerBattleReport;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonExplorerLayerData;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerBuffConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerItemConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerMonsterConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerPlayerGrowConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerShopConf;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCBuyDungeonGoods;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCClearOutDungeonLayer;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCCureArmy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCDungeonExplorerGetLayerData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCDungeonExplorerOnlyQueryAttackZombieScoreRankNum;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCFightDungeonMonster;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCHandOfMidasInfo;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCOpenCell;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCPickUpCellData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCQueryDungeonBattleReport;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCQueryDungeonExplorerAttackZombieMonsterRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCQueryDungeonExplorerRank;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCRefreshMidasBuff;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCSaveDungeonArmy;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCTakeHandOfMidasReward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHandOfMidasBuyItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewBuffData;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewCellData;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewDungeonExplorerBattleReport;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewDungeonShopItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewItemData;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewMonsterData;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewShopData;
import com.camelgames.doomsdayserver.rpc.RPCAnnotation;
import com.camelgames.doomsdayserver.rpc.RPCMethodAnnotation;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.common.dungeonexplorer.DungeonExplorerActivityManager;
import com.camelgames.doomsdayserver.service.dungeonexplorer.DungeonExplorerService;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.google.common.collect.Lists;

/**
 * @Title: DungeonExplorerActivityHandler
 * @ClassName: com.camelgames.doomsdayserver.rpc.impl.dungeonexplorer.DungeonExplorerActivityHandler.java
 * @Description: 地牢探索 消息接收逻辑处理类
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 20-08-06
 */
@RPCAnnotation
public class DungeonExplorerActivityHandler {

    /**
     * 客户端点击查询地牢层数数据，默认查询第一层的数据
     *
     * @param context
     * @param request
     * @return
     */
    @RPCMethodAnnotation
    public RPCDungeonExplorerGetLayerData.Response queryUserDungeonExplorerData(RequestContext context, RPCDungeonExplorerGetLayerData.Request request) {
        UserInfo user = context.getUser();
        if (request != null && request.cachedOps != null && !request.cachedOps.isEmpty()) {
            com.camelgames.doomsdayserver.gameplay13885.Phase4ActivityService.instance.syncDungeonExplorerLayerData(user, request.cachedOps);
        }

        DungeonExplorerActivityConf actConf = DungeonExplorerActivityManager.instance.getCurrentActivity();
        Assertion.isTrue(actConf != null, "Activity is not open");
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(user.getId());
        Assertion.isTrue(worldUser != null, "WorldUser is null, uid = %d", user.getId());

        Assertion.isTrue(worldUser.getCityLevel() >= actConf.getNeedMainCityLevel(), RPCErrorType.ErrorCityLevelLimit,
                "Main city level too low, need %d, current is %d", actConf.getNeedMainCityLevel(), worldUser.getCityLevel());
        DungeonExplorerActivityState activityState = DungeonExplorerService.instance.getActivityState(actConf.getId());
        Assertion.isTrue(activityState != null, "Activity maybe not open, activity state is null");
        Assertion.isTrue(activityState.isStarted(), RPCErrorType.ErrorAllianceBattleServerMaintain, "Activity maybe not open, activity state is not started");

        UserDungeonExplorerActivity userActivity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(),
                actConf.getId(), activityState.getPeriod());
        UserDungeonExplorerLayerData layerData = null;
        //用户第一次登录不会设置这个layer，用户上传了此字段时认为用户不是第一次进入地牢
        if (request.layer != 0) {
            Assertion.isTrue(userActivity != null, "user dungeon activity data is not exists, the layer is error");
            Assertion.isTrue(request.layer < ConfigManager.getInstance().getDungeonExplorerMapCreateConfMap().size() + 2,
                    RPCErrorType.ErrorDungeonExplorerAttendBottom, "The dungeon explorer is attend the deepest layer");
            //前往层级需要校验是不是+1
            Assertion.isTrue((userActivity.getLayers() + 1) == request.layer, RPCErrorType.ErrorFrequentOperation, "The target layer data is error, the " +
                            "expect is %d",
                    userActivity.getLayers() + 1);
            userActivity.setLayers(request.layer);
            userActivity.setClearStatus(0);
            if (request.layer > 18) {
                layerData = DungeonExplorerService.instance.initLastLayer(userActivity);
            } else {
                layerData = DungeonExplorerService.instance.initLayer(userActivity);
            }
        }

        //当前的用户数据还没有初始化，认为活动时当前没有参加过，执行初始化地格数据
        if (userActivity == null) {
            userActivity = DungeonExplorerService.instance.createUserActivity(user.getId(), actConf.getId());
            //新的一期活动的时候执行清空玩家的上一期的部队信息数据
            DungeonExplorerService.instance.deleteDungeonExplorerAmy(user.getId());

            Assertion.isTrue(userActivity != null, "Create user dungeon explorer activity data error");
            layerData = DungeonExplorerService.instance.initLayer(userActivity);
        } else {
            //用户存在活动数据，拉取格子数据
            layerData = DungeonExplorerService.instance.getUserLayerData(user.getId());
        }
        Assertion.isTrue(layerData != null, "user layer is not exist!");

        Assertion.isTrue(layerData.getCellDataMap() != null, "user layer id is not exist!");
        // 手动添加用户的part数据到itemList中
        ViewItemData userPart = new ViewItemData();
        userPart.itemGid = DungeonExplorerItemConf.partGid;
        userPart.level = DungeonExplorerItemConf.partLevel;
        userPart.count = userActivity.getPartNum();
        userPart.type = 1;
        RPCDungeonExplorerGetLayerData.Response response = new RPCDungeonExplorerGetLayerData.Response();
        response.layer = userActivity.getLayers();
        response.cureTimes = userActivity.getCureTimes();
        response.blockData = getViewCellData(userActivity, layerData);
        response.useMojoOpenBoxCount = userActivity.getUseMojoOpenCellCount();

        UserDungeonArmy userDungeonArmy = DungeonExplorerService.instance.getUserDungeonArmy(user.getId());
        response.livingSoldiers = GameUtility.convertMapToIntList(userDungeonArmy.getSoldierMap());
        response.woundSoldiers = GameUtility.convertMapToIntList(userDungeonArmy.getWoundedMap());
        response.userDungeonBuffs = getViewBuffData(userActivity);
        response.userDungeonItems = getViewItemData(userActivity);
        response.userDungeonItems.add(userPart);
        response.itemLog = DungeonExplorerService.instance.getViewItemLog(user.getId());
        response.canEnter = userActivity.getCanEnterNextLayer() > DungeonExplorerCellObject.CanEnterNextStatus.Cannot.getValue();
        response.isAllOpen = userActivity.getAllOpenStatus() > 0;
        response.isFinalLayer = userActivity.getLayers() == ConfigManager.getInstance().getDungeonExplorerMapCreateConfMap().size() + 1;
        response.fightFinalBossCurCount = userActivity.getFightFinalBossTimes();
        response.canCureArmy = userActivity.getLifeExtension() == GameEnums.DungeonLifeExtensionState.NeedCure.id();

        boolean allCompleteFlag = true;
        for (DungeonExplorerCellObject cellObj : layerData.getCellDataMap().values()) {
            if (DungeonExplorerCellObject.CellType.FloorKey.getType() == cellObj.getType()) {
                continue;
            }
            if (cellObj.getState() != DungeonExplorerCellObject.CellState.Complete.getValue()) {
                allCompleteFlag = false;
                break;
            }
        }
        response.canCleanOut =
                !allCompleteFlag && userActivity.getClearStatus() == 0 && userActivity.getMaxLayer() - GlobalConf.instance.getDungeonCanClearOutBaseValue() >= userActivity.getLayers();

        return response;
    }


    private List<ViewItemData> getViewItemData(UserDungeonExplorerActivity userDungeonExplorerActivity) {
        List<ViewItemData> viewItemDatas = Lists.newArrayList();
        ViewItemData viewItemData = null;
        if (userDungeonExplorerActivity.getItems().size() > 0) {
            for (Reward item : userDungeonExplorerActivity.getItems()) {
                viewItemData = new ViewItemData();
                long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(item.getId(), item.getLevel());
                DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferGid);
                viewItemData.type = itemConf.getType();
                viewItemData.itemGid = item.getId();
                viewItemData.count = item.getCount();
                viewItemData.level = item.getLevel();
                viewItemDatas.add(viewItemData);
            }

        }
        return viewItemDatas;
    }

    private List<ViewBuffData> getViewBuffData(UserDungeonExplorerActivity userDungeonExplorerActivity) {
        List<ViewBuffData> viewBuffDatas = Lists.newArrayList();
        if (userDungeonExplorerActivity.getBuffs().size() > 0) {
            ViewBuffData viewBuffData = null;
            List<Reward> buffs = Lists.newArrayList();
            buffs = RewardUtil.combine(buffs, userDungeonExplorerActivity.getBuffs());
            for (Reward buff : buffs) {
                long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(buff.getId(), buff.getLevel());
                DungeonExplorerBuffConf buffConf = ConfigManager.getInstance().getDungeonExplorerBuffConfMap().get(transferGid);
                viewBuffData = new ViewBuffData();
                viewBuffData.gid = buff.getId();
                viewBuffData.level = buffConf.getLevel();
                viewBuffData.type = buffConf.getType();
                viewBuffData.num = buff.getCount();
                viewBuffData.effect = buffConf.getEffectShow();
                viewBuffData.icon = buffConf.getIcon();
                viewBuffData.showType = buffConf.getType();
                viewBuffData.weight = buffConf.getWeight();
                viewBuffDatas.add(viewBuffData);
            }
        }
        return viewBuffDatas;
    }

    private List<ViewCellData> getViewCellData(UserDungeonExplorerActivity userDungeonExplorerActivity, UserDungeonExplorerLayerData layerData) {
        List<ViewCellData> viewCellDatas = Lists.newArrayList();
        DungeonExplorerPlayerGrowConf playerGrowConf =
                ConfigManager.getInstance().getDungeonExplorerPlayerGrowConfMap().get(userDungeonExplorerActivity.getMainCityLevel());
        Assertion.isTrue(playerGrowConf != null, RPCErrorType.ErrorCityLevelLimit, "Player main city level limited");
        for (DungeonExplorerCellObject cellObj : layerData.getCellDataMap().values()) {
            ViewCellData viewCellData = new ViewCellData();
            viewCellData.type = cellObj.getType();
            viewCellData.x = DungeonExplorerActivityManager.idToX(cellObj.getId());
            viewCellData.y = DungeonExplorerActivityManager.idToY(cellObj.getId());
            viewCellData.floorIconId = cellObj.getIconId();
            viewCellData.state = cellObj.getState();
            viewCellData.cellGid = cellObj.getGid();
            viewCellData.cellGidLv = cellObj.getLevel();

            if (cellObj.getType() == DungeonExplorerCellObject.CellType.Monster.getType()
                    || cellObj.getType() == DungeonExplorerCellObject.CellType.Boss.getType()
                    || cellObj.getType() == DungeonExplorerCellObject.CellType.FinalBigBoss.getType()
                    || cellObj.getType() == DungeonExplorerCellObject.CellType.FinalSmallBoss.getType()
                    || cellObj.getType() == DungeonExplorerCellObject.CellType.ZombieOnlyAllowZombieSoldierAttack.getType()) {
                queryMonsterInfo(playerGrowConf, cellObj, viewCellData);
            } else if (cellObj.getType() == DungeonExplorerCellObject.CellType.Building.getType()) {
                queryMonsterInfo(playerGrowConf, cellObj, viewCellData);
                queryBuildingBuffs(cellObj, viewCellData);
            } else if (cellObj.getType() == DungeonExplorerCellObject.CellType.Shop.getType() ||
                    cellObj.getType() == DungeonExplorerCellObject.CellType.TitanShop.getType()) {
                queryCellDungeonExplorerShop(cellObj, viewCellData);
            } else if (cellObj.getType() == DungeonExplorerCellObject.CellType.PickPart.getType()) {
                queryCellDungeonExplorerPartNum(cellObj, viewCellData);
            } else if (cellObj.getType() == DungeonExplorerCellObject.CellType.PickMedicalEnergy.getType()
                    || cellObj.getType() == DungeonExplorerCellObject.CellType.PickSupplyBox.getType()
                    || cellObj.getType() == DungeonExplorerCellObject.CellType.PickOldBox.getType()
                    || cellObj.getType() == DungeonExplorerCellObject.CellType.PickBomb.getType()
                    || cellObj.getType() == DungeonExplorerCellObject.CellType.PickBossBomb.getType()
                    || cellObj.getType() == DungeonExplorerCellObject.CellType.PickDope.getType()
                    || cellObj.getType() == DungeonExplorerCellObject.CellType.PickRareSupplyBoxKey.getType()
                    || cellObj.getType() == DungeonExplorerCellObject.CellType.PickAidBox.getType()
                    || cellObj.getType() == DungeonExplorerCellObject.CellType.PickWhenKillSmallBoss.getType()) {
                queryCellDungeonExplorerItems(cellObj, viewCellData);
            } else if (cellObj.getType() == DungeonExplorerCellObject.CellType.PickBuff.getType()) {
                //针对buff数据的拼装
                ViewItemData viewItemData = new ViewItemData();
                viewItemData.itemGid = cellObj.getGid();
                viewItemData.level = cellObj.getLevel();
                viewItemData.count = cellObj.getCount();
                viewItemData.cellBuffs = cellObj.getBuffDatas();
                viewItemData.refreshCost = DungeonExplorerService.instance.refreshDiceCost(cellObj.getRefreshBuffCount(), cellObj.getLevel());
                viewCellData.viewItemData = viewItemData;
                if (cellObj.getGid() == 302120972 || cellObj.getGid() == 302120973 || cellObj.getGid() == 302120968) {
                    viewItemData.showRate = DungeonExplorerService.instance.showCellRollRate(cellObj.getGid(), cellObj.getLevel());
                }
            }
            viewCellDatas.add(viewCellData);
        }
        return viewCellDatas;
    }

    private void queryCellDungeonExplorerShop(DungeonExplorerCellObject cellObj, ViewCellData viewCellData) {
        long transferShopGid = DungeonExplorerItemConf.transferItemIdByLevel(cellObj.getGid(), cellObj.getLevel());
        ViewShopData viewShopData = new ViewShopData();
        DungeonExplorerShopConf shopConf = null;
        if (cellObj.getType() == DungeonExplorerCellObject.CellType.TitanShop.getType()) {
            shopConf = ConfigManager.getInstance().getDungeonExplorerTitanShopMap().get(transferShopGid);
        } else {
            shopConf = ConfigManager.getInstance().getDungeonExplorerShopConfMap().get(transferShopGid);
        }
        viewShopData.level = shopConf.getLevel();
        List<ViewDungeonShopItem> viewShopItems = getViewShopItems(cellObj);
        viewShopData.goods = viewShopItems;

        viewCellData.viewShopData = viewShopData;
    }

    private List<ViewDungeonShopItem> getViewShopItems(DungeonExplorerCellObject cellObj) {

        List<ViewDungeonShopItem> viewShopItems = Lists.newArrayList();
        if (cellObj.getType() == DungeonExplorerCellObject.CellType.TitanShop.getType()) {
            for (DungeonExplorerShopItemData data : cellObj.getShopItems()) {
                //ItemConf.ItemLevelConf levelConf = ItemConfManager.getInstance().getItemLevelConf(data.getGid(), data.getLevel());
                ViewDungeonShopItem viewShopItem = new ViewDungeonShopItem();
                viewShopItem.gid = data.getGid();
                viewShopItem.level = data.getLevel();//levelConf.getLevel();
                viewShopItem.count = data.getCount();

                List<Double> mojos = Lists.newArrayList();
                mojos.add(data.getEachPrice());

                viewShopItem.prices = mojos;
                viewShopItem.discount = data.getDiscount();
                viewShopItem.buyNum = data.getBuyNum();
                viewShopItem.actualEachNum = data.getActualEachNum();
                viewShopItems.add(viewShopItem);

            }
        } else {
            for (DungeonExplorerShopItemData data : cellObj.getShopItems()) {
                long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(data.getGid(), data.getLevel());
                DungeonExplorerItemConf conf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferGid);
                ViewDungeonShopItem viewShopItem = new ViewDungeonShopItem();
                viewShopItem.gid = data.getGid();
                viewShopItem.level = conf.getLevel();
                viewShopItem.count = data.getCount();
                List<Double> mojos = conf.getMojos().stream().map((price)->Double.valueOf(price)).collect(Collectors.toList());
                viewShopItem.prices = mojos;
                viewShopItem.discount = data.getDiscount();
                viewShopItem.buyNum = data.getBuyNum();
                viewShopItem.actualEachNum = data.getActualEachNum();
                viewShopItems.add(viewShopItem);
            }
        }

        return viewShopItems;
    }

    private void queryCellDungeonExplorerPartNum(DungeonExplorerCellObject cellObj, ViewCellData viewCellData) {
        long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(cellObj.getGid(), cellObj.getLevel());
        DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferGid);
        ViewItemData viewItemData = new ViewItemData();
        viewItemData.itemGid = itemConf.getGid();
        viewItemData.count = itemConf.getEffectValue().get(0);
        viewCellData.viewItemData = viewItemData;
    }

    private void queryCellDungeonExplorerItems(DungeonExplorerCellObject cellObj, ViewCellData viewCellData) {
        ViewItemData viewItemData = new ViewItemData();
        long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(cellObj.getGid(), cellObj.getLevel());
        DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferGid);
        viewItemData.itemGid = cellObj.getGid();
        viewItemData.count = 1;
        viewItemData.level = itemConf.getLevel();

        if (cellObj.getType() == DungeonExplorerCellObject.CellType.PickMedicalEnergy.getType()) {
            List<ViewBuffData> canChooseThings = DungeonExplorerService.instance.genMedialWithBuff(itemConf);
            viewItemData.cellBuffs = canChooseThings;
        }
        viewCellData.viewItemData = viewItemData;
    }

    private void queryMonsterInfo(DungeonExplorerPlayerGrowConf playerGrowConf, DungeonExplorerCellObject cellObj, ViewCellData viewCellData) {
        long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(cellObj.getGid(), cellObj.getLevel());
        DungeonExplorerMonsterConf monsterConf = ConfigManager.getInstance().getDungeonExplorerMonsterConfMap().get(transferGid);
        if (monsterConf == null) {
            LoggerService.debug("dungeon monster conf is null , cellObj.getGid()= {}, cellObj.getLevel() ={}, transferGid={}", cellObj.getGid(), cellObj.getLevel(), transferGid);
        }else {
            ViewMonsterData monsterData = new ViewMonsterData();
            monsterData.gid = monsterConf.getGid();
            monsterData.level = monsterConf.getLevel();
            monsterData.iconId = monsterConf.getIconId();
            monsterData.scale = monsterConf.getScale();
            monsterData.modelId = monsterConf.getIconId();
            monsterData.subId = monsterConf.getSubType();
            monsterData.power = monsterConf.getPowerByUserGrow(playerGrowConf);
            monsterData.canSee = monsterConf.isCanSee();
            monsterData.canSkip = monsterConf.isCanSkip();
            ViewItemData viewItemData = null;
            if (!StringUtil.isNullOrTrimEmpty(cellObj.getOtherInfos()) && monsterConf.getDropBuffs().size() == 2) {
                viewItemData = new ViewItemData();
                viewItemData.itemGid = monsterConf.getDropBuffs().get(0);
                viewItemData.level = monsterConf.getDropBuffs().get(1);
                viewItemData.count = 1;
                viewItemData.cellBuffs = cellObj.getBuffDatas();
                viewItemData.refreshCost = DungeonExplorerService.instance.refreshDiceCost(cellObj.getRefreshBuffCount(), cellObj.getLevel());
                monsterData.viewItemData = viewItemData;
            }
            monsterData.resName = monsterConf.getResName();
            monsterData.type = monsterConf.getType();
            monsterData.subType = monsterConf.getSubType();
            //此处只取第一个
            monsterData.monsterWarriorConfId = monsterConf.getSoldiers().size() == 2 ? monsterConf.getSoldiers().get(0) : null;


            viewCellData.viewMonsterData = monsterData;
        }
    }

    private void queryBuildingBuffs(DungeonExplorerCellObject cellObj, ViewCellData viewCellData) {
        long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(cellObj.getGid(), cellObj.getLevel());
        DungeonExplorerMonsterConf monsterConf = ConfigManager.getInstance().getDungeonExplorerMonsterConfMap().get(transferGid);
        List<Integer> buffEffects = monsterConf.getEffectValues();
        viewCellData.buildingEffects = buffEffects;
    }

    @RPCMethodAnnotation
    public RPCOpenCell.Response openCellByXY(RequestContext context, RPCOpenCell.Request request) {
        UserInfo user = context.getUser();

        checkXYCanOpen(request.x < DungeonExplorerActivityManager.xWidth, "The request x value is too large, plz modify client param",
                request.y < DungeonExplorerActivityManager.yWidth, "The request y value is too large, plz modify client param");


        DungeonExplorerActivityConf actConf = DungeonExplorerActivityManager.instance.getCurrentActivity();
        Assertion.isTrue(actConf != null, "Activity is not open");

        DungeonExplorerActivityState activityState = DungeonExplorerService.instance.getActivityState(actConf.getId());
        Assertion.isTrue(activityState.isStarted(), RPCErrorType.ErrorAllianceBattleServerMaintain, "Activity maybe not open, activity state is not started");

        int cellId = DungeonExplorerActivityManager.getIdByXy(request.x, request.y);

        //LoggerService.debug("Open cellId : {}", cellId);

        UserDungeonExplorerLayerData layerData = DungeonExplorerService.instance.getUserLayerData(user.getId());
        Assertion.isTrue(layerData != null, "user dungeon explorer layer data is null , fatal error occur");

        DungeonExplorerCellObject cellObj = layerData.getCellDataMap().get(cellId);
        Assertion.isTrue(cellObj != null, "This cell is no data, need refresh map data");

        boolean cannotOpen = checkXYCannotOpen(request.x, request.y, layerData, cellObj);
        boolean canOpen = checkXYCanOpen(request.x, request.y, layerData, cellObj);
        Assertion.isTrue(!cannotOpen && canOpen, RPCErrorType.ErrorFrequentOperation, "The adjoin cell is not open or killed,plz open or kill first");


        boolean res = false;
        if (DungeonExplorerCellObject.CellState.Normal.getValue() == cellObj.getState()) {
            DungeonExplorerService.instance.openDungeonCell(cellObj, layerData);
        } else {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError, "The cell state error");
        }

        return new RPCOpenCell.Response();
    }

    private boolean checkXYCannotOpen(int x, int y, UserDungeonExplorerLayerData layerData, DungeonExplorerCellObject cellObj) {
        //LoggerService.debug("1.Check cell : cannot Open, x= {}, y = {}, cellId ={} ", x, y, DungeonExplorerActivityManager.getIdByXy(x, y));
        for (int i = x - 1; i <= x + 1; i++) {
            if (i < 0 || i >= DungeonExplorerActivityManager.xWidth) {
                continue;
            }
            for (int j = y - 1; j <= y + 1; j++) {
                if (j < 0 || j >= DungeonExplorerActivityManager.yWidth) {
                    continue;
                }
                int cellId = DungeonExplorerActivityManager.getIdByXy(i, j);
                if (cellId >= DungeonExplorerActivityManager.xWidth * DungeonExplorerActivityManager.yWidth || cellId == cellObj.getId()) {
                    continue;
                }
                DungeonExplorerCellObject tempCellObj = layerData.getCellDataMap().get(cellId);
                if ((tempCellObj.getType() == DungeonExplorerCellObject.CellType.Boss.getType()
                        || tempCellObj.getType() == DungeonExplorerCellObject.CellType.Monster.getType()
                        || tempCellObj.getType() == DungeonExplorerCellObject.CellType.Building.getType()
                        || tempCellObj.getType() == DungeonExplorerCellObject.CellType.FinalSmallBoss.getType())
                        && tempCellObj.getState() == DungeonExplorerCellObject.CellState.Opened.getValue()
                ) {
                    //LoggerService.debug("1.Check cell:The cell can open：x={}, y={}, id={}", x, y, DungeonExplorerActivityManager.getIdByXy(x, y));
                    return true;
                }
            }
        }
        //LoggerService.debug("1.Check cell: The cell can NOT open：x={}, y={}, id={}", x, y, DungeonExplorerActivityManager.getIdByXy(x, y));
        return false;
    }

    private boolean checkXYCanOpen(int x, int y, UserDungeonExplorerLayerData layerData, DungeonExplorerCellObject cellObj) {
        //LoggerService.debug("2.Check cell : can Open, x= {}, y = {}, cellId ={} ", x, y, DungeonExplorerActivityManager.getIdByXy(x, y));
        for (int i = x - 1; i <= x + 1; i++) {
            if (i < 0 || i >= DungeonExplorerActivityManager.xWidth) {
                continue;
            }
            int cellId = DungeonExplorerActivityManager.getIdByXy(i, y);
            if (cellId >= DungeonExplorerActivityManager.xWidth * DungeonExplorerActivityManager.yWidth || cellId == cellObj.getId()) {
                continue;
            }
            if (isCanOpen(layerData, cellId)) {
                //LoggerService.debug("2.Check cell x: can Open, x= {}, y = {}, cellId ={} ", x, y, DungeonExplorerActivityManager.getIdByXy(x, y));
                return true;
            }
        }
        for (int j = y - 1; j <= y + 1; j++) {
            if (j < 0 || j >= DungeonExplorerActivityManager.yWidth) {
                continue;
            }
            int cellId = DungeonExplorerActivityManager.getIdByXy(x, j);
            if (cellId >= DungeonExplorerActivityManager.xWidth * DungeonExplorerActivityManager.yWidth || cellId == cellObj.getId()) {
                continue;
            }
            if (isCanOpen(layerData, cellId)) {
                //LoggerService.debug("2.Check cell y: can Open, x= {}, y = {}, cellId ={} ", x, y, DungeonExplorerActivityManager.getIdByXy(x, y));
                return true;
            }
        }
        //LoggerService.debug("2.Check cell y: can not Open, x= {}, y = {}, cellId ={} ", x, y, DungeonExplorerActivityManager.getIdByXy(x, y));
        return false;
    }

    private boolean isCanOpen(UserDungeonExplorerLayerData layerData, int cellId) {
        DungeonExplorerCellObject tempCellObj = layerData.getCellDataMap().get(cellId);
        if (tempCellObj.getState() == DungeonExplorerCellObject.CellState.Complete.getValue()) {
            return true;
        } else if (tempCellObj.getType() == DungeonExplorerCellObject.CellType.Boss.getType()
                || tempCellObj.getType() == DungeonExplorerCellObject.CellType.Monster.getType()
                || tempCellObj.getType() == DungeonExplorerCellObject.CellType.Building.getType()
                || tempCellObj.getType() == DungeonExplorerCellObject.CellType.FinalSmallBoss.getType()
        ) {
            return tempCellObj.getState() == DungeonExplorerCellObject.CellState.Complete.getValue();
        } else {
            return tempCellObj.getState() == DungeonExplorerCellObject.CellState.Opened.getValue();
        }
    }


    /**
     * 拾取x，y坐标对应格子上面的大部分拾取类物品
     *
     * @param context
     * @param request
     * @return
     */
    @RPCMethodAnnotation
    public RPCPickUpCellData.Response pickupCellDataByXY(RequestContext context, RPCPickUpCellData.Request request) {
        UserInfo user = context.getUser();
        if (request != null && request.cachedOps != null && !request.cachedOps.isEmpty()) {
            com.camelgames.doomsdayserver.gameplay13885.Phase4ActivityService.instance.syncDungeonExplorerLayerData(user, request.cachedOps);
        }

        checkXYCanOpen(request.x < DungeonExplorerActivityManager.xWidth, "The request x value is too large, plz modify client param",
                request.y < DungeonExplorerActivityManager.yWidth, "The request y value is too large, plz modify client param");

        DungeonExplorerActivityConf actConf = DungeonExplorerActivityManager.instance.getCurrentActivity();
        Assertion.isTrue(actConf != null, "Activity is not open");

        DungeonExplorerActivityState activityState = DungeonExplorerService.instance.getActivityState(actConf.getId());
        Assertion.isTrue(activityState.isStarted(), RPCErrorType.ErrorAllianceBattleServerMaintain, "Activity maybe not open, activity state is not started");

        int cellId = DungeonExplorerActivityManager.getIdByXy(request.x, request.y);

        LoggerService.debug("user {} Pick up cellId : {}", user.getId(), cellId);

        UserDungeonExplorerLayerData layerData = DungeonExplorerService.instance.getUserLayerData(user.getId());
        Assertion.isTrue(layerData != null, "user dungeon explorer layer data is null , fatal error occur");

        DungeonExplorerCellObject cellObj = layerData.getCellDataMap().get(cellId);
        Assertion.isTrue(cellObj != null, "This cell is no data, need refresh map data");

        DungeonExplorerCellObject.CellType cellType = DungeonExplorerCellObject.CellType.getTypeByRealValue(cellObj.getType());

        LoggerService.debug("user {} Client send Id : {}, CellType :{}, cellState: {}", user.getId(), cellObj.getId(), cellType,
                DungeonExplorerCellObject.CellState.getStateByValue(cellObj.getState()));

        if (!(cellType == DungeonExplorerCellObject.CellType.Boss && !StringUtil.isNullOrTrimEmpty(cellObj.getOtherInfos()))) {
            Assertion.isTrue(cellObj.getState() == DungeonExplorerCellObject.CellState.Opened.getValue(), RPCErrorType.ErrorFrequentOperation,
                    "celldata state is error alert RPCErrorType.ErrorFrequentOperation");
        } else {
            //此处要求gid > 0
            Assertion.isTrue(request.buffGid > 0, "user %d get boss buff , Client param need buffGid :", user.getId());
        }

        if (cellType == DungeonExplorerCellObject.CellType.PickBuff) {
            Assertion.isTrue(request.buffGid > 0, RPCErrorType.ErrorFrequentOperation, "user %d pick buff,Client param need buffGid :", user.getId());
        }

        RPCPickUpCellData.Response response = new RPCPickUpCellData.Response();
        UserDungeonExplorerActivity userActivity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(), actConf.getId(),
                DungeonExplorerActivityManager.instance.getCurrentState().getPeriod());
        Assertion.isTrue(userActivity != null, "user dungeon explorer activity data is null , fatal error occur");
        if (request.buffGid > 0) {
            //拾取随机buff数据
            DungeonExplorerService.instance.pickUpBuff(userActivity, layerData, cellObj, request.buffGid, request.buffLevel, true);
            return response;
        }
        DungeonExplorerItemConf itemConf = null;
        if (cellObj.getType() == DungeonExplorerCellObject.CellType.None.getType()) {
            DungeonExplorerService.instance.dealEmptyCellData(layerData, cellObj);
            return response;
        } else if (cellObj.getType() == DungeonExplorerCellObject.CellType.PickWhenKillSmallBoss.getType()) {
            long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(cellObj.getGid(), cellObj.getLevel());
            itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferGid);
            if (itemConf != null && itemConf.getEffectValue().size() > 0) {
                int size = itemConf.getEffectValue().size();
                boolean preLimitexist = false;
                for (int i = 0; i < size; i += 2) {
                    int preLimitGid = itemConf.getEffectValue().get(0);
                    int preLimitLevel = ConfUtil.getDataLevel(itemConf.getEffectValue().get(1));
                    for (DungeonExplorerCellObject cellObjTemp : layerData.getCellDataMap().values()) {
                        if (cellObjTemp.getGid() == preLimitGid && cellObjTemp.getLevel() == preLimitLevel) {
                            preLimitexist = true;
                            break;
                        }
                    }
                }
                Assertion.isTrue(!preLimitexist, "user %d pick pickage %d %d when small boss dead, the boss still alive", user.getId(),
                        cellObj.getGid(), cellObj.getLevel());
            }
        }

        switch (cellType) {
            //拾取零件道具
            case PickPart:
                response.pickupParts = DungeonExplorerService.instance.pickUpPart(userActivity, layerData, cellObj);
                break;
            //拾取医疗物资
            case PickMedicalEnergy:
                DungeonExplorerService.instance.pickUpMedical(userActivity, layerData, cellObj, request.chooseGid, request.chooseLv);
                break;
            //这个是地牢探索的真实道具数据
            case PickItem:
            case PickBomb:
            case PickRareSupplyBoxKey:
            case PickAidBox:
            case PickDope:
                DungeonExplorerService.instance.pickUpItem(userActivity, layerData, cellObj);
                break;

            case PickOldBox:
            case PickSupplyBox:
                List<Reward> rewards = DungeonExplorerService.instance.pickUpSupplyBox(user, userActivity, layerData, cellObj, request.useMojo);
                response.result = rewards;
                break;
            case PickWhenKillSmallBoss:
                /*Assertion.isTrue(itemConf!=null&& itemConf.getEffectValue().size() == 2, "user %d pick up a no-exist thing, cellGid %d lv %d",
                        user.getId(),cellObj.getGid(),cellObj.getLevel());
                for(DungeonExplorerCellObject checkCellObj :layerData.getCellDataMap().values()){
                    if(checkCellObj.getGid() == itemConf.getEffectValue().get(0) && checkCellObj.getLevel() == ConfUtil.getDataLevel(itemConf.getEffectValue().get(1))){
                        Assertion.isTrue(false,RPCErrorType.ErrorDataError, "user %d cann't pick up %d", user.getId());
                    }

                }*/
                List<Reward> pickWhenKillSmallBossRewards = DungeonExplorerService.instance.pickUpWhenSmallBossDeadBox(user, userActivity, layerData, cellObj, itemConf);
                response.result = pickWhenKillSmallBossRewards;
                break;
            default:
                throw new IllegalArgumentException("No this case");

        }
        return response;
    }/**/

    private void checkXYCanOpen(boolean b, String s, boolean b2, String s2) {
        Assertion.isTrue(b, s);
        Assertion.isTrue(b2, s2);
    }


    /**
     * 购买x，y坐标上商店类物品的商品
     *
     * @param context
     * @param request
     * @return
     */
    @RPCMethodAnnotation
    public RPCBuyDungeonGoods.Response buyDungeonShopGoods(RequestContext context, RPCBuyDungeonGoods.Request request) {
        UserInfo user = context.getUser();
        if (request != null && request.cachedOps != null && !request.cachedOps.isEmpty()) {
            com.camelgames.doomsdayserver.gameplay13885.Phase4ActivityService.instance.syncDungeonExplorerLayerData(user, request.cachedOps);
        }

        DungeonExplorerActivityConf actConf = DungeonExplorerActivityManager.instance.getCurrentActivity();
        Assertion.isTrue(actConf != null, "Activity is not open");

        DungeonExplorerActivityState activityState = DungeonExplorerService.instance.getActivityState(actConf.getId());
        Assertion.isTrue(activityState.isStarted(), RPCErrorType.ErrorAllianceBattleServerMaintain, "Activity maybe not open, activity state is not started");

        checkXYCanOpen(request.x < DungeonExplorerActivityManager.xWidth, "The request x value is too large, plz modify client param",
                request.y < DungeonExplorerActivityManager.yWidth, "The request y value is too large, plz modify client param");

        int cellId = DungeonExplorerActivityManager.getIdByXy(request.x, request.y);

        LoggerService.debug("Buy cellId : {}, gid : {} , level :{}", cellId, request.gid, request.level);
        UserDungeonExplorerLayerData layerData = DungeonExplorerService.instance.getUserLayerData(user.getId());
        Assertion.isTrue(layerData != null, "user dungeon explorer layer data is null , fatal error occur");

        DungeonExplorerCellObject cellObj = layerData.getCellDataMap().get(cellId);
        Assertion.isTrue(cellObj != null, "This cell is no data, need refresh map data");

        if (cellObj.getType() == DungeonExplorerCellObject.CellType.Shop.getType() || cellObj.getType() == DungeonExplorerCellObject.CellType.TitanShop.getType()) {
            Assertion.isTrue(cellObj.getState() == DungeonExplorerCellObject.CellState.Opened.getValue(), "Current state canot buy!");
        }

        UserDungeonExplorerActivity userActivity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(), actConf.getId(),
                DungeonExplorerActivityManager.instance.getCurrentState().getPeriod());
        Assertion.isTrue(userActivity != null, "user dungeon explorer activity data is null , fatal error occur");

        int gid = request.gid;
        int level = request.level;
        DungeonExplorerShopItemData buyShopItem = null;
        List<DungeonExplorerShopItemData> shopItems = cellObj.getShopItems();
        for (DungeonExplorerShopItemData shopItem : shopItems) {
            if (shopItem.getGid() == gid && shopItem.getLevel() == level) {
                buyShopItem = shopItem;
                break;
            }
        }

        Assertion.isTrue(buyShopItem != null, RPCErrorType.ErrorFrequentOperation, "Buy goods not in shop, plz choose again");
        Assertion.isTrue(request.count > 0 && buyShopItem.getCount() - buyShopItem.getBuyNum() >= request.count, RPCErrorType.ErrorFrequentOperation,
                "This goods is not can buy, plz refresh client ,buy count = %d", request.count);

        //执行购买操作
        DungeonExplorerService.instance.buyShopItem(user, userActivity, shopItems, buyShopItem, layerData, cellObj, request.count);
        RPCBuyDungeonGoods.Response response = new RPCBuyDungeonGoods.Response();
        return response;
    }

    /**
     * 执行怪物类的战斗逻辑
     *
     * @param context
     * @param request
     * @return
     */
    @RPCMethodAnnotation
    public RPCFightDungeonMonster.Response fightMonster(RequestContext context, RPCFightDungeonMonster.Request request) {
        UserInfo user = context.getUser();
        if (request != null && request.cachedOps != null && !request.cachedOps.isEmpty()) {
            com.camelgames.doomsdayserver.gameplay13885.Phase4ActivityService.instance.syncDungeonExplorerLayerData(user, request.cachedOps);
        }

        DungeonExplorerActivityConf actConf = DungeonExplorerActivityManager.instance.getCurrentActivity();
        Assertion.isTrue(actConf != null, "Activity is not open");

        DungeonExplorerActivityState activityState = DungeonExplorerService.instance.getActivityState(actConf.getId());
        Assertion.isTrue(activityState.isStarted(), RPCErrorType.ErrorAllianceBattleServerMaintain, "Activity maybe not open, activity state is not started");

        UserDungeonExplorerActivity userActivity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(), actConf.getId(),
                DungeonExplorerActivityManager.instance.getCurrentState().getPeriod());
        Assertion.isTrue(userActivity != null, "user activity is not exist!");

        checkXYCanOpen(request.x < DungeonExplorerActivityManager.xWidth, "The request x value is too large, plz modify client param",
                request.y < DungeonExplorerActivityManager.yWidth, "The request y value is too large, plz modify client param");

        int cellId = DungeonExplorerActivityManager.getIdByXy(request.x, request.y);

        LoggerService.debug("fight cellId : {}", cellId);
        UserDungeonExplorerLayerData layerData = DungeonExplorerService.instance.getUserLayerData(user.getId());
        Assertion.isTrue(layerData != null, "user layer is not exist!");

        DungeonExplorerCellObject cellObj = layerData.getCellDataMap().get(cellId);
        Assertion.isTrue(cellObj != null, "user layer id is not exist!");
        Assertion.isTrue(cellObj.getState() == DungeonExplorerCellObject.CellState.Opened.getValue(), RPCErrorType.ErrorFrequentOperation, "cell state " +
                "incorrect");
        Assertion.isTrue(cellObj.getType() == DungeonExplorerCellObject.CellType.Monster.getType()
                        || cellObj.getType() == DungeonExplorerCellObject.CellType.Building.getType()
                        || cellObj.getType() == DungeonExplorerCellObject.CellType.Boss.getType()
                        || cellObj.getType() == DungeonExplorerCellObject.CellType.FinalSmallBoss.getType()
                        || cellObj.getType() == DungeonExplorerCellObject.CellType.FinalBigBoss.getType()
                        || cellObj.getType() == DungeonExplorerCellObject.CellType.ZombieOnlyAllowZombieSoldierAttack.getType(),
                RPCErrorType.ErrorFrequentOperation, "the cell data type id is not correct!");
        long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(cellObj.getGid(), cellObj.getLevel());
        DungeonExplorerMonsterConf monsterConf = ConfigManager.getInstance().getDungeonExplorerMonsterConfMap().get(transferGid);
        Assertion.isTrue(monsterConf != null, "user %d choose monster %d-%d no exists!", user.getId(), cellObj.getGid(), cellObj.getLevel());

        //检查终极boss是不是可以战斗
        if (monsterConf.getPreLimitBossIds().size() > 0) {
            for (DungeonExplorerCellObject layerCellObj : layerData.getCellDataMap().values()) {
                if (layerCellObj.getType() == DungeonExplorerCellObject.CellType.Boss.getType() && layerCellObj.getState() != DungeonExplorerCellObject.CellState.Complete.getValue()) {
                    long transferMonsterGid = DungeonExplorerItemConf.transferItemIdByLevel(layerCellObj.getGid(), layerCellObj.getLevel());
                    Assertion.isTrue(!monsterConf.getPreLimitBossIds().contains(transferGid), "user %d final cannot fight ,as pre exist %d,- lv :%d",
                            user.getId(), layerCellObj.getGid(), layerCellObj.getLevel());
                }
            }
        }

        if (cellObj.getType() == DungeonExplorerCellObject.CellType.FinalBigBoss.getType()) {
            //检查玩家是不是还有战斗次数
            Assertion.isTrue(userActivity.getFightFinalBossTimes() < GlobalConf.instance.getDungeonFightBossTimesLimit(), RPCErrorType.ErrorFrequentOperation,
                    "user %d has no fight final boss times , now fight count is %d", user.getId(), userActivity.getFightFinalBossTimes());
        }


        RPCFightDungeonMonster.Response response = new RPCFightDungeonMonster.Response();
        // 执行打架
        DungeonExplorerService.instance.fight(user, layerData, cellObj, userActivity, request.gid, request.level, response);

        return response;
    }

    /**
     * 执行保存玩家编队副本的保存
     *
     * @param context
     * @param request
     * @return
     */
    @RPCMethodAnnotation
    public RPCSaveDungeonArmy.Response saveDungeonExplorerArmy(RequestContext context, RPCSaveDungeonArmy.Request request) {
        UserInfo user = context.getUser();
        Map<Integer, Integer> soldierMap = GameUtility.convertIntListToMap(request.soldiers);
        Long fighterId = request.fighterId;
        int isHaveZombieSoldier = 0;
        for (Map.Entry<Integer, Integer> e : soldierMap.entrySet()) {
            if (GlobalType.isZombieSolider(e.getKey())) {
                isHaveZombieSoldier = 1;
                break;
            }
        }
        DungeonExplorerService.instance.saveDungeonExplorerArmy(user, soldierMap, request.fighterId, isHaveZombieSoldier);
        RPCSaveDungeonArmy.Response response = new RPCSaveDungeonArmy.Response();
        return response;
    }

    /**
     * 查询排行榜数据展示
     *
     * @param context
     * @param request
     * @return
     */
    @RPCMethodAnnotation
    public RPCQueryDungeonExplorerRank.Response queryUserDungeonExplorerRank(RequestContext context, RPCQueryDungeonExplorerRank.Request request) {
        UserInfo user = context.getUser();
        DungeonExplorerActivityConf conf = DungeonExplorerActivityManager.instance.getCurrentActivity();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorDataError, "can not find DungeonExplorerActivity!");
        return DungeonExplorerActivityManager.instance.queryActivityRank(conf.getBase().getId(), user);
    }

    @RPCMethodAnnotation
    public RPCQueryDungeonExplorerAttackZombieMonsterRank.Response queryUserDungeonExplorerAttackZombieScoreRank(RequestContext context, RPCQueryDungeonExplorerAttackZombieMonsterRank.Request request) {
        UserInfo user = context.getUser();
        DungeonExplorerActivityConf conf = DungeonExplorerActivityManager.instance.getCurrentActivity();
        Assertion.isTrue(conf != null, RPCErrorType.ErrorDataError, "can not find DungeonExplorerActivity!");
        return DungeonExplorerActivityManager.instance.queryActivityAttackZombieScoreRank(conf.getBase().getId(), user);
    }

    @RPCMethodAnnotation
    public RPCDungeonExplorerOnlyQueryAttackZombieScoreRankNum.Response queryUserDungeonExplorerAttackZombieScoreRank(RequestContext context, RPCDungeonExplorerOnlyQueryAttackZombieScoreRankNum.Request request) {
        UserInfo user = context.getUser();
        RPCDungeonExplorerOnlyQueryAttackZombieScoreRankNum.Response response = new RPCDungeonExplorerOnlyQueryAttackZombieScoreRankNum.Response();
        DungeonExplorerActivityState actState = DungeonExplorerActivityManager.instance.getCurActivityState();
        if (actState == null) {
            response.curUserAttackZombieBossRank = -1;
            response.curUserDungeonExplorerRank = -1;
            return response;
        }
        UserDungeonExplorerActivity userActivity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(), actState.getActivityId(), actState.getPeriod());
        int rank = DungeonExplorerActivityManager.instance.queryUserAttackZombieScoreRank(userActivity, DungeonExplorerActivityManager.instance.getCurrentActivity());
        response.curUserAttackZombieBossRank = rank;

        int dungeonExplorerRank = DungeonExplorerActivityManager.instance.queryUserRank(userActivity, DungeonExplorerActivityManager.instance.getCurrentActivity());
        response.curUserDungeonExplorerRank = dungeonExplorerRank;

        return response;
    }


    /**
     * 治疗地牢探索的伤兵
     *
     * @param context
     * @param request
     * @return
     */
    @RPCMethodAnnotation
    public RPCCureArmy.Response cureDungeonArmy(RequestContext context, RPCCureArmy.Request request) {
        UserInfo user = context.getUser();
        DungeonExplorerActivityConf actConf = DungeonExplorerActivityManager.instance.getCurrentActivity();

        Assertion.isTrue(actConf != null, "Dungeon explorer activity not open");

        DungeonExplorerActivityState activityState = DungeonExplorerService.instance.getActivityState(actConf.getId());
        Assertion.isTrue(activityState.isStarted(), RPCErrorType.ErrorAllianceBattleServerMaintain, "Activity maybe not open, activity state is not started");
        UserDungeonExplorerActivity activity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(), actConf.getId(),
                DungeonExplorerActivityManager.instance.getCurrentState().getPeriod());
        Assertion.isTrue(activity != null, "User dungeon explorer activity not exist, fatal error");
        Assertion.isTrue(activity.getCureTimes() < GlobalConf.instance.getDungeonCureTimesLimit(), RPCErrorType.ErrorFrequentOperation,
                "User life extension status is not correct, cannot cure ");
        DungeonExplorerService.instance.cureArmy(user, activity);
        RPCCureArmy.Response response = new RPCCureArmy.Response();
        UserDungeonArmy army = DungeonExplorerService.instance.getUserDungeonArmy(user.getId());
        response.livingSoldiers = GameUtility.convertMapToIntList(army.getSoldierMap());
        response.woundSoldiers = GameUtility.convertMapToIntList(army.getWoundedMap());
        return response;
    }

    /**
     * 获取当前玩家的战报列表用来显示
     *
     * @param context
     * @param request
     * @return
     */
    @RPCMethodAnnotation
    public RPCQueryDungeonBattleReport.Response getBattleReport(RequestContext context, RPCQueryDungeonBattleReport.Request request) {
        UserInfo user = context.getUser();
        DungeonExplorerActivityConf actConf = DungeonExplorerActivityManager.instance.getCurrentActivity();

        Assertion.isTrue(actConf != null, RPCErrorType.ErrorAllianceBattleServerMaintain, "Dungeon explorer activity not open");
        UserDungeonExplorerActivity activity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(), actConf.getId(),
                DungeonExplorerActivityManager.instance.getCurrentState().getPeriod());
        Assertion.isTrue(activity != null, RPCErrorType.ErrorAllianceBattleServerMaintain, "User dungeon explorer activity not exist, fatal error");
        List<UserDungeonExplorerBattleReport> battleReports = DungeonExplorerService.instance.getBattleReport(activity);
        List<ViewDungeonExplorerBattleReport> reportViews = Lists.newArrayList();
        ViewDungeonExplorerBattleReport view = null;
        for (UserDungeonExplorerBattleReport report : battleReports) {
            view = new ViewDungeonExplorerBattleReport();
            view.id = report.getId();
            view.happenTime = report.getHappenTime();
            view.isWin = report.isWin();
            view.killEnemyPop = report.getKillEnemyPop();
            view.layer = report.getLayer();
            view.losePower = report.getLosePower();
            view.loseSoldierPop = report.getLoseSoldierPop();
            view.soldierPop = report.getSoldierPop();
            view.soldierPower = report.getSoldierPower();
            view.playBackId = report.getPlayBackId();
            view.rewards = report.getRewards();
            view.woundedPop = report.getWoundedPop();
            view.monsterLevel = report.getMonsterLevel();
            view.monsterId = report.getMonsterId();
            view.type = report.getType();
            view.finalBossDamage = report.getFinalBossDamage();
            view.attackCellType = report.getAttackCellType();
            reportViews.add(view);
        }

        RPCQueryDungeonBattleReport.Response response = new RPCQueryDungeonBattleReport.Response();
        response.reportList = reportViews;
        return response;
    }


    @RPCMethodAnnotation
    public RPCHandOfMidasInfo.Response handOfMidasShopInfo(RequestContext context, RPCHandOfMidasInfo.Request request) {
        UserInfo user = context.getUser();
        DungeonExplorerActivityConf actConf = DungeonExplorerActivityManager.instance.getCurrentActivity();

        Assertion.isTrue(actConf != null, "Dungeon explorer activity not open");

        DungeonExplorerActivityState activityState = DungeonExplorerService.instance.getActivityState(actConf.getId());
        Assertion.isTrue(activityState.isStarted(), RPCErrorType.ErrorAllianceBattleServerMaintain, "Activity maybe not open, activity state is not started");
        UserDungeonExplorerActivity activity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(), actConf.getId(),
                DungeonExplorerActivityManager.instance.getCurrentState().getPeriod());
        Assertion.isTrue(activity != null, "User dungeon explorer activity not exist, fatal error");

        List<ViewHandOfMidasBuyItem> items = DungeonExplorerService.instance.getViewHandOfMidasBuyItems(user);
        RPCHandOfMidasInfo.Response resp = new RPCHandOfMidasInfo.Response();
        resp.items = items;
        return resp;
    }
    
    @RPCMethodAnnotation
    public RPCRefreshMidasBuff.Response refreshMidasBuff(RequestContext context, RPCRefreshMidasBuff.Request request) {
        UserInfo user = context.getUser();
        DungeonExplorerActivityConf actConf = DungeonExplorerActivityManager.instance.getCurrentActivity();
        Assertion.notNull(actConf, "Dungeon explorer activity not open");
        DungeonExplorerActivityState activityState = DungeonExplorerService.instance.getActivityState(actConf.getId());
        Assertion.isTrue(activityState.isStarted(), RPCErrorType.ErrorAllianceBattleServerMaintain, "Activity maybe not open, activity state is not started");
        RPCRefreshMidasBuff.Response response = new RPCRefreshMidasBuff.Response();
        DungeonExplorerService.instance.refreshBuffs(response, user, actConf, request);
        return response;
    }

    @RPCMethodAnnotation
    public RPCTakeHandOfMidasReward.Response takeHandOfMidasReward(RequestContext context, RPCTakeHandOfMidasReward.Request request) {
        UserInfo user = context.getUser();
        int buffGid = request.buffGid != null ? request.buffGid : 0;
        int gid = request.gid;
        DungeonExplorerActivityConf actConf = DungeonExplorerActivityManager.instance.getCurrentActivity();

        Assertion.isTrue(actConf != null, "Dungeon explorer activity not open");

        DungeonExplorerActivityState activityState = DungeonExplorerService.instance.getActivityState(actConf.getId());
        Assertion.isTrue(activityState.isStarted(), RPCErrorType.ErrorAllianceBattleServerMaintain, "Activity maybe not open, activity state is not started");
        UserDungeonExplorerActivity activity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(), actConf.getId(),
                DungeonExplorerActivityManager.instance.getCurrentState().getPeriod());
        Assertion.isTrue(activity != null, "User dungeon explorer activity not exist, fatal error");
        DungeonExplorerService.instance.takeHandOfMidasReward(user, gid, buffGid, activity);
        RPCTakeHandOfMidasReward.Response resp = new RPCTakeHandOfMidasReward.Response();
        return resp;
    }

    @RPCMethodAnnotation
    public RPCClearOutDungeonLayer.Response clearOutLayer(RequestContext context, RPCClearOutDungeonLayer.Request request) {
        UserInfo user = context.getUser();
        if (request != null && request.cachedOps != null && !request.cachedOps.isEmpty()) {
            com.camelgames.doomsdayserver.gameplay13885.Phase4ActivityService.instance.syncDungeonExplorerLayerData(user, request.cachedOps);
        }

        DungeonExplorerActivityConf actConf = DungeonExplorerActivityManager.instance.getCurrentActivity();

        Assertion.isTrue(actConf != null, "Dungeon explorer activity not open");
        UserDungeonExplorerActivity userActivity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(), actConf.getId(),
                DungeonExplorerActivityManager.instance.getCurrentState().getPeriod());
        Assertion.isTrue(userActivity != null, "User dungeon explorer activity not exist, fatal error");

        Assertion.isTrue(userActivity.getClearStatus() == 0 &&
                        userActivity.getMaxLayer() - GlobalConf.instance.getDungeonCanClearOutBaseValue() >= userActivity.getLayers(),
                RPCErrorType.ErrorDungeonExplorerCanNotClearOut, "user %d cannot clear out this level %d, can clear layer is : %d", user.getId(),
                userActivity.getLayers(), userActivity.getMaxLayer());

        UserDungeonExplorerLayerData layerData = DungeonExplorerService.instance.getUserLayerData(user.getId());
        //执行扫荡某层
        RPCClearOutDungeonLayer.Response resp = DungeonExplorerService.instance.clearOutDungeonLayer(userActivity, layerData);

        ViewItemData userPart = new ViewItemData();
        userPart.itemGid = DungeonExplorerItemConf.partGid;
        userPart.level = DungeonExplorerItemConf.partLevel;
        userPart.count = userActivity.getPartNum();
        userPart.type = 1;
        resp.layer = userActivity.getLayers();
        resp.canCureArmy = userActivity.getLifeExtension() == GameEnums.DungeonLifeExtensionState.NeedCure.id();
        resp.cureTimes = userActivity.getCureTimes();
        resp.blockData = getViewCellData(userActivity, layerData);
        resp.useMojoOpenBoxCount = userActivity.getUseMojoOpenCellCount();

        UserDungeonArmy userDungeonArmy = DungeonExplorerService.instance.getUserDungeonArmy(user.getId());
        resp.livingSoldiers = GameUtility.convertMapToIntList(userDungeonArmy.getSoldierMap());
        resp.woundSoldiers = GameUtility.convertMapToIntList(userDungeonArmy.getWoundedMap());
        resp.userDungeonBuffs = getViewBuffData(userActivity);
        resp.userDungeonItems = getViewItemData(userActivity);
        resp.userDungeonItems.add(userPart);
        resp.itemLog = DungeonExplorerService.instance.getViewItemLog(user.getId());
        resp.canEnter = userActivity.getCanEnterNextLayer() > DungeonExplorerCellObject.CanEnterNextStatus.Cannot.getValue();
        resp.isAllOpen = userActivity.getAllOpenStatus() > 0;
        resp.isFinalLayer = userActivity.getLayers() == ConfigManager.getInstance().getDungeonExplorerMapCreateConfMap().size();
        resp.canCleanOut =
                userActivity.getClearStatus() == 0 && userActivity.getMaxLayer() - GlobalConf.instance.getDungeonCanClearOutBaseValue() >= userActivity.getLayers();


        return resp;
    }


}
