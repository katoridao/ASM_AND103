var nodemailer = require('nodemailer');
const transport = nodemailer.createTransport({
    service: 'gmail',
    auth: {
        user: "hoanganhdao2k3@gmail.com", // Your email address
        pass: "123456"  // Your email password or app password
    }
});

module.exports = transport;