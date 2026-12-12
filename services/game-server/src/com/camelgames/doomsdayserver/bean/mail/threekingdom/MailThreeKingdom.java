package com.camelgames.doomsdayserver.bean.mail.threekingdom;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.ThreeKingdomMailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.mail.AlliVsSimple;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewAlliance;
import com.camelgames.doomsdayserver.threekingdom.views.ViewMailThreeKingdom;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_three_kingdom")
public class MailThreeKingdom extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();
    private static TypeReference<List<AlliVsSimple>> Top32Type = new TypeReference<List<AlliVsSimple>>() {
    };

    static {
        ValidateTypes.add(MailType.ThreeKingdom);
    }

    public static transient String EntryTableName = "mail_three_kingdom";

    private long warId;
    private long alliId;
    private String alliStr = "";
    private GameEnums.ThreeKingdomMailType ThreeKingdomMailType;
    private ThreeKingdomMailType noticeType = ThreeKingdomMailType.Open;
    private int rank;
    private String name;
    private String alliName;
    private List<AlliVsSimple> allilist = Lists.newArrayList();
    private int score1;
    private int attCount1;
    private long lostPower1;
    private long power1;
    private int score2;
    private int attCount2;
    private long lostPower2;
    private long power2;
    private String ext;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.warId = rs.getLong("war_id");
        this.alliId = rs.getLong("alli_id");
        this.alliStr = rs.getString("alli_str");
        this.noticeType = IdEnum.get(ThreeKingdomMailType.class, rs.getInt("notice_type"));
        this.rank = rs.getInt("rank");
        this.name = rs.getString("name");
        this.alliName = rs.getString("alli_name");
        this.allilist = JSON.parseObject(rs.getString("a_list"), Top32Type);

        this.score1 = rs.getInt("score1");
        this.attCount1 = rs.getInt("att_count1");
        this.lostPower1 = rs.getLong("lost_power1");
        this.power1 = rs.getLong("power1");
        this.score2 = rs.getInt("score2");
        this.attCount2 = rs.getInt("att_count2");
        this.lostPower2 = rs.getLong("lost_power2");
        this.power2 = rs.getLong("power2");
        this.ext = rs.getString("ext");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "war_id", "alli_id", "alli_str", "notice_type", "`rank`", "name",
                "alli_name", "a_list", "score1", "att_count1", "lost_power1", "power1", "score2", "att_count2", "lost_power2", "power2", "ext" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.warId, this.alliId, this.alliStr, this.noticeType.id(), this.rank, this.name, this.alliName, JSON.toJSONString(this.allilist), this.score1, this.attCount1, this.lostPower1,
                this.power1, this.score2, this.attCount2, this.lostPower2, this.power2, this.ext };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
    	ViewMailThreeKingdom ext = new ViewMailThreeKingdom();
        ext.type = this.noticeType.id();
        ext.alliStr = this.alliStr;
        ext.rank = this.rank;
        ext.alliName = this.alliName;
        ext.name = this.name;
        ext.score1 = this.score1;
        ext.attCount1 = this.attCount1;
        ext.lostPower1 = this.lostPower1;
        ext.power1 = this.power1;
        ext.score2 = this.score2;
        ext.attCount2 = this.attCount2;
        ext.lostPower2 = this.lostPower2;
        ext.power2 = this.power2;
        ext.alliList = Lists.newArrayList();
        ext.ext = this.ext;

        for (AlliVsSimple t : this.allilist) {
            ViewAlliance view = new ViewAlliance();
            view.id = t.getId();
            view.name = t.getFullName();
            view.shortName = t.getShortName();
            view.flag = t.getFlag();
            view.serverId = t.getServerId();
            view.allivsEliminate = t.isEliminate() ? 1 : 0;
            ext.alliList.add(view);
        }
        return ext;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getAlliId() {
        return alliId;
    }

    public void setAlliId(long alliId) {
        this.alliId = alliId;
    }

    public String getAlliStr() {
        return alliStr;
    }

    public void setAlliStr(String alliStr) {
        this.alliStr = alliStr;
    }

    public ThreeKingdomMailType getNoticeType() {
        return noticeType;
    }

    public void setNoticeType(ThreeKingdomMailType noticeType) {
        this.noticeType = noticeType;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAlliName() {
        return alliName;
    }

    public void setAlliName(String alliName) {
        this.alliName = alliName;
    }

    public List<AlliVsSimple> getAllilist() {
        return allilist;
    }

    public void setAllilist(List<AlliVsSimple> allilist) {
        this.allilist = allilist;
    }

    public int getScore1() {
        return score1;
    }

    public void setScore1(int score1) {
        this.score1 = score1;
    }

    public int getAttCount1() {
        return attCount1;
    }

    public void setAttCount1(int attCount1) {
        this.attCount1 = attCount1;
    }

    public long getLostPower1() {
        return lostPower1;
    }

    public void setLostPower1(long lostPower1) {
        this.lostPower1 = lostPower1;
    }

    public long getPower1() {
        return power1;
    }

    public void setPower1(long power1) {
        this.power1 = power1;
    }

    public int getScore2() {
        return score2;
    }

    public void setScore2(int score2) {
        this.score2 = score2;
    }

    public int getAttCount2() {
        return attCount2;
    }

    public void setAttCount2(int attCount2) {
        this.attCount2 = attCount2;
    }

    public long getLostPower2() {
        return lostPower2;
    }

    public void setLostPower2(long lostPower2) {
        this.lostPower2 = lostPower2;
    }

    public long getPower2() {
        return power2;
    }

    public void setPower2(long power2) {
        this.power2 = power2;
    }

    public String getExt() {
        return ext;
    }

    public void setExt(String ext) {
        this.ext = ext;
    }

}
