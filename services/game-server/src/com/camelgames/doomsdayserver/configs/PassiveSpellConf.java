package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.List;

import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

public class PassiveSpellConf extends MessageBase {
    int gid;
    List<Integer> effects;
    int effectGid;
    int effectValue;
    Integer effectValue2;
    Integer effectValue3;
    Integer effectValue4;
    Integer costExp;
    Integer exp;
    Integer type;
    Integer coolDown;
    Float attackDoTime;
    Float attackTotalTime;
    int fightPower;

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        effects = new ArrayList<Integer>();
        for (int index = 1; ; index ++) {
            String subfix = index == 1 ? "" : new Integer(index).toString();
            int gid = row.getCellByName("effectGid" + subfix).getInt(0);
            if (gid == 0) {
                break;
            }
            int value = row.getCellByName("effectValue" + subfix).getInt(0);
            effects.add(gid);
            effects.add(value);
        }
        /*
         * effectGid = row.getCellByName("effectGid").getInt(); effectValue =
         * row.getCellByName("effectValue").getFloat() /
         * ConstantConfig.base_percent_value;
         * 
         * Cell c = row.getCellByName("effectValue2"); if (c != Cell.Null) { int
         * temp = c.getInt(0); if (temp > 0) effectValue2 = temp; }
         * 
         * Cell c3 = row.getCellByName("effectValue3"); if (c3 != Cell.Null) {
         * int temp = c3.getInt(0); if (temp > 0) effectValue3 = temp; }
         * 
         * Cell c4 = row.getCellByName("effectValue4"); if (c4 != Cell.Null) {
         * int temp = c4.getInt(0); if (temp > 0) effectValue4 = temp; }
         * 
         * Cell c5 = row.getCellByName("costExp"); if (c5 != Cell.Null) { int
         * temp = c5.getInt(0); if (temp > 0) costExp = temp; }
         * 
         * Cell c6 = row.getCellByName("exp"); if (c6 != Cell.Null) { int temp =
         * c6.getInt(0); if (temp > 0) exp = temp; } Cell c7 =
         * row.getCellByName("type"); if (c7 != Cell.Null) { int temp =
         * c7.getInt(0); if (temp > 0) type = temp; }
         * 
         * Cell c8 = row.getCellByName("coolDown"); if (c8 != Cell.Null) { int
         * temp = c8.getInt(0); if (temp > 0) coolDown = temp; }
         * 
         * Cell c9 = row.getCellByName("attackDoTime"); if (c9 != Cell.Null) {
         * float temp = c9.getFloat(); attackDoTime = temp; }
         * 
         * Cell c10 = row.getCellByName("attackTotalTime"); if (c10 !=
         * Cell.Null) { float temp = c10.getFloat(); attackTotalTime = temp; }
         * 
         * Cell c11 = row.getCellByName("fightPower"); if (c11 != Cell.Null) {
         * fightPower = c11.getInt(); }
         */
    }

    @MessageField(name = "effs")
    public List<Integer> getEffects() {
        return effects;
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    //    @MessageField(name = "e_id")
    public int getEffectGid() {
        return effectGid;
    }

    //    @MessageField(name = "e_va")
    public int getEffectValue() {
        return effectValue;
    }

    //  @MessageField(name = "e_va2")
    public Integer getEffectValue2() {
        return effectValue2;
    }

    //@MessageField(name = "e_va3")
    public Integer getEffectValue3() {
        return effectValue3;
    }

    //    @MessageField(name = "e_va4")
    public Integer getEffectValue4() {
        return effectValue4;
    }

    //    @MessageField(name = "ce")
    public Integer getCostExp() {
        return costExp;
    }

    //    @MessageField(name = "e")
    public Integer getExp() {
        return exp;
    }

    //    @MessageField(name = "t")
    public Integer getType() {
        return type;
    }

    //@MessageField(name = "cd")
    public Integer getCoolDown() {
        return coolDown;
    }

    //    @MessageField(name = "adt")
    public Float getAttackDoTime() {
        return attackDoTime;
    }

    //    @MessageField(name = "att")
    public Float getAttackTotalTime() {
        return attackTotalTime;
    }

    //    @MessageField(name = "fp")
    public Integer getFightPowerInt() {
        return fightPower == 0 ? null : fightPower;
    }

    public int getFightPower() {
        return fightPower;
    }

}
