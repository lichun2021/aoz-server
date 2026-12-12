package com.camelgames.doomsdayserver.bean.royalwar;

import com.camelgames.doomsdayserver.bean.items.AbsItem;
import com.camelgames.doomsdayserver.royalwar.view.ViewRoyalWarItem;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

import java.sql.ResultSet;
import java.sql.SQLException;

@CacheAnnotation(prefix = "rw_item_")
public class RoyalWarItem extends AbsItem {
    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "royal_war_item";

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

    public ViewRoyalWarItem toView() {
        ViewRoyalWarItem itemView = new ViewRoyalWarItem();
        itemView.id = this.id;
        itemView.gid = this.gid;
        itemView.count = this.count;
        itemView.level = this.level;

        return itemView;
    }
}
