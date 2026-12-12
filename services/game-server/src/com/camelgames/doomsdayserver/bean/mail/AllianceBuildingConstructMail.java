package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailCreateAllianceBuilding;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.doomsdayserver.world.WorldAllianceManager;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_a_b_c")
public class AllianceBuildingConstructMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AllianceBuildingConstruct);
    }

    public static transient String EntryTableName = "mail_alliance_building_construct";

    private long allianceId;
    private long nodeId;
    private int gid;
    private int level;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.allianceId = rs.getLong("alliance_id");
        this.nodeId = rs.getLong("node_id");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("lvl");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "alliance_id", "node_id", "gid", "lvl" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allianceId, this.nodeId, this.gid, this.level };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public void setAllianceId(long allianceId) {
        this.allianceId = allianceId;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public long getNodeId() {
        return nodeId;
    }

    public void setNodeId(long nodeId) {
        this.nodeId = nodeId;
    }

    public int getLevel() {
        return level;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailCreateAllianceBuilding extData = new ViewMailCreateAllianceBuilding();
        extData.gid = this.gid;
        extData.level = this.level;
        extData.x = MapNode.idToX(this.nodeId);
        extData.y = MapNode.idToY(this.nodeId);
        return extData;
    }

    @Override
    public boolean isValid() {
        return WorldAllianceManager.getInstance().hasAlliance(this.allianceId);
    }
}
