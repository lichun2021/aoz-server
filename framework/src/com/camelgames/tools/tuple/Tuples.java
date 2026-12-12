package com.camelgames.tools.tuple;

import java.util.Map;

import com.google.common.collect.Maps;

public class Tuples {

    public static final Map<Integer, Class<?>> Supported = Maps.newConcurrentMap();

    static {
        Supported.put(2, Tuple2.class);
        Supported.put(3, Tuple3.class);
        Supported.put(4, Tuple4.class);
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    public static Tuple of(Object[] objs) {
        switch (objs.length) {
        case 2:
            return new Tuple2(objs[0], objs[1]);
        case 3:
            return new Tuple3(objs[0], objs[1], objs[2]);
        case 4:
            return new Tuple4(objs[0], objs[1], objs[2], objs[3]);
        default:
            throw new RuntimeException("ֻֻ֧֧tuple only support 2-4 param");
        }
    }

    public static <P, Q> Tuple2<P, Q> of(P p, Q q) {
        return new Tuple2<P, Q>(p, q);
    }

    public static <P, Q, R> Tuple3<P, Q, R> of(P p, Q q, R r) {
        return new Tuple3<P, Q, R>(p, q, r);
    }

    public static <P, Q, R, S> Tuple4<P, Q, R, S> of(P p, Q q, R r, S s) {
        return new Tuple4<P, Q, R, S>(p, q, r, s);
    }

    public static <P, Q, R> Tuple3<P, Q, R> merge(Tuple2<P, Q> tuple, R r) {
        return new Tuple3<P, Q, R>(tuple.getV1(), tuple.getV2(), r);
    }

    public static <P, Q, R> Tuple3<P, Q, R> merge(P p, Tuple2<Q, R> tuple) {
        return new Tuple3<P, Q, R>(p, tuple.getV1(), tuple.getV2());
    }

    public static <P, Q, R, S> Tuple4<P, Q, R, S> merge(Tuple2<P, Q> tupleA, Tuple2<R, S> tupleB) {
        return new Tuple4<P, Q, R, S>(tupleA.getV1(), tupleA.getV2(), tupleB.getV1(), tupleB.getV2());
    }

    public static <P, Q, R, S> Tuple4<P, Q, R, S> merge(Tuple3<P, Q, R> tuple, S s) {
        return new Tuple4<P, Q, R, S>(tuple.getV1(), tuple.getV2(), tuple.getV3(), s);
    }

    public static <P, Q, R, S> Tuple4<P, Q, R, S> merge(P p, Tuple3<Q, R, S> tuple) {
        return new Tuple4<P, Q, R, S>(p, tuple.getV1(), tuple.getV2(), tuple.getV3());
    }

}
