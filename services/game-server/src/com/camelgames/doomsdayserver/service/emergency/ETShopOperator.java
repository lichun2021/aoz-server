package com.camelgames.doomsdayserver.service.emergency;

import com.camelgames.doomsdayserver.bean.activity.user.UserEmergencyTrainingMap;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.ETNodeConf;
import com.camelgames.doomsdayserver.configs.TrailShopConf;
import com.camelgames.doomsdayserver.configs.TrailShopConf.TrailShopGoods;
import com.camelgames.doomsdayserver.messagepack.messages.rpc.RPCETChallengeNode.Response;
import com.camelgames.doomsdayserver.messagepack.messages.view.emergency.ViewEmergencyShop;
import com.camelgames.doomsdayserver.service.EmergencyTrainingActivityService;

import java.util.List;

public class ETShopOperator extends EmergencyTrainingNodeOperator {

    @Override
    public void challengeNode(Response response) {
        ETNodeConf nodeConf = getNodeConf();
        TrailShopConf conf = ConfigManager.getInstance().getTrailShopConfMap().get(nodeConf.getDataGid());
        List<TrailShopGoods> goods = conf.randomShop();
        UserEmergencyTrainingMap map = EmergencyTrainingActivityService.instance.findMap(node.getUserId(), node.getActivityId());
        map.addShop(node.getStageId(), node.getNodeId(), goods);
        EmergencyTrainingActivityService.instance.update(map);
        ViewEmergencyShop shop = new ViewEmergencyShop();
        shop.stageId = node.getStageId();
        shop.nodeId = node.getNodeId();
        shop.goods = goods;
        response.shop = shop;
    }
}
