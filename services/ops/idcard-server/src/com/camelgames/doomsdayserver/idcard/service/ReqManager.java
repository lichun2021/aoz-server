package com.camelgames.doomsdayserver.idcard.service;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicLong;

import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class ReqManager {
    private static AtomicLong reqId = new AtomicLong(1000);

    private static Map<Long, Req> reqMap = Maps.newConcurrentMap();

    public static void addReq(long userId, String name, String cardNumber) {
        Req req = new Req();
        req.requestId = reqId.incrementAndGet();
        req.userId = userId;
        req.name = name;
        req.cardNumber = cardNumber;
        req.requestTime = Time.nowLong();

        reqMap.put(req.requestId, req);
    }

    public static String getAlertString() {
        Map<String, Integer> map = Maps.newHashMap();

        List<Long> requestIds = Lists.newArrayList(reqMap.keySet());
        for (long reqId : requestIds) {
            Req req = reqMap.get(reqId);
            if (req == null || req.isExpire()) {
                reqMap.remove(reqId);
            } else {
                int reqCnt = map.getOrDefault(req.getKey(), 0) + 1;
                map.put(req.getKey(), reqCnt);
            }
        }

        StringBuilder sb = new StringBuilder();
        for (Entry<String, Integer> ent : map.entrySet()) {
            if (ent.getValue() >= 10) {
                sb.append(ent.getKey() + "," + ent.getValue() + ";");
            }
        }
        return sb.toString();
    }

    private static class Req {

        private long requestId;
        private long requestTime;
        private long userId;
        private String name;
        private String cardNumber;

        public String getKey() {
            return this.userId + "_" + this.name + "_" + this.cardNumber;
        }

        public boolean isExpire() {
            return this.requestTime + 5 * Time.Minute < Time.nowLong();
        }

    }
}
