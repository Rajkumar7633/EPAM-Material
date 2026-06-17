import java.util.List;

public class NoneMatch {
static class User{
    String user;
    boolean blocked;

    User(String user, boolean blocked){
        this.user = user;
        this.blocked = blocked;
    }

    public boolean isBlocked() {
        return blocked;
    }
}

    public static void main(String[] args) {
        List<User> list = List.of(
                new User("Raj", false),
                new User("Vikas", false)

        );
        boolean allActive = list.stream().noneMatch(User::isBlocked);
        System.out.println(allActive);
    }
}
