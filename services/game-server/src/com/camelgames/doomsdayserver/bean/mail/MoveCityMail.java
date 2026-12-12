package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.bean.AllianceInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailCityMove;
import com.camelgames.doomsdayserver.service.alliance.AllianceService;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "w_m")
public class MoveCityMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.CityMove);
    }

    public static transient String EntryTableName = "mail_move_city";

    private long oldNode;
    private long newNode;
    private long defAlliance = AllianceInfo.NO_ALLIANCE;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.oldNode = rs.getLong("old_node");
        this.newNode = rs.getLong("new_node");
        this.defAlliance = rs.getLong("def_alliance");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "old_node", "new_node", "def_alliance" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.oldNode, this.newNode, this.defAlliance };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getOldNode() {
        return oldNode;
    }

    public void setOldNode(long oldNode) {
        this.oldNode = oldNode;
    }

    public long getNewNode() {
        return newNode;
    }

    public void setNewNode(long newNode) {
        this.newNode = newNode;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailCityMove extData = new ViewMailCityMove();
        extData.x = MapNode.idToX(this.newNode);
        extData.y = MapNode.idToY(this.newNode);
        if (this.defAlliance != AllianceInfo.NO_ALLIANCE) {
            AllianceInfo alliance = AllianceService.instance.getAllianceInfo(this.defAlliance);
            if (alliance != null) {
                extData.defAlliName = "(" + alliance.getShortName() + ")" + alliance.getName();
            }
        }
        return extData;
    }

    public long getDefAlliance() {
        return defAlliance;
    }

    public void setDefAlliance(long defAlliance) {
        this.defAlliance = defAlliance;
    }

}
