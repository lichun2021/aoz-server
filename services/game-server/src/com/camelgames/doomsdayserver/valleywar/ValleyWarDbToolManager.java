package com.camelgames.doomsdayserver.valleywar;

import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentMap;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAct;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyActServer;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAlliInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyAllianceNode;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyBattleLog;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyFormation;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyGrade;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyItemTakeEffect;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyServerConfig;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyUserInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWar;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarFormationLog;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarInspire;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarNode;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarRetreatItem;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarSpyInfo;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarUseItemLog;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarUser;
import com.camelgames.doomsdayserver.valleywar.bean.centerdb.ValleyWarUserActScore;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;

public class ValleyWarDbToolManager {
    public static ValleyWarDbToolManager instance = new ValleyWarDbToolManager();

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public ValleyWar findWar(long warId) {
        return this.getReadDbTool().get(ValleyWar.class, warId);
    }

    public ValleyAlliInfo findAlli(long allianceId) {
        return this.getReadDbTool().get(ValleyAlliInfo.class, allianceId);
    }

    public ValleyUserInfo findUser(long userId) {
        return this.getReadDbTool().get(ValleyUserInfo.class, userId);
    }

    public ConcurrentMap<Integer, ValleyServerConfig> loadValleyServerConfig() {
        ConcurrentMap<Integer, ValleyServerConfig> map = Maps.newConcurrentMap();
        List<ValleyServerConfig> list = this.getReadDbTool().queryList(
                "select * from " + ValleyServerConfig.EntryTableName + " where status=1", ValleyServerConfig.class,
                new Object[] {});
        for (ValleyServerConfig l : list) {
            map.put(l.getId(), l);
        }
        return map;
    }

    public ConcurrentMap<Long, ValleyAct> findAllValleyAct() {
        List<ValleyAct> list = this.getReadDbTool().queryList(
                "select a.* from " + ValleyAct.EntryTableName + " a, " + ValleyActServer.EntryTableName
                        + " s where a.act_id=s.act_id and s.server_id=" + ConstantConfig.server_id,
                ValleyAct.class, new Object[] {});
        ConcurrentMap<Long, ValleyAct> map = Maps.newConcurrentMap();
        for (ValleyAct l : list) {
            map.put(l.getActId(), l);
        }
        return map;
    }

    public ConcurrentMap<Long, List<ValleyGrade>> findAllValleyGrade() {
        List<ValleyGrade> list = this.getReadDbTool().queryList(
                "select * from " + ValleyGrade.EntryTableName + " where server_id = " + ConstantConfig.server_id,
                ValleyGrade.class, new Object[] {});
        ConcurrentMap<Long, List<ValleyGrade>> map = Maps.newConcurrentMap();
        for (ValleyGrade l : list) {
            List<ValleyGrade> lst = map.get(l.getActId());
            if (lst == null) {
                lst = Lists.newArrayList();
            }
            lst.add(l);
            map.put(l.getActId(), lst);
        }
        return map;
    }

    public Map<Long, ValleyAlliInfo> findAlliMap(Collection<Long> allianceIds) {
        Map<Long, ValleyAlliInfo> map = Maps.newHashMap();
        if (!allianceIds.isEmpty()) {
            List<ValleyAlliInfo> list = this.getReadDbTool().queryList(
                    "select * from " + ValleyAlliInfo.EntryTableName + " where id in ("
                            + GameUtility.convertListToString(allianceIds) + ")",
                    ValleyAlliInfo.class, new Object[] {});
            for (ValleyAlliInfo l : list) {
                map.put(l.getId(), l);
            }
        }
        return map;
    }

    public Map<Long, ValleyAlliInfo> findAlliMap(List<ValleyWar> warList) {
        Set<Long> alliIds = Sets.newHashSet();
        for (ValleyWar war : warList) {
            alliIds.add(war.getAttAllianceId());
            alliIds.add(war.getDefAllianceId());
        }
        return ValleyWarDbToolManager.instance.findAlliMap(alliIds);
    }

    public Map<Long, ValleyUserInfo> findUserMap(Collection<Long> userIds) {
        Map<Long, ValleyUserInfo> map = Maps.newHashMap();
        if (!userIds.isEmpty()) {
            List<ValleyUserInfo> list = this.getReadDbTool()
                    .queryList(
                            "select * from " + ValleyUserInfo.EntryTableName + " where id in ("
                                    + GameUtility.convertListToString(userIds) + ")",
                            ValleyUserInfo.class, new Object[] {});
            for (ValleyUserInfo l : list) {
                map.put(l.getId(), l);
            }
        }
        return map;
    }

    /**
     * 联盟参加的战斗
     */
    public List<ValleyWar> getCurrentWarList(long alliId, long actId) {
        String sql = "select * from " + ValleyWar.EntryTableName
                + " where act_id = ? and (att_alli_id = ? or def_alli_id = ?)";
        return this.getReadDbTool().queryList(sql, ValleyWar.class, new Object[] { actId, alliId, alliId });
    }
    
    public List<ValleyWar> getCurrentWarList(long alliId, long actId, long startTime) {
        String sql = "select * from " + ValleyWar.EntryTableName
                + " where act_id = ? and (att_alli_id = ? or def_alli_id = ?) and start_time = ?";
        return this.getReadDbTool().queryList(sql, ValleyWar.class, new Object[] { actId, alliId, alliId, startTime });
    } 

    public ValleyWarSpyInfo findValleyActSpyInfo(long id) {
        return this.getReadDbTool().get(ValleyWarSpyInfo.class, id);
    }

    public List<Long> getValleyGroupAllis(long actId) {
        List<Long> alliIds = Lists.newArrayList();
        return alliIds;
    }

    public List<Map> queryValleyRankList(Long actId, int groupId, List<Long> stList, int serverGroup) {
        String sql = "select c.id, c.s, v.power,v.name,v.short_name,v.flag,v.custom_flag,v.custom_flag_effect,v.server_id,v.`language`,v.member_count "
                + "from (select id, sum(s) as s, sum(m) as m, sum(l) as l  from (select att_alli_id as id, atk_score as s,atk_member_count as m,atk_lost_count as l from "
                + ValleyWar.EntryTableName + " where group_id = " + groupId + " and alli_group = " + serverGroup
                + " and act_id = " + actId + " and start_time in ( " + GameUtility.convertListToString(stList)
                + " )) b group by id) c, " + ValleyAlliInfo.EntryTableName
                + " v where c.id=v.id order by s desc, c.m asc, c.l asc, power desc;";

        List<Map> resultMap = this.getReadDbTool().getList(sql, new Object[] {});
        return resultMap;
    }

    public List<Map> queryValleyUserRankList(Long actId) {
        String sql = "select user_id,sum(score) s from " + ValleyWarUser.EntryTableName + " where activity_id = "
                + actId + "group by user_id order by s desc";

        List<Map> resultMap = this.getReadDbTool().getList(sql, new Object[] {});
        return resultMap;
    }
    
    public List<Map> queryValleyUserRankList(Long actId, int rankMax, int alliGroup, int scoreLimit) {
        String sql = "select u.`name` uname, a.short_name aname, a.server_id sid from " + ValleyWarUserActScore.EntryTableName + " s, " 
                + ValleyUserInfo.EntryTableName + " u, " + ValleyAlliInfo.EntryTableName + " a where s.user_id = u.id and u.alliance_id = a.id and s.act_id = " 
                + actId + " and s.alli_group =" + alliGroup + " and s.score > " + scoreLimit + " order by s.score desc limit " + rankMax;
        List<Map> resultMap = this.getReadDbTool().getList(sql, new Object[] {});
        return resultMap;
    }
    
    public List<Map> queryValleyUserKillRankList(List<Long> warIds, int rankMax, int alliGroup) {
        String sql = "select u.`name` uname, a.short_name aname, a.server_id sid from " + ValleyWarUser.EntryTableName + " s, " 
                + ValleyUserInfo.EntryTableName + " u, " + ValleyAlliInfo.EntryTableName + " a where s.user_id = u.id and u.alliance_id = a.id and s.war_id in (" 
                + StringUtils.join(warIds, ",") + ") and s.score > 0 order by s.score desc limit " + rankMax;
        List<Map> resultMap = this.getReadDbTool().getList(sql, new Object[] {});
        return resultMap;
    }

    public List<ValleyFormation> findFormations(long alliId, long actId) {
        return this.getReadDbTool().queryList("select * from " + ValleyFormation.EntryTableName + " where act_id = "
                + actId + " and alliance_id =" + alliId, ValleyFormation.class, new Object[] {});
    }

    public ValleyFormation findFormation(long alliId, long actId, int nodeId) {
        List<ValleyFormation> list = findFormations(alliId, actId);
        for (ValleyFormation f : list) {
            if (f.getNodeId() == nodeId) {
                return f;
            }
        }
        return null;
    }

    public ValleyFormation findFormationByUserId(long alliId, long actId, long userId) {
        List<ValleyFormation> list = findFormations(alliId, actId);
        for (ValleyFormation f : list) {
            if (f.getUserId() == userId) {
                return f;
            }
        }
        return null;
    }

    public List<ValleyWarNode> findValleyWarNodes(long warId) {
        return this.getReadDbTool().queryList(
                "select * from " + ValleyWarNode.EntryTableName + " where war_id = " + warId, ValleyWarNode.class,
                new Object[] {});
    }

    public ValleyWarNode findValleyWarNode(long warId, int nodeId) {
        List<ValleyWarNode> list = findValleyWarNodes(warId);
        for (ValleyWarNode node : list) {
            if (node.getNodeId() == nodeId) {
                return node;
            }
        }
        return null;
    }

    public List<ValleyWarSpyInfo> findValleySpyInfo(long warId, int nodeId) {
        return this.getReadDbTool().queryList(
                "select * from " + ValleyWarSpyInfo.EntryTableName + " where war_id = ? and node_id = ?",
                ValleyWarSpyInfo.class, new Object[] { warId, nodeId });
    }

    public Map<Integer, Integer> findValleySpyInfo(long warId) {
        Map<Integer, Integer> map = Maps.newConcurrentMap();
        List<ValleyWarSpyInfo> info = this.getReadDbTool().queryList(
                "select * from " + ValleyWarSpyInfo.EntryTableName + " where war_id = ? ", ValleyWarSpyInfo.class,
                new Object[] { warId });
        for (ValleyWarSpyInfo i : info) {
            map.put((int) i.getNodeId(), 1);
        }
        return map;
    }

    public List<ValleyBattleLog> findValleyBattleLog(long warId) {
        return this.getReadDbTool().queryList(
                "select * from " + ValleyBattleLog.EntryTableName + " where war_id = ? order by battle_time asc",
                ValleyBattleLog.class, new Object[] { warId });
    }

    public List<ValleyWarFormationLog> findValleyWarFormationLog(long actId, long alliId) {
        return this.getReadDbTool().queryList(
                "select * from " + ValleyWarFormationLog.EntryTableName
                        + " where act_id = ? and alli_id = ? order by set_time asc",
                ValleyWarFormationLog.class, new Object[] { actId, alliId });
    }

    public void createGrade(ValleyGrade grade) {
        this.getWriteDbTool().save(grade);
    }

    public void updateValleyActServer(ValleyActServer valleyActServer) {
        this.getWriteDbTool().update(valleyActServer);
    }

    public void createValleyAlliInfo(ValleyAlliInfo info) {
        this.getWriteDbTool().save(info);
    }

    public void updateValleyAlliInfo(ValleyAlliInfo info) {
        this.getWriteDbTool().update(info);
    }

    public void updateValleyWarUser(ValleyWarUser user) {
        this.getWriteDbTool().update(user);
    }

    public ValleyWarUser findValleyWarUser(long userId, long warId) {
        List<ValleyWarUser> list = this.getReadDbTool().queryList("select * from " + ValleyWarUser.EntryTableName
                + " where war_id = " + warId + " and user_id =" + userId, ValleyWarUser.class, new Object[] {});
        for (ValleyWarUser l : list) {
            if (l.getWarId() == warId) {
                return l;
            }
        }
        return list.isEmpty() ? null : list.get(0);
    }

    public List<ValleyWarUser> findValleyWarUser(long warId) {
        List<ValleyWarUser> list = this.getReadDbTool().queryList(
                "select * from " + ValleyWarUser.EntryTableName + " where war_id = " + warId, ValleyWarUser.class,
                new Object[] {});

        return list;
    }

    public Map<Long, ValleyWarUser> findValleyWarUser(long userId, List<Long> warIdList) {

        Map<Long, ValleyWarUser> map = Maps.newConcurrentMap();
        if (warIdList.size() > 0) {
            List<ValleyWarUser> list = this.getReadDbTool().queryList(
                    "select * from " + ValleyWarUser.EntryTableName + " where war_id in ("
                            + GameUtility.convertListToString(warIdList) + ") and user_id =" + userId,
                    ValleyWarUser.class, new Object[] {});
            for (ValleyWarUser l : list) {
                map.put(l.getWarId(), l);
            }
        }
        return map;
    }
    
    public List<Map> getFinalAlliMsg(Long actId, int alliGroup) {
        String sql = "select g.grade,a.server_id,a.name,a.id,a.short_name,a.flag,a.custom_flag,a.custom_flag_effect from "
                + ValleyGrade.EntryTableName + " g," + ValleyAlliInfo.EntryTableName
                + " a where g.act_id = ? and g.alli_group = ? and g.grade > 1 and g.alli_id = a.id order by g.grade desc";
        List<Map> resultMap = this.getReadDbTool().getList(sql, new Object[] { actId, alliGroup });
        return resultMap;
    }

    public List<Map> getAlliMsgByGrade(Long actId, int grade, int alliGroup) {
        String sql = "select g.grade,a.server_id,a.name,a.id,a.short_name,a.flag,a.custom_flag,a.custom_flag_effect from "
                + ValleyGrade.EntryTableName + " g," + ValleyAlliInfo.EntryTableName
                + " a where g.act_id = ? and g.alli_group = ?  and g.grade >= ? and g.alli_id = a.id order by final_group_id asc";
        List<Map> resultMap = this.getReadDbTool().getList(sql, new Object[] { actId, alliGroup, grade, });
        return resultMap;
    }
    
    public List<Map> getAlliRankByGrade(Long actId, int grade, int alliGroup) {
        String sql = "select g.grade,a.server_id,a.name,a.id,a.short_name,a.flag,a.custom_flag,a.custom_flag_effect,a.power,a.member_count from "
                + ValleyGrade.EntryTableName + " g," + ValleyAlliInfo.EntryTableName
                + " a where g.act_id = ? and g.alli_group = ? and g.grade >= ? and g.alli_id = a.id order by g.grade desc,a.power desc";
        List<Map> resultMap = this.getReadDbTool().getList(sql, new Object[] { actId, alliGroup, grade });
        return resultMap;
    }

    public ValleyWarUseItemLog findUserItemLog(long userId, int date, long warId) {
        List<ValleyWarUseItemLog> list = this.getReadDbTool()
                .queryList(
                        "select * from " + ValleyWarUseItemLog.EntryTableName + " where user_id = " + userId
                                + " and fdate = " + date + " and war_id = " + warId,
                        ValleyWarUseItemLog.class, new Object[] {});
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    public List<ValleyWarRetreatItem> valleyWarRetreatItemList() {
        List<ValleyWarRetreatItem> list = this.getReadDbTool().queryList(
                "select * from " + ValleyWarRetreatItem.EntryTableName + " where server_id = "
                        + ConstantConfig.server_id + " and retreat = 0 limit 100",
                ValleyWarRetreatItem.class, new Object[] {});
        return list;
    }

    public ValleyWarInspire findValleyWarInspire(long activityId, long allianceId) {
        List<ValleyWarInspire> lst = this.getReadDbTool().queryList(
                "select * from " + ValleyWarInspire.EntryTableName + " where act_id = ? and alli_id = ?",
                ValleyWarInspire.class, new Object[] { activityId, allianceId });
        return lst.size() > 0 ? lst.get(0) : null;
    }

    public List<ValleyItemTakeEffect> valleyItemTakeEffectList() {
        List<ValleyItemTakeEffect> list = this.getReadDbTool().queryList(
                "select * from " + ValleyItemTakeEffect.EntryTableName + " where server_id = "
                        + ConstantConfig.server_id + " and complete = 0 limit 100",
                ValleyItemTakeEffect.class, new Object[] {});
        return list;
    }

    public List<ValleyAllianceNode> findAllianceNodes(long alliId, long actId) {
        List<ValleyAllianceNode> ret = this.getReadDbTool().queryList("select * from "
                + ValleyAllianceNode.EntryTableName + " where alliance_id = " + alliId + " and act_id = " + actId,
                ValleyAllianceNode.class, new Object[] {});

        return ret;
    }

    public ValleyWarUserActScore findValleyWarUserActScore(long userId, long actId) {
        List<ValleyWarUserActScore> list = this.getWriteDbTool().queryList("select * from "
                + ValleyWarUserActScore.EntryTableName + " where act_id = " + actId + " and user_id =" + userId,
                ValleyWarUserActScore.class, new Object[] {});
        return list.isEmpty() ? null : list.get(0);
    }

    public void updateValleyWarUserActScore(ValleyWarUserActScore userActScore) {
        this.getWriteDbTool().update(userActScore);
    }

    public List<ValleyGrade> findValleyGrade(long actId, int alliGroup) {
        return this.getReadDbTool().queryList("select * from " + ValleyGrade.EntryTableName + 
                " where act_id=? and alli_group=?", ValleyGrade.class, new Object[] { actId, alliGroup });
    }
    
    public List<ValleyAlliInfo> findValleyAlliInfo(long actId, int serverId, int alliGroup) {
        return this.getReadDbTool().queryList(
                "select * from " + ValleyAlliInfo.EntryTableName + " where id in (select alli_id from "
                        + ValleyGrade.EntryTableName + " where act_id=? and server_id=? and alli_group=?);",
                ValleyAlliInfo.class, new Object[] { actId, serverId, alliGroup });
    }
    
    public void updateValleyFormation(ValleyFormation valleyFormation) {
        this.getWriteDbTool().update(valleyFormation);
    }
    
    public List<Long> findWarIdList(long actId, int alliGroup, long startTime) {
        List<ValleyWar> wars = this.getReadDbTool().queryList("select * from " + ValleyWar.EntryTableName + " where act_id=? and alli_group=? and start_time=?;", 
                ValleyWar.class, new Object[] { actId, alliGroup, startTime });
        List<Long> ids = Lists.newArrayList();
        for (ValleyWar war : wars) {
            ids.add(war.getId());
        }
        return ids;
    }
    
    public int getFormationCountInNodeJDBC(long alliId,long actId) {
        List<ValleyFormation> formations = this.getReadDbTool().queryList("select * from " + ValleyFormation.EntryTableName + " where act_id = "
                + actId + " and alliance_id =" + alliId + " and node_id > 0", ValleyFormation.class, new Object[] {});
        return formations.size();
    }
}
