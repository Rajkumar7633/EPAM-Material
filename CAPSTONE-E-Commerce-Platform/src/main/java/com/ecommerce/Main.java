package com.ecommerce;

import com.ecommerce.decorator.DiscountedProduct;
import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.factory.ProductFactory;
import com.ecommerce.factory.UserFactory;
import com.ecommerce.model.Cart;
import com.ecommerce.model.Order;
import com.ecommerce.model.Product;
import com.ecommerce.model.User;
import com.ecommerce.service.CartService;
import com.ecommerce.service.ICartService;
import com.ecommerce.service.IOrderService;
import com.ecommerce.service.IProductService;
import com.ecommerce.service.IUserService;
import com.ecommerce.service.OrderService;
import com.ecommerce.service.ProductService;
import com.ecommerce.service.UserService;
import com.ecommerce.strategy.CategorySearchStrategy;
import com.ecommerce.strategy.NameSearchStrategy;
import com.ecommerce.strategy.PriceRangeSearchStrategy;
import com.ecommerce.strategy.SearchStrategy;

import java.util.List;
import java.util.Optional;

/**
 * Main demonstration class for the E-Commerce Platform.
 *
 * Demonstrates: OOP principles, SOLID principles, Design Patterns (Factory,
 * Builder, Strategy, Decorator),
 * Java 8 features (Streams, Optional, Lambdas), and comprehensive business
 * logic.
 *
 * JAVA 8 FEATURES:
 * - Stream API: Used throughout services for data processing
 * - Lambda Expressions: Functional interfaces and stream operations
 * - Optional: Null-safe operations in service methods
 * - Method References: Clean functional programming constructs
 *
 * COLLECTIONS FRAMEWORK:
 * - List: For ordered collections of products, orders, etc.
 * - Set: For unique collections (not extensively used but available)
 * - Map: For key-value storage in services (userId->User, productId->Product)
 *
 * ERROR HANDLING:
 * - Custom Exceptions: InsufficientStockException, ProductNotFoundException,
 * etc.
 * - Try-catch blocks: Proper exception handling in business logic
 * - Validation: Input validation throughout the application
 */
public class Main {

    /**
     * Main method demonstrating all e-commerce platform features.
     * 
     * @param args Command line arguments (not used)
     */
    public static void main(String[] args) {
        System.out.println("=== E-Commerce Platform Demo ===\n");

        // Dependency injection with interface-based design
        IProductService productService = new ProductService();
        IUserService userService = new UserService();
        ICartService cartService = new CartService(productService);
        IOrderService orderService = new OrderService(productService, cartService);

        // ===== PRODUCT MANAGEMENT =====
        System.out.println("1. PRODUCT MANAGEMENT");
        System.out.println("-------------------");

        Product laptop = ProductFactory.createElectronicsProduct("Gaming Laptop", 1299.99, 10);
        Product phone = ProductFactory.createElectronicsProduct("Smartphone", 799.99, 25);
        Product shirt = ProductFactory.createClothingProduct("Cotton T-Shirt", 29.99, 50);
        Product jeans = ProductFactory.createClothingProduct("Denim Jeans", 59.99, 30);
        Product book = ProductFactory.createBooksProduct("Java Programming", 49.99, 100);

        productService.addProduct(laptop);
        productService.addProduct(phone);
        productService.addProduct(shirt);
        productService.addProduct(jeans);
        productService.addProduct(book);

        System.out.println("✓ Added " + productService.getProductCount() + " products to catalog");
        System.out.println();

        // ===== USER MANAGEMENT =====
        System.out.println("2. USER MANAGEMENT");
        System.out.println("------------------");

        User user1 = UserFactory.createUser("john_doe", "password123",
                "john@example.com", "John Doe",
                "123 Main St", "555-0001");
        User user2 = UserFactory.createUser("jane_smith", "securepass",
                "jane@example.com", "Jane Smith");

        userService.registerUser(user1);
        userService.registerUser(user2);

        System.out.println("✓ Registered " + userService.getUserCount() + " users");
        System.out.println();

        // ===== USER AUTHENTICATION =====
        System.out.println("3. USER AUTHENTICATION");
        System.out.println("---------------------");

        Optional<User> authenticatedUser = userService.authenticateUser("john_doe", "password123");
        if (authenticatedUser.isPresent()) {
            System.out.println("✓ User authenticated: " + authenticatedUser.get().getFullName());
        }
        System.out.println();

        // ===== PRODUCT SEARCH (Strategy Pattern) =====
        System.out.println("4. PRODUCT SEARCH (Strategy Pattern)");
        System.out.println("------------------------------------");

        SearchStrategy nameSearch = new NameSearchStrategy("laptop");
        List<Product> laptops = productService.searchProducts(nameSearch);
        System.out.println("✓ Search by name 'laptop': " + laptops.size() + " results");

        SearchStrategy categorySearch = new CategorySearchStrategy("Electronics");
        List<Product> electronics = productService.searchProducts(categorySearch);
        System.out.println("✓ Search by category 'Electronics': " + electronics.size() + " results");

        SearchStrategy priceSearch = new PriceRangeSearchStrategy(50.0, 100.0);
        List<Product> midRange = productService.searchProducts(priceSearch);
        System.out.println("✓ Search by price range $50-$100: " + midRange.size() + " results");
        System.out.println();

        DiscountedProduct discountedLaptop = new DiscountedProduct(laptop, 15.0);
        System.out.println("✓ " + discountedLaptop.getDescription());
        System.out.println("  Savings: $" + String.format("%.2f", discountedLaptop.getDiscountAmount()));
        System.out.println();

        // ===== SHOPPING CART OPERATIONS =====
        System.out.println("6. SHOPPING CART OPERATIONS");
        System.out.println("---------------------------");

        String userId = user1.getId();

        cartService.addItemToCart(userId, laptop.getId(), 1);
        cartService.addItemToCart(userId, shirt.getId(), 3);
        cartService.addItemToCart(userId, book.getId(), 2);

        Cart cart = cartService.getCart(userId).get();
        System.out.println("✓ Added items to cart");
        System.out.println("  Total items: " + cart.getTotalItemCount());
        System.out.println("  Total price: $" + String.format("%.2f", cart.getTotalPrice()));
        System.out.println();

        // ===== ORDER PROCESSING =====
        System.out.println("7. ORDER PROCESSING");
        System.out.println("------------------");

        try {
            Order order = orderService.placeOrder(userId);
            System.out.println("✓ Order placed successfully!");
            System.out.println("  Order ID: " + order.getOrderId());
            System.out.println("  Total Amount: $" + String.format("%.2f", order.getTotalAmount()));
            System.out.println("  Status: " + order.getStatus());
            System.out.println("  Items: " + order.getTotalItemCount());
        } catch (InsufficientStockException e) {
            System.out.println("✗ Order failed: " + e.getMessage());
        }
        System.out.println();

        // ===== ORDER HISTORY =====
        System.out.println("8. ORDER HISTORY");
        System.out.println("---------------");

        List<Order> orderHistory = orderService.getUserOrderHistory(userId);
        System.out.println("✓ User has " + orderHistory.size() + " order(s)");

        orderHistory.forEach(o -> {
            System.out.println("  - Order " + o.getOrderId() +
                    ": $" + String.format("%.2f", o.getTotalAmount()) +
                    " (" + o.getStatus() + ")");
        });
        System.out.println();

        // ===== JAVA 8 FEATURES SHOWCASE =====
        System.out.println("9. JAVA 8 FEATURES SHOWCASE");
        System.out.println("---------------------------");

        List<Product> sortedProducts = productService.getProductsSortedByPrice(true);
        System.out.println("✓ Products sorted by price (ascending):");
        sortedProducts
                .forEach(p -> System.out.println("  - " + p.getName() + ": $" + String.format("%.2f", p.getPrice())));
        System.out.println();

        Optional<Product> foundProduct = productService.getProductById(laptop.getId());
        foundProduct.ifPresent(p -> System.out.println("✓ Product found: " + p.getName()));
        System.out.println();

        System.out.println("✓ Electronics products with price > $500:");
        productService.getAllProducts().stream()
                .filter(p -> p.getCategory().equals("Electronics"))
                .filter(p -> p.getPrice() > 500)
                .forEach(p -> System.out.println("  - " + p.getName()));
        System.out.println();

        // ===== PLATFORM STATISTICS =====
        System.out.println("10. PLATFORM STATISTICS");
        System.out.println("----------------------");

        System.out.println("✓ Total Products: " + productService.getProductCount());
        System.out.println("✓ Total Users: " + userService.getUserCount());
        System.out.println("✓ Total Orders: " + orderService.getOrderCount());
        System.out.println("✓ Total Revenue: $" + String.format("%.2f", orderService.getTotalRevenue()));

        System.out.println("✓ Low Stock Products (< 20): " +
                productService.getLowStockProducts(20).size());
        System.out.println();

        System.out.println("=== Demo Complete ===");
    }
}
