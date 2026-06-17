import org.junit.jupiter.api.*;

public class UserServiceTest {


    @BeforeEach
    void setup(){
        System.out.println("Initialize data");
    }

    @Test
    void Test1(){

    }

    @Test
    void Test2(){

    }


    @AfterEach
    void cleanup(){
        System.out.println("Clean resources");
    }

    @BeforeAll
    static void init(){
        System.out.println("Runs once before all tests");
    }

    @AfterAll
    static void  tearDown(){
        System.out.println("Cleanup after all tests");
    }

    @Disabled("Feature not ready")
    @Test
    void testFeature() { }

}
