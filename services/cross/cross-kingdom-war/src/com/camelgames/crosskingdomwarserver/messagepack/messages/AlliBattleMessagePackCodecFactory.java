package com.camelgames.crosskingdomwarserver.messagepack.messages;

import org.apache.mina.core.session.IoSession;
import org.apache.mina.filter.codec.ProtocolCodecFactory;
import org.apache.mina.filter.codec.ProtocolDecoder;
import org.apache.mina.filter.codec.ProtocolEncoder;

public class AlliBattleMessagePackCodecFactory implements ProtocolCodecFactory {
    AlliBattleMessagePackEncoder encoder = new AlliBattleMessagePackEncoder();
    AlliBattleMessagePackDecoder decoder = new AlliBattleMessagePackDecoder();

    @Override
    public ProtocolEncoder getEncoder(IoSession session) throws Exception {
        return encoder;
    }

    @Override
    public ProtocolDecoder getDecoder(IoSession session) throws Exception {
        return decoder;
    }
}
