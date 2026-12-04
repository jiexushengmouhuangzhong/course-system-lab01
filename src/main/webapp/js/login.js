const form = document.querySelector("#login-form");
const submitButton = form.querySelector('button[type="submit"]');
const message = document.querySelector("#login-message");

function showMessage(text) {
  message.textContent = text;
  message.hidden = !text;
}

if (new URLSearchParams(window.location.search).get("reason") === "session") {
  showMessage("请重新登录后查看可选课程。");
}

form.addEventListener("submit", async (event) => {
  event.preventDefault();
  const studentId = form.elements.studentId.value;
  const password = form.elements.password.value;
  submitButton.disabled = true;
  showMessage("");

  try {
    const response = await fetch("./api/login", {
      method: "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded; charset=UTF-8" },
      body: new URLSearchParams({ studentId, password }),
      credentials: "same-origin"
    });
    const result = await response.json();

    if (response.ok && result.code === "SUCCESS") {
      form.reset();
      window.location.assign("./courses.html");
    } else if (response.status === 400 && result.code === "INVALID_PARAMETER") {
      showMessage("请输入学号和密码，两个字段均不能为空白。");
    } else if (response.status === 401 && result.code === "INVALID_CREDENTIALS") {
      showMessage("学号或密码错误，请重试。");
    } else {
      showMessage("登录暂时无法完成，请稍后重试。");
    }
  } catch {
    showMessage("无法读取服务器响应，请重试。");
  } finally {
    submitButton.disabled = false;
  }
});
