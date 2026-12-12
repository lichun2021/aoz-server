package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.BattleFieldPosition;
import com.camelgames.doomsdayserver.GameEnums.CityBattleRole;
import com.camelgames.doomsdayserver.GameEnums.TitanStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.Fighter;
import com.camelgames.doomsdayserver.bean.Titan;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserLand;
import com.camelgames.doomsdayserver.bean.UserLandBlock;
import com.camelgames.doomsdayserver.bean.UserLandBlockBattle;
import com.camelgames.doomsdayserver.configs.BlockCheckPointConf.BlockCheckPointLevelConf;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.LandBlockConf;
import com.camelgames.doomsdayserver.configs.LandBlockConfManager;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleTroopData;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.service.battle.BattleService;
import com.camelgames.doomsdayserver.service.battle.TroopFormation;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCErrorType;
import com.google.common.collect.Lists;
import sun.misc.BASE64Decoder;
import sun.misc.BASE64Encoder;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UserLandService {

    public static UserLandService instance;

    protected GameStorageManager storageManager;

    public UserLandService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserLand userLand) {
        this.storageManager.create(userLand);
    }

    public void create(UserLandBlockBattle blockBattle) {
        this.storageManager.create(blockBattle);
    }

    public void update(UserLand userLand) {
        this.storageManager.update(userLand);
        CommonResponse.getUpdate(userLand.getUserId()).lands = userLand.lands();
    }

    public void delete(UserLand userLand) {
        this.storageManager.delete(userLand);
    }

    public UserLand findLand(long userId) {
        return this.storageManager.getCross(UserLand.class, userId);
    }

    public void create(UserLandBlock userLand) {
        this.storageManager.create(userLand);
    }

    public void update(UserLandBlock userLand) {
        this.storageManager.update(userLand);
        CommonResponse.getUpdate(userLand.getUserId()).openBlocks = getOpenBlocks(userLand.getUserId());
    }

    public void update(UserLandBlockBattle userLandBlockBattle) {
        this.storageManager.update(userLandBlockBattle);
    }

    public void delete(UserLandBlock userLand) {
        this.storageManager.delete(userLand);
    }

    public UserLandBlock findLandblock(long userId) {
        return this.storageManager.getCross(UserLandBlock.class, userId);
    }

    public UserLandBlockBattle findLandBlockBattle(long userId) {
        UserLandBlockBattle blockBattle = this.storageManager.getCross(UserLandBlockBattle.class, userId);
        if (blockBattle == null) {
            blockBattle = new UserLandBlockBattle();
            blockBattle.setUserId(userId);
            create(blockBattle);
        }
        return blockBattle;
    }

    public List<Integer> getOpenBlocks(long userId) {
        UserLandBlock block = findLandblock(userId);
        if (block == null) {
            return null;
        }
        List<Integer> openBlocks = block.getOpenBlocks();
        List<Integer> result = Lists.newArrayList();
        int cityLevel = CityService.instance.getCityLevel(userId);
        for (int b : openBlocks) {
            LandBlockConf conf = LandBlockConfManager.instance.getBlockConfById(b);
            if (conf != null && cityLevel >= conf.getOpenLevel()) {
                result.add(b);
            }
        }
        return result;
    }

    public void processCityUpgrade(long userId, int cityLevel) {
        if (LandBlockConfManager.instance.isNoBattleCityLevel(cityLevel)) {
            CommonResponse.getUpdate(userId).openBlocks = getOpenBlocks(userId);
        }
    }

    public void processLogin(UserInfo user) {
        UserLand land = findLand(user.getId());
        if (land == null) {
            land = new UserLand();
            land.setUserId(user.getId());
            create(land);
        }

        UserLandBlock landBlock = findLandblock(user.getId());
        if (landBlock == null) {
            landBlock = new UserLandBlock();
            landBlock.setUserId(user.getId());
            landBlock.setOpenBlocks(LandBlockConfManager.instance.getInitOpenLands());
            create(landBlock);
        } else {
            boolean update = false;
            for (int block : LandBlockConfManager.instance.getInitOpenLands()) {
                if (!landBlock.containOpenBlock(block)) {
                    landBlock.addOpenBlock(block);
                    update = true;
                    LoggerService.debug("update land block, user={}, addblock={}", landBlock.getUserId(), block);
                }
            }

            List<Building> buildings = CityService.instance.getBuildings(user.getId());
            for (Building b : buildings) {
                if (b.getLevel() >= 0) {
                    LandBlockConf conf = LandBlockConfManager.instance.getBlockConfByPos(b.getBuildPosition());
                    if (conf != null && !landBlock.containOpenBlock(conf.getGid())) {
                        landBlock.addOpenBlock(conf.getGid());
                        update = true;
                        LoggerService.debug("update land block, user={}, addblock={}, building gid={}, building pos={}", landBlock.getUserId(), conf.getGid(),
                                b.getGid(), b.getBuildPosition());
                    }
                }
            }

            if (update) {
                this.update(landBlock);
            }
        }
    }

    public void checkPosition(UserInfo user, int position, int gid) {
        LandBlockConf conf = LandBlockConfManager.instance.getBlockConfByPos(position);
        Assertion.isTrue(conf != null, RPCErrorType.ErrorDataError, "can not find pos %d block conf!", position);
        UserLandBlock lan = findLandblock(user.getId());
        Assertion.isTrue(lan.containOpenBlock(conf.getGid()), RPCErrorType.ErrorDataError, "user land block not open!user %d, block %d, user openblock %s!",
                user.getId(), conf.getGid(), GameUtility.convertListToString(lan.getOpenBlocks()));
        int ruinGid = LandBlockConfManager.instance.getRuinBuilding(position);
        Assertion.isTrue(ruinGid == 0 || ruinGid == gid, RPCErrorType.ErrorDataError, "ruin build gid error!user %d , position %d , ruin gid %d, gid %d",
                user.getId(), position, ruinGid, gid);
    }

    public void checkPosition(UserInfo user, int position) {
        int landId = ConstantConfig.outCityPosLandMap.get(position);
        if (landId == UserLand.DEFAULT_LAND) {
            return;
        }

        UserLand lan = findLand(user.getId());
        Assertion.isTrue(lan.lands().contains(landId), RPCErrorType.ErrorDataError, "user %d land %d not open", user.getId(), landId);
    }

    public BattleData createLandBlockBattle(UserInfo user, int blockId) {
        BattleData battleData = new BattleData();        
        LandBlockConf conf = LandBlockConfManager.instance.getBlockConfById(blockId);
        if (conf.getCheckPointConf() == null) {
            UserLandBlock userLandBlock = UserLandService.instance.findLandblock(user.getId());
            userLandBlock.addOpenBlock(conf.getGid());
            this.update(userLandBlock);
            LoggerService.error("create land block battle error!block should already open!user={}, blockId={}", user.getId(), blockId);
            return battleData;
        }

        battleData.attacker = user.getId();
        battleData.defender = UserInfo.NPC_USER;
        battleData.marchingTroops.add(createUserTroop(user));
        long tid = TroopInfo.NPC_TROOP_ID;
        for (BlockCheckPointLevelConf levelConf : conf.getCheckPointConf().getLevelConfs()) {
            BattleTroopData npcTroopData = createNpcTroop(levelConf);
            npcTroopData.troopId = tid--;
            battleData.marchingTroops.add(npcTroopData);
        }

        battleData.setArmySourceId();

        UserLandBlockBattle blockBattle = findLandBlockBattle(user.getId());
        try {
            blockBattle.setBlockId(blockId);
            blockBattle.setData(new BASE64Encoder().encode(MyMessagePack.getInstance().write(battleData)));
        } catch (IOException e) {
            Assertion.isTrue(false, "create battle data error! user=%d, blockId=%d", user.getId(), blockId);
        }
        this.update(blockBattle);
        return battleData;
    }

    public boolean checkBattle(UserInfo user, int blockId, List<Integer> operations, Integer frameCount) {
        UserLandBlockBattle blockBattle = findLandBlockBattle(user.getId());
        Assertion.isTrue(blockBattle.getBlockId() == blockId, "user %d blockId %d not match prepare blcok id %d", user.getId(), blockId,
                blockBattle.getBlockId());
        BattleData battleData = null;
        try {
            battleData = MyMessagePack.getInstance().read(new BASE64Decoder().decodeBuffer(blockBattle.getData()), BattleData.class);
        } catch (Exception e) {
            LoggerService.error("check battle, can not find battleData!user=" + user.getId() + ", blockId=" + blockId, e);
        }
        Assertion.isTrue(battleData != null, "check battle error, can not parse battle data! user=%d, blockId=%d", user.getId(), blockId);
        if (operations == null) {
            operations = Lists.newArrayList();
        }
        RPCBattleFight.Response response = BattleService.instance.fightTowerPve(battleData, operations);

        if (frameCount != null && frameCount.intValue() > 0) {
            Assertion.isTrue(response.pveAttackWin, "user %d blockId %d result failed!", user.getId(), blockId);
            if (response.frameCount.intValue() != frameCount) {
                if (ConstantConfig.is_allow_test_api) {
                    Assertion.isTrue(response.frameCount.intValue() == frameCount,
                            "user %d blockId %d result frameCount diff! client framecount: %d, server frameCount %d", user.getId(), blockId, frameCount,
                            response.frameCount);
                } else {
                    LoggerService.error("user " + user.getId() + " blockId " + blockId + " result frameCount diff! client frameCount: " + frameCount
                            + " server frameCount " + response.frameCount);
                }
            }
        }
        return response.pveAttackWin;
    }

    private BattleTroopData createNpcTroop(BlockCheckPointLevelConf levelConf) {
        TroopFormation formation = new TroopFormation(UserInfo.NPC_USER, levelConf.getSoldiers());
        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = TroopInfo.NPC_TROOP_ID;
        troopData.userId = UserInfo.NPC_USER;
        troopData.armyId = -1;
        troopData.armySourceId = UserInfo.NPC_USER;
        troopData.arriveTime = levelConf.getArriveTimeInMills();
        troopData.arriveFrame = (int) (levelConf.getArriveTimeInMills() / ConstantConfig.battle_frame_time);
        troopData.userView = new ViewUserSimple();
        troopData.userView.id = UserInfo.NPC_USER;
        troopData.userView.name = "monster";
        troopData.userView.armySourceId = 0L;
        troopData.userView.power = WarriorConfManager.getInstance().getWarriorPower(levelConf.getSoldiers());
        troopData.userView.x = 0;
        troopData.userView.y = 0;
        troopData.userView.armySourceId = UserInfo.NPC_USER;
        formation.buildData(troopData, BattleFieldPosition.bottom);
        return troopData;
    }

    private BattleTroopData createUserTroop(UserInfo user) {
        Map<Integer, Integer> soldierMap = new HashMap<Integer, Integer>(ArmyService.instance.getUserArmySoldiers(user.getId()));
        List<TroopInfo> troops = TroopService.instance.getTroopInfoList(user.getId());
        for (TroopInfo t : troops) {
            soldierMap = GameUtility.add(soldierMap, t.getSoldiers());
        }
        // 增加泰坦和战机
        List<Titan> titans = TitanService.instance.getTitans(user.getId());
        for (Titan titan : titans) {
            if (titan.getStatus() == TitanStatus.active && titan.isIdle()) {
                soldierMap.put(titan.getGid(), 1);
            }
        }
        Fighter fighter = FighterService.instance.findHighestPowerFighter(user.getId(), false);
        Long fighterId = null;
        if (fighter != null) {
            soldierMap.put(fighter.getGid(), 1);
            fighterId = fighter.getId();
        }

        TroopFormation formation = new TroopFormation(user.getId(), soldierMap);
        BattleTroopData troopData = new BattleTroopData();
        troopData.troopId = user.getId();
        troopData.userId = user.getId();
        troopData.armyId = -1;
        troopData.arriveTime = 0;
        troopData.arriveFrame = 0;
        troopData.userView = ViewService.instance.createBattleUserView(user.getId(), CityBattleRole.none, false, fighterId);
        troopData.armySourceId = troopData.userView.armySourceId;
        formation.buildData(troopData, BattleFieldPosition.top);
        return troopData;
    }
}