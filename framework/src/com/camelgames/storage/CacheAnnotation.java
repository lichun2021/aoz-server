package com.camelgames.storage;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface CacheAnnotation {

    String prefix();

    int timeout() default 3600 * 12;

    /**
     * 合服标记 : true:合服合并, false:合服不合并
     * 
     * 功能上线前必须详细检查合服,迁服的情况
     */
    boolean merge() default false;

    /**
     * 迁服标记 : true:迁服带数据, false:迁服不带数据
     * 
     * 功能上线前必须详细检查合服,迁服的情况
     */
    boolean transfer() default false;

}
