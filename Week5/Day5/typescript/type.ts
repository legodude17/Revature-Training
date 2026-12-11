let username: string = "John";
let age: number = 25;

console.log("username:", username);
console.log("age:", age);
// username = 25;
let flag: boolean = true;
console.log("flag:", flag);

function addNums(a: number, b: number) {
    return a + b;
}

let result: number = addNums(5, 6);
console.log("Result:", result);

let data: any = 100;
data = "hello typescript";

console.log("data:", data);

let value: unknown = "welcome to typescript";
console.log("value:", value);

value = 100;

if (typeof value === "string") {
    console.log(value.toUpperCase());
} else {
    console.log("Not a string");
}

function display(): void {
    console.log("This is the display function");
}

display();
//Union of  two or more data types
let uName: string | null = "Bob";
console.log("uname:", uName);
uName = null;
console.log("uname:", uName);

let newAge: number | undefined;
console.log("newAge:", newAge);
newAge = 90;
console.log("newAge:", newAge);

// function throwError(): never {
//     throw new Error("Something went wrong");
// }

// throwError();

function display2(input: number | string) {
    console.log("Input provided:", input);
}

display2(123);
display2("Hello!");
// display2(true);