# Use a lightweight Linux image with Java
FROM eclipse-temurin:17-jdk

WORKDIR /app

# Install Maven (needed to build project)
RUN apt-get update && \
    apt-get install -y maven && \
    rm -rf /var/lib/apt/lists/*

# Copy backend code
COPY backend /app/backend
COPY frontend /app/backend/frontend

# Build backend
WORKDIR /app/backend
RUN mvn clean package -DskipTests

# Expose port
EXPOSE 8080

# Run the backend
CMD ["java", "-cp", "target/sudoku-1.0-SNAPSHOT.jar", "com.example.sudoku.SudokuServer"]
