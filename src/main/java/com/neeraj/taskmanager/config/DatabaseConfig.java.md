<!-- Author: Neeraj Singh -->
# DatabaseConfig.java

Password code me likhne ki galti beginner projects me sabse common hai. Ye class `database.properties` file ko runtime par padhti hai aur teen values nikal kar deti hai: `jdbcUrl`, `username`, `password`.

Agar file nahi mili, ya `db.url` / `db.username` khaali chhoot gaya, to ye seedha readable `DatabaseException` throw kar deti hai — taaki aapko `NullPointerException` chase na karni pade. `password` key null nahi honi chahiye, par empty string (`db.password=`) allow ki hai kyunki kai local MySQL / H2 setups bina password ke chalte hain.
