import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class OrderAnalyticsService extends AbstractOrderAnalyticsService {

    // Customers with no successful payments
    @Override
    public List<String> findZeroRevenueCustomers(List<Order> orders) {

        Map<String, Boolean> set = orders.stream()
                .collect(Collectors.toMap(
                        Order::getCustomerId,
                        o -> o.getPayment() != null && o.getPayment().getStatus() == PaymentStatus.SUCCESS,
                        (existing, next) -> existing || next
                ));
        return set.entrySet().stream()
                .filter(e -> !e.getValue())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    // Revenue lost due to cancelled or failed payments
    @Override
    public double calculateRevenueLeakage(List<Order> orders) {
        return orders.stream()
                .filter(o -> o.getStatus() == OrderStatus.CANCELLED
                        || (o.getPayment() != null && o.getPayment().getStatus() == PaymentStatus.FAILED))
                .mapToDouble(this::expectedOrderAmount)
                .sum();
    }

    private double expectedOrderAmount(Order order) {
        double itemsTotal = order.getItems().stream()
                .mapToDouble(OrderItem::getTotalPrice)
                .sum();

        Optional<Coupon> coupon = order.getCoupon();
        double discount = coupon.map(Coupon::getDiscountAmount).orElse(0.0);

        return Math.max(0.0, itemsTotal - discount);
    }

    // Highest revenue product per category

    @Override
    public Map<String, String> findTopProductPerCategory(List<Order> orders) {
        return orders.stream()
                .flatMap(order -> order.getItems().stream()).collect(Collectors.groupingBy(
                OrderItem::getCategory,
                Collectors.collectingAndThen(
                        Collectors.toMap(
                                OrderItem::getCategory,
                                OrderItem::getTotalPrice,
                                Double::sum
                        ),revenueProd -> revenueProd.entrySet().stream().
                                max(Map.Entry.comparingByValue()).map(Map.Entry::getKey).orElse(null)
                )
                ));
    }
}
