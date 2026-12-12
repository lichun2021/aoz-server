package com.camelgames.crosskingdomwarserver.messagepack.messages;

import org.apache.mina.core.buffer.IoBuffer;
import org.apache.mina.core.session.IoSession;
import org.apache.mina.filter.codec.ProtocolEncoder;
import org.apache.mina.filter.codec.ProtocolEncoderOutput;

import com.camelgames.messages.MyMessagePack;

public class AlliBattleMessagePackEncoder implements ProtocolEncoder {

    @Override
    public void encode(IoSession session, Object message, ProtocolEncoderOutput out) throws Exception {
        byte[] bytes = MyMessagePack.getInstance().write(message);

        int len = bytes.length;
        IoBuffer buf = IoBuffer.allocate(len + 4).setAutoExpand(true);

        buf.put(toByteArray(len));
        buf.put(bytes);
        buf.flip();
        out.write(buf);
    }

    @Override
    public void dispose(IoSession session) throws Exception {

    }

    private static byte[] toByteArray(int iSource) {
        byte[] bLocalArr = new byte[4];
        for (int i = 0; (i < 4); i++) {
            bLocalArr[4 - i - 1] = (byte) (iSource >> 8 * i & 0xFF);
        }
        return bLocalArr;
    }

}
