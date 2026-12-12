package com.camelgames.doomsdayserver.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.StageTaskType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.DefenceTowerTech;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.DefenceTowerConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;

public class DefenceTowerService {
    public static DefenceTowerService instance;
    private GameStorageManager storageManager;

    public DefenceTowerService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void update(DefenceTowerTech tech) {
        storageManager.update(tech);
        UserStatisticService.instance.refreshBuilding(AccountService.instance.getUserInfo(tech.getUserId()));
        CommonResponse.getMessage(tech.getUserId()).getUpdate().defenceTowerTech = getDefenceTowerTechData(tech);
    }

    public void create(DefenceTowerTech tech) {
        storageManager.create(tech);
        CommonResponse.getMessage(tech.getUserId()).getCreate().defenceTowerTech = getDefenceTowerTechData(tech);
    }

    public DefenceTowerTech createDefenceTowerTech(long uid) {
        DefenceTowerTech tech = new DefenceTowerTech();
        tech.setUserId(uid);
        create(tech);
        return tech;
    }

    public DefenceTowerTech getDefenceTowerTech(long uid) {
        DefenceTowerTech tech = storageManager.getCross(DefenceTowerTech.class, uid);
        if (tech == null) {
            tech = this.createDefenceTowerTech(uid);
        }
        return tech;
    }

    public void finishResearch(UserInfo user, int gid, int level) {
        DefenceTowerTech tech = getDefenceTowerTech(user.getId());
        Assertion.isTrue(tech.getLevel(gid) == level - 1, RPCErrorType.ErrorDataError, "defence tower tech %d current level %d, upgrade level %d", gid,
                tech.getLevel(gid), level);
        tech.setLevel(gid, level);
        update(tech);
        if(gid == GlobalType.DefenceTower1.getId()){
            UserStageTaskService.instance.recordStageTask(user.getId(), StageTaskType.BuildGSJQTower, 1);
        }
        UserTaskService.instance.recordDefenceTowerTech(user.getId(),gid,level);
        OfflineMsgService.instance.recordMessage(user.getId(), NoticeType.DefenseTower, null);

        UserStatisticService.instance.refreshBuilding(user);
        CityService.instance.refreshUserEffects(user);
    }

    public List<Integer> getTech(long userId) {
        DefenceTowerTech tech = getDefenceTowerTech(userId);
        return getDefenceTowerTechData(tech);
    }

    public List<Integer> getTechEffect(long userId) {
        List<Integer> r = new ArrayList<Integer>();
        DefenceTowerTech tech = getDefenceTowerTech(userId);
        Map<Integer, DefenceTowerConf> confMap = ConfigManager.getInstance().getDefenceTowerConfMap();
        for (Entry<Integer, Integer> entry : tech.getTechs().entrySet()) {
            int gid = entry.getKey();
            int level = entry.getValue();
            DefenceTowerConf conf = confMap.get(gid);
            r.addAll(conf.getEffectData(level));
        }
        return r;
    }

    public List<Integer> getDefenceTowerTechData(DefenceTowerTech tech) {
        return GameUtility.convertMapToIntList(tech.getTechs());
    }

    public boolean checkBuildingPreCondition(UserInfo user, DefenceTowerConf conf, int level, boolean needException) {
        List<Reward> preMap = conf.getLevelConf(level).getPreBuilding();
        if (preMap != null) {
            for (Reward condition : preMap) {
                if (!CityService.instance.checkBuildingByGidAndLv(user, condition.getId(), condition.getLevel())) {
                    if (needException) {
                        throw RPCExceptions.error(RPCErrorType.ErrorDataError, " check defence tower pre building error! gid=[" + conf.getGid() + "] level=["
                                + level + "] need condition.id=[" + condition.getId() + "] condition.level=[" + condition.getLevel() + "]");
                    } else {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    public int getTowerPower(long userId) {
        int r = 0;
        DefenceTowerTech tech = getDefenceTowerTech(userId);
        for (Entry<Integer, Integer> entry: tech.getTechs().entrySet()) {
            int gid = entry.getKey();
            int level = entry.getValue();
            if (level != DefenceTowerTech.NOTOPEN) {
                r += ConfigManager.getInstance().getDefenceTowerConfMap().get(gid).getLevelConf(level).getPower();
            }
        }
        return r;
    }

}