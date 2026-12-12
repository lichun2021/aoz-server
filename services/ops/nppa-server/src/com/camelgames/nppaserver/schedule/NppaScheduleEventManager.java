package com.camelgames.nppaserver.schedule;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import com.camelgames.nppaserver.Bootstrap;
import com.camelgames.nppaserver.rpc.RPCFilter;
import com.camelgames.nppaserver.rpc.RequestContext;
import com.camelgames.tools.Time;

public class NppaScheduleEventManager {
    public static NppaScheduleEventManager instance;
    ScheduledExecutorService scheduleExecutor;
    protected List<RPCFilter> filters;
    ExecutorService outerLinkExcutors;
    private ConcurrentHashMap<String, ScheduledFuture> eventFutures = new ConcurrentHashMap<String, ScheduledFuture>();

    public NppaScheduleEventManager() {
        instance = this;
        init();
    }

    private void init() {
        scheduleExecutor = Executors.newScheduledThreadPool(Bootstrap.getScheduleThreadCount());
        outerLinkExcutors = Executors.newFixedThreadPool(10);
    }

    public Future exeuteEvent(NppaScheduleEvent event) {
        Future future = scheduleExecutor.submit(event);
        return future;
    }

    public void submit(NppaScheduleEvent event) {
        RequestContext.addScheduleEvent(event);
    }

    public void submitWithFixedDelay(final NppaScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleWithFixedDelay(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void submitatFixedRate(final NppaScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleAtFixedRate(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void submitOnCommit(NppaScheduleEvent event) {
        boolean addFuture = true;
        long delay = (event.getStartTime() - Time.nowLong()) / Time.timeScale + 1;
        if (addFuture) {
            ScheduledFuture future = scheduleExecutor.schedule(event, delay, TimeUnit.MILLISECONDS);
            if (event.getId() != null) {
                addFuture(event, future);
            }
        }
    }

    synchronized void addFuture(NppaScheduleEvent event, ScheduledFuture future) {
        ScheduledFuture oldFuture = eventFutures.remove(event.getId());
        if (oldFuture != null) {
            oldFuture.cancel(false);
        }
        event.setFuture(future);
        eventFutures.put(event.getId(), future);
    }

    synchronized public void removeFuture(NppaScheduleEvent event) {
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

    public void submitOutLinkEventOnCommit(NppaScheduleEvent event) {
        this.outerLinkExcutors.submit(event);
    }

}
