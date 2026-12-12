package com.camelgames.expeditionwarserver.schedule;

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

import com.camelgames.expeditionwarserver.Bootstrap;
import com.camelgames.expeditionwarserver.rpc.RPCFilter;
import com.camelgames.expeditionwarserver.rpc.RequestContext;
import com.camelgames.expeditionwarserver.service.LoggerService;
import com.camelgames.tools.Time;

public class ExpeditionScheduleEventManager {
    public static ExpeditionScheduleEventManager instance;
    ScheduledExecutorService scheduleExecutor;
    protected List<RPCFilter> filters;
    ExecutorService outerLinkExcutors;

    private ConcurrentHashMap<String, ScheduledFuture> eventFutures = new ConcurrentHashMap<String, ScheduledFuture>();
    ConcurrentNavigableMap<Long, List<ExpeditionFinishBattleEvent>> battleEventMap = new ConcurrentSkipListMap<Long, List<ExpeditionFinishBattleEvent>>();
    ConcurrentHashMap<String, ExpeditionFinishBattleEvent> battleMap = new ConcurrentHashMap<String, ExpeditionFinishBattleEvent>();

    public ExpeditionScheduleEventManager() {
        instance = this;
        init();
    }

    private void init() {
        scheduleExecutor = Executors.newScheduledThreadPool(Bootstrap.getScheduleThreadCount());
        outerLinkExcutors = Executors.newFixedThreadPool(10);
    }

    public Future exeuteEvent(ExpeditionScheduleEvent event) {
        Future future = scheduleExecutor.submit(event);
        return future;
    }

    public void submit(ExpeditionScheduleEvent event) {
        RequestContext.addScheduleEvent(event);
    }

    public void submitWithFixedDelay(final ExpeditionScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleWithFixedDelay(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void submitatFixedRate(final ExpeditionScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleAtFixedRate(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void submitOnCommit(ExpeditionScheduleEvent event) {
        long delay = (event.getStartTime() - Time.nowLong()) / Time.timeScale + 1;
        if (event instanceof ExpeditionFinishBattleEvent) {
            addFinishBattleEvent((ExpeditionFinishBattleEvent) event);
        }
        ScheduledFuture future = scheduleExecutor.schedule(event, delay, TimeUnit.MILLISECONDS);
        if (event.getId() != null) {
            addFuture(event, future);
        }
    }

    public synchronized void addFinishBattleEvent(ExpeditionFinishBattleEvent event) {
        ExpeditionFinishBattleEvent oldEvent = battleMap.put(event.getId(), event);
        if (oldEvent != null) {
            removeFinishBattleEvent(oldEvent, false);
        }
        List<ExpeditionFinishBattleEvent> scheduleList = battleEventMap.get(event.getStartTime());
        if (scheduleList == null) {
            scheduleList = new ArrayList<ExpeditionFinishBattleEvent>();
            battleEventMap.put(event.getStartTime(), scheduleList);
        }
        scheduleList.add(event);
        LoggerService.debug("add finish battle event {}", event.toString());
    }

    public synchronized void removeFinishBattleEvent(ExpeditionFinishBattleEvent event, boolean triggered) {
        List<ExpeditionFinishBattleEvent> scheduleList = battleEventMap.get(event.getStartTime());
        if (scheduleList != null) {
            if (scheduleList.remove(event)) {
                LoggerService.debug("remove finish battle event {}", event.toString());
            } else {
                LoggerService.debug("not found finish battle event {}", event.toString());
            }
            if (scheduleList.isEmpty()) {
                battleEventMap.remove(event.getStartTime());
            }
        } else {
            LoggerService.debug("not found finish battle event list {}", event.toString());
        }
        if (triggered) {
            if (battleMap.get(event.getId()) == event) {
                battleMap.remove(event.getId());
            }
        }
    }

    synchronized void addFuture(ExpeditionScheduleEvent event, ScheduledFuture future) {
        ScheduledFuture oldFuture = eventFutures.remove(event.getId());
        if (oldFuture != null) {
            oldFuture.cancel(false);
            if (event instanceof ExpeditionFinishBattleEvent) {
                LoggerService.debug("try to unscheduled finish battle event {}", event.toString());
            }

        }
        event.setFuture(future);
        eventFutures.put(event.getId(), future);
        if (event instanceof ExpeditionFinishBattleEvent) {
            LoggerService.debug("add finish battle event future {}", event.toString());
        }

    }

    synchronized public void removeFuture(ExpeditionScheduleEvent event) {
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

    public void submitOutLinkEventOnCommit(ExpeditionScheduleEvent event) {
        this.outerLinkExcutors.submit(event);
    }

    public List<ExpeditionFinishBattleEvent> getTimeoutFinishBattleEvent(int timeout) {
        SortedMap<Long, List<ExpeditionFinishBattleEvent>> expiredItems = battleEventMap.headMap(Time.nowLong() - timeout);
        List<ExpeditionFinishBattleEvent> ret = new ArrayList<ExpeditionFinishBattleEvent>();
        Iterator<Entry<Long, List<ExpeditionFinishBattleEvent>>> iterator = expiredItems.entrySet().iterator();
        while (iterator.hasNext()) {
            Entry<Long, List<ExpeditionFinishBattleEvent>> e = iterator.next();
            for (ExpeditionFinishBattleEvent event : e.getValue()) {
                ret.add(event);
            }
        }
        return ret;
    }
}
