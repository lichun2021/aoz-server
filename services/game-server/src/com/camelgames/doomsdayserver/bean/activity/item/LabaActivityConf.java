package com.camelgames.doomsdayserver.bean.activity.item;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.tools.Time;

public class LabaActivityConf extends CommonActivityConf {
    Random random = new Random();
    public static final int max_reward_count = 5;
    private int initMojo = 10000; // 初始奖池mojo数量
    private int showRewardMaxCount;// 初始显示奖励数量
    private int dayPlayMaxCount;// 每天最大次数
    private int payMojo;// 单次抽奖消耗，mojo
    private int gid;// 单次消耗道具
    private int payCount;// 单次消耗抽奖券
    private float rate;// mojo进入奖池比例
    private int openLevel;// 开放等级
    private List<LabaConf> labaList = new ArrayList<LabaConf>();
    private Map<Integer, LabaConf> labaMap = new HashMap<Integer, LabaConf>();

    private int[] weightAdd;
    // 宝石大奖占奖池比率
    private int gemRewardRate = 0;
    public LabaActivityConf() {
    }

    public void init() {
        Element root = base.getXml().getRootElement().element("param");
        Element paramElement = (Element) root.elements().get(0);
        Row row = new Row(paramElement);
        initMojo = row.getCellByName("initMojo").getInt();
        showRewardMaxCount = row.getCellByName("showRewardMaxCount").getInt();
        dayPlayMaxCount = row.getCellByName("dayPlayMaxCount").getInt();
        payMojo = row.getCellByName("payMojo").getInt();
        gid = row.getCellByName("gid").getInt();
        payCount = row.getCellByName("payCount").getInt();
        rate = row.getCellByName("rate").getFloat();
        openLevel = ConfUtil.getDataLevel(row.getCellByName("openLevel").getInt());

        root = base.getXml().getRootElement().element("reward");
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        List<LabaConf> nList = new ArrayList<LabaConf>();
        for (Element child : childElements) {
            Row nrow = new Row(child);
            LabaConf conf = new LabaConf();
            conf.init(nrow);
            nList.add(conf);
   
            labaMap.put(conf.getId(), conf);
            if (conf.getGid() == GlobalType.labaGemAward.getId()) {
                gemRewardRate = conf.getCount();
                String weightAddStr = nrow.getCellByName("weightAdd").getString();
                String[] weightAddArray = weightAddStr.split(",");
                weightAdd = new int[] { Integer.parseInt(weightAddArray[0]), Integer.parseInt(weightAddArray[1]) };
            }
        }
        this.labaList = nList;
    }

    public class LabaConf {

        private int id;
        private int gid;
        private int count;
        private int level;
        private int weight;
        private List<int[]> rate;
        private int totalRate = 0;

        public void init(Row row) {
            this.id = row.getCellByName("id").getInt();
            this.gid = row.getCellByName("gid").getInt();
            this.count = row.getCellByName("count").getInt();
            this.level = ConfUtil.getDataLevel(row.getCellByName("level").getInt());
            this.weight = row.getCellByName("weight").getInt();
            String[] ratestr = row.getCellByName("rate").getString().split(";");
            List<int[]> rateArr = new ArrayList<int[]>();
            for (String str : ratestr) {
                if (StringUtils.isNotEmpty(str)) {
                    String[] dr = str.split(",");
                    rateArr.add(new int[] { Integer.parseInt(dr[0]), Integer.parseInt(dr[1]) });
                    totalRate = totalRate + Integer.parseInt(dr[1]);
                }
            }
            this.rate = rateArr;
        }

        public int getId() {
            return id;
        }

        public int getGid() {
            return gid;
        }

        public int getCount() {
            return count;
        }

        public int getLevel() {
            return level;
        }

        public int getWeight() {
            return weight;
        }

        public List<int[]> getRate() {
            return rate;
        }
        
        public int getRandomCount() {
            int pr = new Random().nextInt(totalRate);
            int value = 0;
            for (int[] weight : rate) {
                value = value + weight[1];
                if (pr < value) {
                    return weight[0];
                }
            }
            return 0;

        }

        public Reward getReward() {
            return new Reward(this.gid, this.level, this.count);
        }

    }

    public int getInitMojo() {
        return initMojo;
    }

    public void setInitMojo(int initMojo) {
        this.initMojo = initMojo;
    }

    public int getShowRewardMaxCount() {
        return showRewardMaxCount;
    }

    public void setShowRewardMaxCount(int showRewardMaxCount) {
        this.showRewardMaxCount = showRewardMaxCount;
    }

    public int getDayPlayMaxCount() {
        return dayPlayMaxCount;
    }

    public void setDayPlayMaxCount(int dayPlayMaxCount) {
        this.dayPlayMaxCount = dayPlayMaxCount;
    }

    public int getPayMojo() {
        return payMojo;
    }

    public void setPayMojo(int payMojo) {
        this.payMojo = payMojo;
    }

    public int getGid() {
        return gid;
    }

    public void setGid(int gid) {
        this.gid = gid;
    }

    public int getPayCount() {
        return payCount;
    }

    public void setPayCount(int payCount) {
        this.payCount = payCount;
    }

    public float getRate() {
        return rate;
    }

    public void setRate(float rate) {
        this.rate = rate;
    }

    public int getOpenLevel() {
        return openLevel;
    }

    public void setOpenLevel(int openLevel) {
        this.openLevel = openLevel;
    }

    public List<LabaConf> getLabaList() {
        return labaList;
    }

    public void setLabaList(List<LabaConf> labaList) {
        this.labaList = labaList;
    }

    public LabaConf getLabaConf(int rewardId) {
        return labaMap.get(rewardId);
    }

    public long getId() {
        return base.getId();
    }

    public boolean timeIsInActivity(int time) {
        if (base.getBeginTime() <= time && time <= base.getEndTime()) {
            return true;
        }
        return false;
    }

    public int getGemRewardRate() {
        return gemRewardRate;
    }

    public void setGemRewardRate(int gemRewardRate) {
        this.gemRewardRate = gemRewardRate;
    }

    public int[] getWeightAdd() {
        return weightAdd;
    }

    public void setWeightAdd(int[] weightAdd) {
        this.weightAdd = weightAdd;
    }
    
    public boolean isFinished() {
        return Time.nowInt() > base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > base.getBeginTime();
    }

}
