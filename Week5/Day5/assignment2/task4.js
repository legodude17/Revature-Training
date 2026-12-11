function checkStock(item, qty) {
    const stock = { pen: 10, book: 3, bag: 0 };
    return new Promise((res, rej) => {
        if (stock[item] >= qty) {
            res(`${qty} ${item}s available`);
        } else {
            rej(new Error(`Out of stock: ${item}`));
        }
    });
}

console.log("Checking stock...");
checkStock("pen", 10).then(console.log).catch(console.error).finally(() => console.log("Stock check complete"));
checkStock("book", 2).then(console.log).catch(console.error).finally(() => console.log("Stock check complete"));
checkStock("bag", 1).then(console.log).catch(console.error).finally(() => console.log("Stock check complete"));
