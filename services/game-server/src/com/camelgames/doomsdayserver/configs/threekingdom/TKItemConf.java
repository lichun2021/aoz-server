package com.camelgames.doomsdayserver.configs.threekingdom;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;
import com.google.common.collect.Lists;

public class TKItemConf extends MessageBase {
    private int gid;
    private int sort;
    private int quality;
    private int type;
    private boolean useInEmpty;
    private int points;
    private List<Integer> effect = Lists.newArrayList();
    private List<Integer> effect1 = Lists.newArrayList();
    private int price;
    private int effectType;//是否是生效一次的道具
    private boolean canBuy;
    private int win;//进攻胜利生效
    private int winEffect;//进攻胜利效果
    private int revive;//复活道具
    private int useLimit;//使用次数限制 -1代表没限制
	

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

    @MessageField(name = "eff")
    public List<Integer> getEffect() {
        return Collections.unmodifiableList(effect);
    }
    
    @MessageField(name = "eff1")
    public List<Integer> getEffect1() {
        return Collections.unmodifiableList(effect1);
    }
    
    @MessageField(name = "price")
    public int getPrice() {
        return price;
    }

    @MessageField(name = "e_t")
    public int getEffectType() {
		return effectType;
	}
    
    @MessageField(name = "cb")
    public boolean isCanBuy() {
        return canBuy;
    }
    
    @MessageField(name = "win")
    public int getWin() {
		return win;
	}
    
    @MessageField(name = "win_eff")
	public int getWinEffect() {
		return winEffect;
	}

    @MessageField(name = "revive")
	public int getRevive() {
		return revive;
	}
    
    @MessageField(name = "use_limit")
    public int getUseLimit() {
		return useLimit;
	}


    public void init(Row row) {
        gid = row.getCellByName("gid").getInt();
        sort = row.getCellByName("sort").getInt();
        quality = ConfUtil.getDataLevel(row.getCellByName("quality").getInt());
        type = row.getCellByName("type").getInt();
        useInEmpty = row.getCellByName("empty").getInt() > 0;
        points = row.getCellByName("points").getInt();
        price = row.getCellByName("price").getInt();
        
        effect = GameUtility.splitAsIntegerList(row.getCellByName("effect").getString().replace(";", ","), ",");
        effect1 = GameUtility.splitAsIntegerList(row.getCellByName("effect1").getString().replace(";", ","), ",");
        effectType = row.getCellByName("effectType").getInt();
        canBuy = row.getCellByName("canBuy").getInt() == 1;
        win = row.getCellByName("win").getInt();
        winEffect = row.getCellByName("winEffect").getInt(0);
        revive = row.getCellByName("revive").getInt();
        useLimit = row.getCellByName("useLimit").getInt();
    }
    
}
