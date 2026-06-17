package com.officesupply.config;

import com.officesupply.models.Inventory;
import com.officesupply.models.User;
import com.officesupply.repositories.InventoryRepository;
import com.officesupply.repositories.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final InventoryRepository inventoryRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, InventoryRepository inventoryRepository,
                           PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.inventoryRepository = inventoryRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        seedUsers();
        seedInventory();
    }

    private void seedUsers() {
        if (userRepository.count() == 0) {
            User admin = new User();
            admin.setEmail("admin@company.com");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole("ADMIN");
            userRepository.save(admin);

            User employee = new User();
            employee.setEmail("emp@company.com");
            employee.setPassword(passwordEncoder.encode("emp123"));
            employee.setRole("EMPLOYEE");
            userRepository.save(employee);

            System.out.println("✅ Users seeded:");
            System.out.println("   👑 admin@company.com / admin123  (ADMIN)");
            System.out.println("   👤 emp@company.com   / emp123    (EMPLOYEE)");
        }
    }

    private void seedInventory() {
        if (inventoryRepository.count() == 0) {
            String[][] items = {
                {"Pens", "100"}, {"Notebooks", "50"}, {"Staplers", "20"},
                {"Paper (reams)", "30"}, {"Markers", "40"}, {"Folders", "25"},
                {"Scissors", "15"}, {"Tape", "35"}, {"Sticky Notes", "60"},
                {"Binders", "18"}, {"Highlighters", "45"}, {"Envelopes", "80"}
            };
            for (String[] item : items) {
                Inventory inv = new Inventory();
                inv.setItemName(item[0]);
                inv.setQuantity(Integer.parseInt(item[1]));
                inventoryRepository.save(inv);
            }
            System.out.println("✅ Inventory seeded with " + items.length + " items");
        }
    }
}
