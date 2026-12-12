package com.camelgames.doomsdayserver.bean.oplog;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "OperateGeneralSpeedUpLog_")
public class OperateGeneralSpeedUpLog extends OperateItemLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_general_log";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}