package net.bonushc.tplusplus.api.utils;

import org.bukkit.util.NumberConversions;
import org.bukkit.util.Vector;

import net.bonushc.tplusplus.api.Terminator;

import java.text.DecimalFormat;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

public class MathUtils {

    public static final Random RANDOM = new Random();
    public static final DecimalFormat FORMATTER_1 = new DecimalFormat("0.#");
    public static final DecimalFormat FORMATTER_2 = new DecimalFormat("0.##");

    public static float[] fetchYawPitch(Vector dir) {
        double x = dir.getX();
        double z = dir.getZ();

        float[] out = new float[2];

        if (x == 0.0D && z == 0.0D) {
            out[1] = (float) (dir.getY() > 0.0D ? -90 : 90);
        } else {
            double theta = Math.atan2(-x, z);
            out[0] = (float) Math.toDegrees((theta + 6.283185307179586D) % 6.283185307179586D);

            double x2 = NumberConversions.square(x);
            double z2 = NumberConversions.square(z);
            double xz = Math.sqrt(x2 + z2);
            out[1] = (float) Math.toDegrees(Math.atan(-dir.getY() / xz));
        }

        return out;
    }

    public static float fetchPitch(Vector dir) {
        double x = dir.getX();
        double z = dir.getZ();

        float result;

        if (x == 0.0D && z == 0.0D) {
            result = (float) (dir.getY() > 0.0D ? -90 : 90);
        } else {
            double x2 = NumberConversions.square(x);
            double z2 = NumberConversions.square(z);
            double xz = Math.sqrt(x2 + z2);
            result = (float) Math.toDegrees(Math.atan(-dir.getY() / xz));
        }

        return result;
    }

    public static Vector circleOffset(double r) {
        double rad = 2 * Math.random() * Math.PI;

        double x = r * Math.random() * Math.cos(rad);
        double z = r * Math.random() * Math.sin(rad);

        return new Vector(x, 0, z);
    }

    public static boolean isNotFinite(Vector vector) {
        return !NumberConversions.isFinite(vector.getX()) || !NumberConversions.isFinite(vector.getY()) || !NumberConversions.isFinite(vector.getZ());
    }

    public static void clean(Vector vector) {
        if (!NumberConversions.isFinite(vector.getX())) vector.setX(0);
        if (!NumberConversions.isFinite(vector.getY())) vector.setY(0);
        if (!NumberConversions.isFinite(vector.getZ())) vector.setZ(0);
    }

    public static <E> E getRandomSetElement(Set<E> set) {
        return set.isEmpty() ? null : set.stream().skip(RANDOM.nextInt(set.size())).findFirst().orElse(null);
    }

    public static double square(double n) {
        return n * n;
    }

    public static String round1Dec(double n) {
        return FORMATTER_1.format(n);
    }

    public static String round2Dec(double n) {
        return FORMATTER_2.format(n);
    }

    public static List<Map.Entry<Terminator, Integer>> sortByValue(HashMap<Terminator, Integer> hm) {
        List<Map.Entry<Terminator, Integer>> list = new LinkedList<>(hm.entrySet());
        list.sort(Map.Entry.comparingByValue());
        Collections.reverse(list);
        return list;
    }

    public static double generateConnectionValue(List<Double> list, double mutationSize) {
        double[] bounds = getBounds(list, mutationSize);
        return random(bounds[0], bounds[1]);
    }

    public static double generateConnectionValue(List<Double> list) {
        return generateConnectionValue(list, 0);
    }

    public static int clamp(int x, int min, int maxExclusive) {
        return x < min ? min : x >= maxExclusive ? maxExclusive - 1 : x;
    }

    public static float clamp(float x, float min, float maxInclusive) {
        return x < min ? min : x > maxInclusive ? maxInclusive : x;
    }

    public static double clamp(double x, double min, double maxInclusive) {
        return x < min ? min : x > maxInclusive ? maxInclusive : x;
    }

    public static double random(double low, double high) {
        return Math.random() * (high - low) + low;
    }

    public static double remap(double t, double minIn, double maxIn, double minOut, double maxOut) {
        // don't remember if this equation works when min > max, so let's say that behavior is undefined
        double out = (t - minIn) / (maxIn - minIn) * (maxOut - minOut) + minOut;
        return out < minOut ? minOut : out > maxOut ? maxOut : out;
    }

    public static double remapNoClamp(double t, double minIn, double maxIn, double minOut, double maxOut) {
        return (t - minIn) / (maxIn - minIn) * (maxOut - minOut) + minOut;
    }

    public static double remapI(int t, int minIn, int maxIn, double minOut, double maxOut) {
        // don't remember if this equation works when min > max, so let's say that behavior is undefined
        double out = (double)(t - minIn) / (maxIn - minIn) * (maxOut - minOut) + minOut;
        return out < minOut ? minOut : out > maxOut ? maxOut : out;
    }

    public static double remapINoClamp(int t, int minIn, int maxIn, double minOut, double maxOut) {
        return (double)(t - minIn) / (maxIn - minIn) * (maxOut - minOut) + minOut;
    }

    public static double remapL(long t, long minIn, long maxIn, double minOut, double maxOut) {
        // don't remember if this equation works when min > max, so let's say that behavior is undefined
        double out = (double)(t - minIn) / (maxIn - minIn) * (maxOut - minOut) + minOut;
        return out < minOut ? minOut : out > maxOut ? maxOut : out;
    }

    public static double remapLNoClamp(long t, long minIn, long maxIn, double minOut, double maxOut) {
        return (double)(t - minIn) / (maxIn - minIn) * (maxOut - minOut) + minOut;
    }

    public static double sum(List<Double> list) {
        return list.stream().mapToDouble(n -> n).sum();
    }

    public static double min(List<Double> list) {
        if (list.isEmpty()) {
            return 0;
        }

        double min = Double.MAX_VALUE;

        for (double n : list) {
            if (n < min) {
                min = n;
            }
        }

        return min;
    }

    public static double max(List<Double> list) {
        if (list.isEmpty()) {
            return 0;
        }

        double max = 0;

        for (double n : list) {
            if (n > max) {
                max = n;
            }
        }

        return max;
    }

    public static double getMidValue(List<Double> list) {
        return (min(list) + max(list)) / 2D;
    }

    public static double distribution(List<Double> list, double mid) {
        return Math.sqrt(sum(list.stream().map(n -> Math.pow(n - mid, 2)).collect(Collectors.toList())) / list.size());
    }

    public static double[] getBounds(List<Double> list, double mutationSize) {
        double mid = getMidValue(list);
        double dist = distribution(list, mid);
        double p = mutationSize * dist / Math.sqrt(list.size());

        return new double[]{
                mid - p,
                mid + p
        };
    }

    public static double getMutationSize(int generation) {
        int shift = 4;

        if (generation <= shift + 1) {
            return 7.38905609893;
        }

        double a = 0.8;
        double b = -8.5 - shift;
        double c = 2;

        return Math.pow(a, generation + b) + c;
    }
}
