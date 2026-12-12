package com.camelgames.storage;

public class DBSelector {
    public DBSelector(Class<? extends EntryObject> clazz, long id) {
        this.clazz = clazz;
        this.id = id;
    }

    public Class<? extends EntryObject> clazz;
    public long id;

    public static DBSelector Local = new DBSelector(null, -1L);
}
