package com.camelgames.doomsdayserver.expeditionwar;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.ExpeditionSuitConf;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionServerConfig;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionServerInfo;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionServerInfoExt;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionStar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWar;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarBet;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagAlliance;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagSeason;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagServer;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarFlagUser;
import com.camelgames.doomsdayserver.expeditionwar.bean.ExpeditionWarSuit;
import com.camelgames.doomsdayserver.expeditionwar.schedules.ExpeditionWarSuitMailEvent;
import com.camelgames.doomsdayserver.log.RewardLog;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class ExpeditionWarDbToolManager {

    public static ExpeditionWarDbToolManager instance = new ExpeditionWarDbToolManager();

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public List<ExpeditionServerInfo> findAllExpeditionServerInfoList() {
        return this.getReadDbTool().queryList("select * from " + ExpeditionServerInfo.EntryTableName, ExpeditionServerInfo.class, new Object[] {});
    }

    public ExpeditionServerInfoExt findExpeditionServerInfoExt() {
        return this.getReadDbTool().get(ExpeditionServerInfoExt.class, ConstantConfig.server_id);
    }

    public List<ExpeditionWar> findAllExpeditionWarList() {
        return this.getReadDbTool().queryList("select a.* from " + ExpeditionWar.EntryTableName + " a, " + ExpeditionWarFlagServer.EntryTableName + " b where b.server_id=? and a.id=b.war_id;",
                ExpeditionWar.class, new Object[] { ConstantConfig.server_id });
    }

    public List<ExpeditionStar> findAllExpeditionStarList() {
        return this.getReadDbTool().queryList("select * from " + ExpeditionStar.EntryTableName, ExpeditionStar.class, new Object[] {});
    }

    public List<ExpeditionServerConfig> findAllExpeditionServerConfigList() {
        return this.getReadDbTool().queryList("select * from " + ExpeditionServerConfig.EntryTableName + " where status=1", ExpeditionServerConfig.class, new Object[] {});
    }

    public List<ExpeditionWarFlagSeason> findSeasonStartFlagList() {
        return this.getReadDbTool().queryList("select * from " + ExpeditionWarFlagSeason.EntryTableName + " where server_id=? and start_tip=0", ExpeditionWarFlagSeason.class, new Object[] {
                ConstantConfig.server_id });
    }

    public List<ExpeditionWarFlagServer> findExpeditionWarFlagServerList() {
        return this.getReadDbTool().queryList("select * from " + ExpeditionWarFlagServer.EntryTableName + " where server_id=?", ExpeditionWarFlagServer.class, new Object[] {
                ConstantConfig.server_id });
    }

    public void updateSeasonFlag(ExpeditionWarFlagSeason flag) {
        this.getWriteDbTool().update(flag);
    }

    public void updateServerFlag(ExpeditionWarFlagServer flag, String name) {
        this.getWriteDbTool().update(flag);

        try {
            RewardLog log = new RewardLog(flag.getWarScore(), flag.getServerId(), 0, name);
            log.setLogName("log_expedition_war_flag_server");
            RequestContext.addRewardLog(0, log);
        } catch (Exception e) {
            LoggerService.error("add log_expedition_war_flag_server log error");
        }
    }

    public void updateBetFlag(ExpeditionWarBet bet) {
        this.getWriteDbTool().update(bet);
    }

    public void updateAlliFlag(ExpeditionWarFlagAlliance flag) {
        this.getWriteDbTool().update(flag);
    }

    public List<Integer> findMathSuccSvrIds(long warId) {
        return this.getReadDbTool().getJdbcTemplate().queryForList("select server_id from " + ExpeditionWarFlagServer.EntryTableName + " where war_id=" + warId + " and no_use=0", Integer.class);
    }

    public List<ExpeditionWarFlagServer> findFlagServerList(String sql) {
        return this.getWriteDbTool().queryList(sql, ExpeditionWarFlagServer.class, new Object[] {});
    }

    public List<ExpeditionWarFlagAlliance> findFlagAlliList(String sql) {
        return this.getReadDbTool().queryList(sql, ExpeditionWarFlagAlliance.class, new Object[] {});
    }

    public Map<Long, Long> findUserScoreByWarIdAndBattleIdx(long warId, int battleIdx) {
        Map<Long, Long> map = Maps.newHashMap();
        List<Map> rows = this.getReadDbTool().getList("select user_id as u, score" + battleIdx + " as s from " + ExpeditionWarFlagUser.EntryTableName + " where war_id=" + warId, new Object[] {});
        for (Map row : rows) {
            long userId = ((Number) row.get("u")).longValue();
            long score = ((Number) row.get("s")).longValue();
            map.put(userId, score);
        }
        return map;
    }

    public List<Integer> findServerOrderByWarScore(long warId) {
        List<Integer> servers = Lists.newArrayList();
        String sql = "select server_id,(score1+score2+score3) totalscore from " + ExpeditionWarFlagServer.EntryTableName + " where war_id=" + warId + " order by totalscore desc";
        this.getReadDbTool().getJdbcTemplate().query(sql, new Object[] {}, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    try {
                        int serverId = rs.getInt("server_id");
                        servers.add(serverId);
                    } catch (Exception exp) {
                        LoggerService.error("load findServerOrderByWarScore error.", exp);
                    }
                }
                return null;
            }
        });
        return servers;
    }

    public List<Long> getJoinUserByWarId(long warId) {
        return this.getReadDbTool().getJdbcTemplate().queryForList("select user_id from " + ExpeditionWarFlagUser.EntryTableName + " where war_id=" + warId + " and server_id="
                + ConstantConfig.server_id, Long.class);
    }

    public List<Integer> findValidServerByWarIds(long actId, long seasonIdx) {
        List<Long> warIds = this.getReadDbTool().getJdbcTemplate().queryForList("select id from " + ExpeditionWar.EntryTableName + " where activity_id=" + actId + " and season_idx=" + seasonIdx,
                Long.class);
        return warIds.isEmpty() ? Lists.newArrayList()
                : this.getReadDbTool().getJdbcTemplate().queryForList("select distinct server_id from " + ExpeditionWarFlagServer.EntryTableName + " where war_id in (" + GameUtility
                .convertListToString(warIds) + " )", Integer.class);
    }
    
    
    public List<ExpeditionWarSuit> findSuits() {
        return this.getReadDbTool().queryList("select * from " + ExpeditionWarSuit.EntryTableName + " where server_id=" + ConstantConfig.server_id + " and server_id=" + ConstantConfig.server_id
                + " and mail_tip=0", ExpeditionWarSuit.class, new Object[] {});
    }

    public void updateSuit(ExpeditionWarSuit suit) {
        this.getWriteDbTool().update(suit);
    }

    public void setKingSuit(long kingId) {
        if (ConstantConfig.server_id == 0) {
            return;
        }
        List<Integer> gids = Lists.newArrayList();
        for (ExpeditionSuitConf conf : ConfigManager.getInstance().getExpeditionSuitConfMap().values()) {
            if (GlobalType.isSunGodSuit(conf.getGid())) {
                gids.add(conf.getGid());
            }
        }
        if (gids.isEmpty()) {
            return;
        }
        List<ExpeditionWarSuit> suits = this.getReadDbTool().queryList("select * from " + ExpeditionWarSuit.EntryTableName + " where gid in (" + GameUtility.convertListToString(gids)
                + ") and server_id=" + ConstantConfig.server_id + " and mail_tip=0", ExpeditionWarSuit.class, new Object[] {});
        if (suits.isEmpty()) {
            return;
        }
        ExpeditionWarSuit suit = suits.get(0);
        suit.setUserId(kingId);
        suit.setMailTip(1);
        this.updateSuit(suit);

        ExpeditionWarSuitMailEvent.sendSuitMail(suit);
    }
    
    public ExpeditionWarFlagUser findExpeditionWarFlagUser(long userId, long warId) {
        List<ExpeditionWarFlagUser> list = this.getWriteDbTool().queryList("select * from " + ExpeditionWarFlagUser.EntryTableName + " where user_id=? and war_id=?", ExpeditionWarFlagUser.class, new Object[] {
                userId, warId });
        return list.isEmpty() ? null : list.get(0);
    }
    
    public void updateUserFlag(ExpeditionWarFlagUser flag) {
        this.getWriteDbTool().update(flag);
    }
    
    //*************测试工具*****************
    
    public ExpeditionWar findWar(long warId) {
    	List<ExpeditionWar> list =  this.getWriteDbTool().queryList("select * from " + ExpeditionWar.EntryTableName +" where id =?",ExpeditionWar.class,new Object[] { warId });
    	return list.get(0);
    }
    public void updateWar(ExpeditionWar war) {
        this.getWriteDbTool().update(war);
    }
    //查找一个赛季所有小组赛war
    public List<ExpeditionWar> findPreWarListBySeason(long season) {
        return this.getWriteDbTool().queryList("select * from " + ExpeditionWar.EntryTableName + " where season_idx =? and war_type = 0",
                ExpeditionWar.class, new Object[] { season });
    }
    
  //查找一个赛季所有半决赛war
    public List<ExpeditionWar> findSemiWarListBySeason(long season) {
        return this.getWriteDbTool().queryList("select * from " + ExpeditionWar.EntryTableName + " where season_idx =? and war_type = 1",
                ExpeditionWar.class, new Object[] { season });
    }
    
    public ExpeditionWarFlagServer findFlagServerByWarIdAndServerId(long warId,int serverId) {
    	List<ExpeditionWarFlagServer> list =  this.getWriteDbTool().queryList("select * from " + ExpeditionWarFlagServer.EntryTableName +" where war_id =? and server_id=?",ExpeditionWarFlagServer.class,new Object[] { warId,serverId });
    	return list.get(0);
    }
    //*****************测试工具************************


}
