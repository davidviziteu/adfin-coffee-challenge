import coffee.Coffee;
import coffeeAddons.AddonAdapter;
import coffeeAddons.CoffeeAddon;
import order.CoffeeOrder;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Collectors;

// Reads and writes are atomic for reference variables and for most primitive variables (all types except long and double).
// https://edu.info.uaic.ro/programare-avansata/slides/en/concurrency_slide_en.pdf

// i have no idea why this file is formatted completely differently from the rest of the code

final class Stats {
        private final LongAdder totalOrders = new LongAdder();
        private float totalSold = 0f;
        private final ConcurrentMap<String, LongAdder> coffeeNameStatistics = new ConcurrentHashMap<>();
        private final ConcurrentMap<String, LongAdder> coffeeAddonStatistics = new ConcurrentHashMap<>();
        private final LongAdder failures = new LongAdder();
        private final List<CoffeeAddon> coffeeAddonList;

        public Stats(List<Coffee> coffeeList, List<CoffeeAddon> coffeeAddonList) {
                this.coffeeAddonList = coffeeAddonList;

                for (var c : coffeeList) {
                        coffeeNameStatistics.computeIfAbsent(c.getName(), _ -> new LongAdder());
                }
                for (var ca : coffeeAddonList) {
                        coffeeAddonStatistics.computeIfAbsent(ca.getName(), _ -> new LongAdder());
                }
        }

        void recordSuccess(Coffee coffee, CoffeeOrder order) {
                totalOrders.increment();
                totalSold += coffee.getPrice();

                coffeeNameStatistics.computeIfAbsent(coffee.getName(), _ -> new LongAdder()).increment();

                for (var o : order.addonSelections()) {
                        totalSold += AddonAdapter.toPrice(o, coffeeAddonList);
                        coffeeAddonStatistics
                                        .computeIfAbsent(AddonAdapter.toName(o, coffeeAddonList), _ -> new LongAdder())
                                        .increment();
                }
        }

        void recordFailure() {
                failures.increment();
        }

        Map<String, Long> coffeeNameStatistics() {
                return coffeeNameStatistics
                                .entrySet()
                                .stream()
                                .collect(
                                                Collectors.toUnmodifiableMap(
                                                                Map.Entry::getKey,
                                                                e -> e.getValue().sum()));
        }

        Map<String, Long> coffeeAddonStatistics() {
                return coffeeAddonStatistics
                                .entrySet()
                                .stream()
                                .collect(
                                                Collectors.toUnmodifiableMap(
                                                                Map.Entry::getKey,
                                                                e -> e.getValue().sum()));
        }

        long totalOrders() {
                return totalOrders.sum();
        }

        long failures() {
                return failures.sum();
        }

        @Override
        public String toString() {
                StringBuilder sb = new StringBuilder();
                sb.append("=== Coffee Machine Statistics ===\n");
                sb.append("Total Orders: ").append(totalOrders()).append("\n");
                sb.append("Total Revenue: $").append(String.format("%.2f", totalSold)).append("\n");
                sb.append("Failed Orders: ").append(failures()).append("\n");
                sb.append("Success Rate: ").append(String.format("%.1f%%",
                                totalOrders() > 0 ? (double) (totalOrders() - failures()) / totalOrders() * 100 : 0))
                                .append("\n\n");

                sb.append("Coffee Sales:\n");
                coffeeNameStatistics().forEach((coffee, count) -> sb.append("  ").append(coffee).append(": ")
                                .append(count).append(" orders\n"));

                sb.append("\nAddon Usage:\n");
                coffeeAddonStatistics().forEach((addon, count) -> sb.append("  ").append(addon).append(": ")
                                .append(count).append(" times\n"));

                return sb.toString();
        }
}