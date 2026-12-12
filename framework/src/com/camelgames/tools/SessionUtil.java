package com.camelgames.tools;

import org.apache.mina.core.session.IoSession;

public class SessionUtil {
    public enum SessionAttrEnum implements EnumInterface {
        user_id("user_id"), // 用户id
        proto_format("proto_format"), // 通信格式
        ;
        private String val;

        private SessionAttrEnum(String val) {
            this.val = val;
        }

        @Override
        public String getValue() {
            return this.val;
        }

    }

    public enum ProtoFormat {
        proto_buff(0), // proto buff
        json(1), // json
        ;
        private int id;

        private ProtoFormat(int id) {
            this.id = id;
        }

        public int getId() {
            return id;
        }

        public static ProtoFormat getEnum(int id) {
            for (ProtoFormat mt : ProtoFormat.values()) {
                if (mt.id == id) {
                    return mt;
                }
            }
            return null;
        }

    }

    interface EnumInterface {
        public String getValue();
    }

    public static ProtoFormat getFormat(IoSession session) {
        if (session == null) {
            return null;
        }
        Object valObj = session.getAttribute(SessionAttrEnum.proto_format.getValue());
        if (valObj == null) {
            return null;
        }

        return ProtoFormat.getEnum(MathUtils.parseInt(valObj));

    }

    public static boolean isJsonFormat(IoSession session) {
        ProtoFormat format = getFormat(session);
        if (format == null) {
            return false;
        }
        return format == ProtoFormat.json;

    }

    public static void setJsonFormat(IoSession session) {
        session.setAttribute(SessionAttrEnum.proto_format.getValue(), ProtoFormat.json.getId());
    }

    public static void setPBFormat(IoSession session) {
        session.setAttribute(SessionAttrEnum.proto_format.getValue(), ProtoFormat.proto_buff.getId());

    }

}
