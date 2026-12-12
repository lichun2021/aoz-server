package com.camelgames.doomsdayserver.bean.mail;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarCategory;
import com.camelgames.doomsdayserver.GameEnums.RoyalWarStatus;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.royalwar.view.ViewMailRoyalWar;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "mail_royalwar")
public class RoyalWarMail extends MailBasic {
    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.RoyalWar);
    }

    public static transient String EntryTableName = "mail_royalwar";

    private RoyalWarCategory category = RoyalWarCategory.Prepare;
    private RoyalWarStatus status = RoyalWarStatus.Wait1;
    private long warId;
    private int upState; // 0:未晋级 1:晋级
    private long userScore;
    private int rank;
    private int upLimit; // 晋级上限
    private long upScore; // 晋级需要分数
    private String v1 = ""; // 参战王国列表
    private String v2 = ""; // 联盟前十列表
    private String v3 = ""; // 个人前十列表

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.category = IdEnum.get(RoyalWarCategory.class, rs.getInt("category"));
        this.status = IdEnum.get(RoyalWarStatus.class, rs.getInt("status"));
        this.warId = rs.getLong("war_id");
        this.upState = rs.getInt("up_state");
        this.userScore = rs.getLong("user_score");
        this.rank = rs.getInt("rank");
        this.upLimit = rs.getInt("up_limit");
        this.upScore = rs.getLong("up_score");
        this.v1 = rs.getString("v1");
        this.v2 = rs.getString("v2");
        this.v3 = rs.getString("v3");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "category" ,"status", "war_id", "up_state",
                "user_score", "`rank`", "up_limit", "up_score", "v1", "v2", "v3" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.category.id(), this.status.id(), this.warId, this.upState, this.userScore, this.rank, this.upLimit, this.upScore, this.v1, this.v2, this.v3 };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailRoyalWar ext = new ViewMailRoyalWar();
        ext.status = this.status.id();
        ext.category = this.category.id();
        switch (category) {
            case UpGrade:
            case UpGradeWithoutReward:
                ext.userScore = this.userScore;
                ext.rank = this.rank;
                break;
            case Out:
                ext.userScore = this.userScore;
                ext.rank = this.rank;
                ext.upLimit = this.upLimit;
                ext.upScore = this.upScore;
                break;
            case FinishedUnrewardTask:
            case JoinReward:
            case StageEnd:
                ext.userScore = this.userScore;
                break;
            case UserTop10:
                ext.v3 = this.v3;
                break;
            case RankReward:
                ext.rank = this.rank;
                break;
            default:
                break;
        }
        return ext;
    }

    public RoyalWarCategory getCategory() {
        return category;
    }

    public void setCategory(RoyalWarCategory category) {
        this.category = category;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getStatus() {
        return status.id();
    }

    public long getUserScore() {
        return userScore;
    }

    public long getRank() {
        return rank;
    }

    public void setStatus(RoyalWarStatus status) {
        this.status = status;
    }

    public void setUserScore(long userScore) {
        this.userScore = userScore;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public int getUpLimit() {
        return upLimit;
    }

    public void setUpLimit(int limit) {
        this.upLimit = limit;
    }

    public int getUpState() {
        return upState;
    }

    public void setUpState(int state) {
        this.upState = state;
    }

    public String getV1() {
        return v1;
    }

    public void setV1(String v1) {
        this.v1 = v1;
    }

    public String getV2() {
        return v2;
    }

    public void setV2(String v2) {
        this.v2 = v2;
    }

    public String getV3() {
        return v3;
    }

    public void setV3(String v3) {
        this.v3 = v3;
    }

    public long getUpScore() {
        return upScore;
    }

    public void setUpScore(long upScore) {
        this.upScore = upScore;
    }
}
