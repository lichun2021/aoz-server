package com.camelgames.rpc;

import org.apache.commons.lang.StringUtils;

import com.camelgames.UnknownException;



public class RPCExceptions {

    public static RPCError error(RPCErrorType err, String format, Object... objs) {
        String details = "";
        if (!StringUtils.isEmpty(format))
            details = String.format(format, objs);
        return new RPCError(err.id(), details);
    }

    public static RPCError error(RPCErrorType err) {
        return error(err, "");
    }

    public static RPCWarning warning(RPCErrorType err, String format, Object... objs) {
        String details = "";
        if (!StringUtils.isEmpty(format))
            details = String.format(format, objs);
        return new RPCWarning(err.id(), details);
    }

    public static RPCWarning warning(RPCErrorType err) {
        return warning(err, "");
    }

    public static UnknownException unknow() {
        return new UnknownException();
    }

    public static UnknownException unknow(Exception e) {
        return new UnknownException(e);
    }

    public static UnknownException unknow(String format, Object... objs) {
        String details = "";
        if (!StringUtils.isEmpty(format))
            details = String.format(format, objs);
        return new UnknownException(details);
    }

}
