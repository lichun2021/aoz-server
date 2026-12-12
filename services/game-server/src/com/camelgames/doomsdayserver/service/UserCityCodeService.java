package com.camelgames.doomsdayserver.service;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserCityCode;
import com.camelgames.doomsdayserver.bean.UserCityCodePool;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.ipdatacloud.IpInfo;
import com.ipdatacloud.Ipv4;
import org.apache.commons.lang.StringUtils;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class UserCityCodeService {
    public static UserCityCodeService instance = new UserCityCodeService();

    public GameStorageManager getStorageManager() {
        return UserDeviceService.instance.getStorageManager();
    }

    public void create(UserCityCodePool pool) {
        this.getStorageManager().create(pool);
    }

    public List<UserCityCodePool> findPools(long userId) {
        return this.getStorageManager().query(UserCityCodePool.class, userId);
    }

    public boolean isInTrustCityCodePool(long userId, String cityCode) {
        List<UserCityCodePool> pools = this.findPools(userId);
        for (UserCityCodePool pool : pools) {
            if (StringUtils.equals(cityCode, pool.getTrustCityCode())) {
                return true;
            }
        }
        return false;
    }

    public boolean isInTrustCityCodePool(long userId) {
        UserCityCode userCity = findUserCity(userId);
        if (userCity == null) {
            return false;
        }
        List<UserCityCodePool> pools = this.findPools(userId);
        for (UserCityCodePool pool : pools) {
            if (StringUtils.equals(userCity.getCurrentCityCode(), pool.getTrustCityCode())) {
                return true;
            }
        }
        return false;
    }

    public Set<String> getTrustCityCode(long userId) {
        Set<String> ret = new HashSet<>();
        UserCityCode userCity = findUserCity(userId);
        if (userCity != null) {
            ret.add(userCity.getTrustCityCode());
        }
        List<UserCityCodePool> pools = this.findPools(userId);
        for (UserCityCodePool pool : pools) {
            ret.add(pool.getTrustCityCode());
        }
        return ret;
    }

    public void create(UserCityCode userCity) {
        this.getStorageManager().create(userCity);
    }

    public void update(UserCityCode userCity) {
        this.getStorageManager().update(userCity);
    }

    public void delete(UserCityCode userCity) {
        this.getStorageManager().delete(userCity);
    }

    public UserCityCode findUserCity(long userId) {
        return this.getStorageManager().getCross(UserCityCode.class, userId);
    }

    public IpInfo checkTrustCity(long userId, String currentIp) {
        if (ValveManager.instance.getTrustCityTime() == 0)
            return new IpInfo();

        IpInfo ipInfo = getCityInfo(currentIp);
        if (Strings.isNullOrEmpty(ipInfo.getCityCode()) || Strings.isNullOrEmpty(ipInfo.getCountryCode())) {
            return ipInfo;
        }

        UserCityCode dev = this.findUserCity(userId);
        if (dev == null) {
            dev = new UserCityCode();
            dev.setUserId(userId);
            dev.setRegisterCityCode(ipInfo.getCityCode());
            dev.setRegisterCity(ipInfo.getCity());
            dev.setCurrentCityCode(ipInfo.getCityCode());
            dev.setCurrentCity(ipInfo.getCity());
            dev.setCurrentIp(currentIp);
            dev.setLastTime(Time.nowLong());
            this.create(dev);
        } else {
            if (dev.getCurrentCityCode().equals(ipInfo.getCityCode())) {
                if (Time.nowLong() - dev.getLastTime() >= ValveManager.instance.getTrustCityTime()) {
                    dev.setTrustCityCode(ipInfo.getCityCode());
                    dev.setTrustCity(ipInfo.getCity());
                    dev.setLastTime(Time.nowLong());
                    this.update(dev);
                }
            } else {
                dev.setCurrentCityCode(ipInfo.getCityCode());
                dev.setCurrentCity(ipInfo.getCity());
                dev.setLastTime(Time.nowLong());
                dev.setCurrentIp(currentIp);
                this.update(dev);
            }
        }
        return ipInfo;
    }

    public boolean checkTrustCity(long userId) {
        if (ValveManager.instance.getTrustCityTime() == 0)
            return false;
        UserCityCode dev = this.findUserCity(userId);
        if (dev == null)
            return false;
        if (dev.getCurrentCityCode().equals(dev.getTrustCityCode()) || dev.getCurrentCityCode().equals(dev.getRegisterCityCode())) {
            return true;
        } else if (dev.getLastTime() > 0 && !Strings.isNullOrEmpty(dev.getCurrentCityCode()) && Time.nowLong() - dev.getLastTime() >= ValveManager.instance.getTrustCityTime()) {
            dev.setTrustCityCode(dev.getCurrentCityCode());
            this.update(dev);
            return true;
        }
        return false;
    }

    public IpInfo getCityInfo(String currentIp) {
        IpInfo ipInfo = new IpInfo();
        if (Strings.isNullOrEmpty(currentIp)) {
            return ipInfo;
        }
        try {
            String addrArr = Ipv4.instance.Get(currentIp);
            ipInfo = new IpInfo(addrArr);
        } catch (Exception e) {
        }
        return ipInfo;

    }
}
