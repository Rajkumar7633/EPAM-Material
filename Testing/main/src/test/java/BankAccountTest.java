import org.example.Test1.BankAccount;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;
public class BankAccountTest {

    private BankAccount account;

    @BeforeAll
    static  void initDatabase(){
        System.out.println("Connected to test database");
    }

    @BeforeEach
    void setUp(){
        // run before EACH test - fresh account every time
        account = new BankAccount(1000.0);
    }

    @Test
    @DisplayName("Deposit should increase balance")
    void testDeposite(){
        account.deposit(500.0);
        assertEquals(1500.0, account.getBalance());
    }

    @Test
    @DisplayName("Withdraw should reduce balance")
    void testWithdraw(){
        account.withdraw(200.0);
        assertEquals(800.0, account.getBalance());
    }

    @Test
    @DisplayName("Transfer feature not implement yet - issue #42")
    void testTransfer(){
        // this entire test is skipped
    }

    @AfterEach
    void tearDown(){
        account = null;
    }

    @AfterAll
    static  void  closeDatabase(){
        System.out.println("Database connection closed");
    }


}
