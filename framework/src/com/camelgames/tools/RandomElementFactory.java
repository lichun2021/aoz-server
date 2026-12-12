package com.camelgames.tools;

import java.util.ArrayList;
import java.util.List;

/**
 * 左值和右值都不能大于max_value，左值必须小于右值，否则报IllegalArgumentException
 * 
 * @author yilv
 * 
 * @param <T>
 */
public class RandomElementFactory<T> {
    List<RandomElement> elements = new ArrayList<RandomElement>();
    int maxValue;
    int currentLeft = 0;

    public boolean isEmpty() {
        return elements.isEmpty();
    }

    public RandomElementFactory() {
        maxValue = 0;
    }

    public RandomElementFactory(int maxValue) {
        this.maxValue = maxValue;
    }

    public void add(T value, int left, int right) {
        if (left > maxValue || right > maxValue || left > right) {
            throw new IllegalArgumentException();
        }
        elements.add(new RandomElement(value, left, right));
    }

    public void addToEnd(T value) {
        add(value, currentLeft, maxValue);
        currentLeft += maxValue;
    }

    public void add(T value, int probability) {
        maxValue += probability;
        add(value, currentLeft, currentLeft + probability);
        currentLeft += probability;
    }

    public T get() {
        int r = (int) Math.round(Math.random() * maxValue);
        int i = 0;
        int minValue = Integer.MAX_VALUE;
        int minIndex = i;
        while (i < elements.size()) {
            RandomElement el = elements.get(i);
            if (el.left <= r && el.right >= r) {
                int s = Math.abs(r - (el.left + el.right) / 2);
                if (minValue > s) {
                    minValue = s;
                    minIndex = i;
                }
            }
            i++;
        }
        return elements.get(minIndex).value;
    }

    public class RandomElement {
        int left;
        int right;
        T value;

        public RandomElement(T value, int left, int right) {
            this.value = value;
            this.left = left;
            this.right = right;
        }

    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (RandomElement e : this.elements) {
            int weight = e.right - e.left;
            sb.append("名字:" + e.value.toString() + " 权重:" + weight + " 概率:" + weight * 100.0f / maxValue);
            sb.append("%  ");
        }
        return sb.toString();
    }

}
