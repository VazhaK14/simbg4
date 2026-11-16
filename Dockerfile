# Base image yang digunakan untuk membuat berkas JAR
FROM docker.io/library/eclipse-temurin:25-jdk AS build

# Membuat dan berpindah direrktori
WORKDIR /app

# Menyalin berkas Gradle
COPY gradle ./gradle
COPY gradlew build.gradle settings.gradle ./

# Menjalankan perintah, pada kasus ini, menghilangkan CRLF pada berkas
RUN sed -i 's/\r$//' gradlew && chmod +x gradlew

# Menyalin kode aplikasi
COPY src ./src

# Menjalankan perintah untuk membuat berkas JAR
RUN ./gradlew --no-daemon bootJar -x test && cp build/libs/*.jar app.jar

# Base image untuk menjalankan JAR
FROM docker.io/library/eclipse-temurin:25-jre

WORKDIR /app

# Menyalin berkas JAR dari build stage
COPY --from=build --chown=10001:10001 /app/app.jar ./app.jar

# Berganti user, by default Docker menggunakan root di kontainer
USER 10001:10001

# Porta yang digunakan aplikasi
EXPOSE 8080

# Perintah yang dijalankan begitu image dijalankan sebagai kontainer
ENTRYPOINT ["java", "-jar", "app.jar"]
