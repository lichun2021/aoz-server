package com.camelgames.doomsdayserver.messagepack.messages.rpc.teamracing;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;

public class RPCQueryTeamRacingGameKey {

    @MessageAction(action = RPCAction.queryTeamRacingGameKey, comments = "赛车-查询战斗key")
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.queryTeamRacingGameKey)
    public static class Response extends ResponseMessage {

        @MessageField(name = "game_key", comments = "战斗key")
        public String gameKey;

        @MessageField(name = "first_game", comments = "true:引导, false:非引导")
        public Boolean tutorialGame;

    }

}
