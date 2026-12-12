package com.camelgames.doomsdayserver.merge.schedule;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import com.camelgames.doomsdayserver.merge.rpc.RPCFilter;
import com.camelgames.doomsdayserver.merge.service.LoggerService;
import com.camelgames.doomsdayserver.merge.tools.CustomExecutors;
import com.camelgames.thread.NamedThreadFactory;
import com.camelgames.tools.Time;

public class ScheduleEventManager {
    public static ScheduleEventManager instance;
    ScheduledExecutorService scheduleExecutor;
    protected List<RPCFilter> filters;
    private int scheduledThreads = 50;
    private ConcurrentHashMap<String, ScheduledFuture<?>> eventFutures = new ConcurrentHashMap<String, ScheduledFuture<?>>();
    Map<Object, ExecutorService> singleExecutors;
    ScheduledExecutorService sqlScheduleExecutor;
    public ScheduleEventManager() {
        instance = this;
        init();
    }

    public int getScheduledThreads() {
        return scheduledThreads;
    }

    public void setScheduledThreads(int scheduledThreads) {
        this.scheduledThreads = scheduledThreads;
    }

    private void init() {
        scheduleExecutor = Executors.newScheduledThreadPool(scheduledThreads);
        singleExecutors = new ConcurrentHashMap<Object, ExecutorService>();
        sqlScheduleExecutor =Executors.newScheduledThreadPool(scheduledThreads);
    }

    public Future<?> exeuteEvent(ScheduleEvent event) {
        Future<?> future = scheduleExecutor.submit(event);
        LoggerService.debug("scheduleExecutor submit prepare queue=" + ((ThreadPoolExecutor) scheduleExecutor).getQueue().size() + " act=" + ((ThreadPoolExecutor) scheduleExecutor).getActiveCount());
        return future;
    }
    public Future<?> exeuteEventAndCheck(ScheduleEvent event) {
        if(getqueueSize() >= scheduledThreads){
          return null;
           }else{
            Future<?> future = scheduleExecutor.submit(event);
            return future;
           }
    }
    public Future<?> exeuteEventWithComplate(ScheduleEvent event) {
        while(true){
            Future future = exeuteEventAndCheck(event);
            if(future != null){
                return future;
            }else{
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {                  
                }
            }
        }
       
    }
       
    public int getqueueSize() {
        return ((ThreadPoolExecutor) scheduleExecutor).getQueue().size();
    }

    public Future<?> exeuteCallEvent(ScheduleCallEvent event) {
        Future<?> future = scheduleExecutor.submit(event);
        LoggerService.debug("scheduleExecutor submit prepare queue=" + getqueueSize() + " act=" + ((ThreadPoolExecutor) scheduleExecutor).getActiveCount());
        return future;
    }

    public ScheduledFuture<?> schedule(final ScheduleCallEvent event, long delayMs) {
        ScheduledFuture<?> future = scheduleExecutor.schedule(event, delayMs, TimeUnit.MILLISECONDS);
        return future;
    }

    public void submitWithFixedDelay(final ScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleWithFixedDelay(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void submitatFixedRate(final ScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleAtFixedRate(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void submitOnCommit(ScheduleEvent event) {
        long delay = (event.getStartTime() - Time.nowLong()) / Time.timeScale + 1;

        ScheduledFuture<?> future = scheduleExecutor.schedule(event, delay, TimeUnit.MILLISECONDS);
        if (event.getId() != null) {
            addFuture(event, future);
        }
    }

    synchronized void addFuture(ScheduleEvent event, ScheduledFuture<?> future) {
        ScheduledFuture<?> oldFuture = eventFutures.remove(event.getId());
        if (oldFuture != null) {
            oldFuture.cancel(false);

        }
        event.setFuture(future);
        eventFutures.put(event.getId(), future);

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
            ScheduledFuture<?> fu = this.eventFutures.remove(eventId);
            if (fu != null) {
                fu.cancel(false);
            }
        }
    }

    public boolean hasFuture(String eventId) {
        return this.eventFutures.containsKey(eventId);
    }

    public Future<?> addSingleTask(Object flag, ScheduleEvent event) {
        return addSingleTask(flag, event, null);
    }

    public Future<?> addSingleTask(Object flag, ScheduleEvent event, ThreadFactory threadFactory) {
        if (singleExecutors.containsKey(flag)) {
            return singleExecutors.get(flag).submit(event);
        } else {
            ExecutorService es = null;
            LinkedBlockingQueue<Runnable> queue = new LinkedBlockingQueue<Runnable>();
            if (threadFactory == null) {
                es = CustomExecutors.newSingleThreadExecutor(queue, new NamedThreadFactory("ThreadPoolManager_" + flag.toString()));
            } else {
                es = CustomExecutors.newSingleThreadExecutor(queue, threadFactory);
            }
            singleExecutors.put(flag, es);
            return es.submit(event);
        }
    }

    public Future<?> addSingleTask(Object flag, ScheduleCallEvent event) {
        return addSingleTask(flag, event, null);
    }

    public Future<?> addSingleTask(Object flag, ScheduleCallEvent event, ThreadFactory threadFactory) {
        if (singleExecutors.containsKey(flag)) {
            return singleExecutors.get(flag).submit(event);
        } else {
            ExecutorService es = null;
            LinkedBlockingQueue<Runnable> queue = new LinkedBlockingQueue<Runnable>();
            if (threadFactory == null) {
                es = CustomExecutors.newSingleThreadExecutor(queue, new NamedThreadFactory("ThreadPoolManager_" + flag.toString()));
            } else {
                es = CustomExecutors.newSingleThreadExecutor(queue, threadFactory);
            }
            singleExecutors.put(flag, es);
            return es.submit(event);
        }
    }
    
    private Future<?> exeuteSqlEventAndCheck(ScheduleEvent event) {
         
        if(((ThreadPoolExecutor) sqlScheduleExecutor).getQueue().size() >= scheduledThreads){
          return null;
           }else{
            Future<?> future = sqlScheduleExecutor.submit(event);
            return future;
           }
    }
    public Future<?> exeuteSqlEventWithComplate(ScheduleEvent event) {
        while(true){
            Future future = exeuteSqlEventAndCheck(event);
            if(future != null){
                return future;
            }else{
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {                  
                }
            }
        }       
    }
}
