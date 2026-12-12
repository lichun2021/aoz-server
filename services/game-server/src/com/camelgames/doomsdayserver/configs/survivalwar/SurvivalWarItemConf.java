package com.camelgames.doomsdayserver.configs.survivalwar;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.util.List;

public class SurvivalWarItemConf extends MessageBase {

    private int gid;
    private int sort;
    private int type;
    private List<Integer> effect;
    private List<Integer> effect1;
    private int minutes; // 持续时间
    private int quality;
    private List<Integer> price;
    private List<Integer> gold = Lists.newArrayList();
    private boolean canBuy;
    private int useLimit;
    private int addPoints;

    public void init(Row row) {
        this.gid = row.getInt("gid");
        this.sort = row.getInt("sort");
        this.type = row.getInt("type");
        String effStr = row.getString("effect");
        if (StringUtils.isNotBlank(effStr) && !effStr.equals("0")) {
            this.effect = GameUtility.convertStringToList(effStr.replaceAll(";", ","), Integer.class);
        }
        String effStr1 = row.getString("effect1");
        if (StringUtils.isNotBlank(effStr1) && !effStr1.equals("0")) {
            effect1 = GameUtility.convertStringToList(effStr1.replaceAll(";", ","), Integer.class);
        }
        this.minutes = row.getInt("minutes", 0);
        this.quality = ConfUtil.getDataLevel(row.getInt("quality", 3));
        this.price = GameUtility.convertStringToList(row.getString("price"), Integer.class);;
        String goldStr = row.getString("gold");
        if (StringUtils.isNotBlank(goldStr) && !goldStr.equals("-1")) {
            this.gold = GameUtility.convertStringToList(goldStr, Integer.class);
        }
        this.canBuy = row.getInt("canBuy") == 1;
        this.useLimit = row.getInt("useLimit", 1);
        this.addPoints = row.getInt("points");
    }

    @MessageField(name = "g")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "s")
    public int getSort() {
        return sort;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "e")
    public List<Integer> getEffect() {
        return effect;
    }

    @MessageField(name = "e1")
    public List<Integer> getEffect1() {
        return effect1;
    }

    @MessageField(name = "m")
    public int getMinutes() {
        return minutes;
    }

    @MessageField(name = "q")
    public int getQuality() {
        return quality;
    }

    @MessageField(name = "p")
    public List<Integer> getPrice() {
        return price;
    }

    /**
     * 批量购买计算价格
     * 
     * @param buyCount 已经购买的数量
     * @param count 本次购买的数量
     */
    public int getPrice(int buyCount, int count) {
        buyCount = Math.max(0, buyCount - gold.size());
        int coin = 0;
        for (int i = 1; i <= count; i++) {
            int c = buyCount + i;
            int p = price.size() <= c ? price.get(price.size() - 1) : price.get(c - 1);
            coin += p;
        }
        return coin;
    }

    @MessageField(name = "gold")
    public List<Integer> getGold() {
        return gold;
    }

    @MessageField(name = "sold")
    public boolean isCanBuy() {
        return canBuy;
    }

    @MessageField(name = "g_sold")
    public boolean isCanGoldBuy() {
        return gold != null && !gold.isEmpty();
    }

    @MessageField(name = "ul")
    public int getUseLimit() {
        return useLimit;
    }

    @MessageField(name = "add_p")
    public int getAddPoints() {
        return addPoints;
    }
    
    public int getMaxBuffCount() {
    	if(gid == GlobalType.itemSurvivalNodeWeak.id() || gid == GlobalType.itemSurvivalNodeStrengthen.id()) {
    		return effect.get(1);
    	}
    	return 1;
    }
}
