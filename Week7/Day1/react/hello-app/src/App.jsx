import logo from './logo.svg';
import './App.css';
import Welcome from './components/Welcome/Welcome';
import LoginStyling from './components/LoginStyling/LoginStyling';
import Login from './components/Login/Login';
import Product from './components/Product/Product';
import CounterClass from './components/CounterClass/CounterClass';
import withInterestCalculator from './components/HOCInterest/withInterestCalculator';
import SimpleInterest from './components/HOCInterest/SimpleInterest';

const InterestCalculatorDisplay = withInterestCalculator(SimpleInterest);

function App() {
  return (
    <div className="App">
      <h2>Home Page</h2>
      <Welcome></Welcome>
      <LoginStyling></LoginStyling>
      <Login username="admin" password="whateverpassword"></Login>
      <Product></Product>

      <CounterClass></CounterClass>

      <InterestCalculatorDisplay principal={10000} rate={5} time={2} />
    </div>
  );
}

export default App;
