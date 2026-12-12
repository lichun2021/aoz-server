package com.camelgames.doomsdayserver.googlecloudtranslate;

import java.io.Serializable;
import java.util.List;

import com.alibaba.fastjson.annotation.JSONField;
import com.google.common.collect.Lists;

public class MicrosoftCloudResp implements Serializable {

    private static final long serialVersionUID = 1L;

    @JSONField(name = "detectedLanguage")
    private MicrosoftCloudDetectedLanguage detectedLanguage;

    @JSONField(name = "translations")
    private List<MicrosoftCloudTranslations> translations = Lists.newArrayList();

    public MicrosoftCloudDetectedLanguage getDetectedLanguage() {
        return detectedLanguage;
    }

    public void setDetectedLanguage(MicrosoftCloudDetectedLanguage detectedLanguage) {
        this.detectedLanguage = detectedLanguage;
    }

    public List<MicrosoftCloudTranslations> getTranslations() {
        return translations;
    }

    public void setTranslations(List<MicrosoftCloudTranslations> translations) {
        this.translations = translations;
    }

    public static class MicrosoftCloudDetectedLanguage implements Serializable {

        private static final long serialVersionUID = 1L;

        @JSONField(name = "language")
        private String language;

        @JSONField(name = "score")
        private double score;

        public String getLanguage() {
            return language;
        }

        public void setLanguage(String language) {
            this.language = language;
        }

        public double getScore() {
            return score;
        }

        public void setScore(double score) {
            this.score = score;
        }

    }

    public static class MicrosoftCloudTranslations implements Serializable {

        private static final long serialVersionUID = 1L;

        @JSONField(name = "text")
        private String text;

        @JSONField(name = "to")
        private String to;

        public String getText() {
            return text;
        }

        public void setText(String text) {
            this.text = text;
        }

        public String getTo() {
            return to;
        }

        public void setTo(String to) {
            this.to = to;
        }

    }

}
