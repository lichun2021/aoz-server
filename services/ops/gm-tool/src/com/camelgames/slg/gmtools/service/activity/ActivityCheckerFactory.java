package com.camelgames.slg.gmtools.service.activity;

import org.dom4j.Document;
import org.dom4j.Element;

import com.camelgames.slg.gmtools.log.LoggerService;
import com.camelgames.superkingserver.configs.Sheet;
import commontools.XMLUtil;

public class ActivityCheckerFactory {
    public static ActivityChecker getChecker(int type) {
        switch (type) {
        case 1002: // 大循环活动
            return new CycleGroupActivityChecher();
        case 1003: // 支付活动
            return new PaymentActivityChecker();
        case 1004: // 资源田产产出增益
            return new CityMineAddActivityChecker();
        case 1005: // 矿点采集产出增益
            return new MapMineAddActivityChecker();
        case 1006: // 打怪经验增益
            return new KillMonsterAddActivityChecker();
        case 1007: // 资源田收获额外产出
            return new CityMineExtraActivityChecker();
        case 1008: // 矿点采集额外产出
            return new MapMineExtraActivityChecker();
        case 1009: // 打怪额外掉落
            return new KillMonsterExtraActivityChecker();
        case 1010: // 累计充值
            return null;
        case 1011: // 联盟boss
            return null;
        case 1012: // 道具抽奖
            return new ItemLotteryActivityChecker();
        case 1013: // 道具兑换
             return new ItemExchangeActivityChecker();
        case 1014: // 邀请活动
            return null;
        case 1015: // 转盘活动
            return new TurntableActivityChecker();
        case 1016: // 世界boss
            return new TurntableActivityChecker();
        case 1017: // 文本活动
            return null;
        case 1018: // 远古遗迹额外掉落
            return new RuinsExtraActivityChecker();
        case 1019: // 远古遗迹额外掉落
            return new LoginRewardActivityChecker();
        case 1022: // Consume
            return new ConsumeActivityChecker();
        case 1026: // Laba
            return new LabaActivityChecker();
        case 1040: // Laba
            return new TreasureActivityChecker();
        case 1041: // Laba
            return new ItemHiddenPoolLottoActivityChecker();
        case 1045://资源干预
            return new ResourceInterventionChecker();
        default:
            return null;
        }

    }

    public static Sheet getSheetFromXMLString(String xmlData) {
        Document oldDocument = XMLUtil.parseStringToDocument(xmlData);
        Element root = oldDocument.getRootElement();
        if (root == null) {
            LoggerService.logError("parse xml data to Sheet root is null", new Object[] {});
            return null;
        }

        try {
            Sheet sheet = Sheet.create(root);
            return sheet;
        } catch (Exception e) {
            LoggerService.logError("parse xml data to Sheet error ,xml:" + xmlData, e);
            return null;
        }

    }
}
