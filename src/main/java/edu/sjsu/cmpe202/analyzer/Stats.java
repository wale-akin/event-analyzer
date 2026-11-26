package edu.sjsu.cmpe202.analyzer;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

public final class Stats {

    private Stats() {
    }

    public static double average(List<Double> values) {
        return values.stream().mapToDouble(Double::doubleValue).average().orElse(0);
    }

    public static double median(List<Double> sorted) {
        int mid = sorted.size() / 2;
        return sorted.size() % 2 == 1 ? sorted.get(mid) : (sorted.get(mid - 1) + sorted.get(mid)) / 2;
    }

    public static double stdDev(List<Double> values) {
        double mean = average(values);
        double sum_sq = values.stream().mapToDouble(v -> (v - mean) * (v - mean)).sum();
        return Math.sqrt(sum_sq / values.size());
    }

    public static long percentile(List<Long> sorted, int p) {
        return sorted.get((int) Math.ceil(p / 100.0 * sorted.size()) - 1);
    }

    public static Number round1(double value) {
        BigDecimal rounded = BigDecimal.valueOf(value).setScale(1, RoundingMode.HALF_UP);
        if (rounded.stripTrailingZeros().scale() <= 0) {
            return rounded.longValue();
        }
        return rounded.doubleValue();
    }
}
