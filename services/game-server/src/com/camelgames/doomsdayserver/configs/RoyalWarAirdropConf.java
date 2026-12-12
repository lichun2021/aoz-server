package com.camelgames.doomsdayserver.configs;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import org.apache.commons.lang.StringUtils;

import java.util.List;

public class RoyalWarAirdropConf extends MessageBase {

    private int gid;
	private int lv;
    private List<Integer> effect;
    private int units; // 单位数
    private int stage;//阶段数
    private int price;
    private int index;
    private List<Integer> discount;

    public void init(Row row) {
        gid = row.getInt("gid");
        lv = row.getInt("lv");
        units = row.getInt("units");
        String effStr = row.getString("effect");
        if (StringUtils.isNotBlank(effStr)) {
            effect = GameUtility.convertStringToList(effStr.replaceAll(";", ","), Integer.class);
        }
        stage = row.getInt("stage");
        price = row.getInt("price", 5);
        index = row.getInt("index");
        String discountStr = row.getString("discount");
        if (StringUtils.isNotBlank(discountStr)) {
        	discount = GameUtility.convertStringToList(discountStr.replaceAll(";", ","), Integer.class);
        }
    }
    
    @MessageField(name = "gid")
    public int getGid() {
		return gid;
	}

    @MessageField(name = "lv")
	public int getLv() {
		return lv;
	}

    @MessageField(name = "effect")
	public List<Integer> getEffect() {
		return effect;
	}

    @MessageField(name = "units")
	public int getUnits() {
		return units;
	}

    @MessageField(name = "stage")
	public int getStage() {
		return stage;
	}

    @MessageField(name = "price")
	public int getPrice() {
		return price;
	}

	public List<Integer> getDiscount() {
		return discount;
	}

    public int getIndex() {
        return index;
    }
}
