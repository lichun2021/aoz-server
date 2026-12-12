package com.camelgames.doomsdayserver.bean.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang.StringUtils;
import org.dom4j.Element;

import com.camelgames.doomsdayserver.GameEnums.ActivityStatus;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.bean.Reward;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserSurveyAnsAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserSurveyQueAct;
import com.camelgames.doomsdayserver.configs.ConfUtil;
import com.camelgames.doomsdayserver.configs.Row;
import com.camelgames.doomsdayserver.messagepack.messages.activity.ActivityExhibitionItem;
import com.camelgames.doomsdayserver.service.UserSurveyQueAnsService;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;

public class SurveyQueAnsActivityConf {

    protected ActivityBaseConf base;
    protected Map<Integer, SurveyConf> questConfs = Maps.newHashMap();
    protected List<SurveyRewardConf> rewardConfs = Lists.newArrayList();

    public SurveyQueAnsActivityConf(ActivityBaseConf baseConf) {
        this.base = baseConf;
        parseQuests();
        parseRewards();
    }

    private void parseQuests() {
        Element root = base.getXml().getRootElement().element("servey");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) { // parse quest
            SurveyConf conf = createSurveyConf(new Row(child));
            if (conf.isQuestion()) {
                this.questConfs.put(conf.getQuestId(), conf);
            }
        }
        for (Element child : childElements) { // parse answer
            SurveyConf conf = createSurveyConf(new Row(child));
            if (conf.isAnswer()) {
                SurveyConf questConf = this.questConfs.get(conf.getQuestId());
                if (questConf != null) {
                    questConf.addAnswer(conf);
                }
            }
        }
    }

    private void parseRewards() {
        Element root = base.getXml().getRootElement().element("reward");
        if (root == null)
            return;
        List<Element> childElements = root.elements();
        for (Element child : childElements) {
            SurveyRewardConf conf = new SurveyRewardConf();
            conf.init(new Row(child));
            rewardConfs.add(conf);
        }
    }

    public boolean isFinished() {
        return Time.nowInt() > this.base.getEndTime();
    }

    public boolean isStarted() {
        return Time.nowInt() > this.base.getBeginTime();
    }

    public long getId() {
        return this.base.getId();
    }

    public Map<Integer, SurveyConf> getQuestConfs() {
        return questConfs;
    }

    public List<SurveyRewardConf> getRewardConfs() {
        return rewardConfs;
    }

    public SurveyConf createSurveyConf(Row row) {
        SurveyConf conf = new SurveyConf();
        conf.questId = row.getCellByName("que_id").getInt();
        conf.questCate = row.getCellByName("ques_cate").getInt();
        conf.answerId = row.getCellByName("ans_id").getInt();
        conf.answerAdvice = row.getCellByName("ans_advice").getInt();
        conf.minLvl = ConfUtil.getDataLevel(row.getCellByName("min_lvl").getInt(0));
        conf.maxLvl = ConfUtil.getDataLevel(row.getCellByName("max_lvl").getInt(0));

        String channelStr = row.getCellByName("channel").getString("");
        if (!Strings.isNullOrEmpty(channelStr)) {
            conf.channel = Lists.newArrayList(channelStr.split(","));
        }
        String countryStr = row.getCellByName("country").getString("");
        if (!Strings.isNullOrEmpty(countryStr)) {
            conf.country = Lists.newArrayList(countryStr.split(","));
        }
        for (GameLanguage lan : GameLanguage.values()) {
            conf.texts.put(lan, row.getCellByName(lan.toString()).getString());
        }
        return conf;
    }

    public class SurveyConf {

        int questId;
        int questCate;
        int answerId;
        int answerAdvice;
        int minLvl;
        int maxLvl;
        List<String> channel = Lists.newArrayList();
        List<String> country = Lists.newArrayList();
        Map<GameLanguage, String> texts = Maps.newHashMap();
        List<SurveyConf> answers = Lists.newArrayList();

        public int getQuestId() {
            return questId;
        }

        public int getQuestCate() {
            return questCate;
        }

        public int getAnswerId() {
            return answerId;
        }

        public int getAnswerAdvice() {
            return answerAdvice;
        }

        public int getMinLvl() {
            return minLvl;
        }

        public int getMaxLvl() {
            return maxLvl;
        }

        public List<String> getChannel() {
            return channel;
        }

        public List<String> getCountry() {
            return country;
        }

        public Map<GameLanguage, String> getTexts() {
            return texts;
        }

        public List<SurveyConf> getAnswers() {
            return answers;
        }

        public void addAnswer(SurveyConf conf) {
            this.answers.add(conf);
        }

        public boolean isQuestion() {
            return this.answerId == 0;
        }

        public boolean isAnswer() {
            return this.answerId > 0;
        }

        public boolean isValidQuestion(int cityLevel, String loginChannel, String countryCode) {
            if (cityLevel < this.minLvl || cityLevel > this.maxLvl) {
                return false;
            }
            if (!this.channel.isEmpty() && !Strings.isNullOrEmpty(loginChannel)) {
                return this.channel.contains(loginChannel);
            }
            if (!this.country.isEmpty() && !Strings.isNullOrEmpty(countryCode)) {
                return this.country.contains(countryCode);
            }
            return true;
        }

        public String getQuestionText(GameLanguage lan) {
            String text = "";
            if (this.texts.containsKey(lan)) {
                text = this.texts.get(lan);
            }
            if (Strings.isNullOrEmpty(text)) {
                if (this.texts.containsKey(GameLanguage.en_US)) {
                    text = this.texts.get(GameLanguage.en_US);
                }
            }
            return text;
        }
    }

    public class SurveyRewardConf {
        int minLvl;
        int maxLvl;
        List<Reward> rewards = Lists.newArrayList();

        public void init(Row row) {
            minLvl = ConfUtil.getDataLevel(row.getCellByName("min_lvl").getInt());
            maxLvl = ConfUtil.getDataLevel(row.getCellByName("max_lvl").getInt());
            rewards = ConfUtil.parseRewardStr(row.getCellByName("rewards").getString());
        }

        public int getMinLvl() {
            return minLvl;
        }

        public int getMaxLvl() {
            return maxLvl;
        }

        public List<Reward> getRewards() {
            return rewards;
        }

    }

    public List<Reward> getRewards(int cityLevel) {
        for (SurveyRewardConf conf : this.rewardConfs) {
            if (conf.getMinLvl() <= cityLevel && cityLevel <= conf.getMaxLvl()) {
                return conf.getRewards();
            }
        }
        return new ArrayList<Reward>();
    }

    public SurveyConf getSurveyConf(int questId) {
        return this.questConfs.get(questId);
    }

    public SurveyConf getAnswer(int questId, int answerId) {
        SurveyConf quest = this.getSurveyConf(questId);
        if (quest != null) {
            for (SurveyConf ans : quest.getAnswers()) {
                if (ans.answerId == answerId) {
                    return ans;
                }
            }
        }
        return null;
    }

    public ActivityExhibitionItem toExhibitonItem(UserInfo user) {
        List<UserSurveyQueAct> quests = UserSurveyQueAnsService.instance.findQuestList(user.getId(), this.getId());
        if (quests.isEmpty()) {
            return null;
        }
        boolean hasAnswer = false;
        for (UserSurveyQueAct quest : quests) {
            List<UserSurveyAnsAct> answerList = UserSurveyQueAnsService.instance.findAnswerList(user.getId(), this.getId(), quest.getQuestId());
            if (!answerList.isEmpty()) {
                hasAnswer = true;
                break;
            }
        }
        if (this.base.isEnable() && this.base.getStatus() == ActivityStatus.Valid) {
            if (!StringUtils.isEmpty(this.base.getIcon()) && !StringUtils.isEmpty(this.base.getTitle(user.getLanguage())) && !StringUtils.isEmpty(this.base.getDesc(user.getLanguage()))) {
                ActivityExhibitionItem item = new ActivityExhibitionItem();
                item.background = this.base.getBackGround();
                item.icon = this.base.getIcon();
                item.id = this.base.getId();
                item.startTime = this.base.getBeginTime();
                item.endTime = this.base.getEndTime();
                item.desc = this.base.getDesc(user.getLanguage());
                item.title = this.base.getTitle(user.getLanguage());
                item.type = this.base.getType().id();
                item.surveyHasAnswerd = hasAnswer ? 1 : 0;
                return item;
            }
        }
        return null;
    }

}
