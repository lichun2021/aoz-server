package com.camelgames.tools;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.commons.beanutils.BeanUtilsBean;
import org.apache.commons.lang.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.util.Assert;
import org.springframework.util.ReflectionUtils;

/**
 * Expansion apache commons BeanUtils, provide some reflection loss features.
 * 
 * 
 */
public class BeanUtils extends org.apache.commons.beanutils.BeanUtils {

    private static final Logger LOG = LoggerFactory.getLogger(BeanUtils.class);

    private BeanUtils() {
    }

    /**
     * Upward cycle transition,get object's DeclaredField.
     * 
     * @throws NoSuchFieldException
     *             If there is no field.
     */
    public static Field getDeclaredField(Object object, String propertyName) throws NoSuchFieldException {
        Assert.notNull(object);
        Assert.hasText(propertyName);
        return getDeclaredField(object.getClass(), propertyName);
    }

    /**
     * Upward cycle transition,get class's DeclaredField.
     * 
     * @throws NoSuchFieldException
     *             If there is no field.
     */
    @SuppressWarnings("unchecked")
    public static Field getDeclaredField(Class clazz, String propertyName) throws NoSuchFieldException {
        Assert.notNull(clazz);
        Assert.hasText(propertyName);
        for (Class superClass = clazz; superClass != Object.class; superClass = superClass.getSuperclass()) {
            try {
                return superClass.getDeclaredField(propertyName);
            } catch (NoSuchFieldException e) {

            }
        }
        throw new NoSuchFieldException("No such field: " + clazz.getName() + '.' + propertyName);
    }

    /**
     * Obtain object property value of violence,can get private,protected
     * property value.
     * 
     * @throws NoSuchFieldException
     *             If there is no field.
     */
    public static Object forceGetProperty(Object object, String propertyName) throws NoSuchFieldException {
        Assert.notNull(object);
        Assert.hasText(propertyName);
        Object result = null;
        try {
            result = BeanUtilsBean.getInstance().getPropertyUtils().getProperty(object, propertyName);
            if (result != null) {
                return result;
            }
        } catch (Exception e) {

        }

        Field field = getDeclaredField(object, propertyName);

        boolean accessible = field.isAccessible();
        field.setAccessible(true);

        try {
            result = field.get(object);
        } catch (IllegalAccessException e) {
            if (LOG.isErrorEnabled()) {
                LOG.error("Error wont' happen", e);
            }

        }
        field.setAccessible(accessible);
        return result;
    }

    /**
     * Set object property value of violence,can set private,protected property
     * value.
     * 
     * @throws NoSuchFieldException
     */
    public static void forceSetProperty(Object object, String propertyName, Object newValue) throws NoSuchFieldException {
        Assert.notNull(object);
        Assert.hasText(propertyName);

        try {
            BeanUtilsBean.getInstance().getPropertyUtils().setProperty(object, propertyName, newValue);
            return;
        } catch (Exception e) {
        }

        Field field = getDeclaredField(object, propertyName);
        boolean accessible = field.isAccessible();
        field.setAccessible(true);
        try {
            field.set(object, newValue);
        } catch (IllegalAccessException e) {
            if (LOG.isErrorEnabled()) {
                LOG.error("Error won't happen", e);
            }

        }
        field.setAccessible(accessible);
    }

    /**
     * Invoke object private method.
     * 
     * @throws NoSuchMethodException
     */
    @SuppressWarnings("unchecked")
    public static Object invokePrivateMethod(Object object, String methodName, Object... params) throws NoSuchMethodException {
        Assert.notNull(object);
        Assert.hasText(methodName);
        Class[] types = new Class[params.length];
        for (int i = 0; i < params.length; i++) {
            types[i] = params[i].getClass();
        }

        Class clazz = object.getClass();
        Method method = null;
        for (Class superClass = clazz; superClass != Object.class; superClass = superClass.getSuperclass()) {
            try {
                method = superClass.getDeclaredMethod(methodName, types);
                break;
            } catch (NoSuchMethodException e) {

            }
        }

        if (method == null)
            throw new NoSuchMethodException("No Such Method:" + clazz.getSimpleName() + methodName);

        boolean accessible = method.isAccessible();
        method.setAccessible(true);
        Object result = null;
        try {
            result = method.invoke(object, params);
        } catch (Exception e) {
            ReflectionUtils.handleReflectionException(e);
        }
        method.setAccessible(accessible);
        return result;
    }

    /**
     * Get field list by type
     */
    @SuppressWarnings("unchecked")
    public static List<Field> getFieldsByType(Object object, Class type) {
        List<Field> list = new ArrayList<Field>();
        Field[] fields = object.getClass().getDeclaredFields();
        for (Field field : fields) {
            if (field.getType().isAssignableFrom(type)) {
                list.add(field);
            }
        }
        return list;
    }

    /**
     * Get field type by field name.
     */
    @SuppressWarnings("unchecked")
    public static Class getPropertyType(Class type, String name) throws NoSuchFieldException {
        return getDeclaredField(type, name).getType();
    }

    /**
     * Get field's getter function name.
     */
    @SuppressWarnings("unchecked")
    public static String getGetterName(Class type, String fieldName) {
        Assert.notNull(type, "Type required");
        Assert.hasText(fieldName, "FieldName required");

        if (type.getName().equals("boolean")) {
            return "is" + StringUtils.capitalize(fieldName);
        } else {
            return "get" + StringUtils.capitalize(fieldName);
        }
    }

    /**
     * Get field's getter function, if there has not , return null.
     */
    @SuppressWarnings("unchecked")
    public static Method getGetterMethod(Class type, String fieldName) {
        try {
            return type.getMethod(getGetterName(type, fieldName));
        } catch (NoSuchMethodException e) {
            if (LOG.isErrorEnabled()) {
                LOG.error(e.getMessage(), e);
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    public static Object invoke(Object object, String methodName, Object[] args) throws IllegalArgumentException, IllegalAccessException, InvocationTargetException, SecurityException,
            NoSuchMethodException {
        Class clazz = object.getClass();
        if (args == null) {
            args = new Object[0];
        }
        Class[] argClazz = new Class[args.length];
        int i = 0;
        for (Object arg : args) {
            argClazz[i++] = arg.getClass();
        }
        Method[] methods = clazz.getMethods();
        for (Method method : methods) {
            if (method.getName().intern() == methodName.intern()) {
                if (method.getParameterTypes().length == args.length) {
                    boolean methodEqual = true;
                    for (int j = 0; j < args.length; j++) {
                        Class paramClazz = method.getParameterTypes()[j];
                        Class preferedType = args[j].getClass();

                        if (paramClazz == preferedType || paramClazz.isAssignableFrom(preferedType)) {
                            args[j] = paramClazz.cast(args[j]);
                        } else {
                            methodEqual = false;
                        }
                    }
                    if (methodEqual) {
                        return method.invoke(object, args);
                    }
                }
            }
        }
        throw new NoSuchMethodException();

    }

    @SuppressWarnings("unchecked")
    static public <T> void mergeBean(T a, Map b) {
        Iterator keys = b.keySet().iterator();
        BeanUtilsBean beanUtils = new BeanUtilsBean();
        while (keys.hasNext()) {
            String key = (String) keys.next();
            String value = String.valueOf(b.get(key));
            try {
                Object currentValue = beanUtils.getPropertyUtils().getProperty(a, key);
                Class currentValueClass = beanUtils.getPropertyUtils().getPropertyType(a, key);
                if (String.valueOf(currentValue).compareTo(value) != 0) {
                    Object convertedValue = beanUtils.getConvertUtils().convert(value, currentValueClass);
                    beanUtils.getPropertyUtils().setProperty(a, key, convertedValue);
                }
            } catch (Exception e) {
            }
        }
    }

}
