package com.camelgames;

import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;

public class Assertion {

    // ------ 抛出UnknownException
    public static void isNull(Object obj, String pattern, Object... msg) {
        if (obj != null)
            throw new UnknownException(String.format(pattern, msg));
    }

    public static void notNull(Object obj, String pattern, Object... msg) {
        if (obj == null)
            throw new UnknownException(String.format(pattern, msg));
    }

    public static void isTrue(boolean expression, String pattern, Object... msg) {
        if (!expression)
            throw new UnknownException(String.format(pattern, msg));
    }

    public static void isFalse(boolean expression, String pattern, Object... msg) {
        if (expression)
            throw new UnknownException(String.format(pattern, msg));
    }

    // ------ 抛出RPCError
    public static void isNull(Object obj, RPCErrorType err, String format, Object... objs) {
        if (obj != null)
            throw RPCExceptions.error(err, format, objs);
    }

    public static void notNull(Object obj, RPCErrorType err, String format, Object... objs) {
        if (obj == null)
            throw RPCExceptions.error(err, format, objs);
    }

    public static void isTrue(boolean expression, RPCErrorType err, String format, Object... objs) {
        if (!expression)
            throw RPCExceptions.error(err, format, objs);
    }

    public static void isFalse(boolean expression, RPCErrorType err, String format, Object... objs) {
        if (expression)
            throw RPCExceptions.error(err, format, objs);
    }

    public static void unknown() throws Exception {
        throw RPCExceptions.unknow();
    }

}
