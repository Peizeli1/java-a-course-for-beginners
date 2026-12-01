package dev.javacourse;

/** 第 01～04 课：入口、数组、基本类型与运算符。 */
public final class M01BasicsDemo {
    private M01BasicsDemo() {
    }

    public static void main(String[] args) {
        int visits = 3;
        double average = (double) visits / 2;
        String level = average >= 1.5 ? "进阶中" : "起步";
        System.out.println("Hello, Java!");
        System.out.printf("visits=%d, average=%.1f, level=%s%n", visits, average, level);
        System.out.println("integerOverflow=" + (Integer.MAX_VALUE + 1));
        System.out.println("safeAddition=" + Math.addExact(20, 22));
    }
}
