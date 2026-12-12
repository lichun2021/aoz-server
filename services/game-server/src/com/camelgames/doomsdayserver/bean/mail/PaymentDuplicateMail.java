package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailPaymentRecord;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "m_pay_dup")
public class PaymentDuplicateMail extends MailBasic {

    private static final long serialVersionUID = -1L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.PaymentDuplicate);
    }

    public static transient String EntryTableName = "mail_payment_duplicate";
    private int coin;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.coin = rs.getInt("coin");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content",
                "reward", "coin" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime,
                this.titleId, this.contentId, GameUtility.convertListToString(this.reward), this.coin };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getCoin() {
        return coin;
    }

    public void setCoin(int coin) {
        this.coin = coin;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailPaymentRecord ext = new ViewMailPaymentRecord();
        ext.aozCoin = coin;
        return ext;
    }

}
