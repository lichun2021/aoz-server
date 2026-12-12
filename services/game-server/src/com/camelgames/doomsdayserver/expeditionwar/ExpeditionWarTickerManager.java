package com.camelgames.doomsdayserver.expeditionwar;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.doomsdayserver.GameEnums.TickerNoticeType;
import com.camelgames.doomsdayserver.ServerEnums.NoticeType;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarType;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionServerInfoExt;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagServer;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewTicker;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.OfflineMsgService;
import com.camelgames.doomsdayserver.service.kingdomwar.KingdomWarService;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.storage.RamCache;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class ExpeditionWarTickerManager {

    private static RamCache cache = new RamCache("ExpeditionWarTickerManager");

    public static void checkWar() {
        ExpeditionServerInfoExt infoExt = ExpeditionWarDataManager.instance.getInfoExt();
        if (infoExt == null || !infoExt.isOpenExpedition())
            return;
        List<Map> resultMap = ExpeditionWarDbToolManager.instance.getReadDbTool().getList("select w.id as id, w.war_type as wt, w.fight1 as f1, w.fight2 as f2, w.fight3 as f3 from "
                + ExpeditionWar.EntryTableName + " w, " + ExpeditionWarFlagServer.EntryTableName + " s where w.id=s.war_id and s.server_id=? and s.no_use=false and w.fight1-?<? and ?<w.fight3_end+?",
                new Object[] { ConstantConfig.server_id, Time.Hour, Time.nowLong(), Time.nowLong(), Time.Hour });
        for (Map row : resultMap) {
            long warId = ((Number) row.get("id")).longValue();
            long fight1 = ((Number) row.get("f1")).longValue();
            long fight2 = ((Number) row.get("f2")).longValue();
            long fight3 = ((Number) row.get("f3")).longValue();
            int warType = ((Number) row.get("wt")).intValue();

            checkPrepareStart(warId, 1, fight1);
            checkPrepareStart(warId, 2, fight2);
            checkPrepareStart(warId, 3, fight3);

            checkStartFight(warId, TickerNoticeType.EWStart, 1, fight1, 0);
            checkStartFight(warId, TickerNoticeType.EWStart, 2, fight2, 0);
            checkStartFight(warId, TickerNoticeType.EWStart, 3, fight3, 0);
            checkStartFight(warId, TickerNoticeType.EWFight5, 1, fight1, 5);
            checkStartFight(warId, TickerNoticeType.EWFight5, 2, fight2, 5);
            checkStartFight(warId, TickerNoticeType.EWFight5, 3, fight3, 5);
            checkStartFight(warId, TickerNoticeType.EWFight10, 1, fight1, 10);
            checkStartFight(warId, TickerNoticeType.EWFight10, 2, fight2, 10);
            checkStartFight(warId, TickerNoticeType.EWFight10, 3, fight3, 10);

            List<Integer> leftMinutes = Lists.newArrayList(60, 30, 10);
            for (int leftMinute : leftMinutes) {
                checkEndFight(warId, TickerNoticeType.EWWillEnd, 1, fight1 + GlobalConf.instance.getExpeditionWarFightTime() * Time.Second, leftMinute);
                checkEndFight(warId, TickerNoticeType.EWWillEnd, 2, fight2 + GlobalConf.instance.getExpeditionWarFightTime() * Time.Second, leftMinute);
                checkEndFight(warId, TickerNoticeType.EWWillEnd, 3, fight3 + GlobalConf.instance.getExpeditionWarFightTime() * Time.Second, leftMinute);
            }
        }
    }

    private static void checkPrepareStart(long warId, int battleIdx, long time) {
        if (time - 15 * Time.Minute <= Time.nowLong() && Time.nowLong() <= time) {
            String key = warId + "_" + TickerNoticeType.EWPrepareStart.name() + "_" + battleIdx;
            Object obj = cache.get(key);
            if (obj != null) {
                return;
            }
            cache.set(key, true);

            List<Long> users = WorldUserManager.getInstance().getAllOnlineLocalUserIdList();
            for (long userId : users) {
                OfflineMsgService.instance.recordMessage(userId, NoticeType.CkWarStart, null);
            }

            ViewTicker ticker = new ViewTicker();
            ticker.type = TickerNoticeType.EWPrepareStart.id();
            ticker.value1 = "" + battleIdx;
            ticker.value2 = "" + 15;
            KingdomWarService.instance.addTicker(ticker);
        }
    }

    private static void checkStartFight(long warId, TickerNoticeType type, int battleIdx, long fightTime, int startMinute) {
        if (fightTime + startMinute * Time.Minute - Time.Minute <= Time.nowLong() && Time.nowLong() <= fightTime + startMinute * Time.Minute) {
            String key = warId + "_" + type.name() + "_" + battleIdx;
            Object obj = cache.get(key);
            if (obj == null) {
                cache.set(key, true);

                ViewTicker ticker = new ViewTicker();
                ticker.type = type.id();
                KingdomWarService.instance.addTicker(ticker);
            }
        }
    }

    private static void checkEndFight(long warId, TickerNoticeType type, int battleIdx, long endTime, long leftMinute) {
        if (endTime - leftMinute * Time.Minute - Time.Minute <= Time.nowLong() && Time.nowLong() <= endTime - leftMinute * Time.Minute) {
            String key = warId + "_" + type.name() + "_" + battleIdx + "_" + leftMinute;
            Object obj = cache.get(key);
            if (obj == null) {
                cache.set(key, true);

                List<Integer> orders = Lists.newArrayList();
                String sql = "select server_id,sum(score1+score2+score3) totalscore from " + ExpeditionWarFlagServer.EntryTableName
                        + " where war_id=" + warId + " and no_use=false order by totalscore desc, server_id asc";
                ExpeditionWarDbToolManager.instance.getReadDbTool().getJdbcTemplate().query(sql,new Object[] {}, new ResultSetExtractor() {
                            @Override
                            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                                while (rs.next()) {
                                    try {
                                        int serverId = rs.getInt("server_id");
                                        orders.add(serverId);
                                    } catch (Exception exp) {
                                        LoggerService.error("load checkEndFight error.", exp);
                                    }
                                }
                                return null;
                            }
                        });

                if (!orders.contains(ConstantConfig.server_id)) {
                    return;
                }
                int rank = orders.indexOf(ConstantConfig.server_id) + 1;

                ViewTicker ticker = new ViewTicker();
                ticker.type = type.id();
                ticker.value1 = "" + leftMinute;
                ticker.value2 = "" + rank;
                KingdomWarService.instance.addTicker(ticker);
            }
        }
    }

}
