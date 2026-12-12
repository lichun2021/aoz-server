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

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCCrossVoidResponse;
import com.camelgames.doomsdayserver.rpc.RequestProcessor;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MyMessagePack;
import com.camelgames.rpc.RPCAction;
import com.camelgames.tools.ServerUtility;

public class CrossGSMessagePackCodecFactory implements ProtocolCodecFactory {
    CrossGSMessagePackEncoder encoder = new CrossGSMessagePackEncoder();
    CrossGSMessagePackDecoder decoder = new CrossGSMessagePackDecoder();

    public static class CrossGSMessagePackDecoder extends CumulativeProtocolDecoder {
        // 下行filter
        public static final int MAX_IMAGE_SIZE = 5 * 1024 * 1024;
        public static final int DATA_LEN_HEADER = 4;

        @Override
        protected boolean doDecode(IoSession session, IoBuffer in, ProtocolDecoderOutput out) throws Exception {
            if (in.prefixedDataAvailable(DATA_LEN_HEADER, MAX_IMAGE_SIZE)) {

                int dataLen = getDataLen(in);
                if (dataLen <= 0) {
                    throw new ProtocolException();
                }

                byte[] data = new byte[dataLen - 1];
                boolean openGzip = in.get() == 1;
                in.get(data, 0, dataLen - 1);
                if (openGzip) {
                    data = GameUtility.ungzip(data);
                }
                ServerUtility.dataEncrypt(data);
                int action = MessageBase.parseAction(MyMessagePack.getInstance(), data);
                Class clazz = RequestProcessor.getInstance().getResponseClass(RPCAction.get(action));
                if (clazz == null) {
                    clazz = RPCCrossVoidResponse.class;
                }
                try {
                    out.write(MyMessagePack.getInstance().read(data, clazz));
                } catch (Exception e) {
                    e.printStackTrace();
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

    public static class CrossGSMessagePackEncoder implements ProtocolEncoder {

        @Override
        public void encode(IoSession session, Object message, ProtocolEncoderOutput out) throws Exception {
            byte[] bytes = MyMessagePack.getInstance().write(message);

            int len = bytes.length;
            IoBuffer buf = IoBuffer.allocate(len + 4).setAutoExpand(true);

            buf.put(toByteArray(len));
            GameUtility.dataEncrypt(bytes);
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
