# Sudoku Game

# 🧩 Sudoku Game (Java Backend + JS Frontend)

A simple Sudoku web app built with:
- **Frontend**: Vanilla JavaScript, HTML, and CSS  
- **Backend**: Java (HttpServer, no frameworks)  
- **Validation**: Performed server-side through `/validate`  
- **Deployment**: Dockerized and ready for AWS (Elastic Beanstalk or EC2)

---

## How to Run

### Local
1. cd backend
2. Run backend: `mvn clean package && java -cp target/sudoku-1.0-SNAPSHOT.jar com.example.sudoku.SudokuServer`
3. Open `http://localhost:8080` in browser.

### Docker
1. Build image: `docker build -t sudoku-game .`
2. Run container: `docker run -p 8080:8080 sudoku-game`
3. Open `http://localhost:8080` in browser.


# Frontend Behavior

- Loads a mock Sudoku grid (script.js) as the default puzzle.
- Pre-filled numbers are read-only and styled in gray.
- User-editable cells only accept digits 1–9.
- ✅ Correct value → Cell turns light green.
- ❌ Incorrect value → Cell turns light red and is cleared.
- Validation is performed server-side through /validate.