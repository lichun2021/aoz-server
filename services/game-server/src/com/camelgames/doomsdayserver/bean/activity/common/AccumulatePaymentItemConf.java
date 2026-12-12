package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;

import org.dom4j.Element;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.google.common.collect.Lists;

public class AccumulatePaymentItemConf {

    protected ActivityBaseConf base;
    //protected Reward baseReward;
    protected int proportion;
    //protected int maxRewardItemCount;

    protected List<Reward> rewardList;
    protected List<Integer> maxRewardItemCountList;
    protected List<String> pageIconList;
    //    protected String pageIcon;

    public AccumulatePaymentItemConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        Element root = base.getXml().getRootElement().element("base_data");
        Row row = new Row((Element) root.elements().get(0));

        List<String> baseRewardStrList = getRowListStr(row, "item");
        List<String> maxCountStrList = getRowListStr(row, "limit_max");
        Assertion.isTrue(baseRewardStrList.size() == maxCountStrList.size(), "parse accumulate payment item conf error! reward & maxcount size not match!id={}",
                this.base.getId());

        rewardList = Lists.newArrayList();
        maxRewardItemCountList = Lists.newArrayList();
        for (String rewardStr : baseRewardStrList) {
            List<Reward> rewards = ConfUtil.parseRewardStr(rewardStr);
            Assertion.isTrue(rewards != null && rewards.size() == 1, "parse accumulate payment item conf error! id={}, itemstr={}", baseConf.getId(),
                    rewardStr);
            rewardList.add(rewards.get(0));
        }

        for (String countStr : maxCountStrList) {
            maxRewardItemCountList.add(Integer.parseInt(countStr));
        }

        proportion = row.getInt("proportion");
        parsePageIcon(base.getXml().getRootElement().element("base_image"));
    }

    /**
     * 获取prefix开头的序列的字符串，例如prefix1, prefix2, ....
     * 
     * @param row
     * @param prefix
     * @return
     */
    private List<String> getRowListStr(Row row, String prefix) {
        List<String> result = Lists.newArrayList();
        String firstStr = row.getString(prefix + "1", null);
        if (firstStr == null) {
            firstStr = row.getString(prefix, null);
        }
        Assertion.isTrue(firstStr != null, "can not find config!!!! prefix=" + prefix + ", baseConfid=" + this.base.getId());
        result.add(firstStr);
        for (int index = 2;; index++) {
            String str = row.getString(prefix + new Integer(index).toString(), null);
            if (str == null) {
                break;
            } else {
                result.add(str);
            }
        }
        return result;
    }

    private void parsePageIcon(Element root) {
        List<Element> childElements = root.elements();
        if (childElements.size() > 0) {
            Row row = new Row(childElements.get(0));
            pageIconList = getRowListStr(row, "page_icon");
        }
    }

    public int getProportion() {
        return proportion;
    }

    public long getId() {
        return base.getId();
    }

    public ActivityBaseConf getBase() {
        return base;
    }

    public int getActivityEndViewTime() {
        return base.getEndTime() + base.getEndviewTime();
    }

    /**
     * @param index
     *            领取道具的索引
     * 
     * @param totalRewardCount
     *            总共可以领取奖励的份数
     * 
     * @param totalTakeRewardCount
     *            总的已经领取奖励的份数
     * 
     * @param indexTakeRewardCount
     *            对应索引已经领取的奖励的份数
     * 
     * @return 可以领取的道具的数量
     */
    public int getCanTakeRewardItemCount(int index, int totalRewardCount, int totalTakeRewardCount, int indexTakeRewardCount) {
        int itemCount = (totalRewardCount - totalTakeRewardCount) * this.rewardList.get(index).getCount();
        itemCount = Math.min(itemCount, this.maxRewardItemCountList.get(index) - indexTakeRewardCount * this.rewardList.get(index).getCount());
        return itemCount > 0 ? itemCount : 0;
    }

    public List<String> getPageIconList() {
        return pageIconList;
    }

    public int getRewardSize() {
        return this.rewardList.size();
    }

    public int getMaxRewardItemCount(int index) {
        return maxRewardItemCountList.get(index);
    }

    public List<Integer> getMaxRewardItemCountList() {
        return maxRewardItemCountList;
    }

    public Reward getBaseReward(int index) {
        return rewardList.get(index);
    }

}

