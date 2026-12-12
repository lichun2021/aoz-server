package com.camelgames.doomsdayserver.bean.mail;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.activity.common.OpenPowerImproveConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailOpenPowerImrpove;
import com.camelgames.doomsdayserver.utils.JsonUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.tools.JsonUtils;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "mail_open_power_improve")
public class OpenPowerImproveMail extends MailBasic {

    private static final long serialVersionUID = 9117122608402297075L;

    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    public static transient String EntryTableName = "mail_open_power_improve";

    static {
        ValidateTypes.add(MailType.OpenPowerImprovePersonalReward);
        ValidateTypes.add(MailType.OpenPowerImproveRankReward);
        ValidateTypes.add(MailType.OpenPowerImproveTop10Mail);
    }

    private long activityId;
    private int taskType;
    private int rank;
    private long score;
    private Map<String, String> ranks;

    public OpenPowerImproveMail() {

    }

    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.activityId = rs.getLong("activity_id");
        this.taskType = rs.getInt("task_type");
        this.rank = rs.getInt("rank");
        this.score = rs.getLong("score");
        this.ranks = JsonUtil.jsonStrToMap(rs.getString("ranks"));
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content",
                "reward", "activity_id", "task_type", "`rank`", "score", "ranks" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, sender, receiver, mailType.id(), sendTime, titleId, contentId,
                GameUtility.convertListToString(this.reward), activityId, taskType, rank, score, JsonUtils.toString(ranks) };
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailOpenPowerImrpove view = new ViewMailOpenPowerImrpove();
        switch (mailType) {
        case OpenPowerImprovePersonalReward:
            view.titleId = OpenPowerImproveConf.PERSONAL_MAIL_TITLE;
            view.contentId = OpenPowerImproveConf.PERSONAL_MAIL_CONTENT;
            break;
        case OpenPowerImproveRankReward:
            view.titleId = OpenPowerImproveConf.RANK_MAIL_TITLE;
            view.contentId = OpenPowerImproveConf.RANK_MAIL_CONTENT;
            break;
        case OpenPowerImproveTop10Mail:
            view.titleId = OpenPowerImproveConf.TOP10_MAIL_TITLE;
            view.contentId = OpenPowerImproveConf.TOP10_MAIL_CONTENT;
            view.leftCol = OpenPowerImproveConf.TOP10_MAIL_LEFT;
            view.rightCol = OpenPowerImproveConf.TOP10_MAIL_RIGHT;
            break;
        default:
            throw RPCExceptions.error(RPCErrorType.ErrorDataError); 
        }
        view.taskType = taskType;
        view.rank = rank;
        view.score = score;
        view.names = ranks == null || ranks.isEmpty() ? null : JsonUtils.fromStringToList(ranks.get("names"));
        view.scores = ranks == null || ranks.isEmpty() ? null : JsonUtils.fromStringToList(ranks.get("scores"));
        return view;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

    public int getRank() {
        return rank;
    }

    public void setRank(int rank) {
        this.rank = rank;
    }

    public long getScore() {
        return score;
    }

    public void setScore(long score) {
        this.score = score;
    }

    public Map<String, String> getRanks() {
        return ranks;
    }

    public void setRanks(Map<String, String> r) {
        ranks = r;
    }
    
    public void setTaskType(int taskType) {
        this.taskType = taskType;
    }

    public int getTaskType() {
        return taskType;
    }
}
