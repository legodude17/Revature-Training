let myArray = [1, 2, 3, 4];
console.log("myArray before push:", myArray);
myArray.push(5);
console.log("myArray after push:", myArray);

myArray.pop();
console.log("myArray after pop:", myArray);

myArray.shift();
console.log("myArray after shift:", myArray);

myArray.unshift(0);
console.log("myArray after unshift:", myArray);

myArray.splice(1, 2, 5);
console.log("myArray after splice:", myArray);

myArray.sort((x, y) => x - y);
console.log("myArray after sort:", myArray);

myArray.reverse();
console.log("myArray reversed:", myArray);
console.log("==============================");
console.log("These methods are non-mutating");

let myArray2 = [1,2, 3, 4];

let doubledArray = myArray2.map(x => x * 2);
console.log("map()");
console.log("Original array:", myArray2);
console.log("Doubled array:", doubledArray);

let filteredArray = myArray2.filter(x => x > 2);
console.log("filter()");
console.log("Original array:", myArray2);
console.log("Filtered array:", filteredArray);

let slicedArray = myArray2.slice(1, 3);
console.log("slice()");
console.log("Original array:", myArray2);
console.log("Sliced array:", slicedArray);

let newArray = [5, 6, 7, 8];
let concatArray = myArray2.concat(newArray);
console.log("concat()");
console.log("First array:", myArray2);
console.log("Second array:", newArray);
console.log("Concat array:", concatArray);

let reducedArray = myArray2.reduce((sum, n) => sum + n, 0);
console.log("reduce()");
console.log("Reduced array:", reducedArray);

let result = myArray.find(x => x > 2);
console.log("find()");
console.log("Result:", result);

let randomArray = [1, 34, 298, 28, 341];
let toSortedArray = randomArray.toSorted((x, y) => x - y);
console.log("toSorted()");
console.log("Random array:", randomArray);
console.log("toSorted array:", toSortedArray);

let toReversedArray = randomArray.toReversed();
console.log("toReversed()");
console.log("toReversed Array:", toReversedArray);