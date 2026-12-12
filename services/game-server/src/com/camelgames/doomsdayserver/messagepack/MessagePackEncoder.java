package com.camelgames.doomsdayserver.messagepack;

import java.net.InetSocketAddress;

import org.apache.commons.lang.StringUtils;
import org.apache.mina.core.buffer.IoBuffer;
import org.apache.mina.core.session.IoSession;
import org.apache.mina.filter.codec.ProtocolEncoder;
import org.apache.mina.filter.codec.ProtocolEncoderOutput;

import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCAlliBattleAddMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCAlliBattleDeleteMarchingTroop;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCBackHomeAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCCancelMoveAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCHealAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCJoinAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCMoveAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSendAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSpeedUpAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSpyAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCSyncAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCTransferAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUnWatchAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCUpdateAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWatchAlliBattle;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.alliacebattle.RPCWithdrawAlliBattle;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.Time;

public class MessagePackEncoder implements ProtocolEncoder {
    final public static int gzipLimit = 1024 * 30;

    // @Override
    // public void encode(IoSession session, Object message,
    // ProtocolEncoderOutput out) throws Exception {
    // long time = Time.nowLong();
    // byte[] bytes =
    // RequestProcessor.getInstance().getMsgpack().write(message);
    //
    // int len = bytes.length;
    // IoBuffer buf = IoBuffer.allocate(len + 4).setAutoExpand(true);
    // buf.put(toByteArray(len));
    // buf.put(bytes);
    // buf.flip();
    // out.write(buf);
    // LoggerService.debug(message.getClass().getName() + " encode time " +
    // (Time.nowLong() - time));
    // }

    @Override
    public void encode(IoSession session, Object message, ProtocolEncoderOutput out) throws Exception {
        if (((MessageBase) message).getBytes() != null) {
            LoggerService.debug("reuse message byte {}", message.getClass().getName());
        }
        byte[] bytes = ((MessageBase) message).toEncodedByteArray();

        int len = bytes.length + 1;
        IoBuffer buf = IoBuffer.allocate(len + 4).setAutoExpand(true);

        buf.put(toByteArray(len));
        buf.put((byte) (((MessageBase) message).isByteZipped() ? 1 : 0));
        buf.put(bytes);
        buf.flip();
        out.write(buf);
        String ip = ((InetSocketAddress) session.getRemoteAddress()).getAddress().getHostAddress();
        if (StringUtils.equals(ip, "106.37.184.46")) {
            LoggerService.tcpdump(session, buf.array());
        }
        logSpecialMsg(session, message, len);
        LoggerService.logOutput(session, (MessageBase) message);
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
    

    private void logSpecialMsg(IoSession session, Object message, int len) {
        try {
            Object obj = session.getAttribute("user_id");
            if (obj == null || !(obj instanceof Long)) {
                return;
            }
            long userId = (Long) obj;
            Integer sid = null;
            String responseClass = "";
            if (message instanceof RPCSyncAlliBattle.Response) {
                RPCSyncAlliBattle.Response msg = (RPCSyncAlliBattle.Response) message;
                sid = msg.sid;
                responseClass = "RPCSyncAlliBattle.Response";
            } else if (message instanceof RPCWatchAlliBattle.Response) {
                RPCWatchAlliBattle.Response msg = (RPCWatchAlliBattle.Response) message;
                sid = msg.sid;
                responseClass = "RPCWatchAlliBattle.Response";
            } else if (message instanceof RPCUnWatchAlliBattle.Response) {
                RPCUnWatchAlliBattle.Response msg = (RPCUnWatchAlliBattle.Response) message;
                sid = msg.sid;
                responseClass = "RPCUnWatchAlliBattle.Response";
            } else if (message instanceof RPCJoinAlliBattle.Response) {
                RPCJoinAlliBattle.Response msg = (RPCJoinAlliBattle.Response) message;
                sid = msg.sid;
                responseClass = "RPCJoinAlliBattle.Response";
            } else if (message instanceof RPCMoveAlliBattle.Response) {
                RPCMoveAlliBattle.Response msg = (RPCMoveAlliBattle.Response) message;
                sid = msg.sid;
                responseClass = "RPCMoveAlliBattle.Response";
            } else if (message instanceof RPCCancelMoveAlliBattle.Response) {
                RPCCancelMoveAlliBattle.Response msg = (RPCCancelMoveAlliBattle.Response) message;
                sid = msg.sid;
                responseClass = "RPCCancelMoveAlliBattle.Response";
            } else if (message instanceof RPCSpeedUpAlliBattle.Response) {
                RPCSpeedUpAlliBattle.Response msg = (RPCSpeedUpAlliBattle.Response) message;
                sid = msg.sid;
                responseClass = "RPCSpeedUpAlliBattle.Response";
            } else if (message instanceof RPCWithdrawAlliBattle.Response) {
                RPCWithdrawAlliBattle.Response msg = (RPCWithdrawAlliBattle.Response) message;
                sid = msg.sid;
                responseClass = "RPCWithdrawAlliBattle.Response";
            } else if (message instanceof RPCBackHomeAlliBattle.Response) {
                RPCBackHomeAlliBattle.Response msg = (RPCBackHomeAlliBattle.Response) message;
                sid = msg.sid;
                responseClass = "RPCBackHomeAlliBattle.Response";
            } else if (message instanceof RPCSendAlliBattle.Response) {
                RPCSendAlliBattle.Response msg = (RPCSendAlliBattle.Response) message;
                sid = msg.sid;
                responseClass = "RPCSendAlliBattle.Response";
            } else if (message instanceof RPCSpyAlliBattle.Response) {
                RPCSpyAlliBattle.Response msg = (RPCSpyAlliBattle.Response) message;
                sid = msg.sid;
                responseClass = "RPCSpyAlliBattle.Response";
            } else if (message instanceof RPCHealAlliBattle.Response) {
                RPCHealAlliBattle.Response msg = (RPCHealAlliBattle.Response) message;
                sid = msg.sid;
                responseClass = "RPCHealAlliBattle.Response";
            } else if (message instanceof RPCUpdateAlliBattle.Response) {
                RPCUpdateAlliBattle.Response msg = (RPCUpdateAlliBattle.Response) message;
                sid = msg.sid;
                responseClass = "RPCUpdateAlliBattle.Response";
            } else if (message instanceof RPCTransferAlliBattle.Response) {
                RPCTransferAlliBattle.Response msg = (RPCTransferAlliBattle.Response) message;
                sid = msg.sid;
                responseClass = "RPCTransferAlliBattle.Response";
            } else if (message instanceof RPCAlliBattleAddMarchingTroop.Response) {
                RPCAlliBattleAddMarchingTroop.Response msg = (RPCAlliBattleAddMarchingTroop.Response) message;
                sid = msg.sid;
                responseClass = "RPCAlliBattleAddMarchingTroop.Response";
            } else if (message instanceof RPCAlliBattleDeleteMarchingTroop.Response) {
                RPCAlliBattleDeleteMarchingTroop.Response msg = (RPCAlliBattleDeleteMarchingTroop.Response) message;
                sid = msg.sid;
                responseClass = "RPCAlliBattleDeleteMarchingTroop.Response";
            } else {
                return;
            }
            LoggerService.debug("CrossCallbackEvent user:{},reponseClass:{},sid:{},bytes:{},time:{}", userId, responseClass, sid, len, Time.nowLong());
        } catch (Throwable t) {
            LoggerService.debug("CrossCallbackEvent throwable erro");
        }
    }

}
