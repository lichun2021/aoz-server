package com.camelgames.crosslabaserver.schedule;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import com.camelgames.crosslabaserver.Bootstrap;
import com.camelgames.crosslabaserver.rpc.RPCFilter;
import com.camelgames.crosslabaserver.rpc.RequestContext;
import com.camelgames.tools.Time;

public class CrossLabaScheduleEventManager {
    public static CrossLabaScheduleEventManager instance;
    ScheduledExecutorService scheduleExecutor;
    protected List<RPCFilter> filters;
    ExecutorService outerLinkExcutors;

    private ConcurrentHashMap<String, ScheduledFuture> eventFutures = new ConcurrentHashMap<String, ScheduledFuture>();

    public CrossLabaScheduleEventManager() {
        instance = this;
        init();
    }

    private void init() {
        scheduleExecutor = Executors.newScheduledThreadPool(Bootstrap.getScheduleThreadCount());
        outerLinkExcutors = Executors.newFixedThreadPool(10);
    }

    public Future exeuteEvent(CrossLabaScheduleEvent event) {
        Future future = scheduleExecutor.submit(event);
        return future;
    }

    public void submit(CrossLabaScheduleEvent event) {
        RequestContext.addScheduleEvent(event);
    }

    public void submitWithFixedDelay(final CrossLabaScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleWithFixedDelay(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void submitatFixedRate(final CrossLabaScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleAtFixedRate(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void submitOnCommit(CrossLabaScheduleEvent event) {
        long delay = (event.getStartTime() - Time.nowLong()) / Time.timeScale + 1;
        ScheduledFuture future = scheduleExecutor.schedule(event, delay, TimeUnit.MILLISECONDS);
        if (event.getId() != null) {
            addFuture(event, future);
        }
    }

    synchronized void addFuture(CrossLabaScheduleEvent event, ScheduledFuture future) {
        ScheduledFuture oldFuture = eventFutures.remove(event.getId());
        if (oldFuture != null) {
            oldFuture.cancel(false);
        }
        event.setFuture(future);
        eventFutures.put(event.getId(), future);
    }

    synchronized public void removeFuture(CrossLabaScheduleEvent event) {
        if (event.getFuture() != null) {
            if (event.getFuture() == eventFutures.get(event.getId())) {
                eventFutures.remove(event.getId());
            }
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

    public void submitOutLinkEventOnCommit(CrossLabaScheduleEvent event) {
        this.outerLinkExcutors.submit(event);
    }
}
