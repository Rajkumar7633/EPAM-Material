package Interview;


//🧩 PROBLEM
//
//Input:
//
//        ["File_", "File_81", "file_7"]
//
//        👉 Expected Output (based on number):
//
//        [File_, file_7, File_81]

import java.util.*;

public class PB3 {

    // Hardcode
//    public static void main(String[] args) {
//
//        List<String> list = new ArrayList<>(
//                Arrays.asList("File_", "File_81", "file_7")
//        );
//
//        PB3 obj = new PB3();
//        Collections.sort(list, (a, b)-> obj.helper(a) - obj.helper(b));
//
//        System.out.println(list);
//    }
//
//    public int helper(String s){
//        String st  = s.substring(5);
//
//        try{
//            return Integer.parseInt(st);
//        }
//        catch (Exception e){
//            return 0;
//        }
//    }
    public static void main(String[] args) {

        // 2nd approach

        List<String> list = new ArrayList<>(
                Arrays.asList("File_", "File_81", "file_9", "Null")
//                Arrays.asList("File", "File81", "file9", "Null")
        );
//        Collections.sort(list, (a, b) -> helper(a) - helper(b));
//        System.out.println(list);
//    }
//
//    public static int helper(String s){
//        int index = s.indexOf("_");
////        if(index == -1 || index == s.length() -1) return 0;
//
//        String numP = s.substring(index + 1);
//        try{
//            return  Integer.parseInt(numP);
//        }
//        catch (Exception e){
//            return  0;
//        }

//        Collections.sort(list, (a, b)-> {
//            int num1 =0;
//            int num2= 0;
//
//            String p1[] =a.split("_");
//            if(p1.length > 1){
//                num1 = Integer.parseInt(p1[1]);
//            }
//
//            String p2[] =b.split("_");
//            if (p2.length> 1){
//                num2 = Integer.parseInt(p2[1]);
//            }
//            return num1 - num2;
//        });
//        System.out.println(list);

        Collections.sort(list, (a, b)->{
            int num1 = 0;
            int num2 =0;

            String a1[] = a.split("_");
            if(a1.length > 1){
                num1 = Integer.parseInt(a1[1]);
            }
            String a2[] = b.split("_");
            if(a2.length > 1){
                num2 = Integer.parseInt(a2[1]);
            }
            return  num1 - num2;
        });
        System.out.println(list);
    }

}
