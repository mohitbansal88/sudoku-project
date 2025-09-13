const table = document.getElementById("sudoku-grid");

// Mock Sudoku grid (0 = empty cell)
const mockGrid = [
  [5,3,0,0,7,0,0,0,0],
  [6,0,0,1,9,5,0,0,0],
  [0,9,8,0,0,0,0,6,0],
  [8,0,0,0,6,0,0,0,3],
  [4,0,0,8,0,3,0,0,1],
  [7,0,0,0,2,0,0,0,6],
  [0,6,0,0,0,0,2,8,0],
  [0,0,0,4,1,9,0,0,5],
  [0,0,0,0,8,0,0,7,9]
];

// Build Sudoku board using mock grid
for (let i = 0; i < 9; i++) {
  const row = document.createElement("tr");
  for (let j = 0; j < 9; j++) {
    const cell = document.createElement("td");
    const input = document.createElement("input");
    input.type = "text";    // Use text, not number
    input.maxLength = 1;    // Only one character allowed

    // Pre-fill fixed clues and disable editing
    if (mockGrid[i][j] !== 0) {
      input.value = mockGrid[i][j];
      input.readOnly = true;
      input.style.backgroundColor = "#e0e0e0"; // grey for clues
    }

    // Restrict typing to digits 1–9
    input.addEventListener("input", (e) => {
      e.target.value = e.target.value.replace(/[^1-9]/g, "");
    });

    // Validate on change
    input.addEventListener("change", () => {
      const value = input.value;
      if (!/^[1-9]$/.test(value)) {
        input.style.backgroundColor = "";
        input.value = "";
        return;
      }
      validateMove(i, j, input);
    });

    cell.appendChild(input);
    row.appendChild(cell);
  }
  table.appendChild(row);
}

async function validateMove(row, col, input) {
  const value = input.value;
  if (!value) return;

  // Client-side guard
  if (!/^[1-9]$/.test(value)) {
    alert("Please enter a number between 1 and 9");
    input.style.backgroundColor = "";
    input.value = "";
    return;
  }

  try {
    const response = await fetch("/validate", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ row, col, value: parseInt(value, 10) })
    });

    if (!response.ok) throw new Error("Server error");
    const data = await response.json();

    if (data.valid) {
      input.style.backgroundColor = "#c8e6c9"; // light green
    } else {
      input.style.backgroundColor = "#ffcdd2"; // light red
      input.value = "";
    }
  } catch (err) {
    console.error("Validation error:", err);
    input.style.backgroundColor = "";
  }
}