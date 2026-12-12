package com.camelgames.doomsdayserver.configs;

import java.util.Collections;
import java.util.List;

import org.apache.commons.lang.StringUtils;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.utils.StringUtil;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

/**
 * @Title: InCityWarActivityEnhanceChipConf
 * @ClassName: com.camelgames.doomsdayserver.configs.InCityWarActivityEnhanceChipConf.java
 * @Description: 陈内战强化芯片配置
 *
 * @Copyright 2020 CamelGame
 * @author: ChenYongcun
 * @date:  20-09-21
 */
public class InCityWarActivityEnhanceChipConf extends MessageBase {
    int gid;
    boolean lock;
    int needCoreChipLevel;
    int needGid;

    String eachNeedPoint;
    String eachEffectValue;

    List<NeedPoint> levConfs;

    public static class NeedPoint extends MessageBase{
        int idx;
        int pointValue;
        List<Double> effectValues;

        @MessageField(name="idx",comments = "等级")
        public int getIdx() {
            return idx;
        }

        @MessageField(name="pv",comments = "强化需要的点数")
        public int getPointValue() {
            return pointValue;
        }

        @MessageField(name="evs",comments = "每级效果数值")
        public List<Double> getEffectValues() {
            return effectValues;
        }
    }

    public InCityWarActivityEnhanceChipConf() {

    }

    public InCityWarActivityEnhanceChipConf(Row row) {
        gid = row.getInt("gid");
        lock = row.getInt("lock", 0) == 1 ? true:false ;
        needCoreChipLevel = row.getInt("needLevel");
        needGid = row.getInt("needGid", 0);
        eachNeedPoint = row.getString("enhancePoint", "");
        eachEffectValue = row.getString("effectValue", "");

        levConfs = Lists.newArrayList();
        if(!StringUtil.isNullOrTrimEmpty(eachNeedPoint)){
            List<Integer> needPoints = GameUtility.convertStringToListByDelimiter(eachNeedPoint,";", Integer.class);
            List<String> ret = Lists.newArrayList();
            if (eachEffectValue != null && !StringUtils.isEmpty(eachEffectValue)) {
                String[] array = eachEffectValue.split(";");
                for (String str : array) {
                    ret.add(GameUtility.convert(String.class, str));
                }
            }

            if(needPoints!=null && ret!=null && ret.size() == needPoints.size()){
                int lv = 0;
                for(Integer needPoint : needPoints){
                    NeedPoint point = new NeedPoint();
                    point.idx = lv;
                    point.pointValue = needPoint;
                    point.effectValues = GameUtility.convertStringToList(ret.get(lv),Double.class);
                    levConfs.add(point);
                    lv ++;
                }
                levConfs = Collections.unmodifiableList(levConfs);
            }else{
                throw new IllegalArgumentException("Illegal params");
            }
        }


    }

    @MessageField(name="gid",comments = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name="l", comments = "是否不可用，true：不可用")
    public boolean isLock() {
        return lock;
    }

    @MessageField(name="nl", comments = "要求核心芯片的等级")
    public int getNeedCoreChipLevel() {
        return needCoreChipLevel;
    }

    @MessageField(name="ng", comments = "前置芯片的gid")
    public int getNeedGid() {
        return needGid;
    }

    @MessageField(name="nps",comments = "升级需要的强化点数的数据")
    public List<NeedPoint> getLevConfs() {
        return levConfs;
    }
}
