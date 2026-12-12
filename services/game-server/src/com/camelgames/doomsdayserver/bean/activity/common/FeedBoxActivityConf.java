package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;

import org.dom4j.Element;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.FeedBoxActLevelConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.FeedBoxActSubTaskConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewFeedBoxItem;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class FeedBoxActivityConf {
    protected ActivityBaseConf base;
    Map<Integer, FoodItem> foodItemConfMap = new HashMap<Integer, FoodItem>();
    List<FeedLevelConf> levelConfs;
    Map<Integer, Integer> subtasks;

    protected Map<Integer, Map<GameLanguage, String>> itemGuideL10nTextMap = Maps.newHashMap();

    public FeedBoxActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseFoodItemConf();
        parseLevelConfs();
        parseSubtasks();
    }

    private void parseFoodItemConf() {
        Element root = base.getXml().getRootElement().element("upgrade_level");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        foodItemConfMap = new HashMap<Integer, FoodItem>();
        for (Element child : childElements) {
            Row row = new Row(child);
            FoodItem conf = new FoodItem();
            conf.init(row);
            foodItemConfMap.put(conf.getGid(), conf);
        }
    }

    private void parseLevelConfs() {
        levelConfs = new ArrayList<FeedLevelConf>();
        Element root = base.getXml().getRootElement().element("upgrade_reward");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        int lvl = 1;
        for (Element child : childElements) {
            Row row = new Row(child);
            FeedLevelConf levelConf = new FeedLevelConf();
            levelConf.init(row);
            Assertion.isTrue(levelConf.level == lvl, "feedbox activity, have no level:{} conf", lvl);
            levelConfs.add(levelConf);
            lvl++;
        }
    }

    private void parseSubtasks() {
        subtasks = new HashMap<Integer, Integer>();
        Element root = base.getXml().getRootElement().element("Subtasks");
        if (root == null)
            return;

        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
//            int ifShow = row.getCellByName("iftrue").getInt();
//            if (ifShow != 1) {
//                continue;
//            }
            int id = row.getCellByName("ID").getInt();
            int jump = row.getCellByName("jump").getInt();
            subtasks.put(id, jump);
        }
    }

    public List<ViewFeedBoxItem> getAllFoodItemViewConf() {
        List<ViewFeedBoxItem> foodItemConfs = new ArrayList<ViewFeedBoxItem>();
        for (FoodItem foodItem : foodItemConfMap.values()) {
            ViewFeedBoxItem item = new ViewFeedBoxItem();
            item.gid = foodItem.gid;
            item.count = foodItem.count;
            item.exp = foodItem.exp;
            item.useCount1 = foodItem.useCount1;
            item.randomRewards1 = foodItem.randomRewards1;
            item.weights1 = foodItem.weights1;
            item.useCount2 = foodItem.useCount2;
            item.randomRewards2 = foodItem.randomRewards2;
            item.weights2 = foodItem.weights2;
            foodItemConfs.add(item);
        }
        return foodItemConfs;
    }

    public List<FeedBoxActLevelConf> getAllLevelViewConf() {
        List<FeedBoxActLevelConf> lConfViews = new ArrayList<FeedBoxActLevelConf>();
        for (FeedLevelConf levelConf : levelConfs) {
            lConfViews.add(levelConf.toView());
        }
        return lConfViews;
    }
    
    public int getFoodExp(int itemGid) {
        FoodItem foodItemConf = foodItemConfMap.get(itemGid);
        return foodItemConf.getExp();
    }

    public List<Integer> getFeedExpAndTimes(int itemGid, int count) {
        FoodItem foodItemConf = foodItemConfMap.get(itemGid);
        Assertion.isTrue(count % foodItemConf.getCount() == 00, RPCErrorType.ErrorDataError, "feedbox activity feed item gid:{}, input count:{} not match conf set count:{}", itemGid, count,
                foodItemConf.getCount());
        List<Integer> list = Lists.newArrayList();
        for (int i = 0; i < count / foodItemConf.getCount(); i++) {
            list.add(foodItemConf.getExp());
            list.add(foodItemConf.getRandomMulti());
        }
        return list;
    }

    public List<Reward> getRandomReward(int itemGid, int count) {
        List<Reward> newList = Lists.newArrayList();
        FoodItem foodItemConf = foodItemConfMap.get(itemGid);
        Assertion.notNull(foodItemConf, RPCErrorType.ErrorDataError, "foodItemConf  is null gid:{}", itemGid);
//        Assertion.isTrue(count == foodItemConf.getUseCount1() || count == foodItemConf.getUseCount2(), RPCErrorType.ErrorDataError, "count  error count:{}", count);
        // 按多个道具使用抽奖
        int type2Count = count / foodItemConf.getUseCount2();
        List<Integer> listPro2 = foodItemConf.getRandomRewardsWeight2();
        RandomElementFactory<Reward> randoms2 = new RandomElementFactory<Reward>();
        for (int index = 0; index < listPro2.size(); index += 4) {
            Reward reward = new Reward(listPro2.get(index), ConfUtil.getDataLevel(listPro2.get(index + 1)), listPro2.get(index + 2));
            int probs = listPro2.get(index + 3);
            randoms2.add(reward, probs);
        }
        for (int i = 0; i < type2Count; i++) {
            newList.add(randoms2.get());
        }
        
        // 剩余道具抽奖
        int type1Count = (count % foodItemConf.getUseCount2()) / foodItemConf.getUseCount1(); 
        List<Integer> listPro1 = foodItemConf.getRandomRewardsWeight1();
        RandomElementFactory<Reward> randoms1 = new RandomElementFactory<Reward>();
        for (int index = 0; index < listPro1.size(); index += 4) {
            Reward reward = new Reward(listPro1.get(index), ConfUtil.getDataLevel(listPro1.get(index + 1)), listPro1.get(index + 2));
            int probs = listPro1.get(index + 3);
            randoms1.add(reward, probs);
        }
        for (int i = 0; i < type1Count; i++) {
            newList.add(randoms1.get());
        }
        return newList;
    }

    public List<FeedLevelConf> getLevelConfs() {
        return levelConfs;
    }

    public FeedLevelConf getLevelConf(int level) {
        return levelConfs.get(level - 1);
    }

    public int getMaxFeedLevel() {
        return levelConfs.size();
    }

    public ActivityExhibitionItem toExhibitonItem(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        ActivityExhibitionItem view = this.base.toExhibitonItem(user.getLanguage());
        if (view == null) {
            return null;
        }
        view.startTime = this.getBase().getBeginTime();
        view.endTime = this.getBase().getEndTime();
        return view;
    }

    public String getTitle(GameLanguage lan) {
        return this.getBase().getContent3("1", lan);
    }

    public String getContent(GameLanguage lan) {
        return this.getBase().getContent3("101", lan);
    }

    public long getId() {
        return this.base.getId();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public ActivityBaseConf getBase() {
        return this.base;
    }

    class FoodItem {
        int gid;
        int count;
        int exp;
        public List<int[]> multiProbs;
        public int totalProbValue = 0;
        int useCount1;
        public List<Reward> randomRewards1;
        public List<Integer> weights1;
        int useCount2;
        public List<Reward> randomRewards2;
        public List<Integer> weights2;
        
        public List<Integer> randomRewardsWeight1;
		public List<Integer> randomRewardsWeight2;
        public void init(Row row) {
            this.gid = row.getCellByName("gid").getInt();
            this.count = row.getCellByName("count").getInt();
            this.exp = row.getCellByName("exp").getInt();
            String probStr = row.getCellByName("gemprice").getString();
            totalProbValue = 0;
            multiProbs = new ArrayList<int[]>();
            String[] pStrs = probStr.split(";");
            for (String str : pStrs) {
                String[] strArr = str.split(",");
                int rv = Integer.parseInt(strArr[0].trim());
                int prob = Integer.parseInt(strArr[1].trim());
                multiProbs.add(new int[] { rv, prob });
                totalProbValue = totalProbValue + prob;
            }
            Assertion.isTrue(totalProbValue == 10000, "activity feedbox must config  cri sum:%s != 10000", totalProbValue);

            multiProbs = Collections.unmodifiableList(multiProbs);
            this.useCount1 = row.getCellByName("useCount1").getInt();
            this.randomRewards1 = ConfUtil.parseRewardStr(row.getCellByName("randomRewards1").getString());
            this.useCount2 = row.getCellByName("useCount2").getInt();
            this.randomRewards2 = ConfUtil.parseRewardStr(row.getCellByName("randomRewards2").getString());
            
            this.randomRewardsWeight1 = GameUtility.convertStringToList(row.getCellByName("randomRewardsWeight1").getString().replace(";", ","), Integer.class);
            this.randomRewardsWeight2 = GameUtility.convertStringToList(row.getCellByName("randomRewardsWeight2").getString().replace(";", ","), Integer.class);
            
            this.weights1 = getWeightFromQuarter(randomRewardsWeight1);
            this.weights2 = getWeightFromQuarter(randomRewardsWeight2);
        }

        public int getRandomMulti() {
            Random r = new Random();
            int rInt = r.nextInt(totalProbValue);
            int currentProbRange = 0;
            for (int[] prob : multiProbs) {
                currentProbRange = currentProbRange + prob[1];
                if (rInt < currentProbRange) {
                    return prob[0];
                }
            }
            return 1;
        }

        public int getGid() {
            return gid;
        }

        public int getCount() {
            return count;
        }

        public int getExp() {
            return exp;
        }

        public int getUseCount1() {
            return useCount1;
        }

        public List<Reward> getRandomRewards1() {
            return randomRewards1;
        }

        public int getUseCount2() {
            return useCount2;
        }

        public List<Reward> getRandomRewards2() {
            return randomRewards2;
        }
        
        public List<Integer> getRandomRewardsWeight1() {
			return randomRewardsWeight1;
		}

		public List<Integer> getRandomRewardsWeight2() {
			return randomRewardsWeight2;
		}
		
		private List<Integer> getWeightFromQuarter(List<Integer> randomRewardWeight) {
		    List<Integer> result = new ArrayList<>();
		    for (int i = 0; i < randomRewardWeight.size(); i += 4) {
		        result.add(randomRewardWeight.get(i+3));
		    }
		    return result;
		}
    }

    public class FeedLevelConf {
        int level;
        int exp;
        List<Reward> reward1;
        List<Reward> reward2;
        int gemPrice;
        int modelLevel;

        public void init(Row row) {
            this.level = row.getCellByName("level").getInt();
            this.exp = row.getCellByName("exp").getInt();
            gemPrice = row.getCellByName("mojo").getInt();
            this.reward1 = ConfUtil.parseRewardStr(row.getCellByName("reward1").getString());
            this.reward2 = ConfUtil.parseRewardStr(row.getCellByName("reward2").getString());
            reward1 = Collections.unmodifiableList(reward1);
            reward2 = Collections.unmodifiableList(reward2);
            this.modelLevel = row.getCellByName("modelLevel").getInt(1);
        }

        public int getLevel() {
            return level;
        }

        public List<Reward> getReward1() {
            return reward1;
        }

        public List<Reward> getReward2() {
            return reward2;
        }

        public int getGemPrice() {
            return gemPrice;
        }

        public int getExp() {
            return exp;
        }

        public FeedBoxActLevelConf toView() {
            FeedBoxActLevelConf view = new FeedBoxActLevelConf();
            view.level = this.level;
            view.exp = this.exp;
            view.gemPrice = this.gemPrice;
            view.reward1 = this.reward1;
            view.reward2 = this.reward2;
            view.modelLevel = this.modelLevel;
            return view;
        }
    }

    public List<FeedBoxActSubTaskConf> getSubtasks(GameLanguage language) {
        List<FeedBoxActSubTaskConf> subTasks = new ArrayList<FeedBoxActSubTaskConf>();
        for (Entry<Integer, Integer> entry : subtasks.entrySet()) {
            FeedBoxActSubTaskConf sub = new FeedBoxActSubTaskConf();
            sub.id = entry.getKey();
            sub.jump = entry.getValue();
            sub.description = base.getl10nText(String.valueOf(sub.id), language);
            subTasks.add(sub);
        }
        return subTasks;
    }

    public boolean isFoodGid(int gid) {
        for (FoodItem item : this.foodItemConfMap.values()) {
            if (item.getGid() == gid) {
                return true;
            }
        }
        return false;
    }

}
