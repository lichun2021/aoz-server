package com.camelgames.doomsdayserver.crosskingdomwar;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.crosskingdomwar.bean.CrossKingdomWar;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.storage.RamCache;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class CrossKingdomWarTickerService {

    public static CrossKingdomWarTickerService instance = new CrossKingdomWarTickerService();

    private Map<Long, RamCache> warTickerMap = Maps.newConcurrentMap();

    public synchronized void checkWar() {
        CrossKingdomWar war = CrossKingdomWarService.instance.getCurrentWar();
        long now = Time.nowLong();
        if (war != null && war.getStartTime() - GlobalConf.instance.getKingdomCrossWarMoveCityTime() <= now && now <= war.getStartTime()) {
            if (war.getAttackServerId() == ConstantConfig.server_id) {
                addTicker(war.getId(), war.getDefendServerId());
                addOfflineMsg(war.getId(), war.getAttackAlliance());
            }
            if (war.getDefendServerId() == ConstantConfig.server_id) {
                addTicker(war.getId(), war.getAttackServerId());
                addOfflineMsg(war.getId(), war.getDefendAlliance());
            }
        }
    }

    public void addTicker(long warId, int enemySvrId) {
        RamCache cache = warTickerMap.get(warId);
        if (cache == null) {
            cache = new RamCache(CrossKingdomWarTickerService.class.getSimpleName() + "_" + warId);
            warTickerMap.put(warId, cache);
        }

        String key = "ticker_" + warId;
        Object obj = cache.get(key);
        if (obj == null) {
            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.CkWarStart.id();
            ticker.value1 = "" + enemySvrId;
            KingdomWarService.instance.addTicker(ticker);
            cache.set(key, true);
        }
    }

    public void addOfflineMsg(long warId, List<Long> allianceIds) {
        RamCache cache = warTickerMap.get(warId);
        if (cache == null) {
            cache = new RamCache(CrossKingdomWarTickerService.class.getSimpleName() + "_" + warId);
            warTickerMap.put(warId, cache);
        }

        String key = "offlinemsg_" + warId;
        Object obj = cache.get(key);
        if (obj == null) {
            for (long aid : allianceIds) {
                Set<Long> members = AllianceService.instance.getAllianceMemberIdList(aid);
                for (long userId : members) {
                    OfflineMsgService.instance.recordMessage(userId, NoticeType.CkWarStart, null);
                }
            }
            cache.set(key, true);
        }
    }

}
