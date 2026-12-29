import { createSlice } from "@reduxjs/toolkit";

const initialState = { count: 0 };

const counterSlice = createSlice({ name: "Counter", initialState, reducers: {
    increment: state => { state.count++; },
    decrement: state => { state.count--; },
    reset: state => { state.count = 0; }
}});

export const { increment, decrement, reset } = counterSlice.actions;

export const reducer = counterSlice.reducer;