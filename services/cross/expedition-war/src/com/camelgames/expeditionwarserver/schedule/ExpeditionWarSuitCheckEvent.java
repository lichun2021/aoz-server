package com.camelgames.expeditionwarserver.schedule;

import java.util.List;
import java.util.Map;
import java.util.Set;

import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ExpeditionSuitConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarType;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagUser;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarSuit;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.service.ExpeditionSuitService;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUser;
import com.camelgames.expeditionwarserver.world.WorldExpeditionUserManager;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Sets;

public class ExpeditionWarSuitCheckEvent extends ExpeditionScheduleEvent {

    public ExpeditionWarSuitCheckEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (ExpeditionService.instance.isMinBattleServerId()) {
            JdbcDBTool dbTool = ExpeditionSuitService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();
            List<Long> existSeaonIdxs = dbTool.getJdbcTemplate().queryForList("select distinct season_idx from " + ExpeditionWarSuit.EntryTableName, Long.class);
            List<Map> finishSeaonIdxs = dbTool.getList("select season_idx, activity_id from " + ExpeditionWar.EntryTableName + " where war_type=" + ExpeditionWarType.Finals.id() + " and (war_status="
                    + ExpeditionWarStatus.WaitFinish.id() + " or war_status=" + ExpeditionWarStatus.Finish.id() + ")", new Object[] {});

            for (Map row : finishSeaonIdxs) {
                long seasonIdx = ((Number) row.get("season_idx")).longValue();
                long activityId = ((Number) row.get("activity_id")).longValue();
                if (existSeaonIdxs.contains(seasonIdx)) {
                    continue;
                }
                checkSuit(dbTool, seasonIdx, activityId);
            }
        }
    }

    private void checkSuit(JdbcDBTool dbTool, long seasonIdx, long activityId) {
        List<ExpeditionWar> wars = dbTool.queryList("select * from " + ExpeditionWar.EntryTableName + " where season_idx=" + seasonIdx + " and activity_id=" + activityId + " and war_type="
                + ExpeditionWarType.Finals.id(), ExpeditionWar.class, new Object[] {});
        if (wars.isEmpty()) {
            return;
        }
        ExpeditionWar finalWar = wars.get(0);
        if (finalWar.getWinServer() == 0) {
            return;
        }

        List<Map> thunderRows = dbTool.getList("select f.user_id as id, max(greatest(f.score1, f.score2, f.score3)) as sor from " + ExpeditionWarFlagUser.EntryTableName + " f "
                + " where f.season_idx=" + seasonIdx + " and f.activity_id=" + activityId + " group by f.user_id order by sor desc , f.user_id asc limit 100", new Object[] {});

        for (ExpeditionSuitConf conf : ConfigManager.getInstance().getExpeditionSuitConfMap().values()) {
            Set<Long> userIds = Sets.newHashSet();
            if (GlobalType.isThunderGodSuit(conf.getGid())) {
                for (int idx = 0; idx < thunderRows.size(); idx += 1) {
                    if (idx <= conf.getP1() - 1) {
                        long userId = ((Number) thunderRows.get(idx).get("id")).longValue();
                        userIds.add(userId);
                    }
                }
            } else if (GlobalType.isSunGodSuit(conf.getGid())) {
                createRealmSuit(seasonIdx, activityId, conf, finalWar.getWinServer());
            } else if (GlobalType.isThunderKnightSuit(conf.getGid())) {
                for (int idx = 0; idx < thunderRows.size(); idx += 1) {
                    if (conf.getP1() - 1 <= idx && idx <= conf.getP2() - 1) {
                        long userId = ((Number) thunderRows.get(idx).get("id")).longValue();
                        userIds.add(userId);
                    }
                }
            } else if (GlobalType.isSunKnightSuit(conf.getGid())) {
                List<Map> rows = dbTool.getList("select f.user_id as id, count(1) as c from " + ExpeditionWarFlagUser.EntryTableName + " f, " + ExpeditionUserInfo.EntryTableName
                        + " u where f.activity_id=" + activityId + " and f.season_idx=" + seasonIdx + " and f.score1+f.score2+f.score3>0 and f.user_id=u.id and u.server_id=" + finalWar.getWinServer()
                        + " group by f.user_id", new Object[] {});
                for (Map row : rows) {
                    long userId = ((Number) row.get("id")).longValue();
                    int cnt = ((Number) row.get("c")).intValue();
                    if (cnt >= conf.getP2()) {
                        userIds.add(userId);
                    }
                }
            }
            for (long userId : userIds) {
                createUserSuit(seasonIdx, activityId, conf, userId);
            }
        }
    }

    private void createRealmSuit(long seasonIdx, long activityId, ExpeditionSuitConf conf, int serverId) {
        ExpeditionWarSuit suit = new ExpeditionWarSuit();
        suit.setActivityId(activityId);
        suit.setSeasonIdx(seasonIdx);
        suit.setGid(conf.getGid());
        suit.setLevel(conf.getLevel());
        suit.setCount(conf.getCount());
        suit.setUserId(0);
        suit.setServerId(serverId);
        suit.setMailTip(0);
        ExpeditionSuitService.instance.createSuit(suit);
    }

    private void createUserSuit(long seasonIdx, long activityId, ExpeditionSuitConf conf, long userId) {
        WorldExpeditionUser user = WorldExpeditionUserManager.getInstance().getUserRead(userId);
        if (user == null) {
            return;
        }
        ExpeditionWarSuit suit = new ExpeditionWarSuit();
        suit.setActivityId(activityId);
        suit.setSeasonIdx(seasonIdx);
        suit.setGid(conf.getGid());
        suit.setLevel(conf.getLevel());
        suit.setCount(conf.getCount());
        suit.setUserId(user.getId());
        suit.setServerId(user.getServerId());
        suit.setMailTip(0);
        ExpeditionSuitService.instance.createSuit(suit);
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
