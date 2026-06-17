package org.example.I;

//📌 Definition
//
//Clients should not be forced to depend on methods they do not use
//
//👉 Simple:
//
//Don’t create large “fat” interfaces
//Split them into smaller, specific interfaces
//
//interface Worker {
//    void work();
//    void eat();
//
//}
//
//
//class HumanWorker implements  Worker{
//
//    public void eat() {
//        System.out.println("Eating........");
//    }
//
//    public void work(){
//        System.out.println("Working.......");
//    }
//}
//
//class RobotWorker implements  Worker{
//
//    public void work() {
//        System.out.println("Working....");
//    }
//
//    public void eat(){
//        throw new UnsupportedOperationException("Robot doesn't eat");
//    }
//}
//
//🚨 Problem
//RobotWorker is forced to implement eat() ❌
//Leads to exceptions / unused methods
//
//➡️ Violation of ISP

interface Workable {
    void work();
}

interface Eatable {
    void eat();
}
class HumanWorker implements Workable, Eatable {
    public void work() {
        System.out.println("Working...");
    }

    public void eat() {
        System.out.println("Eating...");
    }
}

class RobotWorker implements Workable {
    public void work() {
        System.out.println("Working...");
    }
}