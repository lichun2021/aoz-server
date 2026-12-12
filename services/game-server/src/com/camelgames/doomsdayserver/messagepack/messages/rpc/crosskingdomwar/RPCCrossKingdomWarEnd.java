package com.camelgames.doomsdayserver.messagepack.messages.rpc.crosskingdomwar;

import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCCrossKingdomWarEnd {

    /**
     *
     * attacker= false, win = true 内容文本1（防守胜利）：恭喜，您的王国在远征防守中战胜了王国#$0，获得了最后的胜利！
     *
     * attacker= true, win = true 内容文本2（进攻胜利）：恭喜，您的王国在远征进攻中战胜了王国#$0，获得了最后的胜利！
     *
     * attacker= false, win = false 内容文本3（防守失败）：很遗憾，您的王国在远征防守中未能战胜王国#$0，请再接再厉！
     *
     * attacker= true, win = false 内容文本4（进攻失败）：很遗憾，您的王国在远征进攻中未能战胜王国#$0，请再接再厉！
     */
    @MessageAction(action = RPCAction.crossKingdomWarEnd)
    public static class Response extends ResponseMessage {

        @MessageField(name = "a")
        public Boolean attacker;

        @MessageField(name = "w")
        public Boolean win;

        @MessageField(name = "s")
        public Integer enemyServerId;

        @MessageField(name = "x")
        public Integer xp;

        @MessageField(name = "j")
        public Boolean joinWar; // true:需要重登
    }

}
