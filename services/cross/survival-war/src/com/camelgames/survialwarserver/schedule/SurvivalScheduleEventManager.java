package com.camelgames.survialwarserver.schedule;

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

import com.camelgames.survialwarserver.Bootstrap;
import com.camelgames.survialwarserver.rpc.RPCFilter;
import com.camelgames.survialwarserver.rpc.RequestContext;
import com.camelgames.survialwarserver.service.LoggerService;
import com.camelgames.tools.Time;

public class SurvivalScheduleEventManager {
    public static SurvivalScheduleEventManager instance;
    ScheduledExecutorService scheduleExecutor;
    protected List<RPCFilter> filters;
    ExecutorService outerLinkExcutors;

    private ConcurrentHashMap<String, ScheduledFuture> eventFutures = new ConcurrentHashMap<String, ScheduledFuture>();
    ConcurrentNavigableMap<Long, List<SurvivalFinishBattleEvent>> battleEventMap = new ConcurrentSkipListMap<Long, List<SurvivalFinishBattleEvent>>();
    ConcurrentHashMap<String, SurvivalFinishBattleEvent> battleMap = new ConcurrentHashMap<String, SurvivalFinishBattleEvent>();

    public SurvivalScheduleEventManager() {
        instance = this;
        init();
    }

    private void init() {
        scheduleExecutor = Executors.newScheduledThreadPool(Bootstrap.getScheduleThreadCount());
        outerLinkExcutors = Executors.newFixedThreadPool(10);
    }

    public Future exeuteEvent(SurvivalScheduleEvent event) {
        Future future = scheduleExecutor.submit(event);
        return future;
    }

    public void submit(SurvivalScheduleEvent event) {
        RequestContext.addScheduleEvent(event);
    }

    public void submitWithFixedDelay(final SurvivalScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleWithFixedDelay(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void submitatFixedRate(final SurvivalScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleAtFixedRate(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void submitOnCommit(SurvivalScheduleEvent event) {
        boolean addFuture = true;
        long delay = (event.getStartTime() - Time.nowLong()) / Time.timeScale + 1;
        if (event instanceof SurvivalFinishBattleEvent) {
            addFuture = addFinishBattleEvent((SurvivalFinishBattleEvent) event);
        }
        if (addFuture) {
            ScheduledFuture future = scheduleExecutor.schedule(event, delay, TimeUnit.MILLISECONDS);
            if (event.getId() != null) {
                addFuture(event, future);
            }
        }
    }

    public synchronized boolean addFinishBattleEvent(SurvivalFinishBattleEvent newEvent) {
        SurvivalFinishBattleEvent oldEvent = battleMap.put(newEvent.getId(), newEvent);
        if (oldEvent != null && !removeFinishBattleEvent(oldEvent, newEvent)) {
            return false;
        }
        List<SurvivalFinishBattleEvent> scheduleList = battleEventMap.get(newEvent.getStartTime());
        if (scheduleList == null) {
            scheduleList = new ArrayList<SurvivalFinishBattleEvent>();
            battleEventMap.put(newEvent.getStartTime(), scheduleList);
        }
        scheduleList.add(newEvent);
        LoggerService.debug("add finish battle event {}", newEvent.toString());
        return true;
    }

    public synchronized boolean removeFinishBattleEvent(SurvivalFinishBattleEvent oldEvent, SurvivalFinishBattleEvent newEvent) {
        List<SurvivalFinishBattleEvent> scheduleList = battleEventMap.get(oldEvent.getStartTime());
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

    public synchronized void removeFinishBattleEvent(SurvivalFinishBattleEvent oldEvent) {
        removeFinishBattleEvent(oldEvent, null);
        if (battleMap.get(oldEvent.getId()) == oldEvent) {
            battleMap.remove(oldEvent.getId());
        }
    }

    synchronized void addFuture(SurvivalScheduleEvent event, ScheduledFuture future) {
        ScheduledFuture oldFuture = eventFutures.remove(event.getId());
        if (oldFuture != null) {
            oldFuture.cancel(false);
            if (event instanceof SurvivalFinishBattleEvent) {
                LoggerService.debug("try to unscheduled finish battle event {}", event.toString());
            }

        }
        event.setFuture(future);
        eventFutures.put(event.getId(), future);
        if (event instanceof SurvivalFinishBattleEvent) {
            LoggerService.debug("add finish battle event future {}", event.toString());
        }

    }

    synchronized public void removeFuture(SurvivalScheduleEvent event) {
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

    public void submitOutLinkEventOnCommit(SurvivalScheduleEvent event) {
        this.outerLinkExcutors.submit(event);
    }

    public List<SurvivalFinishBattleEvent> getTimeoutFinishBattleEvent(int timeout) {
        SortedMap<Long, List<SurvivalFinishBattleEvent>> expiredItems = battleEventMap.headMap(Time.nowLong() - timeout);
        List<SurvivalFinishBattleEvent> ret = new ArrayList<SurvivalFinishBattleEvent>();
        Iterator<Entry<Long, List<SurvivalFinishBattleEvent>>> iterator = expiredItems.entrySet().iterator();
        while (iterator.hasNext()) {
            Entry<Long, List<SurvivalFinishBattleEvent>> e = iterator.next();
            for (SurvivalFinishBattleEvent event : e.getValue()) {
                ret.add(event);
            }
        }
        return ret;
    }
}
