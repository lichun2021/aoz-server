package com.camelgames.doomsdayserver.bean.mail;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameEnums.PaymentType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailPaymentRecord;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@CacheAnnotation(prefix = "m_pay_record")
public class PaymentRecordMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.PaymentRecord);
    }

    public static transient String EntryTableName = "mail_payment_record";
    private long paymentRecordId;
    private int gid;
    private String packageName;
    private PaymentType paymentType = PaymentType.mojo;
    private int mojo;
    private int freeMojo;
    private int weekCardType;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);

        this.paymentRecordId = rs.getLong("payment_record");
        this.gid = rs.getInt("gid");
        this.packageName = rs.getString("package_name");
        this.paymentType = IdEnum.get(PaymentType.class, rs.getInt("payment_type"));
        this.mojo = rs.getInt("mojo");
        this.freeMojo = rs.getInt("free_mojo");
        this.weekCardType = rs.getInt("week_card_type");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "payment_record", "gid", "package_name", "payment_type", "mojo",
                "free_mojo", "week_card_type" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.paymentRecordId, this.gid, this.packageName, this.paymentType.id(), this.mojo, this.freeMojo, this.weekCardType };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getPaymentRecordId() {
        return paymentRecordId;
    }

    public int getGid() {
        return gid;
    }

    public void setPaymentRecordId(long paymentRecordId) {
        this.paymentRecordId = paymentRecordId;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
    }

    public PaymentType getPaymentType() {
        return paymentType;
    }

    public void setPaymentType(PaymentType paymentType) {
        this.paymentType = paymentType;
    }

    public int getMojo() {
        return mojo;
    }

    public int getFreeMojo() {
        return freeMojo;
    }

    public void setMojo(int mojo) {
        this.mojo = mojo;
    }

    public void setFreeMojo(int freeMojo) {
        this.freeMojo = freeMojo;
    }

    public int getWeekCardType() {
        return weekCardType;
    }

    public void setWeekCardType(int weekCardType) {
        this.weekCardType = weekCardType;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailPaymentRecord ext = new ViewMailPaymentRecord();
        ext.paymentType = this.paymentType.id();
        if (this.paymentType == PaymentType.mojo || this.paymentType == PaymentType.newLotteryTicket) {
            ext.mojo = this.mojo;
            ext.freeMojo = this.freeMojo;
        } else if (this.paymentType == PaymentType.pack) {
            ext.packageName = this.packageName;
        } else if (this.paymentType == PaymentType.monthcard) {

        } else if (this.paymentType == PaymentType.weekcard) {
            ext.weekCardType = this.weekCardType;
        } else if (this.paymentType == PaymentType.aozCoin || this.paymentType == PaymentType.aozCoinEx) {
            ext.aozCoin = RewardUtil.fromList(this.reward).stream().filter(l -> l.getId() == GlobalType.aozCoin.id() 
                    || l.getId() == GlobalType.freeAozCoin.id() || l.getId() == GlobalType.gmAozCoin.id()).mapToInt(l -> l.getCount()).sum();
        }
        return ext;
    }

}