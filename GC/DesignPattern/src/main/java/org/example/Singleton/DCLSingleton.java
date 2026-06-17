package org.example.Singleton;

//Why Two if Conditions?
// Double Checked
//First Check
//if(instance == null)
//
//Avoid unnecessary locking.
//
//Second Check
//if(instance == null)
//
//Ensures another thread didn't create object.
//
//Why volatile?
//
//Interview Favorite.
//
//Without volatile:
//
//1 Allocate Memory
//2 Assign Reference
//3 Constructor Execute
//
//JVM may reorder:
//
//1
//2
//3
//
//Another thread sees reference before object fully initialized.
//
//volatile prevents this.
//
//Remember
//volatile + synchronized + double check

public class DCLSingleton {

    private static volatile DCLSingleton instance;

    private DCLSingleton(){

    }
    public static DCLSingleton getInstance(){
        if(instance == null){
            synchronized (DCLSingleton.class){
                if(instance==null){
                    instance = new DCLSingleton();
                }
            }
        }

        return instance;
    }
}

class main2{
    static void main() {
        DCLSingleton d1 = DCLSingleton.getInstance();
        DCLSingleton d2 = DCLSingleton.getInstance();

        System.out.println(d1==d2);
    }
}
