package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailCrossMineFarm;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "cm_f_m")
public class CrossMineFarmMail extends MailBasic {

    private static final long serialVersionUID = -6018538938825861528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.CrossMineFarm);
    }

    public static transient String EntryTableName = "mail_cross_mine_farm";

    private long nodeId;
    private int nodeLevel;
    private int farmTime; //采矿的时间，单位是秒
    private int farm;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.nodeId = rs.getLong("node_id");
        this.nodeLevel = rs.getInt("node_level");
        this.farm = rs.getInt("farm");
        this.farmTime = rs.getInt("farm_time");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "node_id", "node_level", "farm",
                "farm_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward), this.nodeId,
                this.nodeLevel, this.farm, this.farmTime };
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

    public int getFarm() {
        return farm;
    }

    public void setFarm(int farm) {
        this.farm = farm;
    }

    public int getFarmTime() {
        return farmTime;
    }

    public void setFarmTime(int farmTime) {
        this.farmTime = farmTime;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailCrossMineFarm ext = new ViewMailCrossMineFarm();
        ext.farmTime = this.farmTime;
        ext.farmRes = this.farm;
        return ext;
    }
}
