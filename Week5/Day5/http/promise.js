let myPromise = new Promise(function (resolve, reject) {
    let payment = true;
    if (payment) {
        resolve("Payment successful");
    } else {
        reject("Promise failed");
    }
});

myPromise
    .then(function(result) {
        console.log(result);
    })
    .catch(function(error) {
        console.log(error);
    });
console.log("Payment in process");

// No promise used
let payment = true;
if (payment) {
    console.log("Payment successful");
} else {
    console.log("Payment failed");
}
console.log("Payment in process without promise");