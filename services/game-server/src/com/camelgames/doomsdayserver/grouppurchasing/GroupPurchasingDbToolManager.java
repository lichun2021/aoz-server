package com.camelgames.doomsdayserver.grouppurchasing;

import com.camelgames.doomsdayserver.GameEnums.GroupPurchasingLotteryType;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAchieve;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAct;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingActServer;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingAlliInfo;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossAllianceReward;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossAllianceScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossServerReward;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossServerScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingCrossUserScore;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingLottery;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingLotteryResult;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingScoreOperate;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingServerConfig;
import com.camelgames.doomsdayserver.grouppurchasing.bean.centerdb.GroupPurchasingUserInfo;
import com.camelgames.doomsdayserver.grouppurchasing.view.ViewGroupPurchasingServerScoreInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;

public class GroupPurchasingDbToolManager {

    public static GroupPurchasingDbToolManager instance = new GroupPurchasingDbToolManager();

    private Map<Integer, List<ViewUserSimple>> userRanks = Maps.newConcurrentMap();
    private Map<Integer, Long> userRankRefTime = Maps.newConcurrentMap();

    private Map<Integer, List<ViewAlliance>> alliRanks = Maps.newConcurrentMap();
    private Map<Integer, Long> alliRankRefTime = Maps.newConcurrentMap();

    private Map<Integer, List<ViewGroupPurchasingServerScoreInfo>> serverRanks = Maps.newConcurrentMap();
    private Map<Integer, Long> serverRankRefTime = Maps.newConcurrentMap();

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public ConcurrentMap<Integer, GroupPurchasingServerConfig> loadServerConfig() {
        ConcurrentMap<Integer, GroupPurchasingServerConfig> map = Maps.newConcurrentMap();
        List<GroupPurchasingServerConfig> list = this.getReadDbTool().queryList(
                "select * from " + GroupPurchasingServerConfig.EntryTableName + " where status=1",
                GroupPurchasingServerConfig.class, new Object[] {});
        for (GroupPurchasingServerConfig l : list) {
            map.put(l.getId(), l);
        }
        return map;
    }

    public ConcurrentMap<Long, Map<Integer, GroupPurchasingLottery>> findAllLottery() {
        List<GroupPurchasingLottery> list = this.getReadDbTool().queryList(
                "select * from " + GroupPurchasingLottery.EntryTableName
                        + " where act_id in (select distinct activity_id from "
                        + GroupPurchasingActServer.EntryTableName + " where server_id=?)",
                GroupPurchasingLottery.class, new Object[] { ConstantConfig.server_id });
        ConcurrentMap<Long, Map<Integer, GroupPurchasingLottery>> map = Maps.newConcurrentMap();
        for (GroupPurchasingLottery l : list) {
            Map<Integer, GroupPurchasingLottery> lmap = map.get(l.getActId());
            if (lmap == null) {
                lmap = Maps.newConcurrentMap();
                map.put(l.getActId(), lmap);
            }
            lmap.put(l.getGroupId(), l);
        }
        return map;
    }

    public ConcurrentMap<Long, GroupPurchasingAct> findAllAct() {
        List<GroupPurchasingAct> list = this.getReadDbTool()
                .queryList(
                        "select a.* from " + GroupPurchasingAct.EntryTableName + " a, "
                                + GroupPurchasingActServer.EntryTableName
                                + " s where a.act_id=s.activity_id and s.server_id=" + ConstantConfig.server_id,
                        GroupPurchasingAct.class, new Object[] {});
        ConcurrentMap<Long, GroupPurchasingAct> map = Maps.newConcurrentMap();
        for (GroupPurchasingAct l : list) {
            map.put(l.getActId(), l);
        }
        return map;
    }

    public void create(GroupPurchasingScoreOperate op) {
        this.getWriteDbTool().save(op);
    }

    public ConcurrentMap<Long, Map<Long, GroupPurchasingCrossAllianceReward>> loadAllianceReward() {
        List<GroupPurchasingCrossAllianceReward> list = this.getReadDbTool()
                .queryList("select r.* from " + GroupPurchasingCrossAllianceReward.EntryTableName + " r, "
                        + GroupPurchasingAlliInfo.EntryTableName + " a where  r.alliance_id=a.id and a.server_id=?;",
                        GroupPurchasingCrossAllianceReward.class, new Object[] { ConstantConfig.server_id });
        ConcurrentMap<Long, Map<Long, GroupPurchasingCrossAllianceReward>> map = Maps.newConcurrentMap();
        for (GroupPurchasingCrossAllianceReward reward : list) {
            Map<Long, GroupPurchasingCrossAllianceReward> m = map.get(reward.getActId());
            if (m == null) {
                m = Maps.newHashMap();
                map.put(reward.getActId(), m);
            }
            m.put(reward.getAllianceId(), reward);
        }
        return map;
    }

    public ConcurrentMap<Long, Map<Long, GroupPurchasingCrossAllianceScore>> loadAllianceScore() {
        List<GroupPurchasingCrossAllianceScore> list = this.getReadDbTool()
                .queryList("select s.* from " + GroupPurchasingCrossAllianceScore.EntryTableName + " s, "
                        + GroupPurchasingAlliInfo.EntryTableName + " a where s.alliance_id=a.id and a.server_id=?;",
                        GroupPurchasingCrossAllianceScore.class, new Object[] { ConstantConfig.server_id });
        ConcurrentMap<Long, Map<Long, GroupPurchasingCrossAllianceScore>> map = Maps.newConcurrentMap();
        for (GroupPurchasingCrossAllianceScore score : list) {
            Map<Long, GroupPurchasingCrossAllianceScore> m = map.get(score.getActId());
            if (m == null) {
                m = Maps.newHashMap();
                map.put(score.getActId(), m);
            }
            m.put(score.getAllianceId(), score);
        }
        return map;
    }

    public ConcurrentMap<Long, Map<Long, GroupPurchasingCrossUserScore>> loadUserScore() {
        List<GroupPurchasingCrossUserScore> list = this.getReadDbTool().queryList(
                "select s.* from " + GroupPurchasingCrossUserScore.EntryTableName + " s, "
                        + GroupPurchasingUserInfo.EntryTableName + " u where s.user_id=u.id and u.server_id=?;",
                GroupPurchasingCrossUserScore.class, new Object[] { ConstantConfig.server_id });
        ConcurrentMap<Long, Map<Long, GroupPurchasingCrossUserScore>> map = Maps.newConcurrentMap();
        for (GroupPurchasingCrossUserScore score : list) {
            Map<Long, GroupPurchasingCrossUserScore> m = map.get(score.getActId());
            if (m == null) {
                m = Maps.newHashMap();
                map.put(score.getActId(), m);
            }
            m.put(score.getUserId(), score);
        }
        return map;
    }
    
    public ConcurrentMap<Long, GroupPurchasingCrossServerReward> loadServerReward() {
        List<GroupPurchasingCrossServerReward> list = this.getReadDbTool().queryList(
                "select * from " + GroupPurchasingCrossServerReward.EntryTableName + " where server_id=?;",
                GroupPurchasingCrossServerReward.class, new Object[] { ConstantConfig.server_id });
        ConcurrentMap<Long, GroupPurchasingCrossServerReward> map = Maps.newConcurrentMap();
        for (GroupPurchasingCrossServerReward reward : list) {
            map.put(reward.getActId(), reward);
        }
        return map;
    }

    public ConcurrentMap<Long, GroupPurchasingCrossServerScore> loadServerScore() {
        List<GroupPurchasingCrossServerScore> list = this.getReadDbTool().queryList(
                "select * from " + GroupPurchasingCrossServerScore.EntryTableName + " where server_id=?;",
                GroupPurchasingCrossServerScore.class, new Object[] { ConstantConfig.server_id });
        ConcurrentMap<Long, GroupPurchasingCrossServerScore> map = Maps.newConcurrentMap();
        for (GroupPurchasingCrossServerScore score : list) {
            map.put(score.getActId(), score);
        }
        return map;
    }

    public List<ViewUserSimple> queryUserRank(long actId, int groupId, int rankMax) {
        if (userRankRefTime.containsKey(groupId) && Time.nowLong() <= userRankRefTime.get(groupId) + Time.Minute) {
            return userRanks.get(groupId);
        }

        List<ViewUserSimple> list = Lists.newArrayList();
        String sql = "select u.id, u.`name`, u.sys_icon, u.cus_icon, u.icon_box, s.score, u.server_id, u.alliance_id from "
                + GroupPurchasingCrossUserScore.EntryTableName + " s, " + GroupPurchasingUserInfo.EntryTableName
                + " u where s.act_id=? and s.group_id=? and s.user_id=u.id and s.score > 0 order by s.score desc, s.refresh_time asc limit ?;";
        List<Map> resultMap = this.getReadDbTool().getList(sql, new Object[] { actId, groupId, rankMax });
        int index = 0;
        for (int i = 0; i < resultMap.size(); i++) {
            Map resultItem = resultMap.get(i);
            ViewUserSimple view = new ViewUserSimple();
            view.id = ((Number) resultItem.get("id")).longValue();
            view.name = (String) resultItem.get("name");
            view.icon = ((Number) resultItem.get("sys_icon")).longValue();
            view.customIcon = ((Number) resultItem.get("cus_icon")).longValue();
            view.iconBox = ((Number) resultItem.get("icon_box")).intValue();
            view.commnRankScore = ((Number) resultItem.get("score")).longValue();
            view.serverId = ((Number) resultItem.get("server_id")).intValue();
            long allianceId = ((Number) resultItem.get("alliance_id")).longValue();
            if (allianceId > 0) {
                AllianceInfo alli = AllianceService.instance.getAllianceInfo(allianceId);
                if (alli != null) {
                    view.allianceId = allianceId;
                    view.allianceShortName = alli.getShortName();
                    view.allianceFullName = alli.getName();
                }
            }
            index++;
            view.commonRankIndex = index;
            list.add(view);
        }
        userRanks.put(groupId, list);
        userRankRefTime.put(groupId, Time.nowLong());
        return list;
    }

    public String getAllianceCustomFlagStr(String flag, long customFlag, int customFlagEffect) {
        if (customFlag != AllianceInfo.NoCustomFlag) {
            int flagEffect = customFlagEffect == AllianceInfo.NoCustomFlagEffect ? AllianceInfo.DefaultFlagEffect
                    : customFlagEffect;
            return flag + ";" + customFlag + "," + flagEffect;
        }
        return flag;
    }

    public List<ViewAlliance> queryAllianceRank(long actId, int groupId, int rankMax) {
        if (alliRankRefTime.containsKey(groupId) && Time.nowLong() <= alliRankRefTime.get(groupId) + Time.Minute) {
            return alliRanks.get(groupId);
        }
        List<ViewAlliance> list = Lists.newArrayList();
        String sql = "select a.id, a.`name`, a.`short_name`, a.server_id, a.flag, a.custom_flag, a.custom_flag_effect, s.score from "
                + GroupPurchasingCrossAllianceScore.EntryTableName + " s, " + GroupPurchasingAlliInfo.EntryTableName
                + " a where s.act_id=? and s.group_id=? and s.alliance_id=a.id and s.score>0 order by s.score desc, s.refresh_time limit ?;";
        List<Map> resultMap = this.getReadDbTool().getList(sql, new Object[] { actId, groupId, rankMax });
        int index = 0;
        for (int i = 0; i < resultMap.size(); i++) {
            Map resultItem = resultMap.get(i);
            ViewAlliance view = new ViewAlliance();
            view.id = ((Number) resultItem.get("id")).longValue();
            view.name = (String) resultItem.get("name");
            view.shortName = (String) resultItem.get("short_name");
            view.serverId = ((Number) resultItem.get("server_id")).intValue();
            String flag = (String) resultItem.get("flag");
            long customFlag = ((Number) resultItem.get("custom_flag")).longValue();
            int customFlagEffect = ((Number) resultItem.get("custom_flag_effect")).intValue();
            view.flag = this.getAllianceCustomFlagStr(flag, customFlag, customFlagEffect);
            view.commnRankScore = ((Number) resultItem.get("score")).longValue();
            index++;
            view.commonRankIndex = index;
            list.add(view);
        }
        alliRanks.put(groupId, list);
        alliRankRefTime.put(groupId, Time.nowLong());
        return list;
    }

    public List<ViewGroupPurchasingServerScoreInfo> queryServerRank(long actId, int groupId, int rankMax) {
        if (serverRankRefTime.containsKey(groupId) && Time.nowLong() <= serverRankRefTime.get(groupId) + Time.Minute) {
            return serverRanks.get(groupId);
        }
        List<ViewGroupPurchasingServerScoreInfo> list = Lists.newArrayList();
        String sql = "select * from " + GroupPurchasingCrossServerScore.EntryTableName
                + " where act_id=? and group_id=? and score > 0 order by score desc, refresh_time asc limit ?;";
        List<Map> resultMap = this.getReadDbTool().getList(sql, new Object[] { actId, groupId, rankMax });
        int index = 0;
        for (int i = 0; i < resultMap.size(); i++) {
            Map resultItem = resultMap.get(i);
            ViewGroupPurchasingServerScoreInfo view = new ViewGroupPurchasingServerScoreInfo();
            view.id = ((Number) resultItem.get("server_id")).intValue();
            view.commnRankScore = ((Number) resultItem.get("score")).longValue();
            index++;
            view.commonRankIndex = index;
            list.add(view);
        }
        serverRanks.put(groupId, list);
        serverRankRefTime.put(groupId, Time.nowLong());
        return list;
    }

    public ConcurrentMap<Long, Map<Integer, GroupPurchasingAchieve>> findAllAchieve() {
        List<GroupPurchasingAchieve> list = this.getReadDbTool().queryList(
                "select * from " + GroupPurchasingAchieve.EntryTableName
                        + " where act_id in (select distinct activity_id from "
                        + GroupPurchasingActServer.EntryTableName + " where server_id=?)",
                GroupPurchasingAchieve.class, new Object[] { ConstantConfig.server_id });
        ConcurrentMap<Long, Map<Integer, GroupPurchasingAchieve>> map = Maps.newConcurrentMap();
        for (GroupPurchasingAchieve l : list) {
            Map<Integer, GroupPurchasingAchieve> lmap = map.get(l.getActId());
            if (lmap == null) {
                lmap = Maps.newConcurrentMap();
                map.put(l.getActId(), lmap);
            }
            lmap.put(l.getGroupId(), l);
        }
        return map;
    }

    public GroupPurchasingAlliInfo getAlliInfo(long allianceId) {
        return this.getReadDbTool().findUniqueBy(GroupPurchasingAlliInfo.class, "id", allianceId);
    }

    public void update(GroupPurchasingActServer actSvr) {
        this.getWriteDbTool().update(actSvr);
    }

    public List<GroupPurchasingLotteryResult> queryLotteryResults(long actId) {
        List<GroupPurchasingLotteryResult> list = this.getReadDbTool().findBy(GroupPurchasingLotteryResult.class,
                new String[] { "act_id", "server_id" }, new Object[] { actId, ConstantConfig.server_id });
        return list;
    }

    public GroupPurchasingLotteryResult queryLotteryResults(long actId, long userId) {
        List<GroupPurchasingLotteryResult> list = this.getReadDbTool().findBy(GroupPurchasingLotteryResult.class,
                new String[] { "act_id", "user_id" }, new Object[] { actId, userId });
        if (list != null && list.size() > 0) {
            return list.get(0);
        }
        return null;
    }

    public List<ViewUserSimple> queryLotteryResults(long actId, int groupId) {
        List<ViewUserSimple> res = Lists.newArrayList();
        String sql = "select r.user_id, r.lottery_type, u.`name`, u.`alliance_id`, u.server_id from group_purchasing_lottery_result r, "
                + "group_purchasing_user_info u where r.user_id=u.id and r.act_id=? and r.group_id=? and lottery_type < ?;";
        List<Map> resultMap = this.getReadDbTool().getList(sql,
                new Object[] { actId, groupId, GroupPurchasingLotteryType.NONE.id() });
        for (int i = 0; i < resultMap.size(); i++) {
            Map resultItem = resultMap.get(i);
            ViewUserSimple view = new ViewUserSimple();
            view.id = ((Number) resultItem.get("user_id")).longValue();
            view.commonRankIndex = ((Number) resultItem.get("lottery_type")).intValue();
            view.name = resultItem.get("name").toString();
            long allianceId = ((Number) resultItem.get("alliance_id")).longValue();
            if (allianceId > 0) {
                AllianceInfo alli = AllianceService.instance.getAllianceInfo(allianceId);
                view.allianceShortName = alli.getShortName();
                view.allianceFullName = alli.getName();
            }
            view.serverId = ((Number) resultItem.get("server_id")).intValue();
            res.add(view);
        }
        return res;
    }
}
