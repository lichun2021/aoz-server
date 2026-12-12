package com.camelgames.doomsdayserver.antibot.messagepack.messages;

import org.msgpack.MessagePack;
import org.msgpack.unpacker.MessagePackBufferUnpacker;

public class MyMessagePackBufferUnpacker extends MessagePackBufferUnpacker {

    public MyMessagePackBufferUnpacker(MessagePack msgpack) {
        super(msgpack);
    }

    public MessagePack getMessagePack() {
        return this.msgpack;
    }
}
