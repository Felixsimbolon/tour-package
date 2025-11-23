FROM gradle:8.5-jdk21 AS build

WORKDIR /app

# 1. Copy file konfigurasi Gradle dulu (Jarang berubah)
COPY build.gradle settings.gradle ./
# Copy folder gradle wrapper (jika pakai wrapper)
COPY gradle ./gradle

# 2. Download Dependencies (PRE-FETCH)
# Langkah ini akan dicache oleh Docker selama file build.gradle tidak berubah.
# Kita jalankan task ringan 'dependencies' atau 'classes' untuk memancing download.
RUN gradle dependencies --no-daemon --refresh-dependencies || gradle dependencies --no-daemon --refresh-dependencies
# 3. Baru copy Source Code (Sering berubah)
COPY src ./src

# 4. Build aplikasi
# Karena dependencies sudah ada di layer sebelumnya (cache),
# langkah ini hanya akan compile source code Anda saja (Cepat!)
RUN gradle clean build -x test --no-daemon

# --- Runtime Stage (Tidak berubah, sudah bagus) ---
FROM eclipse-temurin:21-jre-alpine

WORKDIR /app

COPY --from=build /app/build/libs/*.jar app.jar

EXPOSE 8081

ENTRYPOINT ["java", "-jar", "app.jar"]