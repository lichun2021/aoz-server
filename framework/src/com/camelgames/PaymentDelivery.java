package com.camelgames;

import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;

/** The standalone build is fail-closed. Sandbox nodes cannot opt into channel settlement. */
public final class PaymentDelivery {
    private PaymentDelivery() {}

    public static boolean external() {
        return "external".equals(System.getenv("AOZ_PAYMENT_MODE"))
                && !"sandbox".equalsIgnoreCase(System.getenv("AOZ_ENVIRONMENT"))
                && !Boolean.getBoolean("aoz.sandbox.pay");
    }

    public static boolean local() {
        return "sandbox".equals(System.getenv("AOZ_ENVIRONMENT")) && Boolean.getBoolean("aoz.sandbox.pay");
    }

    public static void requireExternal() {
        if (!external()) throw RPCExceptions.error(RPCErrorType.ErrorDataError,"External payments disabled");
    }

    public static void requireSource(String source) {
        if ("sandbox_test".equals(source)) {
            if (!local()) throw RPCExceptions.error(RPCErrorType.ErrorDataError,"Local purchases disabled");
        } else {
            requireExternal();
        }
    }
}
