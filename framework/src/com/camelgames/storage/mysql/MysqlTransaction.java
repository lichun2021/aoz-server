package com.camelgames.storage.mysql;

import com.camelgames.storage.Context;
import com.camelgames.storage.DBSelector;
import com.camelgames.storage.EntryObject;

public interface MysqlTransaction {

    public abstract void addUpdateDBObjects(EntryObject obj, DBSelector dbSelector);

    public abstract void clear();

    public abstract void begin();

    public abstract void commit() throws Exception;

    public abstract void rollBack();

    public Context getContext();

}