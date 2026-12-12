package com.camelgames.doomsdayserver.threekingdom.bean.centerdb;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "tk_spy_info")
public class ThreeKingdomSpyInfo extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1974645456762962887L;

    public static final String EntryTableName = "three_kingdom_spy_info";

    private long id;
    private long warId;
    private long warRealmId;
    private long defAlliId;
    private int nodeId;
    private Map<Integer, Integer> soliders = Maps.newHashMap();
    private List<Integer> techs = Lists.newArrayList();
    private int spyTime;
    private int itemId;
    private int itemLevel;
    private List<Integer> buffList = Lists.newArrayList();
    private int power;

    private transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.warRealmId = rs.getLong("war_realm_id");
        this.defAlliId = rs.getLong("def_alli_id");
        this.nodeId = rs.getInt("node_id");
        this.soliders = GameUtility.parseTypeCountStringToMap(rs.getString("soliders"));
        this.techs = GameUtility.convertStringToList(rs.getString("techs"), Integer.class);
        this.spyTime = rs.getInt("spy_time");
        this.itemId = rs.getInt("item_id");
        this.itemLevel = rs.getInt("item_level");
        this.buffList = GameUtility.convertStringToList(rs.getString("buff_list"), Integer.class);
        this.power = rs.getInt("power");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "war_realm_id", "def_alli_id", "node_id", "soliders", "techs", "spy_time", "item_id",
                "item_level", "buff_list", "power"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.warId, this.warRealmId, this.defAlliId, this.nodeId,
                GameUtility.convertIntMapToStr(this.soliders), GameUtility.convertListToString(this.techs),
                this.spyTime, this.itemId, this.itemLevel, GameUtility.convertListToString(this.buffList) ,this.power};
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldColumnValue;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldColumnValue = oldColumnValue;
    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "id" };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return null;
    }

    @Override
    public boolean isArrayElement() {
        return true;
    }

    @Override
    public long[] getOwners() {
        return new long[] { id };
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    @Override
    public void setEntryObjectId(long id) {
        this.id = id;
    }

    @Override
    public long getEntryObjectId() {
        return id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public long getWarId() {
        return warId;
    }

    public void setWarId(long warId) {
        this.warId = warId;
    }

    public long getWarRealmId() {
        return warRealmId;
    }

    public void setWarRealmId(long warRealmId) {
        this.warRealmId = warRealmId;
    }

    public long getDefAlliId() {
        return defAlliId;
    }

    public void setDefAlliId(long defAlliId) {
        this.defAlliId = defAlliId;
    }

    public int getNodeId() {
        return nodeId;
    }

    public void setNodeId(int nodeId) {
        this.nodeId = nodeId;
    }

    public Map<Integer, Integer> getSoliders() {
        return soliders;
    }

    public void setSoliders(Map<Integer, Integer> soliders) {
        this.soliders = soliders;
    }

    public List<Integer> getTechs() {
        return techs;
    }

    public void setTechs(List<Integer> techs) {
        this.techs = techs;
    }

    public int getSpyTime() {
        return spyTime;
    }

    public void setSpyTime(int spyTime) {
        this.spyTime = spyTime;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getItemLevel() {
        return itemLevel;
    }

    public void setItemLevel(int itemLevel) {
        this.itemLevel = itemLevel;
    }

    public List<Integer> getBuffList() {
        return buffList;
    }

    public void setBuffList(List<Integer> buffList) {
        this.buffList = buffList;
    }

    public int getPower() {
  		return power;
  	}

  	public void setPower(int power) {
  		this.power = power;
  	}
}
