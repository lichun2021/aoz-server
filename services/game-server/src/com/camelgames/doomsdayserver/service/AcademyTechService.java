package com.camelgames.doomsdayserver.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.AchieveCate;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AcademyTech;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.AcademyTechConf.AcademyTechLevelConf;
import com.camelgames.doomsdayserver.configs.AcademyTechConfManager;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.rpc.RPCErrorType;

public class AcademyTechService {
    public static AcademyTechService instance;
    private GameStorageManager storageManager;

    public AcademyTechService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void update(AcademyTech tech) {
        storageManager.update(tech);
        CommonResponse.getMessage(tech.getUserId()).getUpdate().academyTech = getAcademyTechData(tech);
    }

    public void create(AcademyTech tech) {
        storageManager.create(tech);
        CommonResponse.getMessage(tech.getUserId()).getCreate().academyTech = getAcademyTechData(tech);
    }

    public AcademyTech createAcademyTech(long uid) {
        AcademyTech tech = new AcademyTech();
        tech.setUserId(uid);
        create(tech);
        return tech;
    }

    public AcademyTech getAcademyTech(long uid) {
        AcademyTech tech = storageManager.getCross(AcademyTech.class, uid);
        if (tech == null) {
            tech = this.createAcademyTech(uid);
        }
        return tech;
    }

    public void finishResearch(UserInfo user, int gid, int level) {
        AcademyTech tech = getAcademyTech(user.getId());
        Assertion.isTrue(tech.getLevel(gid) == level - 1, RPCErrorType.ErrorDataError, "tech %d current level %d, upgrade level %d", gid, tech.getLevel(gid), level);
        tech.setLevel(gid, level);
        update(tech);
        UserStatisticService.instance.refreshAcademyTech(user);
        UserTaskService.instance.recordAcademyTech(user.getId(), gid, level);
        CityService.instance.refreshUserEffects(user);
        
        UserAchieveService.instance.recordAch(user.getId(), AchieveCate.ResearchAcademy, null, null, null);
        
//        UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.UpgradeTech, gid);
//        UserTaskService.instance.recordAcademyTechResearch(user.getId(), 1);
    }

    public int getUserAcademyTechPower(UserInfo user) {
        int result = 0;
        AcademyTech tech = getAcademyTech(user.getId());
        for (Entry<Integer, Integer> entry : tech.getTechs().entrySet()) {
            result += AcademyTechConfManager.getInstance().getAcademyTechPower(entry.getKey(), entry.getValue());
        }
        return result;
    }

    public int getTechEffectValue(UserInfo user, TechEffectType type) {
        int value = 0;
        AcademyTech tech = getAcademyTech(user.getId());
        for (Entry<Integer, Integer> entry : tech.getTechs().entrySet()) {
            AcademyTechLevelConf levelConf = AcademyTechConfManager.getInstance().getAcademyTechLevelConf(entry.getKey(), entry.getValue());
            if (levelConf != null) {
                if (levelConf.hasEffect() && levelConf.getEffect().type == type.id()) {
                    value += levelConf.getEffect().count;
                }
            } else {
                LoggerService.error("getTechEffectValue error!user={}, tech={}, level={}", user.getId(), entry.getKey(), entry.getValue());
            }
        }
        return value;
    }

    public Map<Integer, Integer> getTechEffectMap(UserInfo user) {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        AcademyTech tech = getAcademyTech(user.getId());
        for (Entry<Integer, Integer> entry : tech.getTechs().entrySet()) {
            AcademyTechLevelConf levelConf = AcademyTechConfManager.getInstance().getAcademyTechLevelConf(entry.getKey(), entry.getValue());
            if (levelConf != null) {
                if (levelConf.hasEffect()) {
                    GameUtility.addAnyValue(map, levelConf.getEffect().type, levelConf.getEffect().count);
                }
            } else {
                LoggerService.error("getTechEffectValue error!user={}, tech={}, level={}", user.getId(), entry.getKey(), entry.getValue());
            }
        }
        return map;
    }

    public List<Integer> getTech(long userId) {
        AcademyTech tech = getAcademyTech(userId);
        return getAcademyTechData(tech);
    }

    public List<Integer> getAcademyTechData(AcademyTech tech) {
        return GameUtility.convertMapToIntList(tech.getTechs());
    }
    
    public int getAcademyTotalLevel(long userId) {
        int total = 0;
        AcademyTech tech = AcademyTechService.instance.getAcademyTech(userId);
        for (int lvl : tech.getTechs().values()) {
            total = total + lvl + 1;
        }
        return total;
    }
}