class Stack<T> {
    private items: T[] = [];

    push(item: T) {
        this.items.push(item);
    }

    pop() {
        return this.items.pop();
    }

    display() {
        return [...this.items];
    }
}

const numberStack = new Stack<number>();
const stringStack = new Stack<string>();

numberStack.push(5);
numberStack.push(2);
numberStack.push(9);
numberStack.push(7);
numberStack.push(4);

stringStack.push("Bob");
stringStack.push("Charles");
stringStack.push("Explosion");
stringStack.push("Pow!");

console.log(numberStack.display());
console.log(stringStack.display());

console.log(numberStack.pop());