package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarCate;
import com.camelgames.doomsdayserver.expeditionwar.ExpeditionEnums.ExpeditionWarType;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailExpeditionWar;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_expedition_war_")
public class ExpeditionWarMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.ExpeditionWar);
    }

    public static transient String EntryTableName = "mail_expedition_war";

    private ExpeditionWarCate warCate = ExpeditionWarCate.FirstOpen;
    private ExpeditionWarType warType = ExpeditionWarType.Preseason;
    private long warId;
    private long seasonIdx;
    private long loopIdx;
    private long battleIdx;
    private String value1 = "";
    private String value2 = "";
    private String value3 = "";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.warCate = IdEnum.get(ExpeditionWarCate.class, rs.getInt("war_cate"));
        this.warType = IdEnum.get(ExpeditionWarType.class, rs.getInt("war_type"));
        this.warId = rs.getLong("war_id");
        this.seasonIdx = rs.getLong("season_idx");
        this.loopIdx = rs.getLong("loop_idx");
        this.battleIdx = rs.getLong("battle_idx");
        this.value1 = rs.getString("value1");
        this.value2 = rs.getString("value2");
        this.value3 = rs.getString("value3");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "war_cate", "war_type", "war_id", "season_idx", "loop_idx", "battle_idx",
                "value1", "value2", "value3" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.warCate.id(), this.warType.id(), this.warId, this.seasonIdx, this.loopIdx, this.battleIdx, this.value1, this.value2, this.value3 };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailExpeditionWar ext = new ViewMailExpeditionWar();
        ext.category = this.warCate.id();
        switch (this.warCate) {
        case FirstOpen:
            break;
        case SeasonStart:
            ext.seasonIdx = this.seasonIdx;
            ext.str1 = this.value1;
            break;
        case MatchSucc:
            ext.warType = this.warType.id();
            ext.seasonIdx = this.seasonIdx;
            ext.looopIdx = this.loopIdx;
            ext.str1 = this.value1;
            break;
        case LoopStart:
            ext.warType = this.warType.id();
            ext.seasonIdx = this.seasonIdx;
            ext.looopIdx = this.loopIdx;
            break;
        case BattleStart:
            ext.warType = this.warType.id();
            ext.seasonIdx = this.seasonIdx;
            ext.looopIdx = this.loopIdx;
            ext.battleIdx = this.battleIdx;
            break;
        case BattleEnd:
            ext.warType = this.warType.id();
            ext.seasonIdx = this.seasonIdx;
            ext.looopIdx = this.loopIdx;
            ext.battleIdx = this.battleIdx;
            ext.str1 = this.value1;
            break;
        case LoopEnd:
            ext.warType = this.warType.id();
            ext.seasonIdx = this.seasonIdx;
            ext.looopIdx = this.loopIdx;
            ext.battleIdx = this.battleIdx;
            ext.str1 = this.value1;
            break;
        case SemiSucc:
        case SemiFail:
            ext.warType = this.warType.id();
            ext.seasonIdx = this.seasonIdx;
            ext.str1 = this.value1;
            break;
        case FinalSucc:
        case FinalFail:
            ext.warType = this.warType.id();
            ext.seasonIdx = this.seasonIdx;
            ext.str1 = this.value1;
            break;
        case Top16:
            ext.warType = ExpeditionWarType.Semi.id();
            ext.seasonIdx = this.seasonIdx;
            ext.str1 = this.value1;
            break;
        case Top4:
            ext.warType = ExpeditionWarType.Finals.id();
            ext.seasonIdx = this.seasonIdx;
            ext.str1 = this.value1;
            break;
        case Top1:
            ext.warType = this.warType.id();
            ext.seasonIdx = this.seasonIdx;
            ext.str1 = this.value1;
            ext.str2 = this.value3;
            break;
        case Bet:
            ext.warType = this.warType.id();
            ext.seasonIdx = this.seasonIdx;
            ext.looopIdx = this.loopIdx;
            ext.str1 = this.value1;
            ext.str2 = this.value2;
            ext.str3 = this.value3;
            break;
        case BetSucc:
        case BetFail:
            ext.warType = this.warType.id();
            ext.seasonIdx = this.seasonIdx;
            ext.str1 = this.value1;
            ext.str3 = this.value3;
            ext.looopIdx = this.loopIdx;
            break;
        case LoopEndAlliHasReward:
        case LoopEndAlliNoReward:
            ext.warType = this.warType.id();
            ext.seasonIdx = this.seasonIdx;
            ext.looopIdx = this.loopIdx;
            ext.str1 = this.value1;
            ext.str2 = this.value3;
            break;
        case SeasonEndUserHasReward:
        case SeasonEndUserNoReward:
            ext.seasonIdx = this.seasonIdx;
            ext.str1 = this.value1;
            ext.str2 = this.value3;
            break;
        case SeasonEndRealmHasReward:
        case SeasonEndRealmNoReward:
            ext.seasonIdx = this.seasonIdx;
            ext.str1 = this.value1;
            ext.str2 = this.value3;
            break;
        case StarName:
            ext.str1 = this.value1;
            break;
        default:
            break;
        }
        return ext;
    }

    public ExpeditionWarCate getWarCate() {
        return warCate;
    }

    public void setWarCate(ExpeditionWarCate warCate) {
        this.warCate = warCate;
    }

    public ExpeditionWarType getWarType() {
        return warType;
    }

    public void setWarType(ExpeditionWarType warType) {
        this.warType = warType;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getSeasonIdx() {
        return seasonIdx;
    }

    public void setSeasonIdx(long seasonIdx) {
        this.seasonIdx = seasonIdx;
    }

    public long getLoopIdx() {
        return loopIdx;
    }

    public void setLoopIdx(long loopIdx) {
        this.loopIdx = loopIdx;
    }

    public long getBattleIdx() {
        return battleIdx;
    }

    public void setBattleIdx(long battleIdx) {
        this.battleIdx = battleIdx;
    }

    public String getValue1() {
        return value1;
    }

    public void setValue1(String value1) {
        this.value1 = value1;
    }

    public String getValue2() {
        return value2;
    }

    public void setValue2(String value2) {
        this.value2 = value2;
    }

    public String getValue3() {
        return value3;
    }

    public void setValue3(String value3) {
        this.value3 = value3;
    }

}
