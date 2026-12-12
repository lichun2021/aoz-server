package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.tools.Time;

/*
67240001 1   50462774    和平守护(2小时)
67240001    2   50462774    和平守护(8小时)
67240001    3   50462774    和平守护(1天)
67240001    4   50462774    和平守护(3天)
67240004    1   50462775    战争迷雾(8小时)
67240004    2   50462775    战争迷雾(1天)
67240004    3   50462775    战争迷雾(3天)
 */
@CacheAnnotation(prefix = "OperateBubbleBuffLog_")
public class OperateBubbleBuffLog extends OperateLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_bubble_buff_log";

    private long shield1;
    private long shield1Add;
    private long shield1Use;
    private long shield2;
    private long shield2Add;
    private long shield2Use;
    private long shield3;
    private long shield3Add;
    private long shield3Use;
    private long shield4;
    private long shield4Add;
    private long shield4Use;
    private long fog1;
    private long fog1Add;
    private long fog1Use;
    private long fog2;
    private long fog2Add;
    private long fog2Use;
    private long fog3;
    private long fog3Add;
    private long fog3Use;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        shield1 = rs.getLong("shield1");
        shield1Add = rs.getLong("shield1_add");
        shield1Use = rs.getLong("shield1_use");
        shield2 = rs.getLong("shield2");
        shield2Add = rs.getLong("shield2_add");
        shield2Use = rs.getLong("shield2_use");
        shield3 = rs.getLong("shield3");
        shield3Add = rs.getLong("shield3_add");
        shield3Use = rs.getLong("shield3_use");
        shield4 = rs.getLong("shield4");
        shield4Add = rs.getLong("shield4_add");
        shield4Use = rs.getLong("shield4_use");
        fog1 = rs.getLong("fog1");
        fog1Add = rs.getLong("fog1_add");
        fog1Use = rs.getLong("fog1_use");
        fog2 = rs.getLong("fog2");
        fog2Add = rs.getLong("fog2_add");
        fog2Use = rs.getLong("fog2_use");
        fog3 = rs.getLong("fog3");
        fog3Add = rs.getLong("fog3_add");
        fog3Use = rs.getLong("fog3_use");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "uid", "date_id", "last_time", "city_level", "shield1", "shield1_add", "shield1_use", "shield2", "shield2_add", "shield2_use", "shield3", "shield3_add",
                "shield3_use", "shield4", "shield4_add", "shield4_use", "fog1", "fog1_add", "fog1_use", "fog2", "fog2_add", "fog2_use", "fog3", "fog3_add", "fog3_use" };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, uid, dateId, lastTime, this.cityLevel, shield1, shield1Add, shield1Use, shield2, shield2Add, shield2Use, shield3, shield3Add, shield3Use, shield4, shield4Add,
                shield4Use, fog1, fog1Add, fog1Use, fog2, fog2Add, fog2Use, fog3, fog3Add, fog3Use };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "shield1", "shield1_add", "shield1_use", "shield2", "shield2_add", "shield2_use", "shield3", "shield3_add", "shield3_use", "shield4", "shield4_add", "shield4_use",
                "fog1", "fog1_add", "fog1_use", "fog2", "fog2_add", "fog2_use", "fog3", "fog3_add", "fog3_use" };
    }

    public void init(int gid, int level, long count) {
        if (gid == GlobalType.itemProtect.id()) {
            switch (level) {
            case 0:
                this.shield1 = count;
                break;
            case 1:
                this.shield2 = count;
                break;
            case 2:
                this.shield3 = count;
                break;
            case 3:
                this.shield4 = count;
                break;
            }
        } else if (gid == GlobalType.itemFog.id()) {
            switch (level) {
            case 0:
                this.fog1 = count;
                break;
            case 1:
                this.fog2 = count;
                break;
            case 2:
                this.fog3 = count;
                break;
            }
        }
    }

    public void change(int gid, int level, long current, int cityLevel) {
        if (gid == GlobalType.itemProtect.id()) {
            switch (level) {
            case 0:
                if (this.shield1 <= current) {
                    this.shield1Add = this.shield1Add + current - this.shield1;
                } else {
                    this.shield1Use = this.shield1Use + this.shield1 - current;
                }
                this.shield1 = current;
                break;
            case 1:
                if (this.shield2 <= current) {
                    this.shield2Add = this.shield2Add + current - this.shield2;
                } else {
                    this.shield2Use = this.shield2Use + this.shield2 - current;
                }
                this.shield2 = current;
                break;
            case 2:
                if (this.shield3 <= current) {
                    this.shield3Add = this.shield3Add + current - this.shield3;
                } else {
                    this.shield3Use = this.shield3Use + this.shield3 - current;
                }
                this.shield3 = current;
                break;

            case 3:
                if (this.shield4 <= current) {
                    this.shield4Add = this.shield4Add + current - this.shield4;
                } else {
                    this.shield4Use = this.shield4Use + this.shield4 - current;
                }
                this.shield4 = current;
                break;
            }
        } else if (gid == GlobalType.itemFog.id()) {
            switch (level) {
            case 0:
                if (this.fog1 <= current) {
                    this.fog1Add = this.fog1Add + current - this.fog1;
                } else {
                    this.fog1Use = this.fog1Use + this.fog1 - current;
                }
                this.fog1 = current;
                break;
            case 1:
                if (this.fog2 <= current) {
                    this.fog2Add = this.fog2Add + current - this.fog2;
                } else {
                    this.fog2Use = this.fog2Use + this.fog2 - current;
                }
                this.fog2 = current;
                break;
            case 2:
                if (this.fog3 <= current) {
                    this.fog3Add = this.fog3Add + current - this.fog3;
                } else {
                    this.fog3Use = this.fog3Use + this.fog3 - current;
                }
                this.fog3 = current;
                break;
            }
        }
        lastTime = Time.nowInt();
        this.cityLevel = cityLevel;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getShield1() {
        return shield1;
    }

    public void setShield1(long shield1) {
        this.shield1 = shield1;
    }

    public long getShield1Add() {
        return shield1Add;
    }

    public void setShield1Add(long shield1Add) {
        this.shield1Add = shield1Add;
    }

    public long getShield1Use() {
        return shield1Use;
    }

    public void setShield1Use(long shield1Use) {
        this.shield1Use = shield1Use;
    }

    public long getShield2() {
        return shield2;
    }

    public void setShield2(long shield2) {
        this.shield2 = shield2;
    }

    public long getShield2Add() {
        return shield2Add;
    }

    public void setShield2Add(long shield2Add) {
        this.shield2Add = shield2Add;
    }

    public long getShield2Use() {
        return shield2Use;
    }

    public void setShield2Use(long shield2Use) {
        this.shield2Use = shield2Use;
    }

    public long getShield3() {
        return shield3;
    }

    public void setShield3(long shield3) {
        this.shield3 = shield3;
    }

    public long getShield3Add() {
        return shield3Add;
    }

    public void setShield3Add(long shield3Add) {
        this.shield3Add = shield3Add;
    }

    public long getShield3Use() {
        return shield3Use;
    }

    public void setShield3Use(long shield3Use) {
        this.shield3Use = shield3Use;
    }

    public long getShield4() {
        return shield4;
    }

    public void setShield4(long shield4) {
        this.shield4 = shield4;
    }

    public long getShield4Add() {
        return shield4Add;
    }

    public void setShield4Add(long shield4Add) {
        this.shield4Add = shield4Add;
    }

    public long getShield4Use() {
        return shield4Use;
    }

    public void setShield4Use(long shield4Use) {
        this.shield4Use = shield4Use;
    }

    public long getFog1() {
        return fog1;
    }

    public void setFog1(long fog1) {
        this.fog1 = fog1;
    }

    public long getFog1Add() {
        return fog1Add;
    }

    public void setFog1Add(long fog1Add) {
        this.fog1Add = fog1Add;
    }

    public long getFog1Use() {
        return fog1Use;
    }

    public void setFog1Use(long fog1Use) {
        this.fog1Use = fog1Use;
    }

    public long getFog2() {
        return fog2;
    }

    public void setFog2(long fog2) {
        this.fog2 = fog2;
    }

    public long getFog2Add() {
        return fog2Add;
    }

    public void setFog2Add(long fog2Add) {
        this.fog2Add = fog2Add;
    }

    public long getFog2Use() {
        return fog2Use;
    }

    public void setFog2Use(long fog2Use) {
        this.fog2Use = fog2Use;
    }

    public long getFog3() {
        return fog3;
    }

    public void setFog3(long fog3) {
        this.fog3 = fog3;
    }

    public long getFog3Add() {
        return fog3Add;
    }

    public void setFog3Add(long fog3Add) {
        this.fog3Add = fog3Add;
    }

    public long getFog3Use() {
        return fog3Use;
    }

    public void setFog3Use(long fog3Use) {
        this.fog3Use = fog3Use;
    }

}