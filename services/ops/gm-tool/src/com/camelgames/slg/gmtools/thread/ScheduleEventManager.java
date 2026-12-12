package com.camelgames.slg.gmtools.thread;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import com.camelgames.slg.gmtools.log.LoggerService;

public class ScheduleEventManager {
    public static ScheduleEventManager instance;
    ScheduledExecutorService scheduleExecutor;
    ScheduledExecutorService reportScheduleExecutor;//日报专用
    static int reportThreadCount=1;//日报创建线程计数器
    
    private ConcurrentHashMap<String, ScheduledFuture> eventFutures = new ConcurrentHashMap<String, ScheduledFuture>();

    public ScheduleEventManager() {
        instance = this;
        init();
    }

    private void init() {
        scheduleExecutor = Executors.newScheduledThreadPool(100);
        reportScheduleExecutor=Executors.newScheduledThreadPool(100, new ThreadFactory(){
            @Override
            public Thread newThread(Runnable r) {
                Thread thread=new Thread(r);
                thread.setName("report thread "+reportThreadCount++);
                return thread;
            }
        });
    }

    public Future exeuteCallEvent(ScheduleCallEvent event) {
        Future future = scheduleExecutor.submit(event);
        LoggerService.debug("scheduleExecutor submit prepare queue=" +((ThreadPoolExecutor)scheduleExecutor).getQueue().size()  + " act=" + ((ThreadPoolExecutor)scheduleExecutor).getActiveCount());
        return future;
    }

    public void submitOnCommit(ScheduleCallEvent event) {
        ScheduledFuture future = scheduleExecutor.schedule(event, (event.getStartTime() - System.currentTimeMillis()) / TimeUnit.SECONDS.toMillis(1) + 1, TimeUnit.SECONDS);
        if (event.getId() != null) {
            addFuture(event.getId(), future);
        }
    }

    public void submitWithFixedDelay(final TransactionScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleWithFixedDelay(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
    }

    public void submitatFixedRate(final TransactionScheduleEvent event, long delayMs, long intervalMs) {
        scheduleExecutor.scheduleAtFixedRate(event, delayMs, intervalMs, TimeUnit.MILLISECONDS);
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

    public void cancelFuture(String eventId) {
        if (eventId != null) {
            ScheduledFuture fu = this.eventFutures.remove(eventId);
            if (fu != null) {
                fu.cancel(false);
            }
        }
    }
    
    public void submitReportTask(Runnable r){
        reportScheduleExecutor.execute(r);
    }

}
