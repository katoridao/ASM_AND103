const mongoose = require('mongoose');

const CartSchema = new mongoose.Schema({
  userId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
  products: [
    {
      productId: { type: mongoose.Schema.Types.ObjectId, ref: 'Product', required: true },
      quantity: { type: Number, required: true, min: 1 },
      size: { type: String, enum: ['S', 'M', 'L'], required: true }
    }
  ],
    total: { type: Number, required: true },
    note: { type: String, default: '' }
}, {
  timestamps: true
});

module.exports = mongoose.model('Cart', CartSchema);