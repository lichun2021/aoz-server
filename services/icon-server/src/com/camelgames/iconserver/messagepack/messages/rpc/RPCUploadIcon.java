package com.camelgames.iconserver.messagepack.messages.rpc;

import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.messages.internalrpc.BaseRequestMessage;
import com.camelgames.messages.internalrpc.BaseResponseMessage;
import com.camelgames.rpc.RPCAction;

public class RPCUploadIcon {

    @MessageAction(action = RPCAction.uploadIcon)
    public static class Request extends BaseRequestMessage {
        @MessageField(name = "uid")
        public long userId;
        @MessageField(name = "localPath")
        public String localPath;
        @MessageField(name = "fileUpload")
        public byte[] fileUpload;
        @MessageField(name = "content_type")
        public String contentType;
        @MessageField(name = "token")
        public String token;
    }

    @MessageAction(action = RPCAction.uploadIcon)
    public static class Response extends BaseResponseMessage {
        @MessageField(name = "img_id")
        public Long imageId;
    }

}
