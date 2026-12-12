package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAuctionGoldReturn;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "auc_gold_return_mail")
public class AuctionGoldReturnMail extends MailBasic {

    private static final long serialVersionUID = 4502531312221592026L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AuctionReturn);
    }

    public static transient String EntryTableName = "mail_auction_gold_return";
    private long itemId;
    private int itemGid;
    private int gold;
    protected List<Integer> auctionReward = Lists.newArrayList();

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.itemId = rs.getLong("itemid");
        this.itemGid = rs.getInt("item_gid");
        this.gold = rs.getInt("gold");
        this.auctionReward = GameUtility.convertStringToList(rs.getString("auction_reward"), Integer.class);
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward" ,"itemid","item_gid", "gold", "auction_reward"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId,
                GameUtility.convertListToString(this.reward), this.itemId, this.itemGid, this.gold,GameUtility.convertListToString(this.auctionReward)};
    }


    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    public long getItemId() {
        return itemId;
    }

    public void setItemId(long itemId) {
        this.itemId = itemId;
    }

    public int getItemGid() {
        return itemGid;
    }

    public void setItemGid(int itemGid) {
        this.itemGid = itemGid;
    }

    public int getGold() {
        return gold;
    }

    public void setGold(int gold) {
        this.gold = gold;
    }
    
    public List<Integer> getAuctionReward() {
        return auctionReward;
    }

    public void setAuctionReward(List<Integer> auctionReward) {
        this.auctionReward = auctionReward;
    }
    

    @Override
    public MessageBase getExtData() {
        ViewMailAuctionGoldReturn view = new ViewMailAuctionGoldReturn();
        view.itemId = this.itemId;
        view.itemGid = this.itemGid;
        view.gold = this.gold;
        view.auctionRewards = this.auctionReward;
        return view;
    }

}
