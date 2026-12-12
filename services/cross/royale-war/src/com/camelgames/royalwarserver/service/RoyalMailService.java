package com.camelgames.royalwarserver.service;

import com.camelgames.doomsdayserver.BurningBuild;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.SpyResult;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.NPC1Reward;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.ActivityMonsterMail;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.PveMail;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.bean.mail.ReinforceUser;
import com.camelgames.doomsdayserver.bean.mail.SpyActiveMail;
import com.camelgames.doomsdayserver.bean.mail.SpyPassiveMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncBattleMail;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailActivityMonster;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailPvp;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.royalwarserver.GameStorageManager;
import com.camelgames.royalwarserver.bean.RoyalWarArmy;
import com.camelgames.royalwarserver.bean.RoyalWarNodeCity;
import com.camelgames.royalwarserver.bean.RoyalWarTroop;
import com.camelgames.royalwarserver.schedule.RoyalScheduleEventManager;
import com.camelgames.royalwarserver.schedule.RoyalSyncUseItemMailEvent;
import com.camelgames.royalwarserver.service.battle.RoyalBattleResult;
import com.camelgames.royalwarserver.world.RoyalActNode;
import com.camelgames.royalwarserver.world.RoyalCityNode;
import com.camelgames.royalwarserver.world.RoyalMapNode;
import com.camelgames.royalwarserver.world.RoyalMapNodeManager;
import com.camelgames.royalwarserver.world.WorldRoyalAlliance;
import com.camelgames.royalwarserver.world.WorldRoyalAllianceManager;
import com.camelgames.royalwarserver.world.WorldRoyalMessageManager;
import com.camelgames.royalwarserver.world.WorldRoyalUser;
import com.camelgames.royalwarserver.world.WorldRoyalUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.io.IOException;
import java.util.Collection;
import java.util.List;
import java.util.Map;

public class RoyalMailService {

    public static RoyalMailService instance;

    protected GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public RoyalMailService() {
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

    public void sendActivityBossMail(List<Long> users, Map<Long, Long> damageScoreMap, long hp, Map<Long, Long> persentMap, int gid, int level, RoyalBattleResult battleResult,
            Map<Long, List<Reward>> rewardsMap, long leftHp, long bossTotalHp, boolean killed, Map<Long, Long> royaleMonsterPointMap, Map<Long, List<Reward>> KillRewardsMap) {
        Map<Integer, List<ViewLWMailActivityMonster>> multimap = Maps.newHashMap();
        LoggerService.debug("sendActivityBossMail start users :{}",users);
        for (long userId : users) {
            WorldRoyalUser ru = WorldRoyalUserManager.getInstance().getUserRead(userId);
            if (ru == null) {
            	LoggerService.error("sendActivityBossMail WorldRoyalUser :{} null ",userId);
                continue;
            }
            ActivityMonsterMail mail = new ActivityMonsterMail();
            mail.setLegendServer(ru.getServerId());
            mail.setLegendWarId(ru.getJoinWarId());
            mail.setLegendBattleServer(ConstantConfig.server_id);
            fillCommonData(mail, userId, MailType.ActivityMonsterScore);
            int x = battleResult.mapNode.x();
            int y = battleResult.mapNode.y();
            mail.setBossLeftHp(leftHp);
            mail.setBossTotalHp(bossTotalHp);
            mail.setDeathSolider(sumMap(battleResult.deathSoliderMap, userId));
            mail.setWoundedSolider(sumMap(battleResult.woundedSoliderMap, userId));
            mail.setSurvivalSolider(sumMap(battleResult.survivedSoldierMap, userId));
            mail.setKillSolider(sumMap(battleResult.killSoliderMap, userId));

            if (battleResult.powerBeforeBattleMap.containsKey(userId)) {
                mail.setTotalPower(battleResult.powerBeforeBattleMap.get(userId));
            }

            if (battleResult.powerLoseMap.containsKey(userId)) {
                mail.setLosePower(battleResult.powerLoseMap.get(userId));
            }

            mail.setLocGid(gid);
            mail.setServerId(ConstantConfig.server_id);
            mail.setLocX(x);
            mail.setLocY(y);
            mail.setMonsterLevel(level);

            mail.setDps(damageScoreMap.get(userId));
            mail.setDamagePersent(persentMap.get(userId));
            long playBackId = battleResult.battleReport == null ? BattleReport.NO_REPORT : battleResult.battleReport.getRealId();
            mail.setPlayBackId(playBackId);
            mail.setReceiver(userId);
            mail.setSendTime(Time.nowInt());
            mail.setUserId(userId);
            mail.setWin(battleResult.isAttackerWin);
            List<Reward> rewards = Lists.newArrayList();
            if (rewardsMap.containsKey(userId)) {
                rewards = rewardsMap.get(userId);
            }
            mail.setReward(RewardUtil.toList(rewards));
            LoggerService.debug("sendActivityBossMail user:{} rewards :{}",userId,rewards);
            this.createMail(mail);

            List<ViewLWMailActivityMonster> list = multimap.get(ru.getServerId());
            if (list == null) {
                list = Lists.newArrayList();
                multimap.put(ru.getServerId(), list);
            }
            list.add(ActivityMonsterMail.toLW(mail));
        }

        for (int serverId : multimap.keySet()) {
            RPCRWSyncBattleMail.Response resp = new RPCRWSyncBattleMail.Response();
            resp.nodeId = battleResult.battleReport.getNodeId();
            resp.finishTime = battleResult.battleReport.getEndTime();
            resp.startTime = battleResult.battleReport.getStartTime();
            resp.type = 5;
            resp.success = true;
            try {
                resp.battleData = MyMessagePack.getInstance().read(battleResult.battleReport.getData(), BattleData.class);
            } catch (IOException e) {
                throw RPCExceptions.error(RPCErrorType.ErrorBattleRecordExpired);
            }
            Collection<ViewLWMailActivityMonster> co = multimap.get(serverId);
            for (ViewLWMailActivityMonster mail : co) {
                resp.monsters.add(mail);
                resp.userId = mail.userId;
            }
            WorldRoyalMessageManager.instance.sendToUser(resp.userId, resp);
        }
    }
    
    private static int sumMap(Map<Long, Map<Integer, Integer>> map, long key) {
        int value = 0;
        if (map.containsKey(key)) {
            for (int v : map.get(key).values()) {
                value += v;
            }
        }
        return value;
    }


    public void sendPvpMail(List<Long> userIds, RoyalMapNode mapNode, BurningBuild burningBuild, boolean isQuickFight, boolean isAtkWin, BattleReport battleReport, Map<Long, PvpUser> attackerMap,
            Map<Long, PvpUser> defenderMap, Map<Integer, Integer> totalRobRes, boolean sos, Map<Long, Integer> increasePetXpMap, Map<Long, Boolean> v6Map, Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap) {
        Map<Integer, List<ViewLWMailPvp>> multimap = Maps.newHashMap();
        for (long userId : userIds) {
            WorldRoyalUser lu = WorldRoyalUserManager.getInstance().getUserRead(userId);
            if (lu == null) {
                continue;
            }
            PvpMail mail = new PvpMail();
//            mail.setLegendServer(lu.getServerId());
//            mail.setLegendWarId(lu.getJoinWarId());
//            mail.setLegendBattleServer(ConstantConfig.server_id);
            mail.setRoyalWarId(lu.getJoinWarId());
            fillCommonData(mail, userId, MailType.Pvp);
            mail.setPlayBackId(battleReport == null ? BattleReport.NO_REPORT : battleReport.getRealId());
            mail.setServerId(ConstantConfig.server_id);
            mail.setLocX(mapNode.x());
            mail.setLocY(mapNode.y());
            mail.setLocAllianceId(AllianceInfo.NO_ALLIANCE);
            if (mapNode.isCity()) {
            	RoyalCityNode tempNode = (RoyalCityNode) mapNode;
                mail.setLocUser(tempNode.getUserId());
                mail.setLocGid(GlobalType.mapCity.getId());
                mail.setLocLevel(tempNode.getLevel());
            } 
            if (burningBuild != null) {
                mail.setCurHp(burningBuild.getCurHp());
                mail.setMaxHp(burningBuild.getMaxHp());
                mail.setBurnTime(burningBuild.getBurnTime());
            }

            if (mail.getLocUser() > UserInfo.ADMIN_USER) {
                WorldRoyalUser worldUser = WorldRoyalUserManager.getInstance().getUserRead(mail.getLocUser());
                if (worldUser != null) {
                    PvpUser locPvpUser = new PvpUser();
                    locPvpUser.setUserId(worldUser.getId());
                    locPvpUser.setUserName(worldUser.getName());
                    locPvpUser.setUserCusIcon(worldUser.getCustomIcon());
                    locPvpUser.setUserSysIcon(worldUser.getSystemIcon());
                    locPvpUser.setIconBox(worldUser.getIconBox());
                    if (worldUser.hasAlliance()) {
                        WorldRoyalAlliance worldAlli = WorldRoyalAllianceManager.getInstance().getAllianceRead(worldUser.getAllianceId());
                        if (worldAlli != null) {
                            locPvpUser.setAllianceId(worldAlli.getId());
                            locPvpUser.setAllianceFullName(worldAlli.getName());
                            locPvpUser.setAllianceShortName(worldAlli.getShortName());
                            locPvpUser.setAllianceFlag(worldAlli.getAllianceCustomFlagStr());
                        }
                    }
                    mail.setLocPvpUser(locPvpUser);
                }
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
            
            if (v6Map.containsKey(userId)) {
                mail.setLegendTip(v6Map.get(userId));
            }
            this.createMail(mail);
            
            
            RPCRWSyncBattleMail.Response resp = new RPCRWSyncBattleMail.Response();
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
            WorldRoyalMessageManager.instance.sendToUser(resp.userId, resp);
        }
    }
    
    /**
     * useItem特殊道具发送pvp邮件
     * @param userIds
     * @param mapNode
     * @param burningBuild
     * @param isQuickFight
     * @param isAtkWin
     * @param battleReport
     * @param attackerMap
     * @param defenderMap
     * @param totalRobRes
     * @param sos
     * @param increasePetXpMap
     * @param v6Map
     * @param heroWoundToSurvivedMap
     */
    public void sendItemPvpMail(List<Long> userIds, RoyalMapNode mapNode, BurningBuild burningBuild, boolean isQuickFight, boolean isAtkWin, BattleReport battleReport, Map<Long, PvpUser> attackerMap,
            Map<Long, PvpUser> defenderMap,long warId,int itemGid) {
        Map<Integer, List<ViewLWMailPvp>> multimap = Maps.newHashMap();
        for (long userId : userIds) {
            WorldRoyalUser lu = WorldRoyalUserManager.getInstance().getUserRead(userId);
            if (lu == null) {
                continue;
            }
            PvpMail mail = new PvpMail();
            fillCommonData(mail, userId, MailType.Pvp);
            mail.setPlayBackId(battleReport == null ? BattleReport.NO_REPORT : battleReport.getRealId());
            mail.setServerId(ConstantConfig.server_id);
            mail.setLocX(mapNode.x());
            mail.setLocY(mapNode.y());
            mail.setLocAllianceId(AllianceInfo.NO_ALLIANCE);
            if (mapNode.isCity()) {
            	RoyalCityNode tempNode = (RoyalCityNode) mapNode;
                mail.setLocUser(tempNode.getUserId());
                mail.setLocGid(GlobalType.mapCity.getId());
                mail.setLocLevel(tempNode.getLevel());
            } 
            if (burningBuild != null) {
                mail.setCurHp(burningBuild.getCurHp());
                mail.setMaxHp(burningBuild.getMaxHp());
                mail.setBurnTime(burningBuild.getBurnTime());
            }

            if (mail.getLocUser() > UserInfo.ADMIN_USER) {
                WorldRoyalUser worldUser = WorldRoyalUserManager.getInstance().getUserRead(mail.getLocUser());
                if (worldUser != null) {
                    PvpUser locPvpUser = new PvpUser();
                    locPvpUser.setUserId(worldUser.getId());
                    locPvpUser.setUserName(worldUser.getName());
                    locPvpUser.setUserCusIcon(worldUser.getCustomIcon());
                    locPvpUser.setUserSysIcon(worldUser.getSystemIcon());
                    locPvpUser.setIconBox(worldUser.getIconBox());
                    if (worldUser.hasAlliance()) {
                        WorldRoyalAlliance worldAlli = WorldRoyalAllianceManager.getInstance().getAllianceRead(worldUser.getAllianceId());
                        if (worldAlli != null) {
                            locPvpUser.setAllianceId(worldAlli.getId());
                            locPvpUser.setAllianceFullName(worldAlli.getName());
                            locPvpUser.setAllianceShortName(worldAlli.getShortName());
                            locPvpUser.setAllianceFlag(worldAlli.getAllianceCustomFlagStr());
                        }
                    }
                    mail.setLocPvpUser(locPvpUser);
                }
            }

            // 设置进攻方是否胜利
            mail.setWin(isAtkWin);
            // 设置总掠夺资源
            // 设置进攻方, 防守方 PvpUser信息
            mail.setAttackers(attackerMap);
            mail.setDefenders(defenderMap);
            mail.setQuickFight(isQuickFight);
            mail.setRoyalWarId(warId);
            mail.setItemGid(itemGid);
            
            this.createMail(mail);

            List<ViewLWMailPvp> list = multimap.get(lu.getServerId());
            if (list == null) {
                list = Lists.newArrayList();
                multimap.put(lu.getServerId(), list);
            }
            list.add(PvpMail.toLW(mail));
        }

//        for (int serverId : multimap.keySet()) {
//            RPCRWSyncBattleMail.Response resp = new RPCRWSyncBattleMail.Response();
//            resp.type = 1;
//            resp.success = true;
//            Collection<ViewLWMailPvp> co = multimap.get(serverId);
//            for (ViewLWMailPvp mail : co) {
//                resp.pvps.add(mail);
//                resp.userId = mail.userId;
//            }
//            LoggerService.debug("sendItemPvpMail userId:{}, resp:{}",resp.userId,resp);
//            WorldRoyalMessageManager.instance.sendToUser(resp.userId, resp);
//        }
        RoyalScheduleEventManager.instance.submit(new RoyalSyncUseItemMailEvent(multimap));
    }

    public void sendPveMail(RoyalActNode npcNode, boolean isAttackerWin, List<RoyalWarTroop> troops, Map<Long, NPC1Reward> npcRewardMap, Map<Long, Integer> powerLoseMap,
            Map<Long, Integer> totalPowerMap, BattleReport battleReport, Map<Long, Map<Integer, Integer>> survivedSoldierMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> killSoliderMap, RoyalBattleResult battleResult, Map<Long, Integer> increasePetXp) {
//        for (RoyalWarTroop troop : troops) {
//            long userId = troop.getUserId();
//            if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER)
//                continue;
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
//            mail.setAttackerTechData(RoyalBattleService.instance.getBattleTechsFromBattleResult(battleResult, userId));
//            this.createMail(mail);
//
//            syncPveMail(battleReport, mail);
//        }
    }

    private void syncPveMail(BattleReport battleReport, PveMail mail) {
//        RPCRWSyncBattleMail.Response resp = new RPCRWSyncBattleMail.Response();
//        resp.nodeId = battleReport.getNodeId();
//        resp.finishTime = battleReport.getEndTime();
//        resp.startTime = battleReport.getStartTime();
//        resp.type = 4;
//        resp.pve = PveMail.toLW(mail);
//        resp.userId = mail.getUserId();
//        resp.success = true;
//        try {
//            resp.battleData = MyMessagePack.getInstance().read(battleReport.getData(), BattleData.class);
//        } catch (IOException e) {
//            throw RPCExceptions.error(RPCErrorType.ErrorBattleRecordExpired);
//        }
//        WorldRoyalMessageManager.instance.sendToUser(mail.getUserId(), resp);
    }

    public void sendSpyPassiveMail(RoyalWarTroop troopInfo, RoyalMapNode toNode) {
//        if (toNode.hasFog() || toNode.hasProtect())
//            return;
//
//        Set<Long> receivers = Sets.newHashSet();
//
//        RoyalMapNode fromNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
//        WorldRoyalUser fromUser = WorldRoyalUserManager.getInstance().getUserRead(fromNode.getUserId());
//
//        int towerLevel = fromUser.getTowerLevel();
//        int nodeGid = 0;
//
//        if (toNode.isCity()) {
//            receivers.add(toNode.getUserId());
//            nodeGid = GlobalType.cityMajorCity.id();
//        }
//
//        if (toNode.isRoyalFixedNode()) {
//            receivers.add(toNode.getUserId());
//            nodeGid = toNode.getGid();
//        }
//
//        if (nodeGid != 0) {
//            WorldRoyalUser attackWorldUser = WorldRoyalUserManager.getInstance().getUserRead(fromUser.getId());
//            PvpUser attackerInfo = new PvpUser();
//            attackerInfo.setUserId(fromUser.getId());
//            attackerInfo.setUserName(fromUser.getName());
//            attackerInfo.setAllianceId(fromUser.getAllianceId());
//            attackerInfo.setUserCusIcon(attackWorldUser.getCustomIcon());
//            attackerInfo.setUserSysIcon(attackWorldUser.getSystemIcon());
//            attackerInfo.setIconBox(attackWorldUser.getIconBox());
//            if (fromUser.hasAlliance()) {
//                WorldRoyalAlliance worldAlliance = WorldRoyalAllianceManager.getInstance().getAllianceRead(fromUser.getAllianceId());
//                if (worldAlliance != null) {
//                    attackerInfo.setAllianceFlag(worldAlliance.getAllianceCustomFlagStr());
//                    attackerInfo.setAllianceFullName(worldAlliance.getName());
//                    attackerInfo.setAllianceShortName(worldAlliance.getShortName());
//                }
//            }
//
//            for (long receiverId : receivers) {
//                WorldRoyalUser receiver = WorldRoyalUserManager.getInstance().getUserRead(receiverId);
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
//                this.createMail(mail);
//                syncSpyPassiveMail(mail);
//            }
//        }
    }

    public void sendSpyActiveMailFailed(RoyalWarTroop troopInfo, RoyalMapNode toNode, SpyResult spyResult) {
//        RoyalMapNode fromNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
//
//        long receiverId = fromNode.getUserId();
//        WorldRoyalUser fromUser = WorldRoyalUserManager.getInstance().getUserRead(receiverId);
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
//        mail.setLegendServer(fromUser.getServerId());
//        mail.setLegendBattleServer(ConstantConfig.server_id);
//        this.createMail(mail);
//        syncSpyActiveMail(mail);
    }

    public void sendSpyActiveMailSuccess(RoyalWarTroop troopInfo, RoyalMapNode toNode) {
        if (toNode.isCity()) {
            spyCity(troopInfo);
        } 
    }

   

    private void spyCity(RoyalWarTroop troopInfo) {
    	RoyalMapNode fromNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(troopInfo.getFromNodeId());
    	RoyalMapNode toNode = RoyalMapNodeManager.getInstance(troopInfo.getWarId(),troopInfo.getBattleField()).getMapNodeRead(troopInfo.getToNodeId());
        WorldRoyalUser fromUser = WorldRoyalUserManager.getInstance().getUserRead(fromNode.getUserId());

        SpyActiveMail mail = new SpyActiveMail();
        fillCommonData(mail, fromUser.getId(), MailType.SpyActive);

        mail.setLevel(fromUser.getTowerLevel());
        mail.setResult(SpyResult.Success);

        mail.setNodeId(toNode.getId());
        mail.setServerId(ConstantConfig.server_id);
        mail.setNodex(toNode.x());
        mail.setNodey(toNode.y());
        mail.setNodeGid(GlobalType.cityMajorCity.id());
        mail.setNodeLevel(toNode.getLevel());
        WorldRoyalUser toUser = WorldRoyalUserManager.getInstance().getUserRead(toNode.getUserId());

        mail.setTargetId(toUser.getId());
        Map<Integer, Long> totalRes = Maps.newHashMap();
        mail.setTotalRes(totalRes);// 对方城市资源总存量，不包含未收取量
        mail.setUnchargeRes(totalRes);// 对方城市资源未收取量

        mail.setWallMax(toUser.getMaxHp());
        mail.setWallCur(toUser.getCurHp());

        RoyalWarArmy army = RoyalArmyService.instance.getUserArmy(toUser.getId());
        if (army != null) {
            mail.setPuppet(army.getPuppetMap());// 对方城墙城防傀儡具体数量
        }

        mail.setAcademyTech(toUser.getAcademyTechs());// 获取战斗相关的科技和道具的加成
        mail.setUserTech(toUser.getUserTechs());
        mail.setUserEquip(toUser.getEquipTechs());
        mail.setBadgeBuffs(toUser.getBadgeTechs());
        Map<Long, ReinforceUser> reinforceUser = getReinforceUserViewList(toNode.getId(), troopInfo.getWarId(),troopInfo.getBattleField());
        mail.setReinforceUser(reinforceUser);
        Map<Integer, Integer> mapSoldiers = Maps.newHashMap(army.getSoldierMap());
        RoyalWarNodeCity city = RoyalCityNodeService.instance.getCity(toUser.getId());
        mail.setSolider(mapSoldiers);

        PvpUser targetInfo = new PvpUser();
        targetInfo.setUserId(toUser.getId());
        targetInfo.setUserName(toUser.getName());
        targetInfo.setUserCusIcon(toUser.getCustomIcon());
        targetInfo.setUserSysIcon(toUser.getSystemIcon());
        targetInfo.setIconBox(toUser.getIconBox());
        if (toUser.hasAlliance()) {
            WorldRoyalAlliance alliance = WorldRoyalAllianceManager.getInstance().getAllianceRead(toUser.getAllianceId());
            targetInfo.setAllianceId(alliance.getId());
            targetInfo.setAllianceFullName(alliance.getName());
            targetInfo.setAllianceShortName(alliance.getShortName());
            targetInfo.setAllianceFlag(alliance.getAllianceCustomFlagStr());
        } else {
            targetInfo.setAllianceId(AllianceInfo.NO_ALLIANCE);
        }
        mail.setTargetInfo(targetInfo);
        mail.setLegendBattleServer(ConstantConfig.server_id);
        mail.setLegendServer(fromUser.getServerId());
        mail.setHeros(toUser.getHeros());
        mail.setEquips(toUser.getEquips());
        mail.setTitans(toUser.getTitans());
        mail.setFighters(toUser.getFighters());

        this.createMail(mail);
        syncSpyActiveMail(mail);
    }

    private Map<Long, ReinforceUser> getReinforceUserViewList(long nodeId, long warId, int battleField) {
        Map<Long, ReinforceUser> reinforceUser = Maps.newHashMap();
        for (RoyalWarTroop troop : RoyalTroopService.instance.getDefendTroopList(nodeId, warId, battleField)) {
            ReinforceUser tempUser = new ReinforceUser();
            WorldRoyalUser worldUser = WorldRoyalUserManager.getInstance().getUserRead(troop.getUserId());
            tempUser.setUserId(worldUser.getId());
            tempUser.setName(worldUser.getName());
            tempUser.setLevel(worldUser.getUserLevel());
            tempUser.setCustomIcon(worldUser.getCustomIcon());
            tempUser.setSystemIcon(worldUser.getSystemIcon());
            tempUser.setSoliders(troop.getSoldiers());
            tempUser.setBadgeBuffs(worldUser.getBadgeTechs());
            tempUser.setFullData(1);
            tempUser.setCityLevel(worldUser.getCityLevel());
            reinforceUser.put(worldUser.getId(), tempUser);
        }
        return reinforceUser;
    }

    private void syncSpyActiveMail(SpyActiveMail mail) {
        RPCRWSyncBattleMail.Response resp = new RPCRWSyncBattleMail.Response();
        resp.type = 3;
        resp.spyActiveMail = SpyActiveMail.toLW(mail);
        resp.userId = mail.getUserId();
        resp.success = true;
        WorldRoyalMessageManager.instance.sendToUser(mail.getUserId(), resp);
    }

    private void syncSpyPassiveMail(SpyPassiveMail mail) {
        RPCRWSyncBattleMail.Response resp = new RPCRWSyncBattleMail.Response();
        resp.type = 2;
        resp.spyPassiveMail = SpyPassiveMail.toLW(mail);
        resp.userId = mail.getUserId();
        resp.success = true;
        WorldRoyalMessageManager.instance.sendToUser(mail.getUserId(), resp);
    }

//    private static int sumMap(Map<Long, Map<Integer, Integer>> map, long key) {
//        int value = 0;
//        if (map.containsKey(key)) {
//            for (int v : map.get(key).values()) {
//                value += v;
//            }
//        }
//        return value;
//    }

}