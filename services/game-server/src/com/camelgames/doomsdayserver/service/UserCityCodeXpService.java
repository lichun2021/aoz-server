package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.DeviceXpType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserCityCode;
import com.camelgames.doomsdayserver.bean.UserCityCodePool;
import com.camelgames.doomsdayserver.bean.UserCityCodeXp;
import com.camelgames.doomsdayserver.bean.UserCityCodeXpTroop;
import com.camelgames.doomsdayserver.configs.GlobalConf;

import java.util.List;

public class UserCityCodeXpService {
    public static UserCityCodeXpService instance = new UserCityCodeXpService();

    public GameStorageManager getStorageManager() {
        return UserDeviceXpService.instance.getStorageManager();
    }

    public void create(UserCityCodeXp xp) {
        this.getStorageManager().create(xp);
    }

    public void update(UserCityCodeXp xp) {
        this.getStorageManager().update(xp);
    }

    public List<UserCityCodeXp> findCityCodeXps(long userId) {
        return this.getStorageManager().query(UserCityCodeXp.class, userId);
    }

    public UserCityCodeXp findCityCodeXp(long userId, String cityCode) {
        List<UserCityCodeXp> list = this.findCityCodeXps(userId);
        for (UserCityCodeXp temp : list) {
            if (temp.getCityCode().equals(cityCode)) {
                return temp;
            }
        }
        return null;
    }

    public void createCityCodeXpTroop(UserCityCodeXpTroop troop) {
        this.getStorageManager().create(troop);
    }

    public void deleteCityCodeXpTroop(UserCityCodeXpTroop troop) {
        this.getStorageManager().delete(troop);
    }

    public UserCityCodeXpTroop findCityCodeXpTroop(long userId, long troopId) {
        List<UserCityCodeXpTroop> troops = this.getStorageManager().query(UserCityCodeXpTroop.class, userId);
        for (UserCityCodeXpTroop t : troops) {
            if (t.getTroopId() == troopId)
                return t;
        }
        return null;
    }

    public void logTroop(long userId, DeviceXpType type, long troopId) {
        UserCityCode cityCode = UserCityCodeService.instance.findUserCity(userId);
        if (cityCode == null) {
            return;
        }
        UserCityCodeXpTroop troop = new UserCityCodeXpTroop();
        troop.setUserId(userId);
        troop.setCityCode(cityCode.getCurrentCityCode());
        troop.setTroopId(troopId);
        troop.setXp(DeviceXpType.getDeviceXp(type));
        this.createCityCodeXpTroop(troop);
    }

    public void logCityCodeXp(long userId, DeviceXpType type, Long troopId, int count) {
        int xp = DeviceXpType.getDeviceXp(type) * count;
        UserCityCode userCityCode = UserCityCodeService.instance.findUserCity(userId);
        if (userCityCode == null) {
            return;
        }
        String cityCode = "";
        if (type == DeviceXpType.Donate) {
            cityCode = userCityCode.getCurrentCityCode();
        } else if (type == DeviceXpType.RallyRuins || type == DeviceXpType.RemKill) {
            if (troopId == null)
                return;
            UserCityCodeXpTroop troop = this.findCityCodeXpTroop(userId, troopId);
            if (troop == null)
                return;
            cityCode = troop.getCityCode();
            this.deleteCityCodeXpTroop(troop);
        } else {
            return;
        }
        UserCityCodeXp devxp = this.findCityCodeXp(userId, cityCode);
        if (devxp == null) {
            devxp = new UserCityCodeXp();
            devxp.setUserId(userId);
            devxp.setCityCode(cityCode);
            devxp.addXp(xp);
            this.create(devxp);
        } else {
            devxp.addXp(xp);
            this.update(devxp);
        }
        checkCityCodePool(devxp);
    }

    private void checkCityCodePool(UserCityCodeXp devxp) {
        if (ValveManager.instance.getTrustCityTime() == 0 || devxp.getXp() < GlobalConf.instance.getMinTrustDeviceXp() || UserCityCodeService.instance.isInTrustCityCodePool(devxp.getUserId(), devxp
                .getCityCode())) {
            return;
        }
        UserCityCodePool pool = new UserCityCodePool();
        pool.setUserId(devxp.getUserId());
        pool.setTrustCityCode(devxp.getCityCode());
        pool.setTrustType(1);
        UserCityCodeService.instance.create(pool);
    }
}
