package com.camelgames.doomsdayserver.messagepack.messages.rpc.expeditionwar;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWPopup;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEWServerSimple;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

import java.util.List;

public class RPCEWQuery {

    @MessageAction(action = RPCAction.ewQuery, comments = "新远征-查询主面板数据")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.ewQuery)
    public static class Response extends ResponseMessage {

        @MessageField(name = "dt")
        public Integer displayType; // 0:等待 1:战斗 2:结束

        @MessageField(name = "tl")
        public Integer timeLeft; // dt=0,1,2,3

        @MessageField(name = "wid")
        public long warId;

        @MessageField(name = "wt")
        public Integer warType;// dt=1,2,3

        @MessageField(name = "si")
        public Long seasonIdx; // dt=1,2

        @MessageField(name = "li")
        public Long loopIdx; // dt=1,2

        @MessageField(name = "bi")
        public Integer battleIdx; // dt=1,2

        @MessageField(name = "rl")
        public List<ViewEWServerSimple> realmList;// dt=1,2

        @MessageField(name = "w")
        public ViewEWServerSimple winner;// dt=3

        @MessageField(name = "j")
        public Integer join; // 0:不在战场 1:在战场

        @MessageField(name = "c_b")
        public Integer canBet; // 0:不可以下注 1:可以下注

        @MessageField(name = "l_w")
        public Integer loseWar; // 0:晋级 1:淘汰

        @MessageField(name = "r_s")
        public Long realmScore = -1l;// 王国积分

        @MessageField(name = "r_r")
        public Integer realmRank = -1;// 王国排名

        @MessageField(name = "a_s")
        public Long allianceScore = -1l; // 联盟积分

        @MessageField(name = "a_r")
        public Integer allianceRank = -1; // 联盟积分

        @MessageField(name = "mj")
        public int maxJoinUser;

        @MessageField(name = "u_s")
        public Long userScore = -1l; // 个人积分

        @MessageField(name = "u_r")
        public Integer userRank = -1; // 个人积分
        
        @MessageField(name = "l_c")
        public Integer loopCount;//初赛总轮数
        
        @MessageField(name = "pop")
        public ViewEWPopup pop;//弹窗

    }

}
