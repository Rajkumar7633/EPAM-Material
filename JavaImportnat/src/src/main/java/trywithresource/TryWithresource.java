package trywithresource;
import  java.io.*;

import java.io.FileInputStream;

public class TryWithresource {
    static void main(String[] args) {


        try (FileInputStream fis = new FileInputStream("file.txt")) {
            int data;
            while ((data = fis.read()) != -1) {
                System.out.print((char) data);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
