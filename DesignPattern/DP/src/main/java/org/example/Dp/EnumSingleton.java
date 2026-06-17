package org.example.Dp;

public enum EnumSingleton {

    INSTANCE;
    public  void show(){
        System.out.println("Singleton using Enum");
    }
}

//INSTANCE → single object created by JVM
//No constructor needed
//JVM guarantees only one instance
//Automatically handles:
//Serialization
//Reflection attacks