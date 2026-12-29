import React from 'react';
import logo from './logo.svg';
import './App.css';
import Employee from './components/Employee/Employee';
import Login from './components/Login/Login';

function App() {
  return (
    <div className="App">
      {/* <header className="App-header">
        <img src={logo} className="App-logo" alt="logo" />
        <p>
          Edit <code>src/App.tsx</code> and save to reload.
        </p>
        <a
          className="App-link"
          href="https://reactjs.org"
          target="_blank"
          rel="noopener noreferrer"
        >
          Learn React
        </a>
      </header> */}
      <Login username="" password="" />
      <Employee id={100} name="Eric" department='IT' salary={55000}/>
      <Employee id={101} name="Frank" department='HR' salary={75000}/>
      <Employee id={102} name="Daniel" department='Accounting' salary={59000}/>
    </div>
  );
}

export default App;
