package dev.javacourse;

import java.util.Arrays;

/** 第 05～08 课：switch、数组、参数校验、方法设计与重载。 */
public final class M02MethodsDemo {
    record Report(int maximum, int minimum, double average, long passed) {
    }

    private M02MethodsDemo() {
    }

    static Report analyze(int... scores) {
        if (scores == null || scores.length == 0) {
            throw new IllegalArgumentException("至少需要一个成绩");
        }
        int maximum = scores[0];
        int minimum = scores[0];
        long total = 0;
        long passed = 0;
        for (int score : scores) {
            if (score < 0 || score > 100) {
                throw new IllegalArgumentException("非法成绩：" + score);
            }
            maximum = Math.max(maximum, score);
            minimum = Math.min(minimum, score);
            total += score;
            passed += score >= 60 ? 1 : 0;
        }
        return new Report(maximum, minimum, (double) total / scores.length, passed);
    }

    static String level(int score) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("非法成绩：" + score);
        }
        return switch (score / 10) {
            case 10, 9 -> "优秀";
            case 8 -> "良好";
            case 7 -> "中等";
            default -> score >= 60 ? "及格" : "待改进";
        };
    }

    public static void main(String[] args) {
        int[] scores = {82, 95, 76, 58};
        System.out.println(analyze(scores));
        System.out.println("level=" + level(82));
        int[] copy = Arrays.copyOf(scores, scores.length);
        Arrays.sort(copy);
        System.out.println("original=" + Arrays.toString(scores));
        System.out.println("sorted=" + Arrays.toString(copy));
    }
}
