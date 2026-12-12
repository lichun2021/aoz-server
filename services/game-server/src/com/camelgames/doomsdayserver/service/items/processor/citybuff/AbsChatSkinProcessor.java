package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.rpc.CommonResponse;

public abstract class AbsChatSkinProcessor extends AbsSkinProcessor {

    @Override
    protected boolean isTargetGid(int gid) {
        return GlobalType.isChatSkin(gid);
    }

    @Override
    protected void onUsed(UserInfo user) {
        CommonResponse.updateUserSimpleView(user.getId());
    }

    /*
    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        Assertion.isTrue(count == 1, RPCErrorType.ErrorDataError, "user %d gid %d use item count is greater than one", userId, gid);
    
        long expireTime = ItemConfManager.getInstance().getItemLevelConf(gid, level).getDuration() * count * Time.Second;
    
        List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
        for (CityBuff buff : buffs) {
            if (GlobalType.isChatSkin(buff.getGid())) {
                buff.setDefaultSkin(false);
                CityBuffService.instance.update(buff);
            }
        }
    
        CityBuff buff = CityBuffService.instance.findBuff(userId, this.type());
        if (buff == null) {
            buff = CityBuffService.instance.createBuff(userId, gid, 0, expireTime + Time.nowLong());
        } else {
            expireTime = Math.max(Time.nowLong(), buff.getExpireTime()) + expireTime;
            buff.setExpireTime(expireTime);
        }
        buff.setDefaultSkin(true);
        CityBuffService.instance.update(buff);
        ScheduleEventManager.instance.submit(new FinishCityBuffEvent(userId, gid, buff.getExpireTime()));
    
        WorldUserManager.getInstance().refreshUser(userId);
    
        CommonResponse.updateUserSimpleView(userId);
    
        return null;
    }
    */


}
