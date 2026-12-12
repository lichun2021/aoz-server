package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAllianceDailyBossWin;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_ald_bs_w_")
public class AllianceDailyBossWinMail extends MailBasic {

    private static final long serialVersionUID = 1721501443788538759L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AllianceDailyBossWin);
    }

    public static transient String EntryTableName = "mail_alliance_daily_boss_win";

    private int index;
    private int gid;
    private long allianceId;

    private List<Map<String, String>> rankData = Lists.newArrayList();
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.gid = rs.getInt("gid");
        this.index = rs.getInt("boss_index");
        this.allianceId = rs.getLong("alliance_id");
        rankData = (List<Map<String, String>>) JsonUtils.fromStringToList(rs.getString("rank_data"));
        if (rankData == null) {
            rankData = Lists.newArrayList();
        }
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "gid", "boss_index", "alliance_id",
                "rank_data" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, sender, receiver, mailType.id(), sendTime, titleId, contentId, StringUtils.join(reward, ","), gid, index, allianceId, JsonUtils.toString(rankData)};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAllianceDailyBossWin ext = new ViewMailAllianceDailyBossWin();
        ext.index = index;
        ext.gid = gid;
        ext.users = Lists.newArrayList();
        int rankIndex = 0;
        for (Map<String, String> m : rankData) {
            ViewUserSimple viewUser = new ViewUserSimple();
            viewUser.id = m.containsKey("u") ? Long.parseLong(m.get("u")) : 0L;
            viewUser.name = m.containsKey("n") ? m.get("n") : null;
            viewUser.commonRankIndex = rankIndex;
            viewUser.commnRankScore = m.containsKey("s") ? Long.parseLong(m.get("s")) : 0L;
            ext.users.add(viewUser);
            rankIndex++;
        }
        return ext;
    }

    public int getIndex() {
        return index;
    }

    public void setIndex(int index) {
        this.index = index;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public void setRankData(List<Map<String, String>> rankData) {
        this.rankData = rankData;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

}
