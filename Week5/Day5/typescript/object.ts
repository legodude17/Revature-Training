class person {
    name: string = "";
    age: number = 0;

    displayDetails: Function = () => {
        console.log("Name:", this.name, "Age:", this.age);
    }
}

let myPerson: person = new person();
myPerson.name = "Alice";
myPerson.age = 30;
myPerson.displayDetails();

myPerson.name = "Charlie";
myPerson.age = 35;
// myPerson.phoneNumber = 63273732753;

myPerson.displayDetails();
console.log(myPerson["age"]);

// Defining object type explicitly
let product: {
    productId: number;
    productName: string;
    price: number;
} = {
    productId: 123,
    productName: "eggs",
    price: 5
};

console.log(product);

