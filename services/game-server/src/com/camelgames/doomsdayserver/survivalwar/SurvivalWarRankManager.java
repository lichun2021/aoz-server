package com.camelgames.doomsdayserver.survivalwar;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewRankInfo;
import com.camelgames.doomsdayserver.service.alliance.AllianceBuffService;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAct;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalAlliInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalUserInfo;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarAlliLadder;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagAlli;
import com.camelgames.doomsdayserver.survivalwar.bean.centerdb.SurvivalWarFlagUser;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.mysql.JdbcDBTool;
import com.camelgames.tools.Time;
import com.google.common.collect.Maps;

import java.util.List;
import java.util.Map;

public class SurvivalWarRankManager {

    public static SurvivalWarRankManager instance = new SurvivalWarRankManager();

    private final int RANK_LIMIT = 100;
    // key: warId
    private final Map<Long, ViewRankInfo> allianceRank = Maps.newConcurrentMap();
    private final Map<Long, ViewRankInfo> userRank = Maps.newConcurrentMap();
    // 赛季总排行榜 所有服务器的联盟根据联盟段位分在一起排名
    // key: seasonId
    private final Map<Long, ViewRankInfo> allianceTotalRank = Maps.newConcurrentMap();

    // public void refreshRank(long warId) {
    //     this.allianceRank.put(warId, queryAllianceRank(warId));
    //     this.userRank.put(warId, queryUserRank(warId));
    // }

    public void refreshRank(long activityId) {
        this.allianceTotalRank.put(activityId, queryTotalRank(activityId));
    }

    public ViewRankInfo broadcastUserRank(long warId) {
        ViewRankInfo rankInfo = userRank(warId, 0);
        ViewRankInfo broadcast = new ViewRankInfo();
        if (rankInfo.ranks.isEmpty()) {
            return broadcast;
        }
        broadcast.ranks = rankInfo.ranks.subList(0, Math.min(rankInfo.ranks.size(), 3));
        return broadcast;
    }

    // 主界面\战场内 个人积分排行榜 每场的个人积分排名TOP100
    // 匹配结束后，比赛未开始，界面信息为空
    public ViewRankInfo userRank(long warId, long userId) {
        SurvivalAct survivalAct = SurvivalWarDataManager.instance.getCurAct();
        if (survivalAct == null) {
            return new ViewRankInfo();
        }
        ViewRankInfo rankInfo = this.userRank.get(warId);
        if (rankInfo == null || expired(rankInfo.timestamp)) {
            rankInfo = queryUserRank(warId);
            if (rankInfo == null) {
                rankInfo = new ViewRankInfo();
            }
            rankInfo.timestamp = Time.nowInt();
            userRank.put(warId, rankInfo);
        }
        // 暂时用不到
        // rankInfo.info = new MessageBase();
        // for (MessageBase userInfo : rankInfo.ranks) {
        //     if (((ViewUserSimple) userInfo).id == userId) {
        //         rankInfo.info = userInfo;
        //         break;
        //     }
        // }
        return rankInfo;
    }

    // public ViewRankInfo allianceRank(long warId, long allianceId) {
    //     ViewRankInfo rankInfo = this.allianceRank.get(warId);
    //     if (rankInfo == null || expired(rankInfo.timestamp)) {
    //         rankInfo = queryAllianceRank(warId);
    //         if (rankInfo == null) {
    //             rankInfo = new ViewRankInfo();
    //         }
    //         rankInfo.timestamp = Time.nowInt();
    //         allianceRank.put(warId, rankInfo);
    //     }
    //     for (MessageBase allianceInfo : rankInfo.ranks) {
    //         if (((ViewAlliance) allianceInfo).id == allianceId) {
    //             rankInfo.info = allianceInfo;
    //             break;
    //         }
    //     }
    //     return rankInfo;
    // }

    public ViewRankInfo allianceTotalRank(long activityId, long allianceId) {
        ViewRankInfo rankInfo = this.allianceTotalRank.get(activityId);
        if (rankInfo == null || rankInfo.ranks.isEmpty()) {
            return new ViewRankInfo();
        }
        ViewRankInfo view = new ViewRankInfo();
        view.ranks = rankInfo.ranks.subList(0, Math.min(RANK_LIMIT, rankInfo.ranks.size()));
        view.info = new MessageBase();
        for (MessageBase allianceInfo : rankInfo.ranks) {
            if (((ViewAlliance) allianceInfo).id == allianceId) {
                view.info = allianceInfo;
                break;
            }
        }
        return view;
    }

    private boolean expired(int time) {
        return time + (int) (Time.Minute / Time.Second) < Time.nowInt();
    }

    private ViewRankInfo queryUserRank(long warId) {
        // 小组之间的warId都不一样，可能用不到groupId
        String sql = "SELECT ui.id, ui.name, ui.sys_icon, ui.icon_box, ui.cus_icon, ui.server_id, ui.alliance_id, fu.goal, fu.inspire_score, fu.item_score, fu.airdrop_score, ai.short_name" +
                " FROM " + SurvivalWarFlagAlli.EntryTableName + " fa" +
                " JOIN " + SurvivalWarFlagUser.EntryTableName + " fu ON fa.alliance_id = fu.alliance_id AND fa.war_id = fu.war_id" +
                " LEFT JOIN " + SurvivalUserInfo.EntryTableName + " ui ON fu.user_id = ui.id" +
                " LEFT JOIN " + SurvivalAlliInfo.EntryTableName + " ai ON ui.alliance_id = ai.id" +
                " WHERE fa.war_id = ? AND ui.id > 0" +
                " ORDER BY (fu.goal + fu.inspire_score + fu.item_score + fu.airdrop_score) DESC LIMIT ?";
        JdbcDBTool readDbTool = SurvivalWarDbToolManager.instance.getReadDbTool();
        List<Map> userRankInfos = readDbTool.getList(sql, new Object[] {warId, RANK_LIMIT});
        ViewRankInfo rankInfo = new ViewRankInfo();
        for (int index = 0; index < userRankInfos.size(); index++) {
            Map row = userRankInfos.get(index);
            ViewUserSimple view = new ViewUserSimple();
            view.id = ((Number) row.get("id")).longValue();
            view.name = row.get("name").toString();
            view.icon = ((Number) row.get("sys_icon")).longValue();
            view.iconBox = ((Number) row.get("icon_box")).intValue();
            view.customIcon = ((Number) row.get("cus_icon")).longValue();
            view.serverId = ((Number) row.get("server_id")).intValue();
            view.allianceId = ((Number) row.get("alliance_id")).longValue();
            view.allianceShortName = row.get("short_name").toString();
            view.commnRankScore = ((Number) row.get("goal")).longValue() + ((Number) row.get("inspire_score")).longValue() + ((Number) row.get("item_score")).longValue() + ((Number) row.get("airdrop_score")).longValue();
            view.commonRankIndex = index + 1;
            rankInfo.ranks.add(view);
        }
        return rankInfo;
    }

    // 主界面\战场内 联盟据点积分排行榜 每场的联盟据点积分排名
    // 匹配结束后，主界面展示匹配成功的小组里的所有联盟（比赛未开始，默认按照服务器大小排名）
    // private ViewRankInfo queryAllianceRank(long warId) {
    //     String sql = "SELECT fa.alliance_id, fa.terri_score, ai.name, ai.short_name, ai.flag, ai.custom_flag, ai.custom_flag_effect, ai.power, ai.server_id, ai.member_count" +
    //             " FROM " + SurvivalWarFlagAlli.EntryTableName + " fa" +
    //             " LEFT JOIN " + SurvivalAlliInfo.EntryTableName + " ai ON fa.alliance_id = ai.id" +
    //             " WHERE fa.war_id = ? ORDER BY fa.terri_score DESC, ai.server_id";
    //     JdbcDBTool readDbTool = SurvivalWarDbToolManager.instance.getReadDbTool();
    //     List<Map> alliRankInfos = readDbTool.getList(sql, new Object[] { warId });
    //     ViewRankInfo rankInfo = new ViewRankInfo();
    //     for (int index = 0; index < alliRankInfos.size(); index++) {
    //         Map row = alliRankInfos.get(index);
    //         ViewAlliance view = new ViewAlliance();
    //         view.id = ((Number) row.get("alliance_id")).longValue();
    //         view.name = row.get("name").toString();
    //         view.shortName = row.get("short_name").toString();
    //         view.flag = AllianceBuffService.instance.getAllianceCustomFlag(row.get("flag").toString(), ((Number) row.get("custom_flag")).longValue(), ((Number) row.get("custom_flag_effect")).intValue());
    //         view.power = ((Number) row.get("power")).longValue();
    //         view.serverId = ((Number) row.get("server_id")).intValue();
    //         view.memberCount = ((Number) row.get("member_count")).intValue();
    //         view.commnRankScore = ((Number) row.get("terri_score")).longValue();
    //         view.commonRankIndex = index + 1;
    //         rankInfo.ranks.add(view);
    //     }
    //     return rankInfo;
    // }

    // 主界面 总排行榜 全部服务器 联盟段位排名TOP100
    // 排行榜中只显示当前赛季有资格参赛的联盟数据：
    // 例如，某个联盟A在赛季1参赛，达到了段位X。A在赛季2未满足参赛条件，则进入赛季2后，排行榜中不会显示联盟A，同时最上方也不显示他的联盟排名数据，改为显示“未上榜”。
    // 每次新的赛季开始后，需要重置排行榜数据，所有新赛季有参赛资格的联盟，按照所继承的段位分重新排行。
    public ViewRankInfo queryTotalRank(long activityId) {
        // 有参赛资格的联盟，会创建survival_war_flag_alliance
        // survival_war_alli_ladder存的是赛季结算的段位分
        JdbcDBTool readDbTool = SurvivalWarDbToolManager.instance.getReadDbTool();
        Object[] params = null;
        // 本赛季
        SurvivalAct curAct = SurvivalWarDataManager.instance.getActById(activityId);
        if (curAct != null) {
            params = new Object[] { curAct.getActId() };
        } else {
            return new ViewRankInfo();
        }
        String sql = "SELECT t1.alliance_id, t1.ladder_xp, t2.`name`, t2.`short_name`, t2.`language`, t2.`flag`, t2.`custom_flag`, t2.`custom_flag_effect`, t2.`power`, t2.`server_id`" +
                " FROM " + SurvivalWarAlliLadder.EntryTableName + " t1 LEFT JOIN " + SurvivalAlliInfo.EntryTableName + " t2 ON t1.alliance_id = t2.id " +
                " WHERE t1.activity_id = ? AND t1.ladder_xp >= 1 ORDER BY t1.ladder_xp DESC, t2.power DESC, t2.id";
        List<Map> alliRankInfos = readDbTool.getList(sql, params);
        // key: allianceId val: XP
        ViewRankInfo rankInfo = new ViewRankInfo();
        for (int index = 0; index < alliRankInfos.size(); index++) {
            ViewAlliance view = new ViewAlliance();
            Map row = alliRankInfos.get(index);
            view.id = ((Number) row.get("alliance_id")).longValue();
            long score = ((Number) row.get("ladder_xp")).longValue();
            view.name = row.get("name").toString();
            view.shortName = row.get("short_name").toString();
            view.language = ((Number) row.get("language")).intValue();
            view.flag = AllianceBuffService.instance.getAllianceCustomFlag(row.get("flag").toString(), ((Number) row.get("custom_flag")).longValue(), ((Number) row.get("custom_flag_effect")).intValue());
            view.power = ((Number) row.get("power")).longValue();
            view.serverId = ((Number) row.get("server_id")).intValue();
            view.swLadderXp = Long.valueOf(score).intValue();
            view.commnRankScore = score;
            view.commonRankIndex = index + 1;
            rankInfo.ranks.add(view);
        }
        return rankInfo;
    }
}
