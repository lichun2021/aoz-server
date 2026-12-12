package com.camelgames.slg.gmtools.service.activity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Document;
import org.dom4j.Element;

import com.camelgames.slg.gmtools.bean.Activity.ActivityAllInfo;
import com.camelgames.slg.gmtools.bean.Activity.ActivityInfo;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.ActivityService;
import com.camelgames.superkingserver.configs.Row;
import com.camelgames.superkingserver.configs.Sheet;
import com.camelgames.tools.JsonUtils;
import commontools.XMLUtil;

public class PaymentActivityChecker implements ActivityChecker {

    @Override
    public void check(int workingGroupId, ActivityInfo activity, Document document) throws Exception {
        List<PaymentConf> newPackageList = getPaymentConfList(-1, document, true);

        List<ActivityAllInfo> list = ActivityService.instance.getActivityItemValidActReaderData(workingGroupId, new int[] { 1003 },
                new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").parse("2017-06-22 00:00:00").getTime());
       
        List<Integer> newGids = new ArrayList<Integer>();
        for (PaymentConf nconf : newPackageList) {
            if(nconf.getCycleActSubTaskId()>0){
                continue;
            }
            if (!newGids.contains(nconf.gid)) {                
                newGids.add(nconf.gid);
            }
        }
        for (ActivityAllInfo oldActivityInfo : list) {
            if (oldActivityInfo.actInfo.id == activity.id) {
                continue;
            }
          
            Document oldDocument = XMLUtil.parseStringToDocument(oldActivityInfo.xmlData);
            List<Integer> oldGids = new ArrayList<Integer>();
            List<PaymentConf> oldPackageList = getPaymentConfList(oldActivityInfo.actInfo.id, oldDocument, false);
            for (PaymentConf oconf : oldPackageList) {
                if(oconf.getCycleActSubTaskId()>0){
                    continue;
                }
                if (!oldGids.contains(oconf.gid)) {
                    oldGids.add(oconf.gid);
                }

            }
            LoggerService.debug("check payment conf id=" + oldActivityInfo.actInfo.id + " start new gids=" + JsonUtils.toString(newGids)+" old gids="+JsonUtils.toString(oldGids));
            for (Integer newGid:newGids) {              
                    if (oldGids.contains(newGid)) {
                        LoggerService.debug("check payment conf error, activity gid is exist, actid=" + oldActivityInfo.actInfo.id + " new gid=" +newGid );
                        throw new Exception("activity gid is exist, gid=" + newGid + " old activity=" + oldActivityInfo.actInfo.id);
                    } 
            }
            LoggerService.debug("check payment conf id=" + oldActivityInfo.actInfo.id + " package pass, old act=" + oldActivityInfo.actInfo.id);


        }
    }

    private List<PaymentConf> getPaymentConfList(int actId, Document document, boolean check) throws Exception {

        List<PaymentConf> confList = new ArrayList<PaymentConf>();
        Element root = document.getRootElement().element("packs");
        Sheet sheet = null;
        try {
            sheet = Sheet.create(root);
        } catch (Exception e) {

            throw new Exception("parse packs act=" + actId + " error:" + e.getMessage(), e);
        }

        for (Row row : sheet.rows) {
            if (StringUtils.isEmpty(row.getCellByName("gid").getString())) {
                continue;
            }
            PaymentConf confItem = new PaymentConf(row);
            if (confItem.getPaymentChannels().size() != confItem.getProductIds().size()) {
                throw new Exception("parse packs error: order =" + confItem.getOrder() + " channel size=" + confItem.getPaymentChannels().size() + " productIds=" + confItem.getProductIds().size());
            }
            for (PaymentConf ci : confList) {
                if (ci.getGid() == confItem.getGid() && ci.getOrder() == confItem.getOrder()) {
                    throw new Exception("parse packs error: row =" + confList.size() + " gid=" + ci.getGid() + "order=" + confItem.getOrder() + " is duplicate");

                }
            }
            // check castelLevel
            if (!StringUtils.isEmpty(confItem.castleLevel)) {
                String[] levels = confItem.castleLevel.split(",");
                for (String levelStr : levels) {
                    int level = 0;
                    try {
                        level = Integer.parseInt(levelStr);
                    } catch (Exception e) {
                        throw new Exception("parse packs error: order =" + confItem.getOrder() + " castleLevel not is number,values:confItem.castleLevel");
                    }
                    if (level < 1 || level > 35) {
                        throw new Exception("parse packs error: order =" + confItem.getOrder() + " castleLevel not is 1-30,values:confItem.castleLevel");

                    }
                }
            }

            if (check) {
                if (confItem.resourceLimit != null) {
                    if (confItem.resourceLimit.length < 4) {
                        throw new Exception("parse packs error: order =" + confItem.getOrder() + " resource limit size<4");
                    }

                    for (String value : confItem.resourceLimit) {
                        if (Integer.parseInt(value) > 10000000) {
                            throw new Exception("parse packs error: order =" + confItem.getOrder() + " resource limit value>10m");
                        }
                    }
                }

                if (confItem.buildingLevel != null) {
                    if (confItem.buildingLevel.length != 3) {
                        throw new Exception("parse packs error: order =" + confItem.getOrder() + " building level limit size !=3");
                    }
                    if (Integer.parseInt(confItem.buildingLevel[1]) < 1 || Integer.parseInt(confItem.buildingLevel[1]) > 30 || Integer.parseInt(confItem.buildingLevel[2]) < 1
                            || Integer.parseInt(confItem.buildingLevel[2]) > 30) {
                        throw new Exception("parse packs error: order =" + confItem.getOrder() + " building level limit level not in 1-30");
                    }

                }

                if (confItem.lastBuy != null) {
                    if (confItem.lastBuy.length != 3) {
                        throw new Exception("parse packs error: order =" + confItem.getOrder() + " last buy  limit size !=3");
                    }

                    if (Integer.parseInt(confItem.lastBuy[0]) < 0 || Integer.parseInt(confItem.lastBuy[0]) > 1) {
                        throw new Exception("parse packs error: order =" + confItem.getOrder() + " last buy value1 must by 0 or 1");
                    }
                    if (Integer.parseInt(confItem.lastBuy[1]) < 0 || Integer.parseInt(confItem.lastBuy[2]) < 0) {
                        throw new Exception("parse packs error: order =" + confItem.getOrder() + " last buy value2 and value3 >0");
                    }
                }

                if (!StringUtils.isEmpty(confItem.allianceRewardsPool)) {
                    checkRewardPools(confItem.getOrder(), confItem.allianceRewardsPool);
                }
            }
            confList.add(confItem);
        }
        return confList;
    }

    private void checkRewardPools(int order, String rewardPoolStr) throws Exception {

        if (StringUtils.isEmpty(rewardPoolStr.trim())) {
            return;
        }
        String[] rewardsP = rewardPoolStr.trim().split(";");
        int totalPoint = 0;
        for (String rewards : rewardsP) {
            if (StringUtils.isEmpty(rewards)) {
                continue;
            }
            String[] str = rewards.split(",");
            if (str.length == 3) {
                totalPoint = 10000;
            } else if (str.length % 4 == 0) {
                totalPoint = totalPoint + Integer.parseInt(str[3]);

            } else {
                throw new Exception("parse packs error: order =" + order + " alliance reward pool error: " + rewards);
            }

        }
        if (totalPoint != 10000) {
            // LoggerService.error("parse packs error: order =" + order +
            // " alliance reward pool error: the total point !=10000  ---"+rewardPoolStr+"----");
            throw new Exception("parse packs error: order =" + order + " alliance reward pool error: the total point !=10000  ---" + rewardPoolStr + "----");
        }

    }

    class PaymentConf {
        private int gid;
        private List<String> paymentChannels;
        private List<String> productIds;
        private float price;
        private int order;
        private String castleLevel;
        private String allianceRewardsPool;
        String[] resourceLimit;// 粮食,木材存量,石头.铁矿
        String[] buildingLevel;// gid,level1,level2
        String[] lastBuy;// 是否充值，最后一次充值天数，累计充值金额
        private int cycleActSubTaskId=0;
        public int getGid() {
            return gid;
        }

        public List<String> getPaymentChannels() {
            return paymentChannels;
        }

        public List<String> getProductIds() {
            return productIds;
        }

        public float getPrice() {
            return price;
        }

        public int getOrder() {
            return order;
        }

        public int getCycleActSubTaskId() {
            return cycleActSubTaskId;
        }

        public boolean isMatch(PaymentConf conf) {
            if (gid == conf.gid && order == conf.getOrder()) {
                return true;
            }
            return false;
        }

        public PaymentConf(Row row) {
            this.gid = row.getCellByName("gid").getInt();
            this.order = row.getCellByName("order").getInt();
            String channel = row.getCellByName("channel").getString();
            paymentChannels = new ArrayList<String>();
            if (!StringUtils.isEmpty(channel)) {
                String[] cs = channel.split(",");
                for (String s : cs) {
                    if (!StringUtils.isEmpty(s)) {
                        paymentChannels.add(s);
                    }
                }
            }

            String productId = row.getCellByName("productId").getString();
            productIds = new ArrayList<String>();
            if (!StringUtils.isEmpty(productId)) {
                String[] cs = productId.split(",");
                for (String s : cs) {
                    if (!StringUtils.isEmpty(s)) {
                        productIds.add(s);
                    }
                }
            }
            this.price = row.getCellByName("price").getFloat();
            this.castleLevel = row.getCellByName("CastleLevel").getString("");
            this.allianceRewardsPool = row.getCellByName("allianceRewardsPool").getString("");
            String resourceString = row.getCellByName("Resources").getString();

            if (!StringUtils.isEmpty(resourceString)) {
                resourceLimit = resourceString.trim().split(",");

            }

            String buildingLevelString = row.getCellByName("Building_Level").getString();
            if (!StringUtils.isEmpty(buildingLevelString)) {
                this.buildingLevel = buildingLevelString.trim().split(",");
            }

            String lastBuyString = row.getCellByName("Last_Buy").getString();
            if (!StringUtils.isEmpty(lastBuyString)) {
                this.lastBuy = lastBuyString.trim().split(",");

            }
            this.cycleActSubTaskId = row.getCellByName("CycleTask").getInt(0);
        }
    }

}
