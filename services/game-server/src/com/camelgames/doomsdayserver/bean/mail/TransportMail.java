package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailTransport;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "m_tr")
public class TransportMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.Transport);
    }

    public static transient String EntryTableName = "mail_transport";

    private long transportUserId;
    private String transportUserName;
    private long transportUserSystemIcon;
    private long transportUserCustomIcon;
    private long transportAllianceId;
    private String transportAlianceShortName;
    private String transportAllianceFullName;
    private String transportAllianceFlag;
    private List<Integer> goods = Lists.newArrayList();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.transportUserId = rs.getLong("t_user_id");
        this.transportUserName = rs.getString("t_user_name");
        this.transportUserSystemIcon = rs.getLong("t_user_sys_icon");
        this.transportUserCustomIcon = rs.getLong("t_user_cus_icon");
        this.transportAllianceId = rs.getLong("t_alliance_id");
        this.transportAlianceShortName = rs.getString("t_alliance_short_name");
        this.transportAllianceFullName = rs.getString("t_alliance_full_name");
        this.transportAllianceFlag = rs.getString("t_alliance_flag");
        this.goods = GameUtility.convertStringToList(rs.getString("goods"), Integer.class);
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "t_user_id", "t_user_name", "t_user_sys_icon", "t_user_cus_icon",
                "t_alliance_id", "t_alliance_short_name", "t_alliance_full_name", "t_alliance_flag", "goods" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.transportUserId, this.transportUserName, this.transportUserSystemIcon, this.transportUserCustomIcon, this.transportAllianceId, this.transportAlianceShortName,
                this.transportAllianceFullName, this.transportAllianceFlag, GameUtility.convertListToString(this.goods) };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getTransportUserId() {
        return transportUserId;
    }

    public void setTransportUserId(long transportUserId) {
        this.transportUserId = transportUserId;
    }

    public String getTransportUserName() {
        return transportUserName;
    }

    public void setTransportUserName(String transportUserName) {
        this.transportUserName = transportUserName;
    }

    public long getTransportUserSystemIcon() {
        return transportUserSystemIcon;
    }

    public void setTransportUserSystemIcon(long transportUserSystemIcon) {
        this.transportUserSystemIcon = transportUserSystemIcon;
    }

    public long getTransportUserCustomIcon() {
        return transportUserCustomIcon;
    }

    public void setTransportUserCustomIcon(long transportUserCustomIcon) {
        this.transportUserCustomIcon = transportUserCustomIcon;
    }

    public long getTransportAllianceId() {
        return transportAllianceId;
    }

    public void setTransportAllianceId(long transportAllianceId) {
        this.transportAllianceId = transportAllianceId;
    }

    public String getTransportAlianceShortName() {
        return transportAlianceShortName;
    }

    public void setTransportAlianceShortName(String transportAlianceShortName) {
        this.transportAlianceShortName = transportAlianceShortName;
    }

    public String getTransportAllianceFullName() {
        return transportAllianceFullName;
    }

    public void setTransportAllianceFullName(String transportAllianceFullName) {
        this.transportAllianceFullName = transportAllianceFullName;
    }

    public String getTransportAllianceFlag() {
        return transportAllianceFlag;
    }

    public void setTransportAllianceFlag(String transportAllianceFlag) {
        this.transportAllianceFlag = transportAllianceFlag;
    }

    public List<Integer> getGoods() {
        return goods;
    }

    public void setGoods(List<Integer> goods) {
        this.goods = goods;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailTransport extData = new ViewMailTransport();

        ViewUserSimple transporter = new ViewUserSimple();
        transporter.id = this.transportUserId;
        transporter.customIcon = this.transportUserCustomIcon;
        transporter.icon = this.transportUserSystemIcon;
        transporter.name = this.transportUserName;

        transporter.allianceId = this.transportAllianceId;
        transporter.allianceFlag = this.transportAllianceFlag;
        transporter.allianceShortName = this.transportAlianceShortName;
        transporter.allianceFullName = this.transportAllianceFullName;

        extData.transporter = transporter;
        
        Map<Integer, Integer> newGoodMap = GameUtility.convertIntListToMap(this.goods);
        for (Entry<Integer, Integer> ent : newGoodMap.entrySet()) {
            if (ent.getValue() > 0) {
                extData.goods.add(ent.getKey());
                extData.goods.add(ent.getValue());
            }
        }

        return extData;

    }

}
