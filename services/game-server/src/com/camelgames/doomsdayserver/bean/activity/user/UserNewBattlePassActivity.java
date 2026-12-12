package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "u_nbp_a")
public class UserNewBattlePassActivity extends UserActivityBasic {

    private static final long serialVersionUID = 3646880866745504884L;

    private boolean buyBattlePass;
    private int buyTime; //购买时间
    
    private boolean finish; //是否结束，并发送了相关未领取的奖品
    private int finishTime; //结束的时间
    private int notifyTaskCount; //上一次弹高阶奖励说明弹窗的任务数量

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.buyBattlePass = rs.getBoolean("buy_battle_pass");
        this.buyTime = rs.getInt("buy_time");
        this.finish = rs.getBoolean("finish");
        this.finishTime = rs.getInt("finish_time");
        this.notifyTaskCount = rs.getInt("notify_task_count");
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "buy_battle_pass", "buy_time", "finish", "finish_time", "notify_task_count" };
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { buyBattlePass, this.buyTime, finish, finishTime, notifyTaskCount };
    }

    @Override
    public String getEntryTableName() {
        return "user_new_battle_pass_activity";
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public boolean isBuyBattlePass() {
        return buyBattlePass;
    }

    public void setBuyBattlePass(boolean buyBattlePass) {
        this.buyBattlePass = buyBattlePass;
    }

    public boolean isFinish() {
        return finish;
    }

    public void setFinish(boolean finish) {
        this.finish = finish;
    }

    public int getFinishTime() {
        return finishTime;
    }

    public void setFinishTime(int finishTime) {
        this.finishTime = finishTime;
    }

    public int getBuyTime() {
        return buyTime;
    }

    public void setBuyTime(int buyTime) {
        this.buyTime = buyTime;
    }

    public int getNotifyTaskCount() {
        return notifyTaskCount;
    }

    public void setNotifyTaskCount(int notifyTaskCount) {
        this.notifyTaskCount = notifyTaskCount;
    }

}
