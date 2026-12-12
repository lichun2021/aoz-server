package com.camelgames.slg.gmtools;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * rpc method annotation
 * 
 * @author elvis
 * 
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface RPCMethodAnnotation {

    /**
     * name of method
     * 
     * @return
     */
    String name();

    /**
     * parameters of method
     * 
     * @return
     */
    String params() default "";

    /**
     * need authorities for accessing
     * 
     * @return
     */
    String authorities() default "";

    /**
     * return raw format but not serialized
     * 
     * @return
     */
    boolean returnRaw() default false;

    /**
     * content type
     * 
     * @return
     */
    String returnRawContentType() default "text/plain";

    boolean auth() default true;

    boolean internal() default false;

    boolean transaction() default true;
}
