package org.example.EqualHashCode;

import java.util.Objects;

public class Employee {

    private final int id;
    private final String name;

    public Employee(int id, String name){
        this.id = id;
        this.name = name;
    }
    @Override
    public boolean equals(Object obj){
        if(this==obj) return true;
        if(!(obj instanceof Employee)){
            return  false;
        }
        Employee other = (Employee) obj;
        return this.id == other.id && Objects.equals(this.name, other.name); // handle if value is null or not  or && this.equals && Objects.name
    }
    @Override
    public int hashCode(){
        return Objects.hash(id, name);
    }
}
