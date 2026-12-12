package com.camelgames.nppaserver.schedule;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.doomsdayserver.nppa.NppaToken;
import com.camelgames.doomsdayserver.nppa.bean.NppaLog;
import com.camelgames.doomsdayserver.nppa.util.NppaHttp;
import com.camelgames.nppaserver.service.LoggerService;
import com.camelgames.nppaserver.service.NppaService;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;

public class CheckNppaLogEvent extends NppaScheduleEvent {

    private static final TypeReference<List<NppaToken>> NPPA_TOKEN_TYPE = new TypeReference<List<NppaToken>>() {
    };
    private static final int MAX_QPS = 10;
    private static final int MAX_NO = 10;

    private static AtomicLong tokenId = new AtomicLong();
    private static Map<Long, NppaToken> tokenMap = Maps.newConcurrentMap();
    
    private void consume(Entry<Integer, Collection<NppaToken>> ent) {
        List<NppaLog> nppas = Lists.newArrayList();

        int no = 1;
        for (NppaToken token : ent.getValue()) {
            int bt = token.onlineTime != null ? 1 : 0;

            int utcOT = token.onlineTime != null ? token.onlineTime : token.offlineTime;
            if (utcOT + 180 < Time.nowInt()) { // 涓夊垎閽熷墠鐨勬暟鎹笉鍙戠粰涓閮�
                continue;
            }

            NppaLog log = null;
            if (Strings.isNullOrEmpty(token.pi)) {
                log = NppaLog.di(token.userId, no, token.tokenId, bt, utcOT, token.di);
            } else {
                log = NppaLog.pi(token.userId, no, token.tokenId, bt, utcOT, token.pi);
            }
            NppaService.instance.createLog(log);

            nppas.add(log);

            no++;
        }
        if (nppas.isEmpty()) {
            return;
        }
        long now = Time.nowLong();
        String content = NppaLog.toNppaStr(nppas);
        String resp = "";
        try {
            resp = NppaHttp.sendLoginOut(content);
        } catch (Throwable e) {
            LoggerService.error("NppaHttp sendLoginOut error " + e.getMessage(), e);
        }
        LoggerService.debug("loginOut {} log count {} process time {}, resp={}, req={}", Thread.currentThread().getName(), no, Time.nowLong() - now, resp, content);
    }

    @Override
    public void exec() {
        Multimap<Integer, NppaToken> inOutMap = ArrayListMultimap.create();
        List<Long> tokenIds = Lists.newArrayList(tokenMap.keySet());
        for (int idx = 0; idx < tokenIds.size(); idx++) {
            if (idx < MAX_QPS * MAX_NO) {
                long tokenId = tokenIds.get(idx);
                NppaToken token = tokenMap.get(tokenId);
                inOutMap.put(idx / MAX_NO, token);
            } else {
                break;
            }
        }
        final CountDownLatch cdl = new CountDownLatch(inOutMap.asMap().size());
        for (final Entry<Integer, Collection<NppaToken>> ent : inOutMap.asMap().entrySet()) {
            Thread thread = new Thread(new Runnable() {
                @Override
                public void run() {
                    consume(ent);
                    cdl.countDown();
                }
            });
            thread.setName("Consume_thread_" + ent.getKey());
            thread.start();
        }
        try {
            cdl.await(1000, TimeUnit.MILLISECONDS);
        } catch (InterruptedException e) {
            LoggerService.error("CountDownLatch await error " + e.getMessage(), e);
        }
        for (Entry<Integer, Collection<NppaToken>> ent : inOutMap.asMap().entrySet()) {
            for (NppaToken token : ent.getValue()) {
                tokenMap.remove(token.sessionId);
            }
        }
        LoggerService.debug("CheckNppaLogEvent left token size : " + tokenMap.size());
    }

    public static void addTokenList(String tokenStr) {
        List<NppaToken> tokens = JSON.parseObject(tokenStr, NPPA_TOKEN_TYPE);
        for (NppaToken token : tokens) {
            token.sessionId = tokenId.getAndIncrement();
            tokenMap.put(token.sessionId, token);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
