package com.camelgames.doomsdayserver.bean.oplog;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "OperateVipBuffLog_")
public class OperateVipBuffLog extends OperateItemLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_vip_buff_log";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}