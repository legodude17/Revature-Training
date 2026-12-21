class Product {
    id: number = 0;
    name: string = "";
    price: number = 0;

    constructor(id: number, name: string, price: number) {
        this.id = id;
        this.name = name;
        this.price = price;
    }

    display(): string {
        return `${this.id} | ${this.name} | ${this.price}`;
    }
}

let p1 = new Product(1, "Test", 0.99);
console.log(p1.name);
console.log(p1.display());

class BankAccount {
    readonly accountNumber: string = "";
    private balance: number = 0;
    protected bank: string = "USAA";

    constructor(accountNumber: string) {
        this.accountNumber = accountNumber;
    }

    deposit(amount: number): void {
        if (amount < 0) throw new Error("Amount value must be positive.");
        else this.balance += amount;
    }

    getBalance(): number {
        return this.balance;
    }
}

let accout = new BankAccount("123");
// accout.deposit(-1);
accout.deposit(100);
console.log(`${accout.accountNumber} | ${accout.getBalance()}`);

class Counter {
    static count: number = 0;

    static increment(): number {
        return Counter.count++;
    }
}

console.log(Counter.count); // 0
Counter.increment();
Counter.increment();
console.log(Counter.count); // 2

class Person {
    name: string;
    age: number;

    constructor(name: string, age: number) {
        this.name = name;
        this.age = age;
    }

    greet(): string {
        return "Hello there";
    }
}

class Student extends Person {
    course: string;

    constructor(name: string, age: number, course: string) {
        super(name, age);
        this.course = course;
    }

    greet(): string {
        return super.greet() + " I am a student";
    }
}

let s1 = new Student("Brett", 33, "CompSci");
console.log(s1.greet());

abstract class Shape {
    abstract area(): number;

    describe() {
        return "This is the abstract Shape class " + this.area().toFixed(2);
    }
}

class Circle extends Shape {
    radius: number;

    constructor(radius: number) {
        super();
        this.radius = radius;
    }

    area() : number {
        return Math.PI * this.radius ** 2;
    }
}

class Rectangle extends Shape {
    width: number;
    height: number;

    constructor(width: number, height: number) {
        super();
        this.width = width;
        this.height = height;
    }

    area(): number {
        return this.width * this.height;
    }
}

const shapes: Shape[] = [new Circle(1.5), new Rectangle(3, 5)];
// shapes.forEach(shape => console.log(shape.describe()));

interface Printable {
    print(): string;
}

class Invoice implements Printable {
    id: number;
    total: number;
    constructor(id: number, total: number) {
        this.id = id;
        this.total = total;
    }

    print(): string {
        return `ID: ${this.id} | Total: ${this.total}`;
    }
}

let in1 = new Invoice(1, 100);
console.log(in1.print());