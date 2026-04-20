// 获取页面上的主要 DOM 元素，后续用于读取输入、显示提示和控制弹窗。
const form = document.getElementById("registerForm");
const messageEl = document.getElementById("message");
const submitBtn = document.getElementById("submitBtn");
const captchaImage = document.getElementById("captchaImage");
const refreshCaptchaBtn = document.getElementById("refreshCaptcha");
const successModal = document.getElementById("successModal");
const closeSuccessModalBtn = document.getElementById("closeSuccessModal");

// 当前验证码的唯一编号，提交注册时会和验证码文本一起传给后端。
let captchaId = "";

// 表单字段集合，方便通过字段名统一读取输入框。
const fields = {
  studentId: document.getElementById("studentId"),
  username: document.getElementById("username"),
  password: document.getElementById("password"),
  confirmPassword: document.getElementById("confirmPassword"),
  realName: document.getElementById("realName"),
  email: document.getElementById("email"),
  phone: document.getElementById("phone"),
  birthday: document.getElementById("birthday"),
  captchaCode: document.getElementById("captchaCode"),
};

// 错误提示元素集合，每个输入框对应一个错误提示区域。
const errorEls = {
  studentId: document.getElementById("studentIdError"),
  username: document.getElementById("usernameError"),
  password: document.getElementById("passwordError"),
  confirmPassword: document.getElementById("confirmPasswordError"),
  realName: document.getElementById("realNameError"),
  email: document.getElementById("emailError"),
  phone: document.getElementById("phoneError"),
  birthday: document.getElementById("birthdayError"),
  captchaCode: document.getElementById("captchaCodeError"),
};

// 字段校验顺序，提交时会按照该顺序逐项检查。
const fieldOrder = [
  "studentId",
  "username",
  "password",
  "confirmPassword",
  "realName",
  "email",
  "phone",
  "birthday",
  "captchaCode",
];

// 记录用户已经操作过的字段，避免页面刚打开就显示一堆错误。
const touched = new Set();

// 打开注册成功弹窗。
function openSuccessModal() {
  successModal.classList.remove("hidden");
}

// 关闭注册成功弹窗。
function closeSuccessModal() {
  successModal.classList.add("hidden");
}

// 设置页面底部的全局提示信息。
function setMessage(text, type = "") {
  messageEl.textContent = text;
  messageEl.className = type;
}

// 读取指定字段的值，并去掉首尾空格。
function valueOf(name) {
  return fields[name].value.trim();
}

// 设置单个字段的错误提示和无障碍状态。
function setFieldError(name, errorText) {
  const input = fields[name];
  const errorEl = errorEls[name];
  errorEl.textContent = errorText || "";
  input.classList.toggle("is-invalid", Boolean(errorText));
  input.setAttribute("aria-invalid", errorText ? "true" : "false");
}

// 将 yyyy-MM-dd 字符串转换成 Date 对象，同时过滤非法日期。
function parseBirthday(dateText) {
  if (!/^\d{4}-\d{2}-\d{2}$/.test(dateText)) {
    return null;
  }
  const [y, m, d] = dateText.split("-").map(Number);
  const parsed = new Date(y, m - 1, d);
  if (
    parsed.getFullYear() !== y ||
    parsed.getMonth() !== m - 1 ||
    parsed.getDate() !== d
  ) {
    return null;
  }
  return parsed;
}

// 根据生日计算当前年龄。
function ageOf(date) {
  const now = new Date();
  let age = now.getFullYear() - date.getFullYear();
  const monthGap = now.getMonth() - date.getMonth();
  if (monthGap < 0 || (monthGap === 0 && now.getDate() < date.getDate())) {
    age -= 1;
  }
  return age;
}

// 校验学号：不能为空、只能是数字、必须 8 位。
function validateStudentId(value) {
  if (!value) return "学号不能为空";
  if (!/^\d+$/.test(value)) return "学号只能包含数字";
  if (value.length !== 8) return "学号必须是8位数字";
  return "";
}

// 校验用户名：4-16 位字母、数字或下划线。
function validateUsername(value) {
  if (!value) return "账号不能为空";
  if (!/^[a-zA-Z0-9_]+$/.test(value)) return "用户名只能由字母、数字、下划线组成";
  if (value.length < 4 || value.length > 16) return "用户名必须是4-16位字母、数字或下划线";
  return "";
}

// 校验密码：6-20 位，且必须包含字母和数字。
function validatePassword(value) {
  if (!value) return "密码不能为空";
  if (value.length < 6 || value.length > 20) return "密码长度必须在6-20位";
  if (!/[A-Za-z]/.test(value)) return "密码没有包含字母";
  if (!/\d/.test(value)) return "密码没有包含数字";
  if (!/^[A-Za-z\d]+$/.test(value)) return "密码只能包含字母和数字";
  return "";
}

// 校验确认密码：必须和密码字段一致。
function validateConfirmPassword(value) {
  if (!value) return "重复密码不能为空";
  if (!valueOf("password")) return "请先输入密码";
  if (value !== valueOf("password")) return "两次输入的密码不一致";
  return "";
}

// 校验真实姓名：2-4 个汉字。
function validateRealName(value) {
  if (!value) return "用户姓名不能为空";
  if (!/^[\u4e00-\u9fa5]+$/.test(value)) return "真实姓名只能是汉字";
  if (value.length < 2 || value.length > 4) return "真实姓名必须是2-4个汉字";
  return "";
}

// 校验邮箱格式。
function validateEmail(value) {
  if (!value) return "邮箱不能为空";
  if (!/^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$/.test(value)) return "邮箱格式不对";
  return "";
}

// 校验手机号格式。
function validatePhone(value) {
  if (!value) return "联系方式不能为空";
  if (!/^\d+$/.test(value)) return "手机号只能包含数字";
  if (!/^1[3-9]\d{9}$/.test(value)) return "手机号格式不正确";
  return "";
}

// 校验出生日期，并限制年龄在 18 到 25 岁之间。
function validateBirthday(value) {
  if (!value) return "出生日期不能为空";
  const date = parseBirthday(value);
  if (!date) return "出生日期格式必须为 yyyy-MM-dd";
  const age = ageOf(date);
  if (age < 18 || age > 25) return "年龄必须在18到25岁之间";
  return "";
}

// 校验验证码输入。
function validateCaptchaCode(value) {
  if (!value) return "验证码不能为空";
  if (!/^\d{4}$/.test(value)) return "验证码应为4位数字";
  if (!captchaId) return "验证码未准备好，请点击“换一张”";
  return "";
}

// 字段名和对应校验函数的映射表。
const validators = {
  studentId: validateStudentId,
  username: validateUsername,
  password: validatePassword,
  confirmPassword: validateConfirmPassword,
  realName: validateRealName,
  email: validateEmail,
  phone: validatePhone,
  birthday: validateBirthday,
  captchaCode: validateCaptchaCode,
};

// 校验单个字段，可根据是否已操作过决定是否立即显示错误。
function validateField(name, options = {}) {
  const { force = false } = options;
  const value = valueOf(name);
  const needValidate = force || touched.has(name) || Boolean(value);
  if (!needValidate) {
    setFieldError(name, "");
    return true;
  }

  const error = validators[name](value);
  setFieldError(name, error);
  return !error;
}

// 校验所有字段，提交表单时会强制校验每一项。
function validateAllFields(force = false) {
  if (force) {
    for (const name of fieldOrder) {
      touched.add(name);
    }
  }

  let allValid = true;
  for (const name of fieldOrder) {
    if (!validateField(name, { force })) {
      allValid = false;
    }
  }
  return allValid;
}

// 绑定实时校验事件，用户输入或离开输入框时立即更新提示。
function bindRealtimeValidation() {
  for (const name of fieldOrder) {
    const input = fields[name];
    input.addEventListener("input", () => {
      touched.add(name);
      validateField(name);
      if (name === "password") {
        validateField("confirmPassword");
      }
    });
    input.addEventListener("blur", () => {
      touched.add(name);
      validateField(name);
      if (name === "password") {
        validateField("confirmPassword");
      }
    });
  }
}

// 从后端加载验证码图片，并保存对应的 captchaId。
async function loadCaptcha() {
  // 加载新验证码前先清空旧的验证码编号。
  captchaId = "";
  validateField("captchaCode");
  refreshCaptchaBtn.disabled = true;

  try {
    // 请求后端验证码接口。
    const resp = await fetch("/captcha");
    const payload = await resp.json();

    // 后端返回异常或数据缺失时，抛出错误并进入 catch 分支。
    if (!resp.ok || payload?.code !== 200 || !payload?.data?.captchaId) {
      throw new Error(payload?.message || "验证码加载失败");
    }

    // 保存验证码编号，并把 Base64 图片显示到页面上。
    captchaId = payload.data.captchaId;
    captchaImage.src = payload.data.imageBase64;
    captchaImage.alt = "验证码图片";
    validateField("captchaCode");
  } catch (err) {
    // 验证码加载失败时清空图片并显示错误提示。
    captchaId = "";
    captchaImage.src = "";
    captchaImage.alt = "验证码加载失败";
    setMessage(err.message || "验证码加载失败", "error");
    validateField("captchaCode");
  } finally {
    refreshCaptchaBtn.disabled = false;
  }
}

// 根据当前表单内容组装提交给后端的 JSON 数据。
function buildPayload() {
  return {
    studentId: valueOf("studentId"),
    username: valueOf("username"),
    password: valueOf("password"),
    confirmPassword: valueOf("confirmPassword"),
    realName: valueOf("realName"),
    email: valueOf("email"),
    phone: valueOf("phone"),
    birthday: valueOf("birthday"),
    captchaId,
    captchaCode: valueOf("captchaCode"),
  };
}

// 清空所有字段错误提示和已操作记录。
function clearFieldErrors() {
  touched.clear();
  for (const name of fieldOrder) {
    setFieldError(name, "");
  }
}

// 提交注册表单。
async function submitRegister(event) {
  // 阻止浏览器默认表单提交，改为使用 fetch 发送 JSON。
  event.preventDefault();

  // 前端校验不通过时不发送请求。
  if (!validateAllFields(true)) {
    setMessage("请先修正红色提示项", "error");
    return;
  }

  const payload = buildPayload();

  // 提交过程中禁用按钮，避免重复提交。
  submitBtn.disabled = true;
  submitBtn.textContent = "提交中";
  setMessage("");

  try {
    // 调用后端注册接口。
    const resp = await fetch("/students/register", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload),
    });
    const result = await resp.json();

    // 统一处理后端返回的失败结果。
    if (!resp.ok || result?.code !== 200) {
      throw new Error(result?.message || "注册失败");
    }

    // 注册成功后显示弹窗、重置表单，并重新加载验证码。
    setMessage(result.message || "注册成功", "success");
    openSuccessModal();
    form.reset();
    await loadCaptcha();
  } catch (err) {
    // 注册失败时显示错误，并重新加载验证码，避免旧验证码被重复使用。
    setMessage(err.message || "注册失败，请稍后再试", "error");
    await loadCaptcha();
  } finally {
    // 无论成功失败，都恢复提交按钮状态。
    submitBtn.disabled = false;
    submitBtn.textContent = "注册";
  }
}

// 初始化实时校验。
bindRealtimeValidation();

// 绑定表单提交事件。
form.addEventListener("submit", submitRegister);

// 重置表单后清空提示，并刷新验证码。
form.addEventListener("reset", () => {
  window.setTimeout(() => {
    clearFieldErrors();
    setMessage("");
    loadCaptcha();
  }, 0);
});

// 点击“换一张”时重新加载验证码。
refreshCaptchaBtn.addEventListener("click", loadCaptcha);

// 点击弹窗按钮关闭成功提示。
closeSuccessModalBtn.addEventListener("click", closeSuccessModal);

// 点击弹窗遮罩区域关闭成功提示。
successModal.addEventListener("click", (event) => {
  if (event.target === successModal) {
    closeSuccessModal();
  }
});

// 按 Escape 键关闭成功弹窗。
document.addEventListener("keydown", (event) => {
  if (event.key === "Escape" && !successModal.classList.contains("hidden")) {
    closeSuccessModal();
  }
});

// 页面加载完成后立即获取第一张验证码。
loadCaptcha();
