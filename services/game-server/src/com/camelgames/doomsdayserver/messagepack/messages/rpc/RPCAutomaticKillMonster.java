package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;

public class RPCAutomaticKillMonster {
    @MessageAction(action = RPCAction.automaticKillMonster, comments = "自动打怪信息设置")
    public static class Request extends RequestMessage {

        @MessageField(name = "min_l", comments = "打怪最低等级")
        public int minLevel;

        @MessageField(name = "max_l", comments = "打怪最高等级")
        public int maxlevel;

        @MessageField(name = "m_q", comments = "打怪队列数量")
        public int maxQueue;

        @MessageField(name = "s_1", comments = "队列1士兵")
        public List<Integer> soliders1 = Lists.newArrayList();

        @MessageField(name = "s_2", comments = "队列2士兵")
        public List<Integer> soliders2 = Lists.newArrayList();

        @MessageField(name = "s_3", comments = "队列3士兵")
        public List<Integer> soliders3 = Lists.newArrayList();

        @MessageField(name = "s_4", comments = "队列4士兵")
        public List<Integer> soliders4 = Lists.newArrayList();
        
        @MessageField(name = "s_5", comments = "队列5士兵")
        public List<Integer> soliders5 = Lists.newArrayList();

        @MessageField(name = "f_ids", comments = "战机id")
        public List<Long> fighterIds;

        @MessageField(name = "item", comments = "体力药品信息")
        public List<Integer> items = Lists.newArrayList();
        
        @MessageField(name = "as", comments = "自动打怪状态 0:关闭  1:开始")
        public int autoState ;

        @MessageField(name = "e_state", comments = "自动杀怪的附加状态")
        public int extState;

        @MessageField(name = "e_log", comments = "客户端的状态")
        public String extLog;

        @MessageField(name = "t_l", comments = "行军时间限制，单位是分钟，如果取值是0或者为空表示无限制")
        public Integer timeLimit;
    }
}
