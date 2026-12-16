package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.List;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 Hero Exclusive Equipment & Mastery RPC Message Definitions.
 * Exact wire field names verified against official client Lua:
 *   - official-apk/extracted/lua/network/serverapi.txt (lines 96-99, 6321-6331, 8731-8741)
 *   - official-apk/extracted/lua/ui/hero/heroequip/dd_mb_heroequipdetail.txt
 *   - official-apk/extracted/lua/ui/hero/heroequip/dd_mb_heroequipmastery.txt
 *
 * Official Action IDs:
 *   10080 (LevelUpHeroEquipment)        req: {h_g, he_g}         resp: {} (hero view pushed via CommonResponse)
 *   10081 (LevelUpHeroEquipmentMastery) req: {h_g, he_g, he_m_g} resp: {} (hero view pushed via CommonResponse)
 *   10082 (ResetHeroEquipment)          req: {h_g, he_g}         resp: {s_r: List<Reward>}
 *   10083 (ResetHeroEquipmentMastery)   req: {h_g, he_g, he_m_g} resp: {s_r: List<Reward>}
 */
public class RPCHeroEquipment {

    @MessageAction(action = RPCAction.levelUpHeroEquipment)
    public static class LevelUpRequest extends RequestMessage {
        @MessageField(name = "h_g")
        public int heroGid;

        @MessageField(name = "he_g")
        public int heroEquipmentGid;
    }

    @MessageAction(action = RPCAction.levelUpHeroEquipment)
    public static class LevelUpResponse extends ResponseMessage {
    }

    @MessageAction(action = RPCAction.levelUpHeroEquipmentMastery)
    public static class LevelUpMasteryRequest extends RequestMessage {
        @MessageField(name = "h_g")
        public int heroGid;

        @MessageField(name = "he_g")
        public int heroEquipmentGid;

        @MessageField(name = "he_m_g")
        public int heroEquipmentMasteryGid;
    }

    @MessageAction(action = RPCAction.levelUpHeroEquipmentMastery)
    public static class LevelUpMasteryResponse extends ResponseMessage {
    }

    @MessageAction(action = RPCAction.resetHeroEquipment)
    public static class ResetRequest extends RequestMessage {
        @MessageField(name = "h_g")
        public int heroGid;

        @MessageField(name = "he_g")
        public int heroEquipmentGid;
    }

    @MessageAction(action = RPCAction.resetHeroEquipment)
    public static class ResetResponse extends ResponseMessage {
        @MessageField(name = "s_r")
        public List<Reward> showRewards;
    }

    @MessageAction(action = RPCAction.resetHeroEquipmentMastery)
    public static class ResetMasteryRequest extends RequestMessage {
        @MessageField(name = "h_g")
        public int heroGid;

        @MessageField(name = "he_g")
        public int heroEquipmentGid;

        @MessageField(name = "he_m_g")
        public int heroEquipmentMasteryGid;
    }

    @MessageAction(action = RPCAction.resetHeroEquipmentMastery)
    public static class ResetMasteryResponse extends ResponseMessage {
        @MessageField(name = "s_r")
        public List<Reward> showRewards;
    }
}
