//package MentorPr;
//
//import java.util.*;
//import java.util.stream.*;
//import java.util.function.*;
//import java.time.*;
//
//public class Streampro {
//
//    record Transaction(String id, String customerId, double amount, LocalDate date, String category) {}
//    record Customer(String id, String name, String tier, List<String> tags) {}
//
//    public static void main(String[] args) {
//        List<Customer> customers = List.of(
//                new Customer("C1", "Acme Corp", "GOLD", List.of("retail", "electronics")),
//                new Customer("C2", "TechStart", "SILVER", List.of("software", "startup")),
//                new Customer("C3", "MegaMart", "PLATINUM", List.of("retail", "wholesale")),
//                new Customer("C4", "DataFlow", "GOLD", List.of("software", "enterprise")),
//                new Customer("C5", "QuickShip", "SILVER", List.of("logistics", "startup"))
//        );
//
//        List<Transaction> transactions = List.of(
//                new Transaction("T1", "C1", 5000, LocalDate.of(2024, 1, 15), "purchase"),
//                new Transaction("T2", "C1", 3200, LocalDate.of(2024, 2, 10), "purchase"),
//                new Transaction("T3", "C2", 1500, LocalDate.of(2024, 1, 20), "subscription"),
//                new Transaction("T4", "C3", 25000, LocalDate.of(2024, 3, 5), "purchase"),
//                new Transaction("T5", "C2", 800, LocalDate.of(2024, 2, 28), "refund"),
//                new Transaction("T6", "C4", 12000, LocalDate.of(2024, 1, 8), "purchase"),
//                new Transaction("T7", "C3", 8000, LocalDate.of(2024, 2, 14), "purchase"),
//                new Transaction("T8", "C5", 2200, LocalDate.of(2024, 3, 1), "subscription"),
//                new Transaction("T9", "C1", -1000, LocalDate.of(2024, 3, 10), "refund"),
//                new Transaction("T10", "C4", 4500, LocalDate.of(2024, 3, 15), "purchase")
//        );
//
//        // Create map of customerId -> Customer for easy lookup
//        Map<String, Customer> customerMap = customers.stream().collect(Collectors.toMap(Customer::id,c -> c));
//
//        // 1. Total revenue per customer (excluding refunds)
//        Map<String, Double> revenueByCustomer =
//                transactions.stream().filter(t -> !t.category().equals("refund")).collect(Collectors.toMap(
//                        Transaction::customerId,
//                        Transaction::amount,
//                        Double::sum
//                ));
//                System.out.println("1. Revenue by customer: " + revenueByCustomer);
//
//
//        // 2. Top 3 customers by total spending
//        List<String> topSpenders =
//                revenueByCustomer.entrySet().stream().sorted(Map.Entry.<String, Double>comparingByValue().reversed())
//                                .limit(3)
//                                        .map(Map.Entry::getKey)
//                                                .toList();
//                System.out.println("\n2. Top 3 spenders: " + topSpenders);
//
//        // 3. Monthly transaction totals
//        Map<YearMonth, Double> monthlyTotals = transactions.stream()
//                        .collect(Collectors.groupingBy(
//                                t -> YearMonth.from(t.date()),
//                                Collectors.mapping(
//                                        Transaction::amount,
//                                        Collectors.summingDouble(Double::doubleValue)
//                                )
//                        ));
//                System.out.println("\n3. Monthly totals: " + monthlyTotals);
//
//        // 4. Customers with "startup" tag who made purchases > $1000
//        List<String> startupBigSpenders =
//                transactions.stream()
//                                .filter(t -> t.category().equals("purchase"))
//                                .filter(t -> t.amount() > 1000)
//                                .map(t -> customerMap.get(t.customerId()))
//                                .filter(c -> c.tags().contains("startup"))
//                                .map(Customer::name)
//                                .distinct()
//                                .toList();
//                System.out.println("\n4. Startup big spenders: " + startupBigSpenders);
//
//        // 5. Inverse map: tag -> set of customer names
//        Map<String, Set<String>> tagToCustomers =
//                System.out.println("\n5. Tag to customers: " + tagToCustomers);
//
//        // 6. Average transaction amount by tier
//        Map<String, Double> avgByTier =
//                System.out.println("\n6. Avg transaction by tier: " + avgByTier);
//
//        // 7. Transactions grouped by category with count and total
//        Map<String, DoubleSummaryStatistics> categoryStats =
//                System.out.println("\n7. Category stats:");
//        categoryStats.forEach((cat, stats) ->
//                System.out.printf("   %s: count=%d, total=%.2f%n", cat, stats.getCount(), stats.getSum()));
//
//        // 8. Find if all PLATINUM customers made at least one purchase
//        boolean allPlatinumActive =
//                System.out.println("\n8. All PLATINUM customers active: " + allPlatinumActive);
//
//        // 9. Collect customer names by tier into sorted sets
//        Map<String, TreeSet<String>> namesByTier =
//                System.out.println("\n9. Names by tier (sorted): " + namesByTier);
//
//        // 10. Running balance simulation using reduce
//        double netBalance =
//                System.out.printf("%n10. Net balance: $%,.2f%n", netBalance);
//    }
//}
