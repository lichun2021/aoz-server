package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.List;

import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.GameEnums.AlliRaceWarStatus;
import com.camelgames.doomsdayserver.GameEnums.ChampionStatus;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.configs.Cell;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.race.AlliVsDataManager;
import com.camelgames.doomsdayserver.race.bean.AlliVs;
import com.camelgames.doomsdayserver.utils.RewardUtil;
import com.camelgames.tools.Time;
import com.google.common.collect.Lists;

public class AlliVsActivityConf {

    protected ActivityBaseConf base;
    protected int warIndex;
    protected int warGroup;

    public AlliVsActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        this.parseVariables();
    }

    private void parseVariables() {
        Element root = base.getXml().getRootElement().element("variables");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            Row row = new Row(child);
            Cell ncell = row.getCellByName("name");
            Cell vcell = row.getCellByName("value");
            if (ncell != Cell.Null && vcell != Cell.Null) {
                if (ncell.getString().equals("warIndex")) {
                    warIndex = vcell.getInt();
                } else if (ncell.getString().equals("warGroup")) {
                    warGroup = vcell.getInt();
                }
            }
        }
    }

    public long getId() {
        return this.base.getId();
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public ActivityBaseConf getBase() {
        return this.base;
    }

    public class AlliVsActivityRewardConf {
        int top;
        List<Integer> reward1List = Lists.newArrayList();

        public void init(Row row) {
            top = ConfUtil.getDataLevel(row.getCellByName("top").getInt());
            reward1List = GameUtility.convertStringToList(row.getCellByName("reward1").getString().replaceAll(";", ","), Integer.class);
        }

        public List<Reward> getReward1List() {
            List<Reward> list = Lists.newArrayList();
            for (int i = 0; i < reward1List.size(); i += 3) {
                list.add(new Reward(reward1List.get(i), ConfUtil.getDataLevel(reward1List.get(i + 1)), reward1List.get(i + 2)));
            }
            return RewardUtil.combine(list);
        }
    }

    public ActivityExhibitionItem toExhibitonItem(GameLanguage language) {
        AlliVs war = AlliVsDataManager.instance.getAllivsMap().get(this.base.getId());
        if (war == null || war.getApplyTime() >= Time.nowLong() || war.getStage() == AlliRaceWarStatus.Cancel)
            return null;
        ActivityExhibitionItem item = this.base.toExhibitonItem(language);
        if (item == null || this.base.getEndTime() * Time.Second <= Time.nowLong())
            return null;
        long endTime = 0l;
        item.vsMinServer = war.minServer();
        item.vsMaxServer = war.maxServer();
        switch (war.getStage()) {
        case Apply:
            item.vsStatus = ChampionStatus.champion_statu_1.id();
            endTime = war.getFight32Time();
            break;
        case Fight32:
            item.vsStatus = ChampionStatus.champion_statu_2.id();
            endTime = war.getFight32Time() + AlliVs.FightDuration;
            break;
        case Prepare16:
            item.vsStatus = ChampionStatus.champion_statu_3.id();
            endTime = war.getFight16Time() + AlliVs.FightDuration;
            break;
        case Fight16:
            item.vsStatus = ChampionStatus.champion_statu_3.id();
            endTime = war.getFight16Time() + AlliVs.FightDuration;
            break;
        case Prepare8:
            item.vsStatus = ChampionStatus.champion_statu_4.id();
            endTime = war.getFight8Time() + AlliVs.FightDuration;
            break;
        case Fight8:
            item.vsStatus = ChampionStatus.champion_statu_4.id();
            endTime = war.getFight8Time() + AlliVs.FightDuration;
            break;
        case Prepare4:
            item.vsStatus = ChampionStatus.champion_statu_5.id();
            endTime = war.getFight4Time() + AlliVs.FightDuration;
            break;
        case Fight4:
            item.vsStatus = ChampionStatus.champion_statu_5.id();
            endTime = war.getFight4Time() + AlliVs.FightDuration;
            break;
        case Prepare2:
            item.vsStatus = ChampionStatus.champion_statu_6.id();
            endTime = war.getFight2Time() + AlliVs.FightDuration;
            break;
        case Fight2:
            item.vsStatus = ChampionStatus.champion_statu_6.id();
            endTime = war.getFight2Time() + AlliVs.FightDuration;
            break;
        case Prepare1:
            item.vsStatus = ChampionStatus.champion_statu_7.id();
            endTime = war.getFight1Time() + AlliVs.FightDuration;
            break;
        case Fight1:
            item.vsStatus = ChampionStatus.champion_statu_7.id();
            endTime = war.getFight1Time() + AlliVs.FightDuration;
            break;
        case Finished:
            item.vsStatus = ChampionStatus.champion_statu_8.id();
            item.vsWinner = war.getWinStr();
            endTime = war.getFight1Time();
            break;
        default:
            break;
        }
        item.vsTimes = war.getWarIndex();
        item.startTime = (int) (war.getApplyTime() / Time.Second);
        item.endTime = (int) (endTime / Time.Second);
        return item;
    }

    public int getWarIndex() {
        return warIndex;
    }

    public int getWarGroup() {
        return warGroup;
    }

}
