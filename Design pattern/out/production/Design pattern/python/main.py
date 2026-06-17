from abc import ABC, abstractmethod

class MotoVehicle(ABC):
    @abstractmethod
    def build(self):
        pass

class Car(MotoVehicle):
    def build(self):
        print("Build Car")

class Motorcycle(MotoVehicle):
    def build(self):
        print("Build Motorcycle")

class FutureVehicleElectricCar(MotoVehicle):
    def build(self):
        print("Future Vehicle Electric Car")

class MotorVehicleFactory(ABC):
    def create(self):
        vehicle = self.creaMotoVehicle()
        vehicle.build()
        return vehicle
    
    @abstractmethod
    def creaMotoVehicle(self):
        pass

class CarFactory(MotorVehicleFactory):
    def creaMotoVehicle(self):
        return Car()

class MotorcycleFactory(MotorVehicleFactory):
    def creaMotoVehicle(self):
        return Motorcycle()

class FutureVehicleElectricCarFactory(MotorVehicleFactory):
    def creaMotoVehicle(self):
        return FutureVehicleElectricCar()

def main():
    # Create car factory and build car
    car_factory = CarFactory()
    car = car_factory.create()
    
    # Create motorcycle factory and build motorcycle
    motorcycle_factory = MotorcycleFactory()
    motorcycle = motorcycle_factory.create()
    
    # Create future vehicle electric car factory and build
    future_car_factory = FutureVehicleElectricCarFactory()
    future_car = future_car_factory.create()

if __name__ == "__main__":
    main()