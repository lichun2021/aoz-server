package com.camelgames.doomsdayserver.service;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserDonateInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserUndeadSoldier;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.WarriorConf;
import com.camelgames.doomsdayserver.configs.WarriorConfManager;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuildingService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.alliance.AllianceSkillService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Maps;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class UserUndeadSoldierService {

    public static UserUndeadSoldierService instance;
    private GameStorageManager storageManager;

    public UserUndeadSoldierService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createUserUndead(long uid, int gid, int count) {
        UserUndeadSoldier undeads = new UserUndeadSoldier();
        undeads.setUserId(uid);
        undeads.setGid(gid);
        undeads.setCount(count);
        storageManager.create(undeads);
    }

    public void update(UserUndeadSoldier undead) {
        storageManager.update(undead);
        CommonResponse.get(undead.getUserId()).getMessage().getUpdate().army = ViewService.instance.createArmyViewById(undead.getUserId());
    }

    public void delete(UserUndeadSoldier undead) {
        storageManager.delete(undead);
    }

    public void create(UserUndeadSoldier undead) {
        storageManager.create(undead);
    }

    public List<UserUndeadSoldier> queryUserUndead(long uid) {
        List<UserUndeadSoldier> undeads = storageManager.query(UserUndeadSoldier.class, uid);
        return checkUserUndead(undeads);
    }

    private List<UserUndeadSoldier> checkUserUndead(List<UserUndeadSoldier> undeads) {
        List<UserUndeadSoldier> newundeads = new ArrayList<UserUndeadSoldier>();
        for (UserUndeadSoldier us : undeads) {
            boolean isExist = false;
            for (UserUndeadSoldier newUs : newundeads) {
                if (us.getGid() == newUs.getGid()) {
                    newUs.setCount(newUs.getCount() + us.getCount());
                    this.delete(us);
                    isExist = true;
                    break;
                }
            }
            if (!isExist) {
                newundeads.add(us);
            }

        }
        return newundeads;
    }

    // public UserUndeadSoldier getUserUndead(long uid) {
    // MapNodeManager.getInstance().lockUser(uid);
    // UserUndeadSoldier undead =
    // storageManager.getCross(UserUndeadSoldier.class, uid);
    // if (undead == null) {
    // createUserUndead(uid);
    // }
    // return undead;
    // }

    public Map<Integer, Integer> getUserUndeadSoldierMap(long userId) {
        Map<Integer, Integer> undeadMap = new HashMap<Integer, Integer>();
        List<UserUndeadSoldier> undeads = queryUserUndead(userId);
        for (UserUndeadSoldier undead : undeads) {
            undeadMap.put(undead.getGid(), undead.getCount());
        }
        return undeadMap;
    }

    /**
     * 检查可用士兵 gid & count
     *
     * @param user
     * @param map  , Map{gid,count}
     * @return true 合法
     */
    public boolean checkUndeadGidAndCount(UserInfo user, Map<Integer, Integer> map) {
        boolean retBool = false;
        Map<Integer, Integer> oldUndeadMap = getUserUndeadSoldierMap(user.getId());
        for (Entry<Integer, Integer> ent : map.entrySet()) {
            retBool = oldUndeadMap.containsKey(ent.getKey()) && oldUndeadMap.get(ent.getKey()) >= ent.getValue();
            if (!retBool) {
                return false;
            }
        }
        return retBool;
    }

    private void addUndeads(UserInfo user, Map<Integer, Integer> map, String logName) {
        if (map == null) {
            return;
        }
        List<UserUndeadSoldier> undeads = this.queryUserUndead(user.getId());
        for (Entry<Integer, Integer> entry : map.entrySet()) {
            boolean isExist = false;
            for (UserUndeadSoldier undead : undeads) {
                if (undead.getGid() == entry.getKey()) {
                    undead.setCount(undead.getCount() + entry.getValue());
                    this.update(undead);
                    isExist = true;
                }
            }
            if (!isExist) {
                UserUndeadSoldier newUndead = new UserUndeadSoldier();
                newUndead.setUserId(user.getId());
                newUndead.setGid(entry.getKey());
                newUndead.setCount(entry.getValue());
                this.create(newUndead);
            }
        }

        LoggerService.logSoldiers(logName, user.getId(), map, "add_undead", JsonUtils.toString(getUserUndeadSoldierMap(user.getId())));
        CommonResponse.get(user.getId()).getMessage().getUpdate().army = ViewService.instance.createArmyViewById(user.getId());
    }

    private void removeUndeads(UserInfo user, Map<Integer, Integer> map) {
        List<UserUndeadSoldier> undeads = this.queryUserUndead(user.getId());
        for (Entry<Integer, Integer> entry : map.entrySet()) {
            boolean isExist = false;
            for (UserUndeadSoldier undead : undeads) {
                if (undead.getGid() == entry.getKey()) {
                    undead.setCount(undead.getCount() - entry.getValue());
                    if (undead.getCount() <= 0) {
                        this.delete(undead);
                    } else {
                        this.update(undead);

                    }
                    isExist = true;
                }
            }
            Assertion.isTrue(isExist, RPCErrorType.ErrorDataError, "user %d remove undead %d not exists", user.getId(), entry.getKey());
        }
        CommonResponse.get(user.getId()).getMessage().getUpdate().army = ViewService.instance.createArmyViewById(user.getId());
    }

    public List<Integer> getUndeadViewById(long userid) {
        Map<Integer, Integer> soldiers = this.getUserUndeadSoldierMap(userid);
        return GameUtility.convertMapToIntList(soldiers);

    }

    public void recallUndeads(UserInfo user, Map<Integer, Integer> soldiers) {
        Map<Integer, Integer> undeads = this.getUserUndeadSoldierMap(user.getId());
        double score = 0;
        for (Entry<Integer, Integer> entry : soldiers.entrySet()) {
            Assertion.isTrue(undeads.containsKey(entry.getKey()) && undeads.get(entry.getKey()) >= entry.getValue(), RPCErrorType.ErrorDataError, "server cal dead soldiers : user " + user.getId() + " undead soldier id "
                    + entry.getKey() + " recall count=" + entry.getValue() + " current count= " + (undeads.containsKey(entry.getKey()) ? undeads.get(entry.getKey()) : 0) + "  invalid");
            WarriorConf conf = WarriorConfManager.getInstance().getWarriorConf(entry.getKey());
            score = score + ((conf.getLevel() + 1) * GlobalConf.instance.getAlliHealCostRatio() * entry.getValue() * conf.getPopulation());
        }
        double tenTimesScore = score * 10 + 0.5;
        int tenTimesScoreInt = (int) Math.ceil(tenTimesScore);
        int dscore = tenTimesScoreInt / 10;
        UserDonateInfo donateInfo = AllianceService.instance.getUserDonate(user.getId());
        if (donateInfo.getScore() < dscore) {
            LoggerService.debug("server cal dead soldiers, error :score is :{} ,server user score:{}, server need score:{}", score, donateInfo.getScore(), dscore);
            throw RPCExceptions.error(RPCErrorType.ErrorNoMoreSource);
        }

        RewardService.getInstance().pay(user, GlobalType.allianceScore.id(), dscore);
        removeUndeads(user, soldiers);

        Map<Integer, Integer> addSoldiersMap = Maps.newHashMap(soldiers);
        Map<Integer, Integer> addPuppletMap = GameUtility.getAndClearSoldiersByType(addSoldiersMap, GlobalType.warriorPupplet);
        if (addSoldiersMap.size() > 0) {
            ArmyService.instance.addSoldiers(user, addSoldiersMap, "recallUndead");
        }
        if (addPuppletMap.size() > 0) {
            int oldPuppletNum = ArmyService.instance.getPuppetNum(user);
            ArmyService.instance.harvestPuppets(user, addPuppletMap);
            LoggerService.logSoldiers("recallUndead", user.getId(), addPuppletMap);
            int newPuppletNum = ArmyService.instance.getPuppetNum(user);
            int addPuppletNum = addPuppletMap.get(GlobalType.warriorPupplet.id());
            addWasterAlliScoreLog(user.getId(), oldPuppletNum, newPuppletNum, addPuppletNum);
        }
        Mails.sendUserRecallUndeadMail(user, soldiers);
    }

    public Map<Integer, Integer> deadSoldiersConvertToUndeads(long userId, Map<Integer, Integer> deadSoldiers, String logName) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (!user.hasAlliance() || !AllianceBuildingService.instance.isOpenHieron(user.getAllianceId())) {
            return Maps.newHashMap();
        }
        try {
            int isValue = AllianceSkillService.instance.getTechEffectValue(user, TechEffectType.soulsHall);
            if (isValue <= 0) {
                // 未开启英灵殿
                return Maps.newHashMap();
            }
            float efValue = AllianceSkillService.instance.getTechEffectValue(user, TechEffectType.undeadConvertRate) / ConstantConfig.base_percent_value;
            Map<Integer, Integer> undeadMap = new HashMap<Integer, Integer>();
            if (efValue > 0) {
                for (Entry<Integer, Integer> entry : deadSoldiers.entrySet()) {
                    if (entry.getKey() == GlobalType.warriorPupplet.id())
                        continue;
                    int conCount = (int) (entry.getValue() * efValue);
                    if (conCount > 0) {
                        undeadMap.put(entry.getKey(), conCount);
                        LoggerService.debug("deadSoldiersConvertToUndeads user={} soldier={} conut={} rate={} undead={}", userId, entry.getKey(), entry.getValue(), efValue, conCount);
                    }
                }
            }
            if (undeadMap.size() > 0) {
                this.addUndeads(user, undeadMap, logName);
                Mails.sendSoldierToUndeadMail(user, undeadMap);
            }
            return undeadMap;
        } catch (Exception e) {
            LoggerService.error("deadSoldiersConvertToUndeads error, user=" + userId + " deadSoldiers=" + JsonUtils.toString(deadSoldiers), e);
        }
        return Maps.newHashMap();
    }

    public void addWasterAlliScoreLog(long userId, int oldPuppletNum, int newPuppletNum, int addPuppletNum) {
        try {
            RewardLog log = new RewardLog(oldPuppletNum, newPuppletNum, addPuppletNum);
            log.setLogName("recall_undead_pupplet");
            RequestContext.addRewardLog(userId, log);
        } catch (Exception e) {
            LoggerService.error("add recall undead waste alli score log error");
        }
    }

}
