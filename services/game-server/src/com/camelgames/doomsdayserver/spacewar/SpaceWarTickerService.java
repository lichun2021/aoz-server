package com.camelgames.doomsdayserver.spacewar;

import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.schedule.FinishSpaceWarOfflineMsgEvent;
import com.camelgames.doomsdayserver.schedule.ScheduleEventManager;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.spacewar.bean.SpaceWar;
import com.camelgames.storage.RamCache;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class SpaceWarTickerService {

    public static SpaceWarTickerService instance = new SpaceWarTickerService();

    private Map<Long, RamCache> warTickerMap = Maps.newConcurrentMap();

    private static final int FINISH_PREVIEW_MINUTE = 10;
    public void checkWar() {
        long now = Time.nowLong();
        for (SpaceWar war : SpaceWarDataManager.instance.getWarMap().values()) {
            if (now - 5 * Time.Minute <= war.getStartTime() && war.getStartTime() <= now) {
                addStartTicker(war.getId(), war.getOtherSvr());
                addOfflineMsg(war.getId());
            } else if (now >= war.getStartTime() && now + FINISH_PREVIEW_MINUTE * Time.Minute > war.getFinishTime() && now < war.getFinishTime()) {
                addFinishTicker(war.getId(), war.getOtherSvr());
            }
        }
    }

    private void addFinishTicker(long warId, int enemySvrId) {
        RamCache cache = warTickerMap.get(warId);
        if (cache == null) {
            cache = new RamCache(SpaceWarTickerService.class.getSimpleName() + "_" + warId);
            warTickerMap.put(warId, cache);
        }
        String key = "ticker_" + warId + "_finish";
        Object obj = cache.get(key);
        if (obj == null) {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.STWarFinish.id();
            ticker.value1 = "" + enemySvrId;
            ticker.value2 = "" + (FINISH_PREVIEW_MINUTE * 60); //10分钟
            KingdomWarService.instance.addTicker(ticker);
            cache.set(key, true);
        }
    }

    private void addStartTicker(long warId, int enemySvrId) {
        RamCache cache = warTickerMap.get(warId);
        if (cache == null) {
            cache = new RamCache(SpaceWarTickerService.class.getSimpleName() + "_" + warId);
            warTickerMap.put(warId, cache);
        }
        String key = "ticker_" + warId;
        Object obj = cache.get(key);
        if (obj == null) {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.STWarStart.id();
            ticker.value1 = "" + enemySvrId;
            KingdomWarService.instance.addTicker(ticker);
            cache.set(key, true);
        }
    }

    private void addOfflineMsg(long warId) {
        RamCache cache = warTickerMap.get(warId);
        if (cache == null) {
            cache = new RamCache(SpaceWarTickerService.class.getSimpleName() + "_" + warId);
            warTickerMap.put(warId, cache);
        }
        String key = "offlinemsg_" + warId;
        Object obj = cache.get(key);
        if (obj == null) {
            List<Long> userIds = AccountService.instance.findSpaceWarOfflineMsgUsers();
            ScheduleEventManager.instance.submit(new FinishSpaceWarOfflineMsgEvent(0, userIds));
            cache.set(key, true);
        }
    }

}
