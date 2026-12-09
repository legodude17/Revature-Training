function myFunc(a, b) {
    return a / b;
}

const myFuncVal = myFunc(10, 20);
console.log("Result of myFunc(10, 20):", myFuncVal);

const square = function (x) { return x * x; };
const squareVal = square(4);
console.log("Result of square(4):", squareVal);

function toCelsius(fahrenheit) {
    return (fahrenheit - 32) * 5 / 9;
}

let tempFahrenheit = 32;
console.log("Temperature in celsius is", toCelsius(tempFahrenheit));

const hello = () => { return "Hello world"; };
console.log("hello:", hello());

const hello1 = val => { return `Hello ${val}`; };
console.log("hello1:", hello1("Cognizant"));