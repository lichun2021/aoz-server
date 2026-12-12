package com.camelgames.doomsdayserver.valleywar;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

public class UseItemFrequencyManager {

    private static ConcurrentHashMap<Long, Long> lastUseTimeMap = new ConcurrentHashMap<Long, Long>();

    /**
     * 防止多人同时对一个点使用道具
     */
    public static synchronized void checkFreq(long allianceId, int nodeId, long userId) {
        long key = allianceId * 100 + nodeId;
        if (lastUseTimeMap.containsKey(key)) {
        	LoggerService.debug("UseItemFrequencyManager alliance:{},node:{}, lastTime:{}",allianceId,nodeId,lastUseTimeMap.get(key));
            Assertion.isTrue(Time.nowLong() - lastUseTimeMap.get(key) >= Time.Second * 3, RPCErrorType.ErrorFrequentOperation, "user %d use item  too frequency node %d", userId, nodeId);
        }
        lastUseTimeMap.put(key, Time.nowLong());
    }
}
