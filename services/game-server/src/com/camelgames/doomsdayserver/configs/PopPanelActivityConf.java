package com.camelgames.doomsdayserver.configs;

import java.util.List;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.activity.common.PopPanelActivityManager;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.google.common.collect.Lists;

public class PopPanelActivityConf extends CommonActivityConf {
    
    private List<PopPanelConf> popPanelConfList = Lists.newArrayList();
    
    @Override
    public void init() {
        Element root = base.getXml().getRootElement().element("base_image");
        if (root == null) {
            return;
        }
        @SuppressWarnings("unchecked")
        List<Element> elements = root.elements();
        List<PopPanelConf> confList = Lists.newArrayList();
        for (Element e : elements) {
            Row row = new Row(e);
            confList.add(new PopPanelConf(row));
        }
        popPanelConfList = confList;
    }
    
    public List<PopPanelConf> getPopPanelConfList() {
        return popPanelConfList;
    }

    @Override
    public ActivityExhibitionItem toExhibitonItem(long userId) {
        if (isViewValid(userId)) {
            return super.toExhibitonItem(userId);
        }
        return null;
    }
    
    // 线上目前的活动没有展示大厅的配置，要考虑一下代码更新后会不会报错
    // 客户端完成后让运营在1服配一个线上的配置，看看会不会报错
    public boolean isViewValid(long userId) {
        WorldUser worldUser = WorldUserManager.getInstance().getUserRead(userId);
        if (worldUser == null) {
            return false;
        }
        PopPanelActivityConf conf = PopPanelActivityManager.instance.getActConfById(base.getId());
        if (conf == null || !conf.getBase().isValid() || conf.getPopPanelConfList().isEmpty()) {
            return false;
        }
        // 目前配置里只有一条，取第一个即可
        if (worldUser.getCityLevel() + 1 < conf.getPopPanelConfList().get(0).getLevel()) {
            return false;
        }
        // 兼容老配置
        boolean confValid = base.getl10nMap("3") != null && StringUtils.isNotBlank(base.getIcon());
        return confValid;
    }
    
}
