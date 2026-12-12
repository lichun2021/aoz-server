package com.camelgames.crosskingdomwarserver;

import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;

import com.camelgames.crosskingdomwarserver.service.LoggerService;

public class AbortPolicy implements RejectedExecutionHandler {
    public AbortPolicy() {
    }

    public void rejectedExecution(Runnable r, ThreadPoolExecutor e) {
        LoggerService.error("reject!");
    }
}
