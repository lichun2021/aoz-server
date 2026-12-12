package com.camelgames.doomsdayserver.service;

import java.util.Collections;
import java.util.Comparator;
import java.util.List;

import com.camelgames.Assertion;
import com.camelgames.doomsdayserver.GameStorageManager;
import com.camelgames.doomsdayserver.bean.UserInfo;
import com.camelgames.doomsdayserver.bean.activity.common.SurveyQueAnsActivityConf;
import com.camelgames.doomsdayserver.bean.activity.common.SurveyQueAnsActivityConf.SurveyConf;
import com.camelgames.doomsdayserver.bean.activity.user.UserSurveyAnsAct;
import com.camelgames.doomsdayserver.bean.activity.user.UserSurveyQueAct;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurveyAnswerItem;
import com.camelgames.doomsdayserver.messagepack.messages.view.ViewSurveyQuestionItem;
import com.camelgames.doomsdayserver.service.activity.common.SurveyQueAnsActivityManager;
import com.camelgames.rpc.RPCErrorType;
import com.camelgames.tools.Time;
import com.google.common.base.Strings;
import com.google.common.collect.Lists;

public class UserSurveyQueAnsService {

    public static UserSurveyQueAnsService instance;

    protected GameStorageManager storageManager;

    public UserSurveyQueAnsService() {
        instance = this;
    }

    public GameStorageManager getStorageManager() {
        return this.storageManager;
    }

    public void setStorageManager(GameStorageManager storageManager) {
        this.storageManager = storageManager;
    }

    public void createQuest(UserSurveyQueAct quest) {
        this.storageManager.create(quest);
    }

    public void updateQuest(UserSurveyQueAct quest) {
        this.storageManager.update(quest);
    }

    public void createAnswer(UserSurveyAnsAct answer) {
        this.storageManager.create(answer);
    }

    public void updateAnswer(UserSurveyAnsAct answer) {
        this.storageManager.update(answer);
    }

    public List<UserSurveyQueAct> findQuestList(long userId) {
        return this.storageManager.query(UserSurveyQueAct.class, userId);
    }

    public List<UserSurveyQueAct> findQuestList(long userId, long activityId) {
        List<UserSurveyQueAct> ret = Lists.newArrayList();
        List<UserSurveyQueAct> list = this.findQuestList(userId);
        for (UserSurveyQueAct l : list) {
            if (l.getActivityId() == activityId) {
                ret.add(l);
            }
        }
        Collections.sort(ret, new Comparator<UserSurveyQueAct>() {
            @Override
            public int compare(UserSurveyQueAct o1, UserSurveyQueAct o2) {
                return Integer.compare(o1.getQuestId(), o2.getQuestId());
            }
        });
        return ret;
    }

    public UserSurveyQueAct findQuest(long userId, long activityId, int questId) {
        List<UserSurveyQueAct> list = this.findQuestList(userId, activityId);
        for (UserSurveyQueAct l : list) {
            if (l.getQuestId() == questId) {
                return l;
            }
        }
        return null;
    }

    public List<UserSurveyAnsAct> findAnswerList(long userId) {
        return this.storageManager.query(UserSurveyAnsAct.class, userId);
    }

    public List<UserSurveyAnsAct> findAnswerList(long userId, long activityId) {
        List<UserSurveyAnsAct> ret = Lists.newArrayList();
        List<UserSurveyAnsAct> list = this.findAnswerList(userId);
        for (UserSurveyAnsAct l : list) {
            if (l.getActivityId() == activityId) {
                ret.add(l);
            }
        }
        return ret;
    }

    public List<UserSurveyAnsAct> findAnswerList(long userId, long activityId, int questId) {
        List<UserSurveyAnsAct> ret = Lists.newArrayList();
        List<UserSurveyAnsAct> list = this.findAnswerList(userId, activityId);
        for (UserSurveyAnsAct l : list) {
            if (l.getQuestId() == questId) {
                ret.add(l);
            }
        }
        return ret;
    }

    public void processLogin(UserInfo user) {
        List<SurveyQueAnsActivityConf> acts = SurveyQueAnsActivityManager.instance.getCurAct();
        for (SurveyQueAnsActivityConf act : acts) {
            List<UserSurveyQueAct> quests = this.findQuestList(user.getId(), act.getId());
            if (!quests.isEmpty()) {
                continue;
            }
            int cityLevel = CityService.instance.getCityLevel(user.getId());
            for (SurveyConf conf : act.getQuestConfs().values()) {
                if (conf.isValidQuestion(cityLevel, user.getLoginChannel(), user.getCountryCode())) {
                    UserSurveyQueAct quest = new UserSurveyQueAct();
                    quest.setUserId(user.getId());
                    quest.setActivityId(act.getId());
                    quest.setEnterTime(Time.nowLong());
                    quest.setQuestId(conf.getQuestId());
                    this.createQuest(quest);
                }
            }
        }
    }

    public List<ViewSurveyQuestionItem> queryQuest(UserInfo user, SurveyQueAnsActivityConf act) {
        List<ViewSurveyQuestionItem> list = Lists.newArrayList();
        List<UserSurveyQueAct> quests = this.findQuestList(user.getId(), act.getId());
        int idx = 0;
        for (UserSurveyQueAct quest : quests) {
            idx += 1;
            if (quest.isReward()) {
                continue;
            }
            SurveyConf questConf = act.getSurveyConf(quest.getQuestId());
            if (questConf == null) {
                continue;
            }
            List<UserSurveyAnsAct> answers = UserSurveyQueAnsService.instance.findAnswerList(user.getId(), act.getId(), quest.getQuestId());
            if (answers.isEmpty()) {
                ViewSurveyQuestionItem view = new ViewSurveyQuestionItem();
                view.currentIdx = idx;
                view.totalIdx = quests.size();
                view.questId = quest.getQuestId();
                view.questCate = questConf.getQuestCate();
                view.questText = questConf.getQuestionText(user.getLanguage());

                for (SurveyConf ansConf : questConf.getAnswers()) {
                    ViewSurveyAnswerItem viewAns = new ViewSurveyAnswerItem();
                    viewAns.answerId = ansConf.getAnswerId();
                    viewAns.answerCate = ansConf.getAnswerAdvice();
                    viewAns.answerText = ansConf.getQuestionText(user.getLanguage());
                    view.answers.add(viewAns);
                }
                list.add(view);
            }
        }

        return list;
    }

    public void answerQuest(UserInfo user, SurveyQueAnsActivityConf act, int questId, List<Integer> answerIds, String answerStr) {
        UserSurveyQueAct quest = this.findQuest(user.getId(), act.getId(), questId);
        Assertion.notNull(quest, RPCErrorType.ErrorDataError, "user %d act %d quest %d is null", user.getId(), act.getId(), questId);
        List<UserSurveyAnsAct> answers = this.findAnswerList(user.getId(), act.getId(), questId);
        Assertion.isTrue(answers.isEmpty(), RPCErrorType.ErrorDataError, "user %d act %d quest %d answer is not empty", user.getId(), act.getId(), questId);
        for (int answerId : answerIds) {
            SurveyConf answerConf = act.getAnswer(questId, answerId);
            Assertion.notNull(answerConf, RPCErrorType.ErrorDataError, "user %d act %d quest %d answer %d conf is empty", user.getId(), act.getId(), questId, answerId);

            UserSurveyAnsAct ans = new UserSurveyAnsAct();
            ans.setUserId(user.getId());
            ans.setActivityId(act.getId());
            ans.setEnterTime(Time.nowLong());
            ans.setQuestId(questId);
            ans.setAnswerId(answerId);
            if (answerConf.getAnswerAdvice() == 1) {
                String newAnswerStr = "";
                if (!Strings.isNullOrEmpty(answerStr)) {
                    newAnswerStr = answerStr;
                }
                ans.setAnswerStr(newAnswerStr);
            }
            this.createAnswer(ans);
        }
    }

}
