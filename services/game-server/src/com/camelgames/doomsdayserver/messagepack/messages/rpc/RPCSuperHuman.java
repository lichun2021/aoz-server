package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.HashMap;
import java.util.Map;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * AOZ 1.3.885 SuperHuman (940001~940006) MessagePack DTOs.
 */
public class RPCSuperHuman {

    public static class ViewSuperHuman extends MessageBase {
        @MessageField(name = "wty")
        public Integer wty;

        @MessageField(name = "gid")
        public Integer gid;

        @MessageField(name = "name")
        public String name;

        @MessageField(name = "active")
        public Boolean active;

        @MessageField(name = "lv")
        public Integer level;

        @MessageField(name = "exp")
        public Integer exp;

        @MessageField(name = "al")
        public Integer advLevel;

        @MessageField(name = "ran")
        public Integer advRank;

        @MessageField(name = "fp")
        public Integer fightPower;

        @MessageField(name = "sk")
        public Map<Integer, Integer> skills = new HashMap<Integer, Integer>();

        @MessageField(name = "share_c")
        public Integer shareCount;
    }

    // 940001 SuperHumanChangeName
    @MessageAction(action = RPCAction.superHumanChangeName)
    public static class SuperHumanChangeNameRequest extends RequestMessage {
        @MessageField(name = "wty")
        public Integer wty;

        @MessageField(name = "name")
        public String name;
    }

    @MessageAction(action = RPCAction.superHumanChangeName)
    public static class SuperHumanChangeNameResponse extends ResponseMessage {
        @MessageField(name = "sh")
        public ViewSuperHuman superHuman;

        @MessageField(name = "ok")
        public Boolean ok;
    }

    // 940002 SuperHumanActive
    @MessageAction(action = RPCAction.superHumanActive)
    public static class SuperHumanActiveRequest extends RequestMessage {
        @MessageField(name = "wty")
        public Integer wty;
    }

    @MessageAction(action = RPCAction.superHumanActive)
    public static class SuperHumanActiveResponse extends ResponseMessage {
        @MessageField(name = "sh")
        public ViewSuperHuman superHuman;

        @MessageField(name = "ok")
        public Boolean ok;
    }

    // 940003 SuperHumanAddXp
    @MessageAction(action = RPCAction.superHumanAddXp)
    public static class SuperHumanAddXpRequest extends RequestMessage {
        @MessageField(name = "wty")
        public Integer wty;

        @MessageField(name = "gid")
        public Integer itemGid;

        @MessageField(name = "c")
        public Integer count;

        @MessageField(name = "xp")
        public Integer xp;
    }

    @MessageAction(action = RPCAction.superHumanAddXp)
    public static class SuperHumanAddXpResponse extends ResponseMessage {
        @MessageField(name = "sh")
        public ViewSuperHuman superHuman;

        @MessageField(name = "ok")
        public Boolean ok;
    }

    // 940004 SuperHumanAdvance
    @MessageAction(action = RPCAction.superHumanAdvance)
    public static class SuperHumanAdvanceRequest extends RequestMessage {
        @MessageField(name = "wty")
        public Integer wty;
    }

    @MessageAction(action = RPCAction.superHumanAdvance)
    public static class SuperHumanAdvanceResponse extends ResponseMessage {
        @MessageField(name = "sh")
        public ViewSuperHuman superHuman;

        @MessageField(name = "ok")
        public Boolean ok;
    }

    // 940005 SuperHumanSkillUpgrade
    @MessageAction(action = RPCAction.superHumanSkillUpgrade)
    public static class SuperHumanSkillUpgradeRequest extends RequestMessage {
        @MessageField(name = "wty")
        public Integer wty;

        @MessageField(name = "sk")
        public Integer skillGid;
    }

    @MessageAction(action = RPCAction.superHumanSkillUpgrade)
    public static class SuperHumanSkillUpgradeResponse extends ResponseMessage {
        @MessageField(name = "sh")
        public ViewSuperHuman superHuman;

        @MessageField(name = "ok")
        public Boolean ok;
    }

    // 940006 SuperHumanShare
    @MessageAction(action = RPCAction.superHumanShare)
    public static class SuperHumanShareRequest extends RequestMessage {
        @MessageField(name = "wty")
        public Integer wty;

        @MessageField(name = "ch")
        public Integer channel;
    }

    @MessageAction(action = RPCAction.superHumanShare)
    public static class SuperHumanShareResponse extends ResponseMessage {
        @MessageField(name = "sh")
        public ViewSuperHuman superHuman;

        @MessageField(name = "ok")
        public Boolean ok;
    }
}
