function factorial(n) {
    let res = 1;
    do {
        res *= n;
    } while (n-->1);
    return res;
}

console.log("1! = ", factorial(1));
console.log("2! = ", factorial(2));
console.log("3! = ", factorial(3));
console.log("4! = ", factorial(4));
console.log("5! = ", factorial(5));
console.log("6! = ", factorial(6));