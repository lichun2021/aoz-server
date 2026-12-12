package com.camelgames.messages;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target({ ElementType.FIELD, ElementType.METHOD })
@Retention(RetentionPolicy.RUNTIME)
public @interface MessageField {
    String name() default "";

    boolean required() default false;

    boolean client() default true; // false: 用于标识游戏服务器间通信的字段, 客户端不需要

    int order() default 100;
    
    String comments() default "";
}
