package com.camelgames.slg.gmtools.service.activity;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Document;
import org.dom4j.Element;

import com.camelgames.slg.gmtools.bean.Reward;
import com.camelgames.slg.gmtools.bean.Activity.ActivityAllInfo;
import com.camelgames.slg.gmtools.bean.Activity.ActivityInfo;
import com.camelgames.slg.gmtools.configs.ConfUtil;
import com.camelgames.slg.gmtools.configs.RewardUtils;
import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.slg.gmtools.service.ActivityService;
import com.camelgames.superkingserver.configs.Row;
import com.camelgames.superkingserver.configs.Sheet;
import com.camelgames.tools.JsonUtils;

import commontools.XMLUtil;

public class ActivityItmebaseChecker implements ActivityChecker {
    @Override
    public void check(int groupId, ActivityInfo activity, Document document) throws Exception {
        checkItemInOldActId(groupId, activity.id, activity.type, document);
       
    }

    public void checkItemInOldActId(int groupId, int actId, int type, Document document) throws Exception {
        // itemLotto,itemExchange,Consume,Laba,turntable
        // ,itemHiddenPoolLotto,Treasure
        List<ActivityAllInfo> list = ActivityService.instance.getActivityItemValidActReaderData(groupId, new int[] { 1012, 1013, 1015, 1022, 1026, 1040, 1041 }, 0);

        List<Integer> newGids = getItemGids(type, document);
        LoggerService.debug("check act gid start,type=" + type + " new gid=" + JsonUtils.toString(newGids));
        List<String> oldActivityExistList = new ArrayList<String>();
        for (ActivityAllInfo info : list) {
            if (info.actInfo.id == actId) {
                continue;
            }
            List<Integer> oldGids = null;
            try {
                oldGids = getItemGids(info.actInfo.type, XMLUtil.parseStringToDocument(info.xmlData));
                LoggerService.debug("check act id=" + info.actInfo.id + " type=" + info.actInfo.type + " old gids=" + JsonUtils.toString(oldGids));
            } catch (Exception e) {
                LoggerService.logError("check act error1 id=" + info.actInfo.id + " type=" + info.actInfo.type + " old gids", e);
                throw new Exception("check act id=" + info.actInfo.id + " type=" + info.actInfo.type + " old gids error:" + e.getMessage());
            }

            for (Integer v : newGids) {
                if (oldGids.contains(v)) {
                    LoggerService.debug("check act id=" + info.actInfo.id + " type=" + info.actInfo.type + " error");
                   // throw new Exception("active item gid " + v + "  has been used by old activity " + info.actInfo.id);
                    oldActivityExistList.add("active item gid " + v + "  has been used by old activity " + info.actInfo.id);
                }
            }
        }
        if(oldActivityExistList.size()>0){
            throw new Exception(JsonUtils.toString(oldActivityExistList));
        }

    }

    public boolean isUsedItemGid(List<Integer> newActGids, List<Integer> oldGids) {
        boolean isUse = false;
        for (Integer v : newActGids) {
            if (oldGids.contains(v)) {
                isUse = true;
            }
        }
        return isUse;

    }

    public List<Integer> getItemGids(int type, Document document) throws Exception {
        switch (type) {
        case 1012:
            return getLottoItem(document);
        case 1013:
            return getExchangeItem(document);
        case 1015:
            return getTurntableItem(document);
        case 1022:
            return getConsumeItem(document);
        case 1026:
            return getLabaItem(document);
        case 1040:
            return getTreasureItem(document);
        case 1041:
            return getLottoItem(document);

        default:
            return new ArrayList<Integer>();

        }

    }

    public List<Integer> getConsumeItem(Document document) {
        List<Integer> gids = new ArrayList<Integer>();

        Element root = document.getRootElement().element("draw");
        ;
        if (root == null) {
            LoggerService.logError("parse xml data to Sheet root is null", new Object[] {});
            return gids;
        }
        Sheet sheet = null;
        try {
            sheet = Sheet.create(root);

        } catch (Exception e) {
            LoggerService.logError("parse xml data to Sheet error ,xml:" + document.asXML(), e);
            return gids;
        }
        if (sheet.getRows().size() > 0) {
            Row row = sheet.getRows().get(0);
            Reward reward = RewardUtils.from(row.getCellByName("Item").getString()).get(0);
            gids.add(reward.getId());
        }
        return gids;
    }

    public List<Integer> getExchangeItem(Document document) {
        List<Integer> gids = new ArrayList<Integer>();
        Element root = document.getRootElement().element("exchange");
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            for (int i = 1; i <= 4; i++) {
                String stuffId = row.getCellByName("StuffID" + i).getString();
                if (!StringUtils.isEmpty(stuffId)) {
                    List<Reward> rewards = ConfUtil.parseRewardStr(stuffId);
                    if (rewards.size() > 0) {
                        if (isActivityItem(rewards.get(0).getId()) && !gids.contains(rewards.get(0).getId())) {
                            gids.add(rewards.get(0).getId());
                        }
                    }

                }
            }
        }
        return gids;
    }

    public List<Integer> getLottoItem(Document document) throws Exception {
        List<Integer> gids = new ArrayList<Integer>();
        Element root = document.getRootElement().element("lotto");
        if (root == null) {
            throw new Exception("the activity conf document not match");
        }
        @SuppressWarnings("unchecked")
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            int gid = row.getCellByName("Gid").getInt();
            if (!gids.contains(gid)) {
                gids.add(gid);
            }
        }
        return gids;
    }

    public List<Integer> getLabaItem(Document document) {
        List<Integer> gids = new ArrayList<Integer>();
        Element root = document.getRootElement().element("param");
        Element paramElement = (Element) root.elements().get(0);
        Row row = new Row(paramElement);
        int gid = row.getCellByName("gid").getInt();
        gids.add(gid);
        return gids;
    }

    public List<Integer> getTurntableItem(Document document) {
        List<Integer> gids = new ArrayList<Integer>();
        Element root = document.getRootElement().element("Need");
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            String needId = row.getCellByName("ID").getString();
            if (StringUtils.isEmpty(needId))
                continue;

            Reward need = null;
            String keyStr = row.getCellByName("Gid").getString();
            if (!StringUtils.isEmpty(keyStr.trim())) {
                String[] rs = keyStr.trim().split(",");
                int gid = Integer.parseInt(rs[0]);
                gids.add(gid);
            }

        }
        return gids;
    }

    public List<Integer> getTreasureItem(Document document) {
        List<Integer> gids = new ArrayList<Integer>();
        Element root = document.getRootElement().element("constants");
        if (root != null) {
            List<Element> childElements = root.elements();
            for (Element child : childElements) {
                Row row = new Row(child);
                Integer expireGid = row.getCellByName("expireGids").getInt(0);
                if (expireGid > 0) {
                    gids.add(expireGid);
                }
            }
        }
        return gids;
    }

       
    public static boolean isActivityItem(int gid) {
        if ((gid >> 24) == 4 && ((gid >> 16) & 0xff) == 6) {
            return true;
        }
        return false;
    }

    public static void main(String[] args) {
        System.out.print(isActivityItem(67502129));
    }

}
