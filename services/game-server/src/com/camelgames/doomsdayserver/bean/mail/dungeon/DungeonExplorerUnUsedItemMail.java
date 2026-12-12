package com.camelgames.doomsdayserver.bean.mail.dungeon;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.GameEnums.MailType;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.mail.MailBasic;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewMailDungeonUnusedItem;
import com.camelgames.messages.MessageBase;
import com.camelgames.storage.CacheAnnotation;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "dungeon_unused_item")
public class DungeonExplorerUnUsedItemMail extends MailBasic {


    private static final long serialVersionUID = 6437242136433331776L;
    public static transient List<MailType> ValidateTypes = Lists.newArrayList();

    static {
        ValidateTypes.add(MailType.DungeonUnusedItem);
    }

    public static transient String EntryTableName = "mail_dungeon_explorer_unused_item_reward";

    private long activityId;
    private int itemNum;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.itemNum = rs.getInt("item_num");
        this.activityId = rs.getLong("activity_id");

    }

    @Override
    public String[] getEntryColunms() {
        return new String[]{"id", "user_id", "sender", "receiver", "mail_type", "send_time", "title", "content", "reward", "item_num", "activity_id"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[]{this.id, this.userId, this.sender, this.receiver, this.mailType.id(), this.sendTime, this.titleId, this.contentId, GameUtility.convertListToString(this.reward),
                itemNum, activityId};
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public int getItemNum() {
        return itemNum;
    }

    public void setItemNum(int itemNum) {
        this.itemNum = itemNum;
    }

    @Override
    public MessageBase getExtData() {
        ViewMailDungeonUnusedItem view = new ViewMailDungeonUnusedItem();
        view.itemNum = this.itemNum;
        return view;
    }

    public long getActivityId() {
        return activityId;
    }

    public void setActivityId(long activityId) {
        this.activityId = activityId;
    }

}
