package com.camelgames.doomsdayserver.service.mod;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.msgpack.util.json.JSONUnpacker;

import com.camelgames.messages.view.ViewUserSimple;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "m_u_o")
public class ModUserOnline extends EntryObject implements SqlObject {
    /**
     * 
     */
    private static final long serialVersionUID = -1842307159910791286L;
    public static final String EntryTableName = "mod_user_online";
    private long userId;
    private int serverId;
    // simple可能解析失败,这种异常,视为modUserOnline对象无效
    private ViewUserSimple simple;
    private boolean online;

    transient Object[] oldValues;

    public void processRow(ResultSet rs) throws SQLException {
        this.userId = rs.getLong("user_id");
        this.serverId = rs.getInt("server_id");
        this.online = rs.getBoolean("online");
        JSONUnpacker unpacker = null;
        try {
            String str = rs.getString("simple");
            unpacker = new JSONUnpacker(new ByteArrayInputStream(str.getBytes()));
            this.simple = unpacker.read(ViewUserSimple.class);
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (unpacker != null) {
                try {
                    unpacker.close();
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    public long getUserId() {
        return userId;
    }

    public int getServerId() {
        return serverId;
    }

    public ViewUserSimple getSimple() {
        return simple;
    }

    public boolean isOnline() {
        return online;
    }

    public boolean isValid() {
        return simple != null;
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "user_id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "user_id", "server_id", "simple", "online" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { userId, serverId, simple.toString(), online };
    }

    @Override
    public Object[] getOldColumnValue() {
        return oldValues;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {
        this.oldValues = oldColumnValue;

    }

    @Override
    public String[] getSqlOwnerFields() {
        return new String[] { "user_id" };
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
        return new long[] { userId };
    }

    @Override
    public void setEntryObjectId(long id) {
        this.userId = id;

    }

    @Override
    public long getEntryObjectId() {
        return userId;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public void setUserId(long userId) {
        this.userId = userId;
    }

    public void setServerId(int serverId) {
        this.serverId = serverId;
    }

    public void setSimple(ViewUserSimple simple) {
        this.simple = simple;
    }

    public void setOnline(boolean online) {
        this.online = online;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }


}
