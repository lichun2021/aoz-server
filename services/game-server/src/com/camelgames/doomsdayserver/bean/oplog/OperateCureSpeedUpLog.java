package com.camelgames.doomsdayserver.bean.oplog;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "OperateCureSpeedUpLog_")
public class OperateCureSpeedUpLog extends OperateItemLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_cure_log";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}