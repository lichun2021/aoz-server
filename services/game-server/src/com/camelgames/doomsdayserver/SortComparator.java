package com.camelgames.doomsdayserver;
import java.util.Comparator;

public class SortComparator{
    /**
     * 升级排序 注意: T类型 默认升级排序
     */
    public static <T extends Comparable<T>> Comparator<T> asc(Class<T> clazz) {
        return new Comparator<T>() {
            @Override
            public int compare(T o1, T o2) {
                return o1.compareTo(o2);
            }
        };
    }

    /**
     * 降序排序 注意: T类型 默认升级排序
     */
    public static <T extends Comparable<T>> Comparator<T> desc(Class<T> clazz) {
        return new Comparator<T>() {
            @Override
            public int compare(T o1, T o2) {
                return o2.compareTo(o1);
            }
        };
    }

}
