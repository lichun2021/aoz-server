package com.camelgames.storage;

import java.io.Serializable;
import java.util.HashMap;

public abstract class EntryObject extends Entry implements Serializable {
    private static final long serialVersionUID = -2921539978807607835L;
    final static HashMap<Class<? extends EntryObject>, String> tableNameMap = new HashMap<Class<? extends EntryObject>, String>();

    /**
     * is an array element
     */
    abstract public boolean isArrayElement();

    /**
     * owner user id array
     */
    abstract public long[] getOwners();

    abstract public OwnerType getOwnerType();

    abstract public void setEntryObjectId(long id);

    abstract public long getEntryObjectId();

    static public String getEntryObjectTableName(Class<? extends EntryObject> clazz) {
        String tableName = tableNameMap.get(clazz);
        if (tableName == null) {
            EntryObject obj = null;
            try {
                obj = clazz.getConstructor(new Class[0]).newInstance(new Object[0]);
            } catch (Exception e) {
                // impossible
            }
            tableName = obj.getEntryTableName();
            tableNameMap.put(clazz, tableName);
        }
        return tableName;
    }

    abstract public String getEntryTableName();

    public int getCacheTimeout() {
        return this.getClass().getAnnotation(CacheAnnotation.class).timeout();
    }

}
