package com.camelgames.doomsdayserver.configs;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.camelgames.doomsdayserver.GameEnums.GameLanguage;

public class QuestionSurveyConf {
    int id;
    Map<GameLanguage, String> question;
    List<Map<GameLanguage, String>> answers;
    int rightAnswerIndex;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getRightAnswerIndex() {
        return rightAnswerIndex;
    }

    public void setRightAnswerIndex(int rightAnswerIndex) {
        this.rightAnswerIndex = rightAnswerIndex;
    }

    public void setQuestion(Row row) {
        question = new HashMap<GameLanguage, String>();
        int type = row.getInt("type");
        if (type != 0) {
            throw new RuntimeException();
        }
        for (GameLanguage language : GameLanguage.values()) {
            String content = row.getString(language.name());
            if (content == null) {
                question.put(language, row.getString(GameLanguage.en_US.name()));
            } else {
                question.put(language, content);
            }
        }
    }

    public void addAnswer(Row row) {
        int type = row.getInt("type");
        if (answers == null) {
            answers = new ArrayList<Map<GameLanguage, String>>();
        }
        if (answers.size() != type - 1) {
            throw new RuntimeException();
        }
        Map<GameLanguage, String> answer = new HashMap<GameLanguage, String>();

        for (GameLanguage language : GameLanguage.values()) {
            String content = row.getString(language.name());
            if (content == null) {
                answer.put(language, row.getString(GameLanguage.en_US.name()));
            } else {
                answer.put(language, content);
            }
        }
        answers.add(answer);
        boolean isRight = row.getInt("isRight") == 1;
        if (isRight) {
            this.setRightAnswerIndex(type - 1);
        }
    }

    public Map<GameLanguage, String> getQuestion() {
        return question;
    }

    public List<Map<GameLanguage, String>> getAnswers() {
        return answers;
    }
}
