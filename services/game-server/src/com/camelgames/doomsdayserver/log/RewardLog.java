package com.camelgames.doomsdayserver.log;

import com.camelgames.GameEnum;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class RewardLog extends MessageBase {
    @MessageField(name = "u")
    public long userId;
    @MessageField(name = "r")
    public Reward reward;
    @MessageField(name = "p")
    public String[] params = new String[0];
    @MessageField(name = "n")
    public String logName;
    @MessageField(name = "r_t")
    public int requestType = 0;

    public static enum RewardLogRequestType implements GameEnum {
        Default(0), DeltaReward(1), ConvertToExpiredBox(2), DeleteInvalidItem(3), PaymentRefund(4), PackPayment(5),
        ;

        final int id;
        private RewardLogRequestType(int id) {
            this.id = id;
        }

        @Override
        public int id() {
            return id;
        }
    }

    public RewardLog() {

    }

    public RewardLog(int id, int count, String... params) {
        reward = new Reward(id, count);
        this.params = params;
    }

    public RewardLog(int id, int count, RewardLogRequestType requestType, String... params) {
        reward = new Reward(id, count);
        this.requestType = requestType.id();
        this.params = params;
    }

    public RewardLog(int id, int level, int count, String... params) {
        reward = new Reward(id, level, count);
        this.params = params;
    }

    public RewardLog(int id, int level, int count, RewardLogRequestType requestType, String... params) {
        reward = new Reward(id, level, count);
        this.requestType = requestType.id();
        this.params = params;
    }

    public RewardLog(Reward reward, String... params) {
        this.reward = reward;
        this.params = params;
    }

    public String getLogName() {
        return logName;
    }

    public void setLogName(String logName) {
        this.logName = logName;
    }
}
