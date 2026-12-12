package com.camelgames.tools;

import java.lang.reflect.Array;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.Set;
import java.util.TreeSet;

public final class CastUtils {
	private CastUtils() {

	}

	/**
	 * Converts a collection to array.
	 * 
	 * @param <T>
	 * @param collection
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public static <T> T[] toArray(Collection<T> collection) {
		assert collection != null;
		// Type erasure generic always boxing types to object. so here uses an
		// Object array.
		T[] ret = (T[]) new Object[collection.size()];
		collection.toArray(ret);
		return ret;
	}

	public static Class<?> getBoxingType(Class<?> type) {
		assert type != null;
		if (!type.isPrimitive()) {
			return type;
		}
		if (type == boolean.class) {
			return Boolean.class;
		}
		if (type == char.class) {
			return Character.class;
		}
		if (type == byte.class) {
			return Byte.class;
		}
		if (type == short.class) {
			return Short.class;
		}
		if (type == int.class) {
			return Integer.class;
		}
		if (type == long.class) {
			return Long.class;
		}
		if (type == float.class) {
			return Float.class;
		}
		if (type == double.class) {
			return Double.class;
		}
		if (type == void.class) {
			return Void.class;
		}
		return null;
	}

	/**
	 * Converts a collection to a typed array.
	 * 
	 * @param arrayType
	 * @param collection
	 * @return
	 */
	@SuppressWarnings("unchecked")
	public static Object toArray(Class<?> arrayType, Collection<?> collection) {
		assert collection != null;
		// Type erasure generic always boxing types to object. so here uses an
		// Object array.
		Class<?> elementType = arrayType.getComponentType();

		if (elementType.isPrimitive()) {
			int len = collection.size();
			Object[] tmp = collection.toArray();
			Object ret = Array.newInstance(elementType, len);
			// cast to boxed type first, and then cast to native type
			for (int i = 0; i < len; i++) {
				Array.set(ret, i, numericCast((Class<? extends Number>) elementType, (Number) tmp[i]));
			}
			return ret;
		} else {
			// handle the boxed type.
			Object[] ret = (Object[]) Array.newInstance(elementType, collection.size());
			if (Number.class.isAssignableFrom(elementType)) {
				Object[] tmp = collection.toArray();
				// if it's a number array. make a numericCast
				for (int i = 0; i < ret.length; i++) {
					ret[i] = numericCast((Class<? extends Number>) elementType, (Number) tmp[i]);
				}
			} else {
				collection.toArray(ret);
			}
			return ret;
		}
	}

	public static Object toNativeArray(Object arr) {
		assert arr != null;
		Class<?> clazz = arr.getClass();
		assert clazz.isArray();
		if (clazz == Boolean[].class) {
			return toNativeArray((Boolean[]) arr);
		}
		if (clazz == Character[].class) {
			return toNativeArray((Character[]) arr);
		}
		if (clazz == Byte[].class) {
			return toNativeArray((Byte[]) arr);
		}
		if (clazz == Short[].class) {
			return toNativeArray((Short[]) arr);
		}
		if (clazz == Integer[].class) {
			return toNativeArray((Integer[]) arr);
		}
		if (clazz == Long[].class) {
			return toNativeArray((Long[]) arr);
		}
		if (clazz == Float[].class) {
			return toNativeArray((Float[]) arr);
		}
		if (clazz == Double[].class) {
			return toNativeArray((Double[]) arr);
		}
		throw new java.lang.ClassCastException("Failed to cast array type " + clazz.getName());
	}

	/**
	 * Converts a boxed integer array to native integer array
	 * 
	 * @param arr
	 * @return
	 */
	public static int[] toNativeArray(Integer[] arr) {
		if (arr == null) {
			return null;
		}
		int[] ret = new int[arr.length];
		for (int i = 0; i < arr.length; i++) {
			ret[i] = arr[i];
		}
		return ret;
	}

	/**
	 * Converts a boxed integer array to native integer array
	 * 
	 * @param arr
	 * @return
	 */
	public static short[] toNativeArray(Short[] arr) {
		if (arr == null) {
			return null;
		}
		short[] ret = new short[arr.length];
		for (int i = 0; i < arr.length; i++) {
			ret[i] = arr[i];
		}
		return ret;
	}

	/**
	 * Converts a boxed long array to native long array
	 * 
	 * @param arr
	 * @return
	 */
	public static long[] toNativeArray(Long[] arr) {
		if (arr == null) {
			return null;
		}
		long[] ret = new long[arr.length];
		for (int i = 0; i < arr.length; i++) {
			ret[i] = arr[i];
		}
		return ret;
	}

	/**
	 * Converts a boxed char array to native char array
	 * 
	 * @param arr
	 * @return
	 */
	public static char[] toNativeArray(Character[] arr) {
		if (arr == null) {
			return null;
		}
		char[] ret = new char[arr.length];
		for (int i = 0; i < arr.length; i++) {
			ret[i] = arr[i];
		}
		return ret;
	}

	/**
	 * Converts a boxed byte array to native byte array
	 * 
	 * @param arr
	 * @return
	 */
	public static byte[] toNativeArray(Byte[] arr) {
		if (arr == null) {
			return null;
		}
		byte[] ret = new byte[arr.length];
		for (int i = 0; i < arr.length; i++) {
			ret[i] = arr[i];
		}
		return ret;
	}

	/**
	 * Converts a boxed boolean array to native boolean array
	 * 
	 * @param arr
	 * @return
	 */
	public static boolean[] toNativeArray(Boolean[] arr) {
		if (arr == null) {
			return null;
		}
		boolean[] ret = new boolean[arr.length];
		for (int i = 0; i < arr.length; i++) {
			ret[i] = arr[i];
		}
		return ret;
	}

	/**
	 * Converts a boxed float array to native float array
	 * 
	 * @param arr
	 * @return
	 */
	public static float[] toNativeArray(Float[] arr) {
		if (arr == null) {
			return null;
		}
		float[] ret = new float[arr.length];
		for (int i = 0; i < arr.length; i++) {
			ret[i] = arr[i];
		}
		return ret;
	}

	/**
	 * Converts a boxed double array to native double array
	 * 
	 * @param arr
	 * @return
	 */
	public static double[] toNativeArray(Double[] arr) {
		if (arr == null) {
			return null;
		}
		double[] ret = new double[arr.length];
		for (int i = 0; i < arr.length; i++) {
			ret[i] = arr[i];
		}
		return ret;
	}

	public static Number numericCast(Class<? extends Number> targetType, Number input) {
		assert targetType != null;
		assert input != null;
		if (targetType == Byte.class || targetType == byte.class) {
			return Byte.valueOf(input.byteValue());
		}
		if (targetType == Short.class || targetType == short.class) {
			return Short.valueOf(input.shortValue());
		}
		if (targetType == Integer.class || targetType == int.class) {
			return Integer.valueOf(input.intValue());
		}
		if (targetType == Long.class || targetType == long.class) {
			return Long.valueOf(input.longValue());
		}
		if (targetType == Float.class || targetType == float.class) {
			return Float.valueOf(input.floatValue());
		}
		if (targetType == Double.class || targetType == double.class) {
			return Double.valueOf(input.doubleValue());
		}
		if (targetType == Number.class) {
			return input;
		}
		throw new java.lang.ClassCastException("Unsupported target number type " + targetType.getName());
	}

	@SuppressWarnings({ "unchecked", "rawtypes" })
	public static <T> T anyCast(Class<T> targetType, Object val) {
		if (val == null) {
			return null;
		}
		Class<?> srcType = val.getClass();
		if (srcType == targetType)// unchanged
			return (T) val;
		// convert from an array to collection
		if (srcType.isArray() && Collection.class.isAssignableFrom(targetType)) {
			Collection<Object> ret = null;
			if (srcType == ArrayList.class) {
				ret = new ArrayList<Object>();
			} else if (srcType == LinkedList.class) {
				ret = new LinkedList<Object>();
			} else {
				try {
					ret = (Collection<Object>) targetType.newInstance();
				} catch (Exception e) {
					throw new ClassCastException();
				}

			}
			int len = Array.getLength(val);
			for (int i = 0; i < len; i++) {
				Object obj = Array.get(val, i);
				ret.add(obj);
			}
			return (T) ret;
		}
		// convert from an array to set
		if (srcType.isArray() && Set.class.isAssignableFrom(targetType)) {
			Set<Object> ret = null;
			if (srcType == HashSet.class) {
				ret = new HashSet<Object>();
			} else if (srcType == TreeSet.class) {
				ret = new TreeSet<Object>();
			} else if (srcType == LinkedHashSet.class) {
				ret = new LinkedHashSet<Object>();
			} else {
				try {
					ret = (Set<Object>) targetType.newInstance();
				} catch (Exception e) {
					throw new ClassCastException();
				}
			}
			int len = Array.getLength(val);
			for (int i = 0; i < len; i++) {
				Object obj = Array.get(val, i);
				ret.add(obj);
			}
			return (T) ret;
		}
		// convert from a collection to array
		if (Collection.class.isAssignableFrom(srcType) && targetType.isArray()) {
			return (T) toArray(targetType, (Collection<?>) val);
		}

		// convert to string
		if (targetType == String.class) {
			return (T) val.toString();
		}
		// convert to number
		if (isNumberType(targetType)) {
			if (isNumberType(srcType)) {
				return (T) numericCast((Class<? extends Number>) targetType, (Number) val);
			}
			if (srcType == String.class) {
				try {
					return (T) numericCast((Class<? extends Number>) targetType, Double.parseDouble((String) val));
				} catch (Exception e) {
					return (T) numericCast((Class<? extends Number>) targetType, 0);
				}
			}
			if (srcType.isEnum()) {
				Enum e = (Enum) val;
				return (T) numericCast((Class<? extends Number>) targetType, e.ordinal());
			}
		}
		// convert to boolean
		if (targetType == Boolean.TYPE || targetType == Boolean.class) {
			if (srcType == String.class)
				return (T) Boolean.valueOf(val.equals("true"));
			if (srcType == Boolean.class || srcType == boolean.class)
				return (T) val;
			if (isNumberType(targetType))
				return (T) Boolean.valueOf(((Number) val).intValue() != 0);
			// not null
			return (T) Boolean.TRUE;
		}
		// convert to enum
		if (targetType.isEnum() && srcType == String.class) {
			Class<? extends Enum> enumType = (Class<? extends Enum>) targetType;
			String name = (String) val;
			Enum e = Enum.valueOf(enumType, name);
			return (T) e;
		}
		// convert to NamedEnum

		return (T) val;
	}

	public static boolean isNumberType(Class<?> type) {
		if (type.isPrimitive() && type != boolean.class && type != char.class)
			return true;
		if (Number.class.isAssignableFrom(type))
			return true;

		return false;
	}

}
