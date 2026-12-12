package com.camelgames.doomsdayserver.service.dungeonexplorer;

import com.camelgames.Assertion;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.FighterSkillType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.PaymentRecord;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.dungeonexplorer.DungeonExplorerActivityConf;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerActivityState;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerCellObject;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerCellObject.CanEnterNextStatus;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerCellObject.CellState;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerCellObject.CellType;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerCellObject.CellsAllOpenStatus;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerCellObject.PayDetailEnum;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerCellObject.RefreshBuffType;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.DungeonExplorerShopItemData;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonArmy;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonExplorerActivity;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonExplorerBattleReport;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonExplorerItemLog;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonExplorerLayerData;
import com.camelgames.doomsdayserver.bean.activity.dungeonexplorer.UserDungeonPayDetail;
import com.camelgames.doomsdayserver.bean.oplog.OperateDungeonAttackItemStat;
import com.camelgames.doomsdayserver.bean.oplog.OperateDungeonHpItemStat;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.HandOfMidasConf;
import com.camelgames.doomsdayserver.configs.ItemConf;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.configs.PaymentConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerBuffConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerEffectType;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerItemConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerItemConf.DungeonItemType;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerMapCreateConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerMonsterConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerPlayerGrowConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonExplorerShopConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonIdWeight;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonNineteenthCellConf;
import com.camelgames.doomsdayserver.configs.dungeonexplorer.DungeonNumWeight;
import com.camelgames.doomsdayserver.cross.bean.dungeonexplorer.DungeonExplorerAttackZombieMosterMaxGlobalScore;
import com.camelgames.doomsdayserver.cross.bean.dungeonexplorer.DungeonExplorerGlobalScore;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.DungeonBattleResult;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCClearOutDungeonLayer;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCFightDungeonMonster;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCRefreshMidasBuff;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewHandOfMidasBuyItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewBuffData;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewCellItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewDungeonExplorerBattleReport;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.AOZCoinPayService;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.ArmyService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FighterService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TitanService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.service.activity.common.dungeonexplorer.DungeonExplorerActivityManager;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.battle.TroopFormation;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.text.DecimalFormat;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Collectors;

import static com.camelgames.doomsdayserver.service.activity.common.dungeonexplorer.DungeonExplorerActivityManager.xWidth;
import static com.camelgames.doomsdayserver.service.activity.common.dungeonexplorer.DungeonExplorerActivityManager.yWidth;

/**
 * @Title: DungeonExplorerService
 * @ClassName: com.camelgames.doomsdayserver.service.dungeonexplorer.DungeonExplorerService.java
 * @Description: 地牢探索服务处理类
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 20-07-21
 */
public class DungeonExplorerService {

    public static DungeonExplorerService instance;

    public DungeonExplorerService() {
        instance = this;
    }

    private GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void updateUserLayerData(UserDungeonExplorerLayerData layerData) {
        this.storageManager.update(layerData);
    }

    public void updateUserActivity(UserDungeonExplorerActivity activity) {
        this.storageManager.update(activity);
    }

    public void updateUserPayDetail(UserDungeonPayDetail payDetail) {
        this.storageManager.update(payDetail);
    }

    public void updateUserDungeonArmy(UserDungeonArmy dungeonArmy) {
        this.storageManager.update(dungeonArmy);
    }

    public void updateDungeonExplorerState(DungeonExplorerActivityState activityState) {
        this.storageManager.update(activityState);
    }

    public void updateUserItemLog(UserDungeonExplorerItemLog itemLog) {
        this.storageManager.update(itemLog);
    }

    public void createBattleReport(BattleReport report) {
        this.storageManager.create(report);
    }

    public boolean saveDungeonExplorerArmy(UserInfo user, Map<Integer, Integer> soldierMap, Long fighterId, int isHaveZombieSoldier) {
        UserDungeonArmy userDungeonArmy = new UserDungeonArmy(user.getId());
        userDungeonArmy.setSoldierMap(soldierMap);
        userDungeonArmy.setSavedSoldierMap(soldierMap);
        userDungeonArmy.setTitanBattleInfo(TitanService.instance.getTitanBattleInfo(user.getId()));
        userDungeonArmy.setFighterId(fighterId);
        userDungeonArmy.setFighterTech(FighterService.instance.getFighterEffects(user.getId(), fighterId));
        userDungeonArmy.setFighterBattleInfo(FighterService.instance.getFighterSkillEffect(user.getId(), fighterId, FighterSkillType.active));
        userDungeonArmy.setFighterAdvanceLevel(FighterService.instance.getFighterAdvanceLevel(user.getId(), fighterId));
        userDungeonArmy.setFighterSkinGid(FighterService.instance.getFighterSkinGid(user.getId(), fighterId));
        userDungeonArmy.setIsHaveZombieSoldier(isHaveZombieSoldier);

        Assertion.isTrue(WarriorConfManager.getInstance().getWarriorPopulation(userDungeonArmy.getSoldierMap()) > 0, RPCErrorType.ErrorDataError,
                "Uid :{} save empty soldier, refused!", user.getId());
        // 检查玩家兵种数据信息
        TroopService.instance.checkTroopSoldierCountLimit(user, soldierMap, true, false);

        boolean gidAndCounLimit = ArmyService.instance.checkMineSoliders(user, soldierMap);
        Assertion.isTrue(gidAndCounLimit, RPCErrorType.ErrorTroopSoliderLimit, "Dungeon explorer userArmy not enough soldier ");


        //默认执行先删除历史数据再插入新数据
        this.storageManager.delete(userDungeonArmy);
        this.storageManager.create(userDungeonArmy);
        return true;
    }

    public UserDungeonExplorerActivity createUserActivity(long userId, long actId) {
        int activityNum = DungeonExplorerActivityManager.instance.getCurActivityState().getPeriod();
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        UserDungeonExplorerActivity userDungeonExplorerActivity = new UserDungeonExplorerActivity();
        userDungeonExplorerActivity.setUserId(userId);
        userDungeonExplorerActivity.setLayers(1);
        userDungeonExplorerActivity.setActivityId(actId);
        userDungeonExplorerActivity.setEnterTime(System.currentTimeMillis());
        userDungeonExplorerActivity.setMainCityLevel(worldUser.getCityLevel());
        userDungeonExplorerActivity.setPeriod(activityNum);
        userDungeonExplorerActivity.setItems(initUserDungeonItem());

        List<UserDungeonExplorerActivity> userActList = this.storageManager.query(UserDungeonExplorerActivity.class, userId);
        int maxLayer = 0;
        for(UserDungeonExplorerActivity ua : userActList){
            if(ua.getMaxLayer() > maxLayer){
                maxLayer = ua.getMaxLayer();
            }
        }


        userDungeonExplorerActivity.setMaxLayer(maxLayer);
        JdbcDBTool readCrossMinDbTool = GameStorageManager.getInstance().getReadCrossMineDbTool();
        String sql = "select * from " + DungeonExplorerAttackZombieMosterMaxGlobalScore.EntryTableName + " where user_id = ?";
        List<DungeonExplorerAttackZombieMosterMaxGlobalScore> list = readCrossMinDbTool.queryList(sql, DungeonExplorerAttackZombieMosterMaxGlobalScore.class, new Object[]{userId});
        if (list.size() > 0) {
            DungeonExplorerAttackZombieMosterMaxGlobalScore maxScoreObj = list.get(0);
            userDungeonExplorerActivity.setAttackZombieMonsterMaxScore((int) maxScoreObj.getScore());
            userDungeonExplorerActivity.setAttackZombieMonsterMaxScoreUpdateTimeInt(Time.nowInt());
            DungeonExplorerActivityConf activityConf = DungeonExplorerActivityManager.instance.getCurrentActivity();
            if (maxScoreObj.getGroupId() != activityConf.getGroupId()) {
                maxScoreObj.setGroupId(activityConf.getGroupId());
                JdbcDBTool writeCrossMineDbTool = GameStorageManager.getInstance().getWriteCrossMineDbTool();
                writeCrossMineDbTool.update(maxScoreObj);
            }
        }

        LoggerService.debug("XXXXXX userDungeonExplorerActivity uid:{} final maxlayer is :{}", userId, userDungeonExplorerActivity.getMaxLayer());

        boolean dbOperationRes = saveUserActivity(userDungeonExplorerActivity);
        return dbOperationRes ? userDungeonExplorerActivity : null;
    }

    public UserDungeonExplorerActivity getUserDungeonExplorerActivity(long userId, long activityId, int period) {
        List<UserDungeonExplorerActivity> list = this.storageManager.query(UserDungeonExplorerActivity.class, userId);
        for (UserDungeonExplorerActivity l : list) {
            if (l.getActivityId() == activityId && l.getPeriod() == period) {
                return l;
            }
        }
        return null;
    }


    public boolean saveUserActivity(UserDungeonExplorerActivity activity) {
        return this.storageManager.create(activity);
    }

    public List<Reward> initUserDungeonItem() {
        List<Reward> items = Lists.newArrayList();
        for (DungeonExplorerItemConf itemConf : ConfigManager.getInstance().getDungeonExplorerItemConfMap().values()) {
            CellType cellType = CellType.getCellTypeByTwoOriginalValue(itemConf.getType(),
                    itemConf.getSubType());
            if (cellType == CellType.PickBomb || cellType == CellType.PickDope
                    || cellType == CellType.PickRareSupplyBoxKey || cellType == CellType.PickAidBox
                    || cellType == CellType.PickBossBomb) {
                items.add(new Reward(itemConf.getGid(), itemConf.getLevel(), 0));
            }
        }

        return items;
    }


    public UserDungeonArmy getUserDungeonArmy(long userId) {
        UserDungeonArmy userDungeonArmy = this.storageManager.getCross(UserDungeonArmy.class, userId);
        if (userDungeonArmy != null) {
            return userDungeonArmy;
        }
        return new UserDungeonArmy(userId);
    }

    public UserDungeonExplorerLayerData initLayer(UserDungeonExplorerActivity userActivity) {
        //对于大于1层的数据进行boss死亡的校验
        if (userActivity.getLayers() > 1) {
            Assertion.isTrue(userActivity.getCanEnterNextLayer() != CanEnterNextStatus.Cannot.getValue(),
                    RPCErrorType.ErrorFrequentOperation, "Dungeon explorer boss is alive, cannot enter next layerdata");
            //将当层的buff效果清空,可以进入下一层重置，全部打开地格状态重置
            userActivity.setCanEnterNextLayer(CanEnterNextStatus.Cannot.getValue());
            userActivity.setAllOpenStatus(CellsAllOpenStatus.No.getValue());
            userActivity.setCurLayerBuffEffectMap(Maps.newHashMap());

            if(userActivity.getLayers() > userActivity.getMaxLayer()){
                userActivity.setMaxLayer(userActivity.getLayers());
            }
        } else {
            //清空上一期的物品获取的log
            cleatUserDungeonExplorerItemLog(userActivity.getUserId());
            //清空上一期的战报数据
            clearBattleReport(userActivity.getUserId());
            //清空历史的活动存储数据，以节省数据库和提升查询效率
            clearUserDungeonExplorerActivity(userActivity);
        }

        //获取对应的层级的地图创建配置
        DungeonExplorerMapCreateConf mapConf = ConfigManager.getInstance().getDungeonExplorerMapCreateConfMap().get(userActivity.getLayers());

        List<Integer> keyCellList = Lists.newArrayList();
        HashMap<Integer, DungeonExplorerCellObject> originDataMap = initMapCell(keyCellList);
        Collections.shuffle(keyCellList);
        Integer cellEntranceId = keyCellList.get(0);

        // 将这个楼梯的坐标点先移出地图格子
        originDataMap.remove(cellEntranceId);
        //重用列表缓存移除的相邻格子ID
        keyCellList.clear();
        //移除相邻格子并缓存到keyCellList
        removeAdjacentCells(keyCellList, originDataMap, cellEntranceId);

        //随机boss
        List<DungeonExplorerCellObject> bossObjs = genDungeonBoss(mapConf);
        DungeonExplorerCellObject bossObj = bossObjs.get(0);

        List<Integer> bossIdPool = Lists.newArrayList();
        bossIdPool.addAll(originDataMap.keySet());
        Collections.shuffle(bossIdPool);
        int bossId = bossIdPool.get(0);
        //赋值给格子对象
        bossObj.setId(bossId);
        //从map中暂时移除这个boss占用的cellId
        originDataMap.remove(bossId);
        //返还map没有用到的cellIds
        returnCellsToMap(keyCellList, originDataMap);


        // 将其他所有的格子填满,只填充有随机物体的格子
        genDataIntoLayer(userActivity, originDataMap, mapConf);
        // 将楼梯塞进去,楼梯状态是opened
        originDataMap.put(cellEntranceId, new DungeonExplorerCellObject(cellEntranceId, mapConf.randomCellFloorId(),
                CellType.FloorKey.getType(),
                0, 0, 0, "", CellState.Opened.getValue()));
        //将boss塞进去
        originDataMap.put(bossObj.getId(), bossObj);

        // 将用户分层数据进行存储
        UserDungeonExplorerLayerData layerData = new UserDungeonExplorerLayerData(userActivity.getUserId());
        layerData.setCellDataMap(originDataMap);
        this.storageManager.delete(layerData);
        this.storageManager.create(layerData);
        //将大于1层的数据重置的玩家活动数据更新
        if (userActivity.getLayers() > 1) {
            updateUserActivity(userActivity);
            return layerData;
        }


        return layerData;
    }

    public UserDungeonExplorerLayerData initLastLayer(UserDungeonExplorerActivity userActivity) {
        //对于大于1层的数据进行boss死亡的校验
        if (userActivity.getLayers() > 1) {
            Assertion.isTrue(userActivity.getCanEnterNextLayer() != CanEnterNextStatus.Cannot.getValue(), RPCErrorType.ErrorFrequentOperation, "Dungeon explorer boss is alive, cannot enter next layerdata");
            //将当层的buff效果清空,可以进入下一层重置，全部打开地格状态重置
            userActivity.setCanEnterNextLayer(CanEnterNextStatus.Cannot.getValue());
            userActivity.setAllOpenStatus(CellsAllOpenStatus.Yes.getValue());
            userActivity.setCurLayerBuffEffectMap(Maps.newHashMap());
            if(userActivity.getLayers() > userActivity.getMaxLayer()){
                userActivity.setMaxLayer(userActivity.getLayers());
            }
        }
        //针对新格子执行下配置加载为玩家地格数据
        HashMap<Integer, DungeonExplorerCellObject> originDataMap = Maps.newHashMap();
        List<DungeonNineteenthCellConf> cellConfs = ConfigManager.getInstance().getNineteenthCellConfs();
        for (DungeonNineteenthCellConf cellConf : cellConfs) {
            //int id, int iconId, int type, int gid, int level, int count, String otherInfos, byte state
            DungeonExplorerCellObject cellData;
            CellType cellType = CellType.getTypeByRealValue(cellConf.getCellType());
            switch (cellType) {
                case None:
                    cellData = new DungeonExplorerCellObject(cellConf.getCellId(), 1, cellConf.getCellType(), cellConf.getGid(), cellConf.getLevel(), cellConf.getCnt(), "", CellState.Complete.getValue());
                    break;

                /*//拾取类,精密零件，掉落精密零件，受拾取的buff，当前层效果，玩家成长难度系数影响
                PickPart(1),
                        //拾取类,医疗能量
                        PickMedicalEnergy(2),
                        //拾取类,地牢专有道具，对应下面10001~10004
                        PickItem(3),

                        //拾取类,buff,战力强化
                        PickBuff(4),
                        //拾取类，补给箱，稀有补给箱
                        PickSupplyBox(5),
                        //拾取类，旧箱子
                        PickOldBox(6),
                        //拾取类,杀死小怪对应打开类型
                        PickWhenKillMonster(7)
                        //拾取类,地牢专有道具，制导炸弹
        PickBomb(10001),
        //拾取类,地牢专有道具，兴奋剂
        PickDope(10002),
        //拾取类,地牢专有道具，补给箱钥匙
        PickRareSupplyBoxKey(10003),
        //拾取类,地牢专有道具，急救包，使用后战斗效果不产生伤兵，当前实现是如果携带此道具不执行伤兵运算逻辑，按照客户端战斗引擎战斗结果只执行奖励结算
        PickAidBox(10004),
        //拾取类
        PickBossBomb(10005),*/
                case PickPart:
                case PickMedicalEnergy:
                case PickItem:
                case PickBuff:
                case PickSupplyBox:
                case PickOldBox:
                case PickDope:
                case PickBomb:
                case PickBossBomb:
                case PickRareSupplyBoxKey:
                case PickAidBox:
                    cellData = getPickCellObject(userActivity.getUserId(), userActivity.getActivityId(), userActivity.getPeriod(), cellConf.getCellId(), 1, cellConf.getGid(), cellConf.getLevel(), CellState.Opened.getValue());
                    break;
                case Shop:
                    cellData = getShopCellObject(cellConf.getCellId(), cellConf.getGid(), cellConf.getLevel(), 1, cellConf.getCellType(), CellState.Opened.getValue());
                    break;
                case TitanShop:
                    cellData = getTitanShopCellObject(cellConf.getCellId(), cellConf.getGid(), cellConf.getLevel(), 1, cellConf.getCellType(), CellState.Opened.getValue());
                    break;
                /*case PickBuff:
                    long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(cellConf.getGid(), cellConf.getLevel());
                    DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferGid);
                    List<String> buffIds = genCellBuffs(cellConf.getGid(), cellConf.getLevel());
                    //对buffId进行拼接
                    String otherInfos = String.join(";", buffIds);
                    cellData = new DungeonExplorerCellObject(cellConf.getCellId(), 1, cellConf.getCellType(), cellConf.getGid(),
                            cellConf.getLevel(), cellConf.getCnt(), otherInfos, DungeonExplorerCellObject.CellState.Opened.getValue());*/
                default:
                    cellData = new DungeonExplorerCellObject(cellConf.getCellId(), 1, cellConf.getCellType(), cellConf.getGid(), cellConf.getLevel(), cellConf.getCnt(), "", CellState.Opened.getValue());
                    break;
            }
            originDataMap.put(cellData.getId(), cellData);
            LoggerService.debug("CellMap size:{}", originDataMap.size());
        }

        // 将用户分层数据进行存储
        UserDungeonExplorerLayerData layerData = new UserDungeonExplorerLayerData(userActivity.getUserId());
        layerData.setCellDataMap(originDataMap);
        this.storageManager.delete(layerData);
        this.storageManager.create(layerData);
        //将大于1层的数据重置的玩家活动数据更新
        if (userActivity.getLayers() > 1) {
            updateUserActivity(userActivity);
            return layerData;
        }


        return layerData;
    }

    private void returnCellsToMap(List<Integer> keyCellList, HashMap<Integer, DungeonExplorerCellObject> originDataMap) {
        for (Integer id : keyCellList) {
            originDataMap.put(id, null);
        }
    }

    private void removeAdjacentCells(List<Integer> keyCellList, HashMap<Integer, DungeonExplorerCellObject> originDataMap, Integer cellEntranceId) {
        int entranceX = DungeonExplorerActivityManager.idToX(cellEntranceId);
        int entranceY = DungeonExplorerActivityManager.idToY(cellEntranceId);
        for (int xIndex = entranceX - 1; xIndex <= entranceX + 1; xIndex++) {
            if (xIndex < 0 || xIndex >= xWidth) {
                continue;
            }
            for (int yIndex = entranceY - 1; yIndex <= entranceY + 1; yIndex++) {
                if (yIndex < 0 || yIndex >= yWidth) {
                    continue;
                }
                int closeId = DungeonExplorerActivityManager.getIdByXy(xIndex, yIndex);
                if (originDataMap.containsKey(closeId) && cellEntranceId != closeId) {
                    originDataMap.remove(closeId);
                    keyCellList.add(closeId);
                }
            }
        }
    }

    /**
     * 清空玩家的地牢物品记录
     */
    private void cleatUserDungeonExplorerItemLog(long userId) {
        String sql = "delete from user_dungeon_explorer_item_log where user_id =?";
        JdbcDBTool dbTool = this.storageManager.getDbTool();
        dbTool.executeUpdate(sql, new Object[]{userId});
    }

    public HashMap<Integer, DungeonExplorerCellObject> initMapCell(List<Integer> cellKeyList) {
        HashMap<Integer, DungeonExplorerCellObject> cellMap = Maps.newHashMap();
        for (int x = 0; x < xWidth; x++) {
            for (int y = 0; y < yWidth; y++) {
                int id = DungeonExplorerActivityManager.getIdByXy(x, y);
                if (x == 0 || y == 0 || x == xWidth - 1 || y == yWidth - 1) {
                    cellKeyList.add(id);
                }

                cellMap.put(id, null);
            }
        }
        return cellMap;
    }

    public UserDungeonExplorerLayerData getUserLayerData(long userId) {
        return this.storageManager.getCross(UserDungeonExplorerLayerData.class, userId);
    }

    private void genDataIntoLayer(UserDungeonExplorerActivity userActivity, Map<Integer, DungeonExplorerCellObject> cellObjectMap,
                                  DungeonExplorerMapCreateConf mapConf) {
        List<DungeonExplorerCellObject> cellObjects = Lists.newArrayList();
        UserDungeonArmy userDungeonArmy = getUserDungeonArmy(userActivity.getUserId());
        if (userDungeonArmy != null && userDungeonArmy.getIsHaveZombieSoldier() == 1) {
            //随机丧尸怪
            genDungeonZombieMonster(mapConf, cellObjects);
        }
        //随机怪物
        genDungeonMonster(mapConf, cellObjects);
        //随机商店
        genDungeonShop(mapConf, cellObjects);
        //随机泰坦商店物品
        genDungeonTitanShop(mapConf, cellObjects);
        //随机拾取
        genDungeonPicks(userActivity.getUserId(), userActivity.getActivityId(), userActivity.getPeriod(), mapConf, cellObjects);
        //随机建筑
        genDungeonBuildingMonster(mapConf, cellObjects);

        //分布24个格子的数据
        setCellObjIntoLayerMap(userActivity.getLayers(), cellObjectMap, cellObjects);
    }

    private List<DungeonExplorerCellObject> genDungeonBoss(DungeonExplorerMapCreateConf mapConf) {
        List<DungeonExplorerCellObject> cellObjs = Lists.newArrayList();
        DungeonNumWeight bossNum = mapConf.getRandomBossNumFactory().get();
        for (int i = 0; i < bossNum.getNum(); i++) {
            DungeonIdWeight bossId = mapConf.getRandomBossIdFactory().get();
            long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(bossId.getGid(), bossId.getLevel());
            DungeonExplorerMonsterConf bossConf = ConfigManager.getInstance().getDungeonExplorerMonsterConfMap().get(transferGid);
            cellObjs.add(new DungeonExplorerCellObject(0, mapConf.randomCellFloorId(), CellType.Boss.getType(),
                    bossConf.getGid(), bossConf.getLevel(), bossConf.getCount(), "", CellState.Normal.getValue()));
        }

        if (cellObjs.size() == 0) {
            LoggerService.error("Dungeon generate boss has no boos appear, layer lv:{}", mapConf.getFloor());
            cellObjs.add(new DungeonExplorerCellObject(0, mapConf.randomCellFloorId(), CellType.None.getType(),
                    -1, -1, -1, "", CellState.Normal.getValue()));
        }

        return cellObjs;
    }

    private void genDungeonMonster(DungeonExplorerMapCreateConf mapConf, List<DungeonExplorerCellObject> cellObjects) {
        DungeonNumWeight monsterNum = mapConf.getRandomMonsterNumFactory().get();
        for (int i = 0; i < monsterNum.getNum(); i++) {
            DungeonIdWeight monsterId = mapConf.getRandomMonsterIdFactory().get();
            long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(monsterId.getGid(), monsterId.getLevel());

            DungeonExplorerMonsterConf monsterConf = ConfigManager.getInstance().getDungeonExplorerMonsterConfMap().get(transferGid);
            monsterConf = getFinalDungeonExplorerMonsterConf(monsterId, monsterConf);
            cellObjects.add(new DungeonExplorerCellObject(0, mapConf.randomCellFloorId(), CellType.Monster.getType(),
                    monsterConf.getGid(), monsterConf.getLevel(), monsterConf.getCount(), "", CellState.Normal.getValue()));
        }
    }

    private void genDungeonZombieMonster(DungeonExplorerMapCreateConf mapConf, List<DungeonExplorerCellObject> cellObjects) {
        if (!mapConf.getRandomZombieMonsterNumFactory().isEmpty()) {
            DungeonNumWeight zombieMonsterNum = mapConf.getRandomZombieMonsterNumFactory().get();
            for (int i = 0; i < zombieMonsterNum.getNum(); i++) {
                DungeonIdWeight zombileMonsterId = mapConf.getRandomZombieMonsterIdFactory().get();
                long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(zombileMonsterId.getGid(), zombileMonsterId.getLevel());

                DungeonExplorerMonsterConf monsterConf = ConfigManager.getInstance().getDungeonExplorerMonsterConfMap().get(transferGid);
                monsterConf = getFinalDungeonExplorerMonsterConf(zombileMonsterId, monsterConf);
                cellObjects.add(new DungeonExplorerCellObject(0, mapConf.randomCellFloorId(), CellType.ZombieOnlyAllowZombieSoldierAttack.getType(),
                        monsterConf.getGid(), monsterConf.getLevel(), monsterConf.getCount(), "", CellState.Normal.getValue()));
            }
        }
    }

    private DungeonExplorerMonsterConf getFinalDungeonExplorerMonsterConf(DungeonIdWeight monsterId, DungeonExplorerMonsterConf monsterConf) {
        long transferGid;
        if (monsterConf == null) {
            for (int level = 0; level < 100; level++) {
                transferGid = DungeonExplorerItemConf.transferItemIdByLevel(monsterId.getGid(), level);
                monsterConf = ConfigManager.getInstance().getDungeonExplorerMonsterConfMap().get(transferGid);
                if (monsterConf != null) {
                    break;
                }
            }
            if (monsterConf == null) {
                LoggerService.debug("The mapCreate conf fatal error, the monster {} planner's monster level {} not exists in monster conf", monsterId.getGid(), monsterId.getLevel() + 1);
            }
        }
        return monsterConf;
    }

    private void genDungeonPicks(long userId, long activityId, int period, DungeonExplorerMapCreateConf mapConf, List<DungeonExplorerCellObject> cellObjects) {
        if (!mapConf.getRandomPick1NumFactory().isEmpty()) {
            DungeonNumWeight pick1Num = mapConf.getRandomPick1NumFactory().get();
            RandomElementFactory<DungeonIdWeight> pick1IdFactory = mapConf.getRandomPick1IdFactory();
            genPickItemCellObject(userId, activityId, period, mapConf, cellObjects, pick1Num, pick1IdFactory);
        }

        if (!mapConf.getRandomPick2NumFactory().isEmpty()) {
            DungeonNumWeight pick2Num = mapConf.getRandomPick2NumFactory().get();
            RandomElementFactory<DungeonIdWeight> pick2IdFactory = mapConf.getRandomPick2IdFactory();
            genPickItemCellObject(userId, activityId, period, mapConf, cellObjects, pick2Num, pick2IdFactory);
        }

        if (!mapConf.getRandomPick3NumFactory().isEmpty()) {
            DungeonNumWeight pick3Num = mapConf.getRandomPick3NumFactory().get();
            RandomElementFactory<DungeonIdWeight> pick3IdFactory = mapConf.getRandomPick3IdFactory();
            genPickItemCellObject(userId, activityId, period, mapConf, cellObjects, pick3Num, pick3IdFactory);
        }

        if (!mapConf.getRandomPick4NumFactory().isEmpty()) {
            DungeonNumWeight pick4Num = mapConf.getRandomPick4NumFactory().get();
            RandomElementFactory<DungeonIdWeight> pick4IdFactory = mapConf.getRandomPick4IdFactory();
            genPickItemCellObject(userId, activityId, period, mapConf, cellObjects, pick4Num, pick4IdFactory);
        }

        if (!mapConf.getRandomPick5NumFactory().isEmpty()) {
            DungeonNumWeight pick5Num = mapConf.getRandomPick5NumFactory().get();
            RandomElementFactory<DungeonIdWeight> pick5IdFactory = mapConf.getRandomPick5IdFactory();
            genPickItemCellObject(userId, activityId, period, mapConf, cellObjects, pick5Num, pick5IdFactory);
        }

        if (!mapConf.getRandomPick6NumFactory().isEmpty()) {
            DungeonNumWeight pick6Num = mapConf.getRandomPick6NumFactory().get();
            RandomElementFactory<DungeonIdWeight> pick6IdFactory = mapConf.getRandomPick6IdFactory();
            genPickItemCellObject(userId, activityId, period, mapConf, cellObjects, pick6Num, pick6IdFactory);
        }

        if (!mapConf.getRandomPick7NumFactory().isEmpty()) {
            DungeonNumWeight pick7Num = mapConf.getRandomPick7NumFactory().get();
            RandomElementFactory<DungeonIdWeight> pick7IdFactory = mapConf.getRandomPick7IdFactory();
            genPickItemCellObject(userId, activityId, period, mapConf, cellObjects, pick7Num, pick7IdFactory);
        }
    }

    private void genDungeonBuildingMonster(DungeonExplorerMapCreateConf mapConf, List<DungeonExplorerCellObject> cellObjects) {
        DungeonNumWeight buildingNum = mapConf.getRandomBuildingNumFactory().get();
        for (int i = 0; i < buildingNum.getNum(); i++) {
            DungeonIdWeight buildingId = mapConf.getRandomBuildingIdFactory().get();
            long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(buildingId.getGid(), buildingId.getLevel());
            DungeonExplorerMonsterConf buildingConf = ConfigManager.getInstance().getDungeonExplorerMonsterConfMap().get(transferGid);
            buildingConf = getFinalDungeonExplorerMonsterConf(buildingId, buildingConf);
            cellObjects.add(new DungeonExplorerCellObject(0, mapConf.randomCellFloorId(), CellType.Building.getType(),
                    buildingConf.getGid(), buildingConf.getLevel(), buildingConf.getCount(), "", CellState.Normal.getValue()));
        }
    }

    private void genDungeonShop(DungeonExplorerMapCreateConf mapConf, List<DungeonExplorerCellObject> cellObjects) {
        DungeonNumWeight shopNum = mapConf.getRandomShopNumFactory().get();
        for (int i = 0; i < shopNum.getNum(); i++) {
            DungeonIdWeight shopId = mapConf.getRandomShopIdFactory().get();
            DungeonExplorerCellObject cellObj = getShopCellObject(0, shopId.getGid(), shopId.getLevel(), mapConf.randomCellFloorId(), CellType.Shop.getType(), CellState.Normal.getValue());
            cellObjects.add(cellObj);
        }
    }

    /**
     * 生成商店的代码单独出来
     *
     * @param gid
     * @param level
     * @param floorId
     * @return
     */
    private DungeonExplorerCellObject getShopCellObject(int cellId, int gid, int level, int floorId, int cellType, byte cellState) {
        long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(gid, level);
        DungeonExplorerShopConf shopConf = ConfigManager.getInstance().getDungeonExplorerShopConfMap().get(transferGid);
        DungeonNumWeight shopItemNum = shopConf.getRandomShopNumFactory().get();
        String dataStr = randomShopItems(shopConf, shopItemNum);
        return new DungeonExplorerCellObject(cellId, floorId, cellType, shopConf.getGid(), shopConf.getLevel(), shopConf.getCount(), dataStr, cellState);
    }

    /**
     * 生成泰坦商店
     *
     * @param gid
     * @param level
     * @param floorId
     * @param cellType
     * @param cellState
     * @return
     */
    private DungeonExplorerCellObject getTitanShopCellObject(int cellId, int gid, int level, int floorId, int cellType, byte cellState) {
        long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(gid, level);
        DungeonExplorerShopConf shopConf = ConfigManager.getInstance().getDungeonExplorerTitanShopMap().get(transferGid);
        DungeonNumWeight shopItemNum = shopConf.getRandomShopNumFactory().get();
        String dataStr = randomShopItems(shopConf, shopItemNum);
        return new DungeonExplorerCellObject(cellId, floorId, cellType, shopConf.getGid(), shopConf.getLevel(), shopConf.getCount(), dataStr, cellState);
    }

    private void genDungeonTitanShop(DungeonExplorerMapCreateConf mapConf, List<DungeonExplorerCellObject> cellObjects) {
        DungeonNumWeight titanShopNum = mapConf.getRandomTitanShopNumFactory().get();
        for (int i = 0; i < titanShopNum.getNum(); i++) {
            DungeonIdWeight titanShopId = mapConf.getRandomTitanShopIdFactory().get();
            DungeonExplorerCellObject cellObj = getTitanShopCellObject(0, titanShopId.getGid(), titanShopId.getLevel(), mapConf.randomCellFloorId(),
                    CellType.TitanShop.getType(), CellState.Normal.getValue());
            cellObjects.add(cellObj);
        }
    }

    private void setCellObjIntoLayerMap(int layer, Map<Integer, DungeonExplorerCellObject> cellObjectMap, List<DungeonExplorerCellObject> cellObjects) {
        List<Integer> idList = Lists.newArrayList();
        idList.addAll(cellObjectMap.keySet());
        Collections.shuffle(idList);
        int emptyCellIdListSize = idList.size();
        int cellListSize = cellObjects.size();
        for (int i = 0; i < emptyCellIdListSize; i++) {
            DungeonExplorerCellObject cellObj = null;
            // 对空格子进行初始化,格子分完就设置为空格子
            if (i > cellListSize - 1) {
                DungeonExplorerMapCreateConf mapCreateConf = ConfigManager.getInstance().getDungeonExplorerMapCreateConfMap().get(layer);
                cellObj = new DungeonExplorerCellObject(idList.get(i), mapCreateConf.getRandomFloorTile(), -1, 0, 0, 0, "",
                        CellState.Normal.getValue());
                // 将格子进行位置设定
            } else {
                cellObj = cellObjects.get(i);
                cellObj.setId(idList.get(i));
            }
            cellObjectMap.put(cellObj.getId(), cellObj);
        }
    }

    private String randomShopItems(DungeonExplorerShopConf shopConf, DungeonNumWeight shopItemNum) {
        List<DungeonIdWeight> tempDungeonIdWeights = Lists.newArrayList();
        tempDungeonIdWeights.addAll(shopConf.getShopIdWeights());
        List<DungeonExplorerShopItemData> shopItemDatas = Lists.newArrayList();
        for (int numIndex = 0; numIndex < shopItemNum.getNum(); numIndex++) {
            if (numIndex == 0) {
                randomShopItemsAndChangePool(shopConf.getRandomShopIdFactory(), tempDungeonIdWeights, shopItemDatas, shopConf);
            } else {
                RandomElementFactory<DungeonIdWeight> otherRandonIdFactory = new RandomElementFactory<>();
                for (int idIndex = 0; idIndex < tempDungeonIdWeights.size(); idIndex++) {
                    DungeonIdWeight idWeight = tempDungeonIdWeights.get(idIndex);
                    otherRandonIdFactory.add(idWeight, idWeight.getWeight());
                }
                randomShopItemsAndChangePool(otherRandonIdFactory, tempDungeonIdWeights, shopItemDatas, shopConf);
            }
        }
        Collections.shuffle(shopItemDatas);
        int discountSize = shopConf.getDiscounts().size();
        for (int discountIndex = 0; discountIndex < discountSize; discountIndex++) {
            if (discountIndex >= discountSize) {
                break;
            } else {
                DungeonExplorerShopItemData shopItemData = shopItemDatas.get(discountIndex);
                if (shopItemData != null) {
                    shopItemData.setDiscount(shopConf.getDiscounts().get(discountIndex));
                } else {
                    break;
                }
            }
        }
        return DungeonExplorerCellObject.genShopItemStr(shopItemDatas);
    }

    private void randomShopItemsAndChangePool(RandomElementFactory<DungeonIdWeight> idFactory, List<DungeonIdWeight> tempDungeonIdWeights, List<DungeonExplorerShopItemData> shopItemDatas, DungeonExplorerShopConf shopConf) {
        if (idFactory.isEmpty()) {
            LoggerService.error("Dungeon :The planner's config has no Shop Item to random, returned! ");
            return;
        }
        DungeonIdWeight itemId = idFactory.get();
        DungeonExplorerShopItemData shopItemData = new DungeonExplorerShopItemData();
        shopItemData.setGid(itemId.getGid());
        shopItemData.setLevel(itemId.getLevel());
        shopItemData.setCount(itemId.getCount());
        shopItemData.setBuyNum(0);
        shopItemData.setEachPrice(shopConf.getPrices().size() > 0 ?shopConf.getPirceByIndex(itemId.getIndex()) : 100d);
        if(itemId.getActualEachNum() > 1){
            shopItemData.setActualEachNum(itemId.getActualEachNum());
        }else{
            shopItemData.setActualEachNum(1);
        }
        shopItemDatas.add(shopItemData);
        tempDungeonIdWeights.remove(itemId);
    }

    private void randomBuffIdLvAndChangePool(RandomElementFactory<DungeonIdWeight> idFactory, Map<Long, DungeonIdWeight> weightMap, List<String> buffIds) {
        if (idFactory.isEmpty()) {
            LoggerService.error("Dungeon :The planner's config has no Buff to random, returned! ");
            return;
        }
        DungeonIdWeight itemId = idFactory.get();
        buffIds.add(String.valueOf(itemId.getGid()));
        buffIds.add(String.valueOf(itemId.getLevel()));
        weightMap.remove(key(itemId.getGid(), itemId.getLevel()));
    }

    private void randomSupplyBoxItemAndChangePool(RandomElementFactory<DungeonIdWeight> idFactory, List<DungeonIdWeight> tempDungeonIdWeights, List<Integer> res) {
        if (idFactory.isEmpty()) {
            LoggerService.error("Dungeon :The planner's config has no Item to random, returned! ");
            return;
        }
        DungeonIdWeight itemId = idFactory.get();
        res.add(itemId.getGid());
        res.add(itemId.getLevel());
        res.add(itemId.getCount());
        tempDungeonIdWeights.remove(itemId);
    }

    private void genPickItemCellObject(long userId, long activityId, int period, DungeonExplorerMapCreateConf mapConf, List<DungeonExplorerCellObject> cellObjects, DungeonNumWeight pickNum, RandomElementFactory<DungeonIdWeight> pickIdRandonmFactory) {
        for (int i = 0; i < pickNum.getNum(); i++) {
            DungeonIdWeight itemId = pickIdRandonmFactory.get();
            DungeonExplorerCellObject cellObj = getPickCellObject(userId, activityId, period, 0, mapConf.getRandomFloorTile(), itemId.getGid(), itemId.getLevel(), CellState.Normal.getValue());
            cellObjects.add(cellObj);
        }
    }

    /**
     * 根据原型生产格子数据
     *
     * @param floorId
     * @param gid
     * @param level
     * @param cellState
     * @return
     */
    private DungeonExplorerCellObject getPickCellObject(long userId, long activityId, int period, int cellId, int floorId, int gid, int level, byte cellState) {
        long transferItemId = DungeonExplorerItemConf.transferItemIdByLevel(gid, level);
        DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferItemId);
        CellType cellType = CellType.getCellTypeByTwoOriginalValue(itemConf.getType(), itemConf.getSubType());
        //针对掉落是buff类型的物品进行存储掉落的buffIds
        List<String> buffIds = Lists.newArrayList();
        if (cellType == CellType.PickBuff) {
            List<Reward> userBuffs = getUserBuffs(userId, activityId, period);
            buffIds = genCellBuffs(gid, level, userBuffs);
            log(userId, "getPickCellObject", String.join(";", buffIds), RewardUtil.toList(userBuffs));
        }
        //对buffId进行拼接
        String otherInfos = String.join(";", buffIds);
        int pickGoodsNum = 1;
        //对于零件掉落内容使用具体配置的数目进行个数的替换
        if (cellType == CellType.PickPart) {
            pickGoodsNum = itemConf.getEffectValue().get(0);
        }
        return new DungeonExplorerCellObject(cellId, floorId, cellType.getType(), itemConf.getGid(), itemConf.getLevel(), pickGoodsNum, otherInfos, cellState);
    }

    public List<ViewBuffData> genMedialWithBuff(DungeonExplorerItemConf itemConf) {
        List<ViewBuffData> canChooseThings = Lists.newArrayList();
        ViewBuffData viewBuffData = new ViewBuffData();
        viewBuffData.gid = itemConf.getGid();
        viewBuffData.level = itemConf.getLevel();
        viewBuffData.num = 1;
        viewBuffData.effect = Lists.newArrayList();
        viewBuffData.effect.add(itemConf.getGid());
        viewBuffData.effect.add(itemConf.getEffectValue().get(0));
        viewBuffData.icon = itemConf.getIconId();
        canChooseThings.add(viewBuffData);
        int buffSize = itemConf.getEffectValue().size();
        if (buffSize >= 3) {
            for (int index = 1; index < buffSize; index += 2) {
                int buffGid = itemConf.getEffectValue().get(index);
                int buffLevel = ConfUtil.getDataLevel(itemConf.getEffectValue().get(index + 1));
                long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(buffGid, buffLevel);
                DungeonExplorerBuffConf buffConf = ConfigManager.getInstance().getDungeonExplorerBuffConfMap().get(transferGid);
                if (buffConf == null) {
                    LoggerService.error("This  buff config not exists:id={},lv={}", buffGid, buffLevel);
                    throw new IllegalArgumentException("This  buff config not exists:id,lv" + buffGid + "," + buffLevel);
                }
                viewBuffData = new ViewBuffData();
                viewBuffData.gid = buffConf.getGid();
                viewBuffData.level = buffConf.getLevel();
                viewBuffData.num = 1;
                viewBuffData.effect = buffConf.getEffectShow();
                viewBuffData.icon = buffConf.getIcon();
                viewBuffData.weight = buffConf.getWeight();
                canChooseThings.add(viewBuffData);
            }
        }
        return canChooseThings;
    }

    private Long key(int val1, int val2) {
        return val1 * 1000L + val2;
    }

    public int sum(List<Reward> userBuffs, int buffId) {
        return sum(userBuffs, buffId, 0);
    }

    // 现有的拾荒者和掠夺者的总效果值
    public int sum(List<Reward> userBuffs, int buffId, int effectId) {
        return userBuffs.stream().filter(buff -> buff.getId() == buffId).mapToInt(buff -> {
            Long transferBuffId = DungeonExplorerItemConf.transferItemIdByLevel(buff.getId(), buff.getLevel());
            DungeonExplorerBuffConf buffConf = ConfigManager.getInstance().getDungeonExplorerBuffConfMap().get(transferBuffId);
            Map<Integer, Integer> effectMap = GameUtility.convertIntListToMap(buffConf.getEffectGidAndValues());
            int sum = 0;
            for (Entry<Integer, Integer> effect : effectMap.entrySet()) {
                if (effectId > 0 && effectId != effect.getKey()) {
                    continue;
                }
                // 没有指定effectId时, 则计算全部effect
                sum += buffConf.getEffectGidAndValues().get(1);
            }
            return sum * buff.getCount();
        }).sum();
    }

    private boolean isMax(List<Reward> userBuffs, int buffId, int rateMax) {
        return sum(userBuffs, buffId) >= rateMax;
    }

    private List<String> genCellBuffs(int gid, int level, List<Reward> userBuffs) {
        List<String> buffIds = Lists.newArrayList();
        long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(gid, level);
        DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferGid);
        Map<Long, DungeonIdWeight> weightMap = Maps.newHashMap();
        List<DungeonIdWeight> finalIdWeights = getIdWeightByLevel(itemConf, level);
        finalIdWeights.forEach(dungeonIdWeight -> weightMap.put(key(dungeonIdWeight.getGid(), dungeonIdWeight.getLevel()), dungeonIdWeight));
        GlobalConf.instance.getPartBuffRateMaxMap().forEach((buffId, rateMax) -> {
            if (isMax(userBuffs, buffId, rateMax)) {
                weightMap.values().stream()
                        .filter(buff -> buff.getGid() == buffId)
                        .collect(Collectors.toList())
                        .forEach(buff -> {
                            weightMap.remove(key(buff.getGid(), buff.getLevel()));
                            LoggerService.debug("remove cell buff {}, {}", buffId, GameUtility.convertListToString(weightMap.keySet()));
                        });
            }
        });
        DungeonNumWeight buffNum = itemConf.getNumRandomFac().get();
        for (int x = 0; x < buffNum.getNum(); x++) {
            if (x == 0) {
                RandomElementFactory<DungeonIdWeight> idFactory = getRandonFacByLevel(itemConf, level);
                DungeonIdWeight itemId = null;
                for (int i = 0; i <= 99; i++) {
                    itemId = idFactory.get();
                    int rateMax = GlobalConf.instance.getPartBuffRateMax(itemId.getGid());
                    if (rateMax <= 0) {
                        break;
                    }
                    if (isMax(userBuffs, itemId.getGid(), rateMax)) {
                        weightMap.remove(key(itemId.getGid(), itemId.getLevel()));
                        continue;
                    }
                    break;
                }
                if (itemId != null) {
                    buffIds.add(String.valueOf(itemId.getGid()));
                    buffIds.add(String.valueOf(itemId.getLevel()));
                    weightMap.remove(key(itemId.getGid(), itemId.getLevel()));
                }
            } else {
                RandomElementFactory<DungeonIdWeight> otherRandonIdFactory = new RandomElementFactory<>();
                for (DungeonIdWeight idWeight : weightMap.values()) {
                    int rateMax = GlobalConf.instance.getPartBuffRateMax(idWeight.getGid());
                    if (rateMax > 0 && isMax(userBuffs, idWeight.getGid(), rateMax)) {
                        continue;
                    }
                    otherRandonIdFactory.add(idWeight, idWeight.getWeight());
                }
                randomBuffIdLvAndChangePool(otherRandonIdFactory, weightMap, buffIds);
            }
        }
        return buffIds;
    }

    public List<String> showCellRollRate(int gid, int level) {
        long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(gid, level);
        DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferGid);
        Map<Long, DungeonIdWeight> weightMap = Maps.newHashMap();
        List<DungeonIdWeight> finalIdWeights = getIdWeightByLevel(itemConf, level);
        Map<Integer, Integer> showRateMap = Maps.newHashMap();
        finalIdWeights.forEach(finalIdWeight -> {
            long transferBuffGid = DungeonExplorerItemConf.transferItemIdByLevel(finalIdWeight.getGid(),  finalIdWeight.getLevel());
            DungeonExplorerBuffConf buffConf = ConfigManager.getInstance().getDungeonExplorerBuffConfMap().get(transferBuffGid);
            if (buffConf != null) {
                showRateMap.put(buffConf.getWeight(), finalIdWeight.getWeight() + showRateMap.getOrDefault(buffConf.getWeight(), 0));
            }
        });
        List<String> showRateList = Lists.newArrayList();
        int sum = showRateMap.values().stream().reduce(0, Integer::sum);
        DecimalFormat df = new DecimalFormat("0.000");
        for (Entry<Integer, Integer> rate : showRateMap.entrySet()) {
            showRateList.add(rate.getKey().toString());
            showRateList.add(df.format(rate.getValue() * 1.0d / sum));
        }
        return showRateList;
    }

    private RandomElementFactory<DungeonIdWeight> getRandonFacByLevel(DungeonExplorerItemConf itemConf, int level) {
        int finalLevel = level + 1;
        switch (finalLevel) {
            case 1:
                return itemConf.getEnhanceRandomFac1();
            case 2:
                return itemConf.getEnhanceRandomFac2();
            case 3:
                return itemConf.getEnhanceRandomFac3();
            case 4:
                return itemConf.getEnhanceRandomFac4();
            case 5:
                return itemConf.getEnhanceRandomFac5();
            case 6:
                return itemConf.getEnhanceRandomFac6();
            case 7:
                return itemConf.getEnhanceRandomFac7();
            case 8:
                return itemConf.getEnhanceRandomFac8();
            case 11:
                return itemConf.getEnhanceRandomFac11();
            case 12:
                return itemConf.getEnhanceRandomFac12();
            default:
                return itemConf.getEnhanceRandomFac1();
        }
    }

    private List<DungeonIdWeight> getIdWeightByLevel(DungeonExplorerItemConf itemConf, int level) {
        int finalLevel = level + 1;
        switch (finalLevel) {
            case 1:
                return itemConf.getEnhanceWeights1();
            case 2:
                return itemConf.getEnhanceWeights2();
            case 3:
                return itemConf.getEnhanceWeights3();
            case 4:
                return itemConf.getEnhanceWeights4();
            case 5:
                return itemConf.getEnhanceWeights5();
            case 6:
                return itemConf.getEnhanceWeights6();
            case 7:
                return itemConf.getEnhanceWeights7();
            case 8:
                return itemConf.getEnhanceWeights8();
            case 11:
                return itemConf.getEnhanceWeights11();
            case 12:
                return itemConf.getEnhanceWeights12();
            default:
                return itemConf.getEnhanceWeights1();
        }
    }

    public void openDungeonCell(DungeonExplorerCellObject cellObj, UserDungeonExplorerLayerData layerData) {
        if (cellObj.getType() == CellType.None.getType()) {
            cellObj.setState(CellState.Complete.getValue());
            updateUserLayerData(layerData);
        } else {
            cellObj.setState(CellState.Opened.getValue());
            layerData.getCellDataMap().put(cellObj.getId(), cellObj);
            updateUserLayerData(layerData);
        }
    }

    public List<Integer> pickUpPart(UserDungeonExplorerActivity userActivity, UserDungeonExplorerLayerData layerData, DungeonExplorerCellObject cellObj) {
        List<Integer> res = Lists.newArrayList();
        DungeonExplorerPlayerGrowConf playerGrowConf = ConfigManager.getInstance().getDungeonExplorerPlayerGrowConfMap().get(userActivity.getMainCityLevel());
        Assertion.isTrue(playerGrowConf != null, "This level's playerGrow need config by planner, plz connect them");
        List<Reward> userBuffs = getUserBuffs(userActivity.getUserId(), userActivity.getActivityId(), userActivity.getPeriod());
        int addPartNum = (int) Math.ceil((cellObj.getCount() * playerGrowConf.getComponentsRatio()) / 1000d * userActivity.getPickPartBuffEffectRate(DungeonExplorerEffectType.PickUpPartUpRate.id(), userBuffs));
        /*int oldPartNum = userActivity.getPartNum();*/
        userActivity.setPartNum(userActivity.getPartNum() + addPartNum);
        res.add(userActivity.getPartNum());
        res.add(addPartNum);
        /*LoggerService.debug("Dungeon Explorer cal buff: common pick part: uid={}, gid={}, totalNum={},with buff effect buffect  {},  the base part value is" +
                        "{}, player grow ComponentsRatio is {} , buffeffect rate {},oldNum:{}, addPartNum:{},newNum:{}"
                , userActivity.getUserId(), DungeonExplorerItemConf.partGid, userActivity.getPartNum(),
                DungeonExplorerEffectType.PickUpPartUpRate.id(), cellObj.getCount(), playerGrowConf.getComponentsRatio(),
                userActivity.getBuffEffectRate(DungeonExplorerEffectType.PickUpPartUpRate.id()), oldPartNum, addPartNum, userActivity.getPartNum());*/
        //更新格子状态为已经拾取
        cellObj.setState(CellState.Complete.getValue());
        layerData.getCellDataMap().put(cellObj.getId(), cellObj);
        updateUserActivity(userActivity);
        updateUserLayerData(layerData);
        //刷新跨服排行榜数据
        if (userActivity.getPartNum() > 0) {
            DungeonExplorerActivityManager.instance.refreshDungeonExplorerGlobalScoreToCross(userActivity.getUserId(), userActivity.getPartNum());
        }
        return res;
    }

    public void dealEmptyCellData(UserDungeonExplorerLayerData layerData, DungeonExplorerCellObject cellObj) {
        cellObj.setState(CellState.Complete.getValue());
        layerData.getCellDataMap().put(cellObj.getId(), cellObj);
        updateUserLayerData(layerData);
    }

    public void pickUpMedical(UserDungeonExplorerActivity userActivity, UserDungeonExplorerLayerData layerData, DungeonExplorerCellObject cellObj, int chooseGid, int chooseLv) {
        UserDungeonArmy userDungeonArmy = null;
        long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(cellObj.getGid(), cellObj.getLevel());
        DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferGid);
        if (chooseGid == cellObj.getGid() && chooseLv == cellObj.getLevel()) {
            userDungeonArmy = recoverArmyWithMedical(userActivity, cellObj, itemConf);
            //更新格子状态为已经拾取
            cellObj.setState(CellState.Complete.getValue());
            updateUserDungeonArmy(userDungeonArmy);
            updateUserLayerData(layerData);
        } else {
            List<ViewBuffData> viewBuffDataList = genMedialWithBuff(itemConf);
            ViewBuffData choosedBuff = null;
            for (ViewBuffData buffData : viewBuffDataList) {
                if (buffData.gid == chooseGid && buffData.level == chooseLv) {
                    choosedBuff = buffData;
                }
            }
            Assertion.isTrue(choosedBuff != null, RPCErrorType.ErrorFrequentOperation, "User %d  has no this buff(gid:%d,lv:%d) in cell, plz refresh layer", userActivity.getUserId(), chooseGid, chooseLv);
            pickUpBuff(userActivity, layerData, cellObj, chooseGid, chooseLv, false);
        }
    }

    private UserDungeonArmy recoverArmyWithMedical(UserDungeonExplorerActivity userActivity, DungeonExplorerCellObject cellObj, DungeonExplorerItemConf itemConf) {
        UserDungeonArmy userDungeonArmy = this.getUserDungeonArmy(userActivity.getUserId());
        long baseSoledierPop = WarriorConfManager.getInstance().getWarriorPopulation(userDungeonArmy.getSoldierMap());
        long baseWoundedPop = WarriorConfManager.getInstance().getWarriorPopulation(userDungeonArmy.getWoundedMap());
        long allBasePop = baseSoledierPop + baseWoundedPop;
        double recoverAllPop = itemConf.getEffectValue().get(0) / 1000d * allBasePop;
        //int woundedPop = WarriorConfManager.getInstance().getWarriorPopulation(userDungeonArmy.getWoundedMap());
        /*LoggerService.debug("dungeon explorer recover soldier by pick Medical Begin:uid={},soldier pop :{}, wounded pop :{} , baserecoverpop:{} ,allPop:{}",
                userDungeonArmy.getUserId(),
                WarriorConfManager.getInstance().getWarriorPopulation(userDungeonArmy.getSoldierMap()),
                WarriorConfManager.getInstance().getWarriorPopulation(userDungeonArmy.getWoundedMap()),
                baseSoledierPop, allBasePop);*/
        //操作伤兵操作数据
        for (Entry<Integer, Integer> wounededEntry : userDungeonArmy.getWoundedMap().entrySet()) {
            if (GlobalType.isZombieSolider(wounededEntry.getKey())) {
                /*LoggerService.debug("dungeon explorer recover soldier by pick Medical :zombie soldier no need: userId:{}, gid :{}", userActivity.getUserId(),
                        wounededEntry.getKey());*/
                continue;
            }
            if (GlobalType.isTitan(wounededEntry.getKey()) || GlobalType.isFighter(wounededEntry.getKey())) {
                continue;
            }
            WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(wounededEntry.getKey());
            int eachSoldierPop = wounededEntry.getValue() * warriorConf.getPopulation();
            double eachWounededMultiBase = eachSoldierPop * recoverAllPop;

            double eachRecoverPop = eachWounededMultiBase / baseWoundedPop;

            int eachRecoverNum = (int) Math.ceil(eachRecoverPop / warriorConf.getPopulation());
            int woundedNum = userDungeonArmy.getWoundedMap().get(wounededEntry.getKey()) != null ? userDungeonArmy.getWoundedMap().get(wounededEntry.getKey()) : 0;
            if (eachRecoverNum >= woundedNum) {
                eachRecoverNum = woundedNum;
            }

            GameUtility.add(userDungeonArmy.getSoldierMap(), wounededEntry.getKey(), eachRecoverNum);
            int calWoundNum = userDungeonArmy.getWoundedMap().get(wounededEntry.getKey());
            userDungeonArmy.getWoundedMap().put(wounededEntry.getKey(), calWoundNum - eachRecoverNum > 0 ? calWoundNum - eachRecoverNum : 0);
        }
        /*long secondPop = WarriorConfManager.getInstance().getWarriorPopulation(userDungeonArmy.getSoldierMap()) +
                WarriorConfManager.getInstance().getWarriorPopulation(userDungeonArmy.getWoundedMap());
        long addedPop = secondPop - allBasePop;
        LoggerService.debug("dungeon explorer recover soldier by pick Medical end:uid={},soldier pop :{}, wounded pop :{} ,oldPop:{} addedPop:{}, " +
                        "finalPop:{}",
                userDungeonArmy.getUserId(),
                WarriorConfManager.getInstance().getWarriorPopulation(userDungeonArmy.getSoldierMap()),
                WarriorConfManager.getInstance().getWarriorPopulation(userDungeonArmy.getWoundedMap()),
                baseWoundedPop, addedPop,
                secondPop);*/
        return userDungeonArmy;
    }

    public List<Integer> pickUpItem(UserDungeonExplorerActivity userActivity, UserDungeonExplorerLayerData layerData, DungeonExplorerCellObject cellObj) {
        List<Integer> res = Lists.newArrayList();
        RewardUtil.combine(userActivity.getItems(), new Reward(cellObj.getGid(), cellObj.getLevel(), cellObj.getCount()));
        //更新格子状态为已经拾取
        cellObj.setState(CellState.Complete.getValue());
        updateUserActivity(userActivity);
        updateUserLayerData(layerData);
        res.add(cellObj.getGid());
        res.add(cellObj.getLevel());
        res.add(cellObj.getCount());
        return res;
    }

    public void pickUpBuff(UserDungeonExplorerActivity userActivity, UserDungeonExplorerLayerData layerData, DungeonExplorerCellObject cellObj, int buffGid, int buffLv, boolean check) {
        ViewBuffData choosedBuff = null;
        if (check) {
            List<ViewBuffData> buffs = cellObj.getBuffDatas();

            for (ViewBuffData buffData : buffs) {
                if (buffData.gid == buffGid && buffData.level == buffLv) {
                    choosedBuff = buffData;
                    break;
                }
            }
            Assertion.isTrue(choosedBuff != null, RPCErrorType.ErrorFrequentOperation, "pick up buff gid is not exists");
        } else {
            choosedBuff = new ViewBuffData();
            choosedBuff.gid = buffGid;
            choosedBuff.level = buffLv;
        }
        //其他buff效果进行存储，添加到玩家当次活动的通用buff中
        RewardUtil.combine(userActivity.getBuffs(), new Reward(choosedBuff.gid, choosedBuff.level, 1));
        long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(choosedBuff.gid, choosedBuff.level);
        DungeonExplorerBuffConf conf = ConfigManager.getInstance().getDungeonExplorerBuffConfMap().get(transferGid);
        /*LoggerService.debug("Dungeon Explorer cal buff: pickBuff : userId {}, buffId:{},buffLv:{}, effectLst:{}",
                userActivity.getUserId(), choosedBuff.gid, choosedBuff.level, conf.toString());*/
        if (conf.getEffectGidAndValues().contains(DungeonExplorerEffectType.IncreaseSoldierRate.id())) {
            //增加士兵数的部分
            increaseSoldierNum(userActivity);
        } else if (conf.getEffectGidAndValues().contains(DungeonExplorerEffectType.IncreaseZombieRate.id())) {
            //增加丧尸兵的数目
            increaseZoobieNum(userActivity);
        }

        /*LoggerService.debug(userActivity.getBuffString());*/

        //将当前格子的buff数据置空
        cellObj.setOtherInfos("");

        if (StringUtils.equals("0", cellObj.getAddOns())) {
            //更新格子状态为已经拾取
            cellObj.setState(CellState.Complete.getValue());
        } else {
            String[] addOns = StringUtils.split(cellObj.getAddOns(), "|");
            //LoggerService.debug("uid {} , replace after pick up gold buff, the replace data :{}", addOns);
            Assertion.isTrue(addOns != null && addOns.length == 2, "uid %d,replace after pick up gold buff, the replace data error  ",
                    userActivity.getUserId());
            cellObj.setGid(Integer.parseInt(addOns[0]));
            cellObj.setLevel(Integer.parseInt(addOns[1]));
            Long transferItemGid = DungeonExplorerItemConf.transferItemIdByLevel(cellObj.getGid(), cellObj.getLevel());
            DungeonExplorerItemConf replaceItemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferItemGid);
            Assertion.isTrue(replaceItemConf != null, "uid %d,replace after pick up gold buff, the replace item %d - %dnot exists.", userActivity.getUserId(),
                    cellObj.getGid(), cellObj.getLevel());
            CellType replaceCellType = CellType.getCellTypeByTwoOriginalValue(replaceItemConf.getType(),
                    replaceItemConf.getSubType());
            cellObj.setType(replaceCellType != null ? replaceCellType.getType() : CellType.None.getType());

            LoggerService.debug("user {}, replace after pick up gold buff, the replace item is {}", userActivity.getUserId(), replaceCellType);

            cellObj.setAddOns("0");
        }
        updateUserActivity(userActivity);

        updateUserLayerData(layerData);

    }

    public void buyShopItem(UserInfo user, UserDungeonExplorerActivity userActivity,
                            List<DungeonExplorerShopItemData> shopItemList, DungeonExplorerShopItemData shopItem,
                            UserDungeonExplorerLayerData layerData, DungeonExplorerCellObject cellObject, int buyNum) {
        int price = 1000;
        if (cellObject.getType() == CellType.TitanShop.getType()) {
            Map<String, Double> priceMap = Maps.newHashMap();
            cellObject.getShopItems().forEach((itemData)->{
                if(itemData.getBuyNum() < itemData.getCount()) {
                    String key = itemData.getGid() + "-" + itemData.getLevel();
                    priceMap.put(key, itemData.getEachPrice());
                }
            });
            price = (int) Math.ceil(priceMap.get(shopItem.getGid()+"-" + shopItem.getLevel()) * (100 - shopItem.getDiscount()) / 100d);
        } else {
            long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(shopItem.getGid(), shopItem.getLevel());
            DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferGid);
            price = (int) Math.ceil(itemConf.getMojos().get(0) * (100 - shopItem.getDiscount()) / 100d);
        }
        int cost = price * buyNum;
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), cost);
        shopItem.setBuyNum(shopItem.getBuyNum() + buyNum);
        if (cellObject.getType() == CellType.TitanShop.getType()) {
            //泰坦购买普通道具
            RewardService.getInstance().giveReward(user, shopItem.getGid(), buyNum* shopItem.getActualEachNum(), shopItem.getLevel() );
        } else {
            //地牢商店购买地牢道具
            Reward receiveItem = new Reward(shopItem.getGid(), shopItem.getLevel(), buyNum );
            RewardUtil.combine(userActivity.getItems(), receiveItem);
        }
        cellObject.setOtherInfos(DungeonExplorerCellObject.genShopItemStr(shopItemList));
        updateUserActivity(userActivity);
        updateUserLayerData(layerData);
    }

    public void increaseSoldierNum(UserDungeonExplorerActivity activity) {
        UserDungeonArmy army = this.getUserDungeonArmy(activity.getUserId());

        for (Map.Entry<Integer, Integer> savedEntry : army.getSavedSoldierMap().entrySet()) {
            if (GlobalType.isTitan(savedEntry.getKey()) || GlobalType.isFighter(savedEntry.getKey())) {
                continue;
            }
            if (!GlobalType.isZombieSolider(savedEntry.getKey())) {
                WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(savedEntry.getKey());
                Integer oldNum = army.getSoldierMap().get(savedEntry.getKey()) != null ? army.getSoldierMap().get(savedEntry.getKey()) : 0;
                Integer oldWoundNum = army.getWoundedMap().get(savedEntry.getKey()) != null ? army.getWoundedMap().get(savedEntry.getKey()) : 0;
                Integer warriorPopulation = warriorConf.getPopulation();
                long targetPopNum = (long) Math.ceil(savedEntry.getValue() * warriorPopulation.longValue() * activity.getBuffEffectRate(DungeonExplorerEffectType.IncreaseSoldierRate.id()));
                long aliveAndWoundPop = (oldNum + oldWoundNum) * warriorPopulation.longValue();
                Long addedPopNum = targetPopNum - aliveAndWoundPop;
                int addSoldierNum = (int) Math.ceil(addedPopNum.doubleValue() / warriorPopulation.doubleValue());
                if (addSoldierNum > 0) {
                    GameUtility.add(army.getSoldierMap(), savedEntry.getKey(), addSoldierNum);
                }

            }
        }
        updateUserDungeonArmy(army);
    }

    public void increaseZoobieNum(UserDungeonExplorerActivity activity) {
        UserDungeonArmy army = this.getUserDungeonArmy(activity.getUserId());
        for (Map.Entry<Integer, Integer> savedEntry : army.getSavedSoldierMap().entrySet()) {
            if (GlobalType.isTitan(savedEntry.getKey()) || GlobalType.isFighter(savedEntry.getKey())) {
                continue;
            }
            if (GlobalType.isZombieSolider(savedEntry.getKey())) {
                WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(savedEntry.getKey());
                Long targetPopNum = (long) Math.ceil(savedEntry.getValue() * warriorConf.getPopulation() * activity.getBuffEffectRate(DungeonExplorerEffectType.IncreaseZombieRate.id()));
                Integer oldNum = army.getSoldierMap().get(savedEntry.getKey()) != null ? army.getSoldierMap().get(savedEntry.getKey()) : 0;
                Integer oldWoundNum = army.getWoundedMap().get(savedEntry.getKey()) != null ? army.getWoundedMap().get(savedEntry.getKey()) : 0;
                Integer warriorPopulation = warriorConf.getPopulation();
                Long aliveAndWoundPop = (oldNum.longValue() + oldWoundNum.longValue()) * warriorPopulation.longValue();
                Long addedPopNum = targetPopNum.longValue() - aliveAndWoundPop.longValue();
                int addSoldierNum = (int) Math.ceil(addedPopNum.doubleValue() / warriorPopulation.doubleValue());
                if (addSoldierNum > 0) {
                    GameUtility.add(army.getSoldierMap(), savedEntry.getKey(), addSoldierNum);
                }
            }
        }
        updateUserDungeonArmy(army);
    }

    public List<Reward> pickUpSupplyBox(UserInfo user, UserDungeonExplorerActivity userActivity, UserDungeonExplorerLayerData layerData, DungeonExplorerCellObject cellObj, boolean useMojo) {
        List<Integer> res = Lists.newArrayList();
        long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(cellObj.getGid(), cellObj.getLevel());
        DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferGid);


        if (itemConf.getMojos().size() == 0 || itemConf.getMojos().get(0) == 0) {
            randomSupplyBoxOpen(res, itemConf);
        } else {
            if (useMojo) {
                int size = itemConf.getMojos().size();
                int needMojo = 400;
                if (userActivity.getUseMojoOpenCellCount() < size) {
                    needMojo = itemConf.getMojos().get(userActivity.getUseMojoOpenCellCount());
                } else {
                    needMojo = itemConf.getMojos().get(size - 1);
                }

                RewardService.getInstance().pay(user, GlobalType.mojo.id(), needMojo);
                userActivity.setUseMojoOpenCellCount(userActivity.getUseMojoOpenCellCount() + 1);
                randomSupplyBoxOpen(res, itemConf);
            } else {
                Reward key = userActivity.getRareSupplyBoxKey();
                Assertion.isTrue(key != null, "The need key is not exists");
                Assertion.isTrue(key.getCount() - 1 >= 0, "the need key count not enough");

                userActivity.decreaseItem(new Reward(key.getId(), key.getLevel(), 1));
                randomSupplyBoxOpen(res, itemConf);
            }
        }
        //发放奖励
        List<Reward> rewards = Lists.newArrayList();
        int resSize = res.size();
        for (int i = 0; i < resSize; i = i + 3) {
            rewards.add(new Reward(res.get(i), res.get(i + 1), res.get(i + 2)));
        }
        //将掉落活动道具的类型格子更新为道具类型和数据
        if (itemConf.getSubType() == DungeonExplorerItemConf.DungeonBoxItemType.ActivityItem.getType() && rewards.size() == 1) {
            Reward activityItem = rewards.get(0);
            replaceCellObjContent(user.getId(), cellObj, activityItem, rewards.size(), getUserBuffs(userActivity.getUserId(), userActivity.getActivityId(), userActivity.getPeriod()));
            //当前活动类型的道具清空不返回
            rewards.clear();
        } else {
            if (rewards.size() > 0) {
                recordItemGetLog(userActivity.getUserId(), rewards);
                RewardService.getInstance().giveRewards(user, rewards);
            }
            cellObj.setState(CellState.Complete.getValue());
        }
        updateUserActivity(userActivity);
        updateUserLayerData(layerData);
        return rewards;
    }

    public List<Reward> pickUpWhenSmallBossDeadBox(UserInfo user, UserDungeonExplorerActivity userActivity, UserDungeonExplorerLayerData layerData, DungeonExplorerCellObject cellObj, DungeonExplorerItemConf itemConf) {
        RewardService.getInstance().giveRewards(user, itemConf.getPickWhenKilledSmallBossRewards());
        cellObj.setState(CellState.Complete.getValue());
        layerData.getCellDataMap().put(cellObj.getId(), cellObj);

        updateUserLayerData(layerData);

        recordItemGetLog(userActivity.getUserId(), itemConf.getPickWhenKilledSmallBossRewards());
        return itemConf.getPickWhenKilledSmallBossRewards();
    }

    private void recordItemGetLog(long userId, List<Reward> rewards) {
        List<UserDungeonExplorerItemLog> itemLogs = this.storageManager.query(UserDungeonExplorerItemLog.class, userId);
        Map<String, UserDungeonExplorerItemLog> logMap = Maps.newHashMap();
        for (UserDungeonExplorerItemLog log : itemLogs) {
            logMap.put(String.format("%s-%s", log.getGid(), log.getLevel()), log);
        }
        for (Reward reward : rewards) {
            UserDungeonExplorerItemLog log = logMap.get(String.format("%s-%s", reward.getId(), reward.getLevel()));
            if (log == null) {
                log = new UserDungeonExplorerItemLog(userId, reward.getId(), reward.getLevel(), reward.getCount());
                logMap.put(String.format("%s-%s", log.getGid(), log.getLevel()), log);
                this.storageManager.create(log);
            } else {
                log.setCount(reward.getCount() + log.getCount());
                updateUserItemLog(log);
            }
        }
    }

    private void randomSupplyBoxOpen(List<Integer> res, DungeonExplorerItemConf itemConf) {
        DungeonNumWeight numWeight = itemConf.getNumRandomFac().get();
        List<DungeonIdWeight> tempDungeonIdWeights = Lists.newArrayList();

        tempDungeonIdWeights.addAll(itemConf.getBoxIdWeights());

        for (int i = 0; i < numWeight.getNum(); i++) {
            if (i == 0) {
                randomSupplyBoxItemAndChangePool(itemConf.getIdRandomFac(), tempDungeonIdWeights, res);
            } else {
                RandomElementFactory<DungeonIdWeight> otherRandonIdFactory = new RandomElementFactory<>();
                for (int index = 0; index < tempDungeonIdWeights.size(); index++) {
                    DungeonIdWeight idWeight = tempDungeonIdWeights.get(index);
                    otherRandonIdFactory.add(idWeight, idWeight.getWeight());
                }
                randomSupplyBoxItemAndChangePool(otherRandonIdFactory, tempDungeonIdWeights, res);
            }
        }
    }

    public void fight(UserInfo user, UserDungeonExplorerLayerData layerData, DungeonExplorerCellObject cellObject,
                      UserDungeonExplorerActivity userActivity, int useItemGid, int useItemLevel,
                      RPCFightDungeonMonster.Response response) {
        long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(cellObject.getGid(), cellObject.getLevel());
        DungeonExplorerMonsterConf monsterConf = ConfigManager.getInstance().getDungeonExplorerMonsterConfMap().get(transferGid);
        Reward userItem = null;
        CellType usedItemCellType = CellType.None;

        //缓存参战兵种信息，用来生成参战战报
        Map<Integer, Integer> joinSoldierMap = Maps.newHashMap();
        UserDungeonArmy userDungeonArmy = DungeonExplorerService.instance.getUserDungeonArmy(user.getId());
        // 根据类型添加参战士兵
        if (cellObject.getType() == CellType.ZombieOnlyAllowZombieSoldierAttack.getType()) {
            for (Entry<Integer, Integer> e : userDungeonArmy.getSoldierMap().entrySet()) {
                if (GlobalType.isZombieSolider(e.getKey())) {
                    joinSoldierMap.put(e.getKey(), e.getValue());
                }
            }

            Assertion.isTrue(useItemGid <= 0, RPCErrorType.ErrorDataError, "dungeon explorer zombie monster not allow use item");
        } else {
            joinSoldierMap = GameUtility.add(joinSoldierMap, userDungeonArmy.getSoldierMap());

        }

        DungeonExplorerItemConf itemConf = null;
        if (useItemGid > 0) {
            userItem = new Reward(useItemGid, useItemLevel, 1);
            checkItems(userActivity, userItem, monsterConf);

            reduceItems(userActivity, userItem);

            long transferItemGid = DungeonExplorerItemConf.transferItemIdByLevel(userItem.getId(), userItem.getLevel());
            itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferItemGid);
            usedItemCellType = CellType.getCellTypeByTwoOriginalValue(itemConf.getType(), itemConf.getSubType());
        }

        boolean isAttackWin = true;
        List<Long> damageResList = Lists.newArrayList();
        int battleStartTimeInt = Time.nowInt();
        UserDungeonExplorerBattleReport userDungeonExplorerBattleReport = null;
        long finalBossDamage = 0L;
        if (usedItemCellType == CellType.PickBomb || usedItemCellType == CellType.PickBossBomb) {
            Map<Integer, Integer> woundedSoliderMap = Maps.newHashMap();
            //地牢战斗奖励的处理统一在这边处理
            Reward bossDropSpcialThing = null;
            if (itemConf != null && itemConf.getEffectValue1().size() >= 3) {
                bossDropSpcialThing = new Reward(itemConf.getEffectValue1().get(0), ConfUtil.getDataLevel(itemConf.getEffectValue1().get(1)),
                        itemConf.getEffectValue1().get(2));
            }

            damageResList = dealDungeonLogic(isAttackWin, layerData, cellObject, userActivity, bossDropSpcialThing, null);

            //刷新排行榜数据
            if (userActivity.getPartNum() > 0) {
                DungeonExplorerActivityManager.instance.refreshDungeonExplorerGlobalScoreToCross(userActivity.getUserId(), userActivity.getPartNum());
            }

            List<Reward> rwds = Lists.newArrayList();
            if (damageResList.get(0).intValue() > 0) {
                rwds.add(new Reward(DungeonExplorerItemConf.partGid, DungeonExplorerItemConf.partLevel, damageResList.get(0).intValue()));
            }
            finalBossDamage = damageResList.get(1);
            userDungeonExplorerBattleReport = generateDungeonBattleReport(userActivity, monsterConf, joinSoldierMap, userDungeonArmy.getSoldierMap(), isAttackWin,
                    0L, null, woundedSoliderMap,
                    finalBossDamage == 0L ? (usedItemCellType == CellType.PickBomb ? DungeonExplorerItemConf.ReportType.Bomb.getType() : DungeonExplorerItemConf.ReportType.Hand.getType())
                            : DungeonExplorerItemConf.ReportType.FinalBossDamage.getType()
                    , finalBossDamage, cellObject.getType(), rwds);

        } else {

            BattleData battleData = createBattle(userActivity, userDungeonArmy, monsterConf, userItem, cellObject.getType() == CellType.ZombieOnlyAllowZombieSoldierAttack.getType());
            RPCBattleFight.Response fightResponse = BattleService.instance.fight(battleData, 0);
            BattleData finalBattleData = fightResponse.finalBattleData;
            //为了满足19层地牢操作数据需要将战斗的输赢进行下发的设置
            response.battle = battleData;
            isAttackWin = finalBattleData.attackerWin;
            response.attackerWin = isAttackWin;
            this.addBattleLog(user.getId(), cellObject, isAttackWin);

            //使用了急救箱不执行战斗结果的运算，不产生伤兵
            boolean isGenWounded = usedItemCellType != CellType.PickAidBox;
            DungeonBattleResult result = DungeonExplorerBattleResultService.instance.processBattle(battleData, finalBattleData, battleStartTimeInt, userDungeonArmy, userActivity, isGenWounded);
            BattleReport battleReport = result.battleReport;

            Map<Integer, Integer> woundedSoliderMap = result.woundedSoliderMap;
            //地牢战斗奖励的处理统一在这边处理
            damageResList = dealDungeonLogic(isAttackWin, layerData, cellObject, userActivity, null, finalBattleData);
            if (isAttackWin && cellObject.getType() == CellType.FinalBigBoss.getType()) {
                // 最终boss如果战斗胜利了，给客户端一个依然存活的标识
                response.stillAlive = true;
            }
            //刷新排行榜数据
            if (userActivity.getPartNum() > 0) {
                DungeonExplorerActivityManager.instance.refreshDungeonExplorerGlobalScoreToCross(userActivity.getUserId(), userActivity.getPartNum());
            }
            finalBossDamage = damageResList.get(1);
            //战报
            List<Reward> rwds = Lists.newArrayList();
            if (damageResList.size() >= 5) {
                rwds.add(new Reward(67174429, 0, damageResList.get(2).intValue()));
            }
            if (damageResList.get(0).intValue() > 0) {
                rwds.add(new Reward(DungeonExplorerItemConf.partGid, DungeonExplorerItemConf.partLevel, damageResList.get(0).intValue()));
            }
            userDungeonExplorerBattleReport = generateDungeonBattleReport(userActivity, monsterConf, joinSoldierMap, userDungeonArmy.getSoldierMap(), isAttackWin,
                    battleReport != null ? battleReport.getId() : 0L, finalBattleData, woundedSoliderMap,
                    finalBossDamage > 0L ? DungeonExplorerItemConf.ReportType.FinalBossDamage.getType() : DungeonExplorerItemConf.ReportType.Normal.getType(),
                    finalBossDamage, cellObject.getType(), rwds);
        }

        ViewDungeonExplorerBattleReport view = GenerateCurViewDungeonExplorerBattleReport(userDungeonExplorerBattleReport);

        response.winPartNum = damageResList.get(0).intValue();
        response.viewDungeonExplorerBattleReport = view;
        if (damageResList.size() >= 5) {
            List<Reward> rwds = Lists.newArrayList();
            rwds.add(new Reward(67174429, 0, damageResList.get(2).intValue()));
            rwds.add(new Reward(DungeonExplorerItemConf.partGid, DungeonExplorerItemConf.partLevel, damageResList.get(0).intValue()));
            response.rewards = rwds;
            response.curRankNum = damageResList.get(3).intValue();
            response.curHisRankNum = damageResList.get(4).intValue();
            response.attackZombieMonsterDamage = damageResList.get(1).intValue();
        }
    }

    private ViewDungeonExplorerBattleReport GenerateCurViewDungeonExplorerBattleReport(UserDungeonExplorerBattleReport userDungeonExplorerBattleReport) {
        ViewDungeonExplorerBattleReport view = new ViewDungeonExplorerBattleReport();
        view.woundedPop = userDungeonExplorerBattleReport.getWoundedPop();
        view.rewards = userDungeonExplorerBattleReport.getRewards();
        view.playBackId = userDungeonExplorerBattleReport.getPlayBackId();
        view.soldierPop = userDungeonExplorerBattleReport.getSoldierPop();
        view.loseSoldierPop = userDungeonExplorerBattleReport.getLoseSoldierPop();
        view.soldierPower = userDungeonExplorerBattleReport.getSoldierPower();
        view.layer = userDungeonExplorerBattleReport.getLayer();
        view.losePower = userDungeonExplorerBattleReport.getLosePower();
        view.happenTime = userDungeonExplorerBattleReport.getHappenTime();
        view.isWin = userDungeonExplorerBattleReport.isWin();
        view.id = userDungeonExplorerBattleReport.getId();
        view.killEnemyPop = userDungeonExplorerBattleReport.getKillEnemyPop();
        view.monsterId = userDungeonExplorerBattleReport.getMonsterId();
        view.monsterLevel = userDungeonExplorerBattleReport.getMonsterLevel();
        view.type = userDungeonExplorerBattleReport.getType();
        view.finalBossDamage = userDungeonExplorerBattleReport.getFinalBossDamage();
        view.attackCellType = userDungeonExplorerBattleReport.getAttackCellType();
        return view;
    }

    private UserDungeonExplorerBattleReport generateDungeonBattleReport(UserDungeonExplorerActivity userActivity, DungeonExplorerMonsterConf monsterConf, Map<Integer, Integer> joinSoldierMap,
                                                                        Map<Integer, Integer> aliveSoldierMap,
                                                                        boolean isAttackWin, long playBackId, BattleData finalBattleData,
                                                                        Map<Integer, Integer> woundedSoliderMap, int type, long finalBossDamage,
                                                                        int attackCellType, List<Reward> rwds) {
        Map<Integer, Integer> killedSoldierMap = finalBattleData == null ? monsterConf.getSoldierMap() : getUserDungeonExplorerNpcFallSoldiers(finalBattleData);
        int dropBuffSize = monsterConf.getDropBuffs().size();
        if (dropBuffSize > 0 && isAttackWin) {
            for (int index = 0; index < dropBuffSize; index += 2) {
                rwds.add(new Reward(monsterConf.getDropBuffs().get(index), ConfUtil.getDataLevel(monsterConf.getDropBuffs().get(index + 1)), 1));
            }
        }

        UserDungeonExplorerBattleReport userDungeonExplorerBattleReport = new UserDungeonExplorerBattleReport();
        userDungeonExplorerBattleReport.setUserId(userActivity.getUserId());
        userDungeonExplorerBattleReport.setActId(userActivity.getActivityId());
        userDungeonExplorerBattleReport.setPeriod(userActivity.getPeriod());
        userDungeonExplorerBattleReport.setHappenTime(Time.nowInt());
        userDungeonExplorerBattleReport.setWin(isAttackWin);
        userDungeonExplorerBattleReport.setRewards(rwds);
        userDungeonExplorerBattleReport.setKillEnemyPop(attackCellType == CellType.ZombieOnlyAllowZombieSoldierAttack.getType() ? finalBossDamage : WarriorConfManager.getInstance().getWarriorPopulation(killedSoldierMap));
        userDungeonExplorerBattleReport.setLayer(userActivity.getLayers());
        //不会产生死兵，故设置战报值为0
        userDungeonExplorerBattleReport.setLosePower(WarriorConfManager.getInstance().getWarriorPower(woundedSoliderMap));
        userDungeonExplorerBattleReport.setLoseSoldierPop(0);
        userDungeonExplorerBattleReport.setSoldierPop(WarriorConfManager.getInstance().getWarriorPopulation(attackCellType == CellType.ZombieOnlyAllowZombieSoldierAttack.getType() ? joinSoldierMap : aliveSoldierMap));
        userDungeonExplorerBattleReport.setSoldierPower(WarriorConfManager.getInstance().getWarriorPower(joinSoldierMap));
        userDungeonExplorerBattleReport.setWoundedPop(WarriorConfManager.getInstance().getWarriorPopulation(woundedSoliderMap));
        userDungeonExplorerBattleReport.setPlayBackId(playBackId);
        userDungeonExplorerBattleReport.setMonsterId(monsterConf.getGid());
        userDungeonExplorerBattleReport.setMonsterLevel(monsterConf.getLevel());

        userDungeonExplorerBattleReport.setType(type);
        userDungeonExplorerBattleReport.setFinalBossDamage(finalBossDamage);
        userDungeonExplorerBattleReport.setAttackCellType(attackCellType);

        this.storageManager.create(userDungeonExplorerBattleReport);

        return userDungeonExplorerBattleReport;
    }

    private Map<Integer, Integer> getUserDungeonExplorerNpcFallSoldiers(BattleData finalBattleData) {
        // 剩余兵处理
        Map<Integer, Integer> r = Maps.newHashMap();
        for (Entry<Long, Map<Integer, List<Double>>> entry : finalBattleData.scores.entrySet()) {
            long userId = entry.getKey();

            if (userId != UserInfo.NPC_USER) {
                continue;
            }

            Map<Integer, Integer> gidAndLoss = Maps.newHashMap();
            for (Entry<Integer, List<Double>> gidAndStats : entry.getValue().entrySet()) {
                int gid = gidAndStats.getKey();
                //加一个很小的数值主要是处理数值精度问题，例如用户有100个士兵，损失可能是100.0000000000001，经过ceil有可能得到101
                int loss = (int) Math.ceil(gidAndStats.getValue().get(1) - 0.000001f);
                gidAndLoss.put(gid, loss);
            }
            return gidAndLoss;
        }
        return r;
    }

    private void checkItems(UserDungeonExplorerActivity userActivity, Reward item, DungeonExplorerMonsterConf conf) {

        Reward userItem = userActivity.getUserItemByIdLv(item.getId(), item.getLevel());
        Assertion.isTrue(userItem.getCount() >= item.getCount(), RPCErrorType.ErrorDataError, "user %d have not enough dungeon item gid %d",
                userActivity.getUserId(), item.getId());
        long transferItemGid = DungeonExplorerItemConf.transferItemIdByLevel(item.getId(), item.getLevel());
        DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferItemGid);
        Assertion.isTrue(itemConf.getMonsterType().contains(conf.getType()), RPCErrorType.ErrorDataError, "User %d 's item %d level %ddidnot fit this " +
                "monster %d level %d.", userActivity.getUserId(), item.getId(), item.getLevel(), conf.getGid(), conf.getLevel());
    }

    private void reduceItems(UserDungeonExplorerActivity userActivity, Reward item) {
        userActivity.decreaseItem(item);
    }

    private BattleData createBattle(UserDungeonExplorerActivity userActivity, UserDungeonArmy userDungeonArmy, DungeonExplorerMonsterConf conf, Reward item, Boolean isOnlyAddZombile) {
        long userId = userActivity.getUserId();
        DungeonExplorerPlayerGrowConf growConf = ConfigManager.getInstance().getDungeonExplorerPlayerGrowConfMap().get(userActivity.getMainCityLevel());
        BattleData battleData = new BattleData();
        battleData.attacker = userActivity.getUserId();
        battleData.defender = UserInfo.NPC_USER;
        battleData.marchingTroops.add(createUserTroop(userActivity, userDungeonArmy, item, isOnlyAddZombile));

        BattleTroopData npcBattleTroop = createNpcTroop(conf, userActivity, growConf);
        battleData.marchingTroops.add(npcBattleTroop);
        battleData.users.put(npcBattleTroop.userView.id, npcBattleTroop.userView);
        battleData.users.put(userId, ViewService.instance.createBattleUserView(userId, GameEnums.CityBattleRole.none, false, userDungeonArmy.getFighterId()));
        battleData.setArmySourceId();
        battleData.defendProwerRadio = growConf.getPowerRatio();
        //这个主要是在保存战斗录像日志的时候方便检查
        battleData.id = userId;
        return battleData;
    }

    private BattleTroopData createNpcTroop(DungeonExplorerMonsterConf conf, UserDungeonExplorerActivity activity, DungeonExplorerPlayerGrowConf growConf) {
        Map<Integer, Double> soldiers = Maps.newHashMap();
        for (Map.Entry<Integer, Integer> e : conf.getSoldierMap().entrySet()) {
            soldiers.put(e.getKey(), Double.valueOf(e.getValue()));
        }


        List<Integer> npcPlayerGrowTech = Lists.newArrayList();

        List<Integer> allValues = growConf.getThreeDimensionalRatio();
        int addValue = 100;
        int ratioSize = allValues.size();
        if (activity.getLayers() > ratioSize) {
            addValue = allValues.get(ratioSize - 1) - 1000;
        } else {
            addValue = allValues.get(activity.getLayers() - 1) - 1000;
        }
        npcPlayerGrowTech.add(TechEffectType.battleDefenderAtt.id());
        npcPlayerGrowTech.add(addValue);
        npcPlayerGrowTech.add(TechEffectType.battleDefenderHp.id());
        npcPlayerGrowTech.add(addValue);
        npcPlayerGrowTech.add(TechEffectType.battleCityDefence.id());
        npcPlayerGrowTech.add(addValue);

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
        troopData.userView.name = conf.getGid() + "";
        troopData.userView.armySourceId = 0L;
        troopData.userView.power = (int) conf.getPowerByUserGrow(growConf);
        troopData.userView.x = 0;
        troopData.userView.y = 0;
        troopData.userView.battleTechs = Lists.newArrayList();
        troopData.userView.battleTechs.addAll(npcPlayerGrowTech);
        troopData.userView.armySourceId = UserInfo.NPC_USER;
        formation.buildData(troopData, GameEnums.BattleFieldPosition.top);
        return troopData;
    }

    private BattleTroopData createUserTroop(UserDungeonExplorerActivity userActivity, UserDungeonArmy userDungeonArmy, Reward userItem, boolean isOnlyNeedZombile) {
        long userId = userActivity.getUserId();

        Map<Integer, Integer> soldierMap = Maps.newHashMap();
        for (Map.Entry<Integer, Integer> e : userDungeonArmy.getSoldierMap().entrySet()) {
            if (isOnlyNeedZombile) {
                if (GlobalType.isZombieSolider(e.getKey())) {
                    soldierMap.put(e.getKey(), e.getValue());
                } else {
                    LoggerService.debug("dungeon explorer not allow this soldier add battle:{}", e.getKey());
                }
            } else {
                soldierMap.put(e.getKey(), e.getValue());
            }
        }
        TroopFormation formation = new TroopFormation(userId, soldierMap);
        BattleTroopData troopData = new BattleTroopData();
        //仅仅为了保证战斗正常发生，当前的部队数据没有存储，所以只要保证不是0就可以
        troopData.troopId = userId;
        troopData.userId = userId;
        troopData.armyId = -1;
        troopData.arriveTime = 0;
        troopData.arriveFrame = 0;
        troopData.userView = ViewService.instance.createBattleUserView(userId, GameEnums.CityBattleRole.none, false, userDungeonArmy.getFighterId());

        Map<Integer, Integer> dungeonEffectMap = calAllBuffEffects(userActivity, userItem);
        addAttackDungeonEffects(dungeonEffectMap, userActivity.getUserId());
        addAddHpDungeonEffects(dungeonEffectMap, userActivity.getUserId());
        /*LoggerService.debug(showDungeonEffectString(userActivity.getUserId(), dungeonEffectMap, "4.add user city effects."));*/

        Map<Integer, Integer> originalEffectMap = GameUtility.convertIntListToMap(troopData.userView.battleTechs);
        originalEffectMap = removeHeroActiveEffect(userId, originalEffectMap);
        /*LoggerService.debug(showDungeonEffectString(userActivity.getUserId(), dungeonEffectMap, "5.remove hero effects."));*/
        mergeEffectMap(originalEffectMap, dungeonEffectMap);

        /*LoggerService.debug(showDungeonEffectString(userActivity.getUserId(), dungeonEffectMap, "6.enter battle effects."));*/
        Map<Integer, Integer> battleTech = originalEffectMap;
        //增加泰坦兵带来的战斗效果
        troopData.userView.titanBattleInfo = userDungeonArmy.getTitanBattleInfo();
        troopData.userView.titanSkinInfo = TitanService.instance.getTitanSkinBattleInfo(userId);
        troopData.userView.battleTechs = GameUtility.convertMapToIntList(GameUtility.add(battleTech, userDungeonArmy.getFighterTech()));
        troopData.userView.fighterBattleInfo = userDungeonArmy.getFighterBattleInfo();
        troopData.userView.fighterAdvanceLevel = userDungeonArmy.getFighterAdvanceLevel();
        troopData.userView.fighterSkinGid = userDungeonArmy.getFighterSkinGid();

        troopData.armySourceId = troopData.userView.armySourceId;
        formation.buildData(troopData, GameEnums.BattleFieldPosition.bottom);
        return troopData;
    }

    private Map<Integer, Integer> removeHeroActiveEffect(long userId, Map<Integer, Integer> originalEffectMap) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        Map<Integer, Integer> heroActiveEffectMap = HeroService.instance.getFinalSkillEffectMap(userInfo);
        Map<Integer, Integer> removeEffectMap = Maps.newHashMap();
        for (Entry<Integer, Integer> effectEntry : heroActiveEffectMap.entrySet()) {
            if (originalEffectMap.containsKey(effectEntry.getKey())) {
                removeEffectMap.put(effectEntry.getKey(), effectEntry.getValue());
                /*LoggerService.debug("Dungeon Explorer cal buff: use effects 6.1hero effectId IN original map,effectId = {}, value={}", effectEntry.getKey(),
                        effectEntry.getValue());*/
            } /*else {
                LoggerService.debug("Dungeon Explorer cal buff: use effects 6.1hero effectId not in original map,effectId = {}", effectEntry.getKey());
            }*/
        }
        return removeEffectMap.size() > 0 ? GameUtility.dec(originalEffectMap, removeEffectMap) : originalEffectMap;
    }

    private void mergeEffectMap(Map<Integer, Integer> originalEffectMap, Map<Integer, Integer> dungeonEffectMap) {
        for (Entry<Integer, Integer> entry : dungeonEffectMap.entrySet()) {
            int gid = entry.getKey();
            int value = entry.getValue();
            Integer originalValue = originalEffectMap.get(gid);
            if (originalValue == null) {
                originalEffectMap.put(gid, value);
            } else {
                if (TechEffectType.isBattleType(gid)) {
                    int newValue = (int) Math.ceil(
                            ((1 + originalValue / (double) ConstantConfig.base_percent_value) * (1 + value / (double) ConstantConfig.base_percent_value) - 1)
                                    * ConstantConfig.base_percent_value);
                    originalEffectMap.put(gid, newValue);
                } else {
                    originalEffectMap.put(gid, value + originalValue);
                }
            }
        }
    }

    public void addAttackDungeonEffects(Map<Integer, Integer> effects, long userId) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        int attValue = CityService.instance.getUserEffectValue(userInfo, TechEffectType.dungeonAttackAdd);
        if (attValue != 0) {
            for (TechEffectType type : TechEffectType.attTypes) {
                GameUtility.add(effects, type.id(), attValue);
            }
        }
    }

    public void addAddHpDungeonEffects(Map<Integer, Integer> effects, long userId) {
        UserInfo userInfo = AccountService.instance.getUserInfo(userId);
        int attValue = CityService.instance.getUserEffectValue(userInfo, TechEffectType.dungeonHpAdd);
        if (attValue != 0) {
            for (TechEffectType type : TechEffectType.hpTypes) {
                GameUtility.add(effects, type.id(), attValue);
            }
        }
    }

    public Map<Integer, Integer> calAllBuffEffects(UserDungeonExplorerActivity userActivity, Reward userItem) {
        Map<Integer, Integer> effectMap = Maps.newHashMap();
        for (Map.Entry<Integer, Integer> buffEffectEntry : userActivity.getCurLayerBuffEffectMap().entrySet()) {
            effectMap.put(buffEffectEntry.getKey(), buffEffectEntry.getValue());

            /*LoggerService.debug(" :{}", showDungeonEffectString(userActivity.getUserId(), effectMap, "1.add curLayerEffect"));*/
        }
        for (Reward buff : userActivity.getBuffs()) {
            long transferBuffGid = DungeonExplorerItemConf.transferItemIdByLevel(buff.getId(), buff.getLevel());
            DungeonExplorerBuffConf buffConf = ConfigManager.getInstance().getDungeonExplorerBuffConfMap().get(transferBuffGid);
            addEffectValues(effectMap, buff, buffConf.getEffectGidAndValues());
            /*LoggerService.debug(showDungeonEffectString(userActivity.getUserId(), effectMap, "2.add user buffs"));*/
        }
        if (userItem != null) {
            long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(userItem.getId(), userItem.getLevel());
            DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferGid);
            switch (CellType.getCellTypeByTwoOriginalValue(itemConf.getType(), itemConf.getSubType())) {
                case PickDope:
                    addEffectValues(effectMap, userItem, itemConf.getEffectValue());
                    break;
                default:
                    LoggerService.debug("No dungeon effect add");
                    break;
            }

            /*LoggerService.debug(showDungeonEffectString(userActivity.getUserId(), effectMap, "3.add user item for buff"));*/
        }
        return effectMap;
    }

    private String showDungeonEffectString(long uid, Map<Integer, Integer> effectMap, String action) {

        StringBuilder sb = new StringBuilder();
        sb.append("Dungeon Explorer cal buff: use effects").append(action).append(":uid:").append(uid).append(";");
        for (Entry<Integer, Integer> effectEntry : effectMap.entrySet()) {
            sb.append(effectEntry.getKey()).append("-").append(effectEntry.getValue()).append(";");
        }
        return sb.toString();
    }

    private void addEffectValues(Map<Integer, Integer> effectMap, Reward buff, List<Integer> effectList) {
        int effectSize = effectList.size();
        for (int index = 0; index < effectSize; index += 2) {
            Integer gid = effectList.get(index);
            Integer value = effectList.get(index + 1) * buff.getCount();
            if (gid == TechEffectType.battleAtt.id()) {
                for (TechEffectType type : TechEffectType.attTypes) {
                    GameUtility.add(effectMap, type.id(), value);
                }
            } else if (gid == TechEffectType.battleDef.id()) {
                for (TechEffectType type : TechEffectType.defTypes) {
                    GameUtility.add(effectMap, type.id(), value);
                }
            } else if (gid == TechEffectType.battleHp.id()) {
                for (TechEffectType type : TechEffectType.hpTypes) {
                    GameUtility.add(effectMap, type.id(), value);
                }
            } else if (gid == TechEffectType.TitanAllAttack.id()) {
                for (TechEffectType type : TechEffectType.titanAttTypes) {
                    GameUtility.add(effectMap, type.id(), value);
                }
            } else if (gid == TechEffectType.TitanAllDefend.id()) {
                for (TechEffectType type : TechEffectType.titanDefTypes) {
                    GameUtility.add(effectMap, type.id(), value);
                }
            } else if (gid == TechEffectType.TitanAllHp.id()) {
                for (TechEffectType type : TechEffectType.titanHpTypes) {
                    GameUtility.add(effectMap, type.id(), value);
                }
            } else {
                GameUtility.add(effectMap, gid, value);
            }
        }
    }

    private List<Long> dealDungeonLogic(boolean isAttackWin, UserDungeonExplorerLayerData layerData, DungeonExplorerCellObject cellObject, UserDungeonExplorerActivity userActivity, Reward bossDropSpcialThing, BattleData finalBattleData) {
        int dropPartNum = 0;
        int attackZombieMonsterRewardItemNum = 0;
        int curAttackZombieScoreRankNum = 0;
        int curAttackZombieScoreMaxRankNum = 0;
        List<Long> resIntList = Lists.newArrayList();
        Long finalBossDamage = 0L;
        //赢了发送对应的奖励：Boss和普通怪，掉落零件碎片，建筑挂掉落本层可用的buff效果值内容
        long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(cellObject.getGid(), cellObject.getLevel());
        DungeonExplorerMonsterConf monsterConf = ConfigManager.getInstance().getDungeonExplorerMonsterConfMap().get(transferGid);
        double effectAddRate = userActivity.getPickPartBuffEffectRate(DungeonExplorerEffectType.MonsterDropUpRate.id(), getUserBuffs(userActivity.getUserId(), userActivity.getActivityId(), userActivity.getPeriod()));
        DungeonExplorerPlayerGrowConf playerGrowConf = ConfigManager.getInstance().getDungeonExplorerPlayerGrowConfMap().get(userActivity.getMainCityLevel());
        double basicPartNum = monsterConf.getBasicPartNum() * playerGrowConf.getComponentsRatio() / ConstantConfig.base_percent_value * effectAddRate;
        if (isAttackWin && cellObject.getType() != CellType.ZombieOnlyAllowZombieSoldierAttack.getType()) {
            if (cellObject.getType() == CellType.FinalBigBoss.getType()) {
                userActivity.setFightFinalBossTimes(userActivity.getFightFinalBossTimes() + 1);
                Map<Integer, Integer> killEnemySoldierMap = getUserDungeonExplorerNpcFallSoldiers(finalBattleData);
                long killedBossSoldierPopNum = WarriorConfManager.getInstance().getWarriorPopulation(killEnemySoldierMap);
                finalBossDamage = killedBossSoldierPopNum;
                List<Double> bossDamageRatios = GlobalConf.instance.getDungeonDamageRatios();
                Double dropPartDouble = Math.pow(finalBossDamage / bossDamageRatios.get(0), bossDamageRatios.get(1));
                //本运算没有经过基础碎片数运算,需要在此处单独添加返回加成相关的运算
                dropPartNum = (int) Math.ceil(dropPartDouble * playerGrowConf.getComponentsRatio() / ConstantConfig.base_percent_value * effectAddRate);
                LoggerService.debug("Final boss damage, killedBossSoldierPopNum:{}, bossDamageRatios:{}, finalBossDamage:{}, dropPartDouble:{}," +
                                "dropPartNum:{},effectAddRate:{}, playerGrowConf.getComponentsRatio():{}",
                        killedBossSoldierPopNum, bossDamageRatios, finalBossDamage, dropPartDouble, dropPartNum, effectAddRate, playerGrowConf.getComponentsRatio());
            } else if (cellObject.getType() == CellType.FinalSmallBoss.getType()) {
                if (cellObject.getBossDamagePop() == 0L) {
                    dropPartNum = (int) Math.ceil(basicPartNum);
                } else {
                    long allSmallBossSoldierPop = WarriorConfManager.getInstance().getWarriorPopulation(monsterConf.getSoldierMap());
                    long oldNum = cellObject.getBossDamagePop();
                    dropPartNum =
                            (int) Math.ceil((allSmallBossSoldierPop - oldNum) / (double) allSmallBossSoldierPop * basicPartNum);
                    LoggerService.debug("Final boss damage:SMALL, end killedBossSoldierPopNum:{}, allSmallBossSoldierPop:{}, dropPartNum:{}, ",
                            allSmallBossSoldierPop - oldNum, allSmallBossSoldierPop, finalBossDamage, dropPartNum);
                }
            } else {
                dropPartNum = (int) Math.ceil(basicPartNum);
            }
            if (cellObject.getType() == CellType.Boss.getType()) {
                userActivity.setCanEnterNextLayer(CanEnterNextStatus.Can.getValue());
            }
            int buffSize = monsterConf.getDropBuffs().size();
            //当前掉落受限于策划配置，不区分类型
            if (bossDropSpcialThing != null) {
                if (cellObject.getType() == CellType.FinalSmallBoss.getType() && monsterConf.getDropBuffs().size() == 2) {
                    int dropGid = monsterConf.getDropBuffs().get(0);
                    int dropLevel = ConfUtil.getDataLevel(monsterConf.getDropBuffs().get(1));
                    List<String> addOns = Lists.newArrayList();
                    addOns.add(String.valueOf(dropGid));
                    addOns.add(String.valueOf(dropLevel));
                    cellObject.setAddOns(String.join("|", addOns));
                }
                replaceCellObjContent(userActivity.getUserId(), cellObject, bossDropSpcialThing, 1, getUserBuffs(userActivity.getUserId(), userActivity.getActivityId(), userActivity.getPeriod()));
            } else if (buffSize > 0) {
                //此处的策划配置的读取没有做level-1，需要在这个位置单独处理
                Reward dropItem = new Reward(monsterConf.getDropBuffs().get(0), ConfUtil.getDataLevel(monsterConf.getDropBuffs().get(1)), 1);
                replaceCellObjContent(userActivity.getUserId(), cellObject, dropItem, 1, getUserBuffs(userActivity.getUserId(), userActivity.getActivityId(), userActivity.getPeriod()));
            } else {
                if (cellObject.getType() != CellType.FinalBigBoss.getType()) {
                    cellObject.setState(CellState.Complete.getValue());
                }
            }
            if (monsterConf.getEffectValues().size() > 0) {
                int effectSize = monsterConf.getEffectValues().size();
                for (int index = 0; index < effectSize; index += 2) {
                    int effectId = monsterConf.getEffectValues().get(index);
                    int effectValue = monsterConf.getEffectValues().get(index + 1);
                    GameUtility.add(userActivity.getCurLayerBuffEffectMap(), effectId, effectValue);
                }
                /*LoggerService.debug(userActivity.getCurLayerBuffString());*/
            }
            // 雷达效果单独处理
            if (monsterConf.getSubType() == DungeonExplorerMonsterConf.subTypeRay) {
                for (DungeonExplorerCellObject tmpCellObj : layerData.getCellDataMap().values()) {
                    if (tmpCellObj.getState() == CellState.Normal.getValue()) {
                        tmpCellObj.setState(CellState.Opened.getValue());
                    }
                }
                userActivity.setAllOpenStatus(CellsAllOpenStatus.Yes.getValue());
            }
        } else {
            //针对最终boss不会死亡, 战斗最终boss的次数+1
            if (cellObject.getType() == CellType.FinalBigBoss.getType()) {
                userActivity.setFightFinalBossTimes(userActivity.getFightFinalBossTimes() + 1);
                Map<Integer, Integer> killEnemySoldierMap = getUserDungeonExplorerNpcFallSoldiers(finalBattleData);
                long killedBossSoldierPopNum = WarriorConfManager.getInstance().getWarriorPopulation(killEnemySoldierMap);
                finalBossDamage = killedBossSoldierPopNum;
                List<Double> bossDamageRatios = GlobalConf.instance.getDungeonDamageRatios();
                Double dropPartDouble = Math.pow(finalBossDamage / bossDamageRatios.get(0), bossDamageRatios.get(1));
                //本运算没有经过基础碎片数运算,需要在此处单独添加返回加成相关的运算
                dropPartNum = (int) Math.ceil(dropPartDouble * playerGrowConf.getComponentsRatio() / ConstantConfig.base_percent_value * effectAddRate);
                LoggerService.debug("Final boss damage, killedBossSoldierPopNum:{}, bossDamageRatios:{}, finalBossDamage:{}, dropPartDouble:{}," +
                                "dropPartNum:{},effectAddRate:{}, playerGrowConf.getComponentsRatio():{}",
                        killedBossSoldierPopNum, bossDamageRatios, finalBossDamage, dropPartDouble, dropPartNum, effectAddRate, playerGrowConf.getComponentsRatio());
            } else if (cellObject.getType() == CellType.FinalSmallBoss.getType()) {
                Map<Integer, Integer> killEnemySoldierMap = getUserDungeonExplorerNpcFallSoldiers(finalBattleData);
                long killedSmallSoldierPopNum = WarriorConfManager.getInstance().getWarriorPopulation(killEnemySoldierMap);
                long allSmallBossSoldierPop = WarriorConfManager.getInstance().getWarriorPopulation(monsterConf.getSoldierMap());
                if (cellObject.getBossDamagePop() == 0L) {
                    dropPartNum = (int) Math.ceil(killedSmallSoldierPopNum / (double) allSmallBossSoldierPop * basicPartNum);
                    cellObject.setBossDamagePop(killedSmallSoldierPopNum);
                    LoggerService.debug("Final boss damage:SMALL, first killedBossSoldierPopNum:{}, allSmallBossSoldierPop:{}, dropPartNum:{}, " +
                                    "killedSmallSoldierPopNum / (double) allSmallBossSoldierPop * basicPartNum={}",
                            killedSmallSoldierPopNum, allSmallBossSoldierPop, dropPartNum, killedSmallSoldierPopNum / (double) allSmallBossSoldierPop * basicPartNum);
                } else {
                    long oldNum = cellObject.getBossDamagePop();
                    if (killedSmallSoldierPopNum > oldNum) {
                        dropPartNum =
                                (int) Math.ceil((killedSmallSoldierPopNum - oldNum) / (double) allSmallBossSoldierPop * basicPartNum);
                        cellObject.setBossDamagePop(killedSmallSoldierPopNum);
                    }
                }
            } else if (cellObject.getType() == CellType.ZombieOnlyAllowZombieSoldierAttack.getType()) {
                double finalBossDamageDouble = finalBattleData.worldBossDamager.doubleValue();
                List<Integer> allSoldiers = monsterConf.getSoldiers();
                WarriorConf warriorConf = WarriorConfManager.getInstance().getWarriorConf(allSoldiers.get(0));
                finalBossDamage = (long) Math.ceil(finalBossDamageDouble / warriorConf.getHp());
                userActivity.setAttackZombieMonsterScore(userActivity.getAttackZombieMonsterScore() + finalBossDamage.intValue());
                userActivity.setAttackZombieMonsterScoreUpdateTimeInt(Time.nowInt());
                attackZombieMonsterRewardItemNum = GlobalConf.instance.getDungeonExplorerZombieMonsterDamageRewardConf(finalBossDamage);
                if (attackZombieMonsterRewardItemNum > 0) {
                    UserInfo userInfo = AccountService.instance.getUserInfo(userActivity.getUserId());
                    LoggerService.debug("dungeon explorer user {}-{} attack zombie monster get reward num:{}", userInfo.getId(), userInfo.getName(), attackZombieMonsterRewardItemNum);
                    RewardService.getInstance().giveReward(userInfo, 67174429, attackZombieMonsterRewardItemNum);
                    List<Reward> rwds = Lists.newArrayList();
                    rwds.add(new Reward(67174429, attackZombieMonsterRewardItemNum));
                    recordItemGetLog(userActivity.getUserId(), rwds);
                    //按 零件数=200+生化材料/20做吧，向上取整
                    //dropPartNum = (int) Math.ceil(monsterConf.getBasicPartNum() * playerGrowConf.getComponentsRatio() / ConstantConfig.base_percent_value * effectAddRate);
                    dropPartNum = (int) Math.ceil((200 + attackZombieMonsterRewardItemNum / 20D) * effectAddRate);
                    //dropPartNum = (int) Math.ceil(200 + attackZombieMonsterRewardItemNum / 20D);
                }
                if (finalBossDamage.intValue() > userActivity.getAttackZombieMonsterMaxScore()) {
                    userActivity.setAttackZombieMonsterMaxScore(finalBossDamage.intValue());
                    userActivity.setAttackZombieMonsterMaxScoreUpdateTimeInt(Time.nowInt());
                }
                LoggerService.debug("dungeon explorer user {}- attack zombie monster finalBossDamage:{}", userActivity.getUserId(), finalBossDamage);
                DungeonExplorerActivityManager.instance.refreshAttackZombieMonsterGlobalScoreToCross(userActivity.getUserId(), finalBossDamage);
                Integer curAttackZombieScoreRankNumInteger = DungeonExplorerActivityManager.instance.queryUserAttackZombieScoreRank(userActivity, DungeonExplorerActivityManager.instance.getCurrentActivity());
                curAttackZombieScoreRankNum = curAttackZombieScoreRankNumInteger != null ? curAttackZombieScoreRankNumInteger.intValue() : -1;
                Integer curAttackZombieScoreMaxRankNumInteger = DungeonExplorerActivityManager.instance.queryUserAttackZombieScoreMaxRank(userActivity.getAttackZombieMonsterMaxScore(),
                        userActivity.getAttackZombieMonsterMaxScoreUpdateTimeInt(), DungeonExplorerActivityManager.instance.getCurrentActivity());
                curAttackZombieScoreMaxRankNum = curAttackZombieScoreMaxRankNumInteger != null ? curAttackZombieScoreMaxRankNumInteger.intValue() : -1;
                cellObject.setState(CellState.Complete.getValue());
            }
        }
        userActivity.setPartNum(userActivity.getPartNum() + dropPartNum);
        updateUserLayerData(layerData);
        updateUserActivity(userActivity);

        resIntList.add(Long.valueOf(dropPartNum));
        resIntList.add(finalBossDamage);
        if (attackZombieMonsterRewardItemNum > 0) {
            LoggerService.debug("dungeon explorer user {}-{} attack zombie monster damage:{}", userActivity.getUserId(), userActivity.getUserId(), finalBossDamage);
            resIntList.add(Long.valueOf(attackZombieMonsterRewardItemNum));
            resIntList.add(Long.valueOf(curAttackZombieScoreRankNum));
            resIntList.add(Long.valueOf(curAttackZombieScoreMaxRankNum));
        }
        return resIntList;
    }

    private void replaceCellObjContent(long userId, DungeonExplorerCellObject cellObject, Reward dropItem, int i, List<Reward> userBuffs) {
        long transferItemGid = DungeonExplorerItemConf.transferItemIdByLevel(dropItem.getId(), dropItem.getLevel());
        DungeonExplorerItemConf activityItemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferItemGid);
        CellType cellType = CellType.getCellTypeByTwoOriginalValue(activityItemConf.getType(), activityItemConf.getSubType());
        cellObject.setType(cellType.getType());
        cellObject.setState(CellState.Opened.getValue());
        switch (cellType) {
            case PickBuff:
                List<String> buffIds = genCellBuffs(dropItem.getId(), dropItem.getLevel(), userBuffs);
                log(userId, "replaceCellObjContent", String.join(";", buffIds), RewardUtil.toList(userBuffs));
                cellObject.setGid(dropItem.getId());
                cellObject.setLevel(dropItem.getLevel());
                cellObject.setCount(i);
                cellObject.setOtherInfos(String.join(";", buffIds));
                break;
            default:
                cellObject.setGid(dropItem.getId());
                cellObject.setLevel(dropItem.getLevel());
                cellObject.setCount(dropItem.getCount());
                break;
        }
    }

    public void addBattleLog(long userId, DungeonExplorerCellObject cellObj, boolean isWin) {
        try {
            RewardLog log = new RewardLog(cellObj.getGid(), 0, 0, String.valueOf(cellObj.getId()),
                    String.valueOf(isWin));
            log.setLogName("dungeon_monster_fight_log");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add dungeon explorer monster fight error!");
        }
    }

    public void cureArmy(UserInfo user, UserDungeonExplorerActivity activity) {
        int costGold = GlobalConf.instance.getDungeonCureGold();

        RewardService.getInstance().pay(user, GlobalType.mojo.id(), costGold);

        UserDungeonArmy army = this.storageManager.getCross(UserDungeonArmy.class, user.getId());
        for (Entry<Integer, Integer> woundedEntry : army.getWoundedMap().entrySet()) {
            GameUtility.add(army.getSoldierMap(), woundedEntry.getKey(), woundedEntry.getValue());
        }
        Map<Integer, Integer> woundMap = GameUtility.dec(army.getWoundedMap(), army.getWoundedMap());
        army.setWoundedMap(woundMap);
        activity.setLifeExtension(GameEnums.DungeonLifeExtensionState.CureDone.id());
        activity.setCureTimes(activity.getCureTimes() + 1);
        updateUserActivity(activity);
        updateUserDungeonArmy(army);
    }

    public void deleteDungeonExplorerAmy(long userId) {
        UserDungeonArmy army = this.storageManager.getCross(UserDungeonArmy.class, userId);
        if (army != null) {
            this.storageManager.delete(army);
        }
    }

    public void addAttackDungeonMonsterItemLog(int targetNum, int level) {
        long num = DungeonExplorerActivityManager.instance.getCurrentActivityNum();
        if (num == -1) {
            LoggerService.error("add dungeon item log error! num={}", num);
        } else {
            OperateDungeonAttackItemStat stat = storageManager.get(OperateDungeonAttackItemStat.class, num);
            if (stat == null) {
                stat = new OperateDungeonAttackItemStat();
                stat.setId(targetNum);
                stat.addLevelCount(level);
                storageManager.create(stat);
            } else {
                stat.addLevelCount(level);
                storageManager.update(stat);
            }
        }
    }

    public void addHpDungeonMonsterItemLog(int targetNum, int level) {
        long num = DungeonExplorerActivityManager.instance.getCurrentActivityNum();
        if (num == -1) {
            LoggerService.error("add dungeon item log error! num={}", num);
        } else {
            OperateDungeonHpItemStat stat = storageManager.get(OperateDungeonHpItemStat.class, num);
            if (stat == null) {
                stat = new OperateDungeonHpItemStat();
                stat.setId(targetNum);
                stat.addLevelCount(level);
                storageManager.create(stat);
            } else {
                stat.addLevelCount(level);
                storageManager.update(stat);
            }
        }
    }

    public DungeonExplorerActivityState getActivityState(long activityId) {
        DungeonExplorerActivityState state = this.storageManager.get(DungeonExplorerActivityState.class, activityId);
        return state;
    }

    public void addLog(long userId, int layer, int num, int mainCityLv) {
        try {
            RewardLog log = new RewardLog(0, 0, 0, String.valueOf(layer), String.valueOf(num), String.valueOf(mainCityLv));
            log.setLogName("dungeon_explorer");

            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add dungeonExplorer log error", e);
        }
    }

    public List<Reward> getViewItemLog(long userId) {
        List<UserDungeonExplorerItemLog> logs = this.storageManager.query(UserDungeonExplorerItemLog.class, userId);
        List<Reward> result = Lists.newArrayList();
        for (UserDungeonExplorerItemLog log : logs) {
            result.add(new Reward(log.getGid(), log.getLevel(), log.getCount()));
        }

        List<Reward> combinedUserDungeonExplorerItemLog = RewardUtil.combine(Lists.newArrayList(), result);

        return combinedUserDungeonExplorerItemLog;
    }


    public void createDungeonExplorerState(DungeonExplorerActivityState state) {
        this.storageManager.create(state);
    }

    public void createLocalRankScore(DungeonExplorerGlobalScore score) {
        this.storageManager.create(score);
    }


    public List<UserDungeonExplorerBattleReport> getBattleReport(UserDungeonExplorerActivity activity) {
        JdbcDBTool dbtool = GameStorageManager.getInstance().getDbTool();
        String sql = "select * from " + UserDungeonExplorerBattleReport.EntryTableName + " where user_id = ? and act_id=? and period = ? order by happen_time" +
                " desc";
        List<UserDungeonExplorerBattleReport> userDungeonExplorerBattleReports = dbtool.queryList(sql, UserDungeonExplorerBattleReport.class, new Object[]{activity.getUserId(),
                activity.getActivityId(), activity.getPeriod()});
        return userDungeonExplorerBattleReports;
    }

    public void clearBattleReport(long userId) {
        JdbcDBTool dbtool = GameStorageManager.getInstance().getDbTool();
        String sql = "delete from " + UserDungeonExplorerBattleReport.EntryTableName + " where user_id = ?";
        dbtool.executeUpdate(sql, new Object[]{userId});
    }

    public void clearUserDungeonExplorerActivity(UserDungeonExplorerActivity userActivity) {
        this.storageManager.getDbTool().executeUpdate("delete from " + UserDungeonExplorerActivity.EntryTableName + " where user_id = ? and period < ?",
                new Object[]{userActivity.getUserId(), userActivity.getPeriod() - 2});
    }

    public List<UserDungeonPayDetail> findUserDungeonPayDetails(long userId) {
        return this.storageManager.query(UserDungeonPayDetail.class, userId);
    }

    public List<Reward> getUserBuffs(long userId, long activityId, int period) {
        List<Reward> buffs = Lists.newArrayList();
        pickedBuffs(userId, activityId, period, buffs);
        layerBuffs(userId, buffs);
        payBuffs(userId, buffs);
        return buffs;
    }

    private void pickedBuffs(long userId, long activityId, int period, List<Reward> buffs) {
        UserDungeonExplorerActivity userActivity = getUserDungeonExplorerActivity(userId, activityId, period);
        if (userActivity != null) {
            List<Reward> combine = RewardUtil.combine(buffs, userActivity.getBuffs());
            buffs.clear();
            buffs.addAll(combine);
        }
    }

    private void layerBuffs(long userId, List<Reward> buffs) {
        UserDungeonExplorerLayerData userLayerData = getUserLayerData(userId);
        if (userLayerData != null) {
            List<Reward> cellBuffList = userLayerData.getCellDataMap().values().stream()
                    .filter(cell -> CellType.getTypeByRealValue(cell.getType()).equals(CellType.PickBuff) && StringUtils.isNotBlank(cell.getOtherInfos()))
                    .map(cell -> toRewards(GameUtility.convertStringToListByDelimiter(cell.getOtherInfos(), ";", Integer.class)))
                    .flatMap(cellBuffs -> cellBuffs.stream()).collect(Collectors.toList());
            List<Reward> combine = RewardUtil.combine(buffs, cellBuffList);
            buffs.clear();
            buffs.addAll(combine);
        }
    }

    private void payBuffs(long userId, List<Reward> buffs) {
        List<UserDungeonPayDetail> userPayDetails = findUserDungeonPayDetails(userId);
        if (userPayDetails != null) {
            List<Reward> buyBuffs = userPayDetails.stream()
                    .filter(detail -> detail.getState() <= PayDetailEnum.BuyYes.getValue())
                    .map(detail -> toRewards(detail.getBuffData()))
                    .flatMap(detail -> detail.stream())
                    .collect(Collectors.toList());
            List<Reward> combine = RewardUtil.combine(buffs, buyBuffs);
            buffs.clear();
            buffs.addAll(combine);
        }
    }

    private static List<Reward> toRewards(List<Integer> gidLevelList) {
        List<Reward> rewards = Lists.newArrayList();
        for (int i = 0; i < gidLevelList.size();) {
            int gid = gidLevelList.get(i++);
            int lvl = gidLevelList.get(i++);
            int rate = GlobalConf.instance.getPartBuffRateMax(gid);
            if (rate > 0) {
                rewards.add(new Reward(gid, lvl, 1));
            }
        }
        return rewards;
    }

    public void refreshBuffs(RPCRefreshMidasBuff.Response response, UserInfo user, DungeonExplorerActivityConf actConf, RPCRefreshMidasBuff.Request request) {
        int period = DungeonExplorerActivityManager.instance.getCurrentState().getPeriod();
        UserDungeonExplorerActivity userActivity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(user.getId(), actConf.getId(), period);
        Assertion.notNull(userActivity, "User dungeon explorer activity not exist, fatal error");
        int type = request.type;
        RefreshBuffType refreshBuffType = IdEnum.get(RefreshBuffType.class, type);
        switch (refreshBuffType) {
            case PACKAGES: {
                refreshMidasBuff(response, user, request. id, getUserBuffs(user.getId(), actConf.id(), period));
                break;
            }
            case DICE_1:
            case DICE_2: {
                int cellId = DungeonExplorerActivityManager.getIdByXy(request.x, request.y);
                UserDungeonExplorerLayerData layerData = DungeonExplorerService.instance.getUserLayerData(user.getId());
                Assertion.notNull(layerData, "user %d layer is not exist!", user.getId());
                DungeonExplorerCellObject cell = layerData.getCellDataMap().get(cellId);
                boolean canRefresh = cell.getType() == CellType.PickBuff.getType() && cell.getState() == CellState.Opened.getValue() && cell.getGid() > 0;
                Assertion.isTrue(canRefresh, RPCErrorType.ErrorDataError, "user %d refresh DungeonExplorer buffs cell id %d error.", user.getId(), cellId);
                RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), refreshDiceCost(cell.getRefreshBuffCount(), cell.getLevel()));
                List<Reward> userBuffs = getUserBuffs(user.getId(), actConf.id(), period);
                List<String> buffIds = genCellBuffs(cell.getGid(), cell.getLevel(), userBuffs);
                log(user.getId(), "refreshBuffs", String.join(";", buffIds), RewardUtil.toList(userBuffs));
                cell.setOtherInfos(String.join(";", buffIds));
                cell.addRefreshBuffCount(1);
                updateUserLayerData(layerData);
                response.refreshCost = refreshDiceCost(cell.getRefreshBuffCount(), cell.getLevel());
                response.buffDatas = getViewBuffs(GameUtility.convertStringToList(cell.getOtherInfos().replace(";", ","), Integer.TYPE));
                break;
            }
            default: {
                Assertion.isTrue(false, RPCErrorType.ErrorDataError, "user %d refresh DungeonExplorer buffs type %d error.", user.getId(), type);
            }
        }
    }

    /**
     * 刷新礼包里的buff
     * @param id      礼包ID
     */
    public void refreshMidasBuff(RPCRefreshMidasBuff.Response response, UserInfo user, int id, List<Reward> userBuffs) {
        HandOfMidasConf conf = PaymentConfManager.instance.getHandOfMidasConfGidKeyMap().get(id);
        Assertion.notNull(conf, RPCErrorType.ErrorDataError, "user %d. not found handOfMidas conf, gid:%d.", user.getId(), id);
        List<UserDungeonPayDetail> userDungeonPayDetails = findUserDungeonPayDetails(user.getId());
        UserDungeonPayDetail userDungeonPayDetail = null;
        for (UserDungeonPayDetail detail : userDungeonPayDetails) {
            if (detail.getGid() == id) {
                userDungeonPayDetail = detail;
                break;
            }
        }
        Assertion.notNull(userDungeonPayDetail, RPCErrorType.ErrorDataError, "user %d. not find %d payDetail data.", user.getId(), id);
        //Assertion.isTrue(userDungeonPayDetail.getState() == DungeonExplorerCellObject.PayDetailEnum.BuyYes.getValue(), RPCErrorType.ErrorDataError, "user %d. not buy %d, state %d", user.getId(), gid, userDungeonPayDetail.getState());
        Assertion.isTrue(userDungeonPayDetail.getBuffData() != null && !userDungeonPayDetail.getBuffData().isEmpty(), RPCErrorType.ErrorDataError, "user %d can not refresh buff.", user.getId());
        RewardService.getInstance().pay(user, GlobalType.freeMojo.id(), refreshCost(userDungeonPayDetail.getRefreshBuffTimes()));
        List<Integer> buffs = randomBuffs(conf, userBuffs);
        log(user.getId(), "refreshMidasBuff", GameUtility.convertListToString(buffs), RewardUtil.toList(userBuffs));
        userDungeonPayDetail.setBuffData(buffs);
        userDungeonPayDetail.addRefreshBuffTimes(1);
        userDungeonPayDetail.setLastUpdateSecond(Time.nowInt());
        updateUserPayDetail(userDungeonPayDetail);
        response.refreshCost = refreshCost(userDungeonPayDetail.getRefreshBuffTimes());
        response.buffDatas = getViewBuffs(userDungeonPayDetail.getBuffData());
    }

    /**
     * gid：302120968，302120972；level：1-7，11
     * gid：302120973，level：12
     * 
     * @param refreshTimes
     * @param level
     * @return
     */
    public Integer refreshDiceCost(int refreshTimes, int level) {
        RefreshBuffType type = level < 11 ? RefreshBuffType.DICE_1 : RefreshBuffType.DICE_2;
        List<Integer> costList = GlobalConf.instance.getDungeonFreshCostList(type);
        return costList.get(refreshTimes < costList.size() ? refreshTimes : costList.size() - 1);
    }

    public Integer refreshCost(int refreshTimes) {
        List<Integer> costList = GlobalConf.instance.getDungeonFreshCostList(RefreshBuffType.PACKAGES);
        return costList.get(refreshTimes < costList.size() ? refreshTimes : costList.size() - 1);
    }

    public void takeHandOfMidasReward(UserInfo userInfo, int gid, int buffGid, UserDungeonExplorerActivity userActivity) {
        DungeonExplorerActivityConf actConf = DungeonExplorerActivityManager.instance.getCurrentActivity();

        Assertion.isTrue(actConf != null, "Dungeon explorer activity not open");

        DungeonExplorerActivityState activityState = DungeonExplorerService.instance.getActivityState(actConf.getId());
        Assertion.isTrue(activityState.isStarted(), RPCErrorType.ErrorAllianceBattleServerMaintain, "Activity maybe not open, activity state is not started");
        HandOfMidasConf conf = PaymentConfManager.instance.getHandOfMidasConfGidKeyMap().get(gid);
        Assertion.isTrue(conf != null, RPCErrorType.ErrorDataError, "uid:%d,No found handOfMidas conf, id:%d, buffGid:%d", userInfo.getId(), gid, buffGid);
        List<UserDungeonPayDetail> userDungeonPayDetails = DungeonExplorerService.instance.findUserDungeonPayDetails(userInfo.getId());
        UserDungeonPayDetail userDungeonPayDetail = null;
        for (UserDungeonPayDetail detail : userDungeonPayDetails) {
            if (detail.getGid() == gid) {
                userDungeonPayDetail = detail;
                break;
            }
        }

        Assertion.isTrue(userDungeonPayDetail != null, RPCErrorType.ErrorDataError, "uid:%d not find %d payDetail data", userInfo.getId(), gid);

        Assertion.isTrue(userDungeonPayDetail.getState() == PayDetailEnum.BuyYes.getValue(), RPCErrorType.ErrorDataError,
                "uid:%d , %d payDetail data's state is not can take state, state %d", userInfo.getId(), gid, userDungeonPayDetail.getState());

        if (conf.getType() == GameEnums.PaymentType.handOfMidas1.id()) {
            Assertion.isTrue(buffGid != 0, RPCErrorType.ErrorDataError, "uid:%d , %d payDetail data's didnot choose a buffGid", userInfo.getId(), gid);
            Reward reward = null;
            int size = userDungeonPayDetail.getBuffData().size();
            for (int i = 0; i < size; i += 2) {
                Integer bGid = userDungeonPayDetail.getBuffData().get(i);
                if (buffGid == bGid) {
                    reward = new Reward(buffGid, userDungeonPayDetail.getBuffData().get(i + 1), 1);
                    userActivity.getBuffs().add(reward);

                    long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(buffGid, userDungeonPayDetail.getBuffData().get(i + 1));
                    DungeonExplorerBuffConf buffConf = ConfigManager.getInstance().getDungeonExplorerBuffConfMap().get(transferGid);
                    /*LoggerService.debug("Dungeon Explorer cal buff: pickBuff : userId {}, buffId:{},buffLv:{}, effectLst:{}",
                    userActivity.getUserId(), choosedBuff.gid, choosedBuff.level, conf.toString());*/
                    if (buffConf.getEffectGidAndValues().contains(DungeonExplorerEffectType.IncreaseSoldierRate.id())) {
                        //增加士兵数的部分
                        increaseSoldierNum(userActivity);
                    } else if (buffConf.getEffectGidAndValues().contains(DungeonExplorerEffectType.IncreaseZombieRate.id())) {
                        //增加丧尸兵的数目
                        increaseZoobieNum(userActivity);
                    }
                }
            }
            Assertion.isTrue(reward != null, RPCErrorType.ErrorDataError, "uid:%d , %d payDetail data's didnot cantain %d buffGid,buffData is %s", userInfo.getId(), gid, userDungeonPayDetail.getBuffData().toString());
            userDungeonPayDetail.setState(PayDetailEnum.UseYes.getValue());
            userDungeonPayDetail.setLastUpdateSecond(Time.nowInt());
            RewardService.getInstance().giveRewards(userInfo, userDungeonPayDetail.getCommonRewardList());
            recordItemGetLog(userDungeonPayDetail.getUserId(), userDungeonPayDetail.getCommonRewardList());
            updateUserPayDetail(userDungeonPayDetail);
            updateUserActivity(userActivity);
        } else {
            sendBuyRewards(userInfo, conf, userDungeonPayDetail, activityState, actConf, userDungeonPayDetail.getCommonRewardList());
        }
    }

    public List<ViewHandOfMidasBuyItem> getViewHandOfMidasBuyItemsWhenLogin(UserInfo user) {

        List<ViewHandOfMidasBuyItem> items = Lists.newArrayList();

        String paymentChannel = PaymentConfManager.instance.getPaymentChannel(user.getLoginChannel());
        HandOfMidasConf standHandOfMidisConf = PaymentConfManager.instance.getStandHandOfMidasConfByChannel(paymentChannel);
        ViewHandOfMidasBuyItem viewHandOfMidasBuyItem = getViewHandOfMidasBuyItemWhenLogin(user, standHandOfMidisConf);

        HandOfMidasConf handOfMidisConf = PaymentConfManager.instance.getHandOfMidasChannelConfByChannel(paymentChannel);
        items.add(viewHandOfMidasBuyItem);
        ViewHandOfMidasBuyItem viewHandOfMidasBuyItemGood = getViewHandOfMidasBuyItemWhenLogin(user, handOfMidisConf);
        items.add(viewHandOfMidasBuyItemGood);

        return items;
    }

    public ViewHandOfMidasBuyItem getViewHandOfMidasBuyItemWhenLogin(UserInfo user, HandOfMidasConf handOfMidisConf) {
        ViewHandOfMidasBuyItem viewHandOfMidasBuyItem = new ViewHandOfMidasBuyItem();

        viewHandOfMidasBuyItem.setConf(handOfMidisConf);

        viewHandOfMidasBuyItem.setUniqueId(user.getId() * 1000 + handOfMidisConf.getType());
        GameEnums.PaymentType curPaymentType = GameEnums.PaymentType.getPaymentTypeById(handOfMidisConf.getType());

        Assertion.isTrue(curPaymentType != null, RPCErrorType.ErrorDataError, "planner config payment type error in handOfMidas charge");
        viewHandOfMidasBuyItem.setType(curPaymentType.id());

        if (user.isRMBClient()) {
            viewHandOfMidasBuyItem.setPrice(handOfMidisConf.getRmbPrice());
        } else {
            viewHandOfMidasBuyItem.setPrice(handOfMidisConf.getPrice());
        }
        viewHandOfMidasBuyItem.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(handOfMidisConf.getPrice()));
        return viewHandOfMidasBuyItem;
    }

    public List<ViewHandOfMidasBuyItem> getViewHandOfMidasBuyItems(UserInfo user) {
        List<UserDungeonPayDetail> userDungeonPayDetails = DungeonExplorerService.instance.findUserDungeonPayDetails(user.getId());
        Map<Integer, UserDungeonPayDetail> transferDetailMap = Maps.newHashMap();
        for (UserDungeonPayDetail detail : userDungeonPayDetails) {
            transferDetailMap.put(detail.getPaymentType(), detail);
        }
        List<ViewHandOfMidasBuyItem> items = Lists.newArrayList();

        String paymentChannel = PaymentConfManager.instance.getPaymentChannel(user.getLoginChannel());
        HandOfMidasConf standHandOfMidisConf = PaymentConfManager.instance.getStandHandOfMidasConfByChannel(paymentChannel);
//        LoggerService.debug("paymentChannel={}", paymentChannel);
//        LoggerService.debug("standHandOfMidisConf:{}, {},{}", standHandOfMidisConf.getType(), standHandOfMidisConf.getGid(), standHandOfMidisConf.getConfKey());
        Assertion.isTrue(standHandOfMidisConf != null, RPCErrorType.ErrorActivityNoExists, "user :%d want to charge, config no exists ,channel:%s", user.getId(), paymentChannel);
        ViewHandOfMidasBuyItem viewHandOfMidasBuyItem = getViewHandOfMidasBuyItem(user, transferDetailMap, standHandOfMidisConf);

        HandOfMidasConf handOfMidisConf = PaymentConfManager.instance.getHandOfMidasChannelConfByChannel(paymentChannel);
        Assertion.isTrue(handOfMidisConf != null, RPCErrorType.ErrorActivityNoExists, "user :%d want to charge, config no exists ,channel:%s", user.getId(), paymentChannel);
        items.add(viewHandOfMidasBuyItem);
        //LoggerService.debug("handOfMidisConf:{}, {},{}", handOfMidisConf.getType(), handOfMidisConf.getGid(), handOfMidisConf.getConfKey());
        ViewHandOfMidasBuyItem viewHandOfMidasBuyItemGood = getViewHandOfMidasBuyItem(user, transferDetailMap, handOfMidisConf);
        items.add(viewHandOfMidasBuyItemGood);

        return items;
    }

    public ViewHandOfMidasBuyItem getViewHandOfMidasBuyItem(UserInfo user, Map<Integer, UserDungeonPayDetail> transferDetailMap, HandOfMidasConf handOfMidisConf) {
        UserDungeonPayDetail payDetail = transferDetailMap.get(handOfMidisConf.getType());
        DungeonExplorerActivityState currentState = DungeonExplorerActivityManager.instance.getCurrentState();
        UserDungeonExplorerActivity userActivity = getUserDungeonExplorerActivity(user.getId(), currentState.getActivityId(), currentState.getPeriod());
        ViewHandOfMidasBuyItem viewHandOfMidasBuyItem = new ViewHandOfMidasBuyItem();
        viewHandOfMidasBuyItem.setConf(handOfMidisConf);
        if (payDetail == null) {
            payDetail = new UserDungeonPayDetail(user.getId());
            payDetail.setGid(handOfMidisConf.getGid());
            payDetail.setLastUpdateSecond(Time.nowInt());
            payDetail.setPaymentType(handOfMidisConf.getType());
            List<Reward> userBuffs = getUserBuffs(userActivity.getUserId(), userActivity.getActivityId(), userActivity.getPeriod());
            List<Integer> buffs = randomBuffs(handOfMidisConf, userBuffs);
            log(user.getId(), "refreshMidasBuff", GameUtility.convertListToString(buffs), RewardUtil.toList(userBuffs));
            payDetail.setBuffData(buffs);
            payDetail.setRefreshBuffTimes(0);
            payDetail.setCommonRewards(handOfMidisConf.transferRewardToArray(handOfMidisConf.getRewards()));

            viewHandOfMidasBuyItem.canDo = PayDetailEnum.BuyNone.getValue();
            this.storageManager.create(payDetail);
        } else {
            //LoggerService.debug("Set payDetail Giod before:{}", payDetail.getGid());
            if (payDetail.getGid() != handOfMidisConf.getGid()) {
                payDetail.setGid(handOfMidisConf.getGid());
                updateUserPayDetail(payDetail);
            }

            //LoggerService.debug("Set payDetail Giod After:{}", payDetail.getGid());
            if ((payDetail.getState() == PayDetailEnum.UseYes.getValue() || payDetail.getState() == PayDetailEnum.BuyNone.getValue())
                    && !Time.isSameWeek(payDetail.getLastUpdateSecond() * 1000L, Time.nowLong())) {
                payDetail.setState(PayDetailEnum.BuyNone.getValue());
                payDetail.setLastUpdateSecond(Time.nowInt());
                List<Reward> userBuffs = getUserBuffs(user.getId(), userActivity.getActivityId(), userActivity.getPeriod());
                List<Integer> buffs = randomBuffs(handOfMidisConf, userBuffs);
                log(user.getId(), "refreshMidasBuff-else", GameUtility.convertListToString(buffs), RewardUtil.toList(userBuffs));
                payDetail.setBuffData(buffs);
                payDetail.setRefreshBuffTimes(0);
                payDetail.setCommonRewards(handOfMidisConf.transferRewardToArray(handOfMidisConf.getRewards()));
                updateUserPayDetail(payDetail);
            }
            viewHandOfMidasBuyItem.canDo = payDetail.getState();
        }
        viewHandOfMidasBuyItem.setConf(handOfMidisConf);
        viewHandOfMidasBuyItem.buffDatas = getViewBuffs(payDetail.getBuffData());
        HandOfMidasConf conf = PaymentConfManager.instance.getHandOfMidasConfGidKeyMap().get(GlobalType.itemDungeonPack2.id());
        for (Reward reward : conf.getRewards()) {
            long tranferGid = DungeonExplorerItemConf.transferItemIdByLevel(reward.getId(), reward.getLevel());
            DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(tranferGid);
            if (itemConf != null && CellType.getCellTypeByTwoOriginalValue(itemConf.getType(), itemConf.getSubType()) == CellType.PickBuff) {
                viewHandOfMidasBuyItem.showRate = showCellRollRate(itemConf.getGid(), itemConf.getLevel());
            }
        }
        viewHandOfMidasBuyItem.setRefreshCost(refreshCost(payDetail.getRefreshBuffTimes()));
        viewHandOfMidasBuyItem.setUniqueId(user.getId() * 1000 + handOfMidisConf.getType());
        GameEnums.PaymentType curPaymentType = GameEnums.PaymentType.getPaymentTypeById(handOfMidisConf.getType());

        Assertion.isTrue(curPaymentType != null, RPCErrorType.ErrorDataError, "planner config payment type error in handOfMidas charge");
        viewHandOfMidasBuyItem.setType(curPaymentType.id());

        if (user.isRMBClient()) {
            viewHandOfMidasBuyItem.setPrice(handOfMidisConf.getRmbPrice());
        } else {
            viewHandOfMidasBuyItem.setPrice(handOfMidisConf.getPrice());
        }
        viewHandOfMidasBuyItem.setAOZCoinPrice(AOZCoinPayService.getAOZCoinFromUsd(handOfMidisConf.getPrice()));
        return viewHandOfMidasBuyItem;
    }

    private List<Integer> randomBuffs(HandOfMidasConf conf, List<Reward> userBuffs) {
        List<String> buffs = Lists.newArrayList();
        for (Reward reward : conf.getRewards()) {
            long tranferGid = DungeonExplorerItemConf.transferItemIdByLevel(reward.getId(), reward.getLevel());
            DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(tranferGid);
            if (itemConf != null && CellType.getCellTypeByTwoOriginalValue(itemConf.getType(), itemConf.getSubType()) == CellType.PickBuff) {
                buffs.addAll(genCellBuffs(itemConf.getGid(), itemConf.getLevel(), userBuffs));
            }
        }

        List<Integer> buffDatas = Lists.newArrayList();
        for (String str : buffs) {
            buffDatas.add(Integer.parseInt(str));
        }

        return buffDatas;
    }

    private List<Integer> getCommonRewards(HandOfMidasConf conf) {
        List<Integer> rewardIntArr = Lists.newArrayList();
        for (Reward reward : conf.getRewards()) {
            long tranferGid = DungeonExplorerItemConf.transferItemIdByLevel(reward.getId(), reward.getLevel());
            DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(tranferGid);
            //如果地牢拾取道具增加进去
            if (itemConf != null && CellType.getCellTypeByTwoOriginalValue(itemConf.getType(), itemConf.getSubType()) == CellType.PickItem) {
                rewardIntArr.add(reward.getId());
                rewardIntArr.add(reward.getCount());
                rewardIntArr.add(reward.getLevel());
            } else {
                //如果是游戏内道具也增加进去
                ItemConf.ItemLevelConf itemLevelConf = ItemConfManager.getInstance().getItemLevelConf(reward.getId(), reward.getLevel());
                if (itemLevelConf != null) {
                    rewardIntArr.add(reward.getId());
                    rewardIntArr.add(reward.getCount());
                    rewardIntArr.add(reward.getLevel());
                } else {
                    LoggerService.error("Planner config is error, HandOfMidas conf is not the correct type:config key:{}, gid:{}", conf.getConfKey(), conf.getGid());
                }
            }
        }

        return rewardIntArr;
    }

    private List<ViewBuffData> getViewBuffs(List<Integer> buffDatas) {
        int size = buffDatas.size();
        List<ViewBuffData> viewBuffDataList = Lists.newArrayList();
        for (int index = 0; index < size; index += 2) {
            ViewBuffData viewBuffData = new ViewBuffData();
            viewBuffData.gid = buffDatas.get(index);
            viewBuffData.level = buffDatas.get(index + 1);
            Long transferBuffId = DungeonExplorerItemConf.transferItemIdByLevel(viewBuffData.gid, viewBuffData.level);
            DungeonExplorerBuffConf buffConf = ConfigManager.getInstance().getDungeonExplorerBuffConfMap().get(transferBuffId);
            viewBuffData.num = 1;
            viewBuffData.weight = buffConf.getWeight();
            viewBuffData.showType = buffConf.getType();
            viewBuffData.effect = buffConf.getEffectShow();
            viewBuffData.icon = buffConf.getIcon();
            viewBuffDataList.add(viewBuffData);
        }
        return viewBuffDataList;
    }

    public void paySuccessByGid(UserInfo user, HandOfMidasConf conf, UserDungeonPayDetail detail) {
        DungeonExplorerActivityState activityState = DungeonExplorerActivityManager.instance.getCurActivityState();
        DungeonExplorerActivityConf currentActivity = DungeonExplorerActivityManager.instance.getCurrentActivity();
        if (activityState == null || currentActivity == null) {
            LoggerService.error("This pay is illegal, it is not dealed,uid:{}", detail.getUserId());
            return;
        }
        int nowInt = Time.nowInt();

        //如果可能的重复支付情况不执行发奖，记录文本日志，客服需要查找订单情况进行退款
        if ((detail.getState() == PayDetailEnum.UseYes.getValue() || detail.getState() == PayDetailEnum.BuyYes.getValue())
                && Time.isSameWeek(detail.getLastUpdateSecond() * 1000L, Time.nowLong())) {
            LoggerService.error("uid:{} may buy more than one, this pay success will not send reward.gid:{}, state:{}", user.getId(), detail.getUserId(), detail.getState());
            return;
        }
        if (nowInt >= activityState.getStartTime() && nowInt < activityState.getStartTime() + currentActivity.getLastHour() * 3600) {
            sendBuyRewards(user, conf, detail, activityState, currentActivity, detail.getCommonRewardList());
        } else {
            LoggerService.debug("Dungeon activity :{} , period:{}, is out of data, the reward will get by next period", currentActivity.getId(), activityState.getPeriod());
            detail.setLastUpdateSecond(nowInt);
            detail.setState(PayDetailEnum.BuyYes.getValue());
            detail.setRefreshBuffTimes(0);
        }
        updateUserPayDetail(detail);
    }

    public void sendBuyRewards(UserInfo user, HandOfMidasConf conf, UserDungeonPayDetail detail, DungeonExplorerActivityState activityState, DungeonExplorerActivityConf currentActivity, List<Reward> rewards) {
        if (conf.getType() == GameEnums.PaymentType.handOfMidas1.id()) {
            detail.setState(PayDetailEnum.BuyYes.getValue());
            detail.setRefreshBuffTimes(0);
            detail.setLastUpdateSecond(Time.nowInt());
            updateUserPayDetail(detail);
            return;
        }
        UserDungeonExplorerActivity userActivity = this.getUserDungeonExplorerActivity(user.getId(), currentActivity.getId(), activityState.getPeriod());
        //用户没有参与下一期地牢，没有初始化用户地牢活动数据的时候
        if (userActivity == null) {
            LoggerService.error("User dungeon activity is null, autual not happen , uid:{}, actId:{}, period:{}", user.getId(), currentActivity.getId(), activityState.getPeriod());
            detail.setState(PayDetailEnum.BuyYes.getValue());
            detail.setRefreshBuffTimes(0);
        } else {
            //用户能正常获取到当前的地牢活动数据的时候，发给当前活动地牢数据对象
            for (Reward reward : rewards) {
                long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(reward.getId(), reward.getLevel());
                DungeonExplorerItemConf dungeonExplorerItemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferGid);
                if (dungeonExplorerItemConf == null) {
                    RewardService.getInstance().giveReward(user, reward, true);
                    List<Reward> recordItems = Lists.newArrayList();
                    recordItems.add(reward);
                    recordItemGetLog(user.getId(), recordItems);
                } else if (CellType.getCellTypeByTwoOriginalValue(dungeonExplorerItemConf.getType(),
                        dungeonExplorerItemConf.getSubType()) == CellType.PickBossBomb) {

                    RewardUtil.combine(userActivity.getItems(), reward);
                    updateUserActivity(userActivity);
                } else {
                    LoggerService.error("user :{} buy gid:{} config error, the reward type is not right:{}, reward:{}", user.getId(), detail.getGid(),
                            CellType.getCellTypeByTwoOriginalValue(dungeonExplorerItemConf.getType(),
                                    dungeonExplorerItemConf.getSubType()).getType(), reward.toString());
                }
            }
            detail.setState(PayDetailEnum.UseYes.getValue());
        }

        detail.setLastUpdateSecond(Time.nowInt());
        updateUserPayDetail(detail);
    }

    public UserDungeonPayDetail getUserDungeonPayByGid(long userId, int gid) {
        List<UserDungeonPayDetail> userDungeonPayDetails = DungeonExplorerService.instance.findUserDungeonPayDetails(userId);
        for (UserDungeonPayDetail detail : userDungeonPayDetails) {
            if (detail.getGid() == gid) {
                return detail;
            }
        }
        return null;
    }

    public RPCClearOutDungeonLayer.Response clearOutDungeonLayer(UserDungeonExplorerActivity userActivity, UserDungeonExplorerLayerData userLayerData) {
        //扣除消耗
        UserInfo user = AccountService.instance.getUserInfo(userActivity.getUserId());
        RewardService.getInstance().pay(user, GlobalType.mojo.id(), GlobalConf.instance.getDungeonClearCost());
        RPCClearOutDungeonLayer.Response response = new RPCClearOutDungeonLayer.Response();
        //设置允许进入下一层
        userActivity.setCanEnterNextLayer(CanEnterNextStatus.Can.getValue());
        //设置全部可见
        userActivity.setAllOpenStatus(CellsAllOpenStatus.Yes.getValue());

        List<Integer> cellIdPartNums = Lists.newArrayList();

        List<ViewCellItem> actItemAutoPicked = Lists.newArrayList();
        List<ViewCellItem> normalItemAutoPicked = Lists.newArrayList();

        for (DungeonExplorerCellObject cellData : userLayerData.getCellDataMap().values()) {
            if (cellData.getState() == CellState.Complete.getValue()) {
                continue;
            }
            CellType cellType = CellType.getTypeByRealValue(cellData.getType());
            //单独处理普通怪
            switch (cellType) {
                case Monster:
                case Building:
                case Boss: {
                    long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(cellData.getGid(), cellData.getLevel());
                    DungeonExplorerMonsterConf monsterConf = ConfigManager.getInstance().getDungeonExplorerMonsterConfMap().get(transferGid);

                    //缓存参战兵种信息，用来生成参战战报
                    Map<Integer, Integer> joinSoldierMap = Maps.newHashMap();
                    UserDungeonArmy userDungeonArmy = DungeonExplorerService.instance.getUserDungeonArmy(userLayerData.getUserId());
                    joinSoldierMap = GameUtility.add(joinSoldierMap, userDungeonArmy.getSoldierMap());
                    boolean isAttackWin = true;
                    List<Long> damageResList = dealDungeonLogic(isAttackWin, userLayerData, cellData, userActivity, null, null);
                    int partNum = damageResList.get(0).intValue();
                    List<Reward> rewards = Lists.newArrayList();
                    if (partNum > 0) {
                        rewards.add(new Reward(DungeonExplorerItemConf.partGid, DungeonExplorerItemConf.partLevel, partNum));
                    }
                    generateDungeonBattleReport(userActivity, monsterConf, joinSoldierMap, userDungeonArmy.getSoldierMap(), true,
                            0L, null, Maps.newHashMap(), DungeonExplorerItemConf.ReportType.Clearout.getType(), damageResList.get(1),
                            cellData.getType(), rewards);
                    cellIdPartNums.add(DungeonExplorerActivityManager.idToX(cellData.getId()));
                    cellIdPartNums.add(DungeonExplorerActivityManager.idToY(cellData.getId()));
                    cellIdPartNums.add(partNum);
                    response.winAllPartNum += partNum;
                }
                break;
                case PickOldBox: {
                    List<Integer> res = Lists.newArrayList();
                    long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(cellData.getGid(), cellData.getLevel());
                    DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferGid);

                    if (itemConf.getMojos().size() == 0 || itemConf.getMojos().get(0) == 0) {
                        randomSupplyBoxOpen(res, itemConf);
                    }

                    //发放奖励
                    List<Reward> rewards = Lists.newArrayList();
                    int resSize = res.size();
                    for (int i = 0; i < resSize; i = i + 3) {
                        rewards.add(new Reward(res.get(i), res.get(i + 1), res.get(i + 2)));
                    }
                    //将掉落活动道具的类型格子更新为道具类型和数据
                    if (itemConf.getSubType() == DungeonExplorerItemConf.DungeonBoxItemType.ActivityItem.getType() && rewards.size() == 1) {
                        Reward activityItem = rewards.get(0);
                        long randomItemTransferGid = DungeonExplorerItemConf.transferItemIdByLevel(activityItem.getId(), activityItem.getLevel());
                        DungeonExplorerItemConf randomItemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(randomItemTransferGid);
                        ViewCellItem viewCellItem = getViewCellItemForClientShow(cellData);
                        normalItemAutoPicked.add(viewCellItem);
                        if (randomItemConf.getType() == DungeonItemType.Part.getType() || randomItemConf.getType() == DungeonItemType.Energy.getType()) {
                            replaceCellObjContent(user.getId(), cellData, activityItem, rewards.size(), getUserBuffs(user.getId(), userActivity.getActivityId(), userActivity.getPeriod()));
                            //当前活动类型的道具清空不返回
                            rewards.clear();
                            //添加替换的空格子位置数据下发,客户端用来消除原来箱子位置使用
                            cellData.setState(CellState.Opened.getValue());
                        } else {
                            RewardUtil.combine(userActivity.getItems(), activityItem);
                            ViewCellItem actViewCellItem = getViewCellItemForClientShow(cellData);
                            actViewCellItem.items.add(activityItem);
                            actItemAutoPicked.add(actViewCellItem);
                            //更新格子状态为已经拾取
                            cellData.setState(CellState.Complete.getValue());
                        }
                    } else {
                        if (rewards.size() > 0) {
                            recordItemGetLog(userActivity.getUserId(), rewards);
                            RewardService.getInstance().giveRewards(user, rewards);
                        }
                        //不区分是不是有奖励均添加替换的空格子位置数据下发,客户端用来展示消除原来箱子位置使用
                        ViewCellItem viewCellItem = getViewCellItemForClientShow(cellData);
                        viewCellItem.items = rewards;
                        normalItemAutoPicked.add(viewCellItem);
                        cellData.setState(CellState.Complete.getValue());
                    }
                }
                break;
                case PickBomb:
                case PickDope:
                case PickRareSupplyBoxKey:
                case PickAidBox:
                case PickBossBomb: {
                    this.pickUpItem(userActivity, userLayerData, cellData);
                    List<Reward> autoPickedActItem = Lists.newArrayList();
                    ViewCellItem viewCellItem = getViewCellItemForClientShow(cellData);
                    autoPickedActItem.add(new Reward(cellData.getGid(), cellData.getLevel(), cellData.getCount()));
                    viewCellItem.items = autoPickedActItem;
                    actItemAutoPicked.add(viewCellItem);
                    cellData.setState(CellState.Complete.getValue());
                }
                break;
                default:
                    cellData.setState(CellState.Opened.getValue());
            }
        }
        userActivity.setClearStatus(1);
        updateUserActivity(userActivity);
        //刷新排行榜数据
        if (userActivity.getPartNum() > 0) {
            DungeonExplorerActivityManager.instance.refreshDungeonExplorerGlobalScoreToCross(userActivity.getUserId(), userActivity.getPartNum());
        }
        response.cellIdMapPartNum = cellIdPartNums;
        response.actCellItems = actItemAutoPicked;
        response.normalCellItems = normalItemAutoPicked;
        return response;
    }

    private ViewCellItem getViewCellItemForClientShow(DungeonExplorerCellObject cellData) {
        ViewCellItem viewCellItem = new ViewCellItem();
        viewCellItem.x = DungeonExplorerActivityManager.idToX(cellData.getId());
        viewCellItem.y = DungeonExplorerActivityManager.idToY(cellData.getId());
        return viewCellItem;
    }

    // *****************************2021.09.01 以下为玩家过期剩余道具的登录回收转换操作***********************
    public void processLogin(UserInfo user) {
        DungeonExplorerActivityConf actConf = DungeonExplorerActivityManager.instance.getCurrentActivity();
        if (actConf == null) {
            LoggerService.debug("Dungeon Explorer act is not exists.");
            return;
        }
        DungeonExplorerActivityState state = DungeonExplorerActivityManager.instance.getCurActivityState();
        if (state == null) {
            LoggerService.debug("Dungeon Explorer act state is not exists.");
            return;
        }
        UserDungeonExplorerActivity userAct = this.getUserDungeonExplorerActivity(user.getId(), state.getActivityId(), state.getPeriod());
        if (userAct == null) {
            LoggerService.debug("Dungeon Explorer user {} act is not exists.", user.getId());
            return;
        }
        if (userAct.getIsSendUnUsedItem() > 0) {
            LoggerService.debug("Dungeon Explorer user {} act is already deal unused item, IsSendUnUsedItem :{}", user.getId(), userAct.getIsSendUnUsedItem());
            return;
        }
        List<Reward> rewardItems = Lists.newArrayList();
        int itemNum = 0;
        if (Time.nowInt() < state.getStartTime()) {
            for (Reward actItm : userAct.getItems()) {
                if (actItm.getCount() > 0) {
                    itemNum += actItm.getCount();
                    Reward r = new Reward(67174429, 0, actItm.getCount() * GlobalConf.instance.getDungeonItemExchangeMaterialsRate());
                    RewardUtil.combine(rewardItems, r);
                }
            }
            if (rewardItems.size() > 0) {
                LoggerService.debug("Dungeon Explorer user {} act is deal unused item.", user.getId());
                Mails.sendDungeonExplorerUnusedItemReward(userAct.getUserId(), actConf.getId(), itemNum, rewardItems);
            }
            userAct.setIsSendUnUsedItem(1);
            this.updateUserActivity(userAct);
        } else {
            LoggerService.debug("Dungeon Explorer user {} act is not at deal unused item, IsSendUnUsedItem :{}", user.getId(), userAct.getIsSendUnUsedItem());
        }
    }

    // *****************************2021.09.01 以上为玩家过期剩余道具的登录回收转换操作***********************
    // *****************************以下至文件尾部为测试方法不要调用******************************************

    public int testResetUserActivityData(long userId) {
        DungeonExplorerActivityConf currentActivity = DungeonExplorerActivityManager.instance.getCurrentActivity();
        UserDungeonExplorerActivity activity = getUserDungeonExplorerActivity(userId, currentActivity.getId(), DungeonExplorerActivityManager.instance.getCurrentState().getPeriod());
        UserDungeonExplorerLayerData layer = this.storageManager.getCross(UserDungeonExplorerLayerData.class, userId);
        UserDungeonArmy army = this.storageManager.getCross(UserDungeonArmy.class, userId);
        this.storageManager.delete(army);
        this.storageManager.delete(activity);
        this.storageManager.delete(layer);
        if (currentActivity == null) {
            LoggerService.error("Activity not open.");
            return -1;
        }
        //充值玩家购买数据情况，进用于测试
        testResetUserActivityPayDetails(userId);
        //重置后默认刷新用户数据,21.02.19 - 如果测试批量生产地图需要注释掉下述代码
        activity = DungeonExplorerService.instance.createUserActivity(userId, currentActivity.getId());
        activity.setCanEnterNextLayer(CanEnterNextStatus.Cannot.getValue());
        DungeonExplorerService.instance.initLayer(activity);
        return 1;
    }

    public void testUpdateUserActivity(UserDungeonExplorerActivity activity) {
        updateUserActivity(activity);
    }

    public void testUpdateUserLayerData(UserDungeonExplorerLayerData layerData) {
        updateUserLayerData(layerData);
    }

    public int testAddCellData(long userId, int addTargetId, int addTargetLevel) {
        try {
            int cellId = -1;
            UserDungeonExplorerLayerData layerData = this.storageManager.getCross(UserDungeonExplorerLayerData.class, userId);
            for (DungeonExplorerCellObject cellObj : layerData.getCellDataMap().values()) {
                if (CellType.None.getType() == cellObj.getType()) {
                    cellId = cellObj.getId();
                    break;
                }
            }

            if (cellId == -1) {
                return cellId;
            }
            UserDungeonExplorerActivity activity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(userId, DungeonExplorerActivityManager.instance.getCurrentActivityId(), DungeonExplorerActivityManager.instance.getCurrentState().getPeriod());
            DungeonExplorerMapCreateConf mapConf = ConfigManager.getInstance().getDungeonExplorerMapCreateConfMap().get(activity.getLayers());
            int addCount = 1;
            long transferGid = DungeonExplorerItemConf.transferItemIdByLevel(addTargetId, ConfUtil.getDataLevel(addTargetLevel));
            DungeonExplorerMonsterConf monsterConf = ConfigManager.getInstance().getDungeonExplorerMonsterConfMap().get(transferGid);
            if (monsterConf != null) {
                DungeonExplorerCellObject cellObj = new DungeonExplorerCellObject(cellId, mapConf.getRandomFloorTile(), CellType.getCellTypeByTwoOriginalValue(monsterConf.getType(), -1).getType(), monsterConf.getGid(), monsterConf.getLevel(), addCount, "", CellState.Normal.getValue());
                layerData.getCellDataMap().put(cellObj.getId(), cellObj);
                updateUserLayerData(layerData);
                return cellId;
            }
            long transferItemGid = DungeonExplorerItemConf.transferItemIdByLevel(addTargetId, ConfUtil.getDataLevel(addTargetLevel));
            DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferItemGid);
            if (itemConf != null) {
                CellType cellType = CellType.getCellTypeByTwoOriginalValue(itemConf.getType(), itemConf.getSubType());
                if (cellType == CellType.PickBuff || cellType == CellType.PickItem || cellType == CellType.PickMedicalEnergy || 
                    cellType == CellType.PickSupplyBox || cellType == CellType.PickOldBox || cellType == CellType.PickBomb ||
                    cellType == CellType.PickBossBomb || cellType == CellType.PickRareSupplyBoxKey || cellType == CellType.PickAidBox ||
                    cellType == CellType.PickPart) {
                    if (cellType == CellType.PickPart) {
                        addCount = itemConf.getEffectValue().get(0);
                    }
                    String buffStr = "";
                    if (cellType == CellType.PickBuff) {
                        List<Reward> userBuffs = getUserBuffs(activity.getUserId(), activity.getActivityId(), activity.getPeriod());
                        List<String> buffs = genCellBuffs(itemConf.getGid(), itemConf.getLevel(), userBuffs);
                        log(userId, "testAddCellData", String.join(";", buffs), RewardUtil.toList(userBuffs));
                        buffStr = String.join(";", buffs);
                    }
                    DungeonExplorerCellObject cellObj = new DungeonExplorerCellObject(cellId, mapConf.getRandomFloorTile(), cellType.getType(), itemConf.getGid(), itemConf.getLevel(), addCount, buffStr, CellState.Normal.getValue());
                    layerData.getCellDataMap().put(cellObj.getId(), cellObj);
                    updateUserLayerData(layerData);
                    return cellId;
                }
            }
            DungeonExplorerShopConf shopConf = ConfigManager.getInstance().getDungeonExplorerShopConfMap().get(transferItemGid);
            if (shopConf != null) {
                DungeonNumWeight shopItemNum = shopConf.getRandomShopNumFactory().get();
                String dataStr = randomShopItems(shopConf, shopItemNum);
                DungeonExplorerCellObject cellObj = new DungeonExplorerCellObject(cellId, mapConf.randomCellFloorId(), CellType.Shop.getType(), shopConf.getGid(), shopConf.getLevel(), 1, dataStr, CellState.Normal.getValue());
                layerData.getCellDataMap().put(cellId, cellObj);
                updateUserLayerData(layerData);
                return cellId;
            }
        } catch (Exception e) {
            LoggerService.error("There error happened", e);
            return -2;
        }
        return -9999;
    }

    public int testAddDungeonItem(long userId, int addTargetId, int addTargetLevel, int addTargetCount) {
        try {
            int cellId = 1;
            UserDungeonExplorerActivity activity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(userId, DungeonExplorerActivityManager.instance.getCurrentActivityId(), DungeonExplorerActivityManager.instance.getCurrentState().getPeriod());
            long transferItemGid = DungeonExplorerItemConf.transferItemIdByLevel(addTargetId, ConfUtil.getDataLevel(addTargetLevel));
            DungeonExplorerItemConf itemConf = ConfigManager.getInstance().getDungeonExplorerItemConfMap().get(transferItemGid);
            if (itemConf != null) {
                CellType cellType = CellType.getCellTypeByTwoOriginalValue(itemConf.getType(),
                        itemConf.getSubType());
                if (cellType == CellType.PickDope || cellType == CellType.PickBomb || cellType == CellType.PickBossBomb ||
                    cellType == CellType.PickAidBox || cellType == CellType.PickRareSupplyBoxKey) {
                    RewardUtil.combine(activity.getItems(), new Reward(itemConf.getGid(), itemConf.getLevel(), addTargetCount));
                    updateUserActivity(activity);
                    return cellId;
                }
            }
            return -1;
        } catch (Exception e) {
            LoggerService.error("There error happened", e);
            return -2;
        }
    }

    public int testCompleteOneCell(long userId, int cellId) {
        try {
            UserDungeonExplorerLayerData layerData = this.storageManager.getCross(UserDungeonExplorerLayerData.class, userId);
            DungeonExplorerCellObject cell = layerData.getCellDataMap().get(cellId);
            if (cell == null || cell.getState() == CellState.Complete.getValue()) {
                return -1;
            }
            cell.setState(CellState.Complete.getValue());
            updateUserLayerData(layerData);
            return cellId;
        } catch (Exception e) {
            LoggerService.error("There error happened", e);
            return -2;
        }
    }

    public void testResetUserActivityPayDetails(long userId) {
        String sql = "select * from " + UserDungeonPayDetail.ENTRY_TABLE + " where user_id = ?";
        List<UserDungeonPayDetail> details = this.storageManager.getDbTool().queryList(sql, UserDungeonPayDetail.class, new Object[]{userId});
        for (UserDungeonPayDetail detail : details) {
            detail.setState(PayDetailEnum.BuyNone.getValue());
            detail.setRefreshBuffTimes(0);
            detail.setLastUpdateSecond(Time.nowInt());
            updateUserPayDetail(detail);
        }
        // 删除当日的订单以便再次购买
        String sql2 = "select * from " + PaymentRecord.EntryTableName + " where user_id = ? and `type` = ?";
        List<PaymentRecord> records = this.getStorageManager().getDbTool().queryList(sql2, PaymentRecord.class, new Object[]{ userId, GameEnums.PaymentType.handOfMidas1.id() });
        for (PaymentRecord record : records) {
            if (Time.isSameDay(record.getCreateTime(), Time.nowLong())) {
                this.getStorageManager().getDbTool().delete(record);
            }
        }
    }

    public void testCureAmry(UserInfo user) {
        UserDungeonExplorerActivity userDungeonExplorerActivity = getUserDungeonExplorerActivity(user.getId(), DungeonExplorerActivityManager.instance.getCurrentActivityId(), DungeonExplorerActivityManager.instance.getCurrentState().getPeriod());
        cureArmy(user, userDungeonExplorerActivity);
    }

    public List<Integer> testGetDungeonBuffList(long userId, int itemGid) {
        try {
            UserDungeonExplorerActivity activity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(userId, DungeonExplorerActivityManager.instance.getCurrentActivityId(), DungeonExplorerActivityManager.instance.getCurrentState().getPeriod());
            BattleTroopData troopData = new BattleTroopData();
            troopData.troopId = -1;
            troopData.userId = userId;
            troopData.armyId = -1;
            troopData.arriveTime = 0;
            troopData.arriveFrame = 0;
            troopData.userView = ViewService.instance.createBattleUserView(userId, GameEnums.CityBattleRole.none, false, null);
            Reward useItem = null;
            if (itemGid != 0) {
                useItem = new Reward(itemGid, 0, 1);
            }
            Map<Integer, Integer> dungeonEffectMap = calAllBuffEffects(activity, useItem);
            addAttackDungeonEffects(dungeonEffectMap, activity.getUserId());
            addAddHpDungeonEffects(dungeonEffectMap, activity.getUserId());
            Map<Integer, Integer> originalEffectMap = GameUtility.convertIntListToMap(troopData.userView.battleTechs);
            mergeEffectMap(originalEffectMap, dungeonEffectMap);
            List<Integer> effectList = GameUtility.convertMapToIntList(originalEffectMap);
            return effectList;
        } catch (Exception e) {
            LoggerService.error("There error happened", e);
            return null;
        }
    }

    public Map<Long, List<Integer>> testGetDungeonBuffBattleList(long userId) {
        try {
            Map<Long, List<Integer>> resultMap = Maps.newHashMap();
            UserDungeonExplorerActivity activity = DungeonExplorerService.instance.getUserDungeonExplorerActivity(userId, DungeonExplorerActivityManager.instance.getCurrentActivityId(), DungeonExplorerActivityManager.instance.getCurrentState().getPeriod());
            JdbcDBTool dbTool = storageManager.getDbTool();
            String sql = "select * from " + UserDungeonExplorerBattleReport.EntryTableName + " where user_id = ? and play_back_id != 0 order by id desc limit 1";
            List<UserDungeonExplorerBattleReport> userDungeonExplorerBattleReports = dbTool.queryList(sql, UserDungeonExplorerBattleReport.class, new Object[]{activity.getUserId()});
            UserDungeonExplorerBattleReport userDungeonExplorerBattleReport = null;
            if (userDungeonExplorerBattleReports.size() > 0) {
                userDungeonExplorerBattleReport = userDungeonExplorerBattleReports.get(0);
            }
            if (userDungeonExplorerBattleReport != null) {
                String newSql = "select * from " + BattleReport.EntryTableName + " where id = ? order by id desc limit 1";
                long realId = userDungeonExplorerBattleReport.getPlayBackId() / 10000;
                List<BattleReport> battleReportList = dbTool.queryList(newSql, BattleReport.class, new Object[]{realId});
                BattleReport battleReport = null;
                if (battleReportList.size() > 0) {
                    battleReport = battleReportList.get(0);
                } else {
                    throw new RuntimeException("error data");
                }
                BattleData battleData = MyMessagePack.getInstance().read(battleReport.getData(), BattleData.class);
                BattleTroopData userBTD = null;
                BattleTroopData npcBTD = null;
                for (BattleTroopData btd : battleData.marchingTroops) {
                    if (btd.userId == userId) {
                        userBTD = btd;
                    }
                    if (btd.userId == UserInfo.NPC_USER) {
                        npcBTD = btd;
                    }
                }
                resultMap.put(userId, userBTD.userView.battleTechs);
                resultMap.put(npcBTD.userId, npcBTD.userView.battleTechs);
                return resultMap;
            }
            return resultMap;
        } catch (Exception e) {
            LoggerService.error("There error happened", e);
            return null;
        }
    }

    private void log(long userId, String name, String buffIds, List<Integer> userBuffs) {
        try {
            RewardLog log = new RewardLog(0, 0, 0, name, buffIds, GameUtility.convertListToString(userBuffs));
            log.setLogName("DungeonExplorerBuffs");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("user {} add {} log error.", userId, name);
        }
    }
}
