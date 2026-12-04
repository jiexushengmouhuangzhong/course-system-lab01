const courseList = document.querySelector("#course-list");
const courseRows = document.querySelector("#course-rows");
const courseCount = document.querySelector("#course-count");
const message = document.querySelector("#courses-message");
const retry = document.querySelector("#retry");

function renderRows(courses) {
  const rows = document.createDocumentFragment();
  for (const course of courses) {
    const row = document.createElement("tr");
    for (const value of [course.courseId, course.courseName, course.teacherName]) {
      row.insertCell().textContent = value;
    }
    for (const value of [course.credits, course.capacity, course.remaining]) {
      const cell = row.insertCell();
      cell.className = "numeric";
      cell.textContent = value;
    }
    rows.append(row);
  }
  courseRows.replaceChildren(rows);
}

async function loadCourses() {
  retry.hidden = true;
  message.hidden = false;
  message.textContent = "正在加载课程…";

  try {
    const response = await fetch("./api/courses", { credentials: "same-origin" });
    const result = await response.json();

    if (response.status === 401 && result.code === "UNAUTHORIZED") {
      window.location.replace("./index.html?reason=session");
      return;
    }
    if (!response.ok || result.code !== "SUCCESS" || !Array.isArray(result.data)) {
      throw new Error("课程查询失败");
    }
    if (result.data.length === 0) {
      message.textContent = "暂无可选课程";
      return;
    }

    renderRows(result.data);
    courseCount.textContent = result.data.length + " 门课程";
    courseCount.hidden = false;
    courseList.hidden = false;
    message.hidden = true;
  } catch {
    message.textContent = "暂时无法加载课程，请重试。";
    retry.hidden = false;
  }
}

retry.addEventListener("click", loadCourses);
loadCourses();
