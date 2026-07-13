// ===== STATE =====
let currentIndex = 0;
const answers = {};
let timeLeft = durationSeconds;
let timerInterval;
const startTime = Date.now();

// ===== INIT =====
document.addEventListener("DOMContentLoaded", () => {
  buildDots();
  showQuestion(0);
  startTimer();
});

// ===== SHOW QUESTION =====
function showQuestion(index) {
  const slides = document.querySelectorAll(".question-slide");

  slides.forEach((slide, i) => {
    slide.style.display = i === index ? "block" : "none";
  });

  currentIndex = index;

  // Update counter
  document.getElementById("currentQ").textContent = index + 1;

  // Update progress bar
  const pct = Math.round((index / slides.length) * 100);
  document.getElementById("questionProgress").style.width = pct + "%";
  document.getElementById("progressPercent").textContent = pct + "% Complete";

  // Prev button
  document.getElementById("prevBtn").disabled = index === 0;

  // Next vs Submit
  const nextBtn = document.getElementById("nextBtn");
  const submitBtn = document.getElementById("submitBtn");

  if (index === slides.length - 1) {
    nextBtn.style.display = "none";
    submitBtn.style.display = "inline-block";
  } else {
    nextBtn.style.display = "inline-block";
    submitBtn.style.display = "none";
  }

  updateDots();
}

// ===== NAVIGATE =====
function navigate(direction) {
  const slides = document.querySelectorAll(".question-slide");
  let newIndex = currentIndex + direction;

  if (newIndex < 0) newIndex = 0;
  if (newIndex >= slides.length) newIndex = slides.length - 1;

  showQuestion(newIndex);
}

// ===== SELECT OPTION =====
function selectOption(el) {
  const questionId = el.getAttribute("data-question");
  const option = el.getAttribute("data-option");

  if (!questionId || !option) return;

  // Remove selected from all options in this question
  const allOptions = document.querySelectorAll(
    `.option-item[data-question="${questionId}"]`,
  );
  allOptions.forEach((opt) => {
    opt.classList.remove("selected");
    opt.querySelector(".option-label").style.background = "";
    opt.querySelector(".option-label").style.color = "";
  });

  // Select clicked option
  el.classList.add("selected");
  const label = el.querySelector(".option-label");
  if (label) {
    label.style.background = "#6366f1";
    label.style.color = "white";
  }

  // Save answer
  answers[questionId] = option;

  // Update dots
  updateDots();
}

// ===== DOTS =====
function buildDots() {
  const container = document.getElementById("dotsContainer");
  if (!container) return;
  container.innerHTML = "";

  const slides = document.querySelectorAll(".question-slide");
  slides.forEach((slide, i) => {
    const dot = document.createElement("div");
    dot.className = "dot";
    dot.title = `Question ${i + 1}`;
    dot.addEventListener("click", () => showQuestion(i));
    container.appendChild(dot);
  });
}

function updateDots() {
  const slides = document.querySelectorAll(".question-slide");
  const dots = document.querySelectorAll(".dot");

  slides.forEach((slide, i) => {
    const firstOption = slide.querySelector("[data-question]");
    if (!firstOption) return;

    const questionId = firstOption.getAttribute("data-question");
    const dot = dots[i];
    if (!dot) return;

    dot.classList.remove("answered", "current");

    if (i === currentIndex) {
      dot.classList.add("current");
    } else if (answers[questionId]) {
      dot.classList.add("answered");
    }
  });
}

// ===== TIMER =====
function startTimer() {
  updateTimerDisplay();

  timerInterval = setInterval(() => {
    timeLeft--;
    updateTimerDisplay();

    if (timeLeft <= 0) {
      clearInterval(timerInterval);
      autoSubmit();
    }
  }, 1000);
}

function updateTimerDisplay() {
  const mins = Math.floor(timeLeft / 60);
  const secs = timeLeft % 60;
  const display = document.getElementById("timeLeft");
  const timerEl = document.getElementById("timerDisplay");
  const progress = document.getElementById("timerProgress");

  if (display) {
    display.textContent =
      String(mins).padStart(2, "0") + ":" + String(secs).padStart(2, "0");
  }

  const pct = (timeLeft / durationSeconds) * 100;
  if (progress) {
    progress.style.width = pct + "%";
  }

  if (timerEl) {
    timerEl.classList.remove("warning", "danger");
    if (timeLeft <= 30) {
      timerEl.classList.add("danger");
      if (progress) progress.style.background = "#ef4444";
    } else if (timeLeft <= durationSeconds * 0.25) {
      timerEl.classList.add("warning");
      if (progress) progress.style.background = "#f59e0b";
    }
  }
}

function autoSubmit() {
  alert("Time is up! Submitting your quiz automatically.");
  submitQuiz();
}

// ===== SUBMIT =====
function submitQuiz() {
  clearInterval(timerInterval);

  const timeTaken = Math.round((Date.now() - startTime) / 1000);
  const slides = document.querySelectorAll(".question-slide");
  const answerList = [];

  slides.forEach((slide) => {
    const firstOption = slide.querySelector("[data-question]");
    if (firstOption) {
      const questionId = firstOption.getAttribute("data-question");
      answerList.push({
        questionId: parseInt(questionId),
        selectedAnswer: answers[questionId] || null,
      });
    }
  });

  const payload = {
    quizId: quizId,
    answers: answerList,
    timeTaken: timeTaken,
  };

  // Disable submit button to prevent double submit
  const submitBtn = document.getElementById("submitBtn");
  if (submitBtn) {
    submitBtn.disabled = true;
    submitBtn.textContent = "Submitting...";
  }

  fetch("/quiz/submit", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  })
    .then((res) => {
      if (!res.ok) throw new Error("Server error: " + res.status);
      return res.text();
    })
    .then((redirectUrl) => {
      window.location.href = redirectUrl;
    })
    .catch((err) => {
      console.error("Submission error:", err);
      alert("Error submitting quiz. Please try again.");
      if (submitBtn) {
        submitBtn.disabled = false;
        submitBtn.textContent = "Submit Quiz";
      }
    });
}
