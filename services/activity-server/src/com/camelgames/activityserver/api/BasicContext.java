package com.camelgames.activityserver.api;

import java.util.HashMap;
import java.util.Map;

import com.camelgames.storage.Context;

//将context的共用功能提出来
//requestLog
//rewardLog
//
public class BasicContext {
    static protected ThreadLocal<Context> requestContextLocal = new ThreadLocal<Context>();
    
    static public Map getRequestLog() {
        if (!hasContext()) {
            Map data = new HashMap();
            data.put("mt", "null");
            return data;
        } else {
            return getCurrent().getLogData();
        }
    }

    static public Map getRewardLog() {
        return null;
    }

    static public boolean hasContext() {
        return getCurrent() != null;
    }

    static Context getCurrent() {
        return requestContextLocal.get();
    }

    static protected void setCurrent(Context context) {
        requestContextLocal.set(context);
    }

}
