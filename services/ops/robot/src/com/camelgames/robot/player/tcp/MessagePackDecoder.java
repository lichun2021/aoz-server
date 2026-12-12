package com.camelgames.robot.player.tcp;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.RequestMessage;
import com.camelgames.doomsdayserver.messagepack.messages.ResponseMessage;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCVoidResponse;
import com.camelgames.messages.MessageAction;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MyMessagePack;
import org.apache.mina.core.buffer.IoBuffer;
import org.apache.mina.core.session.IoSession;
import org.apache.mina.filter.codec.CumulativeProtocolDecoder;
import org.apache.mina.filter.codec.ProtocolDecoderOutput;
import org.reflections.Reflections;

import java.net.ProtocolException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

public class MessagePackDecoder extends CumulativeProtocolDecoder {
    // 下行filter
    public static final int MAX_IMAGE_SIZE = 5 * 1024 * 1024;
    public static final int DATA_LEN_HEADER = 4;
    private static Map<Integer, Class<? extends MessageBase>> messageClasses = new HashMap<Integer, Class<? extends MessageBase>>();

    static {
        synchronized (MessagePackDecoder.class) {
            try {

                String packageName = "com.camelgames.doomsdayserver";
                List<String> messageClassNames = searchMessageClassByReflections(packageName);
                for (String className : messageClassNames) {
                    Class clazz = Class.forName(className, true, Thread.currentThread().getContextClassLoader());
                    MessageAction action = (MessageAction) clazz.getAnnotation(MessageAction.class);
                    if (action != null) {
                        messageClasses.put(action.action().id(), clazz);
                        // System.out.println(action.action().id() + " " + clazz.getName());
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    private static List<String> searchMessageClassByReflections(String packageName) {
        Reflections reflections = new Reflections(packageName);
        Set<String> result = new TreeSet<>();

        for (Class<? extends RequestMessage> requestMessageClass : reflections.getSubTypesOf(RequestMessage.class)) {
            if (GameUtility.isSpringComponent(requestMessageClass) && GameUtility.isInPackage(requestMessageClass.getName(), packageName)) {
                result.add(requestMessageClass.getName());
            }
        }

        for (Class<? extends ResponseMessage> responseMessageClass : reflections.getSubTypesOf(ResponseMessage.class)) {
            if (GameUtility.isSpringComponent(responseMessageClass) && GameUtility.isInPackage(responseMessageClass.getName(), packageName)) {
                result.add(responseMessageClass.getName());
            }
        }
        return new ArrayList<>(result);
    }

    @Override
    protected boolean doDecode(IoSession session, IoBuffer in, ProtocolDecoderOutput out) throws Exception {
        if (in.prefixedDataAvailable(DATA_LEN_HEADER, MAX_IMAGE_SIZE)) {
            // 如何判断数据格式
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
            GameUtility.dataEncrypt(data);

            int action = MessageBase.parseAction(MyMessagePack.getInstance(), data);
            if (messageClasses.containsKey(action) && ResponseMessage.class.isAssignableFrom(messageClasses.get(action))) {
                out.write(MyMessagePack.getInstance().read(data, messageClasses.get(action)));
            } else {
                RPCVoidResponse rpcVoidResponse = (RPCVoidResponse)MyMessagePack.getInstance().read(data, messageClasses.get(0));
                rpcVoidResponse.setAction(action);
                out.write(rpcVoidResponse);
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
