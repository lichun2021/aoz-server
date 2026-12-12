package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCAutomaticKillMonsterStartMarch {
    @MessageAction(action = RPCAction.automaticKillMonsterStartMarch, comments = "自动打怪行军")
    public static class Request extends RequestMessage {

        @MessageField(name = "cate", required = true, comments = "怪物类型")
        public Integer cate;

        @MessageField(name = "soldiers", comments = "士兵数据")
        public List<Integer> soldiers;

        @MessageField(name = "f_id", comments = "战机id")
        public Long fighterId;

        @MessageField(name = "akmi", comments = "打怪队列index")
        public int automaticKillMonsterIndex;
    }

    @MessageAction(action = RPCAction.automaticKillMonsterStartMarch, comments = "自动打怪信息设置")
    public static class Response extends ResponseMessage {
        @MessageField(name="st", comments="是否有相应等级的怪可打 true=有，false=没有")
        public Boolean status;
    }
}
