export {};

interface LibraryItem {
  id: number;
  title: string;
  author: string;
  copies: number;
  isbn?: string;
}

type NewItem = Omit<LibraryItem, "id">;
type ItemUpdate = Partial<NewItem>;
type ItemSummary = Pick<LibraryItem, "title" | "author">;
type CatalogRecord = Readonly<Required<LibraryItem>>;
type Loan = [itemId: number, borrower: string, days: number];

const inventory: LibraryItem[] = [];
const loans: Loan[] = [];
let nextId = 1;

function addItem(item: NewItem) {
  inventory.push({id: nextId++, ...item});
}

function updateItem(id: LibraryItem["id"], changes: ItemUpdate) {
  const idx = inventory.findIndex(item => item.id === id);
  inventory[idx] = {...inventory[idx]!, ...changes};
}

function getField<K extends keyof LibraryItem>(item: LibraryItem, key: K) {
  return item[key];
}

addItem({
  title: "Clean Code",
  author: "Robert C. Martin",
  copies: 3
});

addItem({
  title: "Refactoring",
  author: "Martin Fowler",
  copies: 2
});

loans.push([1, "Amit", 14], [2, "Priya", 7]);

console.log("Inventory:");
for (const item of inventory) {
  console.log(`${item.title} by ${item.author} (${item.copies} copies)`);
}

updateItem(2, { copies: 5 });

console.log("Updated copies of \"Refactoring\":", inventory[1]?.copies);

console.log("Loans:");
for (const [id, name, days] of loans) {
  console.log(`${name} borrowed "${inventory[id - 1]?.title}" for ${days} days`);
}

const record: CatalogRecord = {isbn: "N/A", ...inventory[1]!};
console.log(`Catalog Record: ${record.id} | ${record.title} | ISBN: ${record.isbn}`);