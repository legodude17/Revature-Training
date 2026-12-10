function add(a, b) {
  return a + b;
}
function sub(a, b) {
    console.log("subtraction called");
  return a - b;
}
function mul(a, b) {
    console.log("multiplication called");
  return a * b;
}
function div(a, b) {
    console.log("division called");
  return a / b;
}

function calculate(a, b, op) {
  let result =  op(a, b);
  console.log("the result is", result);
}

calculate(10, 20, add);
calculate(10, 20, sub);
calculate(10, 20, mul);
calculate(10, 20, div);
