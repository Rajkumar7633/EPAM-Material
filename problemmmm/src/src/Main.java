//
// Source code recreated from a .class file by IntelliJ IDEA
// (powered by FernFlower decompiler)
//

import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class Main {
    public static void main(String[] var0) {
        OrderAnalyticsService var1 = new OrderAnalyticsService();
        Order var2 = new Order(1L, "C001", "Asha", LocalDateTime.now().minusDays(2L), OrderStatus.DELIVERED, new Payment(PaymentMode.UPI, PaymentStatus.SUCCESS, (double)500.0F), List.of(new OrderItem("P01", "T-Shirt", "Fashion", 2, (double)200.0F), new OrderItem("P02", "Cap", "Fashion", 1, (double)100.0F)), Optional.empty());
        Order var3 = new Order(2L, "C002", "Bala", LocalDateTime.now().minusDays(1L), OrderStatus.CANCELLED, new Payment(PaymentMode.CARD, PaymentStatus.PENDING, (double)0.0F), List.of(new OrderItem("P03", "Shoes", "Fashion", 1, (double)1500.0F)), Optional.of(new Coupon("SAVE100", (double)100.0F)));
        Order var4 = new Order(3L, "C003", "Charan", LocalDateTime.now().minusHours(10L), OrderStatus.PROCESSING, new Payment(PaymentMode.NET_BANKING, PaymentStatus.FAILED, (double)0.0F), List.of(new OrderItem("P04", "Headphones", "Electronics", 1, (double)2500.0F)), Optional.empty());
        Order var5 = new Order(4L, "C002", "Bala", LocalDateTime.now().minusHours(2L), OrderStatus.CANCELLED, new Payment(PaymentMode.WALLET, PaymentStatus.PENDING, (double)0.0F), List.of(new OrderItem("P05", "Bottle", "Home", 2, (double)150.0F)), Optional.empty());
        List var6 = List.of(var2, var3, var4, var5);
        PrintStream var10000 = System.out;
        List var10001 = var1.findZeroRevenueCustomers(var6);

        var10000.println("Zero-revenue customers (no SUCCESS payments): " + String.valueOf(var10001));
        var10000 = System.out;
        double var8 = var1.calculateRevenueLeakage(var6);
        var10000.println("Revenue leakage (cancelled + failed payments): " + var8);
    }
}
