const mongoose = require('mongoose');

const OrderSchema = new mongoose.Schema({
  userId: { type: mongoose.Schema.Types.ObjectId, ref: 'User', required: true },
  products: [
    {
      productId: { type: mongoose.Schema.Types.ObjectId, ref: 'Product', required: true },
      quantity: { type: Number, required: true, min: 1 },
      size: { type: String, enum: ['S', 'M', 'L'], required: true }
    }
  ],
  total: { type: Number, required: true },
  status: { type: String, enum: ['pending', 'confirmed', 'delivered'], default: 'pending' },
  note: { type: String, default: '' },

  address: { type: String, required: true }

}, {
  timestamps: true
});

module.exports = mongoose.model('Order', OrderSchema);
