const mongoose = require('mongoose');

const UserSchema = new mongoose.Schema({
    name: { type: String, required: true },
    gender: { type: String, enum: ['Nam', 'Nữ'], required: true },
    dateOfBirth: { type: String, required: true },
    phone: { type: String, required: true, unique: true },
    password: { type: String, required: true, minLength: 6 },
}, {
    timestamps: true
});

module.exports = mongoose.model('User', UserSchema);