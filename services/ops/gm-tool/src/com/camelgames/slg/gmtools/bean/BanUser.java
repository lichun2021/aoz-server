package com.camelgames.slg.gmtools.bean;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import com.camelgames.slg.gmtools.WorkingGroupManager;
import com.camelgames.slg.gmtools.bean.configs.GMToolServerProtocol;
import com.camelgames.slg.gmtools.bean.configs.workingservers.GameServer;

public class BanUser {

    public enum BanOperateType {
        ban_chat(0),
        ban_user(1),
        unban_chat(2),
        unban_user(3);
        

        private final int id;

        private BanOperateType(int id) {
            this.id = id;
        }

        public int id() {
            return this.id;
        }

        public static BanUserType get(int id) {
            for (BanUserType e : BanUserType.values()) {
                if (e.id() == id) {
                    return e;
                }
            }
            return null;
        }
    }
    public enum BanUserType {
        user(0),
        device(1);

        private final int id;

        private BanUserType(int id) {
            this.id = id;
        }

        public int id() {
            return this.id;
        }

        public static BanUserType get(int id) {
            for (BanUserType e : BanUserType.values()) {
                if (e.id() == id) {
                    return e;
                }
            }
            return null;
        }
    }

    public enum BanTimeType {
        forever(0), time(1);

        private final int id;

        private BanTimeType(int id) {
            this.id = id;
        }

        public int id() {
            return this.id;
        }

        public static BanTimeType get(int id) {
            for (BanTimeType e : BanTimeType.values()) {
                if (e.id() == id) {
                    return e;
                }
            }
            return null;
        }
    }
 
}
