import { legacy_createStore as createStore } from "redux";

const initialState = { count: 0 };

/**
 * @param {{ count: number }} state
 * @param {{ type: "INCREMENT" | "DECREMENT" | "RESET" }} action
 */
function counterReducer(state = initialState, action) {
    switch (action.type) {
        case "INCREMENT":
            console.log("Incrementing");
            return { count: state.count + 1 };
        case "DECREMENT":
            console.log("Decrementing");
            return { count: state.count - 1};
        case "RESET":
            console.log("Resetting");
            return { count: 0 };
        default:
            return state;
    }
}

const store = createStore(counterReducer);
export default store;