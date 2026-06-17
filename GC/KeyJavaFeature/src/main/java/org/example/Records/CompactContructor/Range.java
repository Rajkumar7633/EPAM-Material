package org.example.Records.CompactContructor;

public record Range(int min , int max) {

    public Range{
        if(min > max){
            throw new IllegalArgumentException(
                    "Min cannot be greater than MAX"
            );
        }
    }
}

class main{
    static void main() {
        Range r1 = new Range(1,10);
        System.out.println(r1);
        Range r2 = new Range(100, 10);
    }
}
