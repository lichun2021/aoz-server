package com.camelgames.expeditionwarserver.schedule;

import java.util.List;
import java.util.Map;

import com.camelgames.expeditionwarserver.service.ExpeditionBetService;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarType;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarBet;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class ExpeditionWarBetEvent extends ExpeditionScheduleEvent {

    public ExpeditionWarBetEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (ExpeditionService.instance.isMinBattleServerId()) {
            JdbcDBTool dbTool = ExpeditionBetService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();
            List<Map> resultItems = dbTool.getList("select id , win_server from " + ExpeditionWar.EntryTableName + " where war_type in (" + GameUtility.convertListToString(Lists.newArrayList(
                    ExpeditionWarType.Semi.id(), ExpeditionWarType.Finals.id())) + ") and win_server>0 and fight3_end<=" + (Time.nowLong() + Time.Minute), new Object[] {});
            for (Map resultItem : resultItems) {
                long warId = ((Number) resultItem.get("id")).longValue();
                int winServer = ((Number) resultItem.get("win_server")).intValue();
                List<ExpeditionWarBet> bets = dbTool.queryList("select * from " + ExpeditionWarBet.EntryTableName + " where war_id=" + warId + " and win_server=0", ExpeditionWarBet.class,
                        new Object[] {});
                if (bets.isEmpty()) {
                    continue;
                }
                double win = 0d;
                double lose = 0d;
                for (ExpeditionWarBet bet : bets) {
                    if (bet.getWinServer() == winServer) {
                        win += bet.getBetMojo();
                    } else {
                        lose += bet.getBetMojo();
                    }
                }
                for (ExpeditionWarBet bet : bets) {
                    if (bet.getBetServer() == winServer) {
                        int retMojo = (int) Math.ceil(Math.min(

                                bet.getBetMojo() + bet.getBetMojo() * GlobalConf.instance.getExpeditionWarBetRatio1() + bet.getBetMojo() * lose * GlobalConf.instance.getExpeditionWarBetRatio2() / win,

                                bet.getBetMojo() * GlobalConf.instance.getExpeditionWarBetRatio3()));
                        bet.setRetMojo(retMojo);
                    }
                    bet.setWinServer(winServer);
                    ExpeditionBetService.instance.updateBet(bet);
                }
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
