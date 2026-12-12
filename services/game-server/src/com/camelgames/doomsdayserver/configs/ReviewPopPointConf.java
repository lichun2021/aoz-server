package com.camelgames.doomsdayserver.configs;

import java.util.List;

import org.msgpack.annotation.Message;

import com.camelgames.messages.MessageBase;
import com.google.common.collect.Lists;

public class ReviewPopPointConf extends MessageBase {

    int id;
    List<ReviewPopPointSubConf> subs = Lists.newArrayList();

    public void init(Row row) {
        id = row.getCellByName("id").getInt();
    }

    @Message
    public class ReviewPopPointSubConf extends MessageBase {

        int level;
        int gid;
        int score;
        String name;

        public ReviewPopPointSubConf() {

        }

        public ReviewPopPointSubConf(Row row) {
            this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            this.gid = row.getCellByName("gid").getInt(0);
            this.score = row.getCellByName("score").getInt(0);
            this.name = row.getCellByName("name").getString();
        }

        public int getLevel() {
            return level;
        }

        public int getGid() {
            return gid;
        }

        public int getScore() {
            return score;
        }

        public String getName() {
            return name;
        }

    }

    public int getId() {
        return id;
    }

    public void addReviewPopPointSubConf(Row row) {
        ReviewPopPointSubConf sub = new ReviewPopPointSubConf(row);
        this.subs.add(sub);
    }

    public int calcScore(int key, int num) {
        int s = 0;
        for (ReviewPopPointSubConf sub : this.subs) {
            if (sub.getGid() == key) {
                s += num * sub.getScore();
            }
            if (sub.getLevel() == key) {
                s += num * sub.getScore();
            }
        }
        return s;
    }

}
