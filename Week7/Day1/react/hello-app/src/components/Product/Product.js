import "./Product.css";

const items = [
    { pCode: 1, pName: "Eggs" },
    { pCode: 2, pName: "Laptop" },
    { pCode: 3, pName: "Sandwich" },
];

const Product = () => {
    return (
        <div className="product" data-testid="Product">
            <h2 className="product-title">Product List</h2>
            <ul className="product-list">
                {items.map((item) => (
                    <li
                        key={item.pCode}
                        className={
                            item.pName.toUpperCase().startsWith("L") ?
                                "product-item highlight"
                            :   "product-item"
                        }
                    >
                        {item.pName}
                    </li>
                ))}
            </ul>
        </div>
    );
};

export default Product;