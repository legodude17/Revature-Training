export {};

interface Customer {
  id: number;
  name: string;
  email: string;
  password: string;
}

type CustomerContact = Pick<Customer, "name" | "email">;
type CustomerPublic = Omit<Customer, "password">;

const customerContact: CustomerContact = {name: "John", email: "job@place.net"};
const customerPublic: CustomerPublic = {id: 102, name: "James", email: "james@lab.com"};

console.log("Customer Contact Information:");
console.log("Name:", customerContact.name);
console.log("Email:", customerContact.email);

console.log("Customer Public Information:");
console.log("ID:", customerPublic.id);
console.log("Name:", customerPublic.name);
console.log("Email:", customerPublic.email);