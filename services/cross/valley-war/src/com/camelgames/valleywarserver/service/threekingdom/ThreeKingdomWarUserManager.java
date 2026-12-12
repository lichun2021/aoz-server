package com.camelgames.valleywarserver.service.threekingdom;

import java.util.List;

import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarUser;


public class ThreeKingdomWarUserManager {

    public static ThreeKingdomWarUserManager instance = new ThreeKingdomWarUserManager();

    public void create(ThreeKingdomWarUser warUser) {
        ThreeKingdomCenterService.instance.getStorageManager().create(warUser);
    }

    public void update(ThreeKingdomWarUser warUser) {
    	ThreeKingdomCenterService.instance.getStorageManager().update(warUser);
    }

    public ThreeKingdomWarUser findUser(long userId, long warId) {
        List<ThreeKingdomWarUser> list = ThreeKingdomCenterService.instance.getStorageManager().query(ThreeKingdomWarUser.class, userId);
        for (ThreeKingdomWarUser u : list) {
            if (u.getWarId() == warId) {
                return u;
            }
        }
        return null;
    }

}
