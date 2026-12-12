package com.camelgames.doomsdayserver.bean.newminigame;

import com.camelgames.doomsdayserver.bean.items.AbsItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.minigame.ViewUnrivaledMonthlyActivityItem;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "unrivaled_monthly_activity_item")
public class UnrivaledMonthlyActivityItem extends AbsItem {


    public static final String EntryTableName = "unrivaled_monthly_activity_item";
    private static final long serialVersionUID = 38841033255902663L;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }

    public ViewUnrivaledMonthlyActivityItem toView() {
        ViewUnrivaledMonthlyActivityItem itemView = new ViewUnrivaledMonthlyActivityItem();
        itemView.gid = this.gid;
        itemView.count = this.count;
        itemView.level = this.level;
        return itemView;
    }
}
