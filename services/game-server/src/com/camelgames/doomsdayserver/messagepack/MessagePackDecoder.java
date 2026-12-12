package com.camelgames.doomsdayserver.messagepack;

import java.net.ProtocolException;

import org.apache.mina.core.buffer.IoBuffer;
import org.apache.mina.core.session.IoSession;
import org.apache.mina.filter.codec.CumulativeProtocolDecoder;
import org.apache.mina.filter.codec.ProtocolDecoderOutput;

import com.camelgames.doomsdayserver.Bootstrap;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.rpc.RequestProcessor;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.MyMessagePack;

public class MessagePackDecoder extends CumulativeProtocolDecoder {
    // 下行filter
    public static final int MAX_IMAGE_SIZE = 5 * 1024 * 1024;
    public static final int DATA_LEN_HEADER = 4;
    public static final int xor = 33;

    @Override
    protected boolean doDecode(IoSession session, IoBuffer in, ProtocolDecoderOutput out) throws Exception {
        if (in.prefixedDataAvailable(DATA_LEN_HEADER, MAX_IMAGE_SIZE) && Bootstrap.isStarted()) {
            // 如何判断数据格式
            int dataLen = getDataLen(in);
            if (dataLen <= 0 || dataLen > 50 * 1024 * 1024) {
                throw new ProtocolException();
            }

            byte[] data = new byte[dataLen];
            in.get(data, 0, dataLen);
            GameUtility.dataEncrypt(data);
            // System.out.println(JsonUtils.toString(data));
            if (LoggerService.isTraceEnabled()) {
                LoggerService.trace("received request data.len=[" + data.length + "] data: " + MyMessagePack.getInstance().read(data).toString());
            }
            RequestContext contextPair = RequestProcessor.getInstance().generateRequest(data);
            out.write(contextPair);
            return true;
        }
        return false;
    }

    private int getDataLen(IoBuffer in) {
        int len = in.getInt();
        return len;
    }
}
