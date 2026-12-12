package com.camelgames.doomsdayserver.service.kingdomwar;

import java.util.List;
import java.util.Set;

import com.camelgames.doomsdayserver.GameEnums.RankInfoType;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.bean.kingdomwar.KingdomWar;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.service.rank.RankUnit;
import com.camelgames.doomsdayserver.world.RankingManager;
import com.camelgames.storage.RamCache;
import com.camelgames.tools.Time;

public class KingdomWarTickerService {

    public static KingdomWarTickerService instance = new KingdomWarTickerService();

    private RamCache cache = new RamCache(KingdomWarTickerService.class.getSimpleName());

    private static int NoticeTime = (int) (10 * Time.Minute / Time.Second);

    public void checkWar() {
        KingdomWar war = KingdomWarService.instance.getWar();
        if (war == null)
            return;

        int now = Time.nowInt();
        if (war.getStartCrownFightTime() - NoticeTime <= now && now <= war.getStartCrownFightTime()) {
            String key = war.getStartCrownFightTime() + "_notice";
            Object obj = cache.get(key);
            if (obj == null) {
                List<RankUnit> top10 = RankingManager.instance.get(RankInfoType.AlliancePower).topN(GlobalConf.instance.getAlliVsAlliancePowerLimit());
                for (RankUnit ru : top10) {
                    Set<Long> members = AllianceService.instance.getAllianceMemberIdList(ru.getId());
                    for (long uid : members) {
                        OfflineMsgService.instance.recordMessage(uid, NoticeType.KWWarStart, null);
                    }
                }
                LoggerService.debug("kw_start_offlinemsg:" + war.getId());
                cache.set(key, true);
            }
        }
    }

}
