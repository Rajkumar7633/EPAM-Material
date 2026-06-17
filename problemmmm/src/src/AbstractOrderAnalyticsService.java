import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public abstract class AbstractOrderAnalyticsService {
    // Customers with no successful payments

    public List<String> findZeroRevenueCustomers(List<Order> orders) {
        Set<String> set =
                orders.stream()
                        .filter(o -> o.getPayment() != null
                                && o.getPayment().getStatus() == PaymentStatus.SUCCESS)
                        .map(Order::getCustomerId)
                        .collect(Collectors.toSet());

        return orders.stream()
                .map(Order::getCustomerId)
                .filter(id -> !set.contains(id))
                .distinct()
                .collect(Collectors.toList());
    }


    // Revenue lost due to cancelled or failed payments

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
    public abstract Map<String, String> findTopProductPerCategory(List<Order> orders);
}

