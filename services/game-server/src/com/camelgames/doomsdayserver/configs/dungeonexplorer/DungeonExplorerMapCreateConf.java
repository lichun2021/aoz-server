package com.camelgames.doomsdayserver.configs.dungeonexplorer;

import java.util.Collections;
import java.util.List;
import java.util.Random;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.messages.MessageBase;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.collect.Lists;

/**
 * @ClassName DungeonExplorerMapCreateConf
 * @BelongPackage com.camelgames.doomsdayserver.configs.dungeonexplorer
 * @Description: 地牢探索的地图生成配置内容
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2020/7/29
 * @Version V1.1.0
 */
public class DungeonExplorerMapCreateConf extends MessageBase {

    private int floor;
    private List<Integer> floorTileList;
    private List<DungeonNumWeight> dungeonBossNumWeights;
    private List<DungeonIdWeight> dungeonBossIdWeights;

    private List<DungeonNumWeight> dungeonZombieMosterNumWeights;
    private List<DungeonIdWeight> dungeonZombieMosterIdWeights;

    private List<DungeonNumWeight> dungeonMonsterNumWeightList;
    private List<DungeonIdWeight> dungeonMonsterIdWeightList;

    private List<DungeonNumWeight> dungeonBuildingNumWeights;
    private List<DungeonIdWeight> dungeonBuildingIdWeights;

    private List<DungeonNumWeight> dungeonShopNumWeights;
    private List<DungeonIdWeight> dungeonShopIdWeights;

    private List<DungeonNumWeight> dungeonTitanShopNumWeights;
    private List<DungeonIdWeight> dungeonTitanShopIdWeights;

    private List<DungeonNumWeight> dungeonPick1NumWeights;
    private List<DungeonIdWeight> dungeonPick1IdWeights;

    private List<DungeonNumWeight> dungeonPick2NumWeights;
    private List<DungeonIdWeight> dungeonPick2IdWeights;

    private List<DungeonNumWeight> dungeonPick3NumWeights;
    private List<DungeonIdWeight> dungeonPick3IdWeights;

    private List<DungeonNumWeight> dungeonPick4NumWeights;
    private List<DungeonIdWeight> dungeonPick4IdWeights;

    private List<DungeonNumWeight> dungeonPick5NumWeights;
    private List<DungeonIdWeight> dungeonPick5IdWeights;

    private List<DungeonNumWeight> dungeonPick6NumWeights;
    private List<DungeonIdWeight> dungeonPick6IdWeights;

    private List<DungeonNumWeight> dungeonPick7NumWeights;
    private List<DungeonIdWeight> dungeonPick7IdWeights;

    RandomElementFactory<DungeonNumWeight> randomBossNumFactory;
    RandomElementFactory<DungeonIdWeight> randomBossIdFactory;

    RandomElementFactory<DungeonNumWeight> randomMonsterNumFactory;
    RandomElementFactory<DungeonIdWeight> randomMonsterIdFactory;
    RandomElementFactory<DungeonNumWeight> randomZombieMonsterNumFactory;
    RandomElementFactory<DungeonIdWeight> randomZombieMonsterIdFactory;
    RandomElementFactory<DungeonNumWeight> randomBuildingNumFactory;
    RandomElementFactory<DungeonIdWeight> randomBuildingIdFactory;

    RandomElementFactory<DungeonNumWeight> randomShopNumFactory;
    RandomElementFactory<DungeonIdWeight> randomShopIdFactory;

    RandomElementFactory<DungeonNumWeight> randomTitanShopNumFactory;
    RandomElementFactory<DungeonIdWeight> randomTitanShopIdFactory;

    RandomElementFactory<DungeonNumWeight> randomPick1NumFactory;
    RandomElementFactory<DungeonIdWeight> randomPick1IdFactory;
    RandomElementFactory<DungeonNumWeight> randomPick2NumFactory;
    RandomElementFactory<DungeonIdWeight> randomPick2IdFactory;
    RandomElementFactory<DungeonNumWeight> randomPick3NumFactory;
    RandomElementFactory<DungeonIdWeight> randomPick3IdFactory;
    RandomElementFactory<DungeonNumWeight> randomPick4NumFactory;
    RandomElementFactory<DungeonIdWeight> randomPick4IdFactory;
    RandomElementFactory<DungeonNumWeight> randomPick5NumFactory;
    RandomElementFactory<DungeonIdWeight> randomPick5IdFactory;
    RandomElementFactory<DungeonNumWeight> randomPick6NumFactory;
    RandomElementFactory<DungeonIdWeight> randomPick6IdFactory;

    RandomElementFactory<DungeonNumWeight> randomPick7NumFactory;
    RandomElementFactory<DungeonIdWeight> randomPick7IdFactory;

    Random random = new Random();

    public int randomCellFloorId() {
        return floorTileList.get(random.nextInt(floorTileList.size()));
    }


    public void init(Row row) {
        this.floor = row.getInt("floor");
        this.floorTileList = GameUtility.convertStringToList(row.getString("floorTile"), Integer.class);
        this.dungeonBossNumWeights = ConfUtil.parseNumWeights(row.getString("bossNumWeight"));
        this.dungeonBossIdWeights = ConfUtil.parseIdWeights(row.getString("bossIDWeight"));

        this.dungeonZombieMosterNumWeights = ConfUtil.parseNumWeights(row.getString("zombieMonsterNumWeight"));
        this.dungeonZombieMosterIdWeights = ConfUtil.parseIdWeights(row.getString("zombieMonsterIDWeight"));

        this.dungeonMonsterNumWeightList = ConfUtil.parseNumWeights(row.getString("monsterNumWeight"));
        this.dungeonMonsterIdWeightList = ConfUtil.parseIdWeights(row.getString("monsterIDWeight"));

        this.dungeonBuildingNumWeights = ConfUtil.parseNumWeights(row.getString("monster1NumWeight"));
        this.dungeonBuildingIdWeights = ConfUtil.parseIdWeights(row.getString("monster1IDWeight"));

        this.dungeonShopNumWeights = ConfUtil.parseNumWeights(row.getString("shopNumWeight"));
        this.dungeonShopIdWeights = ConfUtil.parseIdWeights(row.getString("shopIDWeight"));

        this.dungeonTitanShopNumWeights = ConfUtil.parseNumWeights(row.getString("titanShopNumWeight"));
        this.dungeonTitanShopIdWeights = ConfUtil.parseIdWeights(row.getString("titanShopIDWeight"));

        this.dungeonPick1NumWeights = ConfUtil.parseNumWeights(row.getString("pick1NumWeight"));
        this.dungeonPick1IdWeights = ConfUtil.parseIdWeights(row.getString("pick1IDWeight"));

        this.dungeonPick2NumWeights = ConfUtil.parseNumWeights(row.getString("pick2NumWeight"));
        this.dungeonPick2IdWeights = ConfUtil.parseIdWeights(row.getString("pick2IDWeight"));

        this.dungeonPick3NumWeights = ConfUtil.parseNumWeights(row.getString("pick3NumWeight"));
        this.dungeonPick3IdWeights = ConfUtil.parseIdWeights(row.getString("pick3IDWeight"));

        this.dungeonPick4NumWeights = ConfUtil.parseNumWeights(row.getString("pick4NumWeight"));
        this.dungeonPick4IdWeights = ConfUtil.parseIdWeights(row.getString("pick4IDWeight"));

        this.dungeonPick5NumWeights = ConfUtil.parseNumWeights(row.getString("pick5NumWeight"));
        this.dungeonPick5IdWeights = ConfUtil.parseIdWeights(row.getString("pick5IDWeight"));

        this.dungeonPick6NumWeights = ConfUtil.parseNumWeights(row.getString("pick6NumWeight"));
        this.dungeonPick6IdWeights = ConfUtil.parseIdWeights(row.getString("pick6IDWeight"));

        this.dungeonPick7NumWeights = ConfUtil.parseNumWeights(row.getString("pick7NumWeight"));
        this.dungeonPick7IdWeights = ConfUtil.parseIdWeights(row.getString("pick7IDWeight"));

        randomBossNumFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonBossNumWeights.size(); index++) {
            DungeonNumWeight numWeight = dungeonBossNumWeights.get(index);
            if (numWeight.getWeight() > 0) {
                randomBossNumFactory.add(numWeight, numWeight.getWeight());
            }
        }

        randomBossIdFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonBossIdWeights.size(); index++) {
            DungeonIdWeight idWeight = dungeonBossIdWeights.get(index);
            if (idWeight.getWeight() > 0) {
                randomBossIdFactory.add(idWeight, idWeight.getWeight());
            }
        }

        randomZombieMonsterNumFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonZombieMosterNumWeights.size(); index++) {
            DungeonNumWeight numWeight = dungeonZombieMosterNumWeights.get(index);
            if (numWeight.getWeight() > 0) {
                randomZombieMonsterNumFactory.add(numWeight, numWeight.getWeight());
            }
        }

        randomZombieMonsterIdFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonZombieMosterIdWeights.size(); index++) {
            DungeonIdWeight idWeight = dungeonZombieMosterIdWeights.get(index);
            if (idWeight.getWeight() > 0) {
                randomZombieMonsterIdFactory.add(idWeight, idWeight.getWeight());
            }
        }

        randomMonsterNumFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonMonsterNumWeightList.size(); index++) {
            DungeonNumWeight numWeight = dungeonMonsterNumWeightList.get(index);
            if (numWeight.getWeight() > 0) {
                randomMonsterNumFactory.add(numWeight, numWeight.getWeight());
            }
        }

        randomMonsterIdFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonMonsterIdWeightList.size(); index++) {
            DungeonIdWeight idWeight = dungeonMonsterIdWeightList.get(index);
            if (idWeight.getWeight() > 0) {
                randomMonsterIdFactory.add(idWeight, idWeight.getWeight());
            }
        }

        randomBuildingNumFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonBuildingNumWeights.size(); index++) {
            DungeonNumWeight numWeight = dungeonBuildingNumWeights.get(index);
            if (numWeight.getWeight() > 0) {
                randomBuildingNumFactory.add(numWeight, numWeight.getWeight());
            }
        }

        randomBuildingIdFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonBuildingIdWeights.size(); index++) {
            DungeonIdWeight idWeight = dungeonBuildingIdWeights.get(index);
            if (idWeight.getWeight() > 0) {
                randomBuildingIdFactory.add(idWeight, idWeight.getWeight());
            }
        }

        randomShopNumFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonShopNumWeights.size(); index++) {
            DungeonNumWeight numWeight = dungeonShopNumWeights.get(index);
            if (numWeight.getWeight() > 0) {
                randomShopNumFactory.add(numWeight, numWeight.getWeight());
            }
        }

        randomShopIdFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonShopIdWeights.size(); index++) {
            DungeonIdWeight idWeight = dungeonShopIdWeights.get(index);
            if (idWeight.getWeight() > 0) {
                randomShopIdFactory.add(idWeight, idWeight.getWeight());
            }
        }

        randomTitanShopNumFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonTitanShopNumWeights.size(); index++) {
            DungeonNumWeight numWeight = dungeonTitanShopNumWeights.get(index);
            if (numWeight.getWeight() > 0) {
                randomTitanShopNumFactory.add(numWeight, numWeight.getWeight());
            }
        }

        randomTitanShopIdFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonTitanShopIdWeights.size(); index++) {
            DungeonIdWeight idWeight = dungeonTitanShopIdWeights.get(index);
            if (idWeight.getWeight() > 0) {
                randomTitanShopIdFactory.add(idWeight, idWeight.getWeight());
            }
        }

        randomPick1NumFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonPick1NumWeights.size(); index++) {
            DungeonNumWeight numWeight = dungeonPick1NumWeights.get(index);
            if (numWeight.getWeight() > 0) {
                randomPick1NumFactory.add(numWeight, numWeight.getWeight());
            }
        }

        randomPick1IdFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonPick1IdWeights.size(); index++) {
            DungeonIdWeight idWeight = dungeonPick1IdWeights.get(index);
            if (idWeight.getWeight() > 0) {
                randomPick1IdFactory.add(idWeight, idWeight.getWeight());
            }
        }

        randomPick2NumFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonPick2NumWeights.size(); index++) {
            DungeonNumWeight numWeight = dungeonPick2NumWeights.get(index);
            if (numWeight.getWeight() > 0) {
                randomPick2NumFactory.add(numWeight, numWeight.getWeight());
            }
        }

        randomPick2IdFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonPick2IdWeights.size(); index++) {
            DungeonIdWeight idWeight = dungeonPick2IdWeights.get(index);
            if (idWeight.getWeight() > 0) {
                randomPick2IdFactory.add(idWeight, idWeight.getWeight());
            }
        }

        randomPick3NumFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonPick3NumWeights.size(); index++) {
            DungeonNumWeight numWeight = dungeonPick3NumWeights.get(index);
            if (numWeight.getWeight() > 0) {
                randomPick3NumFactory.add(numWeight, numWeight.getWeight());
            }
        }

        randomPick3IdFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonPick3IdWeights.size(); index++) {
            DungeonIdWeight idWeight = dungeonPick3IdWeights.get(index);
            if (idWeight.getWeight() > 0) {
                randomPick3IdFactory.add(idWeight, idWeight.getWeight());
            }
        }

        randomPick4NumFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonPick4NumWeights.size(); index++) {
            DungeonNumWeight numWeight = dungeonPick4NumWeights.get(index);
            if (numWeight.getWeight() > 0) {
                randomPick4NumFactory.add(numWeight, numWeight.getWeight());
            }
        }

        randomPick4IdFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonPick4IdWeights.size(); index++) {
            DungeonIdWeight idWeight = dungeonPick4IdWeights.get(index);
            if (idWeight.getWeight() > 0) {
                randomPick4IdFactory.add(idWeight, idWeight.getWeight());
            }
        }

        randomPick5NumFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonPick5NumWeights.size(); index++) {
            DungeonNumWeight numWeight = dungeonPick5NumWeights.get(index);
            if (numWeight.getWeight() > 0) {
                randomPick5NumFactory.add(numWeight, numWeight.getWeight());
            }
        }

        randomPick5IdFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonPick5IdWeights.size(); index++) {
            DungeonIdWeight idWeight = dungeonPick5IdWeights.get(index);
            if (idWeight.getWeight() > 0) {
                randomPick5IdFactory.add(idWeight, idWeight.getWeight());
            }
        }

        randomPick6NumFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonPick6NumWeights.size(); index++) {
            DungeonNumWeight numWeight = dungeonPick6NumWeights.get(index);
            if (numWeight.getWeight() > 0) {
                randomPick6NumFactory.add(numWeight, numWeight.getWeight());
            }
        }

        randomPick6IdFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonPick6IdWeights.size(); index++) {
            DungeonIdWeight idWeight = dungeonPick6IdWeights.get(index);
            if (idWeight.getWeight() > 0) {
                randomPick6IdFactory.add(idWeight, idWeight.getWeight());
            }
        }

        randomPick7NumFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonPick7NumWeights.size(); index++) {
            DungeonNumWeight numWeight = dungeonPick7NumWeights.get(index);
            if (numWeight.getWeight() > 0) {
                randomPick7NumFactory.add(numWeight, numWeight.getWeight());
            }
        }

        randomPick7IdFactory = new RandomElementFactory<>();
        for (int index = 0; index < dungeonPick7IdWeights.size(); index++) {
            DungeonIdWeight idWeight = dungeonPick7IdWeights.get(index);
            if (idWeight.getWeight() > 0) {
                randomPick7IdFactory.add(idWeight, idWeight.getWeight());
            }
        }

        this.dungeonMonsterIdWeightList = Collections.unmodifiableList(dungeonMonsterIdWeightList);
        this.dungeonMonsterNumWeightList = Collections.unmodifiableList(dungeonMonsterNumWeightList);
        this.dungeonPick1IdWeights = Collections.unmodifiableList(dungeonPick1IdWeights);
        this.dungeonPick1NumWeights = Collections.unmodifiableList(dungeonPick1NumWeights);
        this.dungeonPick2IdWeights = Collections.unmodifiableList(dungeonPick2IdWeights);
        this.dungeonPick2NumWeights = Collections.unmodifiableList(dungeonPick2NumWeights);
        this.dungeonPick3IdWeights = Collections.unmodifiableList(dungeonPick3IdWeights);
        this.dungeonPick3NumWeights = Collections.unmodifiableList(dungeonPick3NumWeights);
        this.dungeonPick4IdWeights = Collections.unmodifiableList(dungeonPick4IdWeights);
        this.dungeonPick4NumWeights = Collections.unmodifiableList(dungeonPick4NumWeights);
        this.dungeonPick5IdWeights = Collections.unmodifiableList(dungeonPick5IdWeights);
        this.dungeonPick5NumWeights = Collections.unmodifiableList(dungeonPick5NumWeights);
        this.dungeonPick6IdWeights = Collections.unmodifiableList(dungeonPick6IdWeights);
        this.dungeonPick6NumWeights = Collections.unmodifiableList(dungeonPick6NumWeights);
        this.dungeonPick7IdWeights = Collections.unmodifiableList(dungeonPick7IdWeights);
        this.dungeonPick7NumWeights = Collections.unmodifiableList(dungeonPick7NumWeights);
        this.floorTileList = Collections.unmodifiableList(floorTileList);
    }

    public int getRandomFloorTile() {
        List<Integer> randomList = Lists.newArrayList();
        randomList.addAll(getFloorTileList());
        Collections.shuffle(randomList);
        return randomList.get(0);
    }

    public int getFloor() {
        return floor;
    }

    public List<Integer> getFloorTileList() {
        return floorTileList;
    }

    public List<DungeonNumWeight> getDungeonBossNumWeights() {
        return dungeonBossNumWeights;
    }

    public List<DungeonIdWeight> getDungeonBossIdWeights() {
        return dungeonBossIdWeights;
    }

    public List<DungeonNumWeight> getDungeonMonsterNumWeightList() {
        return dungeonMonsterNumWeightList;
    }

    public List<DungeonIdWeight> getDungeonMonsterIdWeightList() {
        return dungeonMonsterIdWeightList;
    }

    public List<DungeonNumWeight> getDungeonBuildingNumWeights() {
        return dungeonBuildingNumWeights;
    }

    public List<DungeonIdWeight> getDungeonBuildingIdWeights() {
        return dungeonBuildingIdWeights;
    }

    public List<DungeonNumWeight> getDungeonShopNumWeights() {
        return dungeonShopNumWeights;
    }

    public List<DungeonIdWeight> getDungeonShopIdWeights() {
        return dungeonShopIdWeights;
    }

    public List<DungeonNumWeight> getDungeonPick1NumWeights() {
        return dungeonPick1NumWeights;
    }

    public List<DungeonIdWeight> getDungeonPick1IdWeights() {
        return dungeonPick1IdWeights;
    }

    public List<DungeonNumWeight> getDungeonPick2NumWeights() {
        return dungeonPick2NumWeights;
    }

    public List<DungeonIdWeight> getDungeonPick2IdWeights() {
        return dungeonPick2IdWeights;
    }

    public List<DungeonNumWeight> getDungeonPick3NumWeights() {
        return dungeonPick3NumWeights;
    }

    public List<DungeonIdWeight> getDungeonPick3IdWeights() {
        return dungeonPick3IdWeights;
    }

    public List<DungeonNumWeight> getDungeonPick4NumWeights() {
        return dungeonPick4NumWeights;
    }

    public List<DungeonIdWeight> getDungeonPick4IdWeights() {
        return dungeonPick4IdWeights;
    }

    public List<DungeonNumWeight> getDungeonPick5NumWeights() {
        return dungeonPick5NumWeights;
    }

    public List<DungeonIdWeight> getDungeonPick5IdWeights() {
        return dungeonPick5IdWeights;
    }

    public RandomElementFactory<DungeonNumWeight> getRandomBossNumFactory() {
        return randomBossNumFactory;
    }

    public RandomElementFactory<DungeonIdWeight> getRandomBossIdFactory() {
        return randomBossIdFactory;
    }

    public RandomElementFactory<DungeonNumWeight> getRandomMonsterNumFactory() {
        return randomMonsterNumFactory;
    }

    public RandomElementFactory<DungeonNumWeight> getRandomZombieMonsterNumFactory() {
        return randomZombieMonsterNumFactory;
    }

    public RandomElementFactory<DungeonIdWeight> getRandomZombieMonsterIdFactory() {
        return randomZombieMonsterIdFactory;
    }

    public RandomElementFactory<DungeonIdWeight> getRandomMonsterIdFactory() {
        return randomMonsterIdFactory;
    }

    public RandomElementFactory<DungeonNumWeight> getRandomBuildingNumFactory() {
        return randomBuildingNumFactory;
    }

    public RandomElementFactory<DungeonIdWeight> getRandomBuildingIdFactory() {
        return randomBuildingIdFactory;
    }

    public RandomElementFactory<DungeonNumWeight> getRandomShopNumFactory() {
        return randomShopNumFactory;
    }

    public RandomElementFactory<DungeonIdWeight> getRandomShopIdFactory() {
        return randomShopIdFactory;
    }

    public RandomElementFactory<DungeonIdWeight> getRandomTitanShopIdFactory() {
        return randomTitanShopIdFactory;
    }

    public RandomElementFactory<DungeonNumWeight> getRandomTitanShopNumFactory() {
        return randomTitanShopNumFactory;
    }

    public RandomElementFactory<DungeonNumWeight> getRandomPick1NumFactory() {
        return randomPick1NumFactory;
    }

    public RandomElementFactory<DungeonIdWeight> getRandomPick1IdFactory() {
        return randomPick1IdFactory;
    }

    public RandomElementFactory<DungeonNumWeight> getRandomPick2NumFactory() {
        return randomPick2NumFactory;
    }

    public RandomElementFactory<DungeonIdWeight> getRandomPick2IdFactory() {
        return randomPick2IdFactory;
    }

    public RandomElementFactory<DungeonNumWeight> getRandomPick3NumFactory() {
        return randomPick3NumFactory;
    }

    public RandomElementFactory<DungeonIdWeight> getRandomPick3IdFactory() {
        return randomPick3IdFactory;
    }

    public RandomElementFactory<DungeonNumWeight> getRandomPick4NumFactory() {
        return randomPick4NumFactory;
    }

    public RandomElementFactory<DungeonIdWeight> getRandomPick4IdFactory() {
        return randomPick4IdFactory;
    }

    public RandomElementFactory<DungeonNumWeight> getRandomPick5NumFactory() {
        return randomPick5NumFactory;
    }

    public RandomElementFactory<DungeonIdWeight> getRandomPick5IdFactory() {
        return randomPick5IdFactory;
    }

    public RandomElementFactory<DungeonNumWeight> getRandomPick6NumFactory() {
        return randomPick6NumFactory;
    }

    public RandomElementFactory<DungeonIdWeight> getRandomPick6IdFactory() {
        return randomPick6IdFactory;
    }

    public RandomElementFactory<DungeonNumWeight> getRandomPick7NumFactory() {
        return randomPick7NumFactory;
    }

    public RandomElementFactory<DungeonIdWeight> getRandomPick7IdFactory() {
        return randomPick7IdFactory;
    }
}
