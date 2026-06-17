package org.example.D;


//🧩 D — Dependency Inversion Principle (DIP)
//📌 Definition
//
//High-level modules should not depend on low-level modules.
//Both should depend on abstractions (interfaces).
//
//        👉 Simple:
//
//Don’t depend on concrete classes
//Depend on interfaces
//
//❌ Bad Example (Violates DIP)
//
//👉 Direct dependency on database (tight coupling)
//
//class MySQLDatabase {
//    public void save(String data) {
//        System.out.println("Saving to MySQL: " + data);
//    }
//}
//class UserService {
//
//    private MySQLDatabase db = new MySQLDatabase(); // ❌ tightly coupled
//
//    public void saveUser(String user) {
//        db.save(user);
//    }
//}
//🚨 Problem
//If DB changes (MySQL → MongoDB)
//👉 You must modify UserService ❌
//        👉 Not flexible, not scalable


interface Database {
    void save(String data);
}

class MySQLDatabase implements  Database{
    public void save(String data){
        System.out.println("Saving to MySQL: "+ data);
    }
}

class  MongoDatabase implements Database{
    public  void  save
            (String data){
        System.out.println("Saving to MongoDBL: "+ data);
    }
}
public class UserService {

    private Database db;
    public UserService (Database db){
        this.db =db;
    }

    public  void saveUser(String user){
        db.save(user);
    }

    public  class Main{
        public static void main() {
            Database db = new MongoDatabase();
            UserService service = new UserService(db);
            service.saveUser("Raj");
        }
    }
}

