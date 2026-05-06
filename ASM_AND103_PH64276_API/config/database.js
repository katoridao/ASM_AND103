const mongoose = require("mongoose");
const mongoURL =
  "mongodb+srv://dha:CFXTIuAcS2exXwYX@cluster0.0d8h8v8.mongodb.net/ASM_AND103_PH64276"; // require password and database name

// connect mongodb
const connect = async () => {
  try {
    await mongoose
      .connect(mongoURL)
      .then(() => {
        console.log("kết nối mongodb thành công");
      })
      .catch((err) => {
        console.log("kết nối thất bại");
      });
  } catch (error) {
    console.log("kết nối thất bại" + error);
  }
};
module.exports = { connect };