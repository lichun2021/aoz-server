package com.camelgames.iconserver.service;

import java.util.HashMap;
import java.util.Map;

import com.camelgames.iconserver.Time;
import com.camelgames.iconserver.rpc.RequestContext;

public class RequestLogger {
    RequestContext context;

    public RequestLogger(RequestContext context) {
        this.context = context;
    }

    @SuppressWarnings({ "rawtypes", "unchecked" })
    public Map getSummaryData() {
        Map data = new HashMap();
        data.put("ts", Time.nowLong());
        if (context == null || context.getRpcMethod() == null) {
            data.put("mt", Thread.currentThread().getName());
        } else {
            data.put("tm", context.getTime());
            String ip = context.getIp();
            data.put("ip", ip);
            data.put("mt", context.getRpcMethod().getAction().toString());
            String inputStr = context.getRequest().toString();
            data.put("in", inputStr);
        }
        return data;
    }

}
