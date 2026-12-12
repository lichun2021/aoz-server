package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class RPCCreateCrossWarResultMail {

    @MessageAction(action = RPCAction.createCrossWarResultMail)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "id_list")
        public List<Long> idList = Lists.newArrayList();
        @MessageField(name = "id_server_map")
        public Map<Long, List<Integer>> idServerMap = Maps.newHashMap();
        // key:serverId,value:users
        @MessageField(name = "id_user_map")
        public Map<Integer, List<Long>> idUserMap = Maps.newHashMap();
        @MessageField(name = "p_b_id")
        public long playBackId;
        @MessageField(name = "is_atk")
        public boolean attack;
        @MessageField(name = "n_id")
        public long nodeId;
        @MessageField(name = "atk_w")
        public boolean win;
        @MessageField(name = "e_t")
        public int endTime;
        @MessageField(name = "atk_s")
        public String attackerMapStr;
        @MessageField(name = "def_s")
        public String defenderMapStr;
        @MessageField(name = "q_f")
        public boolean quickFight;

        @MessageField(name = "empire_war_id", client = false)
        public Long empireWarId;

    }

}
