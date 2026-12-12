package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.rpc.CommonResponse;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

@Deprecated
public abstract class AbsCityBuffEffectProcessor extends UsableItemProcessor {

    public static List<Integer> cityEffects = Lists.newArrayList(GlobalType.itemCityEffect1.id(), GlobalType.itemCityEffect2.id(),
            GlobalType.itemCityEffect3.id());
    public static List<Integer> chatEffects = Lists.newArrayList(GlobalType.itemChatEffect1.id(), GlobalType.itemChatEffect2.id(), GlobalType.itemChatEffect3.id(), GlobalType.itemChatEffect4.id(),
            GlobalType.itemChatEffect5.id(), GlobalType.itemChatEffect6.id(), GlobalType.itemChatEffect7.id(), GlobalType.itemChatEffect8.id(), GlobalType.itemChatEffect9.id(),
            GlobalType.itemChatEffect10.id(), GlobalType.itemChatEffect11.id(), GlobalType.itemChatEffect12.id());

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        Assertion.isTrue(count == 1, RPCErrorType.ErrorDataError, "user %d gid %d use item count is greater than one", userId, gid);

        List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, user.getId());
        for (CityBuff buff : buffs) {
            if (cityEffects.contains(gid) && cityEffects.contains(buff.getGid()))
                CityBuffService.instance.delete(buff);
            if (chatEffects.contains(gid) && chatEffects.contains(buff.getGid()))
                CityBuffService.instance.delete(buff);
        }

        long expireTime = Time.nowLong() + ItemConfManager.getInstance().getItemLevelConf(gid, level).getDuration() * count * Time.Second;
        CityBuff buff = CityBuffService.instance.createBuff(user.getId(), gid, level, expireTime);
        buff.setDefaultSkin(true);
        CityBuffService.instance.update(buff);

        ScheduleEventManager.instance.submit(new FinishCityBuffEvent(userId, gid, expireTime));

        WorldUserManager.getInstance().refreshUser(userId);

        if (cityEffects.contains(gid)) {
            MapNodeManager.getInstance().syncCityNodeView(user);
        }

        if (chatEffects.contains(gid)) {
            CommonResponse.updateUserSimpleView(userId);
        }

        return null;
    }

}
