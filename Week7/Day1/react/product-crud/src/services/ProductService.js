import axios from 'axios';

const API_URL = 'http://localhost:3001';

/**
 * @returns {Promise<{id: number, pname: string, price: number}[]>}
 */
export async function getAllProducts() {
    return (await axios.get(`${API_URL}/products`)).data;
}

/**
 * @param {number} id 
 * @returns {Promise<{id: number, pname: string, price: number}>}
 */
export async function getProductById(id) {
    return (await axios.get(`${API_URL}/products/${id}`)).data;
}

/**
 * @param {number} id 
 */
export const deleteProductById = async (id) => {
    console.log('Delete called');
    await axios.delete(`${API_URL}/products/${id}`);
}

/**
 * 
 * @param {number} id 
 * @param {{pname: string, price: number}} product 
 */
export async function updateProduct(id, product) {
    await axios.put(`${API_URL}/products/${id}`, product);
}

/**
 * @param {{pname: string, price: number}} product 
 * @returns 
 */
export const createProduct = async (product) => {
    console.log("Creating Product: " + JSON.stringify(product));
    return await axios.post(`${API_URL}/products`, product);
};