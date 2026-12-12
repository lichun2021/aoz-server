package com.camelgames.doomsdayserver.bean.oplog;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "OperateMarchSpeedUpLog_")
public class OperateMarchSpeedUpLog extends OperateItemLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_march_log";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}