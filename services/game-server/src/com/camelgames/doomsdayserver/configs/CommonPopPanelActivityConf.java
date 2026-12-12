package com.camelgames.doomsdayserver.configs;

import com.camelgames.IdEnum;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameEnums.PanelType;
import com.camelgames.doomsdayserver.bean.activity.common.CommonActivityConf;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCommonPopPanel;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewCommonPopPanelItem;
import com.camelgames.doomsdayserver.world.WorldUser;
import com.camelgames.doomsdayserver.world.WorldUserManager;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;
import org.apache.commons.lang.StringUtils;

import java.util.List;

public class CommonPopPanelActivityConf extends CommonActivityConf {

    // 背景图等通用配置
    private static final String idx_base_image = "base_image";
    // 常量
    private static final String idx_constant = "constant";
    // 弹板列表
    private static final String idx_panel = "panel_list";

    private PanelType type;
    private String baseRes1;
    private String baseRes2;
    private String baseRes3;
    private int hide;
    private int resType;

    private int cityLevelLimit;
    private int levelLimit;
    // 弹出天数
    private int dayCount;
    // 每天弹出次数
    private int times;

    private String res1;
    private String res2;

    private List<PanelInfoConf> panelInfoConfs;

    @Override
    public void init() {
        parseBaseImage();
        parseConstant();
        parsePanel();
    }

    private void parseBaseImage() {
        elements(idx_base_image).forEach(e -> {
            Row row = new Row(e);
            this.type = IdEnum.get(PanelType.class, row.getInt("type"));
            this.hide = row.getInt("hide", 0);
            this.resType = row.getInt("resType", 0);
            this.baseRes1 = row.getString("res1", "");
            this.baseRes2 = row.getString("res2", "");
            this.baseRes3 = row.getString("res3", "");
        });
    }

    private void parseConstant() {
        elements(idx_constant).forEach(e -> {
            Row row = new Row(e);
            this.cityLevelLimit = row.getInt("level", 0);
            this.levelLimit = row.getInt("level2", 0);
            this.dayCount = row.getInt("day_count", 0);
            this.times = row.getInt("times", 1);
            this.res1 = row.getString("res1", "");
            this.res2 = row.getString("res2", "");
        });
    }

    private void parsePanel() {
        List<PanelInfoConf> infoConfs = Lists.newArrayList();
        elements(idx_panel).forEach(e -> {
            Row row = new Row(e);
            infoConfs.add(new PanelInfoConf(row));
        });
        this.panelInfoConfs = infoConfs;
    }

    public PanelType getType() {
        return type;
    }

    public String getBaseRes1() {
        return baseRes1;
    }

    public String getBaseRes2() {
        return baseRes2;
    }

    public String getBaseRes3() {
        return baseRes3;
    }

    public int getHide() {
        return hide;
    }

    public int getResType() {
        return resType;
    }

    public int getCityLevelLimit() {
        return cityLevelLimit;
    }

    public int getLevelLimit() {
        return levelLimit;
    }

    public int getDayCount() {
        return dayCount;
    }

    public int getTimes() {
        return times;
    }

    public String getRes1() {
        return res1;
    }

    public String getRes2() {
        return res2;
    }

    public List<PanelInfoConf> getPanelInfoConfs() {
        return panelInfoConfs;
    }

    public boolean isViewValid(long id) {
        WorldUser user = WorldUserManager.getInstance().getUserRead(id);
        return user != null && user.getCityLevel() + 1 >= cityLevelLimit;
    }

    public ViewCommonPopPanel toView(GameLanguage language) {
        ViewCommonPopPanel view = new ViewCommonPopPanel();
        view.type = getType().id();
        switch (getType()) {
            case City: {
                view.items = fillPanelItemView(getType(), language);
                view.packEntranceLevel = getLevelLimit();
                break;
            }
            case Celebration:
            case HeroSkin: {
                view.items = fillPanelItemView(getType(), language);
                break;
            }
        }
        return view;
    }

    private List<ViewCommonPopPanelItem> fillPanelItemView(PanelType type, GameLanguage language) {
        List<ViewCommonPopPanelItem> items = Lists.newArrayList();
        for (CommonPopPanelActivityConf.PanelInfoConf panelInfoConf : getPanelInfoConfs()) {
            ViewCommonPopPanelItem item = new ViewCommonPopPanelItem();
            item.id = panelInfoConf.getId();
            item.skinId = panelInfoConf.getSkinId();
            item.res1 = panelInfoConf.getRes1();
            switch (type) {
                case City:
                case Celebration:
                case HeroSkin: {
                    item.text1 = getBase().getl10nText(item.id.toString(), language);
                    break;
                }
            }
            item.jumpType = panelInfoConf.getJumpType();
            item.jump = panelInfoConf.getJump();
            item.startTime = (int) (panelInfoConf.getTime1() / Time.Second);
            item.endTime = (int) (panelInfoConf.getTime2() / Time.Second);
            items.add(item);
        }
        return items;
    }

    public class PanelInfoConf {

        private final int id;
        private final int skinId;
        private final String res1;
        private final String res2;
        private final String res3;
        private final int jumpType;
        private final int jump;
        private final long time1;
        private final long time2;

        public PanelInfoConf(Row row) {
            this.id = row.getInt("id", 0);
            this.skinId = row.getInt("skinId", 0);
            this.res1 = row.getString("res1", "");
            this.res2 = row.getString("res2", "");
            this.res3 = row.getString("res3", "");
            this.jumpType = row.getInt("jump_type", 0);
            this.jump = row.getInt("jump", 0);
            String startTime = row.getString("time1");
            if (StringUtils.isNotBlank(startTime)) {
                this.time1 = Time.getDateTime1(startTime);
            } else {
                this.time1 = 0;
            }
            String endTime = row.getString("time2");
            if (StringUtils.isNotBlank(endTime)) {
                this.time2 = Time.getDateTime1(endTime);
            } else {
                this.time2 = 0;
            }
        }

        public int getId() {
            return id;
        }

        public int getSkinId() {
            return skinId;
        }

        public String getRes1() {
            return res1;
        }

        public String getRes2() {
            return res2;
        }

        public String getRes3() {
            return res3;
        }

        public int getJumpType() {
            return jumpType;
        }

        public int getJump() {
            return jump;
        }

        public long getTime1() {
            return time1;
        }

        public long getTime2() {
            return time2;
        }

        @Override
        public String toString() {
            return "PanelInfoConf{" +
                    "id=" + id +
                    ", skinId='" + skinId +'\'' +
                    ", res1='" + res1 + '\'' +
                    ", res2='" + res2 + '\'' +
                    ", res3='" + res3 + '\'' +
                    ", jumpType=" + jumpType +
                    ", jump=" + jump +
                    ", time1=" + time1 +
                    ", time2=" + time2 +
                    '}';
        }
    }

}
