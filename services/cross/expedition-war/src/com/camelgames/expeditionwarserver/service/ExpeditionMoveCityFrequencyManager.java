package com.camelgames.expeditionwarserver.service;

import java.util.concurrent.ConcurrentHashMap;

import com.camelgames.Assertion;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;

public class ExpeditionMoveCityFrequencyManager {

    private static ConcurrentHashMap<Long, Long> lastMoveTimeMap = new ConcurrentHashMap<Long, Long>();

    /**
     * 防止多个用户同一秒钟迁城到同一个点发生坐标覆盖
     */
    public static synchronized void checkFreq(long warId, long nodeId, long userId) {
        long k = warId * 100000 + nodeId;
        if (lastMoveTimeMap.containsKey(k)) {
            Assertion.isTrue(Time.nowLong() - lastMoveTimeMap.get(k) >= Time.Second * 3, RPCErrorType.ErrorFrequentOperation, "war %d user %d move to node %d too frequency", warId, userId, nodeId);
        }
        lastMoveTimeMap.put(k, Time.nowLong());
    }

}
