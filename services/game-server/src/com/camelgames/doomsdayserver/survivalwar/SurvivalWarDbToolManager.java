package com.camelgames.doomsdayserver.survivalwar;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankAlliInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankUserInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalActServer;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAlliInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalServerConfig;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWar;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarAirdrop;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarAlliLadder;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarAllianceRecord;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagAlli;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagTask;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagUser;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarInspire;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarUserLadder;
import com.camelgames.doomsdayserver.survivalwar.bean.gamedb.SurvivalActState;
import com.camelgames.doomsdayserver.survivalwar.view.ViewSWAllianceRecord;
import com.camelgames.doomsdayserver.world.WorldAlliance;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.ApplicationBeanFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import org.apache.commons.lang.StringUtils;
import org.springframework.dao.DataAccessException;
import org.springframework.jdbc.core.ResultSetExtractor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;

public class SurvivalWarDbToolManager {

    public static SurvivalWarDbToolManager instance = new SurvivalWarDbToolManager();

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

//    public SurvivalAlliInfo findAlli(long allianceId) {
//        return this.getReadDbTool().get(SurvivalAlliInfo.class, allianceId);
//    }
//
    
//
//    public List<SurvivalServerInfo> findAllServer() {
//        return this.getReadDbTool().queryList("select * from " + SurvivalServerInfo.EntryTableName, SurvivalServerInfo.class, new Object[] {});
//    }
//
  
//
//    /**
//     * 加载本周前后两周的数据
//     */
//    public List<SurvivalWarRegisterAlli> findSurvivalWarRegisterAlliList() {
//        long weekStart = SurvivalWarTimeManager.getCurMonday(Time.nowLong());
//        List<Long> weekStarts = Lists.newArrayList(weekStart - Time.Week * 2, weekStart - Time.Week, weekStart, weekStart + Time.Week, weekStart + Time.Week * 2);
//        return this.getReadDbTool().queryList("select * from " + SurvivalWarRegisterAlli.EntryTableName + " where server_id=? and week_start in (" + GameUtility.convertListToString(weekStarts) + ")",
//                SurvivalWarRegisterAlli.class, new Object[] { ConstantConfig.server_id });
//    }
//
//    public List<SurvivalWarFlagAct> findSurvivalWarActList() {
//        return this.getReadDbTool().queryList("select * from " + SurvivalWarFlagAct.EntryTableName + " where server_id=" + ConstantConfig.server_id, SurvivalWarFlagAct.class, new Object[] {});
//    }
//
   
//
//    public SurvivalWarFlagUser findSurvivalWarFlagUser(long userId, long warId) {
//        List<SurvivalWarFlagUser> list = this.getReadDbTool().queryList("select * from " + SurvivalWarFlagUser.EntryTableName + " where user_id=? and war_id=?", SurvivalWarFlagUser.class, new Object[] {
//                userId, warId });
//        return list.isEmpty() ? null : list.get(0);
//    }
//
//    public List<SurvivalWarFlagTask> findSurvivalWarFlagTaskList(long userId, long warId) {
//        return this.getReadDbTool().queryList("select * from " + SurvivalWarFlagTask.EntryTableName + " where user_id=? and war_id=? order by max asc", SurvivalWarFlagTask.class, new Object[] { userId,
//                warId });
//    }
//
//    public SurvivalWarRegisterAlli findSurvivalWarRegisterAlli(long warTime, long allianceId) {
//        List<SurvivalWarRegisterAlli> list = this.getReadDbTool().queryList("select * from " + SurvivalWarRegisterAlli.EntryTableName + " where war_time=? and alliance_id=?",
//                SurvivalWarRegisterAlli.class, new Object[] { warTime, allianceId });
//        return list.isEmpty() ? null : list.get(0);
//    }
//
//    public List<SurvivalWarFlagAct> findRegTickMailList() {
//        return this.getReadDbTool().queryList("select * from " + SurvivalWarFlagAct.EntryTableName + " where server_id=? and reg=0", SurvivalWarFlagAct.class, new Object[] { ConstantConfig.server_id });
//    }
//
//    public List<SurvivalWarRegisterAlli> findMatchMailList() {
//        return this.getReadDbTool().queryList("select * from " + SurvivalWarRegisterAlli.EntryTableName + " where server_id=? and reg_status in (?,?)", SurvivalWarRegisterAlli.class, new Object[] {
//                ConstantConfig.server_id, SurvivalWarRegister.MatchFail.id(), SurvivalWarRegister.MatchSuccess.id() });
//    }
//
//    public Map<Long, SurvivalAlliInfo> findAlliMap(Collection<Long> allianceIds) {
//        Map<Long, SurvivalAlliInfo> map = Maps.newHashMap();
//        if (!allianceIds.isEmpty()) {
//            List<SurvivalAlliInfo> list = this.getReadDbTool().queryList("select * from " + SurvivalAlliInfo.EntryTableName + " where id in (" + GameUtility.convertListToString(allianceIds) + ")",
//                    SurvivalAlliInfo.class, new Object[] {});
//            for (SurvivalAlliInfo l : list) {
//                map.put(l.getId(), l);
//            }
//        }
//        return map;
//    }
//
//    public Map<Long, SurvivalUserInfo> findUserMap(Collection<Long> userIds) {
//        Map<Long, SurvivalUserInfo> map = Maps.newHashMap();
//        if (!userIds.isEmpty()) {
//            List<SurvivalUserInfo> list = this.getReadDbTool().queryList("select * from " + SurvivalUserInfo.EntryTableName + " where id in (" + GameUtility.convertListToString(userIds) + ")",
//                    SurvivalUserInfo.class, new Object[] {});
//            for (SurvivalUserInfo l : list) {
//                map.put(l.getId(), l);
//            }
//        }
//        return map;
//    }
//

    public Map<Long, Long> getWarStartTime(List<Long> warId) {
        return (Map<Long, Long>) this.getReadDbTool().getJdbcTemplate().query("select id, start_time from " + SurvivalWar.EntryTableName + " where id in (" + GameUtility.convertListToString(warId) + ")"
                , new Object[] {}, new ResultSetExtractor() {
                    @Override
                    public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                        Map<Long, Long> res = new HashMap<>();
                        while (rs.next()) {
                            long id = rs.getLong("id");
                            long startTime = rs.getLong("start_time");
                            res.put(id, startTime);
                        }
                        return res;
                    }
                });
    }

    public List<SurvivalWarFlagAlli> findPreFightMailList() {
        return this.getReadDbTool().queryList("select * from " + SurvivalWarFlagAlli.EntryTableName + " where server_id=? and pre_fight_mail=0", SurvivalWarFlagAlli.class, new Object[] {
                ConstantConfig.server_id });
    }
//
    public List<SurvivalWarFlagAlli> findFightMailList() {
        return this.getReadDbTool().queryList("select * from " + SurvivalWarFlagAlli.EntryTableName + " where server_id=? and fight_mail=0 ", SurvivalWarFlagAlli.class, new Object[] {
                ConstantConfig.server_id });
    }

    public List<SurvivalWarFlagAlli> findMatchMailList() {
        return this.getReadDbTool().queryList("select * from " + SurvivalWarFlagAlli.EntryTableName + " where server_id=? and match_mail=0", SurvivalWarFlagAlli.class,
                new Object[] { ConstantConfig.server_id });
    }
//
//    public void update(SurvivalWarRegisterAlli reg) {
//        this.getWriteDbTool().update(reg);
//    }
//
    public void updatePreFightMail(SurvivalWarFlagAlli flag) {
        this.getWriteDbTool().executeUpdate("update " + SurvivalWarFlagAlli.EntryTableName + " set pre_fight_mail=" + flag.getPreFightMail() + " where id=" + flag.getId(), new Object[] {});
    }

    public void updateFightMail(SurvivalWarFlagAlli flag) {
        this.getWriteDbTool().executeUpdate("update " + SurvivalWarFlagAlli.EntryTableName + " set fight_mail=" + flag.getFightMail() + " where id=" + flag.getId(), new Object[] {});
    }

    public void updateMatchMail(SurvivalWarFlagAlli flag) {
        this.getWriteDbTool().executeUpdate("update " + SurvivalWarFlagAlli.EntryTableName + " set match_mail=" + flag.getMatchMail() + " where id=" + flag.getId(),
                new Object[] {});
    }

    public void updateRankMail(SurvivalWarFlagAlli flag) {
        this.getWriteDbTool().executeUpdate("update " + SurvivalWarFlagAlli.EntryTableName + " set rank_mail=" + flag.getRankMail() + " where id=" + flag.getId(), new Object[] {});
    }
    
    public void updateAlliLadderMail(SurvivalWarAlliLadder ladder) {
        this.getWriteDbTool().executeUpdate("update " + SurvivalWarAlliLadder.EntryTableName + " set reward_time=" + ladder.getRewardTime() + " where id=" + ladder.getId(), new Object[] {});
    }
    
    public void updateUserLadderMail(SurvivalWarUserLadder ladder) {
        this.getWriteDbTool().executeUpdate("update " + SurvivalWarUserLadder.EntryTableName + " set reward_time=" + ladder.getRewardTime() + " where id=" + ladder.getId(), new Object[] {});
    }
//
//    public void update(SurvivalWarFlagTask flag) {
//        this.getWriteDbTool().update(flag);
//    }
//
    public List<SurvivalWarFlagAlli> findWarAlliRanks(long warId) {
        List<SurvivalWarFlagAlli> flags = SurvivalWarDbToolManager.instance.getReadDbTool().queryList("select * from " + SurvivalWarFlagAlli.EntryTableName + " where war_id=?", SurvivalWarFlagAlli.class,
                new Object[] { warId });
        SurvivalWarSorter.doAlliSort(flags);
        return flags;
    }
//
//    public void create(SurvivalServerInfo info) {
//        this.getWriteDbTool().save(info);
//    }
//
//    public void update(SurvivalServerInfo info) {
//        this.getWriteDbTool().update(info);
//    }
//
//    public SurvivalServerInfo findServerInfo(int serverId) {
//        List<SurvivalServerInfo> infos = this.getReadDbTool().queryList("select * from " + SurvivalServerInfo.EntryTableName + " where id=" + serverId, SurvivalServerInfo.class, new Object[] {});
//        return infos.isEmpty() ? null : infos.get(0);
//    }
//
//    public void update(SurvivalWarLadder ladder) {
//        this.getWriteDbTool().update(ladder);
//    }
//
//    public SurvivalWarLadder findLadderByConfId(long allianceId, long confId) {
//        List<SurvivalWarLadder> list = Lists.newArrayList();
//        if (allianceId != AllianceInfo.NO_ALLIANCE) {
//            list = this.getReadDbTool().queryList("select * from " + SurvivalWarLadder.EntryTableName + " where alliance_id=? and conf_id=?", SurvivalWarLadder.class, new Object[] { allianceId,
//                    confId });
//        }
//        return list.isEmpty() ? null : list.get(0);
//    }
//
//    public List<SurvivalWarLadder> findReudeLadderList() {
//        return this.getReadDbTool().queryList("select * from " + SurvivalWarLadder.EntryTableName + " where server_id=? and reduce_stat=1", SurvivalWarLadder.class, new Object[] {
//                ConstantConfig.server_id });
//    }
//
//    public void updateRegField(SurvivalWarFlagAct flag) {
//        this.getWriteDbTool().executeUpdate("update " + SurvivalWarFlagAct.EntryTableName + " set reg=1 where id=" + flag.getId(), new Object[] {});
//    }
//
//    public void updateReduceField(SurvivalWarLadder ladder) {
//        this.getWriteDbTool().executeUpdate("update " + SurvivalWarLadder.EntryTableName + " set reduce_stat=2 where id=" + ladder.getId(), new Object[] {});
//    }
//
//    public Map<Integer, Integer> getRegisterWarIdxCntMap(long warTime) {
//        Map<Integer, Integer> map = Maps.newHashMap();
//        List<Map> rows = Lists.newArrayList();
//        if (warTime > 0) {
//            rows = this.getReadDbTool().getList("select war_index as i, count(1) as c from " + SurvivalWarRegisterAlli.EntryTableName + " where war_time=" + warTime + " group by war_index ",
//                    new Object[] {});
//        }
//        for (Map row : rows) {
//            int warIndex = ((Number) row.get("i")).intValue();
//            int indexCnt = ((Number) row.get("c")).intValue();
//            map.put(warIndex, indexCnt);
//        }
//        return map;
//    }
//
//    public void update(SurvivalWarLadderStar star) {
//        this.getWriteDbTool().update(star);
//    }
//
    public SurvivalWar findReplayWar(long warId) {
        return this.getReadDbTool().get(SurvivalWar.class, warId);
    }

    public List<Long> findReplayAlliIdOrderList(long warId, UserInfo user) {
        List<Long> flags = this.getReadDbTool().getJdbcTemplate().queryForList("select alliance_id from " + SurvivalWarFlagAlli.EntryTableName + " where war_id=" + warId + " order by id asc",
                Long.class);

        List<Long> alliIds = Lists.newArrayList();
        flags.stream().filter(l -> user.getAllianceId() == l).forEach(l -> alliIds.add(l));
        flags.stream().filter(l -> user.getAllianceId() != l).forEach(l -> alliIds.add(l));

        return alliIds;
    }

    public List<SurvivalAlliInfo> findAlliMap(long warId) {
        String sql = "SELECT t2.* FROM survival_war_flag_alliance t1 LEFT JOIN survival_alli_info t2 ON t1.alliance_id = t2.id WHERE t1.war_id = ?";
        return this.getReadDbTool().queryList(sql, SurvivalAlliInfo.class, new Object[] { warId });
    }

    public void createSurvivalAlliInfo(SurvivalAlliInfo info) {
        this.getWriteDbTool().save(info);
    }

    public void updateSurvivalAlliInfo(SurvivalAlliInfo info) {
        this.getWriteDbTool().update(info);
    }

    public SurvivalAlliInfo findAlliInfo(long allianceId) {
        return this.getWriteDbTool().get(SurvivalAlliInfo.class, allianceId);
    }

    public Map<Long, SurvivalAlliInfo> findAlliMap(Collection<Long> allianceIds) {
        Map<Long, SurvivalAlliInfo> infoMap = Maps.newHashMap();
        if (!allianceIds.isEmpty()) {
            List<SurvivalAlliInfo> alliInfos = this.getReadDbTool().queryList("select * from " + SurvivalAlliInfo.EntryTableName + " where id in (" + GameUtility.convertListToString(allianceIds) + ")", SurvivalAlliInfo.class, new Object[] {});
            for (SurvivalAlliInfo alliInfo : alliInfos) {
                infoMap.put(alliInfo.getId(), alliInfo);
            }
        }
        return infoMap;
    }

    public Map<Long, SurvivalUserInfo> findUserMap(Collection<Long> userIds) {
        Map<Long, SurvivalUserInfo> infoMap = Maps.newHashMap();
        if (!userIds.isEmpty()) {
            List<SurvivalUserInfo> userInfos = this.getReadDbTool().queryList("select * from " + SurvivalUserInfo.EntryTableName + " where id in (" + GameUtility.convertListToString(userIds) + ")", SurvivalUserInfo.class, new Object[] {});
            for (SurvivalUserInfo userInfo : userInfos) {
                infoMap.put(userInfo.getId(), userInfo);
            }
        }
        return infoMap;
    }

    public Map<Long, SurvivalUserInfo> findUserMap(long warId) {
        Map<Long, SurvivalUserInfo> userInfos = Maps.newHashMap();
        String sql = "SELECT t2.* FROM survival_war_flag_user t1 LEFT JOIN survival_user_info t2 ON t1.user_id = t2.id WHERE t1.war_id = ? AND t1.server_id = ?";
        List<SurvivalUserInfo> survivalUserInfos = this.getReadDbTool().queryList(sql, SurvivalUserInfo.class, new Object[] {warId, ConstantConfig.server_id});
        for (SurvivalUserInfo survivalUserInfo : survivalUserInfos) {
            userInfos.put(survivalUserInfo.getId(), survivalUserInfo);
        }
        return userInfos;
    }

    public ConcurrentMap<Long, SurvivalAct> findAllSurvivalAct() {
        List<SurvivalAct> list = this.getReadDbTool().queryList(
                "select a.* from " + SurvivalAct.EntryTableName + " a, " + SurvivalActServer.EntryTableName
                        + " s where a.act_id=s.act_id and s.server_id=" + ConstantConfig.server_id,
                SurvivalAct.class, new Object[] {});
        ConcurrentMap<Long, SurvivalAct> map = Maps.newConcurrentMap();
        for (SurvivalAct l : list) {
            map.put(l.getActId(), l);
        }
        return map;
    }
    
    public void updateSurvivalActServer(SurvivalActServer survivalActServer) {
        this.getWriteDbTool().update(survivalActServer);
    }

    public SurvivalActServer findSurvivalActServer(long activityId, long serverId) {
        return this.getReadDbTool().findBy(SurvivalActServer.class, new String[] { "act_id", "server_id" }, new Object[] { activityId, serverId }).stream().findFirst().orElse(null);
    }

    public int getServerCount(long actId) {
    	JdbcDBTool dbTool = (JdbcDBTool) ApplicationBeanFactory.getBean("activityDBTool");
    	int maxServerId = dbTool.getJdbcTemplate().queryForInt("select max(server_id) from activity_server where activity_id=" + actId + " and enable=1 and server_id>=0");
        return maxServerId;
    }

    /**
     * 加载本周前后两周的数据
     */
    public List<SurvivalWar> findSurvivalWarList() {
        long weekStart = SurvivalWarTimeManager.getCurMonday(Time.nowLong());
        List<Long> weekStarts = Lists.newArrayList(weekStart - Time.Week * 2, weekStart - Time.Week, weekStart, weekStart + Time.Week, weekStart + Time.Week * 2);
        return this.getReadDbTool().queryList("select a.* from " + SurvivalWar.EntryTableName + " a, " + SurvivalWarFlagAlli.EntryTableName
                + " f where f.server_id=? and a.id=f.war_id and a.week_start in (" + GameUtility.convertListToString(weekStarts) + ")", SurvivalWar.class, new Object[] { ConstantConfig.server_id });
    }
    
    public List<SurvivalWar> findSurvivalWarListByActIdAndRound(long actId,int round) {
        return this.getReadDbTool().queryList("select * from " + SurvivalWar.EntryTableName + " where activity_id = "+actId +" and round = "+ round, SurvivalWar.class,new Object[] { });
    }
    
    public Multimap<Long, Long> findSurvivalWarAlliList(List<Long> warIds) {
        Multimap<Long, Long> map = ArrayListMultimap.create();
        List<Map> rows = Lists.newArrayList();
        if (!warIds.isEmpty()) {
            rows = this.getReadDbTool().getList("select war_id, alliance_id from " + SurvivalWarFlagAlli.EntryTableName + " where server_id=" + ConstantConfig.server_id + " and war_id in ("
                    + GameUtility.convertListToString(warIds) + ")", new Object[] {});
            for (Map row : rows) {
                long warId = ((Number) row.get("war_id")).longValue();
                long allianceId = ((Number) row.get("alliance_id")).longValue();
                map.put(warId, allianceId);
            }
        }
        return map;
    }
    
    public List<SurvivalServerConfig> findServerConfigList() {
        return this.getReadDbTool().queryList("select * from " + SurvivalServerConfig.EntryTableName + " where status=1", SurvivalServerConfig.class, new Object[] {});
    }
    
    public SurvivalWarAirdrop findSurvivalWarAirdrop(long userId, long warId, int stage, int gid, int level,int idx) {
        List<SurvivalWarAirdrop> list = this.getReadDbTool().queryList("select * from " + SurvivalWarAirdrop.EntryTableName + " where user_id=" + userId + " and war_id=" + warId
        		+ " and stage=" + stage + " and gid=" + gid + " and level=" + level + " and idx=" + idx ,
        		SurvivalWarAirdrop.class, new Object[] {});
        return list.isEmpty() ? null : list.get(0);
    }
    

    public List<SurvivalWarFlagTask> findSurvivalWarFlagTaskList(long userId, long warId) {
        return this.getReadDbTool().queryList("select * from " + SurvivalWarFlagTask.EntryTableName + " where user_id=? and war_id=? order by max asc", SurvivalWarFlagTask.class, new Object[] { userId, warId });
    }
    
    public SurvivalWarInspire findSurvivalWarInspire(long warId, long allianceId) {
        List<SurvivalWarInspire> lst = this.getWriteDbTool().queryList(
                "select * from " + SurvivalWarInspire.EntryTableName + " where war_id = ? and alli_id = ?",
                SurvivalWarInspire.class, new Object[] { warId, allianceId });
        return lst.size() > 0 ? lst.get(0) : null;
    }
    public void updateSurvivalWarInspire(SurvivalWarInspire inspire) {
    	this.getWriteDbTool().update(inspire);
    }
    
    public void updateFlagTask(SurvivalWarFlagTask flag) {
        this.getWriteDbTool().update(flag);
    }
    
    public SurvivalWarFlagUser findSurvivalWarFlagUser(long userId, long warId) {
        List<SurvivalWarFlagUser> list = this.getWriteDbTool().queryList("select * from " + SurvivalWarFlagUser.EntryTableName + " where user_id=? and war_id=?", SurvivalWarFlagUser.class, new Object[] {
                userId, warId });
        return list.isEmpty() ? null : list.get(0);
    }
    
    public void updateSurvivalWarFlagUser(SurvivalWarFlagUser flagUser) {
    	this.getWriteDbTool().update(flagUser);
    }
    
    public SurvivalWarAlliLadder findAlliLadderById(long id) {
    	return this.getReadDbTool().findUniqueBy(SurvivalWarAlliLadder.class, "id", id);
    }
    
    public SurvivalWarUserLadder findUserLadderById(long id) {
    	return this.getReadDbTool().findUniqueBy(SurvivalWarUserLadder.class, "id", id);
    }
    
    public List<SurvivalWarFlagAlli> findFlagAlliList(long warId) {
        return this.getReadDbTool().findBy(SurvivalWarFlagAlli.class, new String[] { "war_id" }, new Object[] { warId });
    }

    public void updateSurvivalWarFlagAlli(SurvivalWarFlagAlli flagAlli) {
    	this.getWriteDbTool().update(flagAlli);
    }
    
    public Map<Long, SurvivalWarFlagAlli> findFlagAlliMap(long warId) {
        Map<Long, SurvivalWarFlagAlli> alliMap = new HashMap<>();
        for (SurvivalWarFlagAlli flagAlli : findFlagAlliList(warId)) {
            alliMap.put(flagAlli.getAllianceId(), flagAlli);
        }
        return alliMap;
    }

    public List<SurvivalWarFlagUser> findFlagUserList(long warId) {
        return this.getReadDbTool().findBy(SurvivalWarFlagUser.class, new String[] { "war_id" }, new Object[] { warId });
    }

    public Map<Long, SurvivalWarFlagUser> findFlagUserMap(long warId) {
        Map<Long, SurvivalWarFlagUser> alliMap = new HashMap<>();
        for (SurvivalWarFlagUser flagUser : findFlagUserList(warId)) {
            alliMap.put(flagUser.getAllianceId(), flagUser);
        }
        return alliMap;
    }
    
    public SurvivalWar findWarById(long id) {
    	return this.getReadDbTool().findUniqueBy(SurvivalWar.class, "id", id);
    }
    
    public void updateSurvivalWar(SurvivalWar war) {
        this.getWriteDbTool().update(war);
    }

    public List<SurvivalActState> findSurvivalWarStates() {
        String[] params = {"server_id"};
        Object[] values = {ConstantConfig.server_id};
        return this.getReadDbTool().findBy(SurvivalActState.class, params, values);
    }

    public SurvivalActState findSurvivalWarState(long activityId) {
        String[] params = {"activity_id", "server_id"};
        Object[] values = {activityId, ConstantConfig.server_id};
        List<SurvivalActState> states = this.getReadDbTool().findBy(SurvivalActState.class, params, values);
        return states.stream().findFirst().orElse(null);
    }

    public List<ViewSWAllianceRecord> queryAllianceRecord(long allianceId, long userId, int limit) {
        String sql = "SELECT awr.war_id, awr.season_id, awr.round_id, awr.start_time, awr.ladder_xp, awr.`rank` AS alliance_rank, COALESCE(uwr.`rank`, 0) AS user_rank " +
                "FROM survival_war_alliance_record awr LEFT JOIN survival_war_user_record uwr ON awr.war_id = uwr.war_id AND awr.alliance_id = uwr.alliance_id " +
                "AND uwr.user_id = ? WHERE awr.alliance_id = ? AND (uwr.user_id = ? OR uwr.user_id IS NULL) order by start_time desc limit ?;";
        List<ViewSWAllianceRecord> records = new ArrayList<>();
        this.getReadDbTool().getJdbcTemplate().query(sql, new Object[] { userId, allianceId, userId, limit }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    ViewSWAllianceRecord record = new ViewSWAllianceRecord();
                    record.season = rs.getInt("season_id");
                    record.round = rs.getInt("round_id");
                    record.warId = rs.getLong("war_id");
                    record.startTime = rs.getLong("start_time");
                    record.allianceRank = rs.getInt("alliance_rank");
                    record.userRank = rs.getInt("user_rank");
                    record.ladderXP = rs.getInt("ladder_xp");
                    records.add(record);
                }
                return null;
            }
        });
        return records;
    }

    public SurvivalWarAllianceRecord queryAllianceRecord(long allianceId, long warId) {
        return this.getReadDbTool().queryList("select * from survival_war_alliance_record where war_id=? and alliance_id=?", SurvivalWarAllianceRecord.class, new Object[] { warId,
                allianceId }).stream().findFirst().orElse(null);
    }

    public ViewRankAlliInfo queryAllianceRecordRank(long allianceId, long warId) {
        String sql = "select r.alliance_id, r.score, a.server_id, a.name, a.short_name, a.flag, a.custom_flag, a.custom_flag_effect from survival_war_alliance_record r, " +
                "survival_alli_info a where r.war_id=? and r.alliance_id = a.id order by score desc;";
        List<ViewAlliance> views = new ArrayList<>();
        this.getReadDbTool().getJdbcTemplate().query(sql, new Object[] { warId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    ViewAlliance view = new ViewAlliance();
                    view.id = rs.getLong("alliance_id");
                    view.commnRankScore = rs.getLong("score");
                    view.serverId = rs.getInt("server_id");
                    view.name = rs.getString("name");
                    view.shortName = rs.getString("short_name");
                    String flag = rs.getString("flag");
                    int customFlag = rs.getInt("custom_flag");
                    int customFlagEffect = rs.getInt("custom_flag_effect");
                    if (customFlag != AllianceInfo.NoCustomFlag) {
                        int flagEffect = customFlagEffect == AllianceInfo.NoCustomFlagEffect ? AllianceInfo.DefaultFlagEffect : customFlagEffect;
                        view.flag = flag + ";" + customFlag + "," + flagEffect;
                    } else {
                        view.flag = flag;
                    }
                    views.add(view);

                }
                return null;
            }
        });
        ViewRankAlliInfo ret = new ViewRankAlliInfo();
        for (int i = 0; i < views.size(); i++) {
            ViewAlliance view = views.get(i);
            view.commonRankIndex = i + 1;
            if (view.id == allianceId) {
                ret.info = view;
            }
        }
        ret.ranks = views;
        return ret;
    }

    public ViewRankUserInfo queryUserRecordRank(long userId, long warId) {
        String sql = "select r.user_id, r.score, u.server_id, u.name, r.alliance_id, u.sys_icon, u.cus_icon, u.icon_box from survival_war_user_record r, " +
                "survival_user_info u where r.war_id=? and r.user_id = u.id and score > 0 order by score desc;";
        List<ViewUserSimple> views = new ArrayList<>();
        Set<Long> allianceIds = new HashSet<>();
        this.getReadDbTool().getJdbcTemplate().query(sql, new Object[] { warId }, new ResultSetExtractor() {
            @Override
            public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                while (rs.next()) {
                    ViewUserSimple view = new ViewUserSimple();
                    view.id = rs.getLong("user_id");
                    view.commnRankScore = rs.getLong("score");
                    view.serverId = rs.getInt("server_id");
                    view.name = rs.getString("name");
                    view.allianceId = rs.getLong("alliance_id");
                    view.icon = rs.getLong("sys_icon");
                    view.customIcon = rs.getLong("cus_icon");
                    view.iconBox = rs.getInt("icon_box");
                    views.add(view);
                    if (view.allianceId > 0) {
                        allianceIds.add(view.allianceId);
                    }
                }
                return null;
            }
        });
        Map<Long, ViewAlliance> alliances = new HashMap<>();
        if (allianceIds.size() > 0) {
            sql = "select id, name, short_name from survival_alli_info where id in (" + StringUtils.join(allianceIds, ",") + ");";
            this.getReadDbTool().getJdbcTemplate().query(sql, new Object[] {}, new ResultSetExtractor() {
                @Override
                public Object extractData(ResultSet rs) throws SQLException, DataAccessException {
                    while (rs.next()) {
                        ViewAlliance view = new ViewAlliance();
                        view.id = rs.getLong("id");
                        view.name = rs.getString("name");
                        view.shortName = rs.getString("short_name");
                        alliances.put(view.id, view);
                    }
                    return null;
                }
            });
        }
        WorldUser wu = WorldUserManager.getInstance().getUserRead(userId);
        ViewUserSimple self = new ViewUserSimple();
        self.id = wu.getId();
        self.serverId = wu.getFromServerId();
        self.name = wu.getName();
        self.icon = wu.getSystemIcon();
        self.customIcon = wu.getCustomIcon();
        self.iconBox = wu.getIconBox();
        if (wu.hasAlliance()) {
            WorldAlliance wa = WorldAllianceManager.getInstance().getAllianceRead(wu.getAllianceId());
            self.allianceId = wa.getId();
            self.allianceFullName = wa.getName();
            self.allianceShortName = wa.getShortName();
        }
        self.commonRankIndex = -1;
        self.commnRankScore = -1l;

        ViewRankUserInfo ret = new ViewRankUserInfo();
        for (int i = 0; i < views.size(); i++) {
            ViewUserSimple view = views.get(i);
            view.commonRankIndex = i + 1;
            ViewAlliance alli = alliances.get(view.allianceId);
            if (alli != null) {
                view.allianceFullName = alli.name;
                view.allianceShortName = alli.shortName;
            }
            if (view.id == userId) {
                self.commonRankIndex = view.commonRankIndex;
                self.commnRankScore = view.commnRankScore;
                self.allianceId = view.allianceId;
                self.allianceFullName = view.allianceFullName;
                self.allianceShortName = view.allianceShortName;
            }
        }
        ret.ranks = views;
        ret.info = self;
        return ret;
    }
}
