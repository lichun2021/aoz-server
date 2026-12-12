package com.camelgames.doomsdayserver.schedule;

import java.util.Set;

import com.alibaba.fastjson.JSON;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.spacewar.SpaceWarService;
import com.camelgames.doomsdayserver.supercarnival.SuperCarnivalService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.MapNodeManager;
import com.camelgames.tools.Time;

public class UseAllianceHieronProtectEvent extends ScheduleEvent {

    private long uid;
    private int expireTime;

    public UseAllianceHieronProtectEvent(long uid, int expireTime) {
        super(0);
        this.uid = uid;
        this.expireTime = expireTime;
    }

    @Override
    public void exec() {
        UserInfo user = AccountService.instance.getUserInfo(uid);
        MapNode node = MapNodeManager.getInstance().getMapNodeRead(user.getCityNodeId());
        if (node == null) {
            LoggerService.debug("alliance {} hieron protect user {} city node {} is null", user.getAllianceId(), user.getId(), user.getCityNodeId());
            return;
        }
        if (!node.isCity()) {
            LoggerService.debug("alliance {} hieron protect user {} city node {} not a city", user.getAllianceId(), user.getId(), user.getCityNodeId());
            return;
        }
        if (node.isInBattle()) {
            LoggerService.debug("alliance {} hieron protect user {} city node {} is in battle", user.getAllianceId(), user.getId(), user.getCityNodeId());
            return;
        }
        MapNodeManager.getInstance().lockNode(user.getCityNodeId()); //这个Lock主要是保证对city buff的数据访问，后面syncCityNodeView本身也会Lock住节点，相当于把Lock提前了
        CityBuff shieldBuff = CityBuffService.instance.findBuff(uid, GlobalType.itemProtect);
        if (shieldBuff == null) {
            shieldBuff = CityBuffService.instance.createBuff(uid, GlobalType.itemProtect.id(), 0, Time.nowLong() + expireTime * Time.Minute);
        } else {
            shieldBuff.setExpireTime(shieldBuff.getExpireTime() + expireTime * Time.Minute);
            CityBuffService.instance.update(shieldBuff);
        }
        if (shieldBuff != null) {
            ScheduleEventManager.instance.submit(new FinishCityBuffEvent(uid, GlobalType.itemProtect.id(), shieldBuff.getExpireTime()));
        }

        MapNodeManager.getInstance().syncCityNodeView(user);
        LoggerService.debug("alliance {} hieron protect user {} city node {} expireTime {}", user.getAllianceId(), user.getId(),
                user.getCityNodeId(), shieldBuff.getExpireTime());
        SpaceWarService.instance.useHieronProtect(user);
        SuperCarnivalService.instance.useHieronProtect(user);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + uid;
    }

    public static void submitEvent(long allianceId, int expireTime) {
        Set<Long> members = AllianceService.instance.getAllianceMemberIdList(allianceId);
        LoggerService.debug("alliance {} hieron protect user list {}", allianceId, JSON.toJSONString(members));
        for (long uid : members) {
            UseAllianceHieronProtectEvent event = new UseAllianceHieronProtectEvent(uid, expireTime);
            if (!ScheduleEventManager.instance.hasFuture(event.getId())) {
                ScheduleEventManager.instance.submit(event);
            }
        }
    }

}
