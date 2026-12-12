package com.camelgames.doomsdayserver.messagepack.messages.rpc.safecode;

import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.safecode.ViewSafeCodeText;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCAction;

public class RPCDoSafeCodeOp {

    @MessageAction(action = RPCAction.doSafeCodeOp, comments = "角色安全锁操作")
    public static class Request extends RequestMessage {

        @MessageField(name = "o_t", comments = "1:查询 2:修改登陆密码,安全密码 3:验证登陆密码 4:打开或关闭登陆密码 5,使用和平守护8小时")
        public Integer opType;

        @MessageField(name = "oscs", comments = "老的安全密码")
        public String oldSafeCodeStr;

        @MessageField(name = "scid", comments = "设置密保问题")
        public Integer safeCodeId;

        @MessageField(name = "scs", comments = "设置密码密码")
        public String safeCodeStr;

        @MessageField(name = "lc", comments = "登陆密码")
        public String loginCodeStr;

    }

    @MessageAction(action = RPCAction.doSafeCodeOp)
    public static class Response extends ResponseMessage {

        @MessageField(name = "scid")
        public Integer safeCodeId; // 当前密保问题ID

        @MessageField(name = "texts")
        public List<ViewSafeCodeText> safeCodeList;

    }

}
