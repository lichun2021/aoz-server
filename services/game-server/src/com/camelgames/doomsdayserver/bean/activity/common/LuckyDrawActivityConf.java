package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.cycle.ActivityRankRewardConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserLuckyDrawActivity;
import com.camelgames.doomsdayserver.configs.Cell;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShowRatio;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

public class LuckyDrawActivityConf {

    protected ActivityBaseConf base;
    protected int openCityLevel;
    protected Reward baseDrawItem;
    protected int noticeMinMultiple; //发送跑马灯的最低倍率
    protected int noticeMaxRound; //发送跑马灯的最大回合
    protected int noticeCountLimit; //固定时间内出现跑马灯的数量
    protected int connectEventId;
    protected int special2NeedCount;
    
    protected List<PrizePoolItem> priceItemList;
    protected List<PrizePoolItem> specialItemList;
    protected List<MultipleConf> multipleList; //倍率奖品的列表
    protected List<RoundConf> roundConfList; //按抽奖次数计算的概率表
    protected List<ActivityRankRewardConf> rankConfList; //排名奖励
    protected List<ViewShowRatio> showRationList = Lists.newArrayList(); // 展示奖励概率

    public static final int SPECIAL_PRICE_GID = 101;
    public static final int SPECIAL_PRICE_GID_2 = 102;
    public static final int MULTIPLE_COUNT = 2;
    public static final int ROUND_COUNT = 16;
    public static final int SPECIAL_POS = 8;

    public final static String broadcast_title = "1";
    public final static String broadcast_content = "4";
    public final static String rankMailContent = "5";
    public final static String helpContent = "3";
    public final static String EXPIRE_REMIND_TITLE = "6";
    public final static String EXPIRE_REMIND_CONTENT = "7";
    private final static String PROBABILITY_TEXT = "8";
    
    public LuckyDrawActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseBase();
        parsePrizePool();
        parseMultiple();
        parseRoundConf();
        parseRankConf();
        Assertion.isTrue(ROUND_COUNT == roundConfList.size(), "roundConfList not %d", ROUND_COUNT);
        int count = 0;
        
        for (PrizePoolItem item : priceItemList) {
            count += item.getCount();
        }
        Assertion.isTrue(ROUND_COUNT == count + multipleList.size() + 1, "prizePool + multiple + 1 != %d", ROUND_COUNT);
        parseRatioConf();
    }

    private void parseRatioConf() {
        Element root = this.base.getXml().getRootElement().element("ratio");
        if (root == null) {
            return;
        }
        DecimalFormat df = new DecimalFormat("0.0000");
        this.showRationList = Lists.newArrayList();
        for (Element e : (List<Element>) root.elements()) {
            Row row = new Row(e);
            ViewShowRatio v = new ViewShowRatio();
            v.item = row.getString("item");
            v.ratioList = Lists.newArrayList();
            for (int i = 1; i <= ROUND_COUNT; i++) {
                float val = row.getFloat("ratio" + i);
                if (val > 0f) {
                    v.ratioList.add(df.format(val));
                } else {
                    v.ratioList.add(Float.toString(val));
                }
            }
            this.showRationList.add(v);
        }
    }

    private void parseBase() {
        Element root = base.getXml().getRootElement().element("base_image");
        Row row = new Row((Element) root.elements().get(0));
        this.openCityLevel = ConfUtil.getDataLevel(row.getInt("openLevel"));
        this.noticeMinMultiple = row.getInt("noticeMultiplying");
        this.noticeMaxRound = row.getInt("noticeRound");
        this.noticeCountLimit = row.getInt("noticeLimit");
        this.baseDrawItem = ConfUtil.parseRewardStr(row.getString("item")).get(0);
        this.connectEventId = row.getInt("eventID", 0);
        this.special2NeedCount = row.getInt("time");
    }

    private void parsePrizePool() {
        priceItemList = Lists.newArrayList();
        specialItemList = Lists.newArrayList();
        Element root = base.getXml().getRootElement().element("rewards");
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            String gidStr = row.getString("gid", "");
            if (StringUtils.isEmpty(gidStr)) {
                continue;
            }
            int gid = Integer.parseInt(gidStr);
            List<Reward> rewards = ConfUtil.parseRewardStr(row.getString("reward"));
            int count = row.getInt("num");

            String limitStr = row.getString("limit", "");
            Map<Integer, Integer> limitMap = StringUtils.isEmpty(limitStr) ? new HashMap<Integer, Integer>(): GameUtility.parseTypeCountStringToMap(limitStr.replace(';', ',')); 
            PrizePoolItem item = new PrizePoolItem(gid, rewards, count, limitMap);
            if (gid != SPECIAL_PRICE_GID && gid != SPECIAL_PRICE_GID_2) {
                priceItemList.add(item);
            } else {
                Assertion.isTrue(specialItemList.size() <= 2, "more than 2 special item!");
                specialItemList.add(item);
            }
        }
        Assertion.isTrue(!specialItemList.isEmpty(), "no special item!");
    }

    private void parseMultiple() {
        Element root = base.getXml().getRootElement().element("multiplyin");
        this.multipleList = Lists.newArrayList();
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            String gidStr = row.getString("gid", "");
            if (StringUtils.isEmpty(gidStr)) {
                continue;
            }
            MultipleConf conf = new MultipleConf();
            conf.gid = Integer.parseInt(gidStr);
            conf.multiple = row.getInt("multiplying2");
            conf.pos = row.getInt("position");
            multipleList.add(conf);
        }
        Assertion.isTrue(multipleList.size() <= MULTIPLE_COUNT, "multiple error!");
        List<Integer> posList = Lists.newArrayList();
        posList.add(SPECIAL_POS);
        for (MultipleConf conf : multipleList) {
            Assertion.isTrue(!posList.contains(conf.pos), "duplicate multiple pos!pos=%d", conf.pos);
            posList.add(conf.pos);
        }
    }

    private void parseRoundConf() {
        Element root = base.getXml().getRootElement().element("rate");
        this.roundConfList = Lists.newArrayList();
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            String gidStr = row.getString("gid", "");
            if (StringUtils.isEmpty(gidStr)) {
                continue;
            }
            int gid = Integer.parseInt(gidStr);
            Assertion.isTrue(roundConfList.size() + 1 == gid, "parse Lucky draw activity round conf error!gid=" + gid);

            RoundConf conf = new RoundConf();
            conf.costCount = row.getInt("price");
            conf.specialProb = row.getInt("bigReward");

            conf.multiplyProb = new TreeMap<Integer, Integer>();
            for (int index = 1; ; index ++) {
                String key = "multiplying" + index;
                Cell cell = row.getCellByName(key);
                if (cell != Cell.Null) {
                    conf.multiplyProb.put(index, cell.getInt());
                } else {
                    break;
                }
            }

            conf.normalProb = new TreeMap<Integer, Integer>();
            for (int index = 1;; index++) {
                String key = "normalReward" + index;
                Cell cell = row.getCellByName(key);
                if (cell != Cell.Null) {
                    conf.normalProb.put(index, cell.getInt());
                } else {
                    break;
                }
            }
            this.roundConfList.add(conf);
        }
    }

    private void parseRankConf() {
        Element root = base.getXml().getRootElement().element("rank");
        this.rankConfList = Lists.newArrayList();
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            String indStr = row.getCellByName("ind").getString();
            String[] inds = indStr.split(",");

            List<Reward> reward = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            ActivityRankRewardConf rconf = new ActivityRankRewardConf(Integer.parseInt(inds[0]), Integer.parseInt(inds[1]), reward);
            this.rankConfList.add(rconf);
        }
    }
    
    public String getProbShow(GameLanguage language) {
        return base.getl10nTextNull(PROBABILITY_TEXT, language);
    }
    
    public class PrizePoolItem {
        protected int gid;
        protected List<Reward> rewardList;
        protected int count;
        protected Map<Integer, Integer> limitMap;

        public PrizePoolItem(int gid, List<Reward> rewardList, int count, Map<Integer, Integer> limitMap) {
            this.gid = gid;
            this.rewardList = Collections.unmodifiableList(rewardList);
            this.count = count;
            if (count > rewardList.size()) {
                throw new RuntimeException("prize pool init error! count > rewardList.Size()! count=" + count + ", rewardsize=" + rewardList.size());
            }
            this.limitMap = new TreeMap<Integer, Integer>(limitMap);
        }

        public int getGid() {
            return gid;
        }

        public List<Reward> getRewardList() {
            return rewardList;
        }

        public List<Reward> getRandomRewards() {
            List<Reward> r = new ArrayList<Reward>(rewardList);
            Collections.shuffle(r);
            return r.subList(0, count);
        }

        public int getCount() {
            return count;
        }

        public Map<Integer, Integer> getLimitMap() {
            return limitMap;
        }
    }

    public class RoundConf {
        protected int costCount;
        protected int specialProb;
        /**
         * 倍数概率，key为倍数的gid
         */
        protected Map<Integer, Integer> multiplyProb;
        /**
         * 普通概率，key为相关普通配置gid
         */
        protected Map<Integer, Integer> normalProb;

        public int getSpecialProb() {
            return specialProb;
        }

        public int getNormalProb(int confGid) {
            return normalProb.get(confGid);
        }

        public int getMultiplyProb(int confGid) {
            return multiplyProb.get(confGid);
        }
    }

    public class MultipleConf {
        int gid;
        int multiple;
        int pos;
    }

    public long getId() {
        return base.getId();
    }

    public boolean isValid() {
        return this.getBase().isValid();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public int getOpenCityLevel() {
        return openCityLevel;
    }

    public void initDrawItem(List<Integer> itemTypes, List<Reward> items) {
        //生成所有正常的奖项
        List<ItemRecord> recordList = Lists.newArrayList();
        for (PrizePoolItem pool : this.priceItemList) {
            for (Reward r : pool.getRandomRewards()) {
                recordList.add(new ItemRecord(r, UserLuckyDrawActivity.combine(UserLuckyDrawActivity.NORMAL, pool.gid), 0));
            }
        }
        Collections.shuffle(recordList);

        //生成大奖和倍数奖励，并按照预定位置排序，前面的配置可以保证预定位置不重复
        List<ItemRecord> notNormalList = Lists.newArrayList();
        for (MultipleConf conf : this.multipleList) {
            Reward r = new Reward(conf.multiple, conf.gid, 0);
            notNormalList.add(new ItemRecord(r, UserLuckyDrawActivity.combine(UserLuckyDrawActivity.MULTIPLE, conf.gid), conf.pos));
        }
        notNormalList.add(new ItemRecord(new Reward(0, 0, 0), UserLuckyDrawActivity.combine(UserLuckyDrawActivity.SPECIAL, 0), SPECIAL_POS));
        Collections.sort(notNormalList, new Comparator<ItemRecord>() {
            @Override
            public int compare(ItemRecord o1, ItemRecord o2) {
                return o1.pos - o2.pos;
            }
        });

        //通过交换的方法把非正常奖项插入到目标位置
        int normalSize = recordList.size();
        recordList.addAll(notNormalList);
        for (int i = normalSize; i < recordList.size(); ++i) {
            if (recordList.get(i).pos != i) {
                int prePos = recordList.get(i).pos;
                ItemRecord preRecord = recordList.set(prePos, recordList.get(i));
                recordList.set(i, preRecord);
            }
        }

        itemTypes.clear();
        items.clear();
        for (ItemRecord r : recordList) {
            itemTypes.add(r.typeAndGid);
            items.add(r.r);
        }
    }

    class ItemRecord {
        Reward r;
        int typeAndGid;
        int pos;

        ItemRecord(Reward r, int typeAndGid, int pos) {
            this.r = r;
            this.typeAndGid = typeAndGid;
            this.pos = pos;
        }
    }

    public Reward getCost(int currentStep) {
        return new Reward(this.baseDrawItem.getId(), this.baseDrawItem.getLevel(), baseDrawItem.getCount() * this.roundConfList.get(currentStep).costCount);
    }

    public boolean isCostItem(int gid) {
        return this.baseDrawItem.getId() == gid;
    }

    public List<Reward> getSpecialRewardList(int poolId) {
        return getSpecialRewardPool(poolId).rewardList;
    }

    public Map<Integer, Integer> getSpecialLimitMap(int poolId) {
        return getSpecialRewardPool(poolId).limitMap;
    }

    public PrizePoolItem getSpecialRewardPool(int gid) {
        return specialItemList.stream().filter(item -> item.gid == gid).findAny().orElse(null);
    }

    public List<PrizePoolItem> getSpecialItemList() {
        return specialItemList;
    }

    public RoundConf getRoundConf(int round) {
        return this.roundConfList.get(round);
    }
    
    public int getSpecialTotalProb() {
        return this.roundConfList.stream().mapToInt(RoundConf::getSpecialProb).sum();
    }

    public int getNoticeMinMultiple() {
        return noticeMinMultiple;
    }

    public int getNoticeMaxRound() {
        return noticeMaxRound;
    }

    public int getNoticeCountLimit() {
        return noticeCountLimit;
    }

    public List<ActivityRankRewardConf> getRankConfList() {
        return rankConfList;
    }

    public List<ViewShowRatio> getShowRationList() {
        return showRationList;
    }

    public String getHelpText(GameLanguage language) {
        return base.getl10nText(helpContent, language);
    }

    public ActivityExhibitionItem toExhibitonItem(UserInfo user) {
        int cityLevel = CityService.instance.getCityLevel(user.getId());
        return cityLevel >= this.openCityLevel ? this.base.toExhibitonItem(user.getLanguage()) : null;
    }

    public int getConnectEventId() {
        return connectEventId;
    }

    public int getSpecial2NeedCount() {
        return special2NeedCount;
    }
}
