package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailAlliTask;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_alli_task")
public class AlliTaskMail extends MailBasic {

    private static final long serialVersionUID = -6884505732644060528L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.AlliTask);
    }

    public static transient String EntryTableName = "mail_alli_task";

    private int taskIndex = 0;
    private int targetNum;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.taskIndex = rs.getInt("task_index");
        this.targetNum = rs.getInt("target_num");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "task_index", "target_num" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.taskIndex, this.targetNum };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailAlliTask extData = new ViewMailAlliTask();
        extData.taskIndex = this.taskIndex;
        extData.targetNum = this.targetNum;
        return extData;
    }

    public int getTaskIndex() {
        return taskIndex;
    }

    public int getTargetNum() {
        return targetNum;
    }

    public AlliTaskMail setTaskIndex(int taskIndex) {
        this.taskIndex = taskIndex;
        return this;
    }

    public AlliTaskMail setTargetNum(int targetNum) {
        this.targetNum = targetNum;
        return this;
    }

}
