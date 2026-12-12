package com.camelgames.doomsdayserver.messagepack.messages.rpc.valleywar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLegendUserInfo;
import com.camelgames.doomsdayserver.valleywar.view.ViewValleyWarSpy;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCValleyWarSpy {

    @MessageAction(action = RPCAction.valleyWarSpy, comments = "侦察")
    public static class Request extends CrossRequestMessage {

        @MessageField(name = "war_id", comments = "进攻位置标识")
        public long warId;

        @MessageField(name = "n", comments = "侦察位置标识")
        public int nodeId;

        @MessageField(name = "alliId", client = false, comments = "侦察联盟Id")
        public Long alliId;

//        @MessageField(name = "mojo", client = false, comments = "玩家当前钻石")
//        public Integer mojo;
//
//        @MessageField(name = "m_mojo", client = false, comments = "需要消耗钻石")
//        public Integer needMojo;

        @MessageField(name = "c", client = false, comments = "已侦察次数")
        public Integer count;

        @MessageField(name = "va", client = false)
        public ViewLegendAlliInfo viewAlli;

        @MessageField(name = "vu", client = false)
        public ViewLegendUserInfo viewUser;
    }

    @MessageAction(action = RPCAction.valleyWarSpy)
    public static class Response extends CrossResponseMessage {

        @MessageField(name = "inr", client = false)
        public RPCValleyWarSpy.Request innerReq;

        @MessageField(name = "v")
        public ViewValleyWarSpy view;
        
        @MessageField(name = "add_s")
        public Integer addScore;//侦查获得个人积分
        
        @MessageField(name = "node_id")
        public Integer nodeId;
    }

}
