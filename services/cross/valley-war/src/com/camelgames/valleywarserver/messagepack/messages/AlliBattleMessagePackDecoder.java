package com.camelgames.valleywarserver.messagepack.messages;

import java.net.ProtocolException;

import org.apache.mina.core.buffer.IoBuffer;
import org.apache.mina.core.session.IoSession;
import org.apache.mina.filter.codec.CumulativeProtocolDecoder;
import org.apache.mina.filter.codec.ProtocolDecoderOutput;

import com.camelgames.messages.MyMessagePack;
import com.camelgames.valleywarserver.rpc.RequestContext;
import com.camelgames.valleywarserver.rpc.RequestProcessor;
import com.camelgames.valleywarserver.service.LoggerService;

public class AlliBattleMessagePackDecoder extends CumulativeProtocolDecoder {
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

            byte[] data = new byte[dataLen];
            in.get(data, 0, dataLen);

            LoggerService.debug("received request data.len=[" + data.length + "] data: " + MyMessagePack.getInstance().read(data).toString());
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
