package org.example.Singleton;

//5. Bill Pugh Singleton
//
//Most Preferred in Real Projects.

public class BillPughSingleton {

    private BillPughSingleton(){
    }

    private static class Holder{
        private static final BillPughSingleton INSTANCE = new BillPughSingleton();
    }

    public static BillPughSingleton getInstance(){
        return Holder.INSTANCE;
    }
}

class main3{
    static void main() {
        BillPughSingleton b1 = BillPughSingleton.getInstance();
        BillPughSingleton b2 = BillPughSingleton.getInstance();

        System.out.println(b1 == b2);
    }
}
