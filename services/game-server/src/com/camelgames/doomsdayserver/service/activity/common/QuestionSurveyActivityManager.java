package com.camelgames.doomsdayserver.service.activity.common;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameEnums.ActivityType;
import com.camelgames.doomsdayserver.GameEnums.GameLanguage;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.GameUtility;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.UserQuestionSurveyInfo;
import com.camelgames.doomsdayserver.bean.activity.ActivityBaseConf;
import com.camelgames.doomsdayserver.bean.activity.common.QuestionSurveyRewardConf;
import com.camelgames.doomsdayserver.configs.ConfigManager;
import com.camelgames.doomsdayserver.configs.GlobalConf;
import com.camelgames.doomsdayserver.configs.QuestionSurveyConf;
import com.camelgames.doomsdayserver.messagepack.messages.activity.QuestionSurveyItem;
import com.camelgames.doomsdayserver.rpc.RequestContext;
import com.camelgames.doomsdayserver.service.CityService;
import com.camelgames.doomsdayserver.service.RewardService;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.rpc.RPCExceptions;
import com.camelgames.tools.Time;

public class QuestionSurveyActivityManager extends SingleActivityManager<QuestionSurveyRewardConf> {

    public static QuestionSurveyActivityManager instance;

    public QuestionSurveyActivityManager() {
        instance = this;
    }

    @Override
    protected QuestionSurveyRewardConf createCustomActivityConf(ActivityBaseConf baseConf) {
        QuestionSurveyRewardConf conf = new QuestionSurveyRewardConf();
        conf.setBase(baseConf);
        conf.init();
        return conf;
    }

    @Override
    public ActivityType getType() {
        return ActivityType.QuestionSurvey;
    }


    private UserQuestionSurveyInfo getUserQuestionSurveyInfo(UserInfo user) {
        return GameStorageManager.getInstance().getCross(UserQuestionSurveyInfo.class, user.getId());
    }

    private void update(UserQuestionSurveyInfo info) {
        GameStorageManager.getInstance().update(info);
    }

    private void create(UserQuestionSurveyInfo info) {
        GameStorageManager.getInstance().create(info);
    }

    public QuestionSurveyConf getQuestionSurveyConf(int id) {
        for (Map<Integer, QuestionSurveyConf> map : ConfigManager.getInstance().getQuestionSurveyConfs()) {
            if (map.containsKey(id)) {
                return map.get(id);
            }
        }
        return null;
    }

    public QuestionSurveyItem answer(UserInfo user, int questionId, int answerIndex) {
        Assertion.isTrue(this.currentConf.getBase() != null && this.currentConf.getBase().isValid(), RPCErrorType.ErrorActivityNoExists, "no question survey activity");

        UserQuestionSurveyInfo info = getUserQuestionSurveyInfo(user);
        if (info == null || info.getActivityId() != currentConf.getBase().getId() || info.getQuestionIndex() >= info.getQuestionIds().size() || info.getCurrentQuestionId() != questionId) {
            throw RPCExceptions.error(RPCErrorType.ErrorDataError);
        }
        QuestionSurveyConf conf = getQuestionSurveyConf(info.getCurrentQuestionId());
        boolean right = conf.getRightAnswerIndex() == answerIndex;
        if (right) {
            info.setRightCount(info.getRightCount() + 1);
            RewardService.getInstance().giveRewards(user, currentConf.getReward(info.getQuestionIndex()));
        }
        info.setQuestionIndex(info.getQuestionIndex() + 1);
        this.update(info);
        QuestionSurveyItem ret = getUserQuestionSurveyItem(user);
        ret.right = right ? 1 : 0;
        ret.rightIndex = conf.getRightAnswerIndex();
        
        RequestContext.addRequestLogExtData("right", String.valueOf(ret.right));
        RequestContext.addRequestLogExtData("city_level", String.valueOf(CityService.instance.getCityLevel(user.getId())));
        return ret;
    }

    public QuestionSurveyItem getUserQuestionSurveyItem(UserInfo user) {
        Assertion.isTrue(this.currentConf.getBase() != null && this.currentConf.getBase().isValid(), RPCErrorType.ErrorActivityNoExists, "no question survey activity");
        UserQuestionSurveyInfo info = getUserQuestionSurveyInfo(user);
        if (info == null) {
            info = new UserQuestionSurveyInfo();
            info.setUserId(user.getId());
            this.create(info);
        }
        if (info.getActivityId() != this.currentConf.getBase().getId() || !Time.isSameDay(info.getLastRefreshTime() * Time.Second, Time.nowLong())) {
            refresh(info);
        }
        QuestionSurveyItem item = new QuestionSurveyItem();
        item.rightCount = info.getRightCount();
        item.totalCount = info.getQuestionIds().size();
        item.index = info.getQuestionIndex();
        if (info.getQuestionIndex() < info.getQuestionIds().size()) {
            item.id = info.getCurrentQuestionId();
            QuestionSurveyConf conf = getQuestionSurveyConf(info.getCurrentQuestionId());
            item.rewards = currentConf.getReward(info.getQuestionIndex());
            item.text = new ArrayList<String>();
            String questionText = conf.getQuestion().containsKey(user.getLanguage()) ? conf.getQuestion().get(user.getLanguage()) : conf.getQuestion().get(GameLanguage.en_US);
            item.text.add(questionText);
            for (Map<GameLanguage, String> textConf : conf.getAnswers()) {
                String answerText = textConf.containsKey(user.getLanguage()) ? textConf.get(user.getLanguage()) : textConf.get(GameLanguage.en_US);
                item.text.add(answerText);
            }
        }

        return item;

    }

    private void refresh(UserQuestionSurveyInfo info) {
        info.setActivityId(currentConf.getBase().getId());
        info.setLastRefreshTime(Time.nowInt());
        info.setQuestionIndex(0);
        info.setRightCount(0);
        List<Integer> questionIds = new ArrayList<Integer>();
        List<Map<Integer, QuestionSurveyConf>> confs = ConfigManager.getInstance().getQuestionSurveyConfs();
        ArrayList<Integer> pool1 = new ArrayList<Integer>(confs.get(0).keySet());
        ArrayList<Integer> pool2 = new ArrayList<Integer>(confs.get(1).keySet());
        GameUtility.randomSort(pool1);
        GameUtility.randomSort(pool2);
        int pool1Size = (int) (10 * GlobalConf.instance.getQuestionPoolRate() / 100.0);
        for (int i = 0; i < pool1Size; i++) {
            questionIds.add(pool1.get(i));
        }
        for (int i = 0; i < 10 - pool1Size; i++) {
            questionIds.add(pool2.get(i));
        }
        GameUtility.randomSort(questionIds);
        info.setQuestionIds(questionIds);
        update(info);
    }
}
