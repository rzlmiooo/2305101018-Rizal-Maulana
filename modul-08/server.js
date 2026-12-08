const express = require('express');
const app = express();
const port = 3000;

app.use(express.json()); // Middleware untuk parsing JSON

// Simpan data sementara berupa array of objects
let dataStore = [];
let nextId = 1;

// Endpoint GET: Ambil semua data
app.get('/api/data', (req, res) => {
  res.json({
    message: 'Hello from API',
    data: dataStore
  });
});

// Endpoint POST: Tambah data baru
app.post('/api/data', (req, res) => {
  const { name, email, jurusan } = req.body;

  if (!name || !email || !jurusan) {
    return res.status(400).json({
      message: 'Name, email, and jurusan are required',
      error: 'Validation failed'
    });
  }

  const newItem = {
    id: nextId++,
    name: String(name).trim(),
    email: String(email).trim(),
    jurusan: String(jurusan).trim()
  };

  dataStore.push(newItem);
  res.status(201).json({
    message: `Data received: ${newItem.name} (ID: ${newItem.id})`,
    data: [newItem]
  });
});

// Endpoint PUT: Update data berdasarkan ID
app.put('/api/data/:id', (req, res) => {
  const id = parseInt(req.params.id, 10);
  const { name, email, jurusan } = req.body;

  const index = dataStore.findIndex((item) => item.id === id);
  if (index === -1) {
    return res.status(404).json({
      message: `Data with ID ${id} not found`,
      error: 'Not found'
    });
  }

  if (!name || !email || !jurusan) {
    return res.status(400).json({
      message: 'Name, email, and jurusan are required',
      error: 'Validation failed'
    });
  }

  dataStore[index] = {
    id,
    name: String(name).trim(),
    email: String(email).trim(),
    jurusan: String(jurusan).trim()
  };

  res.json({
    message: `Data updated (ID: ${id})`,
    data: [dataStore[index]]
  });
});

// Endpoint DELETE: Hapus data berdasarkan ID
app.delete('/api/data/:id', (req, res) => {
  const id = parseInt(req.params.id, 10);
  const index = dataStore.findIndex((item) => item.id === id);

  if (index === -1) {
    return res.status(404).json({
      message: `Data with ID ${id} not found`,
      error: 'Not found'
    });
  }

  const deleted = dataStore.splice(index, 1)[0];
  res.json({
    message: `Data deleted: ${deleted.name} (ID: ${id})`,
    data: dataStore
  });
});

app.listen(port, () => {
  console.log(`Server running at http://localhost:${port}`);
});
