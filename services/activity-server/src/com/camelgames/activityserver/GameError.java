package com.camelgames.activityserver;

import java.util.Map;

import com.camelgames.api.RPCError;

/**
 * 游戏报错，success false，回滚
 */
public class GameError extends RPCError {

    private static final long serialVersionUID = 5046502658206212270L;

    public GameError() {
        super();
    }

    public GameError(int code, String details) {
        super(code, details);
    }

    public GameError(int code, String details, Map data) {
        super(code, details, data);
    }

    public GameError(int code, Map data) {
        super(code, data);
    }

    public GameError(int code) {
        super(code);
    }

}
