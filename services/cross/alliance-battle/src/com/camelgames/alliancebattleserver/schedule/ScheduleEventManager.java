package com.camelgames.alliancebattleserver.schedule;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import com.camelgames.alliancebattleserver.Bootstrap;
import com.camelgames.alliancebattleserver.rpc.RPCFilter;
import com.camelgames.alliancebattleserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.thread.NamedThreadFactory;
import com.camelgames.tools.Time;

public class ScheduleEventManager {

    public static ScheduleEventManager instance;
    ScheduledExecutorService scheduleExecutor;
    ExecutorService outerLinkExcutors;
    protected List<RPCFilter> filters;

    private ConcurrentHashMap<String, ScheduledFuture> eventFutures = new ConcurrentHashMap<String, ScheduledFuture>();

    public ScheduleEventManager() {
        instance = this;
        init();
    }

    private void init() {
        scheduleExecutor =  Executors.newScheduledThreadPool(Bootstrap.getScheduleThreadCount(), new NamedThreadFactory("scheduleEventPool"));
        outerLinkExcutors = Executors.newFixedThreadPool(10);
    }
    
    public void submitWithFixedDelay(final ScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleWithFixedDelay(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void submitatFixedRate(final ScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleAtFixedRate(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }


    public Future exeuteEvent(ScheduleEvent event) {
        Future future = scheduleExecutor.submit(event);
        return future;
    }

    public void submit(ScheduleEvent event) {
        RequestContext.addScheduleEvent(event);
    }

    public void submitOnCommit(ScheduleEvent event) {
        LoggerService.trace("add event name:{}", event.getClass().getSimpleName());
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

    public List<RPCFilter> getFilters() {
        return filters;
    }

    public void setFilters(List<RPCFilter> filters) {
        this.filters = filters;
    }

    public void cancelFuture(String eventId) {
        if (eventId != null) {
            ScheduledFuture fu = this.eventFutures.remove(eventId);
            if (fu != null) {
                fu.cancel(false);
            }
        }
    }

    public boolean hasFuture(String eventId) {
        return this.eventFutures.containsKey(eventId);
    }
    
    public void submitOutLinkEventOnCommit(ScheduleEvent event) {
        this.outerLinkExcutors.submit(event);
    }

}
