import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class meetProblem {

    class Order {
        private Long id;
        private String customerName;
        private List<OrderItem> items;
        private LocalDate orderDate;

        public Order(Long id, String customerName, List<OrderItem> items, LocalDate orderDate) {
            this.id = id;
            this.customerName = customerName;
            this.items = items;
            this.orderDate = orderDate;
        }

        public String getCustomerName() {
            return customerName;
        }

        public List<OrderItem> getItems() {
            return items;
        }
    }

    class OrderItem {
        private String productName;
        private String category;
        private int quantity;
        private double price;

        public OrderItem(String productName, String category, int quantity, double price) {
            this.productName = productName;
            this.category = category;
            this.quantity = quantity;
            this.price = price;
        }

        public int getQuantity() {
            return quantity;
        }

        public double getPrice() {
            return price;
        }
    }

    public List<String> getTop2Customers(List<Order> orders) {
        return orders.stream()
            .collect(Collectors.groupingBy(Order::getCustomerName,
                Collectors.summingDouble(order -> order.getItems().stream()
                    .mapToDouble(item -> item.getQuantity() * item.getPrice())
                    .sum())))
            .entrySet().stream()
            .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
            .limit(2)
            .map(Map.Entry::getKey)
            .collect(Collectors.toList());
    }
}
