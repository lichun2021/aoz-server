package com.camelgames.doomsdayserver.bean.items;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import com.camelgames.doomsdayserver.messagepack.messages.view.ViewEquip;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.storage.OwnerType;
import com.google.common.collect.Lists;

@CacheAnnotation(prefix = "equip_i")
public class EquipInfo extends AbsItem {

    private static final long serialVersionUID = -6884505732644060526L;

    public final transient String EntryTableName = "equip_info";
    private boolean wear;
    private int diamond0;//宝石gid
    private int diamond1;
    private int diamond2;

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }
    
    public ViewEquip toView() {
        ViewEquip equip = new ViewEquip();
        equip.id = this.id;
        equip.gid = this.gid;
        equip.rank = this.level;
        equip.count = this.count;
        equip.diamonds.add(diamond0);
        equip.diamonds.add(diamond1);
        equip.diamonds.add(diamond2);
        return equip;
    }
    
    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        this.wear = rs.getBoolean("wear");
        this.diamond0 = rs.getInt("diamond0");
        this.diamond1 = rs.getInt("diamond1");
        this.diamond2 = rs.getInt("diamond2");
    }
    
    
    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "gid", "level", "count", "wear" , "diamond0", "diamond1", "diamond2"};
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, gid, level, count, this.wear , this.diamond0, this.diamond1, this.diamond2};
    }


    public boolean isWear() {
        return wear;
    }

    public void setWear(boolean wear) {
        this.wear = wear;
    }
    

    public int getDiamond0() {
        return diamond0;
    }

    public void setDiamond0(int diamond0) {
        this.diamond0 = diamond0;
    }

    public int getDiamond1() {
        return diamond1;
    }

    public void setDiamond1(int diamond1) {
        this.diamond1 = diamond1;
    }

    public int getDiamond2() {
        return diamond2;
    }

    public void setDiamond2(int diamond2) {
        this.diamond2 = diamond2;
    }
    
    public List<Integer> getDiamonds() {
        List<Integer> diamonds = Lists.newArrayList(diamond0, diamond1, diamond2);
        return diamonds;
    }
    
    @Override
    public OwnerType getOwnerType() {
        return OwnerType.User;
    }
}
