package com.camelgames.doomsdayserver.cross.client.callbacks;

import java.io.IOException;

import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatchAlliBattle;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;

public class WatchAlliBattleCallback extends CrossCallbackEvent {

    public static Class<RPCWatchAlliBattle.Response> clazz = RPCWatchAlliBattle.Response.class;

    private RPCWatchAlliBattle.Response response;

    @Override
    public void exec() {
        if (this.response.empireWarId != null) {
            commitToSend(this.response);
            return;
        }
        commitToSend(this.response);
    }

    @Override
    public void init(ResponseMessage message) {
        this.response = (RPCWatchAlliBattle.Response) message;
        if (this.response.cacheBytes != null) {
            try {
                long startTime = Time.nowLong();
                RPCWatchAlliBattle.Response cachResponse = MyMessagePack.getInstance().read(this.response.cacheBytes, RPCWatchAlliBattle.Response.class);
                // LoggerService.debug(cachResponse.toString());
                this.response.battleData = cachResponse.battleData;
                this.response.battleData.skipFrame = (int) (((Time.nowLong() - this.response.battleData.snapData.startTime) / ConstantConfig.battle_frame_time)
                        - this.response.battleData.snapData.frameCount);
                if (cachResponse.battleData != null) {
                    LoggerService.debug("reuse cache battleId:{},useTime:{}", this.response.battleData.id, Time.nowLong() - startTime);
                }
                this.response.cacheBytes = null;
            } catch (IOException e) {
                e.printStackTrace();
                throw RPCExceptions.unknow(e);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.response.userId;
    }

}
