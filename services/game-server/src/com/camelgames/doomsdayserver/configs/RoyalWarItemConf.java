package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import org.apache.commons.lang.StringUtils;

import java.util.List;

public class RoyalWarItemConf extends MessageBase {

    private int gid;
    private int sort;
    private int type;
    private List<Integer> effect;
    private List<Integer> effect1;
    private int minutes; // 持续时间
    private int quality;
    private int price;
    private List<Integer> gold;
    private boolean canBuy;
    private int useLimit;

    public void init(Row row) {
        gid = row.getInt("gid");
        sort = row.getInt("sort");
        type = row.getInt("type");
        String effStr = row.getString("effect");
        if (StringUtils.isNotBlank(effStr) && !effStr.equals("0")) {
            effect = GameUtility.convertStringToList(effStr.replaceAll(";", ","), Integer.class);
        }
        String effStr1 = row.getString("effect1");
        if (StringUtils.isNotBlank(effStr1) && !effStr1.equals("0")) {
            effect1 = GameUtility.convertStringToList(effStr1.replaceAll(";", ","), Integer.class);
        }
        minutes = row.getInt("minutes", 0);
        quality = ConfUtil.getDataLevel(row.getInt("quality", 3));
        price = row.getInt("price", 5);
        String goldStr = row.getString("gold");
        if (StringUtils.isNotBlank(goldStr) && !goldStr.equals("-1")) {
            gold = GameUtility.convertStringToList(goldStr, Integer.class);
        }
        canBuy = row.getInt("canBuy") == 1;
        useLimit = row.getInt("useLimit", 1);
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
    public int getPrice() {
        return price;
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
        return gold != null && gold.size() > 0;
    }

    @MessageField(name = "ul")
    public int getUseLimit() {
        return useLimit;
    }
}
