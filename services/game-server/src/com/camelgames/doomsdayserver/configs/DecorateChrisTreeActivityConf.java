package com.camelgames.doomsdayserver.configs;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityRankReward;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ItemShopMessage;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewShowRatio;
import com.camelgames.doomsdayserver.service.AccountService;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

public class DecorateChrisTreeActivityConf {

    protected ActivityBaseConf base;
    protected Map<Integer, ActivityItemConf> activityItemConfs = Maps.newHashMap();
    protected Map<Integer, ShopItemConf> shopItemConfs = Maps.newHashMap();

    private String icon1 ="";
    private String backGround1 ="";
    private String backGround2 ="";
    private String backGround3 = "";
    private int theme = 0;
    protected Map<String, String> jumpConf = Maps.newHashMap();
    protected List<ActivityDecorateChrisTreeRankRewardConf> perRankConfList = Lists.newArrayList(); // 个人排名奖励
    protected List<ActivityDecorateChrisTreeRankRewardConf> alliRankConfList = Lists.newArrayList(); // 联盟排名奖励

    protected Map<Integer, List<ShopItemConf>> pageShopItemConfMap = Maps.newHashMap();
    protected List<Integer> pageShowList = Lists.newArrayList();

    public static final String alliRewardTitle = "4";
    public static final String alliRewardContent = "5";
    public static final String alliNoticeTitle = "6";
    public static final String alliNoticeContent = "7";
    public static final String userRewardTitle = "8";
    public static final String userRewardContent = "9";
    public static final String userNoticeTitle = "10";
    public static final String userNoticeContent = "11";
    
    private int rankScoreLimit; 
    private int groupId;
    private final List<ViewShowRatio> showRatioList = Lists.newArrayList();
  
	public DecorateChrisTreeActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        this.parseConstantConf();
        this.parseJumpConf();
        this.parseActivityItemConf();

        this.parseExchangeShopConf();
        this.parsePersonalRankConf();
        this.parseGroup();
        this.parseRate();
    }

    private void parseRate() {
        for (ActivityItemConf itemConf : getActivityItemConfs().values()) {
            List<Integer> items = GameUtility.convertStringToList(itemConf.getLootItems().replace(";", ",").replace("-", ","), Integer.class);
            List<Integer> rateList = Lists.newArrayList();
            List<ViewShowRatio> vsrList = Lists.newArrayList();
            for (int i = 0; i < items.size(); i += 4) {
                ViewShowRatio viewShowRatio = new ViewShowRatio();
                viewShowRatio.id = itemConf.getId();
                viewShowRatio.type = itemConf.getGid();
                viewShowRatio.reward = new Reward(items.get(i), items.get(i + 1), items.get(i + 2));
                rateList.add(items.get(i + 3));
                vsrList.add(viewShowRatio);
            }
            int sum = rateList.stream().mapToInt(Integer::intValue).sum();
            DecimalFormat df = new DecimalFormat("0.0000");
            for (int i = 0; i < vsrList.size(); i++) {
                vsrList.get(i).ratio = df.format(rateList.get(i) * 1.0d / sum);
            }
            this.showRatioList.addAll(vsrList);
        }
    }

    private void parseGroup() {
	        Element root = base.getXml().getRootElement().element("match_groups");
	        if (root == null) return;
	        
	        @SuppressWarnings("unchecked")
	        List<Element> childElements = root.elements();
	        for (Element element : childElements) {
	            Row row = new Row(element);
	            int groupId = row.getCellByName("group").getInt();
	            for (String s : row.getCellByName("server").getString().split(",")) {
	                if (Integer.parseInt(s) == ConstantConfig.server_id) {
	                    this.groupId = groupId;
	                    return;
	                }
	            }
	        }
	        this.groupId = -1;
	    }

    private void parseConstantConf() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String icon1 = row.getCellByName("icon1").getString();
            if (Strings.isNullOrEmpty(icon1))
                return;
            this.icon1 = icon1;
            backGround1 = row.getCellByName("bg1").getString();
            backGround2 = row.getCellByName("bg2").getString();
            backGround3 = row.getCellByName("bg3").getString();
            theme = row.getCellByName("theme").getInt();
            if(row.getCellByName("rank1Times") != null) {
            	rankScoreLimit = row.getCellByName("rank1Times").getInt();
            }
        }
    }

    private void parseJumpConf() {
        Element root = base.getXml().getRootElement().element("jump_conf");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String k = row.getCellByName("ID").getString();
            int iftrue = row.getCellByName("iftrue").getInt();
            if (!Strings.isNullOrEmpty(k) && iftrue > 0) {
                this.jumpConf.put(k, String.valueOf(iftrue));
            }
        }
    }

    private void parseActivityItemConf() {
        Element root = base.getXml().getRootElement().element("shop_conf");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            ActivityItemConf conf = new ActivityItemConf();
            conf.init(new Row(child));
            this.activityItemConfs.put(conf.getGid(), conf);
        }
    }

    private void parseExchangeShopConf() {
        Element root = base.getXml().getRootElement().element("pointBuy_conf");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            ShopItemConf conf = new ShopItemConf();
            conf.init(new Row(child));
            this.shopItemConfs.put(conf.getId(), conf);
            if(!pageShowList.contains(conf.pageShow)) {
                pageShowList.add(conf.pageShow);
            }
            if(pageShopItemConfMap.get(conf.pageShow) != null){
                pageShopItemConfMap.get(conf.pageShow).add(conf);
            }else{
                List<ShopItemConf> confList = Lists.newArrayList();
                confList.add(conf);
                pageShopItemConfMap.put(conf.pageShow,confList);
            }
        }
    }

    private void parsePersonalRankConf() {
        Element root = base.getXml().getRootElement().element("personal_reward");
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            String indStr = row.getCellByName("ind").getString();
            String[] inds = indStr.split(",");

            List<Reward> reward = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            ActivityDecorateChrisTreeRankRewardConf rconf = new ActivityDecorateChrisTreeRankRewardConf(Integer.parseInt(inds[0]), Integer.parseInt(inds[1]), reward);
            this.perRankConfList.add(rconf);
        }
    }

    private void parseAllianceRankConf() {
        Element root = base.getXml().getRootElement().element("alliance_reward");
        for (Element child : (List<Element>) root.elements()) {
            Row row = new Row(child);
            String indStr = row.getCellByName("ind").getString();
            String[] inds = indStr.split(",");

            List<Reward> reward = ConfUtil.parseRewardStr(row.getCellByName("reward").getString());
            List<Reward> masterReward = ConfUtil.parseRewardStr(row.getCellByName("masterReward").getString());
            ActivityDecorateChrisTreeRankRewardConf rconf = new ActivityDecorateChrisTreeRankRewardConf(Integer.parseInt(inds[0]), Integer.parseInt(inds[1]), reward,masterReward);
            this.alliRankConfList.add(rconf);
        }
    }

    public class ActivityItemConf {

        int id;
        int gid;
        String dec = "";
        int activeScore;
        List<Reward> activePoints;
        int limitBuy;
        String lootItems = "";
        List<Reward> itemBuy;
        List<Integer> weights;
        String useTextRandom = "";

        public void init(Row row) {
            id = row.getCellByName("id").getInt();
            gid = row.getCellByName("gid").getInt();
            dec = row.getCellByName("dec").getString("");
            activeScore = row.getCellByName("activeScore").getInt();
            activePoints = ConfUtil.parseRewardStr(row.getCellByName("activePoints").getString());
            limitBuy = row.getCellByName("limitBuy").getInt();
            lootItems = row.getCellByName("lootItems").getString("");
            itemBuy = ConfUtil.parseRewardStr(row.getCellByName("itemBuy").getString());
            weights = getWeightFromQuarter(lootItems);
            useTextRandom = row.getCellByName("useTextRandom").getString("");
        }

        public int getId() {
            return id;
        }

        public int getGid() {
            return gid;
        }

        public String getDec() {
            return dec;
        }

        public int getActiveScore() {
            return activeScore;
        }

        public List<Reward> getActivePoints() {
            return activePoints;
        }

        public int getLimitBuy() {
            return limitBuy;
        }

        public String getLootItems() {
            return lootItems;
        }

        public List<Reward> getItemBuy() {
            return itemBuy;
        }

        public String getUseTextRandom() {
            return useTextRandom;
        }

        public Reward getLootItem() {
            RandomElementFactory<Reward> factory = new RandomElementFactory<Reward>();
            List<Integer> list = GameUtility.convertStringToList(lootItems.replace(";", ",").replace("-", ","), Integer.class);
            for (int index = 0; index < list.size(); index += 4) {
                Reward reward = new Reward(list.get(index), ConfUtil.getDataLevel(list.get(index + 1)), list.get(index + 2));
                int probs = list.get(index + 3);
                factory.add(reward, probs);
            }
            return factory.get();
        }

        public ItemShopMessage toView(GameLanguage lang) {
            ItemShopMessage msg = new ItemShopMessage();
            msg.id = id;
            msg.gid = gid;
            msg.dec = base.getContent3(dec, lang);
            msg.activeScore = activeScore;
            msg.activePoints = activePoints;
            msg.limitBuy = limitBuy;
            msg.lootItems = lootItems;
            msg.itemBuy = itemBuy;
            msg.weights = weights;
            List<String> list = Lists.newArrayList();
            String[] random = useTextRandom.split(",");
            for (int i = 0; i < random.length; i++) {
                list.add(base.getContent3(random[i], lang));
            }
            msg.useTextRandom = list;
            return msg;
        }
        
        private List<Integer> getWeightFromQuarter(String lootItems) {
            List<Integer> result = new ArrayList<>();
            List<Integer> list = GameUtility.convertStringToList(lootItems.replace(";", ",").replace("-", ","), Integer.class);
            for (int index = 0; index < list.size(); index += 4) {
                result.add(list.get(index+3));
            }
            return result;
        }
    }

    public class ShopItemConf {

        int id;
        int gid;
        int lv;
        int num;
        int limitBuy;
        List<Reward> price;
        int limitScore;
        int pageShow;
        int isNewAddGoods;

        public void init(Row row) {
            id = row.getCellByName("id").getInt();
            String item = row.getCellByName("item").getString();
            String[] items = item.split(",");
            gid = Integer.parseInt(items[0]);
            lv = ConfUtil.getDataLevel(Integer.parseInt(items[1]));
            num = Integer.parseInt(items[2]);
            limitBuy = row.getCellByName("limitBuy").getInt();
            price = ConfUtil.parseRewardStr(row.getCellByName("price").getString());
            limitScore = row.getCellByName("limitScore").getInt(0);
            pageShow = row.getCellByName("pageShow").getInt(0);
            this.isNewAddGoods = row.getCellByName("newItem").getInt(0);
        }

        public int getId() {
            return id;
        }

        public int getGid() {
            return gid;
        }

        public int getLv() {
            return lv;
        }
        public int getNum(){
            return num;
        }

        public int getLimitBuy() {
            return limitBuy;
        }

        public List<Reward> getPrice() {
            return price;
        }

        public int getLimitScore() {
            return limitScore;
        }



        public ItemShopMessage toView() {
            ItemShopMessage msg = new ItemShopMessage();
            msg.id = id;
            msg.gid = gid;
            msg.lv = lv;
            msg.num = num;
            msg.limitBuy = limitBuy;
            msg.price = price;
            msg.limitScore = limitScore;
            msg.pageShow = pageShow;
            msg.isNewAddGoods = isNewAddGoods!=0;
            return msg;
        }
    }

    public class ActivityDecorateChrisTreeRankRewardConf {
        int startIndex;
        int endIndex;
        List<Reward> rewards = Lists.newArrayList();
        List<Reward> otherRewards = Lists.newArrayList();
       
        public ActivityDecorateChrisTreeRankRewardConf(int startInd,int endInd,List<Reward> rewards){
            this.startIndex = startInd;
            this.endIndex = endInd;
            this.rewards = rewards;
        }
        
        public ActivityDecorateChrisTreeRankRewardConf(int startInd,int endInd,List<Reward> rewards,List<Reward> otherRewards){
            this.startIndex = startInd;
            this.endIndex = endInd;
            this.rewards = rewards;
            this.otherRewards = otherRewards;
        }
        
        
        public final ActivityRankReward toMessage() {
            ActivityRankReward message = new ActivityRankReward();
            message.startIndex = startIndex;
            message.endIndex = endIndex;
            message.rewards = rewards;
            message.otherRewards = otherRewards;      
            return message;
        }
        
        public boolean isCurrentReward(int rank){
            if(rank>=startIndex && rank<=endIndex){
                return true;
            }
            return false;
        }

        public List<Reward> getOtherRewards() {
            return otherRewards;
        }
        
        public List<Reward> getRewards() {
            return rewards;
        }
        
        public int getEndIndex() {
            return endIndex;
        }
        
    }
    
    public long getId() {
        return this.base.getId();
    }

    public ActivityBaseConf getBase() {
        return this.base;
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }
    
    public boolean isFinishedByActivePoints() {
        return Time.nowInt() > this.base.getEndTime()+Time.DailyTime;
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public long getStartTime() {
        return this.base.getBeginTime() * Time.Second;
    }
    
    public int getEndTimeByActivePoints() {
        return this.base.getEndTime() + Time.DailyTime;
    }

    public Map<Integer, ActivityItemConf> getActivityItemConfs() {
        return activityItemConfs;
    }

    public Map<Integer, ShopItemConf> getShopItemConfMap() {
        return shopItemConfs;
    }

    public String getIcon1() {
        return icon1;
    }

    public String getBackGround1() {
        return backGround1;
    }

    public String getBackGround2() {
        return backGround2;
    }

    public String getBackGround3() {
        return backGround3;
    }

    public int getTheme() {
        return theme;
    }

    public Map<String, String> getJumpConf() {
        return jumpConf;
    }

    public List<ActivityDecorateChrisTreeRankRewardConf> getPerRankConfList() {
        return perRankConfList;
    }

    public List<ActivityDecorateChrisTreeRankRewardConf> getAlliRankConfList() {
        return alliRankConfList;
    }
    
    public int getBeginTime() {
       return this.base.getBeginTime();

    }
    
    public int getEndTime() {
        return this.base.getEndTime();

     }

    public Boolean isLimitGid(int limitGid) {
        for (ActivityItemConf conf : activityItemConfs.values()) {
            for (Reward r : conf.getActivePoints()) {
                if (limitGid == r.getId())
                    return true;
            }
        }
        return false;
    }

    public List<ActivityRankReward> getPerRankRewars() {
        List<ActivityRankReward> retList = new ArrayList<ActivityRankReward>();
        for (ActivityDecorateChrisTreeRankRewardConf rConf : perRankConfList) {
            ActivityRankReward views = new ActivityRankReward();
            views = rConf.toMessage();
            retList.add(views);
        }
        return retList;
    }

    public List<ActivityRankReward> getAlliRankRewars() {
        List<ActivityRankReward> retList = new ArrayList<ActivityRankReward>();
        for (ActivityDecorateChrisTreeRankRewardConf rConf : alliRankConfList) {
            ActivityRankReward views = new ActivityRankReward();
            views = rConf.toMessage();
            retList.add(views);
        }
        return retList;
    }

    public List<ItemShopMessage> getActivityItemViewConf(GameLanguage lang) {
        List<ItemShopMessage> lConfViews = new ArrayList<ItemShopMessage>();
        for (ActivityItemConf conf : activityItemConfs.values()) {
            lConfViews.add(conf.toView(lang));
        }
        return lConfViews;
    }

    public boolean isActivityPoints(int gid) {
        for (ActivityItemConf conf : activityItemConfs.values()) {
            for(Reward r:conf.getActivePoints()){
                if(r.getId() == gid){
                    return true;
                }
            }
        }
        return false;
    }
    
    public List<ItemShopMessage> getShopItemViewConf() {
        List<ItemShopMessage> lConfViews = new ArrayList<ItemShopMessage>();
        for (ShopItemConf conf : shopItemConfs.values()) {
            lConfViews.add(conf.toView());
        }
        return lConfViews;
    }

    public List<String> getJumpIds(GameLanguage lang) {
        List<String> list = Lists.newArrayList();
        for (Entry<String, String> ent : this.jumpConf.entrySet()) {
            list.add(ent.getKey());
            list.add(this.base.getContent3(ent.getKey(), lang));
        }
        return list;
    }

    public boolean containsShopItem(int gid,int level){
        for (ShopItemConf conf : shopItemConfs.values()) {
            if(conf.getGid() == gid && conf.getLv() == level){
                return true;
            }
        }
        return false;
    }

    public ShopItemConf getShopItemConfByPageShow(int gid,int level, int pageShow){
        LoggerService.debug("getShopItemConfByPageShow gid:{},Lv:{}, pageShow:{}",gid,level,pageShow);
        for (ShopItemConf conf : pageShopItemConfMap.get(pageShow)) {
            if(conf.getGid() == gid && conf.getLv() == level){
                LoggerService.debug("getShopItemConfByPageShow conf.getGid():{},conf.getLv():{}, conf.getLimitBuy():{}",conf.getGid(), conf.getLv(), conf.getLimitBuy());
                return conf;
            }
        }
        return null;
    }
    
    public ShopItemConf getShopItemConf(int gid,int level){
        for (ShopItemConf conf : shopItemConfs.values()) {
            if(conf.getGid() == gid && conf.getLv() == level){
                return conf;
            }
        }
        return null;
    }
    
    public ActivityExhibitionItem toExhibitonItem(long userId) {
        UserInfo user = AccountService.instance.getUserInfo(userId);
        if (this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid && !StringUtils.isEmpty(this.base.getTitle(user.getLanguage())) && !StringUtils.isEmpty(this.base.getDesc(user
                .getLanguage()))) {
            ActivityExhibitionItem item = new ActivityExhibitionItem();
            item.background = this.backGround1;
            item.icon = this.icon1;
            item.id = this.base.getId();
            item.desc = this.base.getDesc(user.getLanguage());
            item.title = this.base.getTitle(user.getLanguage());
            item.type = this.base.getType().id();
            item.startTime = this.base.getBeginTime();
            item.endTime = this.base.getEndTime();
            item.banner = this.base.getBanner();
            return item;
        }
        return null;
    }
    
    
    public int getRankScoreLimit() {
  		return rankScoreLimit;
  	}
    
    public int getGroupId() {
		return groupId;
	}

    public Map<Integer, List<ShopItemConf>> getPageShopItemConfMap() {
        return pageShopItemConfMap;
    }

    public List<Integer> getPageShowList() {
        return pageShowList;
    }

    public List<ViewShowRatio> getShowRatioList() {
        return showRatioList;
    }
}
