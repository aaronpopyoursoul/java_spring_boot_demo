const { test, expect } = require("@playwright/test");

function buildId(prefix, genderDigit, seed) {
    const digits = String(seed % 100000000).padStart(8, "0");
    return `${prefix}${genderDigit}${digits}`;
}

async function fillApplicationForm(form, data) {
    await form.locator('input[name="applicantIdNo"]').fill(data.applicantIdNo);
    await form.locator('input[name="applicantName"]').fill(data.applicantName);
    await form.locator('input[name="applicantBirthdate"]').fill(data.applicantBirthdate);
    await form.locator('select[name="relationshipToInsured"]').selectOption(data.relationshipToInsured);
    await form.locator('input[name="insuredIdNo"]').fill(data.insuredIdNo);
    await form.locator('input[name="insuredName"]').fill(data.insuredName);
    await form.locator('select[name="insuredGender"]').selectOption(data.insuredGender);
    await form.locator('input[name="insuredBirthdate"]').fill(data.insuredBirthdate);
    await form.locator('select[name="productCode"]').selectOption(data.productCode);
    await form.locator('input[name="sumInsured"]').fill(String(data.sumInsured));
    await form.locator('input[name="annualPremium"]').fill(String(data.annualPremium));
    await form.locator('input[name="contactPhone"]').fill(data.contactPhone);
}

async function login(page, username, password) {
    await page.locator('#loginForm input[name="username"]').fill(username);
    await page.locator('#loginForm input[name="password"]').fill(password);
    await page.locator('#loginForm').getByRole("button", { name: "登入" }).click();
}

async function logout(page) {
    await page.getByRole("button", { name: "登出" }).click();
}

test("JSP 工作台完整驗收", async ({ page }) => {
    const seed = Date.now();
    const applicantId = buildId("A", "1", seed);
    const updatedInsuredId = buildId("B", "2", seed + 1);

    await page.goto("/insurance/workbench");
    await expect(page.getByRole("heading", { name: "投保申請作業工作台" })).toBeVisible();
    await expect(page.locator("#createLockMessage")).toContainText("請先以 APPLICANT 身分登入");
    await expect(page.locator("#queryLockMessage")).toContainText("請先登入後再查詢案件");

    await login(page, "applicant01", "Applicant123!");
    await expect(page.locator("#globalMessage")).toContainText("登入成功");
    await expect(page.locator("#currentUserDisplay")).toContainText("applicant01");
    await expect(page.locator("#currentUserRoles")).toContainText("APPLICANT");
    await expect(page.locator('[data-tab-target="reviewPanel"]')).toBeHidden();

    const createForm = page.locator("#createForm");

    await fillApplicationForm(createForm, {
        applicantIdNo: applicantId,
        applicantName: "測試要保人",
        applicantBirthdate: "1990-01-15",
        relationshipToInsured: "SELF",
        insuredIdNo: applicantId,
        insuredName: "測試要保人",
        insuredGender: "MALE",
        insuredBirthdate: "1990-01-15",
        productCode: "LIFE001",
        sumInsured: 500000,
        annualPremium: 20000,
        contactPhone: "0911222333"
    });

    await expect(page.locator("#premiumRatioHint")).toContainText("4.00%");
    await expect(page.locator("#riskLevelHint")).toContainText("MEDIUM");

    await createForm.locator('input[name="contactPhone"]').fill("123");
    await createForm.getByRole("button", { name: "送出新增" }).click();
    await expect(createForm.locator('label:has(input[name="contactPhone"]) .field-error')).toContainText("聯絡電話需為 09 開頭的 10 碼手機號碼");

    await createForm.locator('input[name="contactPhone"]').fill("0911222333");
    await createForm.getByRole("button", { name: "送出新增" }).click();
    await expect(page.locator("#globalMessage")).toContainText("新增成功，申請編號");

    await page.getByRole("button", { name: "查詢案件" }).click();
    const queryForm = page.locator("#queryForm");
    await queryForm.locator('input[name="applicantIdNo"]').fill(applicantId);
    await queryForm.getByRole("button", { name: "執行查詢" }).click();

    const resultRow = page.locator("#queryResultBody tr").first();
    await expect(resultRow).toContainText(applicantId);
    await expect(resultRow).toContainText("PENDING");

    await resultRow.getByRole("button", { name: "帶入修改" }).click();

    const editForm = page.locator("#editForm");
    await editForm.locator('select[name="relationshipToInsured"]').selectOption("SPOUSE");
    await editForm.locator('input[name="insuredIdNo"]').fill(updatedInsuredId);
    await editForm.locator('input[name="insuredName"]').fill("李佩珊");
    await editForm.locator('select[name="insuredGender"]').selectOption("FEMALE");
    await editForm.locator('input[name="insuredBirthdate"]').fill("1988-04-08");
    await editForm.locator('select[name="productCode"]').selectOption("LIFE002");
    await editForm.locator('input[name="sumInsured"]').fill("1800000");
    await editForm.locator('input[name="annualPremium"]').fill("70000");
    await editForm.locator('input[name="contactPhone"]').fill("0933666777");
    await editForm.getByRole("button", { name: "送出修改" }).click();
    await expect(page.locator("#globalMessage")).toContainText("修改成功");

    await page.getByRole("button", { name: "查詢案件" }).click();
    await queryForm.getByRole("button", { name: "執行查詢" }).click();
    await expect(resultRow).toContainText("LIFE002");
    await expect(resultRow).toContainText("李佩珊");
    await expect(resultRow.getByRole("button", { name: "帶入審核" })).toHaveCount(0);

    await logout(page);
    await expect(page.locator("#createLockMessage")).toContainText("請先以 APPLICANT 身分登入");

    await login(page, "reviewer01", "Reviewer123!");
    await expect(page.locator("#currentUserDisplay")).toContainText("reviewer01");
    await expect(page.locator("#currentUserRoles")).toContainText("REVIEWER");
    await expect(page.locator('[data-tab-target="createPanel"]')).toBeHidden();

    await page.getByRole("button", { name: "查詢案件" }).click();
    await queryForm.locator('input[name="applicantIdNo"]').fill(applicantId);
    await queryForm.getByRole("button", { name: "執行查詢" }).click();

    const reviewerResultRow = page.locator("#queryResultBody tr").first();
    await expect(reviewerResultRow).toContainText("PENDING");
    await expect(reviewerResultRow.getByRole("button", { name: "帶入修改" })).toHaveCount(0);
    await reviewerResultRow.getByRole("button", { name: "帶入審核" }).click();
    const reviewForm = page.locator("#reviewForm");
    await expect(page.locator("#reviewActorDisplay")).toContainText("核保主管一號");
    await reviewForm.getByRole("button", { name: "送出審核" }).click();
    await expect(page.locator("#globalError")).toContainText("送出審核前，請先完成三項文件勾選");

    await reviewForm.locator('input[name="docIdentity"]').check();
    await reviewForm.locator('input[name="docProposal"]').check();
    await reviewForm.locator('input[name="docHealth"]').check();
    await reviewForm.getByRole("button", { name: "送出審核" }).click();
    await expect(page.locator("#globalMessage")).toContainText("審核完成，最新狀態 APPROVED");

    await page.getByRole("button", { name: "查詢案件" }).click();
    await queryForm.getByRole("button", { name: "執行查詢" }).click();
    await expect(reviewerResultRow).toContainText("APPROVED");
});