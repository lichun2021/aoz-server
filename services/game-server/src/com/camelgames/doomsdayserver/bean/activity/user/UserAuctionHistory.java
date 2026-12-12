package com.camelgames.doomsdayserver.bean.activity.user;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewUserAuctionHistory;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "UserAuctionHistory_")
public class UserAuctionHistory extends UserActivityBasic {

    private static final long serialVersionUID = 1l;

    public static final String EntryTableName = "user_auction_history";
    
    private int historyType;//1 ：发起竞价  2 竞价被超越 3 竞价获得 4 一口价获得
    private int price;
    private int historyTime;
    private List<Integer> reward = Lists.newArrayList();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.historyType = rs.getInt("history_type");
        this.price = rs.getInt("price");
        this.historyTime = rs.getInt("history_time");
        this.reward = GameUtility.convertStringToList(rs.getString("reward"), Integer.class);
    }

    @Override
    protected String[] getExtraColumns() {
        return new String[] { "history_type", "price", "history_time", "reward"};
    }

    @Override
    protected Object[] getExtraValues() {
        return new Object[] { historyType, price, historyTime,GameUtility.convertListToString(this.reward)};
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    public int getHistoryType() {
        return historyType;
    }

    public void setHistoryType(int historyType) {
        this.historyType = historyType;
    }

    public int getPrice() {
        return price;
    }

    public void setPrice(int price) {
        this.price = price;
    }

    public int getHistoryTime() {
        return historyTime;
    }

    public void setHistoryTime(int historyTime) {
        this.historyTime = historyTime;
    }

    public List<Integer> getReward() {
        return reward;
    }

    public void setReward(List<Integer> reward) {
        this.reward = reward;
    }

    public ViewUserAuctionHistory toView() {
        ViewUserAuctionHistory view = new ViewUserAuctionHistory();
        view.historyType = this.historyType;
        view.price = this.price;
        view.rewards = this.reward;
        view.historyTime = this.historyTime;
        return view;
    }
}
