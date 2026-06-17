import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

class UserServiceNestedTest {


    @Nested
    @DisplayName("When registering a new user")
    class Registration{

        @Test
        @DisplayName("Valid data -- saves and returns user")
        void validData_saves() { /* ... */ }

        @Test
        @DisplayName("Blank email -- throws ILLegalArgumentException")
        void blankEmail_throws() { /* ... */ }

        @Test
        @DisplayName("Duplicate email -- throws IllegalStateException")
        void duplicateEmail_throws() { /* ... */}
    }

    @Nested
    @DisplayName("When finding a user by ID")
     class findById{

        @Test
        @DisplayName("Existing ID -- return user")
        void existingId_returnsUser() { /*.... */}

        @Test
        @DisplayName("Non-existing ID -- throws RuntimeException")
        void nonExistingId_throws() { /* .... */}
     }

}