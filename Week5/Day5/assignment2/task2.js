function isValidJSON(str) {
    try {
        JSON.parse(str);
        return true;
    } catch (err) {
        console.log("Error:", err.message);
        return false;
    }
}

console.log(isValidJSON('{"name": "Asha", "age": 25,}')); // JSON doesn't allow trailing commas
console.log(isValidJSON('{"name": "Asha", "age": 25}'));
console.log(isValidJSON("{'name': 'Asha'}")); // JSON doesn't allow single quotes
console.log(isValidJSON('[1, 2, 3]'));
console.log(isValidJSON('{name: "Asha"}')); // JSON requires all property names to be in quotes
