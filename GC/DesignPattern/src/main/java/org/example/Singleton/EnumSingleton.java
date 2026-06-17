package org.example.Singleton;

public enum EnumSingleton {


    INSTANCE;

    public  void show(){
        System.out.println("Singleton");
    }
}

class main4{
    static void main() {
        EnumSingleton e1 = EnumSingleton.INSTANCE;
        EnumSingleton e2 = EnumSingleton.INSTANCE;

        System.out.println(e1 = e2);
        e1.show();
    }
}
