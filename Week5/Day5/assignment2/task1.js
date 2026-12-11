const product = {
    id: 101,
    name: "Junk",
    price: 1,
    inStock: true,
    tags: ["bad", "terrible", "awful"],
    createdOn: new Date(),
    discount: undefined,
    getLabel() { return "Premium Junk"; }
};

const json = JSON.stringify(product);
console.log("JSON String:", json);

const obj = JSON.parse(json);
console.log("Parsed object:", obj);

/*
JSON doesn't support undefined or methods, so they are excluded from the stringification and parsing
If you want to include them, you can pass a serialization function to JSON.stringify and a reviver function to JSON.parse
createdOn got stringified and JSON.parse didn't know how to make it a Date again, so it remained a string
If you wanted to make it a Date object again, you can pass a reviver function to JSON.parse
*/