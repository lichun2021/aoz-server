package com.camelgames.doomsdayserver.merge.schedule;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import com.camelgames.doomsdayserver.merge.service.LoggerService;
import com.camelgames.doomsdayserver.merge.tools.CustomExecutors;
import com.camelgames.thread.NamedThreadFactory;

public class ThreadPoolManager {
    Map<Object, ExecutorService> singleExecutors;
    Map<Object, LinkedBlockingQueue<Runnable>> singleExecutorQueues;
    Timer timer;
    ThreadPoolExecutor executorService = null;

    // 放置任务的队列长度
    private int workQueueSize = 100;
    ExecutorService fixedThreadExcutors;
    private int scheduledThreads = 20;
    public static ThreadPoolManager instance;
    private static Object syncObj = new Object();

    public ThreadPoolManager() {
        instance = this;

    }

    public Map<Object, ExecutorService> getSingleExecutors() {
        return singleExecutors;
    }

    public void setSingleExecutors(Map<Object, ExecutorService> singleExecutors) {
        this.singleExecutors = singleExecutors;
    }

    public int getWorkQueueSize() {
        return workQueueSize;
    }

    public void setWorkQueueSize(int workQueueSize) {
        this.workQueueSize = workQueueSize;
    }

    public int getScheduledThreads() {
        return scheduledThreads;
    }

    public void setScheduledThreads(int scheduledThreads) {
        this.scheduledThreads = scheduledThreads;
    }

    public void init() {

        timer = new Timer(true);
        singleExecutors = new ConcurrentHashMap<Object, ExecutorService>();
        singleExecutorQueues = new HashMap<Object, LinkedBlockingQueue<Runnable>>();
        this.executorService = new ThreadPoolExecutor(scheduledThreads, scheduledThreads, 0, TimeUnit.MILLISECONDS, new ArrayBlockingQueue<Runnable>(workQueueSize), new NamedThreadFactory(
                "ThreadPoolManager_executor_service"), new ThreadPoolExecutor.AbortPolicy());

    }

    public void addSingleTask(Object flag, Runnable runnable, ThreadFactory threadFactory) {
        if (singleExecutors.containsKey(flag)) {
            singleExecutors.get(flag).execute(runnable);
        } else {
            ExecutorService es = null;
            LinkedBlockingQueue<Runnable> queue = new LinkedBlockingQueue<Runnable>();
            if (threadFactory == null) {
                es = CustomExecutors.newSingleThreadExecutor(queue, new NamedThreadFactory("ThreadPoolManager_" + flag.toString()));
            } else {
                es = CustomExecutors.newSingleThreadExecutor(queue, threadFactory);
            }
            singleExecutors.put(flag, es);
            singleExecutorQueues.put(flag, queue);
            es.execute(runnable);
        }
    }

    public int getSingleQueueSize(Object flag) {
        if (singleExecutorQueues.containsKey(flag)) {
            return singleExecutorQueues.get(flag).size();
        } else {
            return 0;
        }
    }

    public void addSingleTask(Object flag, Runnable runnable) {
        addSingleTask(flag, runnable, null);
    }
  
    public void addDelaySingleTask(Object flag, Runnable runnable, int delay) {
        timer.schedule(new SingleThreadTimerTask(flag, runnable), delay);
    }

    public void addTask(Runnable runnable) {
        this.executorService.execute(runnable);
    }

    public Future call(Runnable runnable) {
        return executorService.submit(runnable);
    }

    public void addTaskWithComplete(Runnable runnable) {
        while (true) {
            try {
                addTask(runnable);
                break;
            } catch (RejectedExecutionException e) {
                LoggerService.debug("add boundTask is saturated");
            }
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }

    public void addDelayTimerTask(Runnable runnable, long delay) {
        LoggerService.debug("ThreadPool: add delay task. name({}) delay({})", new Object[] { runnable.getClass().getName(), delay });
        timer.schedule(new ThreadTimerTask(runnable, false), delay);
    }

    public void addTimerTask(Runnable runnable, long period) {
        LoggerService.debug("ThreadPool: add period task. name({}) period({})", new Object[] { runnable.getClass().getName(), period });
        timer.schedule(new ThreadTimerTask(runnable, false), 0, period);
    }

    public void addTimerTask(Runnable runnable, long delay, long period) {
        LoggerService.debug("ThreadPool: add period task. name({}) delay({}) period({})", new Object[] { runnable.getClass().getName(), delay, period });
        timer.schedule(new ThreadTimerTask(runnable, false), delay, period);
    }

    public void addTimerTask(Runnable runnable, Date time) {
        LoggerService.debug("ThreadPool: add timer task. name({}) date({})", new Object[] { runnable.getClass().getName(), time });
        timer.schedule(new ThreadTimerTask(runnable, false), time);
    }

    public void addTimerTaskToPool(Runnable runnable, long period) {
        LoggerService.debug("ThreadPool: add period task. name({}) period({})", new Object[] { runnable.getClass().getName(), period });
        timer.schedule(new ThreadTimerTask(runnable, true), 0, period);
    }

    public void addTimerTaskToPool(Runnable runnable, Date time) {
        LoggerService.debug("ThreadPool: add timer task. name({}) date({})", new Object[] { runnable.getClass().getName(), time });
        timer.schedule(new ThreadTimerTask(runnable, true), time);
    }

    public void addWeekTask(Runnable runnable, Date date) {
        LoggerService.debug("ThreadPool: add week task. name({}) first time({}) ", new Object[] { runnable.getClass().getName(), date });
        timer.schedule(new ThreadTimerTask(runnable, false), date, new Long(7 * 24 * 60 * 60 * 1000).longValue());
    }

    public class ThreadTimerTask extends TimerTask {
        Runnable runnable;
        boolean intoPool = false;

        public ThreadTimerTask(Runnable runnable, boolean intoPool) {
            this.intoPool = intoPool;
            this.runnable = runnable;
        }

        @Override
        public void run() {
            if (intoPool) {
                addTaskWithComplete(runnable);
            } else {
                new Thread(runnable).start();
            }

        }

    }

    public class SingleThreadTimerTask extends TimerTask {
        Runnable runnable;
        Object flag;

        public SingleThreadTimerTask(Object flag, Runnable runnable) {
            this.flag = flag;
            this.runnable = runnable;
        }

        @Override
        public void run() {
            if (flag != null) {
                addSingleTask(flag, runnable);
            } else {
                LoggerService.error("add Single Thread Timer Task error thread{},flag is null", new Object[] { runnable.toString() });
            }

        }

    }

    public class ChampionRejected implements RejectedExecutionHandler {

        @Override
        public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
            LoggerService.error("Thread Pool is Full,activeThread({}) coreSize({})  queuSize({}) maxPoolSize({})", new Object[] { executor.getActiveCount(), executor.getCorePoolSize(),
                    executor.getQueue().size(), executor.getMaximumPoolSize() });

        }

    }

}
