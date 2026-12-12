package com.camelgames.doomsdayserver.royalwar;

import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.RoyalWarConstantConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.royalwar.bean.RoyalWar;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.RamCache;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public class RoyalWarTickerManager {

    private static RamCache cache = new RamCache("RoyalWarTickerManager");

//    public static final long Interval5 = 5 * Time.Minute;

    public static void checkWar() {
        long now = Time.nowLong();
        RoyalWarConstantConf constantConf = ConfigManager.getInstance().getRoyalWarConstantConf();
        long time = constantConf.getNoticeTime() * Time.Second;
        for (RoyalWar war : RoyalWarDataManager.instance.getWarMap().values()) {
            Map<Integer, Long> begin = Maps.newHashMap();
            begin.put(1, war.getFight1S1() * Time.Second);
            begin.put(2, war.getFight2S1() * Time.Second);
            begin.put(3, war.getFight3S1() * Time.Second);
            for (Entry<Integer, Long> ent : begin.entrySet()) {
                if (ent.getValue() - time <= now && now <= ent.getValue()) {
                    addTickerStart(war.getId(), ent.getKey(), ent.getValue(), time);
                    addOfflineStart(war.getId(), ent.getKey());
                }

                if (ent.getValue() <= now && now <= ent.getValue() + time) {
                    addTickerFight(war.getId(), ent.getKey(), ent.getValue());
                }
            }

            Map<Integer, Long> end = Maps.newHashMap();
            end.put(1, war.getFight1S2() * Time.Second);
            end.put(2, war.getFight1S3() * Time.Second);
            end.put(3, war.getFight1End() * Time.Second);
            end.put(4, war.getFight2S2() * Time.Second);
            end.put(5, war.getFight2S3() * Time.Second);
            end.put(6, war.getFight2End() * Time.Second);
            end.put(7, war.getFight3S2() * Time.Second);
            end.put(8, war.getFight3S3() * Time.Second);
            end.put(9, war.getFight3End() * Time.Second);
            for (Entry<Integer, Long> ent : end.entrySet()) {
                if (ent.getValue() - time <= now && now <= ent.getValue()) {
                    addTickerEnd(war.getId(), ent.getKey(), ent.getValue(), time);
                }
            }
        }
    }

    private static void addTickerStart(long warId, int index, long time, long interval) {
        String key = "rw_ticker_start_" + warId + "_" + index + "_" + interval;
        Object obj = cache.get(key);
        if (obj == null) {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.RWStart.id();
            ticker.value1 = "" + interval;
            cache.set(key, true);
            KingdomWarService.instance.addTicker(ticker);
            LoggerService.debug("RoyalWarTickerManager add ticker addTickerStart warId {} index {} time {} interval {}", warId, index, time, interval);
        }
    }

    private static void addTickerEnd(long warId, int index, long time, long interval) {
        String key = "rw_ticker_end_" + warId + "_" + index + "_" + interval;
        Object obj = cache.get(key);
        if (obj == null) {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.RWEnd.id();
            ticker.value1 = "" + interval;
            cache.set(key, true);
            KingdomWarService.instance.addTicker(ticker);
            LoggerService.debug("RoyalWarTickerManager add ticker addTickerEnd warId {} index {} time {} interval {}", warId, index, time, interval);
        }
    }

    private static void addOfflineStart(long warId, int index) {
        String key = "rw_ticker_off_" + warId + "_" + index;
        Object obj = cache.get(key);
        if (obj == null) {
            List<Long> users = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
            for (long userId : users) {
                OfflineMsgService.instance.recordMessage(userId, NoticeType.RWStart, index);
            }
            cache.set(key, true);
        }
    }

    private static void addTickerFight(long warId, int index, long time) {
        String key = "rw_ticker_fight_" + warId + "_" + index;
        Object obj = cache.get(key);
        if (obj == null) {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.RWFight.id();
            cache.set(key, true);
            KingdomWarService.instance.addTicker(ticker);
            LoggerService.debug("RoyalWarTickerManager add ticker addTickerFight warId {} index {} time {}", warId, index, time);
        }
    }

}
