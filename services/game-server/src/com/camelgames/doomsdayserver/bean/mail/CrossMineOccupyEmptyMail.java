package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "cm_occupy_empty")
public class CrossMineOccupyEmptyMail extends MailBasic {

    private static final long serialVersionUID = 5096575829838200879L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.CrossMineOccupyEmpty);
    }

    public static transient String EntryTableName = "mail_cross_mine_occupy_empty";

    private long nodeId;
    private int nodeLevel;
    private int regionId;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.nodeId = rs.getLong("node_id");
        this.nodeLevel = rs.getInt("node_level");
        this.regionId = rs.getInt("region_id");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "node_id", "node_level",
                "region_id" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward), this.nodeId,
                this.nodeLevel, this.regionId };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public int getNodeLevel() {
        return nodeLevel;
    }

    public void setNodeLevel(int nodeLevel) {
        this.nodeLevel = nodeLevel;
    }

    public int getRegionId() {
        return regionId;
    }

    public void setRegionId(int regionId) {
        this.regionId = regionId;
    }

    @Override
    public MessageBase getExtData() {
        return null;
    }
}
