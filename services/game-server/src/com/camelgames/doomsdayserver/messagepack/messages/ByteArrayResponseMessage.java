package com.camelgames.doomsdayserver.messagepack.messages;

import java.io.IOException;

import com.camelgames.messages.MyMessagePack;

public class ByteArrayResponseMessage extends ResponseMessage {
    byte[] data;

    public ByteArrayResponseMessage(byte[] data) {
        this.data = data;
    }

    protected byte[] toByteArray() throws IOException {
        if (data != null) {
            byte[] ret = new byte[data.length];
            System.arraycopy(data, 0, ret, 0, data.length);
            return ret;
        } else {
            return data;
        }
    }

    /**
     * 内部调试调用的结构
     * 
     * @return
     */
    public byte[] getDataInternal() {
        return data;
    }

    @Override
    public String toString() {
        try {
            return MyMessagePack.getInstance().read(data).toString();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public String getDebugString() {
        try {
            return MyMessagePack.getInstance().read(data).toString();
        } catch (IOException e) {
            return "";
        }
    }
}
