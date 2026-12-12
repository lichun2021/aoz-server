package com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleRequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.AlliBattleResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ReportAllianceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleReplayLevelInfo;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.rpc.RPCAction;

public class RPCCrossWarReportInfo {

    @MessageAction(action = RPCAction.crossWarReportInfo)
    public static class Request extends AlliBattleRequestMessage {
        @MessageField(name = "rid")
        public Long reportId;

        @MessageField(name = "aid", client = false)
        public long allianceId;
    }

    @MessageAction(action = RPCAction.crossWarReportInfo)
    public static class Response extends AlliBattleResponseMessage {
        @MessageField(name = "info")
        public ReportAllianceInfo info;

        @MessageField(name = "users")
        public Map<Long, ViewUserSimple> users;

        @MessageField(name = "levels")
        public List<ViewAlliBattleReplayLevelInfo> levels;

        @MessageField(name = "frameTime")
        public Float frameTime;

        @MessageField(name = "tot")
        public Integer totalTime;

        @MessageField(name = "wt")
        public Integer warType; // 0跨服战,1联盟副本

        @MessageField(name = "inner_req", client = false)
        public RPCCrossWarReportInfo.Request innerReq;

    }

}
