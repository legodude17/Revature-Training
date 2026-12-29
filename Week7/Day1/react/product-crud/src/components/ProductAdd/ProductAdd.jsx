import { useNavigate } from "react-router-dom";
import { createProduct } from "../../services/ProductService";

export default function ProductAdd() {
    const nav = useNavigate();
    return (
        <form onSubmit={async e => {
            e.preventDefault();
            const data = new FormData(e.target);
            const product = {pname: data.get("name"), price: data.get("price")};
            // @ts-expect-error
            await createProduct(product);
            nav("/products");
        }}>
            <input type="text" name="name" placeholder="Product Name"></input>
            <input type="number" name="price" placeholder="Price"></input>
            <button type="submit">Create Product</button>
        </form>
    );
}