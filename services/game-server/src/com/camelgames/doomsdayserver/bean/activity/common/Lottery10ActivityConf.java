package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.dom4j.Element;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewLottery10Pool;
import com.camelgames.tools.RandomElementFactory;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class Lottery10ActivityConf {

    protected ActivityBaseConf base;
    protected int freeNum;
    protected int maxRefresh;
    protected int refreshMojo;
    protected int lotteryMojo;
    protected int goldmaxLottery = 10;
    protected Reward lotteryItem;
    protected Map<String, String> jumpConf = Maps.newHashMap();
    protected Map<Integer, Lottery10Conf> lotterConf = Maps.newHashMap();
    protected int connectEventId;

    public Lottery10ActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseConstantConf();
        parseLotteryConf();
        parseJumpConf();
    }

    private void parseConstantConf() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            if (row.getCellByName("lotteryMojo").getInt(0) == 0) {
                break;
            }
            freeNum = row.getCellByName("freeNum").getInt();
            maxRefresh = row.getCellByName("maxRefresh").getInt();
            refreshMojo = row.getCellByName("refreshMojo").getInt();
            lotteryMojo = row.getCellByName("lotteryMojo").getInt();
            goldmaxLottery = row.getCellByName("goldmaxLottery").getInt();
            lotteryItem = ConfUtil.parseRewardStr(row.getCellByName("lotteryItem").getString()).get(0);
            connectEventId = row.getInt("eventID", 0);
        }
    }

    private void parseLotteryConf() {
        Element root = base.getXml().getRootElement().element("lottery_conf");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            if (row.getCellByName("ID").getInt(0) == 0) {
                break;
            }
            Lottery10Conf conf = new Lottery10Conf();
            conf.init(row);
            this.lotterConf.put(conf.id, conf);
        }
        Assertion.isTrue(this.lotterConf != null && this.lotterConf.size() > 0, "lotterConf size = 0 invalid lottery_conf", 0);
    }

    private void parseJumpConf() {
        Element root = base.getXml().getRootElement().element("jump_conf");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String k = row.getCellByName("ID").getString();
            String v = row.getCellByName("jump").getString();
            if (!Strings.isNullOrEmpty(k)) {
                this.jumpConf.put(k, v);
            }
        }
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

    public ActivityExhibitionItem toExhibitonItem(GameLanguage lan) {
        return this.base.toExhibitonItem(lan);
    }

    public class Lottery10Conf {

        int id;
        List<Integer> rewardList = Lists.newArrayList();
        int prob;

        public void init(Row row) {
            id = row.getCellByName("ID").getInt();
            rewardList = GameUtility.convertStringToList(row.getCellByName("Reward").getString().replaceAll(";", ","), Integer.class);
            prob = row.getCellByName("prob").getInt();
        }

        public int getId() {
            return id;
        }

        public int getProb() {
            return prob;
        }

        public Reward getRandomReward() {
            RandomElementFactory<Reward> fac = new RandomElementFactory<Reward>();
            for (int idx = 0; idx < this.rewardList.size(); idx += 4) {
                int gid = this.rewardList.get(idx);
                int lvl = ConfUtil.getDataLevel(this.rewardList.get(idx + 1));
                int cnt = this.rewardList.get(idx + 2);
                int prob = this.rewardList.get(idx + 3);
                fac.add(new Reward(gid, lvl, cnt), prob);
            }
            return fac.get();
        }

        public List<Reward> getClientRewardList() {
            List<Reward> list = Lists.newArrayList();
            for (int idx = 0; idx < this.rewardList.size(); idx += 4) {
                int gid = this.rewardList.get(idx);
                int lvl = ConfUtil.getDataLevel(this.rewardList.get(idx + 1));
                int cnt = this.rewardList.get(idx + 2);
                list.add(new Reward(gid, lvl, cnt));
            }
            return list;
        }
        
        public List<Integer> getClientRewardWeight() {
            List<Integer> result = new ArrayList<>();
            for (int idx = 0; idx < this.rewardList.size(); idx += 4) {
                result.add(rewardList.get(idx+3));
            }
            return result;
        }
    }

    public List<String> getJumpIds(GameLanguage lang) {
        List<String> list = Lists.newArrayList();
        for (Entry<String, String> ent : this.jumpConf.entrySet()) {
            list.add(ent.getKey());
            list.add(this.base.getContent3(ent.getKey(), lang));
            list.add(ent.getValue());
        }
        return list;
    }

    public int randomConfIds(int excludeId) {
        RandomElementFactory<Integer> fac = new RandomElementFactory<Integer>();
        for (Lottery10Conf conf : this.lotterConf.values()) {
            if (conf.getId() != excludeId) {
                fac.add(conf.getId(), conf.getProb());
            }
        }
        return fac.get();
    }

    public int getFreeNum() {
        return freeNum;
    }

    public int getMaxRefresh() {
        return maxRefresh;
    }

    public int getRefreshMojo() {
        return refreshMojo;
    }

    public int getLotteryMojo() {
        return lotteryMojo;
    }

    public int getGoldmaxLottery() {
        return goldmaxLottery;
    }

    public Reward getLotteryItem() {
        return lotteryItem;
    }

    public Map<String, String> getJumpConf() {
        return jumpConf;
    }

    public Map<Integer, Lottery10Conf> getLotterConf() {
        return lotterConf;
    }

    public List<ViewLottery10Pool> getPoolConfs() {
        List<ViewLottery10Pool> list = Lists.newArrayList();
        for (Lottery10Conf conf : this.lotterConf.values()) {
            ViewLottery10Pool view = new ViewLottery10Pool();
            view.poolId = conf.getId();
            view.rewards = conf.getClientRewardList();
            view.weights = conf.getClientRewardWeight();
            list.add(view);
        }
        return list;
    }
    
    public int getConnectEventId() {
        return connectEventId;
    }

}
