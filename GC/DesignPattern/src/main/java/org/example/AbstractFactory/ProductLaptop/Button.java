package org.example.AbstractFactory.ProductLaptop;

public interface Button {
    void paint();
}
interface Checkbox{
    void paint();
}

class WindowsButton implements Button{
    @Override
    public void paint() {
        System.out.println("Window Button");
    }
}

class WindowsCheckbox implements Checkbox{
    @Override
    public void paint() {
        System.out.println("Window Checkbox");
    }
}

class MacButton implements  Button{
    @Override
    public void paint() {
        System.out.println("Mac Button");
    }
}

class MacCheckbox implements Checkbox{

    @Override
    public void paint(){
        System.out.println("Mac Checkbox");
    }
}

// Abstract Factory

interface GUIFactory{
    Button createButton();

    Checkbox createCheckBox();

}
// Concrete Factories
class WindowFactory implements  GUIFactory{

    @Override
    public Button createButton() {

        return new WindowsButton();
    }

    @Override
    public Checkbox createCheckBox() {
        return new WindowsCheckbox();
    }
}

// Mac Factory
class  MacFactory implements GUIFactory{

    @Override
    public Button createButton(){
        return  new MacButton();
    }

    @Override
    public Checkbox createCheckBox(){
        return new MacCheckbox();
    }
}

// Client
class Application{
    private Button button;
    private Checkbox checkbox;

    public Application(GUIFactory factory){
        button = factory.createButton();
        checkbox = factory.createCheckBox();
    }

    public  void paint(){
        button.paint();
        checkbox.paint();
    }
}

class Main{
    static void main() {
        GUIFactory factory;

        String os = "Windows";

        if(os.equalsIgnoreCase("Windows")){
            factory = new WindowFactory();
        }
        else{
            factory = new MacFactory();
        }

        Application app = new Application(factory);

        app.paint();
    }
}