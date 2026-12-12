package com.camelgames.doomsdayserver.bean.activity.common;

import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Lists;
import org.dom4j.Element;

import java.util.List;

public class WebPaymentInvitationActivityConf extends CommonActivityConf {

    private List<InvitationConf> invitationConfs = Lists.newArrayList();
    private int point;

    @Override
    public void init() {
        parseInvitation();
        parseConstant();
    }

    private void parseInvitation() {
        Element root = base.getXml().getRootElement().element("task");
        if (root == null) return;

        List<Element> elements = root.elements();
        for (Element element : elements) {
            Row row = new Row(element);
            InvitationConf conf = new InvitationConf(row);
            invitationConfs.add(conf);
        }
    }

    private void parseConstant() {
        Element root = base.getXml().getRootElement().element("constant");
        if (root == null) return;

        List<Element> elements = root.elements();
        for (Element element : elements) {
            Row row = new Row(element);
            point = row.getInt("getpoint");
        }
    }

    public class InvitationConf {
        private int order;
        private int point;
        private List<Reward> bonusReward;

        public InvitationConf(Row row) {
            this.order = row.getInt("order");
            this.point = row.getInt("point");
            this.bonusReward = ConfUtil.parseRewardStr(row.getString("bonus_reward"));
        }

        public int getOrder() {
            return order;
        }

        public int getPoint() {
            return point;
        }

        public List<Reward> getBonusReward() {
            return bonusReward;
        }

    }

    public List<InvitationConf> getInvitationConfs() {
        return invitationConfs;
    }

    public int getPoint() {
        return point;
    }
}
