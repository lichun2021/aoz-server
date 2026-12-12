package com.camelgames.doomsdayserver.bean.chat;

import java.io.ByteArrayInputStream;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.msgpack.util.json.JSONUnpacker;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCrossWarReportInfo;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCrossWarShareReportSnap;
import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.google.common.collect.Maps;

@CacheAnnotation(prefix = "absr_alli", timeout = 3600)
public class AlliBattleShareReport extends EntryObject implements SqlObject {

    private static final long serialVersionUID = -1365494393629896471L;

    public static final String EntryTableName = "alli_battle_share_report";

    private long id;
    private long allianceId;
    private ViewCrossWarShareReportSnap battleData;

    protected transient Object[] oldColumnValue;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.allianceId = rs.getLong("alliance_id");
        try {
            JSONUnpacker unpacker = new JSONUnpacker(new ByteArrayInputStream(rs.getString("battle_data").getBytes()));
            this.battleData = unpacker.read(ViewCrossWarShareReportSnap.class);
        } catch (Exception e) {
            LoggerService.debug("parse AlliBattleShareReport failed", e);
        }
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "alliance_id", "battle_data" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.allianceId, this.battleData == null ? null : this.battleData.toString() };
    }

    @Override
    public Object[] getOldColumnValue() {
        return this.oldColumnValue;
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
        return false;
    }

    @Override
    public long[] getOwners() {
        return new long[] { this.id };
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
        return this.id;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getId() {
        return id;
    }

    public long getAllianceId() {
        return allianceId;
    }

    public ViewCrossWarShareReportSnap getBattleData() {
        return battleData;
    }

    public AlliBattleShareReport setId(long id) {
        this.id = id;
        return this;
    }

    public AlliBattleShareReport setAllianceId(long allianceId) {
        this.allianceId = allianceId;
        return this;
    }

    public AlliBattleShareReport setBattleData(ViewCrossWarShareReportSnap battleData) {
        this.battleData = battleData;
        return this;
    }

    public RPCCrossWarReportInfo.Response toReportInfo() {
        RPCCrossWarReportInfo.Response resp = new RPCCrossWarReportInfo.Response();
        resp.info = this.battleData.info;
        resp.users = Maps.newHashMap();
        for (ViewUserSimple u : this.battleData.users) {
            resp.users.put(u.id, u);
        }
        resp.totalTime = this.battleData.totalTime;
        resp.levels = this.battleData.levels;
        resp.frameTime = this.battleData.frameTime;
        resp.warType = this.battleData.warType;
        return resp;
    }

}
