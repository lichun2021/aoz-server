package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewReturnLeftRedPackage;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "r_l_r_p")
public class ReturnLeftRedPackageMail extends MailBasic {

    /**
     * 
     */
    private static final long serialVersionUID = 8014368756419260721L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.ReturnLeftRedPackage);
    }

    public static transient String EntryTableName = "mail_return_redpackage";

    private int leftMojo;
    private int leftRedPackageCount;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.leftMojo = rs.getInt("left_mojo");
        this.leftRedPackageCount = rs.getInt("left_count");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "left_mojo", "left_count" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.leftMojo, this.leftRedPackageCount };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewReturnLeftRedPackage ext = new ViewReturnLeftRedPackage();
        ext.leftMojo = this.leftMojo;
        ext.leftRedPackageCount = this.leftRedPackageCount;
        return ext;
    }

    public int getLeftMojo() {
        return leftMojo;
    }

    public void setLeftMojo(int leftMojo) {
        this.leftMojo = leftMojo;
    }

    public int getLeftRedPackageCount() {
        return leftRedPackageCount;
    }

    public void setLeftRedPackageCount(int leftRedPackageCount) {
        this.leftRedPackageCount = leftRedPackageCount;
    }

}
