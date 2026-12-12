package com.camelgames.doomsdayserver.service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.VehicleTech;
import com.camelgames.doomsdayserver.configs.TechEffectType;
import com.camelgames.doomsdayserver.configs.VehicleTechConf.VehicleTechLevelConf;
import com.camelgames.doomsdayserver.configs.VehicleTechConfManager;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.rpc.RPCErrorType;

public class VehicleTechService {
    public static VehicleTechService instance;
    private GameStorageManager storageManager;

    public VehicleTechService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void update(VehicleTech tech) {
        storageManager.update(tech);
        CommonResponse.getMessage(tech.getUserId()).getUpdate().vehicleTech = getVehicleTechData(tech);
    }

    public void create(VehicleTech tech) {
        storageManager.create(tech);
        CommonResponse.getMessage(tech.getUserId()).getCreate().vehicleTech = getVehicleTechData(tech);
    }

    public VehicleTech createVehicleTech(long uid) {
        VehicleTech tech = new VehicleTech();
        tech.setUserId(uid);
        create(tech);
        return tech;
    }

    public VehicleTech getVehicleTech(long uid) {
        VehicleTech tech = storageManager.getCross(VehicleTech.class, uid);
        if (tech == null) {
            tech = this.createVehicleTech(uid);
        }
        return tech;
    }

    public void finishResearch(UserInfo user, int gid, int level) {
        VehicleTech tech = getVehicleTech(user.getId());
        Assertion.isTrue(tech.getLevel(gid) == level - 1, RPCErrorType.ErrorDataError, "vehicle tech %d current level %d, upgrade level %d", gid,
                tech.getLevel(gid), level);
        tech.setLevel(gid, level);
        update(tech);
        UserStatisticService.instance.refreshAcademyTech(user);
        UserTaskService.instance.recordAcademyTech(user.getId(), gid, level);
        CityService.instance.refreshUserEffects(user);
    }

    public int getUserVehicleTechPower(UserInfo user) {
        int result = 0;
        VehicleTech tech = getVehicleTech(user.getId());
        for (Entry<Integer, Integer> entry : tech.getTechs().entrySet()) {
            result += VehicleTechConfManager.getInstance().getTechPower(entry.getKey(), entry.getValue());
        }
        return result;
    }

    public Map<Integer, Integer> getTechEffectMap(UserInfo user) {
        Map<Integer, Integer> map = new HashMap<Integer, Integer>();
        VehicleTech tech = getVehicleTech(user.getId());
        for (Entry<Integer, Integer> entry : tech.getTechs().entrySet()) {
            VehicleTechLevelConf levelConf = VehicleTechConfManager.getInstance().getTechLevelConf(entry.getKey(), entry.getValue());
            if (levelConf != null) {
                GameUtility.addAnyValue(map, levelConf.getEffect().type, levelConf.getEffect().count);
            } else {
                LoggerService.error("can not find vehicle tech level conf!user={} tech={} level={}", user.getId(), entry.getKey(), entry.getValue());
            }
        }
        return map;
    }

    public int getTechEffectValue(UserInfo user, TechEffectType type) {
        int value = 0;
        VehicleTech tech = getVehicleTech(user.getId());
        for (Entry<Integer, Integer> entry : tech.getTechs().entrySet()) {
            VehicleTechLevelConf levelConf = VehicleTechConfManager.getInstance().getTechLevelConf(entry.getKey(), entry.getValue());
            if (levelConf != null && levelConf.getEffect().type == type.id()) {
                value += levelConf.getEffect().count;
            }
        }
        return value;
    }

    public List<Integer> getTech(long userId) {
        VehicleTech tech = getVehicleTech(userId);
        return getVehicleTechData(tech);
    }

    public List<Integer> getVehicleTechData(VehicleTech tech) {
        return GameUtility.convertMapToIntList(tech.getTechs());
    }
}