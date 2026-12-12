package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.RPCCrossForward;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCSTWarSyncWorldUser;
import com.camelgames.doomsdayserver.service.GSService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.JsonUtils;

public class STWarSyncWorldUserEvent extends ScheduleEvent {
    private long userId;

    public STWarSyncWorldUserEvent(long userId) {
        super(0);
        this.userId = userId;
    }

    @Override
    public void exec() {
        WorldUser user = WorldUserManager.getInstance().getUserRead(this.userId);
        RPCSTWarSyncWorldUser.Request syncRequest = new RPCSTWarSyncWorldUser.Request();
        syncRequest.cityLevel = user.getCityLevel();
        syncRequest.effectList = GameUtility.convertMapToIntList(user.getTechEffects());

        RPCCrossForward.Request request = new RPCCrossForward.Request();

        request.fromServerId = ConstantConfig.server_id;
        request.userId = user.getId();
        request.toServerId = user.getJumpedServerId();
        if (user.isLocalUser() && request.fromServerId.intValue() != request.toServerId.intValue() && request.toServerId > 0) {
            request.setRequest(syncRequest);
            GSService.instance.sendCrossRequest(request);
            LoggerService.debug("send stwar sync worlduser !user={}, fromServer={}, toserver={}, citylevel={}, effect={}", user.getId(), request.fromServerId,
                    request.toServerId, syncRequest.cityLevel, JsonUtils.toString(syncRequest.effectList));
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + userId;
    }

}
