class Employee {
    name;
    id;
    salary;

    constructor(name, id, salary) {
        this.name = name;
        this.id = id;
        this.salary = salary;
    }

    displayDetails() {
        console.log(`name: ${this.name} | id: ${this.id} | salary: ${this.salary}`);
    }
}

class PermanentEmployee extends Employee {
    bonus;

    constructor(name, id, salary, bonus) {
        super(name, id, salary);
        this.bonus = bonus;
    }

    displayDetails() {
        super.displayDetails();
        console.log(`bonus: ${this.bonus} | total salary: ${this.salary + this.bonus}`);
    }
}

const emp1 = new Employee("john", 101, 10000);
const emp2 = new PermanentEmployee("james", 102, 10000, 500);

emp1.displayDetails();
emp2.displayDetails();