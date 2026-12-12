package com.camelgames.royalwarserver.schedule;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar.RPCRWSyncBattleMail;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWMailPvp;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.royalwarserver.world.WorldRoyalMessageManager;
import com.google.common.collect.Maps;

public class RoyalSyncUseItemMailEvent extends RoyalScheduleEvent {
	Map<Integer, List<ViewLWMailPvp>> multimap = Maps.newHashMap();

    @Override
    public void exec() {
    	for (int serverId : multimap.keySet()) {
            RPCRWSyncBattleMail.Response resp = new RPCRWSyncBattleMail.Response();
            resp.type = 1;
            resp.success = true;
            Collection<ViewLWMailPvp> co = multimap.get(serverId);
            for (ViewLWMailPvp mail : co) {
                resp.pvps.add(mail);
                resp.userId = mail.userId;
            }
            LoggerService.debug("sendItemPvpMail userId:{}, resp:{}",resp.userId,resp);
            WorldRoyalMessageManager.instance.sendToUser(resp.userId, resp);
        }
    }

    public RoyalSyncUseItemMailEvent(Map<Integer, List<ViewLWMailPvp>> multimap) {
    	this.multimap = multimap;
    }

    @Override
    public void onFailed(Throwable e) {
    	LoggerService.error("RoyalSyncUseItemMailEvent failed");
    }

    @Override
    public String getId() {
        return RoyalSyncUseItemMailEvent.class.getSimpleName() + UUID.randomUUID();
    }
}
