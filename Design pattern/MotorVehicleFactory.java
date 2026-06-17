public abstract class MotorVehicleFactory  {
    
    public MotoVehicle create(){
        MotoVehicle vehicle = creaMotoVehicle();

        vehicle.build();
        return vehicle;
    }
    protected abstract MotoVehicle creaMotoVehicle();
}
