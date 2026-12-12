package com.camelgames.doomsdayserver.unrivaledMonthly;

import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityCrew;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityRank;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityShow;
import com.camelgames.doomsdayserver.unrivaledMonthly.centerdb.UnrivaledMonthlyActivity;
import com.camelgames.doomsdayserver.unrivaledMonthly.centerdb.UnrivaledMonthlyRecord;
import com.camelgames.doomsdayserver.unrivaledMonthly.centerdb.UnrivaledMonthlyUser;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class UnrivaledMonthlyDBToolManager {


    public static UnrivaledMonthlyDBToolManager instance = new UnrivaledMonthlyDBToolManager();

    public JdbcDBTool getWriteDbTool() {
        return GameStorageManager.getInstance().getCrossKingdomWarDbTool();
    }

    public JdbcDBTool getReadDbTool() {
        return GameStorageManager.getInstance().getReadCrossKingdomWarDbTool();
    }
    public ConcurrentHashMap<Long, Map<Integer, ViewUnrivaledMonthlyActivityRank>> rankMap = new ConcurrentHashMap<>();

    public void updateUnrivaledMonthlyActivity(UnrivaledMonthlyActivity activity) {
        this.getWriteDbTool().update(activity);
    }

    public void refreshRankMap(long activityId, int groupId, int rankMinScore) {
        String sql = "select l.rank_score, l.hero1_gid, l.hero1_skin_gid, l.hero2_gid, l.hero2_skin_gid, l.hero3_gid, l.hero3_skin_gid, l.hero4_gid, l.hero4_skin_gid," +
                " u.id, u.name, u.sys_icon, u.cus_icon, u.server_id, u.icon_box, u.alliance_short_name from "
                + UnrivaledMonthlyRecord.EntryTableName + " l, " + UnrivaledMonthlyUser.EntryTableName +
                " u where l.user_id=u.id and l.activity_id=? and l.group_id=? and l.rank_score >= ? order by l.rank_score desc, id limit 1000;";
        Map<Integer, ViewUnrivaledMonthlyActivityRank> resultMap = Maps.newHashMap();
        List<Map> rankDatas = UnrivaledMonthlyDBToolManager.instance.getReadDbTool().getList(sql, new Object[] {activityId, groupId, rankMinScore});
        int rank = 1;
        for (Map rankData : rankDatas) {
            ViewUnrivaledMonthlyActivityRank viewRank = new ViewUnrivaledMonthlyActivityRank();
            ViewUserSimple viewUser = new ViewUserSimple();
            viewUser.id = ((Number)rankData.get("id")).longValue();
            viewUser.name = rankData.get("name").toString();
            viewUser.icon = ((Number)rankData.get("sys_icon")).longValue();
            viewUser.customIcon = ((Number)rankData.get("cus_icon")).longValue();
            viewUser.serverId = ((Number)rankData.get("server_id")).intValue();
            viewUser.iconBox = ((Number)rankData.get("icon_box")).intValue();
            viewUser.commnRankScore = ((Number)rankData.get("rank_score")).longValue();
            viewUser.commonRankIndex = rank;
            if (rankData.get("alliance_short_name") != null) {
                viewUser.allianceShortName = rankData.get("alliance_short_name").toString();
            }
            viewRank.user = viewUser;
            ViewUnrivaledMonthlyActivityCrew viewCrew = new ViewUnrivaledMonthlyActivityCrew();
            viewCrew.hero1Gid = ((Number)rankData.get("hero1_gid")).intValue();
            viewCrew.hero1SkinGid = ((Number)rankData.get("hero1_skin_gid")).intValue();
            viewCrew.hero2Gid = ((Number)rankData.get("hero2_gid")).intValue();
            viewCrew.hero2SkinGid = ((Number)rankData.get("hero2_skin_gid")).intValue();
            viewCrew.hero3Gid = ((Number)rankData.get("hero3_gid")).intValue();
            viewCrew.hero3SkinGid = ((Number)rankData.get("hero3_skin_gid")).intValue();
            viewCrew.hero4Gid = ((Number)rankData.get("hero4_gid")).intValue();
            viewCrew.hero4SkinGid = ((Number)rankData.get("hero4_skin_gid")).intValue();
            viewRank.crew = viewCrew;
            resultMap.put(rank, viewRank);
            rank++;
        }
        rankMap.put(activityId, resultMap);
    }

    public List<ViewUnrivaledMonthlyActivityRank> getUnrivaledMonthlyActivityRanks(long activityId) {
        List<ViewUnrivaledMonthlyActivityRank> views = Lists.newArrayList();
        Map<Integer, ViewUnrivaledMonthlyActivityRank> ranks = rankMap.get(activityId);
        if (ranks != null) {
            views = ranks.values().stream().collect(Collectors.toList());
            views.sort(Comparator.comparingInt(m -> m.user.commonRankIndex));
        }
        return views;
    }

    public List<ViewUnrivaledMonthlyActivityShow> getUnrivaledMonthlyTop3(long activityId) {
        List<ViewUnrivaledMonthlyActivityShow> result = Lists.newArrayList();
        List<Integer> top3 = Lists.newArrayList(1,2,3);
        Map<Integer, ViewUnrivaledMonthlyActivityRank> ranks = rankMap.get(activityId);
        top3.forEach(e-> {
            if (ranks != null) {
                ViewUnrivaledMonthlyActivityRank viewRank = ranks.get(e);
                if (viewRank != null) {
                    ViewUnrivaledMonthlyActivityShow viewShow = new ViewUnrivaledMonthlyActivityShow();
                    viewShow.id = viewRank.user.id;
                    viewShow.rank = viewRank.user.commonRankIndex;
                    viewShow.serverId = viewRank.user.serverId;
                    viewShow.allianceShortName = viewRank.user.allianceShortName;
                    viewShow.icon = viewRank.user.icon;
                    viewShow.customIcon = viewRank.user.customIcon;
                    viewShow.iconBox = viewRank.user.iconBox;
                    viewShow.name = viewRank.user.name;
                    viewShow.heroGid = viewRank.crew.hero1Gid;
                    viewShow.heroSkinGid = viewRank.crew.hero1SkinGid;
                    result.add(viewShow);
                }
            }
        });
        return result;
    }
}
