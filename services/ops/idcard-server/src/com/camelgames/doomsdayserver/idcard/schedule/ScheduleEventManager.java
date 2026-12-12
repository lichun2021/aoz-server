package com.camelgames.doomsdayserver.idcard.schedule;


import com.camelgames.doomsdayserver.idcard.Bootstrap;
import com.camelgames.doomsdayserver.idcard.rpc.RPCFilter;
import com.camelgames.doomsdayserver.idcard.rpc.RequestContext;
import com.camelgames.tools.Time;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class ScheduleEventManager {
    public static ScheduleEventManager instance;
    ScheduledExecutorService scheduleExecutor;
    protected List<RPCFilter> filters;
    ExecutorService outerLinkExcutors;
    private ConcurrentHashMap<String, ScheduledFuture> eventFutures = new ConcurrentHashMap<String, ScheduledFuture>();

    public ScheduleEventManager() {
        instance = this;
        init();
    }

    private void init() {
        scheduleExecutor = Executors.newScheduledThreadPool(Bootstrap.getScheduleThreadCount());
        outerLinkExcutors = Executors.newFixedThreadPool(10);
    }

    public void submit(ScheduleEvent event) {
        RequestContext.addScheduleEvent(event);
    }

    synchronized public void removeFuture(ScheduleEvent event) {
        if (event.getFuture() != null) {
            if (event.getFuture() == eventFutures.get(event.getId())) {
                eventFutures.remove(event.getId());
            }
        }
    }

    public void submitOnCommit(ScheduleEvent event) {
        ScheduledFuture future = scheduleExecutor.schedule(event, (event.getStartTime() - Time.nowLong()) / Time.timeScale + 1, TimeUnit.MILLISECONDS);
        if (event.getId() != null) {
            addFuture(event.getId(), future);
        }
    }

    void addFuture(String eventId, ScheduledFuture future) {
        ScheduledFuture oldFuture = removeFuture(eventId);
        if (oldFuture != null) {
            oldFuture.cancel(false);
        }
        eventFutures.put(eventId, future);
    }

    public ScheduledFuture removeFuture(String eventId) {
        if (eventId != null) {
            return eventFutures.remove(eventId);
        } else {
            return null;
        }
    }

    public void submitWithFixedDelay(final ScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleWithFixedDelay(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void submitatFixedRate(final ScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleAtFixedRate(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }
}
