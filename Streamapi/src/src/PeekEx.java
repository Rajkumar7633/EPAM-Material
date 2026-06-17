import java.util.*;

class Order {
    int price;

    Order(int price) {
        this.price = price;
    }

    int getPrice() {
        return price;
    }
}

public class PeekEx {
    public static void main(String[] args) {

        List<Order> orders = List.of(
                new Order(100),
                new Order(200)
        );

        orders.stream()
                .peek(o -> System.out.println("Order received: " + o.getPrice()))
                .map(o -> o.getPrice() * 2)
                .peek(p -> System.out.println("After tax: " + p))
                .forEach(System.out::println);
    }
}
