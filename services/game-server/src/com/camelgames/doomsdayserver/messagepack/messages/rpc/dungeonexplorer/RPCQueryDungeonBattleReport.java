package com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.dungeonexplorer.ViewDungeonExplorerBattleReport;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * @Title: RPCDungeonBattleReport
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCDungeonBattleReport.java
 * @Description: 地牢战报
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date: 20-11-10
 */
public class RPCQueryDungeonBattleReport {
    @MessageAction(action = RPCAction.getDungeonExplorerBattleReport)
    public static class Request extends RequestMessage {

    }

    @MessageAction(action = RPCAction.getDungeonExplorerBattleReport)
    public static class Response extends ResponseMessage {

        @MessageField(name = "r_l", comments = "战报列表")
        public List<ViewDungeonExplorerBattleReport> reportList;
    }

}
