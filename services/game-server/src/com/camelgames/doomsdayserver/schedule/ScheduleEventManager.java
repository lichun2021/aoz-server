package com.camelgames.doomsdayserver.schedule;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.bean.Building;
import com.camelgames.doomsdayserver.bean.CityBuff;
import com.camelgames.doomsdayserver.bean.HeroActiveSkill;
import com.camelgames.doomsdayserver.bean.UserSkill;
import com.camelgames.doomsdayserver.rpc.RPCFilter;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.CityBuffService;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.HeroService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.skills.SkillService;
import com.camelgames.tools.Time;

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

public class ScheduleEventManager {
    public static ScheduleEventManager instance;
    ScheduledExecutorService scheduleExecutor;
    protected List<RPCFilter> filters;
    ExecutorService outerLinkExcutors;

    private ConcurrentHashMap<String, ScheduledFuture> eventFutures = new ConcurrentHashMap<String, ScheduledFuture>();
    ConcurrentNavigableMap<Long, List<FinishBattleEvent>> battleEventMap = new ConcurrentSkipListMap<Long, List<FinishBattleEvent>>();
    ConcurrentHashMap<String, FinishBattleEvent> battleMap = new ConcurrentHashMap<String, FinishBattleEvent>();

    public ScheduleEventManager() {
        instance = this;
        init();
    }

    private void init() {
        scheduleExecutor = Executors.newScheduledThreadPool(Bootstrap.getScheduleThreadCount());
        outerLinkExcutors = Executors.newFixedThreadPool(10);
    }

    public Future exeuteEvent(ScheduleEvent event) {
        Future future = scheduleExecutor.submit(event);
        return future;
    }

    public void submit(ScheduleEvent event) {
        RequestContext.addScheduleEvent(event);
    }

    public void submitOutLinkEvent(ScheduleEvent event) {
        RequestContext.addOutLinkEvent(event);
    }

    public void submitWithFixedDelay(final ScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleWithFixedDelay(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void submitatFixedRate(final ScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleAtFixedRate(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void submitOnCommit(ScheduleEvent event) {
        long delay = (event.getStartTime() - Time.nowLong()) / Time.timeScale + 1;
        if (event instanceof FinishBattleEvent) {
            addFinishBattleEvent((FinishBattleEvent) event);
        }
        ScheduledFuture future = scheduleExecutor.schedule(event, delay, TimeUnit.MILLISECONDS);
        if (event.getId() != null) {
            addFuture(event, future);
        }
    }

    public synchronized void addFinishBattleEvent(FinishBattleEvent event) {
        FinishBattleEvent oldEvent = battleMap.put(event.getId(), event);
        if (oldEvent != null) {
            removeFinishBattleEvent(oldEvent, false);
        }
        List<FinishBattleEvent> scheduleList = battleEventMap.get(event.getStartTime());
        if (scheduleList == null) {
            scheduleList = new ArrayList<FinishBattleEvent>();
            battleEventMap.put(event.getStartTime(), scheduleList);
        }
        scheduleList.add(event);
        LoggerService.debug("add finish battle event {}", event.toString());
    }

    public synchronized void removeFinishBattleEvent(FinishBattleEvent event, boolean triggered) {
        List<FinishBattleEvent> scheduleList = battleEventMap.get(event.getStartTime());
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

    synchronized void addFuture(ScheduleEvent event, ScheduledFuture future) {
        ScheduledFuture oldFuture = eventFutures.remove(event.getId());
        if (oldFuture != null) {
            oldFuture.cancel(false);
            if (event instanceof FinishBattleEvent) {
                LoggerService.debug("try to unscheduled finish battle event {}", event.toString());
            }

        }
        event.setFuture(future);
        eventFutures.put(event.getId(), future);
        if (event instanceof FinishBattleEvent) {
            LoggerService.debug("add finish battle event future {}", event.toString());
        }

    }

    synchronized public void removeFuture(ScheduleEvent event) {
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

    public void submitOutLinkEventOnCommit(ScheduleEvent event) {
        this.outerLinkExcutors.submit(event);
    }

    public void clearUserSchedule(long userId) {

        for (Building building : CityService.instance.getBuildings(userId)) {
            ScheduleEventManager.instance.cancelFuture(FinishBuildingEvent.getId(userId, building.getId()));
        }
        List<CityBuff> buffs = CityBuffService.instance.findByOwnerId(CityBuff.class, userId);
        for (CityBuff buff : buffs) {
            ScheduleEventManager.instance.cancelFuture(FinishCityBuffEvent.getId(userId, buff.getGid(), buff.getExpireTime()));
        }
        List<UserSkill> skills = SkillService.instance.findByUserId(userId);
        for (UserSkill skill : skills) {
            ScheduleEventManager.instance.cancelFuture(FinishSkillEvent.getEventName(skill.getUserId(), skill.getGid()));
        }
        
        List<HeroActiveSkill> heroSkills = HeroService.instance.getUserHeroActiveSkills(userId);
        for (HeroActiveSkill skill : heroSkills) {
            ScheduleEventManager.instance.cancelFuture(FinishHeroActiveSkillEvent.getEventName(skill.getUserId(), skill.getId()));
        }
    }

    public List<FinishBattleEvent> getTimeoutFinishBattleEvent(int timeout) {
        SortedMap<Long, List<FinishBattleEvent>> expiredItems = battleEventMap.headMap(Time.nowLong() - timeout);
        List<FinishBattleEvent> ret = new ArrayList<FinishBattleEvent>();
        Iterator<Entry<Long, List<FinishBattleEvent>>> iterator = expiredItems.entrySet().iterator();
        while (iterator.hasNext()) {
            Entry<Long, List<FinishBattleEvent>> e = iterator.next();
            for (FinishBattleEvent event : e.getValue()) {
                ret.add(event);
            }
        }
        return ret;
    }
}
