package com.camelgames.legendwarserver.service;

import com.camelgames.Assertion;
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
import com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar.RPCLWSyncBattleMail;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailActivityMonster;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailPvp;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.legendwarserver.GameStorageManager;
import com.camelgames.legendwarserver.bean.LegendWarArmy;
import com.camelgames.legendwarserver.bean.LegendWarNodeCity;
import com.camelgames.legendwarserver.bean.LegendWarTroop;
import com.camelgames.legendwarserver.service.battle.LegendBattleResult;
import com.camelgames.legendwarserver.service.battle.LegendBattleService;
import com.camelgames.legendwarserver.world.LegendCityNode;
import com.camelgames.legendwarserver.world.LegendMapNode;
import com.camelgames.legendwarserver.world.LegendMapNodeManager;
import com.camelgames.legendwarserver.world.LegendNpc1Node;
import com.camelgames.legendwarserver.world.WorldLegendAlliance;
import com.camelgames.legendwarserver.world.WorldLegendAllianceManager;
import com.camelgames.legendwarserver.world.WorldLegendMessageManager;
import com.camelgames.legendwarserver.world.WorldLegendUser;
import com.camelgames.legendwarserver.world.WorldLegendUserManager;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class LegendMailService {

    public static LegendMailService instance;

    protected GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public LegendMailService() {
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

    public void sendActivityBossMail(List<Long> users, Map<Long, Long> damageScoreMap, long hp, Map<Long, Long> persentMap, int gid, int level, LegendBattleResult battleResult,
            Map<Long, List<Reward>> rewardsMap, long leftHp, long bossTotalHp) {
        Map<Integer, List<ViewLWMailActivityMonster>> multimap = Maps.newHashMap();
        for (long userId : users) {
            WorldLegendUser lu = WorldLegendUserManager.getInstance().getUserRead(userId);
            if (lu == null) {
                continue;
            }
            ActivityMonsterMail mail = new ActivityMonsterMail();
            mail.setLegendServer(lu.getServerId());
            mail.setLegendWarId(lu.getJoinWarId());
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
            if (rewards != null && rewards.size() > 0) {
                LegendRewardService.instance.giveReward(userId, rewards);
            }
            mail.setReward(RewardUtil.toList(rewards));
            this.createMail(mail);
            LegendBattleLogger.recordPve(mail);

            List<ViewLWMailActivityMonster> list = multimap.get(lu.getServerId());
            if (list == null) {
                list = Lists.newArrayList();
                multimap.put(lu.getServerId(), list);
            }
            list.add(ActivityMonsterMail.toLW(mail));
        }

        for (int serverId : multimap.keySet()) {
            RPCLWSyncBattleMail.Response resp = new RPCLWSyncBattleMail.Response();
            resp.battleId = battleResult.battleReport.getId();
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
            WorldLegendMessageManager.instance.sendToUser(resp.userId, resp);
        }
    }

    public void sendPvpMail(List<Long> userIds, LegendMapNode mapNode, BurningBuild burningBuild, boolean isQuickFight, boolean isAtkWin, BattleReport battleReport, Map<Long, PvpUser> attackerMap,
            Map<Long, PvpUser> defenderMap, Map<Integer, Integer> totalRobRes, boolean sos, Map<Long, Integer> increasePetXpMap, Map<Long, Boolean> v6Map, Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap) {
        Map<Integer, List<ViewLWMailPvp>> multimap = Maps.newHashMap();
        for (long userId : userIds) {
            WorldLegendUser lu = WorldLegendUserManager.getInstance().getUserRead(userId);
            if (lu == null) {
                continue;
            }
            PvpMail mail = new PvpMail();
            mail.setLegendServer(lu.getServerId());
            mail.setLegendWarId(lu.getJoinWarId());
            mail.setLegendBattleServer(ConstantConfig.server_id);
            fillCommonData(mail, userId, MailType.Pvp);
            mail.setPlayBackId(battleReport == null ? BattleReport.NO_REPORT : battleReport.getRealId());
            mail.setServerId(ConstantConfig.server_id);
            mail.setLocX(mapNode.x());
            mail.setLocY(mapNode.y());
            mail.setLocAllianceId(AllianceInfo.NO_ALLIANCE);
            if (mapNode.isCity()) {
                LegendCityNode tempNode = (LegendCityNode) mapNode;
                mail.setLocUser(tempNode.getUserId());
                mail.setLocGid(GlobalType.mapCity.getId());
                mail.setLocLevel(tempNode.getLevel());
            } else if (mapNode.isNpc9()) {
                mail.setLocUser(mapNode.getFirstDefenceUser());
                mail.setLocGid(GlobalType.mapNpc9.id());
            }
            if (burningBuild != null) {
                mail.setCurHp(burningBuild.getCurHp());
                mail.setMaxHp(burningBuild.getMaxHp());
                mail.setBurnTime(burningBuild.getBurnTime());
            }

            if (mail.getLocUser() > UserInfo.ADMIN_USER) {
                WorldLegendUser worldUser = WorldLegendUserManager.getInstance().getUserRead(mail.getLocUser());
                if (worldUser != null) {
                    PvpUser locPvpUser = new PvpUser();
                    locPvpUser.setUserId(worldUser.getId());
                    locPvpUser.setUserName(worldUser.getName());
                    locPvpUser.setUserCusIcon(worldUser.getCustomIcon());
                    locPvpUser.setUserSysIcon(worldUser.getSystemIcon());
                    locPvpUser.setIconBox(worldUser.getIconBox());

                    if (worldUser.hasAlliance()) {
                        WorldLegendAlliance worldAlli = WorldLegendAllianceManager.getInstance().getAllianceRead(worldUser.getAllianceId());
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
            LegendBattleLogger.recordPvp(mail);
            
            RPCLWSyncBattleMail.Response resp = new RPCLWSyncBattleMail.Response();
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
            WorldLegendMessageManager.instance.sendToUser(resp.userId, resp);

        }
    }

    private void syncPveMail(BattleReport battleReport, PveMail mail) {
        RPCLWSyncBattleMail.Response resp = new RPCLWSyncBattleMail.Response();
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
        WorldLegendMessageManager.instance.sendToUser(mail.getUserId(), resp);
    }

    public void sendSpyPassiveMail(LegendWarTroop troopInfo, LegendMapNode toNode) {
        if (toNode.hasFog() || toNode.hasProtect())
            return;

        Set<Long> receivers = Sets.newHashSet();

        LegendMapNode fromNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        WorldLegendUser fromUser = WorldLegendUserManager.getInstance().getUserRead(fromNode.getUserId());

        int towerLevel = fromUser.getTowerLevel();
        int nodeGid = 0;

        if (toNode.isCity()) {
            receivers.add(toNode.getUserId());
            nodeGid = GlobalType.cityMajorCity.id();
        }

        if (nodeGid != 0) {
            WorldLegendUser attackWorldUser = WorldLegendUserManager.getInstance().getUserRead(fromUser.getId());
            PvpUser attackerInfo = new PvpUser();
            attackerInfo.setUserId(fromUser.getId());
            attackerInfo.setUserName(fromUser.getName());
            attackerInfo.setAllianceId(fromUser.getAllianceId());
            attackerInfo.setUserCusIcon(attackWorldUser.getCustomIcon());
            attackerInfo.setUserSysIcon(attackWorldUser.getSystemIcon());
            attackerInfo.setIconBox(attackWorldUser.getIconBox());
            if (fromUser.hasAlliance()) {
                WorldLegendAlliance worldAlliance = WorldLegendAllianceManager.getInstance().getAllianceRead(fromUser.getAllianceId());
                if (worldAlliance != null) {
                    attackerInfo.setAllianceFlag(worldAlliance.getAllianceCustomFlagStr());
                    attackerInfo.setAllianceFullName(worldAlliance.getName());
                    attackerInfo.setAllianceShortName(worldAlliance.getShortName());
                }
            }

            for (long receiverId : receivers) {
                WorldLegendUser receiver = WorldLegendUserManager.getInstance().getUserRead(receiverId);
                // 向被侦查玩家发送邮件
                SpyPassiveMail mail = new SpyPassiveMail();
                fillCommonData(mail, receiverId, MailType.SpyPassive);
                mail.setAttackerId(fromUser.getId());
                mail.setAttackerX(fromNode.x());
                mail.setAttackerY(fromNode.y());
                mail.setAtkSpyLvl(towerLevel);
                mail.setAllianceId(fromUser.getAllianceId());
                mail.setSpyNode(nodeGid);
                mail.setNodeId(toNode.getId());
                mail.setNodex(toNode.x());
                mail.setNodey(toNode.y());
                mail.setAttackerInfo(attackerInfo);
                mail.setLegendBattleServer(ConstantConfig.server_id);
                mail.setLegendServer(receiver.getServerId());
                this.createMail(mail);
                syncSpyPassiveMail(mail);
            }
        }
    }

    public void sendSpyActiveMailFailed(LegendWarTroop troopInfo, LegendMapNode toNode, SpyResult spyResult) {
        LegendMapNode fromNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());

        long receiverId = fromNode.getUserId();
        WorldLegendUser fromUser = WorldLegendUserManager.getInstance().getUserRead(receiverId);
        // 侦查邮件基本信息
        SpyActiveMail mail = new SpyActiveMail();
        fillCommonData(mail, receiverId, MailType.SpyActive);

        // 发送邮件：目标正在战斗中无法侦查
        mail.setNodeId(toNode.getId());
        mail.setServerId(ConstantConfig.server_id);
        mail.setNodex(toNode.x());
        mail.setNodey(toNode.y());
        mail.setResult(spyResult);
        if (toNode.isEmpty()) {
            mail.setTargetId(0);
        } else if (toNode.isCity()) {
            mail.setTargetId(toNode.getUserId());
            mail.setNodeLevel(toNode.getLevel());
            mail.setNodeGid(GlobalType.cityMajorCity.id());
        }
        mail.setLegendServer(fromUser.getServerId());
        mail.setLegendBattleServer(ConstantConfig.server_id);
        this.createMail(mail);
        syncSpyActiveMail(mail);
    }

    public void sendSpyActiveMailSuccess(LegendWarTroop troopInfo, LegendMapNode toNode) {
        Assertion.isFalse(toNode.isNpc(), "user %d can't spy npc node", troopInfo.getUserId());
        if (toNode.isCity()) {
            spyCity(troopInfo);
        } else if (toNode.isNpc9()) {
            spyNpc9Node(troopInfo);
        }
    }

    private void spyNpc9Node(LegendWarTroop troopInfo) {
        LegendMapNode fromNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        LegendMapNode toNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        WorldLegendUser fromUser = WorldLegendUserManager.getInstance().getUserRead(fromNode.getUserId());

        SpyActiveMail mail = new SpyActiveMail();
        fillCommonData(mail, fromUser.getId(), MailType.SpyActive);

        mail.setLevel(fromUser.getTowerLevel());
        mail.setResult(SpyResult.Success);

        mail.setNodeId(toNode.getId());
        mail.setServerId(ConstantConfig.server_id);
        mail.setNodex(toNode.x());
        mail.setNodey(toNode.y());
        mail.setNodeGid(GlobalType.mapNpc9.id());
        mail.setLegendBattleServer(ConstantConfig.server_id);
        mail.setLegendServer(fromUser.getServerId());

        Map<Long, ReinforceUser> reinforceUser = getReinforceUserViewList(toNode.getId(), troopInfo.getWarId());
        mail.setReinforceUser(reinforceUser);

        createMail(mail);
        syncSpyActiveMail(mail);
    }

    private void spyCity(LegendWarTroop troopInfo) {
        LegendMapNode fromNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        LegendMapNode toNode = LegendMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        WorldLegendUser fromUser = WorldLegendUserManager.getInstance().getUserRead(fromNode.getUserId());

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
        WorldLegendUser toUser = WorldLegendUserManager.getInstance().getUserRead(toNode.getUserId());

        mail.setTargetId(toUser.getId());
        Map<Integer, Long> totalRes = Maps.newHashMap();
        mail.setTotalRes(totalRes);// 对方城市资源总存量，不包含未收取量
        mail.setUnchargeRes(totalRes);// 对方城市资源未收取量

        mail.setWallMax(toUser.getMaxHp());
        mail.setWallCur(toUser.getCurHp());

        LegendWarArmy army = LegendArmyService.instance.getUserArmy(toUser.getId());
        if (army != null) {
            mail.setPuppet(army.getPuppetMap());// 对方城墙城防傀儡具体数量
        }

        mail.setAcademyTech(toUser.getAcademyTechs());// 获取战斗相关的科技和道具的加成
        mail.setUserTech(toUser.getUserTechs());
        mail.setUserEquip(toUser.getEquipTechs());
        mail.setBadgeBuffs(toUser.getBadgeTechs());
        Map<Long, ReinforceUser> reinforceUser = getReinforceUserViewList(toNode.getId(), troopInfo.getWarId());
        mail.setReinforceUser(reinforceUser);
        Map<Integer, Integer> mapSoldiers = Maps.newHashMap(army.getSoldierMap());
        LegendWarNodeCity city = LegendCityNodeService.instance.getCity(toUser.getId());
        if (city != null && city.getPetGid() > 0 && city.isPetIdle()) {
            mapSoldiers.put(city.getPetGid(), 1);

            mail.setPet(LegendPetService.instance.getSpyPetList(toUser.getId()));
            mail.setPetSkills(LegendPetService.instance.getSpyPetSkillList(toUser.getId()));
            mail.setPetName(LegendPetService.instance.getSpyPetName(toUser.getId()));
        }
        mail.setSolider(mapSoldiers);

        PvpUser targetInfo = new PvpUser();
        targetInfo.setUserId(toUser.getId());
        targetInfo.setUserName(toUser.getName());
        targetInfo.setUserCusIcon(toUser.getCustomIcon());
        targetInfo.setUserSysIcon(toUser.getSystemIcon());
        targetInfo.setIconBox(toUser.getIconBox());
        if (toUser.hasAlliance()) {
            WorldLegendAlliance alliance = WorldLegendAllianceManager.getInstance().getAllianceRead(toUser.getAllianceId());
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

    private Map<Long, ReinforceUser> getReinforceUserViewList(long nodeId, long warId) {
        Map<Long, ReinforceUser> reinforceUser = Maps.newHashMap();
        for (LegendWarTroop troop : LegendTroopService.instance.getDefendTroopList(nodeId, warId)) {
            ReinforceUser tempUser = new ReinforceUser();
            WorldLegendUser worldUser = WorldLegendUserManager.getInstance().getUserRead(troop.getUserId());
            tempUser.setUserId(worldUser.getId());
            tempUser.setName(worldUser.getName());
            tempUser.setLevel(worldUser.getUserLevel());
            tempUser.setCustomIcon(worldUser.getCustomIcon());
            tempUser.setSystemIcon(worldUser.getSystemIcon());
            tempUser.setSoliders(troop.getSoldiers());
            if (LegendPetService.instance.soldiersConstainsPet(troop.getSoldiers())) {
                tempUser.setPet(LegendPetService.instance.getSpyPetList(troop.getUserId()));
                tempUser.setPetSkills(LegendPetService.instance.getSpyPetSkillList(troop.getUserId()));
                tempUser.setPetName(LegendPetService.instance.getSpyPetName(troop.getUserId()));
            }
            tempUser.setBadgeBuffs(worldUser.getBadgeTechs());
            tempUser.setFullData(1);
            tempUser.setCityLevel(worldUser.getCityLevel());
//            tempUser.setIconBox(worldUser.getIconBox());
//            tempUser.setMagics(worldUser.getMagics());
//            tempUser.setArtifacts(worldUser.getArtifacts());
//            tempUser.setStatues(worldUser.getStatues());
            reinforceUser.put(worldUser.getId(), tempUser);
        }
        return reinforceUser;
    }

    private void syncSpyActiveMail(SpyActiveMail mail) {
        RPCLWSyncBattleMail.Response resp = new RPCLWSyncBattleMail.Response();
        resp.type = 3;
        resp.battleId = mail.getId();
        resp.spyActiveMail = SpyActiveMail.toLW(mail);
        resp.userId = mail.getUserId();
        resp.success = true;
        WorldLegendMessageManager.instance.sendToUser(mail.getUserId(), resp);
    }

    private void syncSpyPassiveMail(SpyPassiveMail mail) {
        RPCLWSyncBattleMail.Response resp = new RPCLWSyncBattleMail.Response();
        resp.type = 2;
        resp.battleId = mail.getId();
        resp.spyPassiveMail = SpyPassiveMail.toLW(mail);
        resp.userId = mail.getUserId();
        resp.success = true;
        WorldLegendMessageManager.instance.sendToUser(mail.getUserId(), resp);
    }

    public void sendPveMail(LegendNpc1Node npcNode, boolean isAttackerWin, List<LegendWarTroop> troops, Map<Long, NPC1Reward> npcRewardMap, Map<Long, Integer> powerLoseMap,
            Map<Long, Integer> totalPowerMap, BattleReport battleReport, Map<Long, Map<Integer, Integer>> survivedSoldierMap, Map<Long, Map<Integer, Integer>> woundedSoliderMap,
            Map<Long, Map<Integer, Integer>> deathSoliderMap, Map<Long, Map<Integer, Integer>> killSoliderMap, LegendBattleResult battleResult, Map<Long, Integer> increasePetXp) {
        for (LegendWarTroop troop : troops) {
            long userId = troop.getUserId();
            if (userId == UserInfo.NO_USER || userId == UserInfo.NPC_USER)
                continue;

            WorldLegendUser user = WorldLegendUserManager.getInstance().getUserRead(userId);

            int monsterLevel = PveMail.NO_MONSTER_LEVEL;
            PveMail mail = new PveMail();
            fillCommonData(mail, userId, MailType.Pve);

            if (npcRewardMap.containsKey(userId)) {
                NPC1Reward npcReward = npcRewardMap.get(userId);
                List<Reward> allReward = new ArrayList<Reward>();
                allReward.addAll(npcReward.getNormalReward());
                allReward.addAll(npcReward.getActivityReward());
                mail.setReward(RewardUtil.toList(allReward));
                mail.setExtRewards(npcReward.getExtraReward());
                mail.setFirstKillRewards(npcReward.getFirstKillReward());
            }

            if (isAttackerWin) {
                mail.setXp(0);
            }

            mail.setWin(isAttackerWin);

            mail.setPlayBackId(battleReport == null ? BattleReport.NO_REPORT : battleReport.getRealId());

            mail.setDeathSolider(sumMap(deathSoliderMap, userId));
            mail.setWoundedSolider(sumMap(woundedSoliderMap, userId));
            mail.setKillSolider(sumMap(killSoliderMap, userId));
            mail.setSurvivalSolider(sumMap(survivedSoldierMap, userId));

            if (totalPowerMap.containsKey(userId))
                mail.setTotalPower(totalPowerMap.get(userId));

            if (powerLoseMap.containsKey(userId))
                mail.setLosePower(powerLoseMap.get(userId));

            mail.setLocGid(npcNode.getGid());
            mail.setServerId(ConstantConfig.server_id);
            mail.setLocX(npcNode.x());
            mail.setLocY(npcNode.y());

            mail.setLocLevel(npcNode.getLevel());

            int nodeLeftSolider = sumMap(woundedSoliderMap, UserInfo.NPC_USER) + sumMap(survivedSoldierMap, UserInfo.NPC_USER);
            mail.setNodeLeftSolider(nodeLeftSolider);// NPC剩余士兵

            mail.setNodeLoss(sumMap(deathSoliderMap, UserInfo.NPC_USER));// NPC损失士兵
            mail.setVisitSuccess(true);
            mail.setMonsterLevel(monsterLevel);
            mail.setAttackerTechData(LegendBattleService.instance.getBattleTechsFromBattleResult(battleResult, userId));
            mail.setLegendServer(user.getServerId());
            mail.setLegendBattleServer(ConstantConfig.server_id);
            this.createMail(mail);

            syncPveMail(battleReport, mail);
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

}