package com.camelgames.doomsdayserver.configs;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

import com.alipay.api.internal.util.StringUtils;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShowRatio;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.camelgames.rpc.RPCExceptions;
import com.google.common.collect.Lists;

public class ItemConf extends MessageBase {
    int gid;
    int effectGid;
    boolean canBatchUse;
    boolean canUseInPack;
    // 是否可以一键使用同种不同等级的本道具
    boolean canOneKeyUse;
    // 是否配置了使用引导
    boolean useTipFlag;
    List<ItemLevelConf> levelConfs = new ArrayList<ItemLevelConf>();

    public static class ItemLevelConf extends MessageBase {
        int gid;
        int level;
        int type;
        int duration;
        int boxType;
        int effectValue1;
        String effectValue2;
        String effectValue3;
        List<ViewShowRatio> showRatioList;
        int mojo;
        boolean canBuy;
        int quality;
        int fragGid;
        int fragLevel;
        int fragCount;
        int sequencing;
        int cityLvl;
        int legendPrice;
        int legendAddPrice;
        String name;
        List<Integer> effects;
        List<Integer> effects2;
        List<Integer> effects3;
        int expireTime; //过期时间，单位是小时

        public void init(Row row) {
            gid = row.getCellByName("gid").getInt();
            name = row.getCellByName("name").getString("");
            type = row.getCellByName("type").getInt();

            level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            duration = row.getCellByName("duration").getInt(0);
            boxType = row.getCellByName("boxType").getInt(0);
            effectValue1 = row.getCellByName("effectValue1").getInt(0);
            effectValue2 = row.getCellByName("effectValue2").getString(null);
            try {
                effects2 = new ArrayList<>();
                if (!StringUtils.isEmpty(effectValue2)) {
                    effects2 = GameUtility.convertStringToList(effectValue2.replaceAll(";", ","), Integer.class);
                }
            } catch (Exception e) {
            }
            effectValue3 = row.getCellByName("effectValue3").getString(null);
            try {
                effects3 = new ArrayList<>();
                if (!StringUtils.isEmpty(effectValue3)) {
                    effects3 = GameUtility.convertStringToList(effectValue3.replaceAll(";", ","), Integer.class);
                }
            } catch (Exception e) {
            }
            String showRatio = row.getString("showRatio", null);
            this.showRatioList = parseShowRatioList(showRatio);
            mojo = row.getCellByName("mojo").getInt(0);
            canBuy = row.getCellByName("canBuy").getInt(0) == 1 ? true : false;
            quality = ConfUtil.getDataLevel(row.getCellByName("quality").getInt());
            
            
            fragGid = row.getCellByName("fragGid").getInt(0);
            fragLevel = ConfUtil.getDataLevel(row.getCellByName("fragLevel").getInt(0));
            fragCount = row.getCellByName("fragCount").getInt(0);
            sequencing = row.getCellByName("sequencing").getInt(0);
            cityLvl = row.getCellByName("cityLevel").getInt(0);
            
            legendPrice = row.getCellByName("legendPrice").getInt(0);
            legendAddPrice = row.getCellByName("legendAddPrice").getInt(0);

            if (GlobalType.isAllianceCitySkin(gid) || GlobalType.isAllianceFlagSkin(gid) || GlobalType.isAllianceCityEffectSkin(gid)) {
                if (effectValue2 != null) {
                    this.effects = GameUtility.splitAsIntegerList(effectValue2.replaceAll(";", ","), ",");
                } else {
                    this.effects = Lists.newArrayList();
                }
                if (effectValue3 != null) {
                    List<Integer> eff3 = GameUtility.convertStringToList(effectValue3.replaceAll(";", ","), Integer.class);
                    this.effects.addAll(eff3);
                }
            }
            
            expireTime = row.getCellByName("expireTime").getInt(0);
        }

        @MessageField(name = "gid")
        public int getGid() {
            return gid;
        }

        @MessageField(name = "lv")
        public int getLevel() {
            return level;
        }

        @MessageField(name = "ty")
        public int getType() {
            return type;
        }
        
        @MessageField(name="box")
        public int getBoxType() {
            return boxType;
        }
        
        @MessageField(name = "dura")
        public int getDuration() {
            return duration;
        }

        @MessageField(name = "ev1")
        public int getEffectValue1() {
            return effectValue1;
        }

        @MessageField(name = "ev2")
        public String getEffectValue2() {
            return effectValue2;
        }
        
        @MessageField(name="ev3")
        public String getEffectValue3() {
            return effectValue3;
        }

        @MessageField(name = "s_ratio", comments = "奖励概率公示")
        public List<ViewShowRatio> getShowRatioList() {
            return showRatioList;
        }

        public List<Integer> getEffects() {
            return effects;
        }

        public List<Integer> getEffects2() {
            return effects2;
        }
        
        public List<Integer> getEffects3() {
            return effects3;
        }

        @MessageField(name = "m")
        public int getMojo() {
            return mojo;
        }

        @MessageField(name = "c")
        public boolean isCanBuy() {
            return canBuy;
        }

        @MessageField(name = "q")
        public int getQuality() {
            return quality;
        }

        public int getFragGid() {
            return fragGid;
        }

        public int getFragLevel() {
            return fragLevel;
        }

        public int getFragCount() {
            return fragCount;
        }

        @MessageField(name = "fg")
        public Integer getFragGidClient() {
            return this.fragGid == 0 ? null : this.fragGid;
        }

        @MessageField(name = "fl")
        public Integer getFragLevelClient() {
            return this.fragGid == 0 ? null : this.fragLevel;
        }

        @MessageField(name = "fc")
        public Integer getFragCountClient() {
            return this.fragGid == 0 ? null : this.fragCount;
        }
        
        
        @MessageField(name = "seq")
        public Integer getSequencing() {
            return this.sequencing;
        }
        
        @MessageField(name = "cl")
        public int getCityLvl() {
            return cityLvl;
        }
        
        public int getLegendPrice() {
            return legendPrice;
        }

        @MessageField(name = "lp")
        public Integer getLegendPriceClient() {
            return legendPrice == 0 ? null : this.legendPrice;
        }

        @MessageField(name = "lap")
        public Integer getLegendAddPriceClient() {
            return legendAddPrice == 0 ? null : this.legendAddPrice;
        }

        public int getLegendAddPrice() {
            return legendAddPrice;
        }

        public String getName() {
            return name;
        }

        public int getExpireTime() {
            return expireTime;
        }

        private static List<ViewShowRatio> parseShowRatioList(String showRatio) {
            if (StringUtils.isEmpty(showRatio)) {
                return null;
            }
            List<ViewShowRatio> parsed = new ArrayList<>();
            List<Integer> rateList = new ArrayList<>();
            for (String r : showRatio.split(";")) {
                if (StringUtils.isEmpty(r)) {
                    continue;
                }
                String[] c = r.split(",");
                ViewShowRatio viewShowRatio = new ViewShowRatio();
                if (c.length == 3) {
                    viewShowRatio.reward = new Reward(Integer.parseInt(c[0]), Integer.parseInt(c[1]), Integer.parseInt(c[2]));
                    rateList.add(1);
                } else if (c.length == 4) {
                    viewShowRatio.reward = new Reward(Integer.parseInt(c[0]), Integer.parseInt(c[1]), Integer.parseInt(c[2]));
                    rateList.add(Integer.parseInt(c[3]));
                } else {
                    LoggerService.debug("showRatio length error. {}", r);
                    break;
                }
                parsed.add(viewShowRatio);
            }
            if (parsed.isEmpty()) {
                return null;
            }
            int sum = rateList.stream().mapToInt(Integer::intValue).sum();
            DecimalFormat df = new DecimalFormat("0.0000", DecimalFormatSymbols.getInstance(Locale.US));
            for (int i = 0; i < parsed.size(); i++) {
                parsed.get(i).ratio = df.format(rateList.get(i) * 1.0d / sum);
            }
            return parsed;
        }

        void patchOfficialQuality(int officialQuality) {
            this.quality = officialQuality;
        }

        void patchOfficialEffectValue2AndShowRatio(String officialEv2, String officialShowRatio) {
            if (officialEv2 != null) {
                this.effectValue2 = officialEv2;
                try {
                    this.effects2 = new ArrayList<>();
                    if (!StringUtils.isEmpty(officialEv2)) {
                        this.effects2 = GameUtility.convertStringToList(officialEv2.replaceAll(";", ","), Integer.class);
                    }
                } catch (Exception e) {
                }
            }
            if (officialShowRatio != null) {
                this.showRatioList = parseShowRatioList(officialShowRatio);
            }
        }

    }

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        effectGid = row.getCellByName("effectGid").getInt();
        canBatchUse = row.getCellByName("canBatchUse").getInt() == 1;
        canUseInPack = row.getCellByName("canUseInPack").getInt() == 1;
        canOneKeyUse = row.getCellByName("canOneKeyUse").getInt() == 1;

        useTipFlag = row.getCellByName("UseTipBLN").getInt() == 1;
    }

    @MessageField(name = "gid")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "e_gid")
    public int getEffectGid() {
        return effectGid;
    }

    @MessageField(name = "can_uip")
    public boolean isCanUseInPack() {
        return canUseInPack;
    }

    @MessageField(name = "can_bu")
    public boolean isCanBatchUse() {
        return canBatchUse;
    }

    @MessageField(name = "oku", comments = "是否为可以一键使用标识")
    public boolean isCanOneKeyUse() {
        return canOneKeyUse;
    }

    @MessageField(name = "utf", comments = "是否弱引导玩家使用")
    public boolean isUseTipFlag() {
        return useTipFlag;
    }

    @MessageField(name = "lvs")
    public List<ItemLevelConf> getLevelConfs() {
        return levelConfs;
    }

    public void setCanUseInPack(boolean canUseInPack) {
        this.canUseInPack = canUseInPack;
    }

    public void addLevelConf(Row row) {
        ItemLevelConf lvConf = new ItemLevelConf();
        lvConf.init(row);
        levelConfs.add(lvConf);
    }

    public ItemLevelConf getLevelConf(int level) {
        for (ItemLevelConf lvlConf : this.levelConfs) {
            if (lvlConf.getLevel() == level)
                return lvlConf;
        }
        throw RPCExceptions.unknow();
    }

}
