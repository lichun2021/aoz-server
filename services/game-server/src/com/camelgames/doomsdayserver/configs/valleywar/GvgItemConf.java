package com.camelgames.doomsdayserver.configs.valleywar;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class GvgItemConf extends MessageBase {
    private int gid;
    private int sort;
    private int quality;
    private int type;
    private boolean useInEmpty;
    private int points;
    private List<Integer> compose = Lists.newArrayList();
    private List<Integer> effect = Lists.newArrayList();
    private int price;
    private List<Integer> shopWeight = Lists.newArrayList();
    private List<Integer> shopDiscount = Lists.newArrayList();
    private int effectType;//是否是生效一次的道具
    private boolean canBuy;

	@MessageField(name = "g")
    public int getGid() {
        return gid;
    }

    @MessageField(name = "s")
    public int getSort() {
        return sort;
    }

    @MessageField(name = "q")
    public int getQuality() {
        return quality;
    }

    @MessageField(name = "t")
    public int getType() {
        return type;
    }

    @MessageField(name = "ue")
    public boolean isUseInEmpty() {
        return useInEmpty;
    }

    @MessageField(name = "p")
    public int getPoints() {
        return points;
    }

    @MessageField(name = "c")
    public List<Integer> getCompose() {
        return Collections.unmodifiableList(compose);
    }

    @MessageField(name = "eff")
    public List<Integer> getEffect() {
        return Collections.unmodifiableList(effect);
    }
    
    @MessageField(name = "price")
    public int getPrice() {
        return price;
    }

    public List<Integer> getShopWeight() {
        return shopWeight;
    }

    public List<Integer> getShopDiscount() {
        return shopDiscount;
    }
    
    @MessageField(name = "e_t")
    public int getEffectType() {
		return effectType;
	}
    
    @MessageField(name = "cb")
    public boolean isCanBuy() {
        return canBuy;
    }

    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        sort = row.getCellByName("sort").getInt();
        quality = ConfUtil.getDataLevel(row.getCellByName("quality").getInt());
        type = row.getCellByName("type").getInt();
        useInEmpty = row.getCellByName("empty").getInt() > 0;
        points = row.getCellByName("points").getInt();
        List<Integer> cpLst = GameUtility.splitAsIntegerList(row.getCellByName("compose").getString(), ",");
        if (cpLst.get(0) != 0) {
            compose.addAll(cpLst);
        }
        price = row.getCellByName("price").getInt();
        
        effect = GameUtility.splitAsIntegerList(row.getCellByName("effect").getString().replace(";", ","), ",");
        shopWeight = GameUtility.splitAsIntegerList(row.getCellByName("shopWeight").getString(), ",");
        shopDiscount = GameUtility.splitAsIntegerList(row.getCellByName("shopDiscount").getString().replace(";", ","), ",");
        effectType = row.getCellByName("effectType").getInt();
        canBuy = row.getCellByName("canBuy").getInt() == 1;
    }
    
}
