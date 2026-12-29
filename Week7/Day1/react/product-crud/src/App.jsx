// import logo from './logo.svg';
import { BrowserRouter, Link, Route, Routes } from "react-router-dom";
import "./App.css";
import Home from "./components/Home/Home";
import Product from "./components/Product/Product";
import ProductAdd from "./components/ProductAdd/ProductAdd";

function App() {
  return (
    <BrowserRouter>
      <nav>
         <Link to="/">Home</Link> | <Link to="/products">Product List</Link> | <Link to="/productadd">Add Product</Link>
      </nav>
      <Routes>
        <Route path="/" element={<Home />} />
        <Route path="/products" element={<Product />} />
        <Route path="/productadd" element={<ProductAdd />} />
      </Routes>
    </BrowserRouter>
  );
}

export default App;
