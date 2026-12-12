package com.camelgames.doomsdayserver.bean.oplog;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "OperateBuildSpeedUpLog_")
public class OperateBuildSpeedUpLog extends OperateItemLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_build_log";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}