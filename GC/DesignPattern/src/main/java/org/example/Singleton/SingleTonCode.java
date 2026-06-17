package org.example.Singleton;

public class SingleTonCode {

//    private static volatile SingleTonCode instance;
//
//    private SingleTonCode(){
//
//    }
//
//    public static SingleTonCode getInstance(){
//        if(instance==null){
//            synchronized (SingleTonCode.class){
//                if (instance == null){
//                    instance  = new SingleTonCode();
//                }
//            }
//        }
//        return instance;
//    }

    private static volatile SingleTonCode instance;
    private SingleTonCode(){

    }

    public static SingleTonCode getInstance(){
        if(instance==null){
            synchronized (SingleTonCode.class){
                if(instance==null){
                    instance = new SingleTonCode();
                }
            }
        }
        return instance;
    }

    static void main() {
        SingleTonCode s1 = new SingleTonCode();
        SingleTonCode s2 =  new SingleTonCode();

        System.out.println(s1 == s2);
    }

}
