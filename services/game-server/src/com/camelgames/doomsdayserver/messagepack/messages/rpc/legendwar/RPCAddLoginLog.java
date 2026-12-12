package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;

public class RPCAddLoginLog {

    @MessageAction(action = RPCAction.addLoginLog, internal = true, comments = "玩家登陆时记录数据")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "dev_i", comments = "登陆设备ID")
        public String deviceId;
        @MessageField(name = "dev_m", comments = "登陆设备类型")
        public String deviceModel;
        @MessageField(name = "ip", comments = "登陆ip")
        public String ip;
        @MessageField(name = "dev_t", comments = "信任设备ID")
        public String deviceTrust;
        @MessageField(name = "idfa", comments = "idfa")
        public String idfa;

        @Override
        public boolean isLog() {
            return false;
        }

    }

}
