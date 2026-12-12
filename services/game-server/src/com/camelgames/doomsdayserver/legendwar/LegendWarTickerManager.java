package com.camelgames.doomsdayserver.legendwar;

import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.storage.RamCache;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.legendwar.bean.LegendWar;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class LegendWarTickerManager {

    private static RamCache cache = new RamCache("LegendWarTickerManager");

    public static final long Interval5 = 5 * Time.Minute;
    public static final long Interval10 = 10 * Time.Minute;
    public static final long Interval30 = 30 * Time.Minute;
    public static final long Interval60 = 60 * Time.Minute;

    public static void checkWar() {
        long now = Time.nowLong();
        for (LegendWar war : LegendWarDataManager.instance.getWarMap().values()) {
            Map<Integer, Long> begin = Maps.newHashMap();
            begin.put(1, war.getFight1() * Time.Second);
            begin.put(2, war.getFight2() * Time.Second);
            begin.put(3, war.getFight3() * Time.Second);
            begin.put(4, war.getFight4() * Time.Second);
            for (Entry<Integer, Long> ent : begin.entrySet()) {
                if (ent.getValue() - Interval5 <= now && now <= ent.getValue()) {
                    addTickerStart(war.getId(), ent.getKey(), Interval5 / Time.Minute);
                    addOfflineStart(war.getId(), ent.getKey());
                }

                if (ent.getValue() - Interval10 <= now && now <= ent.getValue()) {
                    addTickerStart(war.getId(), ent.getKey(), Interval10 / Time.Minute);
                }

                if (ent.getValue() + Interval30 <= now && now <= ent.getValue() + Interval30 + Interval5) {
                    addTickerFight(war.getId(), ent.getKey(), Interval60 / Time.Minute);
                }

                if (ent.getValue() + Interval60 <= now && now <= ent.getValue() + Interval60 + Interval5) {
                    addTickerFight(war.getId(), ent.getKey(), Interval30 / Time.Minute);
                }
            }

            Map<Integer, Long> end = Maps.newHashMap();
            end.put(1, war.getFight1End() * Time.Second);
            end.put(2, war.getFight2End() * Time.Second);
            end.put(3, war.getFight3End() * Time.Second);
            end.put(4, war.getFight4End() * Time.Second);
            for (Entry<Integer, Long> ent : end.entrySet()) {
                if (ent.getValue() - Interval5 <= now && now <= ent.getValue()) {
                    addTickerEnd(war.getId(), ent.getKey(), Interval5 / Time.Minute);
                }
                if (ent.getValue() - Interval10 <= now && now <= ent.getValue()) {
                    addTickerEnd(war.getId(), ent.getKey(), Interval10 / Time.Minute);
                }
            }
        }
    }

    private static void addTickerStart(long warId, int index, long interval) {
        String key = "lw_ticker_start_" + warId + "_" + index + "_" + interval;
        Object obj = cache.get(key);
        if (obj == null) {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.LegendWarStart.id();
            ticker.value1 = "" + index;
            ticker.value2 = "" + interval;
            cache.set(key, true);
            KingdomWarService.instance.addTicker(ticker);
        }
    }

    private static void addTickerEnd(long warId, int index, long interval) {
        String key = "lw_ticker_end_" + warId + "_" + index + "_" + interval;
        Object obj = cache.get(key);
        if (obj == null) {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.LegendWarEnd.id();
            ticker.value1 = "" + index;
            ticker.value2 = "" + interval;
            cache.set(key, true);
            KingdomWarService.instance.addTicker(ticker);
        }
    }

    private static void addOfflineStart(long warId, int index) {
        String key = "lw_ticker_off_" + warId + "_" + index;
        Object obj = cache.get(key);
        if (obj == null) {
            List<Long> users = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
            for (long userId : users) {
                OfflineMsgService.instance.recordMessage(userId, NoticeType.LWStart, index);
            }
            cache.set(key, true);
        }
    }

    private static void addTickerFight(long warId, int index, long interval) {
        String key = "lw_ticker_fight_" + warId + "_" + index + "_" + interval;
        Object obj = cache.get(key);
        if (obj == null) {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.LegendWarFight.id();
            ticker.value1 = "" + index;
            ticker.value2 = "" + interval;
            ticker.value3 = "" + LegendWarDbToolManager.instance.findTickerRank(warId, index);
            cache.set(key, true);
            KingdomWarService.instance.addTicker(ticker);
        }
    }

}
