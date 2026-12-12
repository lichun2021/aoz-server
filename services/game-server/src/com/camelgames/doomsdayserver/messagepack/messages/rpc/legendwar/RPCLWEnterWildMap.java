package com.camelgames.doomsdayserver.messagepack.messages.rpc.legendwar;

import java.util.List;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBattleTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWEnterData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLWUpdateUserData;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRallyTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;

public class RPCLWEnterWildMap {

    @MessageAction(action = RPCAction.lwEnterWildMap, comments = "蛮荒进入地图,类似于游戏服的login操作")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "ed", client = false, comments = "进入地图时的快照数据")
        public ViewLWEnterData enterData;
    }

    @MessageAction(action = RPCAction.lwEnterWildMap)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "user_data", client = false)
        public ViewLWUpdateUserData userData;

        @MessageField(name = "trps", client = false)
        public List<ViewTroop> troops;

        @MessageField(name = "r_trps", client = false)
        public List<ViewRallyTroop> rallyTroops;

        @MessageField(name = "abs", client = false)
        public List<ViewAllianceBattleTroop> allianceBattles;

        @MessageField(name = "wat", client = false)
        public List<ViewWatcher> watcher;

        @MessageField(name = "x", client = false)
        public Integer x;

        @MessageField(name = "y", client = false)
        public Integer y;

        @MessageField(name = "inner_req", client = false)
        public RPCLWEnterWildMap.Request innerReq;
    }

}
