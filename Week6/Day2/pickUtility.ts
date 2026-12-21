interface Employee {
    id: number;
    name: string;
    salary: number;
    department: string;
}

const emp1: Employee = {id: 5, name: "Jason", salary: 3029320, department: "Security"};

type PickedEmployee = Pick<Employee, "id" | "name">;

const emp2: PickedEmployee = { id: 300, name: "Micheal" };

console.log(emp2);