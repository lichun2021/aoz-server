package com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

/**
 * @Title: RPCOpenCell
 * @ClassName: com.camelgames.doomsdayserver.messagepack.messages.rpc.dungeonexplorer.RPCOpenCell.java
 * @Description: 查看并打开地格
 *
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date:  20-08-17
 */
public class RPCOpenCell {

    @MessageAction(action = RPCAction.openDungeonExplorerCell)
    public static class Request extends RequestMessage {
        @MessageField(name = "x", comments = "位于的格子的x")
        public Integer x;

        @MessageField(name = "y", comments = "位于的格子的y")
        public Integer y;
    }

    @MessageAction(action = RPCAction.openDungeonExplorerCell)
    public static class Response extends ResponseMessage {
    }

}
