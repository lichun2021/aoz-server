package com.camelgames.survialwarserver.service;

import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class SurvivalFrequenter {

    public static Map<String, Long> map = Maps.newConcurrentMap();

    public static void checkFreq(long userId, String msgName) {
        String key = "user_id_" + userId + "_msg_" + msgName;
        long lastTime = map.containsKey(key) ? map.get(key) : 0;
        Assertion.isTrue(Time.nowLong() - lastTime >= Time.Second * 1, RPCErrorType.ErrorFrequentOperation, "user %d too freq", userId);
        map.put(key, Time.nowLong());
    }

}
