package com.camelgames.rpc;

public class RPCWarning extends RPCError {

    private static final long serialVersionUID = 1L;

    protected RPCWarning(int code, String details) {
        super(code, details);
    }

    @Override
    public RPCWarning clone() {
        return new RPCWarning(this.code, this.details);
    }

}