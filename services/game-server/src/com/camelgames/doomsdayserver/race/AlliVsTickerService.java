package com.camelgames.doomsdayserver.race;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.GameEnums.AlliRaceWarStatus;
import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.race.bean.AlliVs;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OfflineMsgPushManager;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.storage.RamCache;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

public class AlliVsTickerService {

    public static AlliVsTickerService instance = new AlliVsTickerService();

    private Map<Long, RamCache> warTickerMap = Maps.newConcurrentMap();

    private static long NoticeTime = 10 * Time.Minute;

    public void checkWar() {
        Map<Long, AlliVs> wars = AlliVsDataManager.instance.getAllivsMap();
        for (AlliVs war : wars.values()) {
            checkWar(war);
        }
        OfflineMsgPushManager.checkWar();
    }

    public synchronized void checkWar(AlliVs war) {
        if (!war.getServers().contains(ConstantConfig.server_id) || war.inCancelStage())
            return;

        long now = Time.nowLong();
        if (now >= war.getApplyTime() && now <= war.getApplyTime() + NoticeTime) {
            trySendTicker(war, AlliRaceWarStatus.Apply, TickerNoticeType.ChampionStart, war.getWarIndex(), 1);
            trySendNotice(war, AlliRaceWarStatus.Apply);
        }

        // 32强战斗结束后10分钟,16强战斗开启前10分钟各推一次
        if (now >= war.getFight32Time() + AlliVs.FightDuration && now <= war.getFight32Time() + AlliVs.FightDuration + NoticeTime) {
            trySendTicker(war, AlliRaceWarStatus.Fight16, TickerNoticeType.ChampionMatch, 3, 1);
        }
        if (now >= war.getFight16Time() - NoticeTime && now <= war.getFight16Time()) {
            trySendTicker(war, AlliRaceWarStatus.Fight16, TickerNoticeType.ChampionMatch, 3, 2);
        }

        // 16强战斗结束后10分钟,8强战斗开启前10分钟各推一次
        if (now >= war.getFight16Time() + AlliVs.FightDuration && now <= war.getFight16Time() + AlliVs.FightDuration + NoticeTime) {
            trySendTicker(war, AlliRaceWarStatus.Fight8, TickerNoticeType.ChampionMatch, 4, 1);
        }
        if (now >= war.getFight8Time() - NoticeTime && now <= war.getFight8Time()) {
            trySendTicker(war, AlliRaceWarStatus.Fight8, TickerNoticeType.ChampionMatch, 4, 2);
        }

        // 8强战斗结束后10分钟,4强战斗开启前10分钟各推一次
        if (now >= war.getFight8Time() + AlliVs.FightDuration && now <= war.getFight8Time() + AlliVs.FightDuration + NoticeTime) {
            trySendTicker(war, AlliRaceWarStatus.Fight4, TickerNoticeType.ChampionMatch, 5, 1);
        }
        if (now >= war.getFight4Time() - NoticeTime && now <= war.getFight4Time()) {
            trySendTicker(war, AlliRaceWarStatus.Fight4, TickerNoticeType.ChampionMatch, 5, 2);
        }

        // 4强战斗结束后10分钟,2强战斗开启前10分钟各推一次
        if (now >= war.getFight4Time() + AlliVs.FightDuration && now <= war.getFight4Time() + AlliVs.FightDuration + NoticeTime) {
            trySendTicker(war, AlliRaceWarStatus.Fight2, TickerNoticeType.ChampionMatch, 6, 1);
        }
        if (now >= war.getFight2Time() - NoticeTime && now <= war.getFight2Time()) {
            trySendTicker(war, AlliRaceWarStatus.Fight2, TickerNoticeType.ChampionMatch, 6, 2);
        }

        // 2强战斗结束后10分钟,1强战斗开启前10分钟各推一次
        if (now >= war.getFight2Time() + AlliVs.FightDuration && now <= war.getFight2Time() + AlliVs.FightDuration + NoticeTime) {
            trySendTicker(war, AlliRaceWarStatus.Fight1, TickerNoticeType.ChampionMatch, 7, 1);
        }
        if (now >= war.getFight1Time() - NoticeTime && now <= war.getFight1Time()) {
            trySendTicker(war, AlliRaceWarStatus.Fight1, TickerNoticeType.ChampionMatch, 7, 2);
        }

        if (now >= war.getFinishedTime() && now <= war.getFinishedTime() + NoticeTime) {
            trySendTicker(war, AlliRaceWarStatus.Finished, TickerNoticeType.ChampionEnd, war.getWarIndex(), 1);
        }
    }

    /**
     * <String Name="champion_matchName_3" Value="小组赛第1轮" />
     * <String Name="champion_matchName_4" Value="小组赛第2轮" />
     * <String Name="champion_matchName_5" Value="小组赛第3轮" />
     * <String Name="champion_matchName_6" Value="半决赛" />
     * <String Name="champion_matchName_7" Value="总决赛" />
     * 
     * value1 :3,4,5,6,7
     */
    private synchronized void trySendTicker(AlliVs war, AlliRaceWarStatus status, TickerNoticeType type, int value1, int keyIndex) {
        RamCache cache = warTickerMap.get(war.getId());
        if (cache == null) {
            cache = new RamCache(AlliVsTickerService.class.getSimpleName() + "_" + war.getId());
            warTickerMap.put(war.getId(), cache);
        }

        String key = war.getId() + "_" + status.name() + "_ticker" + keyIndex;
        Object obj = cache.get(key);
        if (obj == null) {
            ViewTicker ticker = new ViewTicker();
            ticker.type = type.id();
            ticker.value1 = String.valueOf(value1);
            ticker.value2 = war.getWinStr();
            KingdomWarService.instance.addTicker(ticker);

            LoggerService.debug("allivs_ticker:" + type.name() + "  " + value1 + "  " + war.getWinStr());

            cache.set(key, true);
        }
    }

    private synchronized void trySendNotice(AlliVs war, AlliRaceWarStatus status) {
        RamCache cache = warTickerMap.get(war.getId());
        if (cache == null) {
            cache = new RamCache(AlliVsTickerService.class.getSimpleName() + "_" + war.getId());
            warTickerMap.put(war.getId(), cache);
        }

        String key = war.getId() + "_" + status.name() + "_notice";
        Object obj = cache.get(key);
        if (obj == null) {
            List<RankUnit> top10 = RankingManager.instance.get(RankInfoType.AlliancePower).topN(GlobalConf.instance.getAlliVsAlliancePowerLimit());
            for (RankUnit ru : top10) {
                Set<Long> members = AllianceService.instance.getAllianceMemberIdList(ru.getId());
                for (long uid : members) {
                    OfflineMsgService.instance.recordMessage(uid, NoticeType.AlliVsOpen, null);
                }
            }
            LoggerService.debug("allivs_notice:" + war.getId());
            cache.set(key, true);
        }
    }

}
