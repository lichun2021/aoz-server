package com.camelgames.doomsdayserver.configs;

import org.dom4j.Element;

import com.camelgames.tools.MathUtils;

public class Cell {
    public Element ele;
    public static Cell Null = new NullCell();

    public Cell(Element ele) {
        this.ele = ele;
    }

    public String getString() {
        return ele.getText();
    }

    public String getString(String defaultValue) {
        try {
            String value = ele.getText();
            if (value == null) {
                return "";
            } else {
                return value.trim();
            }
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public Integer getRoundInt() {
        try {
            double d = Double.parseDouble(ele.getText());
            return (int) Math.round(d);
        } catch (Exception e) {
            return null;
        }
    }

    public Integer getInt() {
        return MathUtils.parseInt(ele.getText());
    }

    public int getInt(int defaultValue) {
        try {
            return Integer.parseInt(ele.getText());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public Long getLong() {
        return MathUtils.parseLong(ele.getText());
    }

    public Long getLong(long defaultValue) {
        try {
            return Long.parseLong(ele.getText());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public float getFloat() {
        return Float.parseFloat(ele.getText());
    }

    public float getFloat(float defaultValue) {
        try {
            return Float.parseFloat(ele.getText());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public double getDouble() {
        return Double.parseDouble(ele.getText());
    }

    public double getDouble(double defaultValue) {
        try {
            return Double.parseDouble(ele.getText());
        } catch (Exception e) {
            return defaultValue;
        }
    }

    public String getName() {
        return ele.getName();
    }

    public String toString() {
        return getName() + ":" + getString();
    }

    public static class NullCell extends Cell {

        public NullCell() {
            super(null);
        }

        public String getString() {
            return null;
        }

        public Integer getInt() {
            return 0;
        }

        public Long getLong() {
            return 0l;
        }

        public float getFloat() {
            return 0f;
        }

        public double getDouble() {
            return 0d;
        }

        public String getName() {
            return null;
        }

        public String toString() {
            return null;
        }

    }
}
