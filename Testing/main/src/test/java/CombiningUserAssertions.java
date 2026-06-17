import org.example.Test1.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class CombiningUserAssertions {

    @Test
    void shouldValidateUser(){
        User user = new User("Raj",25);

        assertAll("User validation",
                () -> assertEquals("Raj", user.getName()),
                () -> assertTrue(user.getAge() > 18),
                () -> assertNotNull(user.getName())
        );
    }
}