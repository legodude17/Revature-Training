const arr = [12, 5, 8, 21, 3];

console.log("Sum:", arr.reduce((sum, n) => sum + n));
console.log("Largest:", Math.max(...arr));
console.log("Evens:", arr.filter(n => n % 2 === 0));