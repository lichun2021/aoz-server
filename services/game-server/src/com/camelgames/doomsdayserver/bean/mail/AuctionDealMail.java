package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAuctionDeal;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "auc_deal_mail")
public class AuctionDealMail extends MailBasic {

    private static final long serialVersionUID = 7502531312221592026L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AuctionDeal);
    }

    public static transient String EntryTableName = "mail_auction_deal";
    private int buyout;//是否一口价
    private int dealPrice;


    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.buyout = rs.getInt("buyout");
        this.dealPrice = rs.getInt("deal_price");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward" ,"buyout","deal_price"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId,
                GameUtility.convertListToString(this.reward), this.buyout, this.dealPrice};
    }


    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    public int getBuyout() {
        return buyout;
    }

    public void setBuyout(int buyout) {
        this.buyout = buyout;
    }

    public int getDealPrice() {
        return dealPrice;
    }

    public void setDealPrice(int dealPrice) {
        this.dealPrice = dealPrice;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAuctionDeal view = new ViewMailAuctionDeal();
        view.isBuyout = this.buyout;
        view.dealPrice = this.dealPrice;
        view.rewards = this.reward;
        return view;
    }

}
