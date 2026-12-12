package com.camelgames.expeditionwarserver.rpc;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface RPCMethodAnnotation {

    boolean auth() default true;

    boolean internal() default false;

    boolean noReturn() default false;
}
