package BadDesign;

import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;


class DocumentEditior{
    private List<String> documentElements;
    private String renderedDocuments;

    public DocumentEditior(){
        documentElements = new ArrayList<>();
        renderedDocuments = "";
    }

    // Add text as a plain string
    public  void addText(String text){
        documentElements.add(text);
    }
    // Adds and image represented by its file path
    public void addImage(String imagePath){
        documentElements.add(imagePath);
    }

    // Render the document by checking the type of each element at runtime
    public String renderDocument(){
        if(renderedDocuments.isEmpty()){
            StringBuilder result = new StringBuilder();
            for (String element : documentElements){
                if(element.length() > 4 &&
                        (element.endsWith(".jpg") || element.endsWith(".png"))){
                    result.append("[Image: ").append(element).append("]\n");
                }else{
                    result.append(element).append("\n");
                }
            }
            renderedDocuments = result.toString();
        }
        return renderedDocuments;
    }
    public void saveToFile() {
        try{
            FileWriter writer = new FileWriter("document.txt");
            writer.write(renderDocument());
            writer.close();
            System.out.println("Document saved to document.txt");
        }
        catch (IOException e){
            System.out.println("Error: Unable to open file for writing.");
        }
    }
}

public class DocumentEditorClient {

    public  static  void main(String[] args){
        DocumentEditior editior = new DocumentEditior();
        editior.addText("Hello, world!");
        editior.addImage("picture.jpg");
        editior.addText("This is a document editor.");

        System.out.println(editior.renderDocument());

        editior.saveToFile();
    }

}
