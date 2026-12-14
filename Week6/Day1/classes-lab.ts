export {};

class Book {
    title: string;
    author: string;

    constructor(title: string, author: string) {
        this.title = title;
        this.author = author;
    }

    getInfo(): string {
        return `${this.title} by ${this.author}`;
    }
}

const book = new Book("Typescript Basics", "Ashu");
console.log(book.getInfo());

class LibraryMember {
    readonly memberId: number;
    private borrowedCount = 0;

    constructor(memberId: number) {
        this.memberId = memberId;
    }

    borrow() {
        if (this.borrowedCount >= 3) {
            console.log("Limit reached: you can borrow only 3 books");
        } else {
            this.borrowedCount++;
        }
    }

    getBorrowedCount(): number {
        return this.borrowedCount;
    }
}

const mem = new LibraryMember(101);
mem.borrow();
mem.borrow();
mem.borrow();
mem.borrow();
console.log(`M-${mem.memberId} has borrowed ${mem.getBorrowedCount()}`);
// mem.memberId = 102; -- Cannot assign to 'memberId' because it is a read-only property.
// mem.borrowedCount; -- Property 'borrowedCount' is private and only accessible within class 'LibraryMember'.

class Laptop {
    public brand: string;
    private price: number;

    constructor(brand: string, price: number) {
        this.brand = brand;
        this.price = price;
    }

    priceAfterDiscount(percent: number): number {
        return this.price * (1 - percent/100);
    }
}

const laptop = new Laptop("Dell", 50000);
console.log("Dell after 10% discount:", laptop.priceAfterDiscount(10));

class Results {
    private _score = 0;

    set score(value: number) {
        if (value <= 0 || value >= 100) console.log("Invalid score:", value);
        else this._score = value;
    }

    get grade(): string {
        if (this._score < 50) return "F";
        else if (this._score < 75) return "C";
        else if (this._score < 90) return "B";
        else return "A";
    }
}

const res = new Results();
res.score = 120;
res.score = 82;
console.log("Grade:", res.grade);

class IdGenerator {
    static nextId = 1;

    static generate(): string {
        return `EMP-${IdGenerator.nextId++}`;
    }
}

console.log(`${IdGenerator.generate()} ${IdGenerator.generate()} ${IdGenerator.generate()}`);

class Employee {
    name: string;
    salary: number;

    constructor(name: string, salary: number) {
        this.name = name;
        this.salary = salary;
    }

    describe() {
        return `${this.name} earns ₹${this.salary}`;
    }
}

class Manager extends Employee {
    teamSize: number;
    
    constructor(name: string, salary: number, teamSize: number) {
        super(name, salary);
        this.teamSize = teamSize;
    }

    describe(): string {
        return super.describe() + ` and manages ${this.teamSize} people`;
    }
}

const emp1 = new Employee("Ravi", 40000);
const man1 = new Manager("Meera", 90000, 5);
console.log(emp1.describe());
console.log(man1.describe());

abstract class Vehicle {
    name: string;

    constructor(name: string) {
        this.name = name;
    }

    abstract wheels(): number;

    info(): string {
        return `${this.name} has ${this.wheels()} wheels`;
    }
}

class Car extends Vehicle {
    wheels(): number {
        return 4;
    }
}

class Bike extends Vehicle {
    wheels(): number {
        return 2;
    }
}

const vehicles: Vehicle[] = [new Car("Swift"), new Bike("Pulsar")];
vehicles.forEach(vehicle => console.log(vehicle.info()));
// new Vehicle("test"); -- Cannot create an instance of an abstract class.

interface Payable {
    pay(amount: number): string;
}

class UpiPayment implements Payable {
    upiId: string;

    constructor(upiId: string) {
        this.upiId = upiId;
    }

    pay(amount: number): string {
        return `Paid ₹${amount} using UPI (${this.upiId})`;
    }
}

class CardPayment implements Payable {
    digits: number;

    constructor(digits: number) {
        this.digits = digits;
    }

    pay(amount: number): string {
        return `Paid ${amount} using card ending ${this.digits}`;
    }
}

const pays: Payable[] = [new UpiPayment("ashu@okbank"), new CardPayment(4321)];
pays.forEach(pay => console.log(pay.pay(500)));

// An abstract class can contain code, but classes can only extend one class, abstract or not
// An interface cannot contain code, but classes can implement as many interfaces as they want