package com.camelgames.doomsdayserver.messagepack.messages.rpc.batch3p1;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 Warplane Wingman (僚机扩充) RPC Message Definitions.
 * Official action IDs: 62012 - 62013.
 * (62000-62006, 62010-62011 remain registered in FighterHandler.)
 */
public class RPCWarplaneWingman {

    @MessageAction(action = RPCAction.fighterEquipUpgrade)
    public static class EquipUpgradeRequest extends RequestMessage {
        @MessageField(name = "id")
        public Integer equipId;
    }

    @MessageAction(action = RPCAction.fighterEquipUpgrade)
    public static class EquipUpgradeResponse extends ResponseMessage {
        @MessageField(name = "id")
        public Integer equipId;

        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "power")
        public Integer power;
    }

    @MessageAction(action = RPCAction.fighterEquipSkillUpgrade)
    public static class SkillUpgradeRequest extends RequestMessage {
        @MessageField(name = "gid")
        public Integer skillGid;
    }

    @MessageAction(action = RPCAction.fighterEquipSkillUpgrade)
    public static class SkillUpgradeResponse extends ResponseMessage {
        @MessageField(name = "gid")
        public Integer skillGid;

        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "power")
        public Integer power;
    }
}
