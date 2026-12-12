package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class FarmPointConf extends MessageBase {
    int gid;
    List<FarmPointLevelConf> levelConfs = new ArrayList<FarmPointLevelConf>();

    public static class FarmPointLevelConf extends MessageBase {
        int level;
        int stock;
        int speed;
        int limitTime;
        int limitUser;

        @MessageField(name = "lv")
        public int getLevel() {
            return level;
        }

        @MessageField(name = "stock")
        public int getStock() {
            return stock;
        }

        @MessageField(name = "sp")
        public int getSpeed() {
            return speed;
        }

        @MessageField(name = "limit_t")
        public int getLimitTime() {
            return limitTime;
        }

        @MessageField(name = "limit_u")
        public int getLimitUser() {
            return limitUser;
        }

        public FarmPointLevelConf() {
        }

        public FarmPointLevelConf(Row row) {
            this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            this.stock = row.getCellByName("stock").getInt();
            this.speed = row.getCellByName("speed").getInt();
            this.limitTime = row.getCellByName("limitTime").getInt();
            this.limitUser = row.getCellByName("limitUser").getInt();
        }
    }

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
    }

    public void addLevelConf(Row row) {
        FarmPointLevelConf lvConf = new FarmPointLevelConf(row);
        levelConfs.add(lvConf);
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "lvls")
    public List<FarmPointLevelConf> getLevelConfs() {
        return levelConfs;
    }
}
