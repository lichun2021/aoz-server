package com.camelgames.tools;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import org.apache.commons.lang.math.NumberUtils;

public final class MathUtils {

    public static final float ThreePI = (float) (3 * Math.PI);
    public static final float TwoPI = (float) (2 * Math.PI);
    public static final float PI = (float) Math.PI;
    public static final float PIOver1d25 = (float) (Math.PI * 0.8);
    public static final float PIOver1d5 = (float) (Math.PI * 0.6666667);
    public static final float PIOver2 = (float) (Math.PI * 0.5);
    public static final float PIOver2d5 = (float) (Math.PI * 0.4);
    public static final float PIOver3 = (float) (Math.PI * 0.3333333);
    public static final float PIOver4 = (float) (Math.PI * 0.25);
    public static final float PIOver5 = (float) (Math.PI * 0.2);
    public static final float PIOver6 = (float) (Math.PI * 0.1666667);
    public static final float PIOver8 = (float) (Math.PI * 0.125);
    public static final float DEG_TO_RAD = PI / 180.0f;
    public static final float RAD_TO_DEG = 180.0f / PI;

    public static float radToDeg(final float rad) {
        return RAD_TO_DEG * rad;
    }

    public static float degToRad(final float deg) {
        return DEG_TO_RAD * deg;
    }

    // [0, 360)
    public static float constranDegree360(float deg) {
        while (deg >= 360) {
            deg -= 360;
        }
        while (deg < 0) {
            deg += 360;
        }

        return deg;
    }

    // [-180, 180)
    public static float constrainDegree180(float angle) {
        while (angle < -180) {
            angle += 360;
        }
        while (angle >= 180) {
            angle -= 360;
        }

        return angle;
    }

    // [-PI, PI)
    public static float constrainPi(float angle) {
        while (angle < -PI) {
            angle += TwoPI;
        }
        while (angle >= PI) {
            angle -= TwoPI;
        }

        return angle;
    }

    // [0, 2PI)
    public static float constrain2Pi(float angle) {
        while (angle < 0) {
            angle += TwoPI;
        }
        while (angle >= TwoPI) {
            angle -= TwoPI;
        }

        return angle;
    }

    public static float constrainAbs(float num, float absConstrain) {
        if (Math.abs(num) > absConstrain) {
            if (num > 0) {
                num = absConstrain;
            } else {
                num = -absConstrain;
            }
        }
        return num;
    }

    public static float random(final float min, final float max) {
        return ((float) Math.random() * (max - min)) + min;
    }

    public static float random(float max) {
        return (float) Math.random() * max;
    }

    public static int randomInt(final int min, final int max) {
        return (int) (Math.random() * (max - min)) + min;
    }

    public static int randomInt(int max) {
        return randomInt(0, max);
    }

    public static boolean randomBoolean() {
        return Math.random() >= 0.5;
    }

    public static boolean randomBoolean(int divider) {
        return (float) Math.random() * divider < 1;
    }

    public static int randomAbs(int max, int min) {
        int scope = max - min;
        int rad = randomInt(scope * 2) - scope;
        return rad >= 0 ? rad + min : rad - min;
    }

    public static float toRoundHalfUp(float value, int index) {
        BigDecimal ret = new BigDecimal(value);
        try {
            return ret.setScale(index, BigDecimal.ROUND_HALF_UP).floatValue();
        } catch (Exception e) {

            e.printStackTrace();
        }
        return 0;// ret direct
    }

    // [-PI, PI)
    public static float anglesBetween(float x1, float y1, float x2, float y2) {
        return Math.abs(constrainPi(angleFromTo(x1, y1, x2, y2)));
    }

    // [0, 2PI)
    public static float angleFromTo(float x1, float y1, float x2, float y2) {
        return constrain2Pi((float) (Math.atan2(y2, x2) - Math.atan2(y1, x1)));
    }

    public static float length(float x, float y) {
        return (float) Math.sqrt(x * x + y * y);
    }

    public static float lengthSquare(float x, float y) {
        return x * x + y * y;
    }

    public static void swap(double[] array, int a, int b) {
        double t = array[a];
        array[a] = array[b];
        array[b] = t;
    }

    public static double nth_element(double[] array, int arrayCount, int n) {
        int i, j, k = 0, l = arrayCount - 1, m;
        double a;

        assert (array != null);
        assert (l >= 0);
        assert (n >= 0);
        assert (n <= l);

        for (;;) {
            if (l <= k + 1) {
                if (l == k + 1 && array[l] < array[k])
                    swap(array, k, l);
                return array[n];
            } else {
                m = (k + l) >> 1;
                swap(array, m, k + 1);

                if (array[k] > array[l])
                    swap(array, k, l);
                if (array[k + 1] > array[l])
                    swap(array, k + 1, l);
                if (array[k] > array[k + 1])
                    swap(array, k, k + 1);

                i = k + 1;
                j = l;
                a = array[k + 1];

                for (;;) {
                    do
                        i++;
                    while (array[i] < a);
                    do
                        j--;
                    while (array[j] > a);
                    if (j < i)
                        break;
                    swap(array, i, j);
                }

                array[k + 1] = array[j];
                array[j] = a;
                if (j >= n)
                    l = j - 1;
                if (j <= n)
                    k = i;
            }
        }
    }

    public static float dot(float x1, float y1, float x2, float y2) {
        return x1 * x2 + y1 * y2;
    }

    // / <summary>
    // / Turns the current vector into a unit vector.
    // / </summary>
    public static void normalize(float[] vector2) {
        float x = vector2[0];
        float y = vector2[1];
        float num2 = (x * x) + (y * y);
        float num = (float) (1 / Math.sqrt(num2));
        vector2[0] *= num;
        vector2[1] *= num;
    }

    // / <summary>
    // / Rotate a vector by a angle
    // / </summary>
    // / <param name="v">The original vector</param>
    // / <param name="rotation">The angle</param>
    // / <returns>The rotated vector</returns>
    public static void RotateVector(float[] vector, float rotation) {
        float M11 = (float) Math.cos(rotation);
        float M12 = (float) Math.sin(rotation);
        float M21 = (float) -Math.sin(rotation);
        float M22 = (float) Math.cos(rotation);
        float x = vector[0] * M11 + vector[1] * M21;
        float y = vector[0] * M12 + vector[1] * M22;
        vector[0] = x;
        vector[1] = y;
    }

    // / Calculate the shortest distance between point and line
    // / find the vertical point on the line, and the distance is the length
    // between them
    public static float DistanceBetweenPointLine(float startX, float startY, float endX, float endY, float pointX, float pointY) {
        float segmentX = endX - startX;
        float segmentY = endY - startY;
        float sideX = pointX - startX;
        float sideY = pointY - startY;

        float f = dot(segmentX, segmentY, sideX, sideY);

        float d = lengthSquare(segmentX, segmentY);

        f /= d;

        // project point is in the segment
        float projectX = startX + f * segmentX;
        float projectY = startY + f * segmentY;

        return length(pointX - projectX, pointY - projectY);
    }

    public static boolean testRange(float guard1, float guard2, float testValue) {
        return (testValue - guard1) * (guard2 - testValue) >= -0.1f;
    }

    public static boolean intersectOfLineSegment(float[] segment, float[] line, float[] intersect) {
        if (intersectOfLines(segment, line, intersect)) {
            return testRange(segment[0], segment[2], intersect[0]) && testRange(segment[1], segment[3], intersect[1]);
        } else {
            return false;
        }
    }

    public static boolean intersectOfSegments(float[] segment1, float[] segment2, float[] intersect) {
        if (intersectOfLines(segment1, segment2, intersect)) {
            return testRange(segment1[0], segment1[2], intersect[0]) && testRange(segment1[1], segment1[3], intersect[1]) && testRange(segment2[0], segment2[2], intersect[0])
                    && testRange(segment2[1], segment2[3], intersect[1]);
        } else {
            return false;
        }
    }

    public static boolean insideConvex(float[] convex, float x, float y) {
        int intersectCount = 0;
        line[0] = x;
        line[1] = y;
        line[2] = x + 10000;
        line[3] = y;
        for (int i = 0; i < convex.length / 2 - 1; i++) {
            segment[0] = convex[i * 2];
            segment[1] = convex[i * 2 + 1];
            segment[2] = convex[i * 2 + 2];
            segment[3] = convex[i * 2 + 3];
            if (intersectOfSegments(segment, line, intersect)) {
                intersectCount++;
            }
        }

        return intersectCount % 2 == 1;
    }

    // line: [0]x1, [1]y1, [2]x2, [3]y2
    // intersect: x, y
    public static boolean intersectOfLines(float[] line1, float[] line2, float[] intersect) {
        double d = (line2[3] - line2[1]) * (line1[2] - line1[0]) - (line2[2] - line2[0]) * (line1[3] - line1[1]);

        /* n_a and n_b are calculated as seperate values for readability */
        double n_a = (line2[2] - line2[0]) * (line1[1] - line2[1]) - (line2[3] - line2[1]) * (line1[0] - line2[0]);
        // double n_b =
        // (line1[2] - line1[0]) * (line1[1] - line2[1]) -
        // (line1[3] - line1[1]) * (line1[0] - line2[0]);

        /*
         * Make sure there is not a division by zero - this also indicates that
         * the lines are parallel.
         * 
         * If n_a and n_b were both equal to zero the lines would be on top of
         * each other (coincidental). This check is not done because it is not
         * necessary for this implementation (the parallel check accounts for
         * this).
         */
        if (Math.abs(d) < 0.0001f) {
            return false;
        }

        /*
         * Calculate the intermediate fractional point that the lines
         * potentially intersect.
         */
        double ua = n_a / d;
        // double ub = n_b / d;

        intersect[0] = (float) (line1[0] + ua * (line1[2] - line1[0]));
        intersect[1] = (float) (line1[1] + ua * (line1[3] - line1[1]));
        return true;
    }

    // angle is measured in radius
    public static float reflectAngle(float angle, float normal) {
        return constrain2Pi(2 * normal - angle + PI);
    }

    public static int largestCommonDivisor(int num1, int num2) {
        int m, n, t;
        if (num1 > num2) {
            m = num1;
            n = num2;
        } else {
            m = num2;
            n = num1;
        }

        while (m % n != 0) {
            t = n;
            n = m % n;
            m = t;
        }

        return n;
    }

    public static int getDigitCount(int num) {
        int count = 1;
        num /= 10;
        while (num != 0) {
            num /= 10;
            count++;
        }
        return count;
    }

    public static int calLogistic(double ra, double rb, double sa, int k) {
        double diffR = rb - ra;
        double ea = 0;
        ea = 1.0 / ((1 + Math.pow(10, diffR * 1.0 / 400)));
        return (int) (ra + k * (sa - ea));

    }

    public static boolean isNumeric(String str) {
        return NumberUtils.isNumber(str);
    }

    public static Integer parseInt(String str) {
        try {
            Integer d = Integer.parseInt(str);
            return d;
        } catch (NumberFormatException nfe) {
            throw nfe;
        }
    }

    public static Long parseLong(Object str) {
        try {
            return Long.parseLong(String.valueOf(str));
        } catch (NumberFormatException nfe) {
            throw nfe;
        }
    }

    public static Integer parseInt(Object str) {
        return parseInt(String.valueOf(str));
    }

    // 不包括end[start,end)
    public static List<Integer> getRandomIndexList(int count, int start, int end) {
        List<Integer> retList = MathUtils.getRandomIndexList(count, end - start);
        int size = retList.size();
        for (int i = 0; i < size; i++) {
            retList.set(i, retList.get(i) + start);
        }
        return retList;
    }

    public static List<Integer> getRandomIndexList(int count, int totalSize) {
        if (totalSize <= 2 * count || totalSize < 1000) {
            List<Integer> list = new ArrayList<Integer>();
            for (int i = 0; i < totalSize; i++) {
                list.add(i);
            }
            Collections.shuffle(list);
            if (count >= totalSize) {
                return list;
            }
            return list.subList(0, count);
        }

        List<Integer> index = new ArrayList<Integer>();
        for (int countIndex = 0; countIndex < count; countIndex++) {
            int randomIndex = ServerUtility.randomInt(totalSize);
            boolean find = false;
            for (int j = 0; j < index.size();) {
                if (randomIndex < index.get(j)) {
                    index.add(j, randomIndex);
                    find = true;
                    break;
                } else if (randomIndex == index.get(j)) {
                    randomIndex++;
                    if (randomIndex >= totalSize) {
                        randomIndex = randomIndex % totalSize;
                        j = 0;
                    }
                } else {
                    j++;
                }

            }

            if (!find) {
                index.add(randomIndex);
            }

        }
        return index;
    }

    /**
     * 对概率数组进行归一化
     * 
     * @param prob
     */
    public static void normalizeProb(double[] prob) {
        double total = 0;
        for (double d : prob) {
            total += d;
        }
        for (int i = 0; i < prob.length; ++i) {
            prob[i] /= total;
        }
    }

    /**
     * range[0] = prob[0] range[1] = range[0] + prob[1] range[2] = range[1] +
     * prob[2] .... 简化后面的概率计算
     * 
     * @param prob
     *            必须要进行归一化处理
     * @return
     */
    public static double[] createRangeArray(double[] prob) {
        double[] range = new double[prob.length];
        range[0] = prob[0];
        for (int i = 1; i < prob.length; ++i) {
            range[i] = range[i - 1] + prob[i];
        }
        return range;
    }

    public static int getRandomIndexByRange(double[] range) {
        double prob = Math.random();
        for (int i = 0; i < range.length; ++i) {
            if (prob < range[i]) {
                return i;
            }
        }
        return range.length - 1;
    }

    public static int getRandomIndexByRange(double[] range, Random rand) {
        double prob = rand.nextDouble();
        for (int i = 0; i < range.length; ++i) {
            if (prob < range[i]) {
                return i;
            }
        }
        return range.length - 1;
    }

    public static long mergeTwoInt(int a, int b) {
        return ((long) (a * 1L) << 32) + b;
    }

    public static Integer[] splitLongToInt(long val) {
        int high = (int) ((val >> 32) & 0xffffffffl);
        int low = (int) (val & 0xffffffffl);
        return new Integer[] { high, low };
    }

    private static float[] intersect = new float[2];
    private static float[] line = new float[4];
    private static float[] segment = new float[4];
}
