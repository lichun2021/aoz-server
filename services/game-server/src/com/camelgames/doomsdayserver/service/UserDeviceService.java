package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserDevice;
import com.camelgames.doomsdayserver.bean.UserDevicePool;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import org.apache.commons.lang.StringUtils;

import java.util.List;

public class UserDeviceService {
    public static UserDeviceService instance;

    protected GameStorageManager storageManager;

    public UserDeviceService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void create(UserDevice device) {
        this.storageManager.create(device);
    }

    public void update(UserDevice userDevice) {
        this.storageManager.update(userDevice);
    }

    public void delete(UserDevice userDevice) {
        this.storageManager.delete(userDevice);
    }

    public UserDevice findUserDevice(long userId) {
        return this.storageManager.getCross(UserDevice.class, userId);
    }

    public void checkTrustDevice(long userId, String registerDeviceId, String currentDeviceId) {
        if (ValveManager.instance.getTrustDeviceTime() == 0)
            return;
        UserDevice dev = this.findUserDevice(userId);
        if (dev == null) {
            dev = new UserDevice();
            dev.setUserId(userId);
            if (! Strings.isNullOrEmpty(registerDeviceId)) {
                dev.setRegisterDevice(registerDeviceId);
            }
            if (!Strings.isNullOrEmpty(currentDeviceId)) {
                dev.setCurrentDevice(currentDeviceId);
            }
            dev.setLastTime(Time.nowLong());
            this.create(dev);
        } else {
            if (Strings.isNullOrEmpty(currentDeviceId)) {
                return;
            }
            if (StringUtils.equals(dev.getCurrentDevice(), currentDeviceId)) {
                if (Time.nowLong() - dev.getLastTime() >= ValveManager.instance.getTrustDeviceTime()) {
                    dev.setTrustDevice(dev.getCurrentDevice());
                    dev.setLastTime(Time.nowLong());
                    this.update(dev);
                }
            } else {
                dev.setCurrentDevice(currentDeviceId);
                dev.setLastTime(Time.nowLong());
                this.update(dev);
            }
        }
    }

    public void checkTrustDevice(long userId) {
        if (ValveManager.instance.getTrustDeviceTime() == 0)
            return;
        UserDevice dev = this.findUserDevice(userId);
        if (dev == null)
            return;
        if (dev.getLastTime() > 0 && !Strings.isNullOrEmpty(dev.getCurrentDevice()) && Time.nowLong() - dev.getLastTime() >= ValveManager.instance.getTrustDeviceTime()) {
            dev.setTrustDevice(dev.getCurrentDevice());
            this.update(dev);
        }
    }

    public void create(UserDevicePool pool) {
        this.storageManager.create(pool);
    }

    public List<UserDevicePool> findPools(long userId) {
        return this.storageManager.query(UserDevicePool.class, userId);
    }

    public boolean isInTrustDevicePool(long userId, String deviceId) {
        List<UserDevicePool> pools = this.findPools(userId);
        for (UserDevicePool pool : pools) {
            if (StringUtils.equals(deviceId, pool.getTrustDevice())) {
                return true;
            }
        }
        return false;
    }

}
