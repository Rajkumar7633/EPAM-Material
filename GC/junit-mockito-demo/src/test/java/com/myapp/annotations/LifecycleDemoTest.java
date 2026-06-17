package com.myapp.annotations;


import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.fail;

@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class LifecycleDemoTest {
    static int classSetupCount = 0;
    int testSetupCount = 0;

    @BeforeAll
    static  void initClass(){
        classSetupCount++;
        System.out.println("@BeforeAll -- run once. Count: "+ classSetupCount);
    }

    // Run before Every test

    void setUp(){
        testSetupCount++;
        System.out.println("@BeforeEach -- Fresh setup for each test #" + testSetupCount);
        // use for : creating fresh objects, resetting state
    }

    @Test
    @Order(1)
    @DisplayName("First test -- basic arithmetic")
    void firstTest(){
        System.out.println("@Test #1 running...");
    }

    @Test
    @Order(2)
    @DisplayName("Second test -- string operations")
    void secondTest() {
        System.out.println("@Test #2 running...");
        String result = "Hello".toUpperCase();
        assertEquals("HELLO", result);
    }

    @Test
    @Order(3)
    @Disabled("Not implemented yet -- see JIRA-123")
    @DisplayName("Third test -- SKIPPED")
    void skippedTest(){
        //this method body never executes
        fail("should never reach here");
    }

    // Runs after EVERY test (even if test failed)

    @AfterEach
    void tearDown(){
        System.out.println("@AfterEach -- cleanup after test #" + testSetupCount);

        // use for : closing resource, clearning state
    }

    // Run once after all tests finish (must be static)

    @AfterAll
    static void cleanupClass(){
        System.out.println("@AfterAll -- runs ONCE at the very end");
        //Use for : closing DB, stopping wiremock, deleting temp files
    }

}