package com.camelgames.doomsdayserver.bean.oplog;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "OperateResearchSpeedUpLog_")
public class OperateResearchSpeedUpLog extends OperateItemLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_research_log";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}