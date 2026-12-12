package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailRandomTask;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_random_task")
public class RandomTaskMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.RandomTask);
    }

    public static transient String EntryTableName = "mail_random_task";

    private boolean allFinished; // true:全部完成, false:未完成

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.allFinished = rs.getBoolean("all_finished");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "all_finished" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allFinished };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailRandomTask extData = new ViewMailRandomTask();
        extData.allFinished = this.allFinished;
        return extData;
    }

    public boolean isAllFinished() {
        return allFinished;
    }

    public RandomTaskMail setAllFinished(boolean allFinished) {
        this.allFinished = allFinished;
        return this;
    }

}
