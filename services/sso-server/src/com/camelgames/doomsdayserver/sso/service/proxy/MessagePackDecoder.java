package com.camelgames.doomsdayserver.sso.service.proxy;

import java.net.ProtocolException;

import org.apache.mina.core.buffer.IoBuffer;
import org.apache.mina.core.session.IoSession;
import org.apache.mina.filter.codec.CumulativeProtocolDecoder;
import org.apache.mina.filter.codec.ProtocolDecoderOutput;

import com.camelgames.tools.ServerUtility;

public class MessagePackDecoder extends CumulativeProtocolDecoder {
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
                data = ServerUtility.ungzip(data);
            }

            ServerUtility.dataEncrypt(data);
            out.write(data);
            return true;
        }
        return false;
    }

    private int getDataLen(IoBuffer in) {
        int len = in.getInt();
        return len;
    }
}
