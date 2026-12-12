package com.camelgames.doomsdayserver.cross.client;

import java.net.ProtocolException;

import org.apache.mina.core.buffer.IoBuffer;
import org.apache.mina.core.session.IoSession;
import org.apache.mina.filter.codec.CumulativeProtocolDecoder;
import org.apache.mina.filter.codec.ProtocolCodecFactory;
import org.apache.mina.filter.codec.ProtocolDecoder;
import org.apache.mina.filter.codec.ProtocolDecoderOutput;
import org.apache.mina.filter.codec.ProtocolEncoder;
import org.apache.mina.filter.codec.ProtocolEncoderOutput;

import com.camelgames.doomsdayserver.rpc.RequestProcessor;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCAction;

public class CrossAliBattleMessagePackCodecFactory implements ProtocolCodecFactory {
    CrossMessagePackEncoder encoder = new CrossMessagePackEncoder();
    CrossMessagePackDecoder decoder = new CrossMessagePackDecoder();

    public static class CrossMessagePackDecoder extends CumulativeProtocolDecoder {
        // 下行filter
        public static final int MAX_IMAGE_SIZE = 20 * 1024 * 1024; //最大字节数

        public static final int WARN_MESSAGE_SIZE = 1 * 1024 * 1024; //日志告警阈值
        public static final int DATA_LEN_HEADER = 4;

        @Override
        protected boolean doDecode(IoSession session, IoBuffer in, ProtocolDecoderOutput out) throws Exception {
            if (in.prefixedDataAvailable(DATA_LEN_HEADER, MAX_IMAGE_SIZE)) {

                int dataLen = getDataLen(in);
                if (dataLen <= 0) {
                    throw new ProtocolException();
                }

                byte[] data = new byte[dataLen];
                in.get(data, 0, dataLen);

                int action = MessageBase.parseAction(MyMessagePack.getInstance(), data);
                out.write(MyMessagePack.getInstance().read(data, RequestProcessor.getInstance().getResponseClass(RPCAction.get(action))));
                if (dataLen > WARN_MESSAGE_SIZE) {
                    LoggerService.debug("CrossMessagePackDecoder, find large response message!action={}, len={}", RPCAction.get(action).toString(), dataLen);
                }
                return true;
            }
            return false;
        }

        private int getDataLen(IoBuffer in) {
            int len = in.getInt();
            return len;
        }
    }

    public static class CrossMessagePackEncoder implements ProtocolEncoder {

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

    @Override
    public ProtocolEncoder getEncoder(IoSession session) throws Exception {
        return encoder;
    }

    @Override
    public ProtocolDecoder getDecoder(IoSession session) throws Exception {
        return decoder;
    }
}
