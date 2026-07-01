const express = require("express");

const app = express();
const PORT = process.env.PORT || 3000;

app.use(express.json());

const items = [
  { id: 1, name: "Apple", price: 1.2 },
  { id: 2, name: "Banana", price: 0.8 },
  { id: 3, name: "Orange", price: 1.5 },
];

app.get("/", (req, res) => {
  res.json({
    message: "Simple Node.js API is running",
    endpoints: {
      health: "GET /health",
      items: "GET /api/items",
      item: "GET /api/items/:id",
      createItem: "POST /api/items",
    },
  });
});

app.get("/health", (req, res) => {
  res.json({ status: "ok", timestamp: new Date().toISOString() });
});

app.get("/api/items", (req, res) => {
  res.json(items);
});

app.get("/api/items/:id", (req, res) => {
  const item = items.find((i) => i.id === Number(req.params.id));
  if (!item) {
    return res.status(404).json({ error: "Item not found" });
  }
  res.json(item);
});

app.post("/api/items", (req, res) => {
  const { name, price } = req.body;

  if (!name || price == null) {
    return res.status(400).json({ error: "name and price are required" });
  }

  const newItem = {
    id: items.length ? Math.max(...items.map((i) => i.id)) + 1 : 1,
    name,
    price: Number(price),
  };

  items.push(newItem);
  res.status(201).json(newItem);
});

app.use((req, res) => {
  res.status(404).json({ error: "Route not found" });
});

app.listen(PORT, () => {
  console.log(`Server running at http://localhost:${PORT}`);
});
