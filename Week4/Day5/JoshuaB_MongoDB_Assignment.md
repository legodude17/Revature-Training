### Section A

1. `db.products.find({category: "Electronics"})`
```
{
  _id: ObjectId('6b13227c21ef4212c0495725'),
  productId: 'P101',
  name: 'Wireless Mouse',
  category: 'Electronics',
  brand: 'TechNova',
  price: 25.99,
  stock: 150,
  tags: [
    'wireless',
    'computer'
  ],
  rating: 4.5,
  onSale: true
}
{
  _id: ObjectId('6b13227c21ef4212c0495726'),
  productId: 'P102',
  name: 'Mechanical Keyboard',
  category: 'Electronics',
  brand: 'KeyPro',
  price: 89.99,
  stock: 60,
  tags: [
    'computer',
    'gaming'
  ],
  rating: 4.7,
  onSale: false
}
```
2. `db.products.find({name: "Yoga Mat"})`
```
{
  _id: ObjectId('6b13227c21ef4212c0495729'),
  productId: 'P105',
  name: 'Yoga Mat',
  category: 'Sports',
  brand: 'ZenFit',
  price: 19.99,
  stock: 200,
  tags: [
    'fitness'
  ],
  rating: 4.1
}
```
3. `db.products.find({}, {_id: 0, name: 1, price: 1})`
```
{
  name: 'Wireless Mouse',
  price: 25.99
}
{
  name: 'Mechanical Keyboard',
  price: 89.99
}
{
  name: 'Coffee Maker',
  price: 49.99
}
{
  name: 'Running Shoes',
  price: 120
}
{
  name: 'Yoga Mat',
  price: 19.99
}
{
  name: 'Blender',
  price: 34.5
}
{
  name: 'USB-C Charger',
  price: 15.99
}
```
4. `db.products.find({price: {$gt: 50}})`
```
{
  _id: ObjectId('6b13227c21ef4212c0495726'),
  productId: 'P102',
  name: 'Mechanical Keyboard',
  category: 'Electronics',
  brand: 'KeyPro',
  price: 89.99,
  stock: 60,
  tags: [
    'computer',
    'gaming'
  ],
  rating: 4.7,
  onSale: false
}
{
  _id: ObjectId('6b13227c21ef4212c0495728'),
  productId: 'P104',
  name: 'Running Shoes',
  category: 'Sports',
  brand: 'StrideX',
  price: 120,
  stock: 0,
  tags: [
    'shoes',
    'outdoor'
  ],
  rating: 4.6,
  onSale: false
}
```
5. `db.products.find({stock: {$lt: 50}})`
```
{
  _id: ObjectId('6b13227c21ef4212c0495727'),
  productId: 'P103',
  name: 'Coffee Maker',
  category: 'Kitchen',
  brand: 'BrewMaster',
  price: 49.99,
  stock: 35,
  tags: [
    'coffee',
    'appliance'
  ],
  rating: 4.2,
  onSale: true
}
{
  _id: ObjectId('6b13227c21ef4212c0495728'),
  productId: 'P104',
  name: 'Running Shoes',
  category: 'Sports',
  brand: 'StrideX',
  price: 120,
  stock: 0,
  tags: [
    'shoes',
    'outdoor'
  ],
  rating: 4.6,
  onSale: false
}
{
  _id: ObjectId('6b13227c21ef4212c049572a'),
  productId: 'P106',
  name: 'Blender',
  category: 'Kitchen',
  brand: 'MixMaster',
  price: 34.5,
  stock: 20,
  tags: [
    'appliance',
    'smoothie'
  ],
  rating: 3.9,
  onSale: false
}
```
6. `db.products.find({ category: "Kitchen", price: {$lt: 40}})`
```
{
  _id: ObjectId('6b13227c21ef4212c049572a'),
  productId: 'P106',
  name: 'Blender',
  category: 'Kitchen',
  brand: 'MixMaster',
  price: 34.5,
  stock: 20,
  tags: [
    'appliance',
    'smoothie'
  ],
  rating: 3.9,
  onSale: false
}
```


### Section B

1. `db.orders.find({"shippingAddress.state": 'CA'})`
```
{
  _id: ObjectId('6b13228421ef4212c049572e'),
  orderId: 'O1002',
  customer: {
    name: 'Emily Johnson',
    email: 'emily.j@example.com'
  },
  shippingAddress: {
    street: '200 N Spring St',
    city: 'Los Angeles',
    state: 'CA',
    zip: '90012'
  },
  productId: 'P103',
  quantity: 1,
  total: 49.99,
  status: 'Shipped',
  paymentMethod: 'PayPal'
}
{
  _id: ObjectId('6b13228421ef4212c0495734'),
  orderId: 'O1008',
  customer: {
    name: 'Ashley Martinez',
    email: 'ashley.m@example.com'
  },
  shippingAddress: {
    street: '1 Dr Carlton B Goodlett Pl',
    city: 'San Francisco',
    state: 'CA',
    zip: '94102'
  },
  productId: 'P101',
  quantity: 1,
  total: 25.99,
  status: 'Pending',
  paymentMethod: 'PayPal'
}
```
2. `db.orders.find({status: 'Delivered'})`
```
{
  _id: ObjectId('6b13228421ef4212c049572d'),
  orderId: 'O1001',
  customer: {
    name: 'John Smith',
    email: 'john.smith@example.com'
  },
  shippingAddress: {
    street: '350 5th Ave',
    city: 'New York',
    state: 'NY',
    zip: '10118'
  },
  productId: 'P101',
  quantity: 2,
  total: 51.98,
  status: 'Delivered',
  paymentMethod: 'Credit Card'
}
{
  _id: ObjectId('6b13228421ef4212c0495730'),
  orderId: 'O1004',
  customer: {
    name: 'Sarah Davis',
    email: 'sarah.d@example.com'
  },
  shippingAddress: {
    street: '901 Bagby St',
    city: 'Houston',
    state: 'TX',
    zip: '77002'
  },
  productId: 'P105',
  quantity: 3,
  total: 59.97,
  status: 'Delivered',
  paymentMethod: 'Debit Card'
}
{
  _id: ObjectId('6b13228421ef4212c0495732'),
  orderId: 'O1006',
  customer: {
    name: 'Jessica Miller',
    email: 'jess.m@example.com'
  },
  shippingAddress: {
    street: '1100 Congress Ave',
    city: 'Austin',
    state: 'TX',
    zip: '78701'
  },
  productId: 'P108',
  quantity: 2,
  total: 25.98,
  status: 'Delivered',
  paymentMethod: 'PayPal'
}
{
  _id: ObjectId('6b13228421ef4212c0495735'),
  orderId: 'O1009',
  customer: {
    name: 'James Anderson',
    email: 'j.anderson@example.com'
  },
  shippingAddress: {
    street: '1 City Hall Sq',
    city: 'Boston',
    state: 'MA',
    zip: '02201'
  },
  productId: 'P102',
  quantity: 2,
  total: 179.98,
  status: 'Delivered',
  paymentMethod: 'Credit Card'
}
```
3. `db.orders.find({paymentMethod: 'PayPal'})`
```
{
  _id: ObjectId('6b13228421ef4212c049572e'),
  orderId: 'O1002',
  customer: {
    name: 'Emily Johnson',
    email: 'emily.j@example.com'
  },
  shippingAddress: {
    street: '200 N Spring St',
    city: 'Los Angeles',
    state: 'CA',
    zip: '90012'
  },
  productId: 'P103',
  quantity: 1,
  total: 49.99,
  status: 'Shipped',
  paymentMethod: 'PayPal'
}
{
  _id: ObjectId('6b13228421ef4212c0495732'),
  orderId: 'O1006',
  customer: {
    name: 'Jessica Miller',
    email: 'jess.m@example.com'
  },
  shippingAddress: {
    street: '1100 Congress Ave',
    city: 'Austin',
    state: 'TX',
    zip: '78701'
  },
  productId: 'P108',
  quantity: 2,
  total: 25.98,
  status: 'Delivered',
  paymentMethod: 'PayPal'
}
{
  _id: ObjectId('6b13228421ef4212c0495734'),
  orderId: 'O1008',
  customer: {
    name: 'Ashley Martinez',
    email: 'ashley.m@example.com'
  },
  shippingAddress: {
    street: '1 Dr Carlton B Goodlett Pl',
    city: 'San Francisco',
    state: 'CA',
    zip: '94102'
  },
  productId: 'P101',
  quantity: 1,
  total: 25.99,
  status: 'Pending',
  paymentMethod: 'PayPal'
}
```
4. `db.orders.find({"shippingAddress.state": {$in: ['TX', 'FL']}})`
```
{
  _id: ObjectId('6b13228421ef4212c0495730'),
  orderId: 'O1004',
  customer: {
    name: 'Sarah Davis',
    email: 'sarah.d@example.com'
  },
  shippingAddress: {
    street: '901 Bagby St',
    city: 'Houston',
    state: 'TX',
    zip: '77002'
  },
  productId: 'P105',
  quantity: 3,
  total: 59.97,
  status: 'Delivered',
  paymentMethod: 'Debit Card'
}
{
  _id: ObjectId('6b13228421ef4212c0495732'),
  orderId: 'O1006',
  customer: {
    name: 'Jessica Miller',
    email: 'jess.m@example.com'
  },
  shippingAddress: {
    street: '1100 Congress Ave',
    city: 'Austin',
    state: 'TX',
    zip: '78701'
  },
  productId: 'P108',
  quantity: 2,
  total: 25.98,
  status: 'Delivered',
  paymentMethod: 'PayPal'
}
{
  _id: ObjectId('6b13228421ef4212c0495733'),
  orderId: 'O1007',
  customer: {
    name: 'Daniel Garcia',
    email: 'dan.garcia@example.com'
  },
  shippingAddress: {
    street: '3251 S Miami Ave',
    city: 'Miami',
    state: 'FL',
    zip: '33129'
  },
  productId: 'P106',
  quantity: 1,
  total: 34.5,
  status: 'Shipped',
  paymentMethod: 'Debit Card'
}
```
5. `db.orders.find({$or: [{status: 'Pending'}, {total: {$gt: 100}}]})`
```
{
  _id: ObjectId('6b13228421ef4212c049572f'),
  orderId: 'O1003',
  customer: {
    name: 'Michael Brown',
    email: 'm.brown@example.com'
  },
  shippingAddress: {
    street: '233 S Wacker Dr',
    city: 'Chicago',
    state: 'IL',
    zip: '60606'
  },
  productId: 'P102',
  quantity: 1,
  total: 89.99,
  status: 'Pending',
  paymentMethod: 'Credit Card'
}
{
  _id: ObjectId('6b13228421ef4212c0495734'),
  orderId: 'O1008',
  customer: {
    name: 'Ashley Martinez',
    email: 'ashley.m@example.com'
  },
  shippingAddress: {
    street: '1 Dr Carlton B Goodlett Pl',
    city: 'San Francisco',
    state: 'CA',
    zip: '94102'
  },
  productId: 'P101',
  quantity: 1,
  total: 25.99,
  status: 'Pending',
  paymentMethod: 'PayPal'
}
{
  _id: ObjectId('6b13228421ef4212c0495735'),
  orderId: 'O1009',
  customer: {
    name: 'James Anderson',
    email: 'j.anderson@example.com'
  },
  shippingAddress: {
    street: '1 City Hall Sq',
    city: 'Boston',
    state: 'MA',
    zip: '02201'
  },
  productId: 'P102',
  quantity: 2,
  total: 179.98,
  status: 'Delivered',
  paymentMethod: 'Credit Card'
}
```
6. `db.orders.countDocuments({quantity: {$gte: 2}})`
```
6
```

### Section C

1. `db.products.find({tags: 'outdoor'})`
```
{
  _id: ObjectId('6b13227c21ef4212c0495728'),
  productId: 'P104',
  name: 'Running Shoes',
  category: 'Sports',
  brand: 'StrideX',
  price: 120,
  stock: 0,
  tags: [
    'shoes',
    'outdoor'
  ],
  rating: 4.6,
  onSale: false
}
{
  _id: ObjectId('6b13227c21ef4212c049572c'),
  productId: 'P108',
  name: 'Water Bottle',
  category: 'Sports',
  brand: 'AquaPeak',
  price: 12.99,
  stock: 80,
  tags: [
    'outdoor',
    'fitness'
  ],
  rating: 4.8,
  onSale: true
}
```
2. `db.products.find({tags: {$all: ['coffee', 'appliance']}})`
```
{
  _id: ObjectId('6b13227c21ef4212c0495727'),
  productId: 'P103',
  name: 'Coffee Maker',
  category: 'Kitchen',
  brand: 'BrewMaster',
  price: 49.99,
  stock: 35,
  tags: [
    'coffee',
    'appliance'
  ],
  rating: 4.2,
  onSale: true
}
```
3. `db.products.find().sort({price: -1}).limit(1)`
```
{
  _id: ObjectId('6b13227c21ef4212c0495728'),
  productId: 'P104',
  name: 'Running Shoes',
  category: 'Sports',
  brand: 'StrideX',
  price: 120,
  stock: 0,
  tags: [
    'shoes',
    'outdoor'
  ],
  rating: 4.6,
  onSale: false
}
```
4. `db.orders.distinct('shippingAddress.state')`
```
[
  'CA', 'CO', 'FL',
  'IL', 'MA', 'NY',
  'TX', 'WA'
]
```

### Section D

1. `db.products.insertOne({ name: 'Desk Lamp', productId: 'P120', category: 'Home', brand: 'BrightLite', price: 29.99, stock: 40, tags: ['lighting'], rating: 4.3, onSale: false})`
```
{
  acknowledged: true,
  insertedId: ObjectId('6b13257221ef4212c0495738')
}
```
Nine products: `db.products.countDocuments()`
```
9
```
2. `db.products.updateOne({name: 'Desk Lamp'}, {$set: {price: 24.99}})`
```
{
  acknowledged: true,
  insertedId: null,
  matchedCount: 1,
  modifiedCount: 1,
  upsertedCount: 0
}
```
3. `db.products.updateOne({name: 'Desk Lamp'}, {$push: {tags: 'office'}})`
```
{
  acknowledged: true,
  insertedId: null,
  matchedCount: 1,
  modifiedCount: 1,
  upsertedCount: 0
}
```
4. `db.products.updateOne({name: 'Desk Lamp'}, {$push: {tags: 'office'}})`
```
{
  acknowledged: true,
  insertedId: null,
  matchedCount: 1,
  modifiedCount: 1,
  upsertedCount: 0
}
```
5. `db.products.remove({productId: 'P120'})`
```
DeprecationWarning: Collection.remove() is deprecated. Use deleteOne, deleteMany, findOneAndDelete, or bulkWrite.
{
  acknowledged: true,
  deletedCount: 1
}
```
Eight left: `db.products.countDocuments()`
```
8
```
6. `db.products.updateMany({category: "Sports"}, {$set: {freeShipping: true}})`
```
{
  acknowledged: true,
  insertedId: null,
  matchedCount: 3,
  modifiedCount: 3,
  upsertedCount: 0
}
```
Three products changed.
7. `db.products.insertOne({productId: 'P121', name: 'Phone Case', category: 'Electronics', price: -5, stock: 10})`
```
MongoServerError: Document failed validation
```
MongoDB rejected the insertion because the document failed the validation check we defined when creating this collection.

### Section E

1. `db.products.countDocuments({category: 'Electronics'})`
```
3
```
2. `db.products.find({}, {_id: 0, name: 1, rating: 1}).sort({rating: -1})`
```
{
  name: 'Water Bottle',
  rating: 4.8
}
{
  name: 'Mechanical Keyboard',
  rating: 4.7
}
{
  name: 'Running Shoes',
  rating: 4.6
}
{
  name: 'Wireless Mouse',
  rating: 4.5
}
{
  name: 'USB-C Charger',
  rating: 4.4
}
{
  name: 'Coffee Maker',
  rating: 4.2
}
{
  name: 'Yoga Mat',
  rating: 4.1
}
{
  name: 'Blender',
  rating: 3.9
}
```
3. `db.products.find({}, {_id: 0, name: 1, price: 1}).sort({price: 1}).limit(3)`
```
{
  name: 'Water Bottle',
  price: 12.99
}
{
  name: 'USB-C Charger',
  price: 15.99
}
{
  name: 'Yoga Mat',
  price: 19.99
}
```
4. `db.orders.aggregate([{$group: {_id: '$status', count: {$count:{}}}}, {$sort: {count: -1}}])`
```
{
  _id: 'Delivered',
  count: 4
}
{
  _id: 'Shipped',
  count: 3
}
{
  _id: 'Pending',
  count: 2
}
{
  _id: 'Cancelled',
  count: 1
}
```