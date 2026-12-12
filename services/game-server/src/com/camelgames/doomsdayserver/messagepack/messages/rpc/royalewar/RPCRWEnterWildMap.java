package com.camelgames.doomsdayserver.messagepack.messages.rpc.royalewar;

import com.camelgames.doomsdayserver.messagepack.messages.CrossRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.CrossResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAllianceBattleTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTroop;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewWatcher;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWEnterData;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWUpdateUserData;
import com.camelgames.doomsdayserver.royalwar.view.ViewRWUserBattleField;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCRWEnterWildMap {
    @MessageAction(action = RPCAction.rwEnterWildMap, comments = "GVG进入地图,类似于游戏服的login操作")
    public static class Request extends CrossRequestMessage {
        @MessageField(name = "ed", client = false, comments = "进入地图时的快照数据")
        public ViewRWEnterData enterData;
    }

    @MessageAction(action = RPCAction.rwEnterWildMap)
    public static class Response extends CrossResponseMessage {
        @MessageField(name = "user_data")
        public ViewRWUpdateUserData userData;

        @MessageField(name = "trps", client = false)
        public List<ViewTroop> troops;

        @MessageField(name = "abs", client = false)
        public List<ViewAllianceBattleTroop> allianceBattles;

        @MessageField(name = "wat", client = false)
        public List<ViewWatcher> watcher;

        @MessageField(name = "x", client = false)
        public Integer x;

        @MessageField(name = "y", client = false)
        public Integer y;

        @MessageField(name = "bf", client = false)
        public Integer battleField;

        @MessageField(name = "iswatch")
        public Integer isWatch;

        @MessageField(name = "ms_et")
        public Integer mapSuperUserEndTime;

        @MessageField(name = "user_bf")
        public ViewRWUserBattleField userBattleField;

        @MessageField(name = "inner_req", client = false)
        public RPCRWEnterWildMap.Request innerReq;
    }
}
