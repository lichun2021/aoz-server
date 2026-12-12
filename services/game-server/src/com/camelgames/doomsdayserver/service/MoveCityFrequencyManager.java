package com.camelgames.doomsdayserver.service;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.Assertion;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

public class MoveCityFrequencyManager {

    private static ConcurrentHashMap<Long, Long> lastMoveTimeMap = new ConcurrentHashMap<Long, Long>();

    /**
     * 防止多个用户同一秒钟迁城到同一个点发生坐标覆盖
     */
    public static synchronized void checkFreq(long nodeId, long userId) {
        if (lastMoveTimeMap.containsKey(nodeId)) {
            Assertion.isTrue(Time.nowLong() - lastMoveTimeMap.get(nodeId) >= Time.Second * 3, RPCErrorType.ErrorFrequentOperation, "user %d move to node %d too frequency", userId, nodeId);
        }
        lastMoveTimeMap.put(nodeId, Time.nowLong());
    }

}
