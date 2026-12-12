package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailOpenServer;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "open_svr_act_m")
public class OpenServerActivityMail extends MailBasic {

    private static final long serialVersionUID = 6127623811674997089L;
    public static final String EntryTableName = "mail_open_server_act";

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.OpenServer);
    }

    private boolean allFinish;
    private int gid;
    private int level;
    private int targetNum;
    private int progress;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.allFinish = rs.getBoolean("all_finish");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.targetNum = rs.getInt("target_num");
        this.progress = rs.getInt("progress");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "all_finish", "gid", "level", "target_num", "progress" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                this.allFinish, this.gid, this.level, this.targetNum, this.progress };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailOpenServer extData = new ViewMailOpenServer();
        extData.allFinished = allFinish;
        if (!allFinish) {
            extData.group = this.gid;
            extData.star = this.level;
            extData.target = this.targetNum;
            extData.progress = this.progress;
        }
        return extData;
    }

    public boolean isAllFinish() {
        return allFinish;
    }

    public int getGid() {
        return gid;
    }

    public int getLevel() {
        return level;
    }

    public int getTargetNum() {
        return targetNum;
    }

    public int getProgress() {
        return progress;
    }

    public void setAllFinish(boolean allFinish) {
        this.allFinish = allFinish;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public void setLevel(int level) {
        this.level = level;
    }

    public void setTargetNum(int targetNum) {
        this.targetNum = targetNum;
    }

    public void setProgress(int progress) {
        this.progress = progress;
    }

}
