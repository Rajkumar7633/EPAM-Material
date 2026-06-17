public class CarFactory extends MotorVehicleFactory {
    
    @Override
    protected MotoVehicle creaMotoVehicle(){
        return new Car();
    }
}
