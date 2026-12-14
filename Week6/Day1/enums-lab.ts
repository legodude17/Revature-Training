export {};

enum Direction {
    Up, Down, Left, Right
}

console.log(`${Direction.Up} ${Direction.Down} ${Direction.Left} ${Direction.Right}`);

enum Priority {
    Low = 1,
    Medium, High
}

enum HttpStatus {
    OK = 200,
    NotFound = 404,
    ServerError = 500
}

console.log(`${Priority.Low} ${Priority.Medium} ${Priority.High} | ${HttpStatus.NotFound}`);

console.log(Direction[2]);
console.log("Saved value 3 means:", Priority[3]);

function isUrgent(priority: Priority): boolean {
    return priority >= 3;
}

console.log(`${isUrgent(Priority.Low)} ${isUrgent(Priority.High)}`);
// isUrgent("High") -- Argument of type '"High"' is not assignable to parameter of type 'Priority'.

enum OrderStatus {
    Pending = "PENDING",
    Shipped = "SHIPPED",
    Delivered = "DELIVERED"
}

let status: OrderStatus = OrderStatus.Pending;
status = OrderStatus.Shipped;
console.log(status);

function getMessage(s: OrderStatus): string {
    switch (s) {
        case OrderStatus.Pending: return "Your order is being prepared";
        case OrderStatus.Shipped: return "Your order is on the way";
        case OrderStatus.Delivered: return "Your order has arrived";
    }
}
console.log(getMessage(OrderStatus.Shipped));

console.log(Object.values(OrderStatus));
console.log(Object.keys(Direction));
console.log(Object.keys(Direction).filter(key => !Number.isNaN(Number(key))));

function toOrderStatus(input: string): OrderStatus | undefined {
    if (Object.values(OrderStatus).includes(input as OrderStatus)) return input as OrderStatus;
}
console.log(`${toOrderStatus("DELIVERED")} ${toOrderStatus("LOST")}`);