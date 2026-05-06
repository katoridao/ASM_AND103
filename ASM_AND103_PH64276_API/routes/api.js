const express = require('express');
const router = express.Router();
const User = require('../models/User');
const Product = require('../models/Product');
const Cart = require('../models/Cart');
const Order = require('../models/Order');

// GET all users
router.get('/user-getall', async (req, res) => {
  try {
    const users = await User.find({});
    res.json({
      status: 200,
      message: 'Fetch successfully',
      data: users
    });
  } catch (error) {
    res.status(500).json({
      status: 500,
      message: 'Lỗi server',
      error: error.message
    });
  }
});

// Get user by phone
router.get('/user-get/:phone', async (req, res) => {
  try {
    const phone = req.params.phone;
    const user = await User.findOne({ phone });
    if (!user) return res.status(404).json({ message: 'Người dùng không tồn tại' });
    res.json({ message: 'Lấy thông tin thành công', data: user });
  } catch (err) {
    res.status(500).json({ message: 'Lỗi server', error: err.message });
  }
});

// Register
router.post('/register', async (req, res) => {
  try {
    const { name, gender, dateOfBirth, phone, password } = req.body;

    const existingUser = await User.findOne({ phone });
    if (existingUser) {
      return res.status(400).json({ message: "Số điện thoại đã được đăng ký" });
    }

    const newUser = new User({
      name,
      gender,
      dateOfBirth,
      phone,
      password
    });

    await newUser.save();
    res.status(200).json({ message: "Đăng ký thành công" });
  } catch (error) {
    if (error.code === 11000 && error.keyPattern && error.keyPattern.phone) {
      return res.status(400).json({ message: "Số điện thoại đã được đăng ký" });
    }
    res.status(500).json({ message: "Lỗi server", error: error.message });
  }
});

// Login
router.post('/login', async (req, res) => {
  try {
    const { phone, password } = req.body;

    const user = await User.findOne({ phone });
    if (!user) {
      return res.status(404).json({ message: 'Người dùng không tồn tại' });
    }

    if (user.password !== password) {
      return res.status(400).json({ message: 'Sai mật khẩu' });
    }

    const userSafe = user.toObject();
    delete userSafe.password;

    res.status(200).json({ message: 'Đăng nhập thành công', user: userSafe });
  } catch (err) {
    res.status(500).json({ message: 'Lỗi server', error: err.message });
  }
});

// Check phone
router.get('/check-phone', async (req, res) => {
  try {
    const { phone } = req.query;
    const user = await User.findOne({ phone });
    res.json({ exists: !!user });
  } catch (err) {
    res.status(500).json({ message: 'Lỗi server', error: err.message });
  }
});

// Recover pass
router.put('/recover-password', async (req, res) => {
  try {
    const { phone, newPassword } = req.query;

    const user = await User.findOne({ phone });
    if (!user) return res.status(404).json({ message: 'Không tìm thấy người dùng' });

    user.password = newPassword;
    await user.save();

    res.status(200).json({ message: 'Đặt lại mật khẩu thành công' });
  } catch (err) {
    res.status(500).json({ message: 'Lỗi server', error: err.message });
  }
});

// Edit profile
router.put('/user-edit/:phone', async (req, res) => {
  try {
    const { phone } = req.params;
    const { name, gender, dateOfBirth, phone: newPhone, password } = req.body;

    const updatedUser = await User.findOneAndUpdate(
      { phone },
      { name, gender, dateOfBirth, phone: newPhone, password },
      { new: true }
    );

    if (!updatedUser) return res.status(404).json({ message: 'Không tìm thấy người dùng' });

    res.json({ message: 'Cập nhật thành công', user: updatedUser });
  } catch (err) {
    res.status(500).json({ message: 'Lỗi server', error: err.message });
  }
});

// Delete profile
router.delete('/user-delete/:phone', async (req, res) => {
  try {
    const { phone } = req.params;

    const deletedUser = await User.findOneAndDelete({ phone });

    if (!deletedUser) return res.status(404).json({ message: 'Không tìm thấy người dùng' });

    res.json({ message: 'Xóa tài khoản thành công' });
  } catch (err) {
    res.status(500).json({ message: 'Lỗi server', error: err.message });
  }
});

// Get all products
router.get("/product-getall", async (req, res) => {
  try {
    const data = await Product.find({});
    res.json({status: 200, message: 'Pro fetch good', data: data})
  } catch (err) {
    res.status(500).json({ error: err.message });
  }
});

// Get product by name
router.get('/product-search', async (req, res) => {
  try {
    const name = req.query.name || '';
    const products = await Product.find({ name: { $regex: name, $options: 'i' } })
    res.json({
            status: 200,
            message: 'Search success',
            data: products
        });
  } catch (err) {
    res.status(500).json({ message: 'Lỗi server', error: err.message });
  }
});

// Add new product
router.post('/product-add', async (req, res) => {
  try {
    const data = req.body;
    const newProduct = new Product({
        name: data.name,
        price: data.price,
        description: data.description,
        image: data.image
    });

    const result = await newProduct.save();

    res.status(200).json({
      message: 'Thêm sản phẩm thành công',
      data: result
    });
  } catch (error) {
    res.status(500).json({
      message: 'Thêm sản phẩm thất bại',
      error: error.message
    });
  }
});

// Edit product
router.put('/product-edit/:id', async (req, res) => {
  try {
    const productID = req.params.id;
    const updatedProduct = req.body;
    const result = await Product.findByIdAndUpdate(productID, updatedProduct, {new: true});
    if(result){
    res.json({
                status: 200,
                message: 'success',
                data: result
            });
    }else {
            res.json({
                status: 404,
                message: 'pro not found'
            });
        }

  } catch (err) {
    res.status(500).json({ message: 'Lỗi server', error: err.message });
  }
});

// Delete product
router.delete('/product-del/:id', async (req, res) => {
  try {
    const productID = req.params.id; // lấy id đúng
    const result = await Product.findByIdAndDelete(productID);
    if(result){
      res.json({
        status: 200,
        message: 'success',
        data: result
      });
    } else {
      res.json({
        status: 404,
        message: 'pro not found'
      });
    }
  } catch (err) {
    res.status(500).json({ message: 'Lỗi server', error: err.message });
  }
});

// Add product into cart
router.post('/cart-add', async (req, res) => {
  try {
    const { userId, productId, quantity, size, note = '' } = req.body;

    const product = await Product.findById(productId);
    if (!product) return res.status(404).json({ message: 'Không tìm thấy sản phẩm' });

    const priceMap = { S: product.price.sizeS, M: product.price.sizeM, L: product.price.sizeL };
    const itemTotal = priceMap[size] * quantity;

    let cart = await Cart.findOne({ userId });

    if (!cart) {
      cart = new Cart({
        userId,
        products: [{ productId, quantity, size }],
        total: itemTotal,
        note
      });
    } else {
      const existingIndex = cart.products.findIndex(p =>
        p.productId.toString() === productId &&
        p.size === size
      );

      if (existingIndex !== -1) {
        cart.products[existingIndex].quantity += quantity;
      } else {
        cart.products.push({ productId, quantity, size });
      }

      cart.total = await Promise.all(cart.products.map(async (item) => {
        const prod = await Product.findById(item.productId);
        return prod ? prod.price[`size${item.size}`] * item.quantity : 0;
      })).then(values => values.reduce((sum, val) => sum + val, 0));
    }

    await cart.save();
    res.json({ message: 'Cập nhật giỏ hàng thành công', cart });
  } catch (err) {
    res.status(500).json({ message: 'Lỗi server', error: err.message });
  }
});

// Remove products from cart
router.delete('/cart/:userId/product/:productId/:size', async (req, res) => {
  try {
    const { userId, productId, size } = req.params;

    const cart = await Cart.findOne({ userId });
    if (!cart) return res.status(404).json({ message: 'Không tìm thấy giỏ hàng' });

    cart.products = cart.products.filter(p =>
      !(p.productId.toString() === productId && p.size === size)
    );

    cart.total = await Promise.all(cart.products.map(async (item) => {
      const prod = await Product.findById(item.productId);
      return prod ? prod.price[`size${item.size}`] * item.quantity : 0;
    })).then(values => values.reduce((sum, val) => sum + val, 0));

    await cart.save();
    res.json({ message: 'Đã xoá sản phẩm khỏi giỏ hàng', cart });
  } catch (err) {
    res.status(500).json({ message: 'Lỗi server', error: err.message });
  }
});

// Add order
router.post('/order-add', async (req, res) => {
  try {
    const { userId, note = '' } = req.body;

    const cart = await Cart.findOne({ userId });
    if (!cart || cart.products.length === 0) {
      return res.status(400).json({ message: 'Giỏ hàng trống' });
    }

    const newOrder = new Order({
      userId,
      products: cart.products,
      total: cart.total,
      note,
      status: 'pending'
    });

    await newOrder.save();
    await Cart.findByIdAndDelete(cart._id);

    res.status(201).json({ message: 'Đặt hàng thành công', order: newOrder });
  } catch (err) {
    res.status(500).json({ message: 'Lỗi server', error: err.message });
  }
});

module.exports = router;