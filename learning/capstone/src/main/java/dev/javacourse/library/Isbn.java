package dev.javacourse.library;

import java.util.Objects;

/** 只实现明确约定的 ISBN 校验，不把长度匹配当成完整 ISBN 登记规则。 */
public record Isbn(String value) {
    public Isbn {
        Objects.requireNonNull(value, "ISBN");
        String normalized = value.strip().replace("-", "").toUpperCase(java.util.Locale.ROOT);
        if (!normalized.matches("[0-9X]{13}")) {
            throw new IllegalArgumentException("本项目使用 13 位 ISBN，可包含连字符");
        }
        int sum = 0;
        for (int i = 0; i < 13; i++) {
            char character = normalized.charAt(i);
            if (character < '0' || character > '9') {
                throw new IllegalArgumentException("13 位 ISBN 只能包含数字和连字符");
            }
            sum += (character - '0') * (i % 2 == 0 ? 1 : 3);
        }
        if (sum % 10 != 0) {
            throw new IllegalArgumentException("ISBN 校验位不正确");
        }
        value = normalized;
    }
}
