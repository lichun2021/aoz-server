package com.camelgames.doomsdayserver.service.alliance;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.AllianceSkillStatus;
import com.camelgames.doomsdayserver.GameEnums.BuildingStatus;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.MarchType;
import com.camelgames.doomsdayserver.GameEnums.TroopStatus;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.CityMoveType;
import com.camelgames.doomsdayserver.bean.AllianceBuildingInfo;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.AllianceMember;
import com.camelgames.doomsdayserver.bean.AllianceSkill;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.ResourceNodeInfo;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.TroopInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserPrayerDonateLog;
import com.camelgames.doomsdayserver.bean.chat.AllianceChat;
import com.camelgames.doomsdayserver.bean.mail.AllianceSkillActivateMail;
import com.camelgames.doomsdayserver.configs.AllianceSkillConf;
import com.camelgames.doomsdayserver.configs.AllianceSkillConf.AllianceSkillLevelConf;
import com.camelgames.doomsdayserver.configs.AllianceSkillConfManager;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceSkill;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.schedule.FinishedAllianceSkillEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.schedule.UseAllianceHieronProtectEvent;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.AllianceDonateLogService;
import com.camelgames.doomsdayserver.service.ChatService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.FarmService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.MailService;
import com.camelgames.doomsdayserver.service.Mails;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.doomsdayserver.service.TroopService;
import com.camelgames.doomsdayserver.service.UserDonateLogService;
import com.camelgames.doomsdayserver.service.UserPrayerDonateLogService;
import com.camelgames.doomsdayserver.service.ViewService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.ResourceNode;
import com.camelgames.doomsdayserver.world.TerritoryManager;
import com.camelgames.doomsdayserver.world.WorldMapManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class AllianceSkillService {
    public static AllianceSkillService instance;
    protected GameStorageManager storageManager;

    public AllianceSkillService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(AllianceSkill t) {
        this.storageManager.create(t);
    }

    public void delete(AllianceSkill t) {
        this.storageManager.delete(t);
    }

    public void update(AllianceSkill t) {
        this.storageManager.update(t);
    }

    public List<AllianceSkill> queryAllianceSkill(long allianceId) {
        List<AllianceSkill> skillList = this.storageManager.query(AllianceSkill.class, allianceId);
        return skillList;
    }

    public AllianceSkill getAllianceSkill(long allianceId, long id) {
        List<AllianceSkill> list = queryAllianceSkill(allianceId);
        for (AllianceSkill skill : list) {
            if (skill.getId() == id) {
                return skill;
            }
        }
        return null;
    }

    public AllianceSkill getAllianceSkillByGid(long allianceId, int gid) {
        List<AllianceSkill> list = queryAllianceSkill(allianceId);
        for (AllianceSkill skill : list) {
            if (skill.getGid() == gid) {
                return skill;
            }
        }
        return null;
    }

    private void checkAndCreateAllianceSkill(long allianceId) {
        if (!AllianceBuildingService.instance.isOpenHieron(allianceId)) {
            return;
        }
        List<AllianceSkill> skillList = this.storageManager.query(AllianceSkill.class, allianceId);
        Map<Integer, AllianceSkillConf> map = AllianceSkillConfManager.instance.getAllSkillConf();
        for (Integer gid : map.keySet()) {
            boolean isExist = false;
            for (AllianceSkill skill : skillList) {
                if (skill.getGid() == gid) {
                    isExist = true;
                    break;
                }
            }
            if (!isExist) {
                AllianceSkill skill = new AllianceSkill();
                skill.setAllianceId(allianceId);
                skill.setGid(gid);
                skill.setLevel(-1);
                skill.setStatus(AllianceSkillStatus.idle);
                this.create(skill);
            }
        }
        Map<Integer, AllianceSkill> checkDuplicateMap = new HashMap<Integer, AllianceSkill>();
        for (AllianceSkill skill : skillList) {
            if (!checkDuplicateMap.containsKey(skill.getGid())) {
                checkDuplicateMap.put(skill.getGid(), skill);
            } else {
                AllianceSkill oldSkill = checkDuplicateMap.get(skill.getGid());
                if (oldSkill.getLevel() > skill.getLevel() || (oldSkill.getLevel() == skill.getLevel() && oldSkill.getXp() > skill.getXp())) {
                    this.delete(skill);
                } else {
                    this.delete(oldSkill);
                    checkDuplicateMap.put(skill.getGid(), skill);
                }
            }

        }

    }

    public void initAllianceSkill(long allianceId) {
        checkAndCreateAllianceSkill(allianceId);

    }

    private void checkAllianceAllSkillStatus(long allianceId) {
        List<AllianceSkill> list = queryAllianceSkill(allianceId);
        for (AllianceSkill skill : list) {
            if (skill.checkStatusChange()) {
                this.update(skill);
                if (skill.getStatus() == AllianceSkillStatus.cd) {
                    ScheduleEventManager.instance.submit(new FinishedAllianceSkillEvent(skill));
                }
                refreshAllianceSkillStatus(allianceId, skill);

            }
        }

    }

    public void checkAllianceAllSkillStatus(AllianceSkill allianceSkill) {
        if (allianceSkill.checkStatusChange()) {
            this.update(allianceSkill);
            refreshAllianceSkillStatus(allianceSkill.getAllianceId(), allianceSkill);
            if (allianceSkill.getStatus() == AllianceSkillStatus.cd) {
                ScheduleEventManager.instance.submit(new FinishedAllianceSkillEvent(allianceSkill));
            }
        }

    }

    public List<ViewAllianceSkill> buildViewAllianceSkillData(long allianceId, long userId) {
        checkAllianceAllSkillStatus(allianceId);
        List<ViewAllianceSkill> viewlist = new ArrayList<ViewAllianceSkill>();
        List<AllianceSkill> list = queryAllianceSkill(allianceId);
        for (AllianceSkill skill : list) {
            viewlist.add(buildViewAllianceSkill(skill));
        }
        return viewlist;
    }

    public ViewAllianceSkill buildViewAllianceSkill(AllianceSkill skill) {
        ViewAllianceSkill view = new ViewAllianceSkill();
        view.id = skill.getId();
        view.gid = skill.getGid();
        view.level = skill.getLevel();
        view.status = skill.getStatus();
        view.xp = skill.getXp();
        int time = skill.getFinishTime() == 0 ? 0 : skill.getFinishTime() - Time.nowInt();
        view.timeLeft = time < 0 ? 0 : time;
        return view;
    }

    public void donate(long allianceId, long userId, int gid, int count) {
        AllianceSkill skill = this.getAllianceSkillByGid(allianceId, gid);
        int oldLevel = skill.getLevel();
        int oldXp = skill.getXp();
        
        UserPrayerDonateLog log = UserPrayerDonateLogService.instance.findByUserId(userId);
        int canDoneteCount = log == null ? GlobalConf.instance.getDayDonatePrayerCount() : Math.max(GlobalConf.instance.getDayDonatePrayerCount() - log.getDayCount(), 0);
        Assertion.isTrue(canDoneteCount > 0, RPCErrorType.ErrorDataError, "day donate limit,  alliance =%d  userId=%d", allianceId, userId);

        AllianceSkillConf conf = ConfigManager.getInstance().getAllianceSkillConfMap().get(skill.getGid());
        AllianceSkillLevelConf levelConf = conf.getLevelConf(skill.getLevel());
        AllianceSkillLevelConf nextLevelConf = conf.getLevelConf(skill.getLevel() + 1);
        
        if (nextLevelConf == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        skill.setXp(skill.getXp() + count);
        boolean levelUp = false;
        int leftCount = 0;
        while (nextLevelConf != null && skill.getXp() >= 0 && skill.getXp() >= nextLevelConf.getXp()) {
            skill.setLevel(skill.getLevel() + 1);
            if (skill.getLevel() == conf.getMaxLevel()) {
                leftCount = skill.getXp() - nextLevelConf.getXp();
                skill.setXp(0);
            } else {
                skill.setXp(skill.getXp() - nextLevelConf.getXp());
                nextLevelConf = conf.getLevelConf(skill.getLevel() + 1);
            }
            levelUp = true;
        }
        if (levelUp && skill.getStatus() == AllianceSkillStatus.cd) {
            if (levelConf != null) {
                AllianceSkillLevelConf currentLevelConf = conf.getLevelConf(skill.getLevel());
                // cd时间不一样的情况，使用高级别的cd时间
                if (currentLevelConf.getCoolDownSecond() != levelConf.getCoolDownSecond()) {
                    skill.setFinishTime(skill.getFinishTime() + (currentLevelConf.getCoolDownSecond() - levelConf.getCoolDownSecond()));
                    ScheduleEventManager.instance.submit(new FinishedAllianceSkillEvent(skill));
                }
            }
        }
        update(skill);
        UserInfo user = AccountService.instance.getUserInfo(userId);
        int score = (int) ((count - leftCount) * GlobalConf.instance.getPrayerCardDonateRewardRatio());// 个人贡献,
        // 联盟积分
        Reward payReward = new Reward(GlobalType.itemChipPack, count - leftCount);

        RewardService.getInstance().pay(user, payReward);
        RewardService.getInstance().giveReward(user, GlobalType.allianceScore.id(), score);
        AllianceService.instance.changeAlliancePoint(allianceId, score);
        AllianceService.instance.addAlliancePointLog(userId, GlobalType.alliancePoint.id(), score, "alli_skill_donate");
        AllianceDonateLogService.instance.donate(allianceId, userId, score);
        UserDonateLogService.instance.donate(userId, score);
        UserPrayerDonateLogService.instance.donate(allianceId, userId, count - leftCount);
        if (levelUp) {
            refreshAllianceSkillStatus(user.getAllianceId(), skill);
            addAllianceSkillUpgradeLog(user, oldLevel, oldXp, skill);
        }
    }

    public Map<Integer, Integer> getTechEffectMap(UserInfo user) {
        if (user.hasAlliance() && AllianceBuildingService.instance.isOpenHieron(user.getAllianceId())) {
            List<AllianceSkillLevelConf> levelConfList = getAllianceSkillLevelConfList(user.getAllianceId());
            Map<Integer, Integer> map = new HashMap<Integer, Integer>();
            int undeadConvertRateValue = GlobalConf.instance.getSoldierToUndeadBaseRate();

            for (AllianceSkillLevelConf conf : levelConfList) {
                if (conf.getEffectId() == TechEffectType.undeadConvertRate.id()) {
                    undeadConvertRateValue += conf.getEffectValue();
                } else {
                    GameUtility.addAnyValue(map, conf.getEffectId(), conf.getEffectValue());
                }
            }
            GameUtility.addAnyValue(map, TechEffectType.undeadConvertRate.id(), undeadConvertRateValue);
            return map;
        } else {
            return null;
        }
    }

    public int getTechEffectValue(UserInfo user, TechEffectType effectType) {
        if (user.hasAlliance() && AllianceBuildingService.instance.isOpenHieron(user.getAllianceId())) {
            return getActAllianceSkillEffectValue(user.getAllianceId(), effectType);
        } else {
            return 0;
        }
    }

    private AllianceSkillLevelConf getAllianceSkillLevelConf(long allianceId, TechEffectType effectType) {
        List<AllianceSkill> skills = this.queryAllianceSkill(allianceId);
        for (AllianceSkill skill : skills) {
            if (skill.getLevel() != AllianceSkill.NOT_OPEN) {
                AllianceSkillConf conf = AllianceSkillConfManager.instance.getSkillConf(skill.getGid());
                AllianceSkillLevelConf levelConf = conf.getLevelConfs().get(skill.getLevel());
                if (levelConf.getEffectId() == effectType.getId()) {
                    if (TechEffectType.undeadConvertRate == effectType) {
                        return levelConf;
                    } else if (skill.getStatus() == AllianceSkillStatus.active) {
                        return levelConf;
                    }
                }
            }
        }
        return null;
    }

    private List<AllianceSkillLevelConf> getAllianceSkillLevelConfList(long allianceId) {
        List<AllianceSkill> skills = this.queryAllianceSkill(allianceId);
        List<AllianceSkillLevelConf> list = Lists.newArrayList();
        for (AllianceSkill skill : skills) {
            if (skill.getLevel() != AllianceSkill.NOT_OPEN) {
                AllianceSkillConf conf = AllianceSkillConfManager.instance.getSkillConf(skill.getGid());
                AllianceSkillLevelConf levelConf = conf.getLevelConfs().get(skill.getLevel());
                if (levelConf.getEffectId() == TechEffectType.undeadConvertRate.id() || skill.getStatus() == AllianceSkillStatus.active) {
                    list.add(levelConf);
                }
            }
        }
        return list;
    }

    private int getActAllianceSkillEffectValue(long allianceId, TechEffectType effectType) {
        AllianceSkillLevelConf conf = getAllianceSkillLevelConf(allianceId, effectType);
        if (effectType == TechEffectType.undeadConvertRate) {
            if (conf == null) {
                return GlobalConf.instance.getSoldierToUndeadBaseRate();
            } else {
                return GlobalConf.instance.getSoldierToUndeadBaseRate() + conf.getEffectValue();
            }
        } else {
            if (conf == null) {
                return 0;
            } else {
                return conf.getEffectValue();
            }
        }

    }

    public void activateAllianceSkill(UserInfo user, int gid, int superResourceNodeGid, Long kickUserId) {
        AllianceSkill allianceSkill = getAllianceSkillByGid(user.getAllianceId(), gid);
        Assertion.notNull(allianceSkill, RPCErrorType.ErrorDataError, "activate alliance skill error, has no skill alliance =%d   gid=%d !", user.getAllianceId(), gid);
        AllianceInfo alliance = AllianceService.instance.getAllianceInfo(user.getAllianceId());
        Assertion.notNull(alliance, RPCErrorType.ErrorDataError, "activate alliance skill error, alliance is null alliance =%d  !", user.getAllianceId(), gid);
        AllianceSkillConf conf = AllianceSkillConfManager.instance.getSkillConf(gid);
        AllianceSkillLevelConf levelConf = conf.getLevelConfig(allianceSkill.getLevel());
        if (levelConf.getEffectId() == TechEffectType.resetSuperResourceNode.id() && !checkAllainceSuperResourceNodeCanReset(alliance.getId(), superResourceNodeGid)) {
            return;
        }
        int cost = levelConf.getCostPoints();
        Assertion.isTrue(cost <= alliance.getScore(), RPCErrorType.ErrorDataError, "activate alliance skill error,  alliance =%d  alliance score=%d cost =%d!", user.getAllianceId(), alliance
                .getScore(), cost);

        Assertion.isTrue(allianceSkill.getStatus() == AllianceSkillStatus.idle, RPCErrorType.ErrorDataError, "activate alliance skill error, skill status=%s alliance =%d   gid=%d !", allianceSkill
                .getStatus().name(), user.getAllianceId(), gid);
        if (levelConf.getEffectId() == TechEffectType.resetSuperResourceNode.id() || levelConf.getEffectId() == TechEffectType.hieronCannon.id()
                || levelConf.getEffectId() == TechEffectType.hieronProtect.id()) {
            // 重置超极矿直接进入cd阶段
            allianceSkill.setCoolDown(Time.nowInt());
        } else {
            allianceSkill.setActive();
        }
        this.update(allianceSkill);
        RewardService.getInstance().pay(user, GlobalType.alliancePoint.id(), cost);
        List<AllianceMember> members = AllianceService.instance.getAllianceMembers(user.getAllianceId());
        for (AllianceMember member : members) {
            AllianceSkillActivateMail mail = new AllianceSkillActivateMail();
            mail.setMailType(MailType.AlliSkillAct);
            mail.setReceiver(member.getUserId());
            mail.setUserId(member.getUserId());
            mail.setLeaderName(user.getName());
            mail.setSkillGid(gid);
            mail.setLevel(allianceSkill.getLevel());
            mail.setTargetGid(superResourceNodeGid);
            mail.setDname(ChatService.instance.getDname(kickUserId));
            MailService.instance.createNewMail(mail);
        }

        AllianceChat chatMsg = ChatService.instance.addAllianceSkillMessage(alliance.getId(), user.getId(), gid, allianceSkill.getLevel(), superResourceNodeGid, kickUserId);
        ChatService.instance.pushAllianceChatToAlliance(chatMsg);
        refreshAllianceSkillStatus(user.getAllianceId(), allianceSkill);
        // 重置超极矿技能
        if (levelConf.getEffectId() == TechEffectType.resetSuperResourceNode.id()) {
            this.resetAllainceSuperResourceNode(user.getAllianceId(), superResourceNodeGid);
            // 全民采集
        } else if (levelConf.getEffectId() == TechEffectType.hieronCannon.id()) {
            useAllianceHieronCannon(user.getId(), user.getAllianceId(), kickUserId);
        } else if (levelConf.getEffectId() == TechEffectType.hieronProtect.id()) {
            UseAllianceHieronProtectEvent.submitEvent(user.getAllianceId(), levelConf.getEffectValue());
        } else if (levelConf.getEffectId() == TechEffectType.farmSpeed.id()) {
            try {
                for (AllianceMember member : members) {
                    List<TroopInfo> troops = TroopService.instance.getTroopInfoList(member.getUserId());
                    for (TroopInfo troop : troops) {
                        if (troop.getMarchType() == MarchType.farm && troop.getStatus() == TroopStatus.stay) {
                            FarmService.instance.startFarm(troop);
                        }
                    }
                }
            } catch (Exception e) {
                LoggerService.error("alliance skill act farmSpeed skill error.", e);
            }
        }
        ScheduleEventManager.instance.submit(new FinishedAllianceSkillEvent(allianceSkill));

    }

    private void refreshAllianceSkillStatus(long allianceId, AllianceSkill allianceSkill) {
        AllianceSkillConf conf = AllianceSkillConfManager.instance.getSkillConf(allianceSkill.getGid());
        AllianceSkillLevelConf levelConf = conf.getLevelConfig(allianceSkill.getLevel());
        if (levelConf.getEffectId() == TechEffectType.undeadConvertRate.id() || levelConf.getEffectId() == TechEffectType.soulsHall.id()
                || levelConf.getEffectId() == TechEffectType.resetSuperResourceNode.id() || levelConf.getEffectId() == TechEffectType.hieronCannon.id()
                || levelConf.getEffectId() == TechEffectType.hieronProtect.id()) {
            return;
        }
        Set<Long> members = AllianceService.instance.getAllianceMemberIdList(allianceId);
        for (long member : members) {
            if (WorldUserManager.getInstance().isOnline(member)) {
                UserInfo userInfo = AccountService.instance.getUserInfo(member);
                CityService.instance.refreshUserEffects(userInfo);
            }
        }

    }

    public void leaveAlliance(UserInfo userInfo) {
        CityService.instance.refreshUserEffects(userInfo);
        List<Building> buildings = CityService.instance.getBuildings(userInfo, GlobalType.cityBarracks.id());
        for (Building building : buildings) {
            if (building.getStatus() == BuildingStatus.producing) {
                CommonResponse.getMessage(userInfo.getId()).getUpdate().add(ViewService.instance.createBuildingView(building));
            }
        }
    }

    public void onBootstrap() {
        JdbcDBTool dbTool = GameStorageManager.getInstance().getDbTool();
        List<AllianceSkill> resultList = dbTool.queryList("select * from alliance_skill where status=" + AllianceSkillStatus.active.id() + " or status=" + AllianceSkillStatus.cd.id(),
                AllianceSkill.class, new Object[] {});
        for (AllianceSkill allianceSkill : resultList) {
            if (allianceSkill.getStatus() == AllianceSkillStatus.cd || allianceSkill.getStatus() == AllianceSkillStatus.active) {
                ScheduleEventManager.instance.submit(new FinishedAllianceSkillEvent(allianceSkill));
            }
        }

    }

    public void processLogin(UserInfo user) {
        if (user.hasAlliance()) {
            AllianceMember member = AllianceService.instance.getAllianceMember(user.getAllianceId(), user.getId());
            if (member != null && member.getRank() == ConstantConfig.alliance_member_rank5) {
                this.checkAndCreateAllianceSkill(user.getAllianceId());
            }
        }

    }

    public void resetAllainceSuperResourceNode(long allianceId, int gid) {
        Set<Long> superResourceMap = TerritoryManager.instance.getAllResourceNodeInAllianceTerritory(allianceId);
        for (long nodeId : superResourceMap) {
            MapNode mapNode = MapNodeManager.getInstance().getMapNodeWrite(nodeId);
            if (mapNode != null && mapNode.isSuperResourceNode()) {
                ResourceNode superNode = (ResourceNode) mapNode;
                if (superNode.getGid() == gid) {
                    ResourceNodeInfo nodeInfo = FarmService.instance.getResourceNodeInfoByNodeId(nodeId);
                    nodeInfo.setRecoverTime(0);
                    nodeInfo.setCreateTime(Time.nowLong());
                    nodeInfo.setFarmedResource(0);
                    FarmService.instance.update(nodeInfo);
                    superNode.recover(superNode.getGid(), superNode.getLevel());

                    superNode.update();

                }
            }
        }
    }

    public boolean checkAllainceSuperResourceNodeCanReset(long allianceId, int gid) {
        if (gid <= 0) {
            return false;
        }
        Set<Long> superResourceMap = TerritoryManager.instance.getAllResourceNodeInAllianceTerritory(allianceId);
        for (long nodeId : superResourceMap) {
            MapNode mapNode = MapNodeManager.getInstance().getMapNodeRead(nodeId);
            if (mapNode != null && mapNode.isSuperResourceNode()) {
                ResourceNode superNode = (ResourceNode) mapNode;
                if (superNode.getGid() == gid) {
                    return true;
                }
            }
        }
        return false;
    }

    public void getDayMaxdonateCount(long allianceId, long userId, int gid, int count) {
        AllianceSkill skill = this.getAllianceSkillByGid(allianceId, gid);

        AllianceSkillConf conf = ConfigManager.getInstance().getAllianceSkillConfMap().get(skill.getGid());
        AllianceSkillLevelConf levelConf = conf.getLevelConf(skill.getLevel());
        AllianceSkillLevelConf nextLevelConf = conf.getLevelConf(skill.getLevel() + 1);

        if (nextLevelConf == null) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        skill.setXp(skill.getXp() + count);
        boolean levelUp = false;
        while (nextLevelConf != null && skill.getXp() >= 0 && skill.getXp() >= nextLevelConf.getXp()) {
            skill.setLevel(skill.getLevel() + 1);
            if (skill.getLevel() == conf.getMaxLevel()) {
                count = skill.getXp() - nextLevelConf.getXp();
                skill.setXp(0);
            } else {
                skill.setXp(skill.getXp() - nextLevelConf.getXp());
                nextLevelConf = conf.getLevelConf(skill.getLevel() + 1);
            }
            levelUp = true;
        }
        if (levelUp && skill.getStatus() == AllianceSkillStatus.cd) {
            if (levelConf != null) {
                AllianceSkillLevelConf currentLevelConf = conf.getLevelConf(skill.getLevel());
                // cd时间不一样的情况，使用高级别的cd时间
                if (currentLevelConf.getCoolDownSecond() != levelConf.getCoolDownSecond()) {
                    skill.setFinishTime(skill.getFinishTime() + (currentLevelConf.getCoolDownSecond() - levelConf.getCoolDownSecond()));
                    ScheduleEventManager.instance.submit(new FinishedAllianceSkillEvent(skill));
                }
            }
        }
        update(skill);

        UserInfo user = AccountService.instance.getUserInfo(userId);
        int score = (int) (count * GlobalConf.instance.getPrayerCardDonateRewardRatio());// 个人贡献,
        // 联盟积分
        Reward payReward = new Reward(GlobalType.itemChipPack, count);

        RewardService.getInstance().pay(user, payReward);
        RewardService.getInstance().giveReward(user, GlobalType.allianceScore.id(), score);
        AllianceService.instance.changeAlliancePoint(allianceId, score);
        AllianceService.instance.addAlliancePointLog(userId, GlobalType.alliancePoint.id(), score, "alli_skill_donate");
        AllianceDonateLogService.instance.donate(allianceId, userId, score);
        UserDonateLogService.instance.donate(userId, score);
        UserPrayerDonateLogService.instance.donate(allianceId, userId, count);
        if (levelUp) {
            refreshAllianceSkillStatus(user.getAllianceId(), skill);

        }
    }

    public void useAllianceHieronCannon(long defUserId, long defAllianceId, Long kickUserId) {
        Assertion.isTrue(AllianceService.instance.isAllianceLeader(defUserId), RPCErrorType.ErrorAllianceSkillLimit1, "user %d is not alliance leader", defUserId);
        Assertion.notNull(kickUserId, RPCErrorType.ErrorDataError, "kick user is null");

        AllianceBuildingInfo alliCity = AllianceBuildingService.instance.getAllianceBuilding(defAllianceId, GlobalType.mapAllianceCity);
        AllianceBuildingInfo alliHieron = AllianceBuildingService.instance.getAllianceBuilding(defAllianceId, GlobalType.mapAllianceHieron);
        Assertion.isTrue(alliCity != null && !alliCity.isDemolished() && alliHieron != null && !alliHieron.isDemolished(), RPCErrorType.ErrorAllianceSkillLimit2, "alliance city %d not exists",
                defAllianceId);

        UserInfo kickUser = AccountService.instance.getUserInfo(kickUserId);
        Assertion.isTrue(kickUser.getAllianceId() != defAllianceId, RPCErrorType.ErrorDataError, "alliance %d kick user %d is the same alliance", defAllianceId, kickUserId);
        long oldPos = kickUser.getCityNodeId();
        MapNode oldNode = MapNodeManager.getInstance().getMapNodeRead(oldPos);
        Assertion.isFalse(oldNode.isInBattle(), RPCErrorType.ErrorAllianceSkillLimit4, "kick user %d is in battle", kickUserId);

        Assertion.isTrue(TerritoryManager.instance.isMapNodeInTerritory(oldPos, defAllianceId), RPCErrorType.ErrorAllianceSkillLimit3, "user %d not in alliance %d territory", kickUserId,
                defAllianceId);

        Assertion.isFalse(WorldUserManager.getInstance().hasBattleTroop(kickUserId), RPCErrorType.ErrorAllianceSkillLimit4, "user %d has battle troop, cannot be kicked", kickUserId);

        TroopService.instance.safeRemoveTroops(kickUser.getId());
        WorldMapManager.instance.moveTo(kickUser, CityMoveType.HieronCannon, null);
        addHieronCannonLog(defUserId, defAllianceId, kickUser.getId(), oldPos, kickUser.getCityNodeId());

        Mails.sendCityMoveMail(kickUser, oldPos, kickUser.getCityNodeId(), defAllianceId);
    }

    private void addHieronCannonLog(long userId, long allianceId, long kickUserId, long oldPos, long newPos) {
        try {
            RewardLog log = new RewardLog(0, 0, 0, String.valueOf(allianceId), String.valueOf(kickUserId), String.valueOf(oldPos), String.valueOf(newPos));
            log.setLogName("alli_cannon");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add alli_cannon log error");
        }
    }

    public void addAllianceSkillUpgradeLog(UserInfo user, int oldLevel, int oldXp, AllianceSkill skill) {
        try {
            RewardLog log = new RewardLog(skill.getGid(), oldLevel, oldXp, String.valueOf(skill.getLevel()), String.valueOf(skill.getXp()), String.valueOf(user.getAllianceId()));
            log.setLogName("alli_skill_up");
            RequestContext.addRewardLog(user.getId(), log);
        } catch (Exception e) {
            LoggerService.error("add alliance_skill upgrade log error");
        }
    }

}
