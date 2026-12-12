package com.camelgames.doomsdayserver.antibot.messagepack.messages;

import org.msgpack.MessagePack;
import org.msgpack.unpacker.BufferUnpacker;

public class MyMessagePack extends MessagePack {
    static ThreadLocal<MyMessagePack> localInstance = new ThreadLocal<MyMessagePack>();

    public BufferUnpacker createBufferUnpacker() {
        return new MyMessagePackBufferUnpacker(this);
    }

    public static MyMessagePack getInstance() {
        MyMessagePack ret = localInstance.get();
        if (ret == null) {
            ret = new MyMessagePack();
            localInstance.set(ret);
        }
        return ret;
    }
}
