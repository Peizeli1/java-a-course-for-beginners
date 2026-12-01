package dev.javacourse;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** 第 21～24 课：lambda、函数组合、Stream 和确定性收集。 */
public final class M06StreamsDemo {
    record Item(String title, String category, int cents) {
    }

    record Order(String customer, boolean paid, List<Item> items) {
    }

    @FunctionalInterface
    interface StringRule {
        boolean matches(String value);
    }

    static Optional<String> displayName(Map<String, String> users, String id) {
        return Optional.ofNullable(users.get(id))
                .map(String::trim)
                .filter(name -> !name.isEmpty());
    }

    public static void main(String[] args) {
        StringRule present = value -> value != null && !value.isBlank();
        StringRule shortEnough = value -> value != null && value.length() <= 20;
        System.out.println("validName=" + (present.matches("Java") && shortEnough.matches("Java")));
        List<Order> orders = List.of(
                new Order("Ada", true, List.of(new Item("Java", "book", 1000))),
                new Order("Lin", true, List.of(new Item("Coffee", "drink", 700))),
                new Order("Ada", false, List.of(new Item("Tea", "drink", 500))));
        List<String> titles = orders.stream()
                .filter(Order::paid)
                .flatMap(order -> order.items().stream())
                .map(Item::title)
                .distinct()
                .sorted()
                .toList();
        Map<String, Long> counts = orders.stream()
                .collect(Collectors.groupingBy(
                        Order::customer, java.util.LinkedHashMap::new, Collectors.counting()));
        int paidCents = orders.stream()
                .filter(Order::paid)
                .flatMap(order -> order.items().stream())
                .mapToInt(Item::cents)
                .reduce(0, Integer::sum);
        System.out.println("titles=" + titles);
        System.out.println("counts=" + counts);
        System.out.println("paidCents=" + paidCents);
        orders.stream().max(Comparator.comparing(Order::customer)).map(Order::customer)
                .ifPresent(customer -> System.out.println("lastCustomer=" + customer));
    }
}
