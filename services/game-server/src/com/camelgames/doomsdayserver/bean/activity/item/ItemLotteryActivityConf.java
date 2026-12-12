package com.camelgames.doomsdayserver.bean.activity.item;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.rewardpool.RewardLottoRandomPool;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.LotteryActivityDataMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.LotteryActivityMessage;
import com.camelgames.doomsdayserver.world.WorldUser;

public class ItemLotteryActivityConf extends ItemActivityConf {
    protected List<ItemLottery> lottos = new ArrayList<ItemLottery>();
    public void init() {
        Element root = base.getXml().getRootElement().element("lotto");
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            if (row.getCellByName("ID").getInt(0) == 0) {
                continue;
            }
            ItemLottery lotto = new ItemLottery(row);
            lottos.add(lotto);
        }
    }

 
    public long getId() {
        return this.base.getId();
    }

    public class ItemLottery {
        protected List<RewardLottoRandomPool> lottopools = new ArrayList<RewardLottoRandomPool>();
        private int id;
        private Reward source;
        private Reward key;
        private List<Reward> sortRewards;
        private List<int[]> weights;
        
        public ItemLottery(Row row) {
            id = row.getCellByName("ID").getInt();
            int gid = row.getCellByName("Gid").getInt();
            source = new Reward(gid, 0, 1);
            String keyStr = row.getCellByName("Key").getString();
            if (!StringUtils.isEmpty(keyStr.trim())) {
                String[] rs = keyStr.trim().split(",");
                key = new Reward(Integer.parseInt(rs[0]), ConfUtil.getDataLevel(Integer.parseInt(rs[1])), Integer.parseInt(rs[2]));
            }
            lottopools = new ArrayList<RewardLottoRandomPool>();
            for (int i = 1; i <= 3; i++) {
                if (!StringUtils.isEmpty(row.getCellByName("Reward" + i).getString("")) && !StringUtils.isEmpty(row.getCellByName("Count" + i).getString())) {
                    RewardLottoRandomPool lottoPool = new RewardLottoRandomPool();
                    lottoPool.setRewardProbability(row.getCellByName("Reward" + i).getString(), row.getCellByName("Count" + i).getString());
                    lottopools.add(lottoPool);
                }
            }
            initSortPoolRewards();
        }

        public boolean isInLotto(int productId) {
            return source.getId() == productId;
        }

        public List<Reward> getRewards() {
            List<Reward> rewards = new ArrayList<Reward>();
            for (RewardLottoRandomPool pool : lottopools) {
                rewards.addAll(pool.getRandomReward());
            }
            return rewards;
        }

        public Reward getSource() {
            return source;
        }

        public Reward getKey() {
            return key;
        }

        private void initSortPoolRewards() {
            //原来sortRewards需要按照概率排序，现在只需要按照出现的先后顺序返回即可
            sortRewards = new ArrayList<Reward>();
            weights = new ArrayList<int[]>();
            for (RewardLottoRandomPool pool : lottopools) {
                List<int[]> probs = pool.getProbs();
                for (int i = 0; i < probs.size(); i++) {
                    Reward preward = pool.getRewards().get(i);
                    sortRewards.add(new Reward(preward.getId(), preward.getLevel(), preward.getCount()));
                    weights.add(probs.get(i));
                }
            }
        }

        public LotteryActivityDataMessage getMessage() {
            LotteryActivityDataMessage message = new LotteryActivityDataMessage();
            List<Reward> sourceList = new ArrayList<Reward>();
            sourceList.add(this.source);
            if (key != null) {
                sourceList.add(key);
            }
            message.items = sourceList;
            message.id = this.id;
            message.rewards.addAll(sortRewards);
            message.weights.addAll(weights);
            return message;
        }
    }

    public List<Reward> getLotteryReward(int id) {
        ItemLottery lottery = getLottery(id);
        if (lottery != null) {
            return lottery.getRewards();
        } else {
            return new ArrayList<Reward>();
        }

    }

    public ItemLottery getLottery(int id) {
        for (ItemLottery lotto : lottos) {
            if (lotto.id == id) {
                return lotto;
            }

        }
        return null;
    }

    public boolean isLotteryItem(int gid) {
        for (ItemLottery lotto : lottos) {
            if (lotto.source.getId() == gid) {
                return true;
            }
            if (lotto.key!=null && lotto.key.getId() == gid) {
                return true;
            }
        }
        return false;
    }

    public LotteryActivityMessage toMessage(WorldUser user) {
        LotteryActivityMessage message = new LotteryActivityMessage();
        message.id = base.getId();
        message.type = base.getType().id();

        message.title = base.getTitle(user.getLanguage());
        message.desc = base.getDesc(user.getLanguage());
        message.startTime = base.getBeginTime();
        message.endTime = base.getEndTime();
        for (ItemLottery pool : this.lottos) {
            message.data.add(pool.getMessage());
        }
        return message;
    }

    @Override
    public List<Integer> getAllActivityItemIds() {
        List<Integer> result = new ArrayList<Integer>();
        for (ItemLottery lottery : this.lottos) {
            result.add(lottery.getSource().getId());
        }
        return result;
    }

}
