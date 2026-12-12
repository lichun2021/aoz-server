package com.camelgames.doomsdayserver.messagepack.messages.rpc;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.doomsdayserver.configs.AllianceBossHurtConf;
import com.camelgames.doomsdayserver.configs.AllianceBossRankRewardConf;
import com.camelgames.doomsdayserver.configs.AllianceBossUserRankRewardConf;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCGetAllianceBossRankConf {
    @MessageAction(action = RPCAction.getAllianceBossRankConf)
    public static class Request extends RequestMessage {
    }

    @MessageAction(action = RPCAction.getAllianceBossRankConf)
    public static class Response extends ResponseMessage {
        @MessageField(name = "cs")
        public List<AllianceBossUserRankRewardConf> userRankConfs = new ArrayList<AllianceBossUserRankRewardConf>();
        
        @MessageField(name = "acs")
        public List<AllianceBossRankRewardConf> allianceRankConfs = new ArrayList<AllianceBossRankRewardConf>();

        
        @MessageField(name = "al_h_cs")
        public List<AllianceBossHurtConf> hurtConfs = new ArrayList<AllianceBossHurtConf>();
    }

}
