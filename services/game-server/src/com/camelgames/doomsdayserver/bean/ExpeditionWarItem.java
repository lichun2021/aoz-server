package com.camelgames.doomsdayserver.bean;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.bean.items.AbsItem;
import com.camelgames.doomsdayserver.expeditionwar.view.ViewEWItem;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;

@CacheAnnotation(prefix = "ew_item_")
public class ExpeditionWarItem extends AbsItem {

    private static final long serialVersionUID = 1L;

    public static final String EntryTableName = "expedition_war_item";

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
    
    public ViewEWItem toView() {
        ViewEWItem itemView = new ViewEWItem();
        itemView.id = this.id;
        itemView.gid = this.gid;
        itemView.count = this.count;
        itemView.level = this.level;
        return itemView;
    }
}

