package com.camelgames.doomsdayserver.configs.dungeonexplorer;

import java.util.Collections;
import java.util.List;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;

/**
 * @ClassName DungeonExplorerShopConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.dungeonexplorer
 * @Description: 地牢探索随机商店配置
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/7/30
 * @Version V1.1.0
 */
public class DungeonExplorerShopConf extends MessageBase {

    int gid;
    int level;
    int count;
    List<DungeonNumWeight> shopNumWeights;
    List<DungeonIdWeight> shopIdWeights;
    List<Integer> discounts;
    long transferGid;

    List<Double> prices = Lists.newArrayList();


    RandomElementFactory<DungeonNumWeight> randomShopNumFactory;
    RandomElementFactory<DungeonIdWeight> randomShopIdFactory;

    public int getGid() {
        return gid;
    }

    public int getLevel() {
        return level;
    }


    public double getPirceByIndex(int index) {
        return prices.get(index);
    }

    public List<Double> getPrices(){
        return prices;
    }

    public List<DungeonNumWeight> getShopNumWeights() {
        return shopNumWeights;
    }

    public List<DungeonIdWeight> getShopIdWeights() {
        return shopIdWeights;
    }

    public List<Integer> getDiscounts() {
        return discounts;
    }

    public RandomElementFactory<DungeonNumWeight> getRandomShopNumFactory() {
        return randomShopNumFactory;
    }

    public RandomElementFactory<DungeonIdWeight> getRandomShopIdFactory() {
        return randomShopIdFactory;
    }

    public long getTransferGid() {
        return transferGid;
    }

    public int getCount() {
        return count;
    }

    public void init(Row row) {
        this.gid = row.getInt("gid");
        this.level = ConfUtil.getDataLevel(row.getInt("level"));
        count = 1;
        this.discounts = GameUtility.convertStringToList(row.getString("discount"), Integer.class);
        this.shopNumWeights = ConfUtil.parseNumWeights(row.getString("NumWeight"));
        this.shopIdWeights = ConfUtil.parseIdWeights(row.getString("IDWeight"));
        this.transferGid = DungeonExplorerItemConf.transferItemIdByLevel(this.gid, this.level);

        this.prices = GameUtility.convertStringToList(row.getString("mojo"), Double.class);

        randomShopNumFactory = new RandomElementFactory<>();
        for (int index = 0; index < shopNumWeights.size(); index++) {
            DungeonNumWeight numWeight = shopNumWeights.get(index);
            if (numWeight.getWeight() > 0) {
                randomShopNumFactory.add(numWeight, numWeight.getWeight());
            }
        }

        randomShopIdFactory = new RandomElementFactory<>();
        for (int index = 0; index < shopIdWeights.size(); index ++) {
            DungeonIdWeight idWeight = shopIdWeights.get(index);
            if (idWeight.getWeight() > 0) {
                randomShopIdFactory.add(idWeight, idWeight.getWeight());
            }
        }

        this.shopIdWeights = Collections.unmodifiableList(shopIdWeights);
        this.shopNumWeights = Collections.unmodifiableList(shopNumWeights);
    }
}
