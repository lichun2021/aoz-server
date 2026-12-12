package com.camelgames.doomsdayserver.expeditionwar.schedules;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarType;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDataManager;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionWarDbToolManager;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionServerInfoExt;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagServer;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.schedule.ScheduleEvent;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.tools.Time;
import com.google.common.collect.Sets;

public class ExpeditionWarBetTickEvent extends ScheduleEvent {

    private static Set<Long> betWarIds = Sets.newHashSet();

    @Override
    public void exec() {
        ExpeditionServerInfoExt infoExt = ExpeditionWarDataManager.instance.getInfoExt();
        if (infoExt == null || !infoExt.isOpenExpedition()) {
            return;
        }
        if (!Bootstrap.isStarted()) {
            return;
        }
        List<Map> resultMap = ExpeditionWarDbToolManager.instance.getReadDbTool().getList("select w.id as id, w.fight1 as f1, w.start_time, w.end_time from " + ExpeditionWar.EntryTableName + " w, "
                + ExpeditionWarFlagServer.EntryTableName + " s where w.id=s.war_id and s.server_id=? and s.no_use=false and w.war_type in (?, ?)", new Object[] { ConstantConfig.server_id,
                        ExpeditionWarType.Semi.id(), ExpeditionWarType.Finals.id() });
        for (Map row : resultMap) {
            long warId = ((Number) row.get("id")).longValue();
            long fight1 = ((Number) row.get("f1")).longValue();
            long startTime = ((Number) row.get("start_time")).longValue();
            long endTime = ((Number) row.get("end_time")).longValue();
            if (startTime <= Time.nowLong() && Time.nowLong() <= endTime && Time.nowLong() <= fight1 - GlobalConf.instance.getExpeditionWarBetTime() * Time.Second && !betWarIds.contains(warId)) {
                ViewTicker ticker = new ViewTicker();
                ticker.type = TickerNoticeType.EWBet.id();
                KingdomWarService.instance.addTicker(ticker);
                betWarIds.add(warId);
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
