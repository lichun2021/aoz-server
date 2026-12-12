package com.camelgames.doomsdayserver;

import java.util.concurrent.ConcurrentMap;

import com.camelgames.Assertion;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class FrequentMessageLimit {

    public static FrequentMessageLimit instance = new FrequentMessageLimit();

    private ConcurrentMap<String, Long> lastTimeMap = Maps.newConcurrentMap();

    public void checkFreq(long userId, String methodName) {
        String key = methodName + "_" + userId;
        long now = Time.nowLong();
        long lastTime = 0;
        if (lastTimeMap.containsKey(key)) {
            lastTime = lastTimeMap.get(key);
        }
        Assertion.isTrue(lastTime + Time.Second * 10 <= now, RPCErrorType.ErrorDataError, "user %d method %s freq limit", userId, methodName);
        lastTimeMap.put(key, now);
    }

}
