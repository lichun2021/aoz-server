package com.camelgames.doomsdayserver.sso.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

public class UserBindVNIdCard extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1l;
    public static final String EntryTableName = "user_bind_idcard_vn";
    
    long id;
    String authKey;
    String name;
    String password;
    boolean verify;
    String email;
    String phone;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        id = rs.getLong("id");
        authKey = rs.getString("auth_key");
        name = rs.getString("name");
        password = rs.getString("password");
        verify = rs.getBoolean("verify");
        email = rs.getString("email");
        phone = rs.getString("phone");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "auth_key", "name", "password", "verify", "email", "phone" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, authKey, name, password, verify, email, phone };
    }

    @Override
    public Object[] getOldColumnValue() {
        return null;
    }

    @Override
    public void setOldColumnValue(Object[] oldColumnValue) {

    }

    @Override
    public String[] getSqlOwnerFields() {
        return null;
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

    public String getAuthKey() {
        return authKey;
    }

    public void setAuthKey(String authKey) {
        this.authKey = authKey;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean isVerify() {
        return verify;
    }

    public void setVerify(boolean verify) {
        this.verify = verify;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }
    
}
