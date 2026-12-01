package dev.javacourse;

/** 第 33～36 课：不依赖测试库的轻量行为验证与禁止失败吞没示例。 */
public final class M09QualityDemo {
    record Grade(String label) {
        Grade {
            if (!label.equals("优秀") && !label.equals("及格") && !label.equals("待改进")) {
                throw new IllegalArgumentException("非法等级");
            }
        }
    }

    private M09QualityDemo() {
    }

    static Grade classify(int score) {
        if (score < 0 || score > 100) {
            throw new IllegalArgumentException("成绩必须在 0～100");
        }
        return new Grade(score >= 90 ? "优秀" : score >= 60 ? "及格" : "待改进");
    }

    static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void main(String[] args) {
        check(classify(0).label().equals("待改进"), "最低分分类错误");
        check(classify(60).label().equals("及格"), "及格边界错误");
        check(classify(90).label().equals("优秀"), "优秀边界错误");
        try {
            classify(101);
            throw new AssertionError("非法分数未被拒绝");
        } catch (IllegalArgumentException expected) {
            System.out.println("rejected=" + expected.getMessage());
        }
        System.out.println("All quality checks passed.");
    }
}
