package com.camelgames.doomsdayserver.bean.oplog;

import com.camelgames.storage.CacheAnnotation;

@CacheAnnotation(prefix = "Op_worldbossnew_item_")
public class OperateWorldBossNewItemStat extends OperateWorldBossItemStat {

    private static final long serialVersionUID = 7328333645607811507L;
    public static final String EntryTableName = "operation_worldbossnew_item_stat";

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

}
