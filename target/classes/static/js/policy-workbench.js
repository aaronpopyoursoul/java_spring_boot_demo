 (function () {
    const config = window.policyWorkbenchConfig || { products: [] };
    const authTokenKey = "insuranceWorkbenchAccessToken";
    const state = {
        accessToken: localStorage.getItem(authTokenKey),
        currentUser: null,
        editLoaded: false,
        reviewLoaded: false
    };

    const globalMessage = document.getElementById("globalMessage");
    const globalError = document.getElementById("globalError");
    const premiumRatioHint = document.getElementById("premiumRatioHint");
    const riskLevelHint = document.getElementById("riskLevelHint");
    const duplicateWarningHint = document.getElementById("duplicateWarningHint");
    const documentHint = document.getElementById("documentHint");
    const queryMeta = document.getElementById("queryMeta");
    const queryResultBody = document.getElementById("queryResultBody");
    const loginForm = document.getElementById("loginForm");
    const logoutButton = document.getElementById("logoutButton");
    const authAnonymousState = document.getElementById("authAnonymousState");
    const authLoggedInState = document.getElementById("authLoggedInState");
    const currentUserDisplay = document.getElementById("currentUserDisplay");
    const currentUserRoles = document.getElementById("currentUserRoles");
    const accessHint = document.getElementById("accessHint");
    const createLockMessage = document.getElementById("createLockMessage");
    const queryLockMessage = document.getElementById("queryLockMessage");
    const editLockMessage = document.getElementById("editLockMessage");
    const reviewLockMessage = document.getElementById("reviewLockMessage");
    const reviewActorDisplay = document.getElementById("reviewActorDisplay");

    const createForm = document.getElementById("createForm");
    const queryForm = document.getElementById("queryForm");
    const editForm = document.getElementById("editForm");
    const reviewForm = document.getElementById("reviewForm");
    const formFeedbackMap = new Map([
        [createForm, createForm.querySelector("[data-form-feedback]")],
        [queryForm, queryForm.querySelector("[data-form-feedback]")],
        [editForm, editForm.querySelector("[data-form-feedback]")],
        [reviewForm, reviewForm.querySelector("[data-form-feedback]")],
        [loginForm, null]
    ]);

    const tabButtons = Array.from(document.querySelectorAll("[data-tab-target]"));
    const panels = Array.from(document.querySelectorAll("[data-tab-panel]"));

    tabButtons.forEach((button) => {
        button.addEventListener("click", () => {
            if (button.disabled || button.hidden) {
                return;
            }
            activateTab(button.dataset.tabTarget);
        });
    });

    [createForm, editForm].forEach((form) => {
        form.addEventListener("input", () => updateRealtimeHints(form));
    });

    [createForm, queryForm, editForm, reviewForm, loginForm].forEach(initializeValidation);

    reviewForm.addEventListener("change", updateDocumentHint);
    document.getElementById("queryResetButton").addEventListener("click", () => {
        queryForm.reset();
        queryResultBody.innerHTML = '<tr><td colspan="8" class="empty-row">尚未查詢資料</td></tr>';
        queryMeta.textContent = "";
        clearValidationState(queryForm);
        lockEditForm("請先到查詢案件頁籤查出目標案件，再從結果點選「帶入修改」。", true);
        lockReviewForm("請先從查詢結果帶入待審案件。", true);
    });

    document.querySelectorAll("[data-duplicate-check-target]").forEach((button) => {
        button.addEventListener("click", async () => {
            const target = button.dataset.duplicateCheckTarget;
            const form = target === "create" ? createForm : editForm;
            await runDuplicateCheck(form, target === "edit" ? form.applicationId.value : null);
        });
    });

    loginForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        if (!validateForm(loginForm)) {
            return;
        }
        const response = await requestJson("/api/v1/auth/login", "POST", {
            USERNAME: loginForm.username.value.trim(),
            PASSWORD: loginForm.password.value
        }, true, false);
        if (!response) {
            return;
        }
        state.accessToken = response.DATA.ACCESS_TOKEN;
        localStorage.setItem(authTokenKey, state.accessToken);
        state.currentUser = mapCurrentUser(response.DATA);
        loginForm.reset();
        showMessage(`登入成功，歡迎 ${state.currentUser.displayName}`);
        applyRoleAccess();
    });

    logoutButton.addEventListener("click", () => {
        clearAuthState();
        showMessage("已登出，工作台已切回唯讀狀態");
    });

    createForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        if (!validateForm(createForm)) {
            return;
        }
        const response = await requestJson("/api/v1/insurance/policy-applications", "POST", formToPayload(createForm));
        if (!response) {
            return;
        }
        showMessage(`新增成功，申請編號 ${response.DATA.APPLICATION_ID}`);
        createForm.reset();
        clearValidationState(createForm);
        updateRealtimeHints(createForm);
    });

    queryForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        if (!validateForm(queryForm)) {
            return;
        }
        const payload = {
            APPLICATION_ID: queryForm.applicationId.value.trim(),
            APPLICANT_ID_NO: queryForm.applicantIdNo.value.trim(),
            INSURED_ID_NO: queryForm.insuredIdNo.value.trim(),
            APPLICATION_STATUS: queryForm.applicationStatus.value,
            PRODUCT_CODE: queryForm.productCode.value,
            SUBMISSION_START_TIME: toApiDateTime(queryForm.submissionStartTime.value),
            SUBMISSION_END_TIME: toApiDateTime(queryForm.submissionEndTime.value),
            PAGE_NO: Number(queryForm.pageNo.value || 1),
            PAGE_SIZE: Number(queryForm.pageSize.value || 10),
            SORT_DIRECTION: queryForm.sortDirection.value || "DESC"
        };
        const response = await requestJson("/api/v1/insurance/policy-applications/query", "POST", payload);
        if (!response) {
            return;
        }
        renderQueryResults(response.DATA.RECORDS || []);
        queryMeta.textContent = `第 ${response.DATA.PAGE_NO} 頁 / 共 ${response.DATA.TOTAL_PAGES} 頁，總筆數 ${response.DATA.TOTAL_COUNT}`;
        showMessage(`查詢完成，共 ${response.DATA.TOTAL_COUNT} 筆`);
    });

    editForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        if (!state.editLoaded) {
            showError("請先從查詢結果載入要修改的案件");
            return;
        }
        if (!validateForm(editForm)) {
            return;
        }
        const applicationId = editForm.applicationId.value;
        const response = await requestJson(`/api/v1/insurance/policy-applications/${applicationId}`, "PUT", formToPayload(editForm));
        if (!response) {
            return;
        }
        showMessage(`修改成功，風險等級 ${response.DATA.RISK_LEVEL}`);
        updateRealtimeHints(editForm);
    });

    reviewForm.addEventListener("submit", async (event) => {
        event.preventDefault();
        if (!state.reviewLoaded) {
            showError("請先從查詢結果載入要審核的案件");
            return;
        }
        if (!validateForm(reviewForm)) {
            return;
        }
        const response = await requestJson("/api/v1/insurance/policy-applications/review", "POST", {
            APPLICATION_ID: reviewForm.applicationId.value.trim(),
            TARGET_STATUS: reviewForm.targetStatus.value,
            REJECTION_REASON: reviewForm.rejectionReason.value.trim() || null,
            DOCUMENTS_CONFIRMED: areDocumentsConfirmed()
        });
        if (!response) {
            return;
        }
        showMessage(`審核完成，最新狀態 ${response.DATA.CURRENT_STATUS}`);
        updateDocumentHint();
    });

    function formToPayload(form) {
        return {
            APPLICANT_ID_NO: form.applicantIdNo.value.trim(),
            APPLICANT_NAME: form.applicantName.value.trim(),
            APPLICANT_GENDER: form.applicantGender.value,
            APPLICANT_BIRTHDATE: form.applicantBirthdate.value,
            RELATIONSHIP_TO_INSURED: form.relationshipToInsured.value,
            INSURED_ID_NO: form.insuredIdNo.value.trim(),
            INSURED_NAME: form.insuredName.value.trim(),
            INSURED_GENDER: form.insuredGender.value,
            INSURED_BIRTHDATE: form.insuredBirthdate.value,
            PRODUCT_CODE: form.productCode.value,
            SUM_INSURED: Number(form.sumInsured.value),
            ANNUAL_PREMIUM: Number(form.annualPremium.value),
            CONTACT_PHONE: form.contactPhone.value.trim()
        };
    }

    function renderQueryResults(records) {
        if (!records.length) {
            queryResultBody.innerHTML = '<tr><td colspan="8" class="empty-row">查無資料</td></tr>';
            return;
        }

        queryResultBody.innerHTML = records.map((record) => {
            return `
                <tr>
                    <td>${escapeHtml(record.APPLICATION_ID)}</td>
                    <td>${escapeHtml(record.APPLICANT_NAME)}<br><small>${escapeHtml(record.APPLICANT_ID_NO)}</small></td>
                    <td>${escapeHtml(record.INSURED_NAME)}<br><small>${escapeHtml(record.INSURED_ID_NO)}</small></td>
                    <td>${escapeHtml(record.PRODUCT_CODE)}<br><small>${escapeHtml(record.PRODUCT_NAME)}</small></td>
                    <td>${escapeHtml(record.APPLICATION_STATUS)}</td>
                    <td><span class="${badgeClass(record.RISK_LEVEL)}">${escapeHtml(record.RISK_LEVEL)}</span></td>
                    <td>${formatRatio(record.PREMIUM_RATIO)}</td>
                    <td>${renderRowActions(record)}</td>
                </tr>
            `;
        }).join("");

        queryResultBody.querySelectorAll("[data-row-action]").forEach((button) => {
            button.addEventListener("click", () => {
                const record = records.find((item) => item.APPLICATION_ID === button.dataset.applicationId);
                if (!record) {
                    return;
                }
                if (button.dataset.rowAction === "edit") {
                    loadRecordToEdit(record);
                } else {
                    loadRecordToReview(record);
                }
            });
        });
    }

    function loadRecordToEdit(record) {
        editForm.applicationId.value = record.APPLICATION_ID;
        editForm.applicantIdNo.value = record.APPLICANT_ID_NO || "";
        editForm.applicantName.value = record.APPLICANT_NAME || "";
        editForm.applicantGender.value = record.APPLICANT_GENDER || "MALE";
        editForm.applicantBirthdate.value = record.APPLICANT_BIRTHDATE || "";
        editForm.relationshipToInsured.value = record.RELATIONSHIP_TO_INSURED || "SELF";
        editForm.insuredIdNo.value = record.INSURED_ID_NO || "";
        editForm.insuredName.value = record.INSURED_NAME || "";
        editForm.insuredGender.value = record.INSURED_GENDER || "MALE";
        editForm.insuredBirthdate.value = record.INSURED_BIRTHDATE || "";
        editForm.productCode.value = record.PRODUCT_CODE || "";
        editForm.sumInsured.value = record.SUM_INSURED || "";
        editForm.annualPremium.value = record.ANNUAL_PREMIUM || "";
        editForm.contactPhone.value = record.CONTACT_PHONE || "";
        state.editLoaded = true;
        unlockForm(editForm);
        editLockMessage.textContent = `已從查詢結果載入案件 ${record.APPLICATION_ID}，你現在可以修改後送出。`;
        clearValidationState(editForm);
        updateRealtimeHints(editForm);
        activateTab("editPanel");
        showMessage(`已載入案件 ${record.APPLICATION_ID} 到修改區`);
    }

    function loadRecordToReview(record) {
        reviewForm.applicationId.value = record.APPLICATION_ID;
        reviewForm.targetStatus.value = record.APPLICATION_STATUS === "REJECTED" ? "REJECTED" : "APPROVED";
        reviewForm.rejectionReason.value = record.REJECTION_REASON || "";
        state.reviewLoaded = true;
        unlockForm(reviewForm);
        reviewLockMessage.textContent = `已載入案件 ${record.APPLICATION_ID} 到審核區。`;
        clearValidationState(reviewForm);
        updateDocumentHint();
        activateTab("reviewPanel");
        showMessage(`已載入案件 ${record.APPLICATION_ID} 到審核區`);
    }

    async function runDuplicateCheck(form, currentApplicationId) {
        const applicantIdNo = form.applicantIdNo.value.trim();
        const insuredIdNo = form.insuredIdNo.value.trim();
        const productCode = form.productCode.value;
        if (!applicantIdNo || !insuredIdNo || !productCode) {
            duplicateWarningHint.textContent = "請先填妥投保人、被保險人與商品代碼後再檢查";
            return;
        }
        const response = await requestJson("/api/v1/insurance/policy-applications/query", "POST", {
            APPLICANT_ID_NO: applicantIdNo,
            INSURED_ID_NO: insuredIdNo,
            PRODUCT_CODE: productCode,
            APPLICATION_STATUS: "PENDING",
            PAGE_NO: 1,
            PAGE_SIZE: 10,
            SORT_DIRECTION: "DESC"
        }, false);
        if (!response) {
            return;
        }
        const records = (response.DATA && response.DATA.RECORDS) || [];
        const duplicates = currentApplicationId
            ? records.filter((item) => item.APPLICATION_ID !== currentApplicationId)
            : records;
        duplicateWarningHint.textContent = duplicates.length
            ? `偵測到 ${duplicates.length} 筆相似 PENDING 申請，送出前請再確認`
            : "未發現相同投保人/被保險人/商品的 PENDING 申請";
    }

    function updateRealtimeHints(form) {
        const premium = Number(form.annualPremium.value || 0);
        const sumInsured = Number(form.sumInsured.value || 0);
        const ratio = sumInsured > 0 ? premium / sumInsured : 0;
        premiumRatioHint.textContent = sumInsured > 0
            ? `${(ratio * 100).toFixed(2)}% ${ratio > 0.05 ? "，已超過 5% 上限" : ratio >= 0.04 ? "，接近 5% 上限" : "，落在安全區間"}`
            : "尚未計算";

        const relationship = form.relationshipToInsured.value;
        const insuredBirthdate = form.insuredBirthdate.value;
        riskLevelHint.textContent = evaluateRiskLevel(insuredBirthdate, relationship, sumInsured, ratio);
    }

    function evaluateRiskLevel(insuredBirthdate, relationship, sumInsured, ratio) {
        const age = insuredBirthdate ? calculateAge(insuredBirthdate) : 0;
        if (age >= 60 || sumInsured >= 3000000 || relationship === "PARENT" || relationship === "CHILD") {
            return "HIGH";
        }
        if (age >= 50 || sumInsured >= 1500000 || ratio >= 0.04 || relationship === "SPOUSE") {
            return "MEDIUM";
        }
        return "LOW";
    }

    function calculateAge(dateString) {
        const today = new Date();
        const birthday = new Date(dateString);
        let age = today.getFullYear() - birthday.getFullYear();
        const monthDiff = today.getMonth() - birthday.getMonth();
        if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birthday.getDate())) {
            age -= 1;
        }
        return age;
    }

    function updateDocumentHint() {
        documentHint.textContent = areDocumentsConfirmed()
            ? "文件檢核完成，可進入審核"
            : "尚有文件未確認，系統會拒絕送審";
    }

    function initializeValidation(form) {
        Array.from(form.elements).forEach((field) => {
            if (!field.name || field.type === "hidden" || field.tagName === "BUTTON" || field.type === "submit") {
                return;
            }
            const eventName = field.tagName === "SELECT" || field.type === "checkbox" ? "change" : "input";
            field.addEventListener(eventName, () => validateField(field, form, false));
            field.addEventListener("blur", () => validateField(field, form, true));
        });
    }

    function validateForm(form) {
        clearFormFeedback(form);
        clearMessages();

        const messages = [];
        const fields = Array.from(form.elements).filter((field) => field.name && field.type !== "hidden" && field.tagName !== "BUTTON" && field.type !== "submit" && !field.disabled);

        fields.forEach((field) => {
            const valid = validateField(field, form, true);
            if (!valid && field.validationMessage) {
                messages.push(field.validationMessage);
            }
        });

        if (form === queryForm && !hasQueryCriteria()) {
            messages.push("查詢至少要填一個條件，或指定一段送件時間");
        }

        if (form === reviewForm && !areDocumentsConfirmed()) {
            messages.push("送出審核前，請先完成三項文件勾選");
        }

        const uniqueMessages = [...new Set(messages.filter(Boolean))];
        if (!uniqueMessages.length) {
            return true;
        }

        renderFormFeedback(form, uniqueMessages);
        showError(uniqueMessages[0]);
        return false;
    }

    function validateField(field, form, revealMessage) {
        normalizeFieldValue(field);
        field.setCustomValidity("");

        const trimmedValue = typeof field.value === "string" ? field.value.trim() : field.value;
        let message = "";

        if (field.required && field.type !== "checkbox" && !trimmedValue) {
            message = `${getFieldLabel(field)}為必填`;
        }

        if (!message && (field.name === "applicantIdNo" || field.name === "insuredIdNo")) {
            if (trimmedValue && !/^[A-Z][0-9]{9}$/.test(trimmedValue)) {
                message = `${getFieldLabel(field)}格式需為 1 個英文字母加 9 碼數字`;
            }
        }

        if (!message && (field.name === "applicantName" || field.name === "insuredName")) {
            if (trimmedValue && trimmedValue.length < 2) {
                message = `${getFieldLabel(field)}至少需 2 個字`;
            }
        }

        if (!message && (field.name === "applicantBirthdate" || field.name === "insuredBirthdate")) {
            if (trimmedValue && new Date(trimmedValue) > new Date()) {
                message = `${getFieldLabel(field)}不可晚於今天`;
            }
        }

        if (!message && field.name === "contactPhone") {
            if (trimmedValue && !/^09\d{8}$/.test(trimmedValue)) {
                message = "聯絡電話需為 09 開頭的 10 碼手機號碼";
            }
        }

        if (!message && (field.name === "sumInsured" || field.name === "annualPremium")) {
            const numericValue = Number(field.value || 0);
            if (field.value && numericValue <= 0) {
                message = `${getFieldLabel(field)}需大於 0`;
            }
        }

        if (!message && field.name === "annualPremium") {
            const ratio = Number(form.sumInsured.value || 0) > 0 ? Number(field.value || 0) / Number(form.sumInsured.value || 0) : 0;
            if (ratio > 0.05) {
                message = "年繳保費不可超過保額的 5%";
            }
        }

        if (!message && field.name === "rejectionReason" && reviewForm.targetStatus.value === "REJECTED" && !trimmedValue) {
            message = "選擇 REJECTED 時必須填寫拒絕原因";
        }

        if (!message && field.name === "submissionEndTime") {
            const startTime = queryForm.submissionStartTime.value;
            if (startTime && trimmedValue && startTime > trimmedValue) {
                message = "結束時間不可早於起始時間";
            }
        }

        if (!message && !field.checkValidity()) {
            message = field.validationMessage;
        }

        field.setCustomValidity(message);
        renderFieldState(field, revealMessage ? message : "");
        return !message;
    }

    function normalizeFieldValue(field) {
        if (field.name === "applicantIdNo" || field.name === "insuredIdNo") {
            field.value = field.value.toUpperCase().replace(/\s+/g, "");
        }
        if (field.name === "contactPhone") {
            field.value = field.value.replace(/\D/g, "");
        }
    }

    function renderFieldState(field, message) {
        const wrapper = field.closest("label");
        if (!wrapper) {
            return;
        }
        const errorNode = ensureFieldErrorNode(wrapper);
        const hasMessage = Boolean(message);
        wrapper.classList.toggle("is-invalid", hasMessage);
        wrapper.classList.toggle("is-valid", !hasMessage && Boolean(field.value));
        errorNode.textContent = message;
        errorNode.classList.toggle("hidden", !hasMessage);
    }

    function ensureFieldErrorNode(wrapper) {
        let errorNode = wrapper.querySelector(".field-error");
        if (!errorNode) {
            errorNode = document.createElement("small");
            errorNode.className = "field-error hidden";
            wrapper.appendChild(errorNode);
        }
        return errorNode;
    }

    function renderFormFeedback(form, messages) {
        const feedbackNode = formFeedbackMap.get(form);
        if (!feedbackNode) {
            return;
        }
        feedbackNode.innerHTML = `<strong>請先修正以下欄位</strong>${messages.map((message) => `<div>${escapeHtml(message)}</div>`).join("")}`;
        feedbackNode.classList.remove("hidden");
    }

    function clearFormFeedback(form) {
        const feedbackNode = formFeedbackMap.get(form);
        if (!feedbackNode) {
            return;
        }
        feedbackNode.textContent = "";
        feedbackNode.classList.add("hidden");
    }

    function clearValidationState(form) {
        clearFormFeedback(form);
        Array.from(form.elements).forEach((field) => {
            if (!field.name) {
                return;
            }
            field.setCustomValidity("");
            renderFieldState(field, "");
        });
    }

    function hasQueryCriteria() {
        return Boolean(
            queryForm.applicationId.value.trim()
            || queryForm.applicantIdNo.value.trim()
            || queryForm.insuredIdNo.value.trim()
            || queryForm.applicationStatus.value
            || queryForm.productCode.value
            || queryForm.submissionStartTime.value
            || queryForm.submissionEndTime.value
        );
    }

    function getFieldLabel(field) {
        const label = field.closest("label");
        if (!label) {
            return field.name;
        }
        return label.childNodes[0].textContent.trim();
    }

    function areDocumentsConfirmed() {
        return [reviewForm.docIdentity, reviewForm.docProposal, reviewForm.docHealth].every((checkbox) => checkbox.checked);
    }

    async function requestJson(url, method, payload, showFailure = true, requiresAuth = true) {
        clearMessages();
        if (requiresAuth && !state.accessToken) {
            if (showFailure) {
                showError("請先登入後再執行此操作");
            }
            return null;
        }
        try {
            const response = await fetch(url, {
                method,
                headers: buildHeaders(requiresAuth),
                body: payload == null ? null : JSON.stringify(payload)
            });
            const data = await response.json();
            if (!response.ok || data.SUCCESS === false) {
                if (response.status === 401) {
                    clearAuthState(false);
                }
                if (showFailure) {
                    showError(`${data.CODE || "HTTP_ERROR"} - ${data.MESSAGE || "Request failed"}`);
                }
                return null;
            }
            return data;
        } catch (error) {
            if (showFailure) {
                showError(error.message || "Request failed");
            }
            return null;
        }
    }

    function activateTab(panelId) {
        const button = tabButtons.find((candidate) => candidate.dataset.tabTarget === panelId);
        if (!button || button.disabled || button.hidden) {
            return;
        }
        tabButtons.forEach((button) => {
            button.classList.toggle("active", button.dataset.tabTarget === panelId);
        });
        panels.forEach((panel) => {
            panel.classList.toggle("active", panel.id === panelId);
        });
    }

    function showMessage(message) {
        globalError.classList.add("hidden");
        globalMessage.textContent = message;
        globalMessage.classList.remove("hidden");
    }

    function showError(message) {
        globalMessage.classList.add("hidden");
        globalError.textContent = message;
        globalError.classList.remove("hidden");
    }

    function clearMessages() {
        globalMessage.classList.add("hidden");
        globalError.classList.add("hidden");
    }

    function buildHeaders(requiresAuth) {
        const headers = { "Content-Type": "application/json" };
        if (requiresAuth && state.accessToken) {
            headers.Authorization = `Bearer ${state.accessToken}`;
        }
        return headers;
    }

    function mapCurrentUser(data) {
        return {
            username: data.USERNAME,
            displayName: data.DISPLAY_NAME,
            roles: data.ROLES || []
        };
    }

    async function hydrateCurrentUser() {
        if (!state.accessToken) {
            applyRoleAccess();
            return;
        }
        const response = await requestJson("/api/v1/auth/me", "GET", null, false, true);
        if (!response) {
            clearAuthState(false);
            return;
        }
        state.currentUser = mapCurrentUser(response.DATA);
        applyRoleAccess();
    }

    function applyRoleAccess() {
        const roles = state.currentUser?.roles || [];
        const applicant = roles.includes("APPLICANT");
        const reviewer = roles.includes("REVIEWER");
        const authenticated = Boolean(state.currentUser);

        authAnonymousState.classList.toggle("hidden", authenticated);
        authLoggedInState.classList.toggle("hidden", !authenticated);
        currentUserDisplay.textContent = authenticated ? `${state.currentUser.displayName} (${state.currentUser.username})` : "未登入";
        currentUserRoles.innerHTML = roles.map((role) => `<span class="role-pill">${escapeHtml(role)}</span>`).join("");
        accessHint.textContent = !authenticated
            ? ""
            : applicant && reviewer
                ? "你同時擁有投保與審核權限。"
                : applicant
                    ? "目前為 APPLICANT，可新增、查詢與修改案件。"
                    : "目前為 REVIEWER，可查詢與審核案件。";
        reviewActorDisplay.textContent = authenticated ? state.currentUser.displayName : "未登入";

        setTabEnabled("createPanel", applicant);
        setTabEnabled("queryPanel", authenticated);
        setTabEnabled("editPanel", applicant);
        setTabEnabled("reviewPanel", reviewer);

        setFormAvailability(createForm, applicant, createLockMessage, "請先以 APPLICANT 身分登入後，再建立投保申請。");
        setFormAvailability(queryForm, authenticated, queryLockMessage, "請先登入後再查詢案件。");
        lockEditForm(applicant ? "請先到查詢案件頁籤查出目標案件，再從結果點選「帶入修改」。" : "此功能僅開放 APPLICANT 使用。", !applicant || !state.editLoaded);
        lockReviewForm(reviewer ? "請先從查詢結果帶入待審案件。" : "此功能僅開放 REVIEWER 使用。", !reviewer || !state.reviewLoaded);

        const preferredPanel = authenticated ? (applicant ? "createPanel" : "queryPanel") : null;
        if (!preferredPanel) {
            tabButtons.forEach((button) => button.classList.remove("active"));
            panels.forEach((panel) => panel.classList.remove("active"));
            return;
        }
        const currentActive = tabButtons.find((button) => button.classList.contains("active") && !button.disabled && !button.hidden);
        if (!currentActive) {
            activateTab(preferredPanel);
        }
    }

    function setTabEnabled(panelId, enabled) {
        const button = tabButtons.find((candidate) => candidate.dataset.tabTarget === panelId);
        if (!button) {
            return;
        }
        button.disabled = !enabled;
        button.hidden = !enabled;
    }

    function setFormAvailability(form, enabled, noteElement, lockedMessage) {
        form.closest(".workspace-panel").classList.toggle("is-locked", !enabled);
        noteElement.classList.toggle("hidden", enabled);
        if (!enabled) {
            noteElement.textContent = lockedMessage;
        }
        Array.from(form.elements).forEach((field) => {
            if (field.type === "hidden") {
                return;
            }
            field.disabled = !enabled;
        });
    }

    function lockEditForm(message, locked) {
        state.editLoaded = !locked && state.editLoaded;
        editForm.closest(".workspace-panel").classList.toggle("is-locked", locked);
        editLockMessage.textContent = message;
        Array.from(editForm.elements).forEach((field) => {
            if (field.type === "hidden") {
                return;
            }
            field.disabled = locked;
        });
        if (locked) {
            state.editLoaded = false;
        }
    }

    function lockReviewForm(message, locked) {
        state.reviewLoaded = !locked && state.reviewLoaded;
        reviewForm.closest(".workspace-panel").classList.toggle("is-locked", locked);
        reviewLockMessage.textContent = message;
        Array.from(reviewForm.elements).forEach((field) => {
            if (field.type === "hidden") {
                return;
            }
            field.disabled = locked;
        });
        if (locked) {
            state.reviewLoaded = false;
        }
    }

    function unlockForm(form) {
        Array.from(form.elements).forEach((field) => {
            if (field.type === "hidden") {
                return;
            }
            field.disabled = false;
        });
    }

    function renderRowActions(record) {
        const roles = state.currentUser?.roles || [];
        const actions = [];
        if (roles.includes("APPLICANT") && record.APPLICATION_STATUS === "PENDING") {
            actions.push(`<button type="button" data-row-action="edit" data-application-id="${escapeHtml(record.APPLICATION_ID)}">帶入修改</button>`);
        }
        if (roles.includes("REVIEWER") && record.APPLICATION_STATUS === "PENDING") {
            actions.push(`<button type="button" data-row-action="review" data-application-id="${escapeHtml(record.APPLICATION_ID)}">帶入審核</button>`);
        }
        return actions.length ? `<div class="inline-actions">${actions.join("")}</div>` : '<span class="empty-row">無可用操作</span>';
    }

    function clearAuthState(showLoginHint = true) {
        localStorage.removeItem(authTokenKey);
        state.accessToken = null;
        state.currentUser = null;
        state.editLoaded = false;
        state.reviewLoaded = false;
        lockEditForm("請先到查詢案件頁籤查出目標案件，再從結果點選「帶入修改」。", true);
        lockReviewForm("請先以 REVIEWER 身分登入，並從查詢結果帶入待審案件。", true);
        setFormAvailability(createForm, false, createLockMessage, "請先以 APPLICANT 身分登入後，再建立投保申請。");
        setFormAvailability(queryForm, false, queryLockMessage, "請先登入後再查詢案件。");
        queryResultBody.innerHTML = '<tr><td colspan="8" class="empty-row">尚未查詢資料</td></tr>';
        queryMeta.textContent = "";
        if (showLoginHint) {
            accessHint.textContent = "";
        }
        applyRoleAccess();
    }

    function escapeHtml(value) {
        return String(value ?? "")
            .replaceAll("&", "&amp;")
            .replaceAll("<", "&lt;")
            .replaceAll(">", "&gt;")
            .replaceAll('"', "&quot;")
            .replaceAll("'", "&#39;");
    }

    function formatRatio(value) {
        const numericValue = Number(value || 0);
        return `${(numericValue * 100).toFixed(2)}%`;
    }

    function badgeClass(level) {
        if (level === "HIGH") {
            return "badge-high";
        }
        if (level === "MEDIUM") {
            return "badge-medium";
        }
        return "badge-low";
    }

    function toApiDateTime(value) {
        return value ? `${value}:00` : null;
    }

    updateRealtimeHints(createForm);
    updateRealtimeHints(editForm);
    updateDocumentHint();
    clearAuthState(false);
    hydrateCurrentUser();
})();