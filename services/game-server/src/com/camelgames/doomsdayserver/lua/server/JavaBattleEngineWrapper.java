package com.camelgames.doomsdayserver.lua.server;

import java.io.IOException;
import java.util.Base64;

import com.camelgames.doomsdayserver.messagepack.messages.conf.Conf;
import com.camelgames.doomsdayserver.messagepack.messages.internalrpc.RPCBattleFight;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.tools.FileUtils;
import com.camelgames.tools.Time;

public strictfp class JavaBattleEngineWrapper {
    public static void init(Conf conf) {
        BattleMain.loadConfig(conf);
    }

    public static RPCBattleFight.Response processFightRequest(RPCBattleFight.Request request) throws IOException {
        return processFightRequest(request, true);
    }

    public static RPCBattleFight.Response processFightRequest(RPCBattleFight.Request request, boolean needExceptionFile) throws IOException {
        String threadName = Thread.currentThread().getName();
        long time = Time.nowLong();
        LoggerService.debug("battle {} thread {} call fight at {}", request.battleData.id, threadName, Time.nowLong());
        try {
            RPCBattleFight.Response r = BattleMain.fight(request);
            LoggerService.debug("batle {} thread {} java battle engine fight time: {}", request.battleData.id, threadName, (Time.nowLong() - time));
            return r;
        } catch (Exception e) {
            LoggerService.error("find java battle engine exception! battle id {}", request.battleData.id);
            if (needExceptionFile) {
                byte[] data = MyMessagePack.getInstance().write(request.battleData);
                String errorRequestData = Base64.getEncoder().encodeToString(data);
                FileUtils.writeAllText("battle_request/exception_request_" + request.battleData.id + "." + Time.nowLong() + ".data", errorRequestData);
            }
            throw new RuntimeException(e);
        }
    }

}
