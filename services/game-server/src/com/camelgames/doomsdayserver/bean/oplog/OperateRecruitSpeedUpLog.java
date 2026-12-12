package com.camelgames.doomsdayserver.bean.oplog;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "OperateRecruitSpeedUpLog_")
public class OperateRecruitSpeedUpLog extends OperateItemLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_recruit_log";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}