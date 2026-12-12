package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.TypeReference;
import com.alibaba.fastjson.annotation.JSONField;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailFarm;
import com.camelgames.doomsdayserver.world.MapNode;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "f_m")
public class FarmMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.Farm);
    }

    public static transient String EntryTableName = "mail_farm";

    private static TypeReference<List<AllianceTax>> TAX_TYPE = new TypeReference<List<AllianceTax>>() {
    };

    private long nodeId;
    private int nodeLevel;
    private int nodeGid;
    private int resGid;
    private int farm;
    private List<AllianceTax> tax = Lists.newArrayList();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.nodeId = rs.getLong("node_id");
        this.nodeLevel = rs.getInt("node_level");
        this.nodeGid = rs.getInt("node_gid");
        this.resGid = rs.getInt("res_gid");
        this.farm = rs.getInt("farm");
        this.tax = JSON.parseObject(rs.getString("tax"), TAX_TYPE);
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "node_id", "node_level", "node_gid", "res_gid", "farm", "tax" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward), this.nodeId,
                this.nodeLevel, this.nodeGid, this.resGid, this.farm, JSON.toJSONString(this.tax) };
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

    public int getNodeGid() {
        return nodeGid;
    }

    public void setNodeGid(int nodeGid) {
        this.nodeGid = nodeGid;
    }

    public int getResGid() {
        return resGid;
    }

    public void setResGid(int resGid) {
        this.resGid = resGid;
    }

    public int getFarm() {
        return farm;
    }

    public void setFarm(int farm) {
        this.farm = farm;
    }

    public List<AllianceTax> getTax() {
        return tax;
    }

    public void setTax(List<AllianceTax> tax) {
        this.tax = tax;
    }

    public static class AllianceTax {

        @JSONField(name = "id")
        private Long allianceId;

        @JSONField(name = "name")
        private String fullName;

        @JSONField(name = "s_name")
        private String shortName;

        @JSONField(name = "tax")
        private int tax;

        public Long getAllianceId() {
            return allianceId;
        }

        public void setAllianceId(Long allianceId) {
            this.allianceId = allianceId;
        }

        public String getFullName() {
            return fullName;
        }

        public void setFullName(String fullName) {
            this.fullName = fullName;
        }

        public String getShortName() {
            return shortName;
        }

        public void setShortName(String shortName) {
            this.shortName = shortName;
        }

        public int getTax() {
            return tax;
        }

        public void setTax(int tax) {
            this.tax = tax;
        }

    }

    @Override
    public MessageBase getExtData() {
        ViewMailFarm ext = new ViewMailFarm();
        ext.nodeGid = this.nodeGid;
        ext.nodeX = MapNode.idToX(this.nodeId);
        ext.nodeY = MapNode.idToY(this.nodeId);
        ext.resGid = this.resGid;
        ext.nodeLevel = this.nodeLevel;

        int total = 0;
        if (this.tax.size() > 0) {
            ext.tax = Lists.newArrayList();
            for (AllianceTax tax : this.tax) {
                if (tax.getTax() > 0) {
                    ext.tax.add(tax.getShortName());
                    ext.tax.add(tax.getFullName());
                    ext.tax.add(String.valueOf(tax.getTax()));

                    total += tax.getTax();
                }
            }
        }
        ext.farmRes = this.farm;
        ext.total = this.farm + total;

        return ext;
    }

}
