package com.camelgames.expeditionwarserver.service;

import com.camelgames.doomsdayserver.BurningBuild;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.SpyResult;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.BattleReport;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.bean.mail.PvpMail;
import com.camelgames.doomsdayserver.bean.mail.PvpUser;
import com.camelgames.doomsdayserver.bean.mail.ReinforceUser;
import com.camelgames.doomsdayserver.bean.mail.SpyActiveMail;
import com.camelgames.doomsdayserver.bean.mail.SpyPassiveMail;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.battle.BattleData;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar.RPCEWSyncBattleMail;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailPvp;
import com.camelgames.expeditionwarserver.GameStorageManager;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarArmy;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarNodeCity;
import com.camelgames.expeditionwarserver.bean.ExpeditionWarTroop;
import com.camelgames.expeditionwarserver.world.ExpeditionCityNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNode;
import com.camelgames.expeditionwarserver.world.ExpeditionMapNodeManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionAlliance;
import com.camelgames.expeditionwarserver.world.WorldExpeditionAllianceManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionMessageManager;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class ExpeditionMailService {

    public static ExpeditionMailService instance;

    protected GameStorageManager storageManager;

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public ExpeditionMailService() {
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

    public void sendPvpMail(List<Long> userIds, ExpeditionMapNode mapNode, BurningBuild burningBuild, boolean isQuickFight, boolean isAtkWin, BattleReport battleReport, Map<Long, PvpUser> attackerMap,
            Map<Long, PvpUser> defenderMap, Map<Integer, Integer> totalRobRes, boolean sos, Map<Long, Integer> increasePetXpMap , Map<Long, Map<Integer, Integer>> heroWoundToSurvivedMap) {
        Map<Integer, List<ViewLWMailPvp>> multimap = Maps.newHashMap();
        for (long userId : userIds) {
            WorldExpeditionUser lu = WorldExpeditionUserManager.getInstance().getUserRead(userId);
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
                ExpeditionCityNode tempNode = (ExpeditionCityNode) mapNode;
                mail.setLocUser(tempNode.getUserId());
                mail.setLocGid(GlobalType.mapCity.getId());
                mail.setLocLevel(tempNode.getLevel());
            } else if (mapNode.isExpeditionBaseTower() || mapNode.isExpeditionBuffTower() || mapNode.isExpeditionMine() || mapNode.isExpeditionWatchTower()) {
                mail.setLocUser(mapNode.getFirstDefenceUser());
                mail.setLocGid(mapNode.getGid());
            }
            if (burningBuild != null) {
                mail.setCurHp(burningBuild.getCurHp());
                mail.setMaxHp(burningBuild.getMaxHp());
                mail.setBurnTime(burningBuild.getBurnTime());
            }

            if (mail.getLocUser() > UserInfo.ADMIN_USER) {
                WorldExpeditionUser worldUser = WorldExpeditionUserManager.getInstance().getUserRead(mail.getLocUser());
                if (worldUser != null) {
                    PvpUser locPvpUser = new PvpUser();
                    locPvpUser.setUserId(worldUser.getId());
                    locPvpUser.setUserName(worldUser.getName());
                    locPvpUser.setUserCusIcon(worldUser.getCustomIcon());
                    locPvpUser.setUserSysIcon(worldUser.getSystemIcon());
                    locPvpUser.setIconBox(worldUser.getIconBox());

                    if (worldUser.hasAlliance()) {
                        WorldExpeditionAlliance worldAlli = WorldExpeditionAllianceManager.getInstance().getAllianceRead(worldUser.getAllianceId());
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
            
            this.createMail(mail);
            
            RPCEWSyncBattleMail.Response resp = new RPCEWSyncBattleMail.Response();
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
            WorldExpeditionMessageManager.instance.sendToUser(resp.userId, resp);
        }

    }

    public void sendSpyPassiveMail(ExpeditionWarTroop troopInfo, ExpeditionMapNode toNode) {
        if (toNode.hasFog() || toNode.hasProtect())
            return;

        Set<Long> receivers = Sets.newHashSet();

        ExpeditionMapNode fromNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        WorldExpeditionUser fromUser = WorldExpeditionUserManager.getInstance().getUserRead(fromNode.getUserId());

        int towerLevel = fromUser.getTowerLevel();
        int nodeGid = 0;

        if (toNode.isCity()) {
            receivers.add(toNode.getUserId());
            nodeGid = GlobalType.cityMajorCity.id();
        }

        if (nodeGid != 0) {
            WorldExpeditionUser attackWorldUser = WorldExpeditionUserManager.getInstance().getUserRead(fromUser.getId());
            PvpUser attackerInfo = new PvpUser();
            attackerInfo.setUserId(fromUser.getId());
            attackerInfo.setUserName(fromUser.getName());
            attackerInfo.setAllianceId(fromUser.getAllianceId());
            attackerInfo.setUserCusIcon(attackWorldUser.getCustomIcon());
            attackerInfo.setUserSysIcon(attackWorldUser.getSystemIcon());
            attackerInfo.setIconBox(attackWorldUser.getIconBox());
            if (fromUser.hasAlliance()) {
                WorldExpeditionAlliance worldAlliance = WorldExpeditionAllianceManager.getInstance().getAllianceRead(fromUser.getAllianceId());
                if (worldAlliance != null) {
                    attackerInfo.setAllianceFlag(worldAlliance.getAllianceCustomFlagStr());
                    attackerInfo.setAllianceFullName(worldAlliance.getName());
                    attackerInfo.setAllianceShortName(worldAlliance.getShortName());
                }
            }

            for (long receiverId : receivers) {
                WorldExpeditionUser receiver = WorldExpeditionUserManager.getInstance().getUserRead(receiverId);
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
                mail.setLegendServer(receiver.getServerId());
                mail.setLegendBattleServer(ConstantConfig.server_id);
                this.createMail(mail);
                syncSpyPassiveMail(mail);
            }
        }
    }

    public void sendSpyActiveMailFailed(ExpeditionWarTroop troopInfo, ExpeditionMapNode toNode, SpyResult spyResult) {
        ExpeditionMapNode fromNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());

        long receiverId = fromNode.getUserId();
        WorldExpeditionUser fromUser = WorldExpeditionUserManager.getInstance().getUserRead(receiverId);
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

    public void sendSpyActiveMailSuccess(ExpeditionWarTroop troopInfo, ExpeditionMapNode toNode) {
        if (toNode.isCity()) {
            spyCity(troopInfo);
        } else if (toNode.isExpeditionBaseTower() || toNode.isExpeditionBuffTower() || toNode.isExpeditionMine() || toNode.isExpeditionWatchTower()) {
            spyExpeditionNode(troopInfo);
        }
    }

    private void spyExpeditionNode(ExpeditionWarTroop troopInfo) {
        ExpeditionMapNode fromNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        ExpeditionMapNode toNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        WorldExpeditionUser fromUser = WorldExpeditionUserManager.getInstance().getUserRead(fromNode.getUserId());

        SpyActiveMail mail = new SpyActiveMail();
        fillCommonData(mail, fromUser.getId(), MailType.SpyActive);

        mail.setLevel(fromUser.getTowerLevel());
        mail.setResult(SpyResult.Success);

        mail.setNodeId(toNode.getId());
        mail.setServerId(ConstantConfig.server_id);
        mail.setNodex(toNode.x());
        mail.setNodey(toNode.y());
        mail.setNodeGid(toNode.getGid());
        mail.setLegendServer(fromUser.getServerId());
        mail.setLegendBattleServer(ConstantConfig.server_id);

        Map<Long, ReinforceUser> reinforceUser = getReinforceUserViewList(toNode.getId(), troopInfo.getWarId());
        mail.setReinforceUser(reinforceUser);

        createMail(mail);
        syncSpyActiveMail(mail);
    }

    private void spyCity(ExpeditionWarTroop troopInfo) {
        ExpeditionMapNode fromNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getFromNodeId());
        ExpeditionMapNode toNode = ExpeditionMapNodeManager.getInstance(troopInfo.getWarId()).getMapNodeRead(troopInfo.getToNodeId());
        WorldExpeditionUser fromUser = WorldExpeditionUserManager.getInstance().getUserRead(fromNode.getUserId());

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
        WorldExpeditionUser toUser = WorldExpeditionUserManager.getInstance().getUserRead(toNode.getUserId());

        mail.setTargetId(toUser.getId());

        mail.setWallMax(toUser.getMaxHp());
        mail.setWallCur(toUser.getCurHp());

        ExpeditionWarArmy army = ExpeditionArmyService.instance.getUserArmy(toUser.getId());
        if (army != null) {
            mail.setPuppet(army.getPuppetMap());// 对方城墙城防傀儡具体数量
        }

        mail.setAcademyTech(toUser.getAcademyTechs());// 获取战斗相关的科技和道具的加成
        mail.setUserTech(toUser.getUserTechs());
        mail.setUserEquip(toUser.getEquipTechs());
        mail.setBadgeBuffs(toUser.getBadgeTechs());
//        mail.setMagics(toUser.getMagics());
//        mail.setArtifacts(toUser.getArtifacts());
//        mail.setStatues(toUser.getStatues());
        Map<Long, ReinforceUser> reinforceUser = getReinforceUserViewList(toNode.getId(), troopInfo.getWarId());
        mail.setReinforceUser(reinforceUser);
        Map<Integer, Integer> mapSoldiers = Maps.newHashMap(army.getSoldierMap());
        ExpeditionWarNodeCity city = ExpeditionCityNodeService.instance.getCity(toUser.getId());
        if (city != null && city.getPetGid() > 0 && city.isPetIdle()) {
            mapSoldiers.put(city.getPetGid(), 1);

            mail.setPet(ExpeditionPetService.instance.getSpyPetList(toUser.getId()));
            mail.setPetSkills(ExpeditionPetService.instance.getSpyPetSkillList(toUser.getId()));
            mail.setPetName(ExpeditionPetService.instance.getSpyPetName(toUser.getId()));
        }
        mail.setSolider(mapSoldiers);

        PvpUser targetInfo = new PvpUser();
        targetInfo.setUserId(toUser.getId());
        targetInfo.setUserName(toUser.getName());
        targetInfo.setUserCusIcon(toUser.getCustomIcon());
        targetInfo.setUserSysIcon(toUser.getSystemIcon());
        targetInfo.setIconBox(toUser.getIconBox());
        if (toUser.hasAlliance()) {
            WorldExpeditionAlliance alliance = WorldExpeditionAllianceManager.getInstance().getAllianceRead(toUser.getAllianceId());
            targetInfo.setAllianceId(alliance.getId());
            targetInfo.setAllianceFullName(alliance.getName());
            targetInfo.setAllianceShortName(alliance.getShortName());
            targetInfo.setAllianceFlag(alliance.getAllianceCustomFlagStr());
        } else {
            targetInfo.setAllianceId(AllianceInfo.NO_ALLIANCE);
        }
        mail.setTargetInfo(targetInfo);
        mail.setLegendServer(fromUser.getServerId());
        mail.setLegendBattleServer(ConstantConfig.server_id);
        
        mail.setHeros(toUser.getHeros());
        mail.setEquips(toUser.getEquips());
        mail.setTitans(toUser.getTitans());
        mail.setFighters(toUser.getFighter());

        this.createMail(mail);
        syncSpyActiveMail(mail);
    }

    private Map<Long, ReinforceUser> getReinforceUserViewList(long nodeId, long warId) {
        Map<Long, ReinforceUser> reinforceUser = Maps.newHashMap();
        for (ExpeditionWarTroop troop : ExpeditionTroopService.instance.getDefendTroopList(nodeId, warId)) {
            ReinforceUser tempUser = new ReinforceUser();
            WorldExpeditionUser worldUser = WorldExpeditionUserManager.getInstance().getUserRead(troop.getUserId());
            tempUser.setUserId(worldUser.getId());
            tempUser.setName(worldUser.getName());
            tempUser.setLevel(worldUser.getUserLevel());
            tempUser.setCustomIcon(worldUser.getCustomIcon());
            tempUser.setSystemIcon(worldUser.getSystemIcon());
            tempUser.setSoliders(troop.getSoldiers());
            if (ExpeditionPetService.instance.soldiersConstainsPet(troop.getSoldiers())) {
                tempUser.setPet(ExpeditionPetService.instance.getSpyPetList(troop.getUserId()));
                tempUser.setPetSkills(ExpeditionPetService.instance.getSpyPetSkillList(troop.getUserId()));
                tempUser.setPetName(ExpeditionPetService.instance.getSpyPetName(troop.getUserId()));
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
        RPCEWSyncBattleMail.Response resp = new RPCEWSyncBattleMail.Response();
        resp.type = 3;
        resp.battleId = mail.getId();
        resp.spyActiveMail = SpyActiveMail.toLW(mail);
        resp.userId = mail.getUserId();
        resp.success = true;
        WorldExpeditionMessageManager.instance.sendToUser(mail.getUserId(), resp);
    }

    private void syncSpyPassiveMail(SpyPassiveMail mail) {
        RPCEWSyncBattleMail.Response resp = new RPCEWSyncBattleMail.Response();
        resp.type = 2;
        resp.battleId = mail.getId();
        resp.spyPassiveMail = SpyPassiveMail.toLW(mail);
        resp.userId = mail.getUserId();
        resp.success = true;
        WorldExpeditionMessageManager.instance.sendToUser(mail.getUserId(), resp);
    }

}