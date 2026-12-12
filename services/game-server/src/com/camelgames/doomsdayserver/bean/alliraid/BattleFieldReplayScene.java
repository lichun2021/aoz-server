package com.camelgames.doomsdayserver.bean.alliraid;

import java.io.ByteArrayInputStream;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.apache.commons.lang.StringUtils;
import org.msgpack.util.json.JSONUnpacker;

import com.camelgames.doomsdayserver.configs.AllianceWarMapConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.alliancebattle.ViewAlliBattleNodeContainer;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "bf_rep_sce")
public class BattleFieldReplayScene extends EntryObject implements SqlObject {
    private static final long serialVersionUID = -3589474194403105913L;

    private long id;
    private long warId;
    private int mapOffset;
    private AllianceWarMapConf conf;
    private ViewAlliBattleNodeContainer nodeContainer;

    transient protected Object[] oldColumnValue;

    static public String EntryTableName = "battle_field_replay_scene";

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.warId = rs.getLong("war_id");
        this.mapOffset = rs.getInt("map_offset");
        try {
            JSONUnpacker unpacker = null;
            String confStr = rs.getString("configs");
            if (StringUtils.isNotBlank(confStr)) {
                unpacker = new JSONUnpacker(new ByteArrayInputStream(rs.getString("configs").getBytes()));
                conf = unpacker.read(AllianceWarMapConf.class);
            } else {
                conf = null;
            }

            String containerStr = rs.getString("nodes");
            if (StringUtils.isNotBlank(containerStr)) {
                unpacker = new JSONUnpacker(new ByteArrayInputStream(containerStr.getBytes()));
                nodeContainer = unpacker.read(ViewAlliBattleNodeContainer.class);
            } else {
                nodeContainer = null;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "war_id", "configs", "nodes", "map_offset" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, warId, conf == null ? "" : conf.toString(), nodeContainer == null ? "" : nodeContainer.toString(), mapOffset };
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
        return new String[] { "war_id" };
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
        return new long[] { warId };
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

    public int getMapOffset() {
        return mapOffset;
    }

    public void setMapOffset(int mapOffset) {
        this.mapOffset = mapOffset;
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

    public AllianceWarMapConf getConf() {
        return conf;
    }

    public void setConf(AllianceWarMapConf conf) {
        this.conf = conf;
    }

    public ViewAlliBattleNodeContainer getNodeContainer() {
        return nodeContainer;
    }

    public void setNodeContainer(ViewAlliBattleNodeContainer nodeContainer) {
        this.nodeContainer = nodeContainer;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

}
