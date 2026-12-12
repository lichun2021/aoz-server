package com.camelgames.survialwarserver.service;

import com.camelgames.doomsdayserver.BurningBuild;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.PveMail;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.bean.mail.SpyActiveMail;
import com.camelgames.doomsdayserver.bean.mail.SpyPassiveMail;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.survivalwar.RPCSWSyncBattleMail;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailPvp;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.survialwarserver.GameStorageManager;
import com.camelgames.survialwarserver.bean.SurvivalWarTroop;
import com.camelgames.survialwarserver.world.SurvivalMapNode;
import com.camelgames.survialwarserver.world.WorldSurvivalAlliance;
import com.camelgames.survialwarserver.world.WorldSurvivalAllianceManager;
import com.camelgames.survialwarserver.world.WorldSurvivalMessageManager;
import com.camelgames.survialwarserver.world.WorldSurvivalUser;
import com.camelgames.survialwarserver.world.WorldSurvivalUserManager;
import com.google.common.collect.Maps;

import java.io.IOException;
import java.util.List;
import java.util.Map;

public class SurvivalMailService {

    public static SurvivalMailService instance;

    protected GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public SurvivalMailService() {
        instance = this;
    }

    public void createMail(MailBasic mail) {
        this.storageManager.create(mail);
    }

    private void fillCommonData(MailBasic mail, long userId, MailType mailType) {
        mail.setReceiver(userId);
        mail.setUserId(userId);
        mail.setMailType(mailType);
    }


    public void sendPvpMail(List<Long> userIds, SurvivalMapNode mapNode, BurningBuild burningBuild, boolean isQuickFight, boolean isAtkWin, BattleReport battleReport, Map<Long, PvpUser> attackerMap,
            Map<Long, PvpUser> defenderMap, Map<Integer, Integer> totalRobRes, boolean sos, Map<Long, Integer> increasePetXpMap, Map<Long, Boolean> v6Map, Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap) {
        Map<Integer, List<ViewLWMailPvp>> multimap = Maps.newHashMap();
        for (long userId : userIds) {
            WorldSurvivalUser lu = WorldSurvivalUserManager.getInstance().getUserRead(userId);
            if (lu == null) {
                continue;
            }
            PvpMail mail = new PvpMail();
            mail.setSurvivalWarId(lu.getJoinWarId());
            fillCommonData(mail, userId, MailType.Pvp);
            mail.setPlayBackId(battleReport == null ? BattleReport.NO_REPORT : battleReport.getRealId());
            mail.setNodeId(mapNode.getId());
            mail.setLocAllianceId(AllianceInfo.NO_ALLIANCE);
            mail.setLocGid(GlobalType.mapSurvivalNode.id());
            mail.setLocX((int)mapNode.getId());

            if (mapNode.isSurvivalMonster()) {
                for (long mid : defenderMap.keySet()) {
                    mail.setLocUser(mid);
                    break;
                }
            } else {
                mail.setLocUser(mapNode.getUserId());
            }
            if (mail.getLocUser() > UserInfo.ADMIN_USER) {
                WorldSurvivalUser worldUser = WorldSurvivalUserManager.getInstance().getUserRead(mail.getLocUser());
                if (worldUser != null) {
                    PvpUser locPvpUser = new PvpUser();
                    locPvpUser.setUserId(worldUser.getId());
                    locPvpUser.setUserName(worldUser.getName());
                    locPvpUser.setUserCusIcon(worldUser.getCustomIcon());
                    locPvpUser.setUserSysIcon(worldUser.getSystemIcon());
                    locPvpUser.setIconBox(worldUser.getIconBox());

                    if (worldUser.hasAlliance()) {
                        WorldSurvivalAlliance worldAlli = WorldSurvivalAllianceManager.getInstance().getAllianceRead(worldUser.getAllianceId());
                        if (worldAlli != null) {
                            locPvpUser.setAllianceId(worldAlli.getId());
                            locPvpUser.setAllianceFullName(worldAlli.getName());
                            locPvpUser.setAllianceShortName(worldAlli.getShortName());
                            locPvpUser.setAllianceFlag(worldAlli.getAllianceCustomFlagStr());
                        }
                    }
                    mail.setLocPvpUser(locPvpUser);
                }
            } else {
                PvpUser monster = defenderMap.get(mail.getLocUser());
                PvpUser locPvpUser = new PvpUser();
                locPvpUser.setUserId(monster.getUserId());
                locPvpUser.setUserName(monster.getUserName());
                locPvpUser.setUserSysIcon(monster.getUserSysIcon());
                locPvpUser.setSurvivalNodeId(monster.getNodeId());
                mail.setLocPvpUser(locPvpUser);
            }

            // 设置进攻方是否胜利
            mail.setWin(isAtkWin);
            // 设置总掠夺资源
            mail.setTotalRes(GameUtility.convertMapToIntList(totalRobRes));
            // 设置进攻方, 防守方 PvpUser信息
            mail.setAttackers(attackerMap);
            mail.setDefenders(defenderMap);
            mail.setQuickFight(isQuickFight);
            mail.setSos(sos);
            
            if(heroWoundToSurvivedMap != null && heroWoundToSurvivedMap.size() > 0){
                mail.addHeroWoundToSurvivedMap(heroWoundToSurvivedMap);
            }
            this.createMail(mail);
//            SurvivalBattleLogger.recordPvp(mail);
            
            RPCSWSyncBattleMail.Response resp = new RPCSWSyncBattleMail.Response();
            resp.battleId = battleReport.getId();
            resp.nodeId = battleReport.getNodeId();
            resp.finishTime = battleReport.getEndTime();
            resp.startTime = battleReport.getStartTime();
            resp.type = 1;
            resp.success = true;
            try {
                resp.battleData = MyMessagePack.getInstance().read(battleReport.getData(), BattleData.class);
            } catch (IOException e) {
                throw RPCExceptions.error(RPCErrorType.ErrorBattleRecordExpired);
            }
            resp.pvps.add(PvpMail.toLW(mail));
            resp.userId = mail.getUserId();
            WorldSurvivalMessageManager.instance.sendToUser(resp.userId, resp);

        }
    }

    private void syncPveMail(BattleReport battleReport, PveMail mail) {
        RPCSWSyncBattleMail.Response resp = new RPCSWSyncBattleMail.Response();
        resp.battleId = battleReport.getId();
        resp.nodeId = battleReport.getNodeId();
        resp.finishTime = battleReport.getEndTime();
        resp.startTime = battleReport.getStartTime();
        resp.type = 4;
        resp.pve = PveMail.toLW(mail);
        resp.userId = mail.getUserId();
        resp.success = true;
        try {
            resp.battleData = MyMessagePack.getInstance().read(battleReport.getData(), BattleData.class);
        } catch (IOException e) {
            throw RPCExceptions.error(RPCErrorType.ErrorBattleRecordExpired);
        }
        WorldSurvivalMessageManager.instance.sendToUser(mail.getUserId(), resp);
    }

//    public void sendSpyPassiveMail(SurvivalWarTroop troopInfo, SurvivalMapNode toNode) {
//        Set<Long> receivers = Sets.newHashSet();
//
//        SurvivalMapNode fromNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
//        WorldSurvivalUser fromUser = WorldSurvivalUserManager.getInstance().getUserRead(troopInfo.getUserId());
//
//        int towerLevel = fromUser.getTowerLevel();
//        int nodeGid = 0;
//
//        if (toNode.isCity()) {
//            receivers.add(toNode.getUserId());
//            nodeGid = GlobalType.cityMajorCity.id();
//        }
//
//        if (nodeGid != 0) {
//            WorldSurvivalUser attackWorldUser = WorldSurvivalUserManager.getInstance().getUserRead(fromUser.getId());
//            PvpUser attackerInfo = new PvpUser();
//            attackerInfo.setUserId(fromUser.getId());
//            attackerInfo.setUserName(fromUser.getName());
//            attackerInfo.setAllianceId(fromUser.getAllianceId());
//            attackerInfo.setUserCusIcon(attackWorldUser.getCustomIcon());
//            attackerInfo.setUserSysIcon(attackWorldUser.getSystemIcon());
//            attackerInfo.setIconBox(attackWorldUser.getIconBox());
//            if (fromUser.hasAlliance()) {
//                WorldSurvivalAlliance worldAlliance = WorldSurvivalAllianceManager.getInstance().getAllianceRead(fromUser.getAllianceId());
//                if (worldAlliance != null) {
//                    attackerInfo.setAllianceFlag(worldAlliance.getAllianceCustomFlagStr());
//                    attackerInfo.setAllianceFullName(worldAlliance.getName());
//                    attackerInfo.setAllianceShortName(worldAlliance.getShortName());
//                }
//            }
//
//            for (long receiverId : receivers) {
//                WorldSurvivalUser receiver = WorldSurvivalUserManager.getInstance().getUserRead(receiverId);
//                // 向被侦查玩家发送邮件
//                SpyPassiveMail mail = new SpyPassiveMail();
//                fillCommonData(mail, receiverId, MailType.SpyPassive);
//                mail.setAttackerId(fromUser.getId());
//                mail.setAttackerX(fromNode.x());
//                mail.setAttackerY(fromNode.y());
//                mail.setAtkSpyLvl(towerLevel);
//                mail.setAllianceId(fromUser.getAllianceId());
//                mail.setSpyNode(nodeGid);
//                mail.setNodeId(toNode.getId());
//                mail.setNodex(toNode.x());
//                mail.setNodey(toNode.y());
//                mail.setAttackerInfo(attackerInfo);
//                mail.setSurvivalBattleServer(ConstantConfig.server_id);
//                mail.setSurvivalServer(receiver.getServerId());
//                this.createMail(mail);
//                syncSpyPassiveMail(mail);
//            }
//        }
//    }

//    public void sendSpyActiveMailFailed(SurvivalWarTroop troopInfo, SurvivalMapNode toNode, SpyResult spyResult) {
//        SurvivalMapNode fromNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
//
//        long receiverId = fromNode.getUserId();
//        WorldSurvivalUser fromUser = WorldSurvivalUserManager.getInstance().getUserRead(receiverId);
//        // 侦查邮件基本信息
//        SpyActiveMail mail = new SpyActiveMail();
//        fillCommonData(mail, receiverId, MailType.SpyActive);
//
//        // 发送邮件：目标正在战斗中无法侦查
//        mail.setNodeId(toNode.getId());
//        mail.setNodex(toNode.x());
//        mail.setNodey(toNode.y());
//        mail.setResult(spyResult);
//        if (toNode.isEmpty()) {
//            mail.setTargetId(0);
//        } else if (toNode.isCity()) {
//            mail.setTargetId(toNode.getUserId());
//            mail.setNodeLevel(toNode.getLevel());
//            mail.setNodeGid(GlobalType.cityMajorCity.id());
//        }
//        mail.setSurvivalServer(fromUser.getServerId());
//        mail.setSurvivalBattleServer(ConstantConfig.server_id);
//        this.createMail(mail);
//        syncSpyActiveMail(mail);
//    }

//    public void sendSpyActiveMailSuccess(SurvivalWarTroop troopInfo, SurvivalMapNode toNode) {
//        Assertion.isFalse(toNode.isNpc(), "user %d can't spy npc node", troopInfo.getUserId());
//        if (toNode.isCity()) {
//            spyCity(troopInfo);
//        } else if (toNode.isNpc9()) {
//            spyNpc9Node(troopInfo);
//        }
//    }


    private void spyCity(SurvivalWarTroop troopInfo) {
//        SurvivalMapNode fromNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
//        SurvivalMapNode toNode = SurvivalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
//        WorldSurvivalUser fromUser = WorldSurvivalUserManager.getInstance().getUserRead(fromNode.getUserId());
//
//        SpyActiveMail mail = new SpyActiveMail();
//        fillCommonData(mail, fromUser.getId(), MailType.SpyActive);
//
//        mail.setLevel(fromUser.getTowerLevel());
//        mail.setResult(SpyResult.Success);
//
//        mail.setNodeId(toNode.getId());
//        mail.setNodex(toNode.x());
//        mail.setNodey(toNode.y());
//        mail.setNodeGid(GlobalType.cityMajorCity.id());
//        mail.setNodeLevel(toNode.getLevel());
//        WorldSurvivalUser toUser = WorldSurvivalUserManager.getInstance().getUserRead(toNode.getUserId());
//
//        mail.setTargetId(toUser.getId());
//        Map<Integer, Long> totalRes = Maps.newHashMap();
//        mail.setTotalRes(totalRes);// 对方城市资源总存量，不包含未收取量
//        mail.setUnchargeRes(totalRes);// 对方城市资源未收取量
//
//        mail.setWallMax(toUser.getMaxHp());
//        mail.setWallCur(toUser.getCurHp());
//
//        SurvivalWarArmy army = SurvivalArmyService.instance.getUserArmy(toUser.getId());
//        if (army != null) {
//            mail.setPuppet(army.getPuppetMap());// 对方城墙城防傀儡具体数量
//        }
//
//        mail.setAcademyTech(toUser.getAcademyTechs());// 获取战斗相关的科技和道具的加成
//        mail.setUserTech(toUser.getUserTechs());
//        mail.setUserEquip(toUser.getEquipTechs());
//        mail.setBadgeBuffs(toUser.getBadgeTechs());
//        Map<Long, ReinforceUser> reinforceUser = getReinforceUserViewList(toNode.getId(), troopInfo.getWarId());
//        mail.setReinforceUser(reinforceUser);
//        Map<Integer, Integer> mapSoldiers = Maps.newHashMap(army.getSoldierMap());
//        SurvivalWarNodeCity city = SurvivalCityNodeService.instance.getCity(toUser.getId());
//        if (city != null && city.getPetGid() > 0 && city.isPetIdle()) {
//            mapSoldiers.put(city.getPetGid(), 1);
//
//            mail.setPet(SurvivalPetService.instance.getSpyPetList(toUser.getId()));
//            mail.setPetSkills(SurvivalPetService.instance.getSpyPetSkillList(toUser.getId()));
//            mail.setPetName(SurvivalPetService.instance.getSpyPetName(toUser.getId()));
//        }
//        mail.setSolider(mapSoldiers);
//
//        PvpUser targetInfo = new PvpUser();
//        targetInfo.setUserId(toUser.getId());
//        targetInfo.setUserName(toUser.getName());
//        targetInfo.setUserCusIcon(toUser.getCustomIcon());
//        targetInfo.setUserSysIcon(toUser.getSystemIcon());
//        targetInfo.setIconBox(toUser.getIconBox());
//        if (toUser.hasAlliance()) {
//            WorldSurvivalAlliance alliance = WorldSurvivalAllianceManager.getInstance().getAllianceRead(toUser.getAllianceId());
//            targetInfo.setAllianceId(alliance.getId());
//            targetInfo.setAllianceFullName(alliance.getName());
//            targetInfo.setAllianceShortName(alliance.getShortName());
//            targetInfo.setAllianceFlag(alliance.getAllianceCustomFlagStr());
//        } else {
//            targetInfo.setAllianceId(AllianceInfo.NO_ALLIANCE);
//        }
//        mail.setTargetInfo(targetInfo);
//        mail.setSurvivalBattleServer(ConstantConfig.server_id);
//        mail.setSurvivalServer(fromUser.getServerId());
//        mail.setHeros(toUser.getHeros());
//        mail.setEquips(toUser.getEquips());
//        mail.setTitans(toUser.getTitans());
//        mail.setFighters(toUser.getFighters());
//
//        this.createMail(mail);
//        syncSpyActiveMail(mail);
    }

//    private Map<Long, ReinforceUser> getReinforceUserViewList(long nodeId, long warId) {
//        Map<Long, ReinforceUser> reinforceUser = Maps.newHashMap();
//        for (SurvivalWarTroop troop : SurvivalTroopService.instance.getDefendTroopList(nodeId, warId)) {
//            ReinforceUser tempUser = new ReinforceUser();
//            WorldSurvivalUser worldUser = WorldSurvivalUserManager.getInstance().getUserRead(troop.getUserId());
//            tempUser.setUserId(worldUser.getId());
//            tempUser.setName(worldUser.getName());
//            tempUser.setLevel(worldUser.getUserLevel());
//            tempUser.setCustomIcon(worldUser.getCustomIcon());
//            tempUser.setSystemIcon(worldUser.getSystemIcon());
//            tempUser.setSoliders(troop.getSoldiers());
//            if (SurvivalPetService.instance.soldiersConstainsPet(troop.getSoldiers())) {
//                tempUser.setPet(SurvivalPetService.instance.getSpyPetList(troop.getUserId()));
//                tempUser.setPetSkills(SurvivalPetService.instance.getSpyPetSkillList(troop.getUserId()));
//                tempUser.setPetName(SurvivalPetService.instance.getSpyPetName(troop.getUserId()));
//            }
//            tempUser.setBadgeBuffs(worldUser.getBadgeTechs());
//            tempUser.setFullData(1);
//            tempUser.setCityLevel(worldUser.getCityLevel());
//            reinforceUser.put(worldUser.getId(), tempUser);
//        }
//        return reinforceUser;
//    }

    private void syncSpyActiveMail(SpyActiveMail mail) {
        RPCSWSyncBattleMail.Response resp = new RPCSWSyncBattleMail.Response();
        resp.type = 3;
        resp.battleId = mail.getId();
        resp.spyActiveMail = SpyActiveMail.toLW(mail);
        resp.userId = mail.getUserId();
        resp.success = true;
        WorldSurvivalMessageManager.instance.sendToUser(mail.getUserId(), resp);
    }

    private void syncSpyPassiveMail(SpyPassiveMail mail) {
        RPCSWSyncBattleMail.Response resp = new RPCSWSyncBattleMail.Response();
        resp.type = 2;
        resp.battleId = mail.getId();
        resp.spyPassiveMail = SpyPassiveMail.toLW(mail);
        resp.userId = mail.getUserId();
        resp.success = true;
        WorldSurvivalMessageManager.instance.sendToUser(mail.getUserId(), resp);
    }

//    public void sendPveMail(SurvivalNpc1Node npcNode, boolean isAttackerWin, List<SurvivalWarTroop> troops, Map<Long, NPC1Reward> npcRewardMap, Map<Long, Integer> powerLoseMap,
//            Map<Long, Integer> totalPowerMap, BattleReport battleReport, Map<Long, Map<Integer, Integer>> survivedSoldierMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
//            Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> killSoliderMap, SurvivalBattleResult battleResult, Map<Long, Integer> increasePetXp) {
//        for (SurvivalWarTroop troop : troops) {
//            long userId = troop.getUserId();
//            if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER)
//                continue;
//
//            WorldSurvivalUser user = WorldSurvivalUserManager.getInstance().getUserRead(userId);
//
//            int monsterLevel = PveMail.NO_MONSTER_LEVEL;
//            PveMail mail = new PveMail();
//            fillCommonData(mail, userId, MailType.Pve);
//
//            if (npcRewardMap.containsKey(userId)) {
//                NPC1Reward npcReward = npcRewardMap.get(userId);
//                List<Reward> allReward = new ArrayList<Reward>();
//                allReward.addAll(npcReward.getNormalReward());
//                allReward.addAll(npcReward.getActivityReward());
//                mail.setReward(RewardUtil.toList(allReward));
//                mail.setExtRewards(npcReward.getExtraReward());
//                mail.setFirstKillRewards(npcReward.getFirstKillReward());
//            }
//
//            if (isAttackerWin) {
//                mail.setXp(0);
//            }
//
//            mail.setWin(isAttackerWin);
//
//            mail.setPlayBackId(battleReport == null ? BattleReport.NO_REPORT : battleReport.getRealId());
//
//            mail.setDeathSolider(sumMap(deathSoliderMap, userId));
//            mail.setWoundedSolider(sumMap(woundedSoliderMap, userId));
//            mail.setKillSolider(sumMap(killSoliderMap, userId));
//            mail.setSurvivalSolider(sumMap(survivedSoldierMap, userId));
//
//            if (totalPowerMap.containsKey(userId))
//                mail.setTotalPower(totalPowerMap.get(userId));
//
//            if (powerLoseMap.containsKey(userId))
//                mail.setLosePower(powerLoseMap.get(userId));
//
//            mail.setLocGid(npcNode.getGid());
//            mail.setLocX(npcNode.x());
//            mail.setLocY(npcNode.y());
//
//            mail.setLocLevel(npcNode.getLevel());
//
//            int nodeLeftSolider = sumMap(woundedSoliderMap, UserInfo.NPC_USER) + sumMap(survivedSoldierMap, UserInfo.NPC_USER);
//            mail.setNodeLeftSolider(nodeLeftSolider);// NPC剩余士兵
//
//            mail.setNodeLoss(sumMap(deathSoliderMap, UserInfo.NPC_USER));// NPC损失士兵
//            mail.setVisitSuccess(true);
//            mail.setMonsterLevel(monsterLevel);
//            mail.setAttackerTechData(SurvivalBattleService.instance.getBattleTechsFromBattleResult(battleResult, userId));
//            mail.setSurvivalServer(user.getServerId());
//            mail.setSurvivalBattleServer(ConstantConfig.server_id);
//            this.createMail(mail);
//
//            syncPveMail(battleReport, mail);
//        }
//    }

    private static int sumMap(Map<Long, Map<Integer, Integer>> map, long key) {
        int value = 0;
        if (map.containsKey(key)) {
            for (int v : map.get(key).values()) {
                value += v;
            }
        }
        return value;
    }

}