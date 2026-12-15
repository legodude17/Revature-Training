export {};

function log(originalMethod: any, context: ClassMethodDecoratorContext) {
  const methodName = String(context.name);

  return (...args: any[]) => {
    console.log("Calling", methodName, "with arguments:", args.join(", "));
    return originalMethod(...args);
  };
}

class Calculator {
  @log
  add(a: number, b: number) {
    return a + b;
  }

  @log
  multiply(a: number, b: number) {
    return a * b;
  }
}

const calc = new Calculator();
console.log("Result:", calc.add(10, 20));
console.log("Result:", calc.multiply(4, 5));