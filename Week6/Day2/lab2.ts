export {};

interface Product {
  id: number;
  name: string;
  price: number;
  category: string;
}

type ProductKeys = keyof Product;

function displayProductProperty(product: Product, key: ProductKeys) {
  console.log("Product Property:", key);
  console.log("Value:", product[key]);
}

const product: Product = {id: 101, name: "Laptop", price: 55000, category: "Electronics"};
displayProductProperty(product, "name");
displayProductProperty(product, "price");