export {};

interface Vehicle {
  id?: number;
  brand?: string;
  model?: string;
}

type VehicleRegistration = Readonly<Required<Vehicle>>;

const vehicle: VehicleRegistration = { id: 101, brand: "Toyota", model: "Sienna"};

console.log("Vehicle ID:", vehicle.id);
console.log("Vehicle Brand:", vehicle.brand);
console.log("Vehicle Model:", vehicle.model);

// Cannot assign to 'brand' because it is a read-only property.
// vehicle.brand = "Honda";