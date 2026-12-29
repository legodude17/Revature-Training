import { Component } from "react";

class CounterClass extends Component {
    constructor(props) {
        super(props);
        this.state = {
            count: 1
        }
    }

    increment = () => {
        this.setState((prevState, props) => ({
            count: prevState.state.count + 1
        }));
    }

    decrement = () => {
        this.setState({
            count: this.state.count - 1
        });
    }

    reset = () => {
        this.setState({
            count: 0
        });
    }

    render() {
        return (
            <div>
                <h2>Class Component Counter</h2>
                <h3>Count: {this.state.count}</h3>
                <button onClick={this.increment}>Increment</button>
                <button onClick={this.decrement}>Decrement</button>
                <button onClick={this.reset}>Reset</button>
            </div>
        );
    }
}

export default CounterClass;