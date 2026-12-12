package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCQueryTeamRacingGetUserScoreList {

    @MessageAction(action = RPCAction.queryTeamRacingGetUserScoreList, comments = "查看个人积分排行")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryTeamRacingGetUserScoreList, comments = "查看其他队伍")
    public static class Response extends ResponseMessage {

        @MessageField(name = "v", comments = "队伍的简单信息")
        public List<ViewUserSimple> viewList;

        @MessageField(name = "n", comments = "自己排名次数")
        public Integer curUserScoreRank;

        @MessageField(name = "m_d", comments = "自己排名次数")
        public ViewUserSimple myUserData;


    }

}
