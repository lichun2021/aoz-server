package com.camelgames.doomsdayserver.merge.record;

import java.util.concurrent.atomic.AtomicInteger;

public class RedisRecord {
    public AtomicInteger totalCount = new AtomicInteger(); // 需要处理的源数据库总行数
    public AtomicInteger processCount = new AtomicInteger(); // 已经处理的源数据库行数
    public AtomicInteger targetCount = new AtomicInteger(); // 保存到目标数据库的行数
    public final static int batchSize = 50;
    public Exception lastException;
    public boolean finished=false;
}
