package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliBattleShareReportSimple;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ReportAllianceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleReplayLevelInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCCrossWarShareReprotInfo {
    @MessageAction(action = RPCAction.crossWarShareReport)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "rid")
        public Long reportId;

        @MessageField(name = "w_t")
        public Boolean worldTopic;

        @MessageField(name = "um")
        public Boolean useMojo;

        @MessageField(name = "aid", client = false)
        public long allianceId;

        @Override
        public boolean isLog() {
            return false;
        }
    }

    @MessageAction(action = RPCAction.crossWarShareReport)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "info", client = false)
        public ReportAllianceInfo info;

        @MessageField(name = "users", client = false)
        public Map<Long, ViewUserSimple> users;

        @MessageField(name = "levels", client = false)
        public List<ViewAlliBattleReplayLevelInfo> levels;

        @MessageField(name = "frameTime", client = false)
        public Float frameTime;

        @MessageField(name = "tot", client = false)
        public Integer totalTime;

        @MessageField(name = "wt", client = false)
        public Integer warType; // 0跨服战,1联盟副本

        @MessageField(name = "inner_req", client = false)
        public RPCCrossWarShareReprotInfo.Request innerReq;

        @MessageField(name = "vcwrs", client = false)
        public ViewAlliBattleShareReportSimple extData;
    }
}
