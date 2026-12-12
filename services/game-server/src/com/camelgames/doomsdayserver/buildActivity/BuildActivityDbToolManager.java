package com.camelgames.doomsdayserver.buildActivity;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildAct;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildActBuilding;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildActBuildingLog;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildActServer;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildActUserInfo;
import com.camelgames.doomsdayserver.buildActivity.bean.centerdb.BuildActUserScore;
import com.camelgames.doomsdayserver.buildActivity.view.ViewBuildActivityFloor;
import com.camelgames.doomsdayserver.configs.ConstantConfig;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentMap;

public class BuildActivityDbToolManager {

    private Map<Integer, List<ViewUserSimple>> userRanks = Maps.newConcurrentMap();
    private Map<Integer, Long> userRankRefTime = Maps.newConcurrentMap();

    public static BuildActivityDbToolManager instance = new BuildActivityDbToolManager();

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }

    public void update(BuildActServer actServer) {
        this.getWriteDbTool().update(actServer);
    }

    public ConcurrentMap<Long, BuildAct> findAllAct() {
        List<BuildAct> list = this.getReadDbTool()
                .queryList(
                        "select a.* from " + BuildAct.EntryTableName + " a, "
                                + BuildActServer.EntryTableName
                                + " s where a.act_id=s.activity_id and s.server_id=" + ConstantConfig.server_id,
                        BuildAct.class, new Object[] {});
        ConcurrentMap<Long, BuildAct> map = Maps.newConcurrentMap();
        for (BuildAct l : list) {
            map.put(l.getActId(), l);
        }
        return map;
    }

    public static void main(String[] args) {
        int startFloor = 10;
        int endFloor = 11;
        for (int i = endFloor; i >= startFloor;i--) {
            System.out.println(i);
        }
    }

    public List<ViewBuildActivityFloor> findLog(long actId, int groupId, boolean fromWrite) {
        List<ViewBuildActivityFloor> views = Lists.newArrayList();
        JdbcDBTool dbTool = fromWrite ? getWriteDbTool() : getReadDbTool();
        int floorCount = 10;
        List<Map> resultMap = dbTool.getList("select l.start_floor, l.end_floor, u.id, u.name, u.sys_icon, u.cus_icon, u.server_id, u.icon_box, u.alliance_short_name from "
                        + BuildActBuildingLog.EntryTableName + " l, " + BuildActUserInfo.EntryTableName +
                        " u where l.user_id=u.id and l.act_id=? and l.group_id=? order by l.id desc limit ?;",
                new Object[] { actId, groupId, floorCount });
        for (Map result : resultMap) {
            if (floorCount == 0) {
                break;
            }
            int startFloor = ((Number) result.get("start_floor")).intValue();
            int endFloor = ((Number) result.get("end_floor")).intValue();
            for (int i = endFloor; i >= startFloor; i--) {
                ViewBuildActivityFloor view = new ViewBuildActivityFloor();
                view.floor = i;
                view.userId = ((Number) result.get("id")).longValue();
                view.name = result.get("name").toString();
                view.icon = ((Number) result.get("sys_icon")).longValue();
                view.customIcon = ((Number) result.get("cus_icon")).longValue();
                view.serverId = ((Number) result.get("server_id")).intValue();
                view.iconBox = ((Number) result.get("icon_box")).intValue();
                if (result.get("alliance_short_name") != null) {
                    view.alliancShortName = result.get("alliance_short_name").toString();
                }
                views.add(view);
                floorCount--;
                if (floorCount == 0) {
                    break;
                }
            }
        }
        return views;
    }

    public BuildActBuilding findBuilding(long actId, int groupId) {
        List<BuildActBuilding> buildings = this.getReadDbTool().findBy(BuildActBuilding.class,
                new String[] { "act_id", "group_id" }, new Object[] { actId, groupId });
        if (buildings != null && buildings.size() > 0) {
            return buildings.get(0);
        }
        return null;
    }

    public BuildActUserScore findUserScore(long actId, long userId) {
        List<BuildActUserScore> scores = this.getReadDbTool().findBy(BuildActUserScore.class,
                new String[] { "user_id", "act_id" }, new Object[] { userId, actId });
        if (scores != null && scores.size() > 0) {
            return scores.get(0);
        }
        return null;
    }

    public List<ViewUserSimple> queryRank(long actId, int groupId, int rankMax, int scoreLimit, boolean inCache) {
        if (inCache) {
            return userRanks.getOrDefault(groupId, Lists.newArrayList());
        }
        if (userRankRefTime.containsKey(groupId) && Time.nowLong() <= userRankRefTime.get(groupId) + Time.Minute) {
            return userRanks.get(groupId);
        }
        List<ViewUserSimple> list = Lists.newArrayList();
        String sql = "select u.id, u.`name`, u.sys_icon, u.cus_icon, u.icon_box, s.score, u.server_id, u.alliance_name, " +
                "u.alliance_short_name from " + BuildActUserScore.EntryTableName + " s, " + BuildActUserInfo.EntryTableName +
                " u where s.user_id=u.id and s.act_id=? and s.group_id=? and s.score > ? order by s.score desc, s.refresh_time asc limit ?;";
        List<Map> resultMap = this.getReadDbTool().getList(sql, new Object[] { actId, groupId, scoreLimit, rankMax });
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
            if (resultItem.get("alliance_name") != null) {
                view.allianceFullName = resultItem.get("alliance_name").toString();
            }
            if (resultItem.get("alliance_short_name") != null) {
                view.allianceShortName = resultItem.get("alliance_short_name").toString();
            }
            index++;
            view.commonRankIndex = index;
            list.add(view);
        }
        userRanks.put(groupId, list);
        userRankRefTime.put(groupId, Time.nowLong());
        return list;
    }
}
