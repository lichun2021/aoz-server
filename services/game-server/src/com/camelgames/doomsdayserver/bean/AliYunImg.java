package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.EntryObject;
import com.camelgames.storage.OwnerType;
import com.camelgames.storage.SqlObject;

@CacheAnnotation(prefix = "ali_yun_img_")
public class AliYunImg extends EntryObject implements SqlObject {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "ali_yun_img";

    private transient Object[] oldColumnValue;

    private long id;
    private long imageId;
    private int imageSugg;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.imageId = rs.getLong("image_id");
        this.imageSugg = rs.getInt("image_sugg");
    }

    @Override
    public String getEntryObjectIdColunm() {
        return "id";
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "image_id", "image_sugg" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.imageId, this.imageSugg };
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
        return new String[] { "image_id" };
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
        return new long[] { this.imageId };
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

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.None;
    }

    public long getImageId() {
        return imageId;
    }

    public void setImageId(long imageId) {
        this.imageId = imageId;
    }

    public int getImageSugg() {
        return imageSugg;
    }

    public void setImageSugg(int imageSugg) {
        this.imageSugg = imageSugg;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

}
