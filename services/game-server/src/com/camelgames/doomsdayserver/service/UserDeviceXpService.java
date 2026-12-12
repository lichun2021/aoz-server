package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameEnums.DeviceXpType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserDevicePool;
import com.camelgames.doomsdayserver.bean.UserDeviceXp;
import com.camelgames.doomsdayserver.bean.UserDeviceXpTroop;
import com.camelgames.doomsdayserver.configs.GlobalConf;

import java.util.List;

public class UserDeviceXpService {
    public static UserDeviceXpService instance;

    protected GameStorageManager storageManager;

    public UserDeviceXpService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserDeviceXp xp) {
        this.storageManager.create(xp);
    }

    public void update(UserDeviceXp xp) {
        this.storageManager.update(xp);
    }

    public List<UserDeviceXp> findDeviceXps(long userId) {
        return this.storageManager.query(UserDeviceXp.class, userId);
    }

    public UserDeviceXp findDeviceXp(long userId, String deviceId) {
        List<UserDeviceXp> list = this.findDeviceXps(userId);
        for (UserDeviceXp temp : list) {
            if (temp.getDeviceId().equals(deviceId)) {
                return temp;
            }
        }
        return null;
    }

    public void createDeviceXpTroop(UserDeviceXpTroop troop) {
        this.storageManager.create(troop);
    }

    public void deleteDeviceXpTroop(UserDeviceXpTroop troop) {
        this.storageManager.delete(troop);
    }

    public UserDeviceXpTroop findDeviceXpTroop(long userId, long troopId) {
        List<UserDeviceXpTroop> troops = this.storageManager.query(UserDeviceXpTroop.class, userId);
        for (UserDeviceXpTroop t : troops) {
            if (t.getTroopId() == troopId)
                return t;
        }
        return null;
    }

    public void logTroop(long userId, DeviceXpType type, long troopId) {
        UserDeviceXpTroop troop = new UserDeviceXpTroop();
        troop.setUserId(userId);
        troop.setDeviceId(AccountExtService.instance.getCurrentDeviceId(userId));
        troop.setTroopId(troopId);
        troop.setXp(DeviceXpType.getDeviceXp(type));
        this.createDeviceXpTroop(troop);
    }

    public void logDeviceXp(long userId, DeviceXpType type, Long troopId, int count) {
        int xp = DeviceXpType.getDeviceXp(type) * count;
        String deviceId = "";
        if (type == DeviceXpType.Donate) {
            deviceId = AccountExtService.instance.getCurrentDeviceId(userId);
        } else if (type == DeviceXpType.RallyRuins || type == DeviceXpType.RemKill) {
            if (troopId == null)
                return;
            UserDeviceXpTroop troop = this.findDeviceXpTroop(userId, troopId);
            if (troop == null)
                return;
            deviceId = troop.getDeviceId();
            this.deleteDeviceXpTroop(troop);
        } else {
            return;
        }
        UserDeviceXp devxp = this.findDeviceXp(userId, deviceId);
        if (devxp == null) {
            devxp = new UserDeviceXp();
            devxp.setUserId(userId);
            devxp.setDeviceId(deviceId);
            devxp.addXp(xp);
            this.create(devxp);
        } else {
            devxp.addXp(xp);
            this.update(devxp);
        }
        checkDevicePool(devxp);
    }

    private void checkDevicePool(UserDeviceXp devxp) {
        if (ValveManager.instance.getTrustDeviceTime() == 0 || devxp.getXp() < GlobalConf.instance.getMinTrustDeviceXp() || UserDeviceService.instance.isInTrustDevicePool(devxp.getUserId(), devxp
                .getDeviceId())) {
            return;
        }
        UserDevicePool pool = new UserDevicePool();
        pool.setUserId(devxp.getUserId());
        pool.setTrustDevice(devxp.getDeviceId());
        pool.setTrustType(1);
        UserDeviceService.instance.create(pool);
    }
}
