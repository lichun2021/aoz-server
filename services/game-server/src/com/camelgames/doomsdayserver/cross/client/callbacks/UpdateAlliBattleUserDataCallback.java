package com.camelgames.doomsdayserver.cross.client.callbacks;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattleUserData;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.world.WorldMessageManager;

public class UpdateAlliBattleUserDataCallback extends AlliBattleCallbackDefaultImpl {
    public static Class<RPCUpdateAlliBattleUserData.Response> clazz = RPCUpdateAlliBattleUserData.Response.class;

    @Override
    public void exec() {
        if (message != null) {
            RPCUpdateAlliBattleUserData.Response updateMessage = (RPCUpdateAlliBattleUserData.Response) message;
            if (updateMessage.users != null && updateMessage.users.size() > 0) {
                LoggerService.debug("broadcast data message:{}", updateMessage);
                for (Long watcher : updateMessage.users) {
                    RPCUpdateAlliBattleUserData.Response newResponse = (RPCUpdateAlliBattleUserData.Response) updateMessage.getDeepClone();
                    if (newResponse == null) {
                        // 如果深拷贝出错,就使用原来的对象
                        continue;
                    }
                    WorldMessageManager.instance.send(watcher, newResponse);
                }
            } else {
                super.exec();
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName() + "_" + this.message.userId;
    }

}
