package org.example.Abstraction.Interface;

//An interface is a contract. It defines what a class must do, not how. All methods in an interface are
//implicitly public abstract (before Java 8). All fields are implicitly public static final. A
//class implements an interface — and it MUST provide implementations for all methods


// Define the Contract
public interface Printable {

    void print();
    void preview();
}

interface Saveable{
    void save(String filename);
}


// A class can implement Multiple interface - solving the mulitple inheritance problem

class Document implements Printable, Saveable{
    String contnet;

    public Document(String contnet){ this.contnet = contnet;}

    @Override
    public void print(){
        System.out.println("Printing: "+ contnet);
    }

    @Override
    public  void preview(){
        System.out.println("Preview: "+ contnet.substring(0,20)+ " ...... ");
    }

    public void save(String fileName){
        System.out.println("Saving: " + contnet + " to "+ fileName);
    }
}
