package com.camelgames.storage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import net.spy.memcached.AddrUtil;
import net.spy.memcached.BinaryConnectionFactory;
import net.spy.memcached.MemcachedClient;
import net.spy.memcached.OperationTimeoutException;

import com.camelgames.Constants;
import com.camelgames.tools.LoggerService;

public class MemcachedClientFactory implements Cache {
    protected List<String> serverURIList;
    ThreadLocal<MemcachedClient> client = new ThreadLocal<MemcachedClient>();
    boolean isValid = true;
    private static MemcachedClientFactory instance;
    ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();

    public MemcachedClientFactory() {
        instance = this;
        executor.scheduleWithFixedDelay(new Runnable() {
            public void run() {
                getClient();
                checkHeal();
            }
        }, Constants.MemcachedCheckInterval, Constants.MemcachedCheckInterval, TimeUnit.MILLISECONDS);
    }

    public List<String> getServerURIList() {
        return serverURIList;
    }

    public void setServerURIList(List<String> serverURIList) {
        this.serverURIList = serverURIList;
    }

    public void setServerURIs(String serverURI) {
        this.serverURIList = new ArrayList<String>();
        String[] serverURIs = serverURI.split(",");
        for (String uri : serverURIs) {
            serverURIList.add(uri);
        }
        createClient();
    }

    public void reconnect() {
        getClient().shutdown(1, TimeUnit.SECONDS);
        createClient();
    }

    public static void setInstance(MemcachedClientFactory factory) {
        instance = factory;
    }

    public static MemcachedClientFactory getInstance() {
        return instance;
    }

    public MemcachedClient getClient() {
        if (client.get() == null) {
            createClient();
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
        if (!checkHeal()) {
            LoggerService.error("oh shit, memcached down! {}", new Object[] { client.get().getUnavailableServers() });
            throw new RuntimeException();
        }
        return client.get();
    }

    private void createClient() {
        if (serverURIList == null || serverURIList.size() == 0) {
            return;
        }
        try {
            client.set(new MemcachedClient(new BinaryConnectionFactory(), AddrUtil.getAddresses(serverURIList)));
            try {
                throw new Exception("memcache client debug");
            } catch (Exception e1) {
                LoggerService.debug("new memcached client", e1);
            }
        } catch (IOException e) {
            LoggerService.error("connect memcached server failed", e);
        }
    }

    @Override
    public Object set(String s, Object obj) {
        this.getClient().set(s, Constants.default_memcached_timeout, obj);
        return null;
    }

    @Override
    public Object set(String s, Object obj, long hitPoint) {
        this.getClient().set(s, (int) (hitPoint / 1000), obj);
        return null;
    }

    @Override
    public Object get(String s) {
        try {
            return this.getClient().get(s);
        } catch (OperationTimeoutException e) {
            this.getClient().shutdown(1, TimeUnit.SECONDS);
            this.createClient();
            throw e;
        }
    }

    @Override
    public Object get(String s, boolean refreshHitPoint) {
        Object obj = this.getClient().get(s);
        if (refreshHitPoint) {
            this.getClient().set(s, Constants.default_memcached_timeout, obj);
        }
        return obj;
    }

    @Override
    public Object remove(String s) {
        Object obj = get(s);
        this.getClient().delete(s);
        return obj;
    }

    private boolean checkHeal() {
        if (client.get() == null) {
            return true;
        }
        return client.get().getUnavailableServers().size() == 0;
    }

}
