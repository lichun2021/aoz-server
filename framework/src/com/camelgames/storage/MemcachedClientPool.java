package com.camelgames.storage;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import com.camelgames.Constants;

import net.spy.memcached.AddrUtil;
import net.spy.memcached.MemcachedClient;

public class MemcachedClientPool extends MemcachedClientFactory {
	private CopyOnWriteArrayList<MemcachedClient> clientPool;

	private int poolsize;
	private int currentPos;
	
	public MemcachedClientPool(int poolsize, String serverurls) throws IOException{
		List<String> urls = new ArrayList<String>();		
		String [] urlsArray = serverurls.split(",");
		for (String url : urlsArray) {
			urls.add(url);
		}
		clientPool = new CopyOnWriteArrayList<MemcachedClient>();
		currentPos = 0;
		this.poolsize = poolsize;
		for (int i = 0; i < poolsize; ++i) {
			try {
				clientPool.add(new MemcachedClient(new MemcachedConnectionFactory(), AddrUtil.getAddresses(urls)));
			} catch (IOException e) {
				throw e;
			}
		}
		MemcachedClientFactory.setInstance(this);
	}
	
	
	@Override
	public void reconnect() {
		//由于是连接池管理，屏蔽掉这个功能
	}

	@Override
	public MemcachedClient getClient() {
		int pos = currentPos;
		if (pos < poolsize - 1) {
			currentPos = pos + 1;
		} else
			currentPos = 0;
		return clientPool.get(pos);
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
        return this.getClient().get(s);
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

}
