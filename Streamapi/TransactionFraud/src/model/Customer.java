package model;

import java.util.List;

public class Customer {

    private String name;
   private List<Transaction> transactionList;

   public Customer(String name, List<Transaction> transactionList){
       this.name = name;
       this.transactionList = transactionList;
   }

   public String getName(){
       return  name;
   }

    public List<Transaction> getTransactionList() {
        return transactionList;
    }
}
