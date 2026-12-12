package com.camelgames.doomsdayserver.service.items.processor.citybuff;

import java.util.List;

import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.ItemConfManager;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCUpdateCityEffect;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.spacewar.RPCSTWarOfficerUpdate;
import com.camelgames.doomsdayserver.schedule.FinishCityBuffEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.items.UsableItemProcessor;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public abstract class AbsCityBuffAccMutexProcessor extends UsableItemProcessor {

    protected List<Integer> getMutextBuffList() {
        List<Integer> list = Lists.newArrayList();
        switch (this.type()) {
        case itemAttackPlus:
        case itemAttackPlus2:
            list.add(GlobalType.itemAttackPlus.id());
            list.add(GlobalType.itemAttackPlus2.id());
            break;
        case itemHpPlus:
        case itemHpPlus2:
            list.add(GlobalType.itemHpPlus.id());
            list.add(GlobalType.itemHpPlus2.id());
            break;
        case itemExpansionTeam:
        case itemExpansionTeam2:
            list.add(GlobalType.itemExpansionTeam.id());
            list.add(GlobalType.itemExpansionTeam2.id());
            break;
        default:
            break;
        }
        return list;
    }

    @Override
    protected Object doUse(long userId, int gid, int level, int count, Object... params) {
        UserInfo user = AccountService.instance.getUserInfo(userId);

        long duration = ItemConfManager.getInstance().getItemLevelConf(gid, level).getDuration() * count * Time.Second;

        List<Integer> mutexBuff = this.getMutextBuffList();
        List<CityBuff> buffList = CityBuffService.instance.findByOwnerId(CityBuff.class, userId);
        CityBuff currentBuff = null;
        for (CityBuff buff : buffList) {
            if (mutexBuff.contains(buff.getGid())) {
                currentBuff = buff;
            }
        }

        long expireTime = 0;
        if (currentBuff == null) {
            currentBuff = new CityBuff();
            currentBuff.setUserId(userId);
            currentBuff.setGid(gid);
            currentBuff.setLevel(level);
            currentBuff.setExpireTime(Time.nowLong() + duration);
            CityBuffService.instance.create(currentBuff);

            expireTime = currentBuff.getExpireTime();
        } else {
            if (currentBuff.getGid() != gid) { // 替换
                CityBuffService.instance.delete(currentBuff);
                CityBuffService.instance.createBuff(userId, gid, level, Time.nowLong() + duration);
                expireTime = duration;
            } else { // 累加
                currentBuff.setExpireTime(currentBuff.getExpireTime() + duration);
                CityBuffService.instance.update(currentBuff);
                expireTime = currentBuff.getExpireTime();
            }
        }

        CityService.instance.refreshUserEffects(user);

        if (expireTime != 0)
            ScheduleEventManager.instance.submit(new FinishCityBuffEvent(userId, gid, expireTime));
        
        CityService.instance.syncEnterWildMap(userId);
        
        LoggerService.debug("=============================== user.isJumpedToServer {} {}", ConstantConfig.server_id, user.isJumpedToServer(ConstantConfig.server_id));
        if (user.isJumpedToServer(ConstantConfig.server_id)) {
            RPCUpdateCityEffect.Request request = new RPCUpdateCityEffect.Request();
            request.fromServerId = ConstantConfig.server_id;
            request.toServerId = user.getFromServerId();
            request.updateUserId = user.getId();
            GSService.instance.sendCrossRequest(request);
        }

        return null;
    }

}
