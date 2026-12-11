function login(username) {
    return new Promise((res, rej) => {
        setTimeout(() => {
            if (username != null && username.length > 0) {
                res({id: 1, username});
            } else {
                rej("Username cannot be empty");
            }
        }, 500);
    });
}

function getCart(user) {
    return new Promise((res, rej) => {
        setTimeout(() => {
            res(["Item 1", "Item 2", "Item 3"]);
        }, 500);
    });
}

function placeOrder(cart) {
    return new Promise((res, rej) => {
        setTimeout(() => {
            res(`${cart.length} items ordered for $${Math.round(Math.random() * 100)}`)
        }, 500);
    });
}

login("john").then(getCart).then(placeOrder).then(console.log).catch(console.error);
login("").then(getCart).then(placeOrder).then(console.log).catch(console.error);
