package com.camelgames.doomsdayserver.bean.oplog;

import java.sql.ResultSet;
import java.sql.SQLException;

import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.storage.CacheAnnotation;
import com.camelgames.tools.Time;

/*
67240008    1   50397254    攻击加成(1小时)
67240008    2   50397254    攻击加成(8小时)
67240008    3   50397254    攻击加成(1天)
67240164    1   50397254    高级攻击加成(1小时)
67240013    1   50397255    血量加成(1小时)
67240013    2   50397255    血量加成(8小时)
67240013    3   50397255    血量加成(1天)
67240165    1   50397255    高级血量加成(1小时)
67240128    1   50397286    队伍扩编
67240128    2   50397286    队伍扩编
67240172    1   50397286    高级队伍扩编
 */
@CacheAnnotation(prefix = "OperateWarBuffLog_")
public class OperateWarBuffLog extends OperateLog {

    private static final long serialVersionUID = 1L;

    public static final transient String EntryTableName = "operate_war_buff_log";

    private long atk1;
    private long atk1Add;
    private long atk1Use;
    private long atk2;
    private long atk2Add;
    private long atk2Use;
    private long atk3;
    private long atk3Add;
    private long atk3Use;
    private long atkPlus;
    private long atkPlusAdd;
    private long atkPlusUse;
    private long hp1;
    private long hp1Add;
    private long hp1Use;
    private long hp2;
    private long hp2Add;
    private long hp2Use;
    private long hp3;
    private long hp3Add;
    private long hp3Use;
    private long hpPlus;
    private long hpPlusAdd;
    private long hpPlusUse;
    private long expand1;
    private long expand1Add;
    private long expand1Use;
    private long expand2;
    private long expand2Add;
    private long expand2Use;
    private long expandPlus;
    private long expandPlusAdd;
    private long expandPlusUse;

    @Override
    public void processRow(ResultSet rs) throws SQLException {
        super.processRow(rs);
        atk1 = rs.getLong("atk1");
        atk1Add = rs.getLong("atk1_add");
        atk1Use = rs.getLong("atk1_use");
        atk2 = rs.getLong("atk2");
        atk2Add = rs.getLong("atk2_add");
        atk2Use = rs.getLong("atk2_use");
        atk3 = rs.getLong("atk3");
        atk3Add = rs.getLong("atk3_add");
        atk3Use = rs.getLong("atk3_use");
        atkPlus = rs.getLong("atk_plus");
        atkPlusAdd = rs.getLong("atk_plus_add");
        atkPlusUse = rs.getLong("atk_plus_use");
        hp1 = rs.getLong("hp1");
        hp1Add = rs.getLong("hp1_add");
        hp1Use = rs.getLong("hp1_use");
        hp2 = rs.getLong("hp2");
        hp2Add = rs.getLong("hp2_add");
        hp2Use = rs.getLong("hp2_use");
        hp3 = rs.getLong("hp3");
        hp3Add = rs.getLong("hp3_add");
        hp3Use = rs.getLong("hp3_use");
        hpPlus = rs.getLong("hp_plus");
        hpPlusAdd = rs.getLong("hp_plus_add");
        hpPlusUse = rs.getLong("hp_plus_use");
        expand1 = rs.getLong("expand1");
        expand1Add = rs.getLong("expand1_add");
        expand1Use = rs.getLong("expand1_use");
        expand2 = rs.getLong("expand2");
        expand2Add = rs.getLong("expand2_add");
        expand2Use = rs.getLong("expand2_use");
        expandPlus = rs.getLong("expand_plus");
        expandPlusAdd = rs.getLong("expand_plus_add");
        expandPlusUse = rs.getLong("expand_plus_use");
    }

    @Override
    public String[] getEntryColunms() {
        return new String[] { "id", "user_id", "uid", "date_id", "last_time", "city_level", "atk1", "atk1_add", "atk1_use", "atk2", "atk2_add", "atk2_use", "atk3", "atk3_add", "atk3_use", "atk_plus",
                "atk_plus_add", "atk_plus_use", "hp1", "hp1_add", "hp1_use", "hp2", "hp2_add", "hp2_use", "hp3", "hp3_add", "hp3_use", "hp_plus", "hp_plus_add", "hp_plus_use", "expand1",
                "expand1_add", "expand1_use", "expand2", "expand2_add", "expand2_use", "expand_plus", "expand_plus_add", "expand_plus_use"

        };
    }

    @Override
    public Object[] getEntryColunmValues() {
        return new Object[] { id, userId, uid, dateId, lastTime, this.cityLevel, atk1, atk1Add, atk1Use, atk2, atk2Add, atk2Use, atk3, atk3Add, atk3Use, atkPlus, atkPlusAdd, atkPlusUse, hp1, hp1Add,
                hp1Use, hp2, hp2Add, hp2Use, hp3, hp3Add, hp3Use, hpPlus, hpPlusAdd, hpPlusUse, expand1, expand1Add, expand1Use, expand2, expand2Add, expand2Use, expandPlus, expandPlusAdd,
                expandPlusUse, };
    }

    @Override
    public String[] getIncrementColunmNames() {
        return new String[] { "atk1", "atk1_add", "atk1_use", "atk2", "atk2_add", "atk2_use", "atk3", "atk3_add", "atk3_use", "atk_plus", "atk_plus_add", "atk_plus_use", "hp1", "hp1_add", "hp1_use",
                "hp2", "hp2_add", "hp2_use", "hp3", "hp3_add", "hp3_use", "hp_plus", "hp_plus_add", "hp_plus_use", "expand1", "expand1_add", "expand1_use", "expand2", "expand2_add", "expand2_use",
                "expand_plus", "expand_plus_add", "expand_plus_use" };
    }

    public void init(int gid, int level, long count) {
        if (gid == GlobalType.itemAttackPlus.id()) {
            switch (level) {
            case 0:
                this.atk1 = count;
                break;
            case 1:
                this.atk2 = count;
                break;
            case 2:
                this.atk3 = count;
                break;
            }
        } else if (gid == GlobalType.itemAttackPlus2.id()) {
            this.atkPlus = count;
        } else if (gid == GlobalType.itemHpPlus.id()) {
            switch (level) {
            case 0:
                this.hp1 = count;
                break;
            case 1:
                this.hp2 = count;
                break;
            case 2:
                this.hp3 = count;
                break;
            }
        } else if (gid == GlobalType.itemHpPlus2.id()) {
            this.hpPlus = count;
        } else if (gid == GlobalType.itemExpansionTeam.id()) {
            switch (level) {
            case 0:
                this.expand1 = count;
                break;
            case 1:
                this.expand2 = count;
                break;
            }
        } else if (gid == GlobalType.itemExpansionTeam2.id()) {
            this.expandPlus = count;
        }
    }

    public void change(int gid, int level, long current, int cityLevel) {
        if (gid == GlobalType.itemAttackPlus.id()) {
            switch (level) {
            case 0:
                if (this.atk1 <= current) {
                    this.atk1Add = this.atk1Add + current - this.atk1;
                } else {
                    this.atk1Use = this.atk1Use + this.atk1 - current;
                }
                this.atk1 = current;
                break;
            case 1:
                if (this.atk2 <= current) {
                    this.atk2Add = this.atk2Add + current - this.atk2;
                } else {
                    this.atk2Use = this.atk2Use + this.atk2 - current;
                }
                this.atk2 = current;
                break;
            case 2:
                if (this.atk3 <= current) {
                    this.atk3Add = this.atk3Add + current - this.atk3;
                } else {
                    this.atk3Use = this.atk3Use + this.atk3 - current;
                }
                this.atk3 = current;
                break;
            }
        } else if (gid == GlobalType.itemAttackPlus2.id()) {
            if (this.atkPlus <= current) {
                this.atkPlusAdd = this.atkPlusAdd + current - this.atkPlus;
            } else {
                this.atkPlusUse = this.atkPlusUse + this.atkPlus - current;
            }
            this.atkPlus = current;
        } else if (gid == GlobalType.itemHpPlus.id()) {
            switch (level) {
            case 0:
                if (this.hp1 <= current) {
                    this.hp1Add = this.hp1Add + current - this.hp1;
                } else {
                    this.hp1Use = this.hp1Use + this.hp1 - current;
                }
                this.hp1 = current;
                break;
            case 1:
                if (this.hp2 <= current) {
                    this.hp2Add = this.hp2Add + current - this.hp2;
                } else {
                    this.hp2Use = this.hp2Use + this.hp2 - current;
                }
                this.hp2 = current;
                break;
            case 2:
                if (this.hp3 <= current) {
                    this.hp3Add = this.hp3Add + current - this.hp3;
                } else {
                    this.hp3Use = this.hp3Use + this.hp3 - current;
                }
                this.hp3 = current;
                break;
            }
        } else if (gid == GlobalType.itemHpPlus2.id()) {
            if (this.hpPlus <= current) {
                this.hpPlusAdd = this.hpPlusAdd + current - this.hpPlus;
            } else {
                this.hpPlusUse = this.hpPlusUse + this.hpPlus - current;
            }
            this.hpPlus = current;
        } else if (gid == GlobalType.itemExpansionTeam.id()) {
            switch (level) {
            case 0:
                if (this.expand1 <= current) {
                    this.expand1Add = this.expand1Add + current - this.expand1;
                } else {
                    this.expand1Use = this.expand1Use + this.expand1 - current;
                }
                this.expand1 = current;
                break;
            case 1:
                if (this.expand2 <= current) {
                    this.expand2Add = this.expand2Add + current - this.expand2;
                } else {
                    this.expand2Use = this.expand2Use + this.expand2 - current;
                }
                this.expand2 = current;
                break;
            }
        } else if (gid == GlobalType.itemExpansionTeam2.id()) {
            if (this.expandPlus <= current) {
                this.expandPlusAdd = this.expandPlusAdd + current - this.expandPlus;
            } else {
                this.expandPlusUse = this.expandPlusUse + this.expandPlus - current;
            }
            this.expandPlus = current;
        }
        lastTime = Time.nowInt();
        this.cityLevel = cityLevel;
    }

    @Override
    public String getEntryTableName() {
        return EntryTableName;
    }

    public long getAtk1() {
        return atk1;
    }

    public void setAtk1(long atk1) {
        this.atk1 = atk1;
    }

    public long getAtk1Add() {
        return atk1Add;
    }

    public void setAtk1Add(long atk1Add) {
        this.atk1Add = atk1Add;
    }

    public long getAtk1Use() {
        return atk1Use;
    }

    public void setAtk1Use(long atk1Use) {
        this.atk1Use = atk1Use;
    }

    public long getAtk2() {
        return atk2;
    }

    public void setAtk2(long atk2) {
        this.atk2 = atk2;
    }

    public long getAtk2Add() {
        return atk2Add;
    }

    public void setAtk2Add(long atk2Add) {
        this.atk2Add = atk2Add;
    }

    public long getAtk2Use() {
        return atk2Use;
    }

    public void setAtk2Use(long atk2Use) {
        this.atk2Use = atk2Use;
    }

    public long getAtk3() {
        return atk3;
    }

    public void setAtk3(long atk3) {
        this.atk3 = atk3;
    }

    public long getAtk3Add() {
        return atk3Add;
    }

    public void setAtk3Add(long atk3Add) {
        this.atk3Add = atk3Add;
    }

    public long getAtk3Use() {
        return atk3Use;
    }

    public void setAtk3Use(long atk3Use) {
        this.atk3Use = atk3Use;
    }

    public long getAtkPlus() {
        return atkPlus;
    }

    public void setAtkPlus(long atkPlus) {
        this.atkPlus = atkPlus;
    }

    public long getAtkPlusAdd() {
        return atkPlusAdd;
    }

    public void setAtkPlusAdd(long atkPlusAdd) {
        this.atkPlusAdd = atkPlusAdd;
    }

    public long getAtkPlusUse() {
        return atkPlusUse;
    }

    public void setAtkPlusUse(long atkPlusUse) {
        this.atkPlusUse = atkPlusUse;
    }

    public long getHp1() {
        return hp1;
    }

    public void setHp1(long hp1) {
        this.hp1 = hp1;
    }

    public long getHp1Add() {
        return hp1Add;
    }

    public void setHp1Add(long hp1Add) {
        this.hp1Add = hp1Add;
    }

    public long getHp1Use() {
        return hp1Use;
    }

    public void setHp1Use(long hp1Use) {
        this.hp1Use = hp1Use;
    }

    public long getHp2() {
        return hp2;
    }

    public void setHp2(long hp2) {
        this.hp2 = hp2;
    }

    public long getHp2Add() {
        return hp2Add;
    }

    public void setHp2Add(long hp2Add) {
        this.hp2Add = hp2Add;
    }

    public long getHp2Use() {
        return hp2Use;
    }

    public void setHp2Use(long hp2Use) {
        this.hp2Use = hp2Use;
    }

    public long getHp3() {
        return hp3;
    }

    public void setHp3(long hp3) {
        this.hp3 = hp3;
    }

    public long getHp3Add() {
        return hp3Add;
    }

    public void setHp3Add(long hp3Add) {
        this.hp3Add = hp3Add;
    }

    public long getHp3Use() {
        return hp3Use;
    }

    public void setHp3Use(long hp3Use) {
        this.hp3Use = hp3Use;
    }

    public long getHpPlus() {
        return hpPlus;
    }

    public void setHpPlus(long hpPlus) {
        this.hpPlus = hpPlus;
    }

    public long getHpPlusAdd() {
        return hpPlusAdd;
    }

    public void setHpPlusAdd(long hpPlusAdd) {
        this.hpPlusAdd = hpPlusAdd;
    }

    public long getHpPlusUse() {
        return hpPlusUse;
    }

    public void setHpPlusUse(long hpPlusUse) {
        this.hpPlusUse = hpPlusUse;
    }

    public long getExpand1() {
        return expand1;
    }

    public void setExpand1(long expand1) {
        this.expand1 = expand1;
    }

    public long getExpand1Add() {
        return expand1Add;
    }

    public void setExpand1Add(long expand1Add) {
        this.expand1Add = expand1Add;
    }

    public long getExpand1Use() {
        return expand1Use;
    }

    public void setExpand1Use(long expand1Use) {
        this.expand1Use = expand1Use;
    }

    public long getExpand2() {
        return expand2;
    }

    public void setExpand2(long expand2) {
        this.expand2 = expand2;
    }

    public long getExpand2Add() {
        return expand2Add;
    }

    public void setExpand2Add(long expand2Add) {
        this.expand2Add = expand2Add;
    }

    public long getExpand2Use() {
        return expand2Use;
    }

    public void setExpand2Use(long expand2Use) {
        this.expand2Use = expand2Use;
    }

    public long getExpandPlus() {
        return expandPlus;
    }

    public void setExpandPlus(long expandPlus) {
        this.expandPlus = expandPlus;
    }

    public long getExpandPlusAdd() {
        return expandPlusAdd;
    }

    public void setExpandPlusAdd(long expandPlusAdd) {
        this.expandPlusAdd = expandPlusAdd;
    }

    public long getExpandPlusUse() {
        return expandPlusUse;
    }

    public void setExpandPlusUse(long expandPlusUse) {
        this.expandPlusUse = expandPlusUse;
    }

}