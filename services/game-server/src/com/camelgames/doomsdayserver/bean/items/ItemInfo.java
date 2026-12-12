package com.camelgames.doomsdayserver.bean.items;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewItemExtra;
import com.camelgames.doomsdayserver.service.items.ItemService;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.camelgames.tools.Time;

@CacheAnnotation(prefix = "item_i")
public class ItemInfo extends AbsItem {

    private static final long serialVersionUID = -6884505732644060526L;

    private final transient String EntryTableName = "item_info";

    public static final int DefaultLevel = 0;

    protected int expireTime;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        this.id = rs.getLong("id");
        this.userId = rs.getLong("user_id");
        this.gid = rs.getInt("gid");
        this.level = rs.getInt("level");
        this.count = rs.getInt("count");
        this.expireTime = rs.getInt("expire_time");
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "level", "count", "expire_time" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, gid, level, count, expireTime };
    }

    public ViewItem toView() {
        ViewItem itemView = new ViewItem();
        itemView.id = this.id;
        itemView.gid = this.gid;
        itemView.count = this.count;
        itemView.level = this.level;
        ViewItemExtra extra = ItemService.instance.getViewItemType(this.gid);
        itemView.type = extra.getType().id();
        if (extra.getActivityId() > 0) {
            itemView.activityId = extra.getActivityId();
        }
        if (extra.getEndTime() > 0) {
            itemView.endTime = extra.getEndTime();
        }
        if (expireTime > 0) {
            itemView.endTime = expireTime;
        }

        return itemView;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public int getExpireTime() {
        return expireTime;
    }

    public void setExpireTime(int expireTime) {
        this.expireTime = expireTime;
    }

    public boolean isExpireTime() {
        return this.expireTime > 0 && this.expireTime <= Time.nowInt();
    }
}
