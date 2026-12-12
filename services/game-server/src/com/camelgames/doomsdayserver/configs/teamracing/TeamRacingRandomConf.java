package com.camelgames.doomsdayserver.configs.teamracing;

import java.util.List;
import java.util.Set;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.RandomElementFactory;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;

/**
 * @ClassName TeamRacingRandom
 * @BelongPackage com.camelgames.doomsdayserver.configs.teamracing
 * @Description: 车库原型
 * @Copyright 2020 CamelGame
 * @Author: ChenYongcun@camel4u.com
 * @Date: 2021/6/17
 * @Version V1.1.0
 */
public class TeamRacingRandomConf {

    int trapType;
    int itemGid;
    int itemLvl;
    List<Integer> itemCnt = Lists.newArrayList();
    ;
    RandomElementFactory<Integer> probFac = new RandomElementFactory<Integer>();
    RandomElementFactory<Integer> succReward = new RandomElementFactory<Integer>();
    List<Reward> failReward = Lists.newArrayList();
    RandomElementFactory<Reward> failRewardPro = new RandomElementFactory<Reward>();
    List<List<Integer>> trapList = Lists.newArrayList();
    int dropShardLimit = 0;
    List<Integer> dropShardLimitPool = Lists.newArrayList();

    Set<Integer> allConfIds = Sets.newHashSet();

    public void init(Row row) {
        trapType = row.getCellByName("trapType").getInt();
        itemGid = row.getCellByName("itemGid").getInt();
        itemLvl = ConfUtil.getDataLevel(row.getCellByName("itemLvl").getInt());
        itemCnt = GameUtility.convertStringToList(row.getCellByName("itemCnt").getString(), Integer.class);
        List<Integer> probList = GameUtility.convertStringToList(row.getCellByName("prob").getString().replaceAll(";", ","), Integer.class);
        for (int i = 0; i < probList.size(); i += 2) {
            int g = probList.get(i);
            int p = probList.get(i + 1);
            if (p > 0) {
                probFac.add(g, p);
            }
        }
        List<Integer> succList = GameUtility.convertStringToList(row.getCellByName("succReward").getString().replaceAll(";", ","), Integer.class);
        for (int i = 0; i < succList.size(); i += 2) {
            int g = succList.get(i);
            int p = succList.get(i + 1);
            succReward.add(g, p);

            allConfIds.add(g);
        }
        failReward = ConfUtil.parseRewardStr(row.getCellByName("failReward").getString());

        List<Integer> failRewardProStr = GameUtility.convertStringToList(row.getCellByName("failRewardPro").getString("").replaceAll(";", ","), Integer.class);
        for (int i = 0; i < failRewardProStr.size(); i += 4) {
            int gid = failRewardProStr.get(i);
            int lvl = ConfUtil.getDataLevel(failRewardProStr.get(i + 1));
            int cnt = failRewardProStr.get(i + 2);
            int prob = failRewardProStr.get(i + 3);

            failRewardPro.add(new Reward(gid, lvl, cnt), prob);
        }

        for (int i = 1; i <= 100; i++) {
            String str = row.getCellByName("trapCnt" + i).getString("");
            if (Strings.isNullOrEmpty(str)) {
                continue;
            }
            int min = 0;
            int max = 0;
            if (str.contains(",")) {
                List<Integer> t = GameUtility.convertStringToList(str, Integer.class);
                if (t.size() != 2) {
                    continue;
                }
                min = GameUtility.min(t);
                max = GameUtility.max(t);
            } else {
                min = max = Integer.parseInt(str);
            }
            List<Integer> trapPool = GameUtility.convertStringToList(row.getCellByName("trapPool" + i).getString("").replaceAll(";", ","), Integer.class);
            Assertion.isTrue(trapPool.size() % 2 == 0, RPCErrorType.ErrorDataError, "team racingact conf error");
            trapList.add(Lists.newArrayList(min, max));
            trapList.add(trapPool);

            for (int j = 0; j < trapPool.size(); j += 2) {
                allConfIds.add(trapPool.get(j));
            }
        }

        dropShardLimit = row.getCellByName("dropShardLimit").getInt(0);
        dropShardLimitPool = GameUtility.convertStringToList(row.getCellByName("dropShardLimitPool").getString("").replaceAll(";", ","), Integer.class);
        for (int j = 0; j < dropShardLimitPool.size(); j += 2) {
            allConfIds.add(dropShardLimitPool.get(j));
        }
    }


    public Set<Integer> getAllConfIds() {
        return allConfIds;
    }

    public int getTrapType() {
        return trapType;
    }

    public int getItemGid() {
        return itemGid;
    }

    public int getItemLvl() {
        return itemLvl;
    }

    public Reward getCost(int trapSize) {
        int size = itemCnt.size() > trapSize ? trapSize : itemCnt.size() - 1;
        return new Reward(itemGid, itemLvl, itemCnt.get(size));
    }

    public int getTrapConfId(int totalTrapCnt) {
        for (int i = 0; i < this.trapList.size(); i += 2) {
            List<Integer> cnts = this.trapList.get(i);
            List<Integer> list = this.trapList.get(i + 1);
            if (cnts.get(0) <= totalTrapCnt && totalTrapCnt <= cnts.get(1)) {
                RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
                for (int j = 0; j < list.size(); j += 2) {
                    fac.add(list.get(j), list.get(j + 1));
                }
                if (!fac.isEmpty()) {
                    return fac.get();
                }
            }
        }

        if (this.dropShardLimit > 0 && totalTrapCnt > 0 && totalTrapCnt % this.dropShardLimit == 0) {
            RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
            for (int j = 0; j < this.dropShardLimitPool.size(); j += 2) {
                fac.add(this.dropShardLimitPool.get(j), this.dropShardLimitPool.get(j + 1));
            }
            if (!fac.isEmpty()) {
                return fac.get();
            }
        }
        if (this.probFac.get() == 1) {
            return this.succReward.get();
        }
        return 0;
    }

    public List<Reward> getFailReward() {
        List<Reward> l = Lists.newArrayList();
        for (Reward r : this.failReward) {
            l.add(r.clone());
        }
        if (!this.failRewardPro.isEmpty()) {
            l.add(this.failRewardPro.get());
        }
        return l;
    }

}
