package com.camelgames.expeditionwarserver.schedule;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.BattleChatCate;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.battlechat.BattleChatService;
import com.camelgames.doomsdayserver.battlechat.BattleChatType;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTopic;
import com.camelgames.doomsdayserver.battlechat.bean.BattleChatTopicContentText;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarStatus;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarType;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagSeason;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagServer;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.expeditionwarserver.service.ExpeditionService;
import com.camelgames.expeditionwarserver.service.ExpeditionWarFlagService;
import com.camelgames.expeditionwarserver.world.WorldExpeditionWarManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;

public class ExpeditionWarMatchEvent extends ExpeditionScheduleEvent {

    public ExpeditionWarMatchEvent() {
        super(0);
    }

    @Override
    public void exec() {
        if (ExpeditionService.instance.isMinBattleServerId()) {
            JdbcDBTool dbTool = ExpeditionService.instance.getStorageManager().getMysqlStorageProvider().getDbTool();
            List<Map> seasonIdxs = dbTool.getList("select season_idx, activity_id from " + ExpeditionWar.EntryTableName, new Object[] {});
            Map<Long, Long> seasonActMap = Maps.newHashMap();
            for (Map row : seasonIdxs) {
                long seasonIdx = ((Number) row.get("season_idx")).longValue();
                long activityId = ((Number) row.get("activity_id")).longValue();
                seasonActMap.put(seasonIdx, activityId);
            }
            for (Entry<Long, Long> ent : seasonActMap.entrySet()) {
                matchSemi(dbTool, ent.getKey(), ent.getValue());
                matchFinal(dbTool, ent.getKey(), ent.getValue());
            }
        }
    }

    /**
     * 半决赛每个小组匹配机制 1.根据预赛排名情况，将16个王国分成四梯队 ·梯队1：预赛排名1，2，3，4 ·梯队2：预赛排名5，6，7，8
     * ·梯队3：预赛排名9，10，11，12 ·梯度4：预赛排名13，14，15，16
     * 2.系统随机从每个梯队中抽取1个王国，四个梯队每次抽取1次，构成1个匹配结果 3.根据步骤2，循环3次后形成最终匹配情况
     */
    public void matchSemi(JdbcDBTool dbTool, long seasonIdx, long activityId) {
        int semiCount = dbTool.getJdbcTemplate().queryForInt("select count(1) from " + ExpeditionWarFlagServer.EntryTableName + " where season_idx=" + seasonIdx + " and war_type="
                + ExpeditionWarType.Semi.id() + " and activity_id=" + activityId);
        if (semiCount > 0) {
            return;
        }
        List<Integer> fightStatus = Lists.newArrayList(ExpeditionWarStatus.Wait1.id(), ExpeditionWarStatus.Fight1.id(), ExpeditionWarStatus.Wait2.id(), ExpeditionWarStatus.Fight2.id(),
                ExpeditionWarStatus.Wait3.id(), ExpeditionWarStatus.Fight3.id());
        int fightCount = dbTool.getJdbcTemplate().queryForInt("select count(1) from " + ExpeditionWar.EntryTableName + " where season_idx=" + seasonIdx + " and war_type=" + ExpeditionWarType.Preseason
                .id() + " and war_status in (" + GameUtility.convertListToString(fightStatus) + ")" + " and activity_id=" + activityId);
        if (fightCount > 0) {
            return;
        }
        int semiWarNum = dbTool.getJdbcTemplate().queryForInt("select count(1) from " + ExpeditionWar.EntryTableName + " where season_idx=" + seasonIdx + " and war_type=" + ExpeditionWarType.Semi.id()
                + " and activity_id=" + activityId);
        if (semiWarNum == 0) {
            return;
        }
        List<Integer> topSvrs = Lists.newArrayList();
        dbTool.getJdbcTemplate().query("select server_id, sum(war_score) totalWarScore, sum(score1+score2+score3) totalScore from "
                        + ExpeditionWarFlagServer.EntryTableName + " where season_idx=" + seasonIdx + " and war_type=" +
                        ExpeditionWarType.Preseason.id() + " and activity_id=" + activityId +
                        " group by server_id order by totalWarScore desc, totalScore desc limit " + 4 * semiWarNum,
                new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    try {
                        int serverId = rs.getInt("server_id");
                        topSvrs.add(serverId);
                    } catch (Exception exp) {
                        LoggerService.error("load white_list_word error.", exp);
                    }
                }
                return null;
            }
        });
        if (topSvrs.size() > 0 && topSvrs.size() % 4 == 0) {
            List<Integer> noUseSvrs = dbTool.getJdbcTemplate().queryForList("select server_id from " + ExpeditionWarFlagSeason.EntryTableName + " where season_idx=" + seasonIdx + " and activity_id="
                    + activityId, Integer.class);
            noUseSvrs.removeAll(topSvrs);

            Multimap<Integer, Integer> groupMap = ArrayListMultimap.create();
            for (int i = 0; i < topSvrs.size(); i += 4) {
                groupMap.put(i, topSvrs.get(i));
                groupMap.put(i, topSvrs.get(i + 1));
                groupMap.put(i, topSvrs.get(i + 2));
                groupMap.put(i, topSvrs.get(i + 3));
            }

            List<ExpeditionWar> wars = ExpeditionService.instance.findExpeditionWarList(activityId, seasonIdx, ExpeditionWarType.Semi);
            for (int idx = 0; idx < wars.size(); idx++) {
                ExpeditionWar war = wars.get(idx);
                List<Integer> svrs = Lists.newArrayList();
                List<Integer> removeList = Lists.newArrayList();
                for (Entry<Integer, Collection<Integer>> ent : groupMap.asMap().entrySet()) {
                    RandomElementFactory<Integer> fac = new RandomElementFactory();
                    for (int c : ent.getValue()) {
                        fac.add(c, 100);
                    }
                    int svr = fac.get();
                    svrs.add(svr);
                    removeList.add(ent.getKey());
                    removeList.add(svr);
                }
                for (int i = 0; i < removeList.size(); i += 2) {
                    groupMap.remove(removeList.get(i), removeList.get(i + 1));
                }
                for (int serverId : svrs) {
                    ExpeditionWarFlagService.instance.tryCreateFlagServer(war, serverId, false);
                }

                if (idx == 0) {
                    for (int serverId : noUseSvrs) {
                        ExpeditionWarFlagService.instance.tryCreateFlagServer(war, serverId, true);
                    }
                }
                WorldExpeditionWarManager.getInstance().refreshWar(war.getId());
                ExpeditionService.instance.syncWar(war);
            }
          //跨服聊天16强
            StringBuilder sb = new StringBuilder();
            for (int svrId : topSvrs) {
            	String s = ExpeditionService.instance.getKingdomStr(svrId);
            	if(!StringUtil.isNullOrTrimEmpty(s)) {
            		sb.append(s + ",");
            	}
            }
            long chatWarId = activityId * 100000L + seasonIdx;
            long chatBattleId = chatWarId * 10000 + BattleChatType.ExpeditionWar.id();
//            BattleChatTopicContentText topicContent = ExpeditionService.instance.createTopicContextText(IdEnum.get(GameLanguage.class, GameLanguage.en_US.id()), sb.toString());
            BattleChatTopic topic = new BattleChatTopic();
            topic.setBattleId(chatBattleId);
            topic.setWarId(chatWarId);
            topic.setWarType(BattleChatType.ExpeditionWar);
            ViewUserSimple viewUser = new ViewUserSimple();
            viewUser.id = UserInfo.ADMIN_USER;
            viewUser.name = "admin";
            topic.setCreateUser(viewUser);
            topic.setTextId(-1);
            topic.setDefaultText("");
            topic.setEwServers(seasonIdx, sb.toString());
            topic.setCate(BattleChatCate.ExpeditionTop16.id());
            ExpeditionService.instance.createTopic(topic);
        }
    }

    public void matchFinal(JdbcDBTool dbTool, long seasonIdx, long activityId) {
        int count = dbTool.getJdbcTemplate().queryForInt("select count(1) from " + ExpeditionWarFlagServer.EntryTableName + " where season_idx=" + seasonIdx + " and war_type="
                + ExpeditionWarType.Finals.id() + " and activity_id=" + activityId);
        if (count > 0) {
            return;
        }
        List<Integer> fightStatus = Lists.newArrayList(ExpeditionWarStatus.Wait1.id(), ExpeditionWarStatus.Fight1.id(), ExpeditionWarStatus.Wait2.id(), ExpeditionWarStatus.Fight2.id(),
                ExpeditionWarStatus.Wait3.id(), ExpeditionWarStatus.Fight3.id());
        int fightCount = dbTool.getJdbcTemplate().queryForInt("select count(1) from " + ExpeditionWar.EntryTableName + " where season_idx=" + seasonIdx + " and war_type=" + ExpeditionWarType.Semi.id()
                + " and war_status in (" + GameUtility.convertListToString(fightStatus) + ")" + " and activity_id=" + activityId);
        if (fightCount > 0) {
            return;
        }
        List<Integer> topSvrs = Lists.newArrayList();
        dbTool.getJdbcTemplate().query("select server_id, sum(war_score) totalWarScore, sum(score1+score2+score3) totalScore from "
                        + ExpeditionWarFlagServer.EntryTableName + " where season_idx="
                        + seasonIdx + " and war_type=" + ExpeditionWarType.Semi.id() + " and activity_id=" + activityId
                        + " group by server_id order by totalWarScore desc, totalScore desc limit 4",
                new Object[] {}, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        while (rs.next()) {
                            try {
                                int serverId = rs.getInt("server_id");
                                topSvrs.add(serverId);
                            } catch (Exception exp) {
                                LoggerService.error("load white_list_word error.", exp);
                            }
                        }
                        return null;
                    }
                });


        if (topSvrs.size() > 0 && topSvrs.size() % 4 == 0) {
            List<Integer> noUseSvrs = dbTool.getJdbcTemplate().queryForList("select server_id from " + ExpeditionWarFlagSeason.EntryTableName + " where season_idx=" + seasonIdx + " and activity_id="
                    + activityId, Integer.class);
            noUseSvrs.removeAll(topSvrs);

            List<ExpeditionWar> wars = ExpeditionService.instance.findExpeditionWarList(activityId, seasonIdx, ExpeditionWarType.Finals);
            for (int idx = 0; idx < wars.size(); idx++) {
                ExpeditionWar war = wars.get(idx);
                if (idx == 0) {
                    for (int serverId : topSvrs) {
                        ExpeditionWarFlagService.instance.tryCreateFlagServer(war, serverId, false);
                    }
                    for (int serverId : noUseSvrs) {
                        ExpeditionWarFlagService.instance.tryCreateFlagServer(war, serverId, true);
                    }
                }
                WorldExpeditionWarManager.getInstance().refreshWar(war.getId());
                ExpeditionService.instance.syncWar(war);
            }
            
          //跨服聊天4强
            StringBuilder sb = new StringBuilder();
            for (int svrId : topSvrs) {
                sb.append(ExpeditionService.instance.getKingdomStr(svrId) + ",");
            }
            
            long chatWarId = activityId * 100000L + seasonIdx;
            long chatBattleId = chatWarId * 10000 + BattleChatType.ExpeditionWar.id();
            
//            BattleChatTopicContentText topicContent = ExpeditionService.instance.createTopicContextText(IdEnum.get(GameLanguage.class, GameLanguage.en_US.id()), sb.toString());
            BattleChatTopic topic = new BattleChatTopic();
            topic.setBattleId(chatBattleId);
            topic.setWarId(chatWarId);
            topic.setWarType(BattleChatType.ExpeditionWar);
            ViewUserSimple viewUser = new ViewUserSimple();
            viewUser.id = UserInfo.ADMIN_USER;
            viewUser.name = "admin";
            topic.setCreateUser(viewUser);
            topic.setTextId(-1);
            topic.setDefaultText("");
            topic.setEwServers(seasonIdx, sb.toString());
            topic.setCate(BattleChatCate.ExpeditionTop4.id());
            ExpeditionService.instance.createTopic(topic);
        }
    }

    @Override
    public String getId() {
        return this.getClass().getSimpleName();
    }

}
