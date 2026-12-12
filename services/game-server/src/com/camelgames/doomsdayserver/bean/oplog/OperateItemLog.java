package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.tools.Time;

public abstract class OperateItemLog extends OperateLog {

    private static final long serialVersionUID = 1L;

    protected long lv1;
    protected long lv1Add;
    protected long lv1Use;
    protected long lv2;
    protected long lv2Add;
    protected long lv2Use;
    protected long lv3;
    protected long lv3Add;
    protected long lv3Use;
    protected long lv4;
    protected long lv4Add;
    protected long lv4Use;
    protected long lv5;
    protected long lv5Add;
    protected long lv5Use;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        lv1 = rs.getLong("lv1");
        lv1Add = rs.getLong("lv1_add");
        lv1Use = rs.getLong("lv1_use");
        lv2 = rs.getLong("lv2");
        lv2Add = rs.getLong("lv2_add");
        lv2Use = rs.getLong("lv2_use");
        lv3 = rs.getLong("lv3");
        lv3Add = rs.getLong("lv3_add");
        lv3Use = rs.getLong("lv3_use");
        lv4 = rs.getLong("lv4");
        lv4Add = rs.getLong("lv4_add");
        lv4Use = rs.getLong("lv4_use");
        lv5 = rs.getLong("lv5");
        lv5Add = rs.getLong("lv5_add");
        lv5Use = rs.getLong("lv5_use");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "uid", "date_id", "last_time", "city_level", "lv1", "lv1_add", "lv1_use", "lv2", "lv2_add", "lv2_use", "lv3", "lv3_add", "lv3_use", "lv4", "lv4_add",
                "lv4_use", "lv5", "lv5_add", "lv5_use" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, uid, dateId, lastTime, this.cityLevel, lv1, lv1Add, lv1Use, lv2, lv2Add, lv2Use, lv3, lv3Add, lv3Use, lv4, lv4Add, lv4Use, lv5, lv5Add, lv5Use };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "lv1", "lv1_add", "lv1_use", "lv2", "lv2_add", "lv2_use", "lv3", "lv3_add", "lv3_use", "lv4", "lv4_add", "lv4_use", "lv5", "lv5_add", "lv5_use" };
    }

    public long getLv1() {
        return lv1;
    }

    public long getLv1Add() {
        return lv1Add;
    }

    public long getLv1Use() {
        return lv1Use;
    }

    public long getLv2() {
        return lv2;
    }

    public long getLv2Add() {
        return lv2Add;
    }

    public long getLv2Use() {
        return lv2Use;
    }

    public long getLv3() {
        return lv3;
    }

    public long getLv3Add() {
        return lv3Add;
    }

    public long getLv3Use() {
        return lv3Use;
    }

    public long getLv4() {
        return lv4;
    }

    public long getLv4Add() {
        return lv4Add;
    }

    public long getLv4Use() {
        return lv4Use;
    }

    public long getLv5() {
        return lv5;
    }

    public long getLv5Add() {
        return lv5Add;
    }

    public long getLv5Use() {
        return lv5Use;
    }

    public void setLv1(long lv1) {
        this.lv1 = lv1;
    }

    public void setLv1Add(long lv1Add) {
        this.lv1Add = lv1Add;
    }

    public void setLv1Use(long lv1Use) {
        this.lv1Use = lv1Use;
    }

    public void setLv2(long lv2) {
        this.lv2 = lv2;
    }

    public void setLv2Add(long lv2Add) {
        this.lv2Add = lv2Add;
    }

    public void setLv2Use(long lv2Use) {
        this.lv2Use = lv2Use;
    }

    public void setLv3(long lv3) {
        this.lv3 = lv3;
    }

    public void setLv3Add(long lv3Add) {
        this.lv3Add = lv3Add;
    }

    public void setLv3Use(long lv3Use) {
        this.lv3Use = lv3Use;
    }

    public void setLv4(long lv4) {
        this.lv4 = lv4;
    }

    public void setLv4Add(long lv4Add) {
        this.lv4Add = lv4Add;
    }

    public void setLv4Use(long lv4Use) {
        this.lv4Use = lv4Use;
    }

    public void setLv5(long lv5) {
        this.lv5 = lv5;
    }

    public void setLv5Add(long lv5Add) {
        this.lv5Add = lv5Add;
    }

    public void setLv5Use(long lv5Use) {
        this.lv5Use = lv5Use;
    }

    public void init(int level, long count) {
        switch (level) {
        case 0:
            this.lv1 = count;
            break;
        case 1:
            this.lv2 = count;
            break;
        case 2:
            this.lv3 = count;
            break;
        case 3:
            this.lv4 = count;
            break;
        case 4:
            this.lv5 = count;
            break;
        }
    }

    public void change(int level, long current, int cityLevel) {
        switch (level) {
        case 0:
            if (this.lv1 <= current) {
                this.lv1Add = this.lv1Add + current - this.lv1;
            } else {
                this.lv1Use = this.lv1Use + this.lv1 - current;
            }
            this.lv1 = current;
            break;
        case 1:
            if (this.lv2 <= current) {
                this.lv2Add = this.lv2Add + current - this.lv2;
            } else {
                this.lv2Use = this.lv2Use + this.lv2 - current;
            }
            this.lv2 = current;
            break;
        case 2:
            if (this.lv3 <= current) {
                this.lv3Add = this.lv3Add + current - this.lv3;
            } else {
                this.lv3Use = this.lv3Use + this.lv3 - current;
            }
            this.lv3 = current;
            break;
        case 3:
            if (this.lv4 <= current) {
                this.lv4Add = this.lv4Add + current - this.lv4;
            } else {
                this.lv4Use = this.lv4Use + this.lv4 - current;
            }
            this.lv4 = current;
            break;
        case 4:
            if (this.lv5 <= current) {
                this.lv5Add = this.lv5Add + current - this.lv5;
            } else {
                this.lv5Use = this.lv5Use + this.lv5 - current;
            }
            this.lv5 = current;
            break;
        }
        lastTime = Time.nowInt();
        this.cityLevel = cityLevel;
    }

}