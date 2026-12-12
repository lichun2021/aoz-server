package com.camelgames.doomsdayserver.configs.newminigame;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.messages.MessageField;

import java.util.List;

public class UnrivaledMonthlyItemConf extends MessageBase {

    private int id;
    private int price;
    private List<Integer> gold;

    public void init(Row row) {
        this.id = row.getInt("id");
        this.price = row.getInt("price", 0);
        this.gold = GameUtility.convertStringToList(row.getString("gold"), Integer.class);
    }

    @MessageField(name = "id")
    public int getId() {
        return id;
    }

    @MessageField(name = "pr")
    public int getPrice() {
        return price;
    }

    @MessageField(name = "go")
    public List<Integer> getGold() {
        return gold;
    }

    public boolean canBuy() {
        return price > 0;
    }

    public boolean canUseGoldBuy() {
        return !gold.isEmpty() && gold.get(0) > -1;
    }
}
