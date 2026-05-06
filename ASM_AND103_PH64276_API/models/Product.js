const mongoose = require('mongoose');

const ProductSchema = new mongoose.Schema({
  name: { type: String, required: true },
  price: String,
  description: String,
  image: String,
});

module.exports = mongoose.model('Product', ProductSchema);
