package com.camelgames.messages;

import org.msgpack.MessagePack;

public class MyMessagePack extends MessagePack {
    static ThreadLocal<MyMessagePack> localInstance = new ThreadLocal<MyMessagePack>();

    public static MyMessagePack getInstance() {
        MyMessagePack ret = localInstance.get();
        if (ret == null) {
            ret = new MyMessagePack();
            localInstance.set(ret);
        }
        return ret;
    }
}
