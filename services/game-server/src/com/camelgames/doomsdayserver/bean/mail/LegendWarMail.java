package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.LegendWarCategory;
import com.camelgames.doomsdayserver.GameEnums.LegendWarStatus;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailLegendWar;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_legendwar")
public class LegendWarMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.LegendWar);
    }

    public static transient String EntryTableName = "mail_legendwar";

    private LegendWarCategory category = LegendWarCategory.Active;
    private long warId;
    private String kingdoms;
    private long status;
    private long taskGid; // 0 表示全部完成
    private long relamScore;
    private long alliScore;
    private long userScore;
    private long rank;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.category = IdEnum.get(LegendWarCategory.class, rs.getInt("category"));
        this.warId = rs.getLong("war_id");
        this.kingdoms = rs.getString("kingdoms");
        this.status = rs.getLong("status");
        this.taskGid = rs.getLong("task_gid");
        this.relamScore = rs.getLong("relam_score");
        this.alliScore = rs.getLong("alli_score");
        this.userScore = rs.getLong("user_score");
        this.rank = rs.getLong("rank");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "category", "war_id", "kingdoms", "status", "task_gid", "relam_score",
                "alli_score", "user_score", "`rank`" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.category.id(), this.warId, this.kingdoms, this.status, this.taskGid, this.relamScore, this.alliScore, this.userScore, this.rank };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailLegendWar ext = new ViewMailLegendWar();
        ext.category = this.category.id();
        switch (category) {
        case Active:
            ext.str1 = this.kingdoms;
            break;
        case Score:
            ext.value1 = this.relamScore;
            ext.value2 = this.alliScore;
            ext.value3 = this.userScore;
            break;
        case UserReward:
        case AlliReward:
        case RelamReward:
        case UserNoReward:
        case AlliNoReward:
            ext.str1 = this.kingdoms;
            ext.value1 = this.rank;
            break;
        case FinishedUnrewardTask:
            if (this.status - LegendWarStatus.Fight1.id() == 0) {
                ext.value2 = 1l;
                ext.str1 = "1";
            } else if (this.status - LegendWarStatus.Fight2.id() == 0) {
                ext.value2 = 2l;
                ext.str1 = "2";
            } else if (this.status - LegendWarStatus.Fight3.id() == 0) {
                ext.value2 = 3l;
                ext.str1 = "3";
            } else if (this.status - LegendWarStatus.Fight4.id() == 0) {
                ext.value2 = 4l;
                ext.str1 = "4";
            }
            break;
        }
        return ext;
    }

    public LegendWarCategory getCategory() {
        return category;
    }

    public String getKingdoms() {
        return kingdoms;
    }

    public void setCategory(LegendWarCategory category) {
        this.category = category;
    }

    public void setKingdoms(String kingdoms) {
        this.kingdoms = kingdoms;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getStatus() {
        return status;
    }

    public long getTaskGid() {
        return taskGid;
    }

    public long getRelamScore() {
        return relamScore;
    }

    public long getAlliScore() {
        return alliScore;
    }

    public long getUserScore() {
        return userScore;
    }

    public long getRank() {
        return rank;
    }

    public void setStatus(long status) {
        this.status = status;
    }

    public void setTaskGid(long taskGid) {
        this.taskGid = taskGid;
    }

    public void setRelamScore(long relamScore) {
        this.relamScore = relamScore;
    }

    public void setAlliScore(long alliScore) {
        this.alliScore = alliScore;
    }

    public void setUserScore(long userScore) {
        this.userScore = userScore;
    }

    public void setRank(long rank) {
        this.rank = rank;
    }

}
