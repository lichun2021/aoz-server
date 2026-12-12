package com.camelgames.storage;

import com.camelgames.Constants;

import net.spy.memcached.BinaryConnectionFactory;
import net.spy.memcached.HashAlgorithm;

public class MemcachedConnectionFactory extends BinaryConnectionFactory {

    @Override
	public int getTimeoutExceptionThreshold() {
    	return Constants.DEFAULT_MAX_TIMEOUTEXCEPTION_THRESHOLD;
	}

    public MemcachedConnectionFactory() {
        super();
    }

    public MemcachedConnectionFactory(int len, int bufSize) {
        super(len, bufSize);
    }

    public MemcachedConnectionFactory(int len, int bufSize, HashAlgorithm hash) {
        super(len, bufSize, hash);
    }

}
