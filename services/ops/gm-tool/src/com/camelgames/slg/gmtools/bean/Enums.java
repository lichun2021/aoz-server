package com.camelgames.slg.gmtools.bean;

public class Enums {
    public static enum OperateEnum {

        activity(0);

        private final int id;

        private OperateEnum(int id) {
            this.id = id;
        }

        public int id() {
            return this.id;
        }
    }

    
    public static enum BanEnum {

        banUser(0),banChat(1);

        private final int id;

        private BanEnum(int id) {
            this.id = id;
        }

        public int id() {
            return this.id;
        }
    }
    public static enum BanOperateEnum {

        ban(0),unban(1);

        private final int id;

        private BanOperateEnum(int id) {
            this.id = id;
        }

        public int id() {
            return this.id;
        }
    }
}
