package com.camelgames.storage;

import org.springframework.jdbc.core.RowCallbackHandler;

public interface SqlObject extends RowCallbackHandler {

    public String getEntryObjectIdColunm();

    public String[] getEntryColunms();

    public Object[] getEntryColunmValues();

    public Object[] getOldColumnValue();

    public void setOldColumnValue(Object[] oldColumnValue);

    public String[] getSqlOwnerFields();

    public String[] getIncrementColunmNames();

    public String getEntryTableName();
}
