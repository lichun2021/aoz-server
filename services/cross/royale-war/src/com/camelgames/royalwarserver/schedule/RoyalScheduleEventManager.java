package com.camelgames.royalwarserver.schedule;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map.Entry;
import java.util.SortedMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentNavigableMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

import com.camelgames.royalwarserver.Bootstrap;
import com.camelgames.royalwarserver.rpc.RPCFilter;
import com.camelgames.royalwarserver.rpc.RequestContext;
import com.camelgames.royalwarserver.service.LoggerService;
import com.camelgames.tools.Time;

public class RoyalScheduleEventManager {
    public static RoyalScheduleEventManager instance;
    ScheduledExecutorService scheduleExecutor;
    protected List<RPCFilter> filters;
    ExecutorService outerLinkExcutors;

    private ConcurrentHashMap<String, ScheduledFuture> eventFutures = new ConcurrentHashMap<String, ScheduledFuture>();
    ConcurrentNavigableMap<Long, List<RoyalFinishBattleEvent>> battleEventMap = new ConcurrentSkipListMap<Long, List<RoyalFinishBattleEvent>>();
    ConcurrentHashMap<String, RoyalFinishBattleEvent> battleMap = new ConcurrentHashMap<String, RoyalFinishBattleEvent>();

    public RoyalScheduleEventManager() {
        instance = this;
        init();
    }

    private void init() {
        scheduleExecutor = Executors.newScheduledThreadPool(Bootstrap.getScheduleThreadCount());
        outerLinkExcutors = Executors.newFixedThreadPool(10);
    }

    public Future exeuteEvent(RoyalScheduleEvent event) {
        Future future = scheduleExecutor.submit(event);
        return future;
    }

    public void submit(RoyalScheduleEvent event) {
        RequestContext.addScheduleEvent(event);
    }

    public void submitWithFixedDelay(final RoyalScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleWithFixedDelay(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void submitatFixedRate(final RoyalScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleAtFixedRate(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void submitOnCommit(RoyalScheduleEvent event) {
        boolean addFuture = true;
        long delay = (event.getStartTime() - Time.nowLong()) / Time.timeScale + 1;
        if (event instanceof RoyalFinishBattleEvent) {
            addFuture = addFinishBattleEvent((RoyalFinishBattleEvent) event);
        }
        if (addFuture) {
            ScheduledFuture future = scheduleExecutor.schedule(event, delay, TimeUnit.MILLISECONDS);
            if (event.getId() != null) {
                addFuture(event, future);
            }
        }
    }

    public synchronized boolean addFinishBattleEvent(RoyalFinishBattleEvent newEvent) {
        RoyalFinishBattleEvent oldEvent = battleMap.put(newEvent.getId(), newEvent);
        if (oldEvent != null && !removeFinishBattleEvent(oldEvent, newEvent)) {
            return false;
        }
        List<RoyalFinishBattleEvent> scheduleList = battleEventMap.get(newEvent.getStartTime());
        if (scheduleList == null) {
            scheduleList = new ArrayList<RoyalFinishBattleEvent>();
            battleEventMap.put(newEvent.getStartTime(), scheduleList);
        }
        scheduleList.add(newEvent);
        LoggerService.debug("add finish battle event {}", newEvent.toString());
        return true;
    }

    public synchronized boolean removeFinishBattleEvent(RoyalFinishBattleEvent oldEvent, RoyalFinishBattleEvent newEvent) {
        List<RoyalFinishBattleEvent> scheduleList = battleEventMap.get(oldEvent.getStartTime());
        if (scheduleList != null) {
            if (newEvent != null && scheduleList.contains(oldEvent) && newEvent.getFinishCounter() < oldEvent.getFinishCounter()) {
                LoggerService.error("finishcounter error, ingore finish battle event {}, {} ", newEvent.toString(), oldEvent.toString());
                return false;
            }
            if (scheduleList.remove(oldEvent)) {
                LoggerService.debug("remove finish battle event {}", oldEvent.toString());
            } else {
                LoggerService.debug("not found finish battle event {}", oldEvent.toString());
            }
            if (scheduleList.isEmpty()) {
                battleEventMap.remove(oldEvent.getStartTime());
            }
        } else {
            LoggerService.debug("not found finish battle event list {}", oldEvent.toString());
        }
        return true;
    }

    public synchronized void removeFinishBattleEvent(RoyalFinishBattleEvent oldEvent) {
        removeFinishBattleEvent(oldEvent, null);
        if (battleMap.get(oldEvent.getId()) == oldEvent) {
            battleMap.remove(oldEvent.getId());
        }
    }

    synchronized void addFuture(RoyalScheduleEvent event, ScheduledFuture future) {
        ScheduledFuture oldFuture = eventFutures.remove(event.getId());
        if (oldFuture != null) {
            oldFuture.cancel(false);
            if (event instanceof RoyalFinishBattleEvent) {
                LoggerService.debug("try to unscheduled finish battle event {}", event.toString());
            }

        }
        event.setFuture(future);
        eventFutures.put(event.getId(), future);
        if (event instanceof RoyalFinishBattleEvent) {
            LoggerService.debug("add finish battle event future {}", event.toString());
        }

    }

    synchronized public void removeFuture(RoyalScheduleEvent event) {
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

    public void submitOutLinkEventOnCommit(RoyalScheduleEvent event) {
        this.outerLinkExcutors.submit(event);
    }

    public List<RoyalFinishBattleEvent> getTimeoutFinishBattleEvent(int timeout) {
        SortedMap<Long, List<RoyalFinishBattleEvent>> expiredItems = battleEventMap.headMap(Time.nowLong() - timeout);
        List<RoyalFinishBattleEvent> ret = new ArrayList<RoyalFinishBattleEvent>();
        Iterator<Entry<Long, List<RoyalFinishBattleEvent>>> iterator = expiredItems.entrySet().iterator();
        while (iterator.hasNext()) {
            Entry<Long, List<RoyalFinishBattleEvent>> e = iterator.next();
            for (RoyalFinishBattleEvent event : e.getValue()) {
                ret.add(event);
            }
        }
        return ret;
    }
}
