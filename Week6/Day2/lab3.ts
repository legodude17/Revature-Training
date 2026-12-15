export {};

interface Book {
  id: number;
  title: string;
  author: string;
  price: number;
}

type UpdateBook = Partial<Book>;

const book: Book = {id: 101, title: "Aurora", author: "JT McMinimins", price: 500};
const priceUpdate: UpdateBook = {price: 600};

const updatedBook = {...book, ...priceUpdate};

console.log("Original Book Price:", book.price);
console.log("Updated Book Price:", updatedBook.price);