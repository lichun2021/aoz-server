package com.camelgames.expeditionwarserver.schedule;

import java.util.List;
import java.util.Map;

import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarType;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionStarManager;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionAlliInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionStar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionUserInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagSeason;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagServer;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagUser;
import com.google.common.collect.Lists;

public class ExpeditionStarEvent extends ExpeditionScheduleEvent {

    public ExpeditionStarEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (ExpeditionService.instance.isMinBattleServerId()) {
            JdbcDBTool dbTool = ExpeditionService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();
            for (int starId = 1; starId <= 1000; starId++) {
                ExpeditionStar star = ExpeditionService.instance.findExpeditionStar(starId);
                if (star == null) {
                    star = new ExpeditionStar();
                    star.setId(starId);
                    ExpeditionService.instance.createStar(star);
                }
            }
            List<ExpeditionWar> finalWars = dbTool.queryList("select * from " + ExpeditionWar.EntryTableName + " where war_type=" + ExpeditionWarType.Finals.id() + " and win_server>0",
                    ExpeditionWar.class, new Object[] {});
            for (ExpeditionWar finalWar : finalWars) {
                List<Integer> serverIds = dbTool.getJdbcTemplate().queryForList("select server_id from " + ExpeditionWarFlagSeason.EntryTableName + " where activity_id=" + finalWar.getActivityId(),
                        Integer.class);
                for (int serverId : serverIds) {
                    int starId = ExpeditionStarManager.getStarId(serverId);
                    ExpeditionStar star = ExpeditionService.instance.findExpeditionStar(starId);
                    if (star != null && star.getSeasonIdx() < finalWar.getSeasonIdx()) {
                        star.setSeasonIdx(finalWar.getSeasonIdx());
                        star.setActivityId(finalWar.getActivityId());
                        star.setWinServer(finalWar.getWinServer());
                        star.setStarName("");
                        star.setVertifyName("");
                        List<Map> winUserList = dbTool.getList("select f.user_id as id, max(greatest(f.score1, f.score2, f.score3)) as sor, u.server_id as svr from "
                                + ExpeditionWarFlagUser.EntryTableName + " f, " + ExpeditionUserInfo.EntryTableName + " u where u.id=f.user_id and f.activity_id=" + finalWar.getActivityId()
                                + " group by f.user_id order by sor desc , f.user_id asc limit 1", new Object[] {});
                        if (!winUserList.isEmpty()) {
                            for (Map row : winUserList) {
                                long userId = ((Number) row.get("id")).longValue();
                                ExpeditionUserInfo user = ExpeditionService.instance.findExpeditionUser(userId);
                                ViewUserSimple view = new ViewUserSimple();
                                view.id = user.getId();
                                view.name = user.getName();
                                view.icon = user.getSystemIcon();
                                view.customIcon = user.getCustomIcon();
                                view.allianceId = user.getAllianceId();
                                if (user.hasAlliance()) {
                                    ExpeditionAlliInfo alli = ExpeditionService.instance.findExpeditionAlli(user.getAllianceId());
                                    view.allianceShortName = alli.getShortName();
                                }
                                view.serverId = user.getServerId();
                                star.setWinUser(view);
                            }
                        }

                        List<Integer> top16 = Lists.newArrayList();
                        List<Map> top16List = dbTool.getList("select server_id as svr, sum(war_score) as min_score, sum(score1+score2+score3) as max_score from "
                                + ExpeditionWarFlagServer.EntryTableName + " where activity_id=" + finalWar.getActivityId() + " and war_type in (" + GameUtility.convertListToString(Lists.newArrayList(
                                        ExpeditionWarType.Preseason.id(), ExpeditionWarType.Semi.id(), ExpeditionWarType.Finals.id()))
                                + ") and no_use=false group by svr order by min_score desc, max_score desc, svr desc limit 16", new Object[] {});
                        for (Map row : top16List) {
                            top16.add(((Number) row.get("svr")).intValue());
                        }
                        star.setTop16(top16);
                        ExpeditionService.instance.updateStar(star);
                    }
                }
            }
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
