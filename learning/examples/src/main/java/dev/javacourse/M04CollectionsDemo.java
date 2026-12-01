package dev.javacourse;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** 第 13～16 课：精确数值、时间、泛型集合和稳定分组。 */
public final class M04CollectionsDemo {
    record Order(String id, String customer, BigDecimal cents) {
        Order {
            if (id.isBlank() || customer.isBlank() || cents.signum() < 0) {
                throw new IllegalArgumentException("非法订单");
            }
        }
    }

    static Map<String, BigDecimal> totalByCustomer(List<Order> orders) {
        Map<String, BigDecimal> totals = new LinkedHashMap<>();
        for (Order order : orders) {
            totals.merge(order.customer(), order.cents(), BigDecimal::add);
        }
        return java.util.Collections.unmodifiableMap(totals);
    }

    static List<BigDecimal> split(BigDecimal amount, int parts) {
        if (parts <= 0 || amount.signum() < 0 || amount.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("金额须为非负且最多两位小数，份数必须为正");
        }
        BigDecimal base = amount.divide(BigDecimal.valueOf(parts), 2, RoundingMode.DOWN);
        BigDecimal remainder = amount.subtract(base.multiply(BigDecimal.valueOf(parts)));
        BigDecimal cent = new BigDecimal("0.01");
        java.util.ArrayList<BigDecimal> result = new java.util.ArrayList<>();
        for (int i = 0; i < parts; i++) {
            if (remainder.signum() > 0) {
                result.add(base.add(cent));
                remainder = remainder.subtract(cent);
            } else {
                result.add(base);
            }
        }
        return List.copyOf(result);
    }

    public static void main(String[] args) {
        List<Order> orders = List.of(
                new Order("O-1", "Ada", new BigDecimal("10.00")),
                new Order("O-2", "Ada", new BigDecimal("2.50")),
                new Order("O-3", "Lin", new BigDecimal("3.00")));
        System.out.println(totalByCustomer(orders));
        List<BigDecimal> shares = split(new BigDecimal("10.01"), 3);
        if (!shares.equals(List.of(new BigDecimal("3.34"), new BigDecimal("3.34"), new BigDecimal("3.33")))) {
            throw new AssertionError("金额分摊错误");
        }
        System.out.println("split=" + shares);
        DateTimeFormatter format = DateTimeFormatter.ISO_OFFSET_DATE_TIME;
        Instant instant = Instant.parse("2026-11-27T12:00:00Z");
        System.out.println("Shanghai=" + format.format(instant.atZone(ZoneId.of("Asia/Shanghai"))));
        System.out.println("Tokyo=" + format.format(instant.atZone(ZoneId.of("Asia/Tokyo"))));
    }
}
