package com.camelgames.doomsdayserver.bean.activity.item;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.user.UserExchangeItemActivity;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.GlobalType;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ExchangeActivityDataMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ExchangeActivityMessage;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ExchangeJumpConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ItemActivityMessage;
import com.camelgames.doomsdayserver.service.LoggerService;
import com.camelgames.doomsdayserver.service.activity.ActivityConfManager;
import com.camelgames.doomsdayserver.service.activity.ActivityService;
import com.camelgames.doomsdayserver.world.WorldUser;

public class ItemExchangeActivityConf extends ItemActivityConf {
    protected List<Exchange> exchanges = new ArrayList<Exchange>();
    protected List<ExchangeJumpConf> jumpConfs = new ArrayList<>();

    public void init() {
        Element root = base.getXml().getRootElement().element("exchange");
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            Exchange exchange = new Exchange(row);
            if (exchange.product != null && exchange.targets.size() > 0) {
                exchanges.add(exchange);
            }
        }

        initJumpConfs();
    }

    private void initJumpConfs() {
        try {
            List<ExchangeJumpConf> confs = new ArrayList<>();
            Element root = base.getXml().getRootElement().element("jump_conf");
            if (root != null) {
                @SuppressWarnings("unchecked")
                List<Element> childElements = root.elements();
                for (Element child : childElements) {
                    Row row = new Row(child);
                    ExchangeJumpConf conf = new ExchangeJumpConf(row);
                    confs.add(conf);
                }
            }
            this.jumpConfs = confs;
        } catch (Exception e) {
            LoggerService.error("parse exchange jump conf error!", e);
            jumpConfs = new ArrayList<>();
        }
    }

    public class Exchange {
        public int id;
        public Reward product;
        public List<Reward> targets;
        private List<Integer> exchangeGids = new ArrayList<Integer>();
        public int buyLimit = 0;

        public Exchange(Row row) {
            id = row.getCellByName("ID").getInt();
            if (!StringUtils.isEmpty(row.getCellByName("ProductID").getString())) {
                List<Reward> rewards = ConfUtil.parseRewardStr(row.getCellByName("ProductID").getString());
                if (rewards.size() > 0) {
                    product = rewards.get(0);
                }
            }
            targets = new ArrayList<Reward>();
            for (int i = 1; i <= 4; i++) {
                String stuffId = row.getCellByName("StuffID" + i).getString();
                if (!StringUtils.isEmpty(stuffId)) {
                    List<Reward> rewards = ConfUtil.parseRewardStr(stuffId);
                    if (rewards.size() > 0) {
                        targets.add(rewards.get(0));
                        if (GlobalType.isActivityItem(rewards.get(0).getId()) && !exchangeGids.contains(rewards.get(0).getId())) {
                            exchangeGids.add(rewards.get(0).getId());
                        }
                    }

                }
            }

            if (!StringUtils.isEmpty(row.getCellByName("Buy_Limit").getString())) {
                buyLimit = row.getCellByName("Buy_Limit").getInt(0);
            }
        }

        public List<Reward> getExchangeTargets() {
            List<Reward> rewards = new ArrayList<Reward>();
            for (Reward prob : targets) {
                rewards.add(new Reward(prob.getId(), prob.getLevel(), prob.getCount()));
            }
            return rewards;
        }

        public ExchangeActivityDataMessage getMessage() {
            ExchangeActivityDataMessage message = new ExchangeActivityDataMessage();
            message.id = id;
            message.product = product;
            message.rewards.addAll(getExchangeTargets());
            message.limit = this.buyLimit;
            return message;
        }

        public List<Integer> getExchangeGids() {
            return exchangeGids;
        }

    }

    public Exchange getExchange(int exchangeId) {
        for (Exchange exchange : exchanges) {
            if (exchange.id == exchangeId) {
                return exchange;
            }

        }
        return null;
    }

    public boolean isExchangeItme(int gid) {
        for (Exchange exchange : exchanges) {
            if (exchange.exchangeGids.contains(gid)) {
                return true;
            }
        }
        return false;
    }

    public ItemActivityMessage toMessage(WorldUser user) {
        ExchangeActivityMessage message = new ExchangeActivityMessage();
        message.id = base.getId();
        message.type = base.getType().id();

        message.title = base.getTitle(user.getLanguage());
        message.desc = base.getDesc(user.getLanguage());
        message.startTime = base.getBeginTime();
        message.endTime = base.getEndTime();
        message.background = base.getBackGround();
        message.icon = base.getIcon();
        message.weight = ActivityConfManager.instance.getActivityWeight(base.getType().id());

        UserExchangeItemActivity exchangeActivityItem = ActivityService.instance.getUserActivityByActivityId(UserExchangeItemActivity.class, user.getId(), this.getId());
        for (Exchange exchange : exchanges) {
            ExchangeActivityDataMessage subMessage = exchange.getMessage();
            if (exchangeActivityItem != null) {
                subMessage.count = exchangeActivityItem.getExchangeCount((int) exchange.id);
            } else {
                subMessage.count = 0;
            }

            message.data.add(subMessage);
        }

        for (ExchangeJumpConf conf : this.jumpConfs) {
            message.jumpConfs.add(conf.toMessage(this.getBase().getl10nText(String.valueOf(conf.id), user.getLanguage())));
        }
        return message;
    }

    @Override
    public List<Integer> getAllActivityItemIds() {
        List<Integer> result = new ArrayList<Integer>();
        for (Exchange exchange : this.exchanges) {
            result.addAll(exchange.getExchangeGids());
        }
        return result;
    }

}
