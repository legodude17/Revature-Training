// Callback function
function greet() {
    console.log("Hello Javascript");
}

// Higher-order function accepts a callback function as parameter
function process(callback) {
    console.log("Process started");
    callback();
}

process(greet);