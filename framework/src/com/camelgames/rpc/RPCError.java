package com.camelgames.rpc;

import org.apache.commons.lang.StringUtils;

import com.camelgames.messages.internalrpc.BaseResponseMessage;

public class RPCError extends RuntimeException {

    private static final long serialVersionUID = 1L;

    int code;
    String details;
    BaseResponseMessage responseMessage;

    protected RPCError(int code, String details) {
        this.code = code;
        this.details = details;
    }

    public int getCode() {
        return code;
    }

    public String getDetails() {
        return details;
    }

    public void setDetails(String details) {
        this.details = details;
    }

    @Override
    public String toString() {
        StringBuilder ret = new StringBuilder();
        ret.append("code:").append(code);
        if (!StringUtils.isEmpty(details)) {
            ret.append(" description:").append(details);
        }
        return ret.toString();
    }

    public RPCError clone() {
        return new RPCError(this.code, this.details);
    }

    public <T extends BaseResponseMessage> T getResponseMessage() {
        return (T) responseMessage;
    }

    public <T extends BaseResponseMessage> void setResponseMessage(T responseMessage) {
        this.responseMessage = responseMessage;
    }

}
