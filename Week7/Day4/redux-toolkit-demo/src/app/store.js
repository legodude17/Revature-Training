import { configureStore } from "@reduxjs/toolkit";
import { reducer as counterReducer } from "../features/counter/counterSlice.js";


const store = configureStore({
    reducer: {
        counter: counterReducer
    }
});

export default store;