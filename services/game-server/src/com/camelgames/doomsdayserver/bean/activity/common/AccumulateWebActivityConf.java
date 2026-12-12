package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.view.accumulatewebactivity.ViewAccumulateWeb;
import com.camelgames.doomsdayserver.messagepack.messages.view.accumulatewebactivity.ViewAccumulateWebItem;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import org.dom4j.Element;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AccumulateWebActivityConf extends CommonActivityConf {
    private Map<String, List<AccumulateWebConf>> accumulateWebConfs = Maps.newHashMap();
    private List<AccumulateWebItemConf> accumulateWebItemConfs = Lists.newArrayList();

    @Override
    public void init() {
        parseAccumulate();
        parseData();
    }

    private void parseAccumulate() {
        Element root = base.getXml().getRootElement().element("task");
        if (root == null) return;

        List<Element> elements = root.elements();
        for (Element element : elements) {
            Row row = new Row(element);
            int size = row.getCellByName("channel").getString().split(";").length;
            for (int index = 0; index < size; index++) {
                AccumulateWebConf conf = new AccumulateWebConf(row, index);
                addAccumulateWebConf(conf);
            }
        }
    }

    private void addAccumulateWebConf(AccumulateWebConf conf) {
        List<AccumulateWebConf> confs = accumulateWebConfs.get(conf.getChannel());
        if (confs == null) {
            confs = Lists.newArrayList();
            accumulateWebConfs.put(conf.getChannel(), confs);
        }
        confs.add(conf);
    }

    private void parseData() {
        Element root = base.getXml().getRootElement().element("data");
        if (root == null) return;

        List<Element> elements = root.elements();
        for (Element element : elements) {
            Row row = new Row(element);
            AccumulateWebItemConf conf = new AccumulateWebItemConf(row);
            accumulateWebItemConfs.add(conf);
        }
    }

    public class AccumulateWebConf {
        private int order;
        private int mojo;
        private List<Reward> bonusReward;
        private String channel;

        public AccumulateWebConf(Row row, int index) {
            String[] channels = row.getCellByName("channel").getString().split(";");
            this.order = row.getInt("order");
            this.mojo = row.getInt("mojo");
            this.bonusReward = ConfUtil.parseRewardStr(row.getString("bonus_reward"));
            this.channel = channels[index];
        }

        public int getOrder() {
            return order;
        }

        public int getMojo() {
            return mojo;
        }

        public List<Reward> getBonusReward() {
            return bonusReward;
        }

        public String getChannel() {
            return channel;
        }
    }

    public class AccumulateWebItemConf {
        private int gid;
        private int level;
        private String icon;
        private String name;
        private int quality;
        private String count;

        public AccumulateWebItemConf(Row row) {
            this.gid = row.getInt("gid");
            this.level = row.getInt("level");
            this.icon = row.getString("icon_name");
            this.name = row.getString("name");
            this.quality = row.getInt("quality");
            this.count = row.getString("count");
        }

        public int getGid() {
            return gid;
        }

        public int getLevel() {
            return level;
        }

        public String getIcon() {
            return icon;
        }

        public String getName() {
            return name;
        }

        public int getQuality() {
            return quality;
        }

        public String getCount() {
            return count;
        }
    }

    public Map<String, List<AccumulateWebConf>> getAccumulateWebConfs() {
        return accumulateWebConfs;
    }

    public List<ViewAccumulateWeb> toViewWeb() {
        List<ViewAccumulateWeb> views = Lists.newArrayList();
        for (List<AccumulateWebConf> value : accumulateWebConfs.values()) {
            views.addAll(value.stream().map(e -> transformToView(e)).collect(Collectors.toList()));
        }
        return views;
    }

    public List<ViewAccumulateWebItem> toViewWebItem() {
        return accumulateWebItemConfs.stream().map(e -> transformToViewItem(e)).collect(Collectors.toList());
    }

    private ViewAccumulateWeb transformToView(AccumulateWebConf conf) {
        ViewAccumulateWeb view = new ViewAccumulateWeb();
        view.order = conf.getOrder();
        view.mojo = conf.getMojo();
        view.bonusReward = conf.getBonusReward();
        view.channel = conf.getChannel();
        return view;
    }

    private ViewAccumulateWebItem transformToViewItem(AccumulateWebItemConf conf) {
        ViewAccumulateWebItem view = new ViewAccumulateWebItem();
        view.gid = conf.getGid();
        view.level = conf.getLevel();
        view.icon = conf.getIcon();
        view.name = conf.getName();
        view.quality = conf.getQuality();
        view.count = conf.getCount();
        return view;
    }
}
