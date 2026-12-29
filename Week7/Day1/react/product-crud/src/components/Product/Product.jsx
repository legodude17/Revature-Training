import { useEffect, useState } from "react";
import {
  deleteProductById,
  getAllProducts,
  getProductById,
  updateProduct,
} from "../../services/ProductService";
import "./Product.css";

function Product() {
  //   const items = [
  //     { id: 1, name: "Laptop", price: 800 },
  //     { id: 2, name: "Phone", price: 700 },
  //     { id: 3, name: "Headphones", price: 500 },
  //     { id: 4, name: "Sandwich", price: 10 },
  //   ];

  /** @type {[{id: number, pname: string, price: number}[], ((products: {id: number, pname: string, price: number}[]) => void)]} */
  const [products, setProducts] = useState([]);
  const [product, setProduct] = useState({
    id: 0,
    pname: "",
    price: 0,
  });

  const loadProducts = async () => {
    try {
      const data = await getAllProducts();
      setProducts(data || []);
    } catch (error) {
      console.log(`Error fetching products: ${error}`);
    }
  };

  useEffect(() => {
    loadProducts();
  }, []);

  /**
   * @param {number} id 
   */
  const handleEdit = async (id) => {
    // alert(`Edit product ID: ${id}`);
    try {
      const data = await getProductById(id);
      setProduct(data);
    } catch (error) {
      console.log(`Error in handleEdit: ${error}`);
    }
  };

  const handleUpdate = async () => {
    if (!product.id) {
      alert("Please select the product to be edited.");
      return;
    }

    await updateProduct(product.id, product);
    alert("Product updated successfully");

    setProduct({
      id: 0,
      pname: "",
      price: 0,
    });

    loadProducts();
  };

  /**
   * @param {number} id 
   */
  const handleDelete = async (id) => {
    // Keep only items where the id doesn't match the provided id
    // const deleteProducts = products.filter((p) => p.id !== id);
    console.log("Deleting specified product id ", id);
    await deleteProductById(id);
    alert("Product deleted successfully");
    loadProducts();
    // setProducts will reset the values of products and will reflect the changes automatically in the react component (using state)
    // setProducts(deleteProducts);
    // console.log(deleteProducts);
  };

  return (
    <div>
      <h2>Product List</h2>
      <div>
        <h3>Edit Product</h3>

        <input
          type="text"
          placeholder="Product Name"
          value={product.pname}
          onChange={(e) =>
            setProduct({
              ...product,
              pname: e.target.value,
            })
          }
        />

        <input
          type="number"
          placeholder="Price"
          value={product.price}
          onChange={(e) =>
            setProduct({
              ...product,
              price: +e.target.value,
            })
          }
        />

        <button onClick={handleUpdate}>Update Product</button>
      </div>
      <table border={1} cellPadding="10">
        <thead>
          <tr>
            <th>ID</th>
            <th>Name</th>
            <th>Price</th>
            <th>Action</th>
          </tr>
        </thead>
        <tbody>
          {products.map((p) => (
            <tr key={p.id}>
              <td>{p.id}</td>
              <td>{p.pname}</td>
              <td>{p.price}</td>
              <td>
                <button onClick={() => handleEdit(p.id)}>Edit</button>
                <button onClick={() => handleDelete(p.id)}>Delete</button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}

export default Product;
