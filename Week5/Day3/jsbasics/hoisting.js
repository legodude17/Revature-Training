sayHi();          // "Hi" works
function sayHi() {
  console.log("Hi");
}

console.log(a);   // undefined
var a = 5;

console.log(b);   // ReferenceError
let b = 5;

greet();        // ReferenceError
const greet = () => {};

