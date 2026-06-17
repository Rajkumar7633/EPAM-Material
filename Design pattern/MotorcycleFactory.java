public class MotorcycleFactory extends MotorVehicleFactory {

    @Override
    protected MotoVehicle creaMotoVehicle(){
        return new Motorcycle();
    }
}
