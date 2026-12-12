package com.camelgames.doomsdayserver.threekingdom;

import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAct;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomActServer;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomAlliInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomBaseDestroyLog;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomBattleLog;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomBreakLog;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomDefendFormation;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomFinalRankData;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomFormationLog;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomGrade;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomInspire;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomItemTakeEffect;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomLuckyDice;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomPrepareNode;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomRetreatItem;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomServerConfig;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomSpyInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomUserActScore;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomUserInfo;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWar;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarNode;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarRealm;
import com.camelgames.doomsdayserver.threekingdom.bean.centerdb.ThreeKingdomWarUser;
import com.camelgames.doomsdayserver.threekingdom.views.ViewTKUserContinuousKillLog;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.apache.commons.lang.StringUtils;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;

public class ThreeKingdomDbToolManager {
    public static ThreeKingdomDbToolManager instance = new ThreeKingdomDbToolManager();

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public ThreeKingdomWar findWar(long warId) {
        return this.getReadDbTool().get(ThreeKingdomWar.class, warId);
    }

    public List<ThreeKingdomWar> findWarsByStartTime(long startTime) {
        return this.getReadDbTool().queryList(
                "select * from " + ThreeKingdomWar.EntryTableName + " where start_time = " + startTime,
                ThreeKingdomWar.class, new Object[] {});
    }

    public List<ThreeKingdomWarRealm> findWarRealm(long warId) {
        return this.getReadDbTool().findBy(ThreeKingdomWarRealm.class, "war_id", warId);
    }

    public ThreeKingdomAlliInfo findAlli(long allianceId) {
        return this.getReadDbTool().get(ThreeKingdomAlliInfo.class, allianceId);
    }

    public ThreeKingdomUserInfo findUser(long userId) {
        return this.getReadDbTool().get(ThreeKingdomUserInfo.class, userId);
    }

    public ConcurrentMap<Integer, ThreeKingdomServerConfig> loadThreeKingdomServerConfig() {
        ConcurrentMap<Integer, ThreeKingdomServerConfig> map = Maps.newConcurrentMap();
        List<ThreeKingdomServerConfig> list = this.getReadDbTool().queryList(
                "select * from " + ThreeKingdomServerConfig.EntryTableName + " where status=1",
                ThreeKingdomServerConfig.class, new Object[] {});
        for (ThreeKingdomServerConfig l : list) {
            map.put(l.getId(), l);
        }
        return map;
    }

    public ConcurrentMap<Long, ThreeKingdomAct> findAllThreeKingdomAct() {
        List<ThreeKingdomAct> list = this.getReadDbTool().queryList(
                "select a.* from " + ThreeKingdomAct.EntryTableName + " a, " + ThreeKingdomActServer.EntryTableName
                        + " s where a.act_id=s.act_id and s.server_id=" + ConstantConfig.server_id,
                ThreeKingdomAct.class, new Object[] {});
        ConcurrentMap<Long, ThreeKingdomAct> map = Maps.newConcurrentMap();
        for (ThreeKingdomAct l : list) {
            map.put(l.getActId(), l);
        }
        LoggerService.debug("ThreeKingdomDbToolManager findAllThreeKingdomAct {}", map.keySet());
        return map;
    }

    public List<ThreeKingdomWar> getCurrentWarList(long alliId , long actId, long startTime) {
        String sql = "select w.* from " + ThreeKingdomWar.EntryTableName +" w inner join " + ThreeKingdomWarRealm.EntryTableName + " r "
                + " on w.id = r.war_id where r.act_id = ? and r.att_alli_id= ? and w.start_time = ?";
        return this.getReadDbTool().queryList(sql, ThreeKingdomWar.class, new Object[] {actId,alliId, startTime });
    }

    public List<Long> findWarIdList(long actId, int alliGroup, long startTime) {
        List<ThreeKingdomWar> wars = this.getReadDbTool().queryList("select * from " + ThreeKingdomWar.EntryTableName + " where act_id=? and alli_group=? and start_time=?;",
                ThreeKingdomWar.class, new Object[] { actId, alliGroup, startTime });
        List<Long> ids = Lists.newArrayList();
        for (ThreeKingdomWar war : wars) {
            ids.add(war.getId());
        }
        return ids;
    }

    public List<Map> queryThreeKingdomUserKillRankList(List<Long> warIds, int rankMax) {
        String sql = "select u.`name` uname, a.short_name aname, a.server_id sid from " + ThreeKingdomWarUser.EntryTableName + " s, "
                + ThreeKingdomUserInfo.EntryTableName + " u, " + ThreeKingdomAlliInfo.EntryTableName + " a where s.user_id = u.id and u.alliance_id = a.id and s.war_id in ("
                + StringUtils.join(warIds, ",") + ") and s.score > 0 order by s.score desc limit " + rankMax;
        List<Map> resultMap = this.getReadDbTool().getList(sql, new Object[] {});
        return resultMap;
    }

    public ConcurrentMap<Long, List<ThreeKingdomGrade>> findAllThreeKingdomGrade() {
        List<ThreeKingdomGrade> list = this.getReadDbTool().queryList(
                "select * from " + ThreeKingdomGrade.EntryTableName + " where server_id = " + ConstantConfig.server_id,
                ThreeKingdomGrade.class, new Object[] {});
        ConcurrentMap<Long, List<ThreeKingdomGrade>> map = Maps.newConcurrentMap();
        for (ThreeKingdomGrade l : list) {
            List<ThreeKingdomGrade> lst = map.get(l.getActId());
            if (lst == null) {
                lst = Lists.newArrayList();
            }
            lst.add(l);
            map.put(l.getActId(), lst);
        }
        return map;
    }



    public Map<Long, ThreeKingdomAlliInfo> findAlliMap(Collection<Long> allianceIds) {
        Map<Long, ThreeKingdomAlliInfo> map = Maps.newHashMap();
        if (!allianceIds.isEmpty()) {
            List<ThreeKingdomAlliInfo> list = this.getReadDbTool().queryList(
                    "select * from " + ThreeKingdomAlliInfo.EntryTableName + " where id in ("
                            + GameUtility.convertListToString(allianceIds) + ")",
                    ThreeKingdomAlliInfo.class, new Object[] {});
            for (ThreeKingdomAlliInfo l : list) {
                map.put(l.getId(), l);
            }
        }
        return map;
    }

    public Map<Long, ThreeKingdomUserInfo> findUserMap(Collection<Long> userIds) {
        Map<Long, ThreeKingdomUserInfo> map = Maps.newHashMap();
        if (!userIds.isEmpty()) {
            List<ThreeKingdomUserInfo> list = this.getReadDbTool().queryList(
                    "select * from " + ThreeKingdomUserInfo.EntryTableName + " where id in ("
                            + GameUtility.convertListToString(userIds) + ")",
                    ThreeKingdomUserInfo.class, new Object[] {});
            for (ThreeKingdomUserInfo l : list) {
                map.put(l.getId(), l);
            }
        }
        return map;
    }

    public Map<Long, ThreeKingdomAlliInfo> findAlliMap(int serverId) {
        Map<Long, ThreeKingdomAlliInfo> map = Maps.newHashMap();
        List<ThreeKingdomAlliInfo> list = this.getReadDbTool().queryList("select * from " +
                ThreeKingdomAlliInfo.EntryTableName + " where server_id=?;", ThreeKingdomAlliInfo.class, new Object[] { serverId });
        for (ThreeKingdomAlliInfo l : list) {
            map.put(l.getId(), l);
        }
        return map;
    }

    /**
     * 联盟参加的战斗
     */
    public List<Map> getCurrentWarIdList(long alliId, long actId) {
        String warIdSql = "select w.id as id,r.att_alli_id as alliId, w.start_time as st from "
                + ThreeKingdomWarRealm.EntryTableName + " r, " + ThreeKingdomWar.EntryTableName + " w where w.id = "
                + "r.war_id and w.act_id = " + actId + " and r.att_alli_id=" + alliId;
        List<Map> resultMap = this.getReadDbTool().getList(warIdSql, new Object[] {});
        return resultMap;
    }

    public List<Map> queryThreeKingdomGroupRankList(Long actId, int groupId, String startTimesArr, int serverGroup) {
        String sql = "select v.id, sum(m.atk_score) as s, v.power, v.name, v.short_name, v.flag,v.member_count, v.custom_flag, v.custom_flag_effect,"
                + "v.server_id, v.`language`from " + ThreeKingdomWarRealm.EntryTableName + " m, "
                + ThreeKingdomAlliInfo.EntryTableName + " v where m.war_id in " + "(select id from "
                + ThreeKingdomWar.EntryTableName + " where group_id = " + groupId + " AND alli_group = " + serverGroup
                + " AND act_id = " + actId + " and start_time in(" + startTimesArr
                + ")) and m.att_alli_id = v.id group by att_alli_id" + " order by s desc,  power desc, id asc ";
        List<Map> resultMap = this.getReadDbTool().getList(sql, new Object[] {});
        return resultMap;
    }

    public List<Map> queryThreeKingdomFinalRankList(Long actId, int serverGroup) {
        String sql = "SELECT alli.id as id, grade.server_id as server_id, alli.short_name as short_name,alli.name as name,grade.final_score as s,"
                + "alli.member_count as member_count, alli.power as power,alli.flag as flag,alli.custom_flag as custom_flag,grade.final_group_id as final_group_id, "
                + "alli.custom_flag_effect as custom_flag_effect FROM " + ThreeKingdomGrade.EntryTableName + " grade, "
                + ThreeKingdomAlliInfo.EntryTableName + " alli " + "where grade.alli_id = alli.id and grade.act_id = "
                + actId + " and grade.alli_group = " + serverGroup + " and grade.grade = "
                + GameEnums.ThreeKingdomActAlliGrade.Point.id() + " order by final_score desc";
        List<Map> resultMap = this.getReadDbTool().getList(sql, new Object[] {});
        return resultMap;
    }

    public List<ThreeKingdomFinalRankData> queryHisTkFinalRankList(Long actId, int serverGroup, int period) {
        String sql = "SELECT * from "+ThreeKingdomFinalRankData.EntryTableName + " where act_id = "+ actId + " and server_group_id = "+ serverGroup +" and period = "+period + " order by common_index";
        return this.getReadDbTool().getList(sql, new Object[]{}, ThreeKingdomFinalRankData.class);
    }

    public List<Map> queryPersonalHonorRankList(Long actId, int groupId, int rankNum) {
        String sql = "select s.user_id id, s.score score,u.name as name, u.language as language,u.sys_icon as icon,u.cus_icon as customIcon,u.server_id as server_id,"
                + "u.kingdom_member_gid as kingdom_member_gid,u.icon_box as icon_box, a.id as alli_id,a.name as alli_name, a.short_name as alli_short_name,a.flag as alli_flag ,"
                + "a.custom_flag as alli_cus_flag,a.custom_flag_effect as alli_cus_flag_effect " + "from "
                + ThreeKingdomUserActScore.EntryTableName + " s, " + ThreeKingdomUserInfo.EntryTableName + " u, "
                + ThreeKingdomAlliInfo.EntryTableName + " a "
                + "where s.user_id = u.id and u.alliance_id = a.id and s.act_id = " + actId + " and s.alli_group="
                + groupId + " and s.score > 0 order by s.score desc limit " + rankNum;

        List<Map> resultMap = this.getReadDbTool().getList(sql, new Object[] {});
        return resultMap;
    }



    public List<Map> queryWarUserKillRankList(long warId, long alliId) {
        String sql = "select wu.user_id id, wu.kill_sol kill_sol,wu.old_sol as old_sol,wu.new_sol as new_sol, u.name as name, u.language as language,u.sys_icon as icon,u.cus_icon as customIcon,u.server_id as server_id,"
                + "u.kingdom_member_gid as kingdom_member_gid,u.icon_box as icon_box, a.id as alli_id,a.name as alli_name, a.short_name as alli_short_name,a.flag as alli_flag ,"
                + "a.custom_flag as alli_cus_flag,a.custom_flag_effect as alli_cus_flag_effect " + "from "
                + ThreeKingdomWarUser.EntryTableName + " wu, " + ThreeKingdomUserInfo.EntryTableName + " u, "
                + ThreeKingdomAlliInfo.EntryTableName + " a "
                + "where wu.user_id = u.id and u.alliance_id = a.id and a.id = wu.alliance_id and  wu.war_id= " + warId
                + " and wu.alliance_id = " + alliId;

        List<Map> resultMap = this.getReadDbTool().getList(sql, new Object[] {});
        return resultMap;
    }

    public List<ThreeKingdomWarUser> findTkWarUsers(long warId) {
        String sql = "select * from " + ThreeKingdomWarUser.EntryTableName + " where war_id = " + warId;
        List<ThreeKingdomWarUser> list = this.getReadDbTool().queryList(sql, ThreeKingdomWarUser.class,
                new Object[] {});
        return list;
    }

    public void createGrade(ThreeKingdomGrade grade) {
        this.getWriteDbTool().save(grade);
    }

    public void updateGrade(ThreeKingdomGrade grade) {
        this.getWriteDbTool().update(grade);
    }

    public void updateFormation(ThreeKingdomDefendFormation formation) {
        this.getWriteDbTool().update(formation);
    }

    public void updateThreeKingdomActServer(ThreeKingdomActServer actServer) {
        this.getWriteDbTool().update(actServer);
    }

    public void createThreeKingdomAlliInfo(ThreeKingdomAlliInfo info) {
        this.getWriteDbTool().save(info);
    }

    public void updateThreeKingdomAlliInfo(ThreeKingdomAlliInfo info) {
        this.getWriteDbTool().update(info);
    }

    public void updateThreeKingdomWarReal(ThreeKingdomWarRealm realm) {
        this.getWriteDbTool().update(realm);
    }

    public void deleteThreeKingdomAlliInfo(ThreeKingdomAlliInfo info) {
        this.getWriteDbTool().delete(info);
    }

    public List<ThreeKingdomAlliInfo> findThreeKingdomAlliInfo(long actId, int serverId, int alliGroup) {
        String sql = "select * from " + ThreeKingdomAlliInfo.EntryTableName + " where id in (select alli_id from "
                + ThreeKingdomGrade.EntryTableName + " where act_id=? and alli_group=? and server_id=? );";
        return this.getReadDbTool().queryList(sql, ThreeKingdomAlliInfo.class,
                new Object[] { actId, alliGroup, serverId });
    }

    public List<ThreeKingdomAlliInfo> findFinalWarChoosedAlliInfo(long actId, int alliGroup) {
        String sql = "select * from " + ThreeKingdomAlliInfo.EntryTableName + " where id in (select alli_id from "
                + ThreeKingdomGrade.EntryTableName + " where act_id=? and alli_group=? and grade = "+ GameEnums.ThreeKingdomActAlliGrade.Point.id()+");";
        return this.getReadDbTool().queryList(sql, ThreeKingdomAlliInfo.class,
                new Object[] { actId, alliGroup });
    }

    public List<Map> findFinalWarResAlliInfo(long actId, int alliGroup) {
        String sql = "select a.name as name, a.short_name as short_name, g.final_score as id,a.server_id as sid from " + ThreeKingdomAlliInfo.EntryTableName + " a, "+ThreeKingdomGrade.EntryTableName +
                " g  where a.id = g.alli_id and g.act_id="+actId+" and g.alli_group="+alliGroup+" and g.grade = "
                + GameEnums.ThreeKingdomActAlliGrade.Point.id() + " order by g.final_score desc;";
        return this.getReadDbTool().getList(sql, new Object[] {});
    }



    public List<ThreeKingdomGrade> getFinalAlliGradeMsg(Long actId, int alliGroup) {
        String sql = "select * from " + ThreeKingdomGrade.EntryTableName
                + " g where g.act_id = ? and alli_group =? and grade =? order by final_score desc";
        List<ThreeKingdomGrade> resultMap = this.getReadDbTool().queryList(sql, ThreeKingdomGrade.class,
                new Object[] { actId, alliGroup, GameEnums.ThreeKingdomActAlliGrade.Point.id() });
        return resultMap;
    }

    public List<ThreeKingdomWarNode> findWarNodes(long realmId) {
        return this.getReadDbTool().findBy(ThreeKingdomWarNode.class, "war_realm_id", realmId);
    }
    
    public List<ThreeKingdomLuckyDice> findLuckyDices(long realmId) {
        return this.getReadDbTool().findBy(ThreeKingdomLuckyDice.class, "war_realm_id", realmId);
    }

    public ThreeKingdomLuckyDice findLuckyDiceByNode(long realmId,long defendAllianceId,int nodeId){
    	List<ThreeKingdomLuckyDice> luckyDices = findLuckyDices(realmId);
    	
    	for(ThreeKingdomLuckyDice dice : luckyDices) {
    		if(dice.getDefAlliId() == defendAllianceId && dice.getNodeId() == nodeId) {
    			return dice;
    		}
    	}
    	
    	return null;
    }

    public List<ThreeKingdomWarNode> findWarNodesByDefUserId(long defUserId) {
        return this.getReadDbTool().findBy(ThreeKingdomWarNode.class, "def_user_id", defUserId);
    }

    public boolean hasSetDefence(long warId, long userId) {
        int count = this.getReadDbTool().getJdbcTemplate().queryForInt(
                "select count(*) from " + ThreeKingdomWarNode.EntryTableName + " where war_id=? and def_user_id=?",
                new Object[] { warId, userId });
        return count > 0;
    }

    public void updateWarNode(ThreeKingdomWarNode node) {
        this.getWriteDbTool().update(node);
    }

    public List<ThreeKingdomInspire> findInspires(long actId) {
        return this.getReadDbTool().findBy(ThreeKingdomInspire.class, "act_id", actId);
    }

    public ThreeKingdomInspire findInspire(long actId, long alliId) {
        List<ThreeKingdomInspire> lst = this.getReadDbTool().findBy(ThreeKingdomInspire.class,
                new String[] { "act_id", "alli_id" }, new Object[] { actId, alliId });
        return lst.size() > 0 ? lst.get(0) : null;
    }

    public List<ThreeKingdomBreakLog> findBreakLogs(long actId, long warId, long allianceId) {
        return this.getReadDbTool().findBy(ThreeKingdomBreakLog.class,
                new String[] { "act_id", "war_id", "alliance_id" }, new Object[] { actId, warId, allianceId });
    }

    public List<ThreeKingdomBattleLog> findThreeKingdomBattleLog(long warId) {
        return this.getReadDbTool().queryList(
                "select * from " + ThreeKingdomBattleLog.EntryTableName + " where war_id = ? order by battle_time asc",
                ThreeKingdomBattleLog.class, new Object[] { warId });
    }

    public ThreeKingdomWarUser findThreeKingdomWarUser(long userId, long warId) {
        List<ThreeKingdomWarUser> list = this.getReadDbTool().queryList("select * from "
                + ThreeKingdomWarUser.EntryTableName + " where war_id = " + warId + " and user_id =" + userId,
                ThreeKingdomWarUser.class, new Object[] {});
        for (ThreeKingdomWarUser l : list) {
            if (l.getWarId() == warId) {
                return l;
            }
        }
        return list.isEmpty() ? null : list.get(0);
    }

    public List<ThreeKingdomWarUser> findThreeKingdomWarUser(long warId) {
        List<ThreeKingdomWarUser> list = this.getReadDbTool().queryList(
                "select * from " + ThreeKingdomWarUser.EntryTableName + " where war_id = " + warId,
                ThreeKingdomWarUser.class, new Object[] {});

        return list;
    }

    public List<ThreeKingdomWar> findThreeKingdomWar(long warId) {
        List<ThreeKingdomWar> list = this.getReadDbTool().queryList(
                "select * from " + ThreeKingdomWar.EntryTableName + " where id = " + warId, ThreeKingdomWar.class,
                new Object[] {});

        return list;
    }

    public List<ThreeKingdomItemTakeEffect> threeKingdomItemTakeEffectList() {
        List<ThreeKingdomItemTakeEffect> list = this.getReadDbTool().queryList(
                "select * from " + ThreeKingdomItemTakeEffect.EntryTableName + " where server_id = "
                        + ConstantConfig.server_id + " and complete = 0 limit 100",
                ThreeKingdomItemTakeEffect.class, new Object[] {});
        return list;
    }

    public ThreeKingdomUserActScore findThreeKingdomUserActScore(long userId, long actId) {
        List<ThreeKingdomUserActScore> list = this.getWriteDbTool().queryList("select * from "
                + ThreeKingdomUserActScore.EntryTableName + " where act_id = " + actId + " and user_id =" + userId,
                ThreeKingdomUserActScore.class, new Object[] {});
        return list.isEmpty() ? null : list.get(0);
    }

    public void updateThreeKingdomUserActScore(ThreeKingdomUserActScore userActScore) {
        this.getWriteDbTool().update(userActScore);
    }

    public List<ThreeKingdomPrepareNode> findPrepareNodes(long alliId, long actId) {
        return this.getReadDbTool().queryList("select * from " + ThreeKingdomPrepareNode.EntryTableName
                + " where act_id = " + actId + " and alliance_id = " + alliId, ThreeKingdomPrepareNode.class, new Object[] {});
    }

    public ThreeKingdomPrepareNode findPrepareNode(long alliId, long actId, int nodeId) {
        List<ThreeKingdomPrepareNode> nodes = findPrepareNodes(alliId, actId);
        for (ThreeKingdomPrepareNode node : nodes) {
            if (node.getNodeId() == nodeId) {
                return node;
            }
        }
        return null;
    }

    public List<ThreeKingdomDefendFormation> findFormations(long alliId, long actId) {
        return this.getReadDbTool().queryList("select * from " + ThreeKingdomDefendFormation.EntryTableName
                + " where act_id = " + actId + " and alliance_id =" + alliId, ThreeKingdomDefendFormation.class,
                new Object[] {});
    }

    public ThreeKingdomDefendFormation findFormation(long alliId, long actId, int nodeId) {
        List<ThreeKingdomDefendFormation> list = findFormations(alliId, actId);
        for (ThreeKingdomDefendFormation f : list) {
            if (f.getNodeId() == nodeId) {
                return f;
            }
        }
        return null;
    }


    public void updateTkWarUser(ThreeKingdomWarUser user) {
        this.getWriteDbTool().update(user);
    }

    public ThreeKingdomDefendFormation findFormationByUserId(long alliId, long actId, long userId) {
        List<ThreeKingdomDefendFormation> list = findFormations(alliId, actId);
        for (ThreeKingdomDefendFormation f : list) {
            if (f.getUserId() == userId) {
                return f;
            }
        }
        return null;
    }

    public List<ThreeKingdomFormationLog> findFormationLog(long actId, long alliId) {
        return this.getReadDbTool().queryList(
                "select * from  " + ThreeKingdomFormationLog.EntryTableName
                        + " where act_id = ? and alli_id = ? order by set_time asc",
                ThreeKingdomFormationLog.class, new Object[] { actId, alliId });
    }

    public List<ThreeKingdomRetreatItem> tkWarRetreatItemList() {
        List<ThreeKingdomRetreatItem> list = this.getReadDbTool().queryList(
                "select * from " + ThreeKingdomRetreatItem.EntryTableName + " where server_id = "
                        + ConstantConfig.server_id + " and retreat = 0 limit 100",
                ThreeKingdomRetreatItem.class, new Object[] {});
        return list;
    }

    public Map<Long, Map<Integer, Integer>> findSpyInfo(long warRealmId) {
        Map<Long, Map<Integer, Integer>> map = Maps.newHashMap();
        List<ThreeKingdomSpyInfo> infos = this.getReadDbTool().findBy(ThreeKingdomSpyInfo.class,
                new String[] { "war_realm_id" }, new Object[] { warRealmId });
        for (ThreeKingdomSpyInfo i : infos) {
            Map<Integer, Integer> aMap = map.get(i.getDefAlliId());
            if (aMap == null) {
                aMap = Maps.newHashMap();
                map.put(i.getDefAlliId(), aMap);
            }
            aMap.put(i.getNodeId(), 1);
        }
        return map;
    }
    
    public List<ThreeKingdomBaseDestroyLog> findThreeKingdomBaseDestroyLog(long warId) {
        return this.getReadDbTool().queryList(
                "select * from " + ThreeKingdomBaseDestroyLog.EntryTableName + " where war_id = ? order by battle_time asc",
                ThreeKingdomBaseDestroyLog.class, new Object[] { warId });
    }

    public List<Long> findBaseDestroyLogIdList(long warId) {
        String sql = "select id from " + ThreeKingdomBaseDestroyLog.EntryTableName + " where war_id = " + warId + " order by battle_time desc";
        return this.getReadDbTool().getJdbcTemplate().queryForList(sql, Long.class);
    }

    public List<ViewTKUserContinuousKillLog> findUserContinuousKillLog(long warId) {
        String sql = "SELECT t1.`server_id`, t1.user_id, t2.`name`, t3.`short_name`, t1.`max_win_count`, t1.`max_win_count_update_time`" +
                " FROM " + ThreeKingdomWarUser.EntryTableName + " t1" +
                " LEFT JOIN " + ThreeKingdomUserInfo.EntryTableName + " t2 ON t1.`user_id` = t2.`id`" +
                " LEFT JOIN " + ThreeKingdomAlliInfo.EntryTableName + " t3 ON t1.`alliance_id` = t3.`id`" +
                " WHERE t1.war_id = ? AND t1.`max_win_count` >= ?";
        List<Map> rows = this.getReadDbTool().getList(sql, new Object[] { warId, GlobalConf.instance.getNewGVGAnnounceParam2() });
        List<ViewTKUserContinuousKillLog> logs = Lists.newArrayList();
        for (Map row : rows) {
            ViewTKUserContinuousKillLog log = new ViewTKUserContinuousKillLog();
            log.atkServerId = ((Number) row.get("server_id")).intValue();
            log.atkUserId = ((Number) row.get("user_id")).longValue();
            log.atkUserName = row.get("name").toString();
            log.atkAllianceShortName = row.get("short_name").toString();
            log.count = ((Number) row.get("max_win_count")).intValue();
            log.updateTime = ((Number) row.get("max_win_count_update_time")).longValue();
            logs.add(log);
        }
        return logs;
    }

    public long findUserContinuousKillLogLatestTime(long warId) {
        String sql = "SELECT `max_win_count_update_time`" +
                " FROM " + ThreeKingdomWarUser.EntryTableName +
                " WHERE war_id = ? AND `max_win_count` > 0 order by id desc limit 1";
        List<Map> rows = this.getReadDbTool().getList(sql, new Object[] { warId });
        long latestTime = 0L;
        for (Map row : rows) {
            latestTime = ((Number) row.get("max_win_count_update_time")).longValue();
            break;
        }
        return latestTime;
    }

    public int getFormationCountInNodeJDBC(long alliId,long actId) {
        List<ThreeKingdomDefendFormation> formations = this.getReadDbTool().queryList("select * from " + ThreeKingdomDefendFormation.EntryTableName + " where act_id = "
                + actId + " and alliance_id =" + alliId + " and node_id > 0", ThreeKingdomDefendFormation.class, new Object[] {});
        return formations.size();
    }

    public ThreeKingdomGrade testFindThreeKingdomGradeByActIdAndAlliId(long actId, long alliId) {
        List<ThreeKingdomGrade> list = this.getReadDbTool()
                .queryList(
                        "select * from " + ThreeKingdomGrade.EntryTableName + " where act_id = " + actId
                                + " and alli_id = " + alliId + " and grade = 2",
                        ThreeKingdomGrade.class, new Object[] {});

        if (list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    public List<ThreeKingdomGrade> testFindThreeKingdomGradeByServerGroup(long actId, int serverGroupId) {
        List<ThreeKingdomGrade> list = this.getReadDbTool().queryList(
                "select * from " + ThreeKingdomGrade.EntryTableName + " where act_id = " + actId + " and alli_group = "
                        + serverGroupId + " and grade = 2 order by final_score desc",
                ThreeKingdomGrade.class, new Object[] {});

        return list;
    }
}
