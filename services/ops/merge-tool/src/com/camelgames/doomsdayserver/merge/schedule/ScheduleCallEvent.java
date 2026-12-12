package com.camelgames.doomsdayserver.merge.schedule;

import java.util.concurrent.Callable;

import com.camelgames.doomsdayserver.merge.service.LoggerService;


public abstract class ScheduleCallEvent  implements Callable<Object> {
    long startTime = System.currentTimeMillis();
    protected String id;
    protected Exception lastError;

    public long getStartTime() {
        return startTime;
    }

    public void setStartTime(long startTime) {
        this.startTime = startTime;
    }

    protected ScheduleCallEvent(long delay) {
        startTime = System.currentTimeMillis() + delay;
    }

    protected ScheduleCallEvent() {
        this(0);
    }

    @Override
    public Object call() throws Exception {
        try {

            return exec();

        } catch (Exception e) {
            LoggerService.error("exec error, event:" + getName(), e);
            lastError = e;
            
        }
        return null;
    }

    abstract public Object exec();

    abstract public String getName();

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Exception getLastError() {
        return lastError;
    }

    public void setLastError(Exception lastError) {
        this.lastError = lastError;
    }

}
