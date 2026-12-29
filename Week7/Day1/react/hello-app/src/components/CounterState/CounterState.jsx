import { useState } from "react";

export default function CounterState() {
    const [count, setCount] = useState(0);

    return (
        <div>
            <h2>Counter using Functional Component</h2>
            <h3>Count: {count}</h3>
<button onClick={() => setCount(c => c + 1)}>Increment</button>
            <button onClick={() => setCount(c => c - 1)}>Decrement</button>
            <button onClick={() => setCount(0)}>Reset</button>
        </div>
    );
}