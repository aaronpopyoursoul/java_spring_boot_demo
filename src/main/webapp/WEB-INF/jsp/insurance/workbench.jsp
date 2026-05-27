<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="zh-Hant">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>壽險投保作業工作台</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Noto+Serif+TC:wght@500;700&family=Noto+Sans+TC:wght@400;500;700&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="/css/policy-workbench.css">
</head>
<body>
<div class="page-shell">
    <header class="hero-panel">
        <div>
            <p class="eyebrow">Financial Life Insurance</p>
            <h1>投保申請作業工作台</h1>
            <p class="hero-copy">同一頁完成新增、查詢、修改、審核，並即時呈現保費比例、風險等級、缺件提醒與重複投保預警。</p>
        </div>
        <div class="hero-side-card">
            <h2>Quasar 評估</h2>
            <p>${quasarAssessment}</p>
            <a href="/swagger-ui.html" target="_blank" rel="noreferrer">查看 Swagger API</a>
        </div>
    </header>

    <section class="status-strip">
        <div id="globalMessage" class="message-box hidden" aria-live="polite"></div>
        <div id="globalError" class="message-box error hidden" aria-live="assertive"></div>
    </section>

    <section class="auth-strip">
        <div id="authAnonymousState" class="auth-card">
            <div>
                <p class="panel-kicker">JWT Login</p>
                <h2>登入工作台</h2>
                <p class="auth-copy">登入後才可呼叫新增、查詢、修改與審核 API。展示帳號已預載於資料庫。</p>
                <p class="auth-seed">APPLICANT: applicant01 / Applicant123!</p>
                <p class="auth-seed">REVIEWER: reviewer01 / Reviewer123!</p>
            </div>
            <form id="loginForm" class="login-form" novalidate>
                <label>
                    帳號
                    <input type="text" name="username" autocomplete="username" required>
                </label>
                <label>
                    密碼
                    <input type="password" name="password" autocomplete="current-password" required>
                </label>
                <button type="submit" class="primary-button">登入</button>
            </form>
        </div>
        <div id="authLoggedInState" class="auth-card hidden">
            <div>
                <p class="panel-kicker">Current Session</p>
                <h2 id="currentUserDisplay">未登入</h2>
                <p id="currentUserRoles" class="role-pill-row"></p>
            </div>
            <div class="auth-actions">
                <p id="accessHint" class="auth-copy"></p>
                <button type="button" id="logoutButton" class="ghost-button">登出</button>
            </div>
        </div>
    </section>

    <nav class="tab-row" aria-label="功能區切換">
        <button type="button" class="tab-button active" data-tab-target="createPanel">新增申請</button>
        <button type="button" class="tab-button" data-tab-target="queryPanel">查詢案件</button>
        <button type="button" class="tab-button" data-tab-target="editPanel">修改案件</button>
        <button type="button" class="tab-button" data-tab-target="reviewPanel">審核案件</button>
    </nav>

    <main class="workspace-grid">
        <section id="createPanel" class="workspace-panel active" data-tab-panel>
            <div class="panel-header">
                <div>
                    <p class="panel-kicker">POL_APP_CMD</p>
                    <h2>新增投保申請</h2>
                </div>
                <button type="button" class="ghost-button" data-duplicate-check-target="create">檢查重複投保</button>
            </div>
            <div id="createLockMessage" class="panel-note hidden">請先以 APPLICANT 身分登入後，再建立投保申請。</div>
            <form id="createForm" class="work-form" novalidate>
                <div class="form-feedback hidden" data-form-feedback aria-live="polite"></div>
                <jsp:include page="/WEB-INF/jsp/insurance/workbench-form-fields.jsp">
                    <jsp:param name="formMode" value="create" />
                </jsp:include>
                <div class="action-row">
                    <button type="submit" class="primary-button">送出新增</button>
                </div>
            </form>
        </section>

        <section id="queryPanel" class="workspace-panel" data-tab-panel>
            <div class="panel-header">
                <div>
                    <p class="panel-kicker">POL_APP_QRY</p>
                    <h2>查詢投保申請</h2>
                </div>
            </div>
            <div id="queryLockMessage" class="panel-note hidden">請先登入後再查詢案件。</div>
            <form id="queryForm" class="query-form" novalidate>
                <div class="form-feedback hidden full-span" data-form-feedback aria-live="polite"></div>
                <label>
                    申請編號
                    <input type="text" name="applicationId">
                </label>
                <label>
                    投保人身分證
                    <input type="text" name="applicantIdNo">
                </label>
                <label>
                    被保險人身分證
                    <input type="text" name="insuredIdNo">
                </label>
                <label>
                    申請狀態
                    <select name="applicationStatus">
                        <option value="">全部</option>
                        <option value="PENDING">PENDING</option>
                        <option value="APPROVED">APPROVED</option>
                        <option value="REJECTED">REJECTED</option>
                    </select>
                </label>
                <label>
                    商品代碼
                    <select name="productCode">
                        <option value="">全部</option>
                        <c:forEach items="${products}" var="product">
                            <option value="${product.code}">${product.code} - ${product.name}</option>
                        </c:forEach>
                    </select>
                </label>
                <label>
                    起始時間
                    <input type="datetime-local" name="submissionStartTime">
                </label>
                <label>
                    結束時間
                    <input type="datetime-local" name="submissionEndTime">
                </label>
                <label>
                    排序方向
                    <select name="sortDirection">
                        <option value="DESC">DESC</option>
                        <option value="ASC">ASC</option>
                    </select>
                </label>
                <label>
                    頁碼
                    <input type="number" name="pageNo" min="1" value="1">
                </label>
                <label>
                    筆數
                    <input type="number" name="pageSize" min="1" max="100" value="10">
                </label>
                <div class="action-row query-actions">
                    <button type="submit" class="primary-button">執行查詢</button>
                    <button type="button" class="ghost-button" id="queryResetButton">清空條件</button>
                </div>
            </form>
            <div class="table-shell">
                <table class="result-table">
                    <thead>
                    <tr>
                        <th>申請編號</th>
                        <th>投保人</th>
                        <th>被保險人</th>
                        <th>商品</th>
                        <th>狀態</th>
                        <th>風險</th>
                        <th>保費比例</th>
                        <th>操作</th>
                    </tr>
                    </thead>
                    <tbody id="queryResultBody">
                    <tr>
                        <td colspan="8" class="empty-row">尚未查詢資料</td>
                    </tr>
                    </tbody>
                </table>
                <div id="queryMeta" class="query-meta"></div>
            </div>
        </section>

        <section id="editPanel" class="workspace-panel" data-tab-panel>
            <div class="panel-header">
                <div>
                    <p class="panel-kicker">POL_APP_UPD</p>
                    <h2>修改 PENDING 案件</h2>
                </div>
                <button type="button" class="ghost-button" data-duplicate-check-target="edit">檢查重複投保</button>
            </div>
            <div id="editLockMessage" class="panel-note">請先到查詢案件頁籤查出目標案件，再從結果點選「帶入修改」。</div>
            <form id="editForm" class="work-form" novalidate>
                <input type="hidden" name="applicationId">
                <div class="form-feedback hidden" data-form-feedback aria-live="polite"></div>
                <jsp:include page="/WEB-INF/jsp/insurance/workbench-form-fields.jsp">
                    <jsp:param name="formMode" value="edit" />
                </jsp:include>
                <div class="action-row">
                    <button type="submit" class="primary-button">送出修改</button>
                </div>
            </form>
        </section>

        <section id="reviewPanel" class="workspace-panel" data-tab-panel>
            <div class="panel-header">
                <div>
                    <p class="panel-kicker">POL_APP_APRV</p>
                    <h2>審核作業</h2>
                </div>
            </div>
            <div id="reviewLockMessage" class="panel-note">請先以 REVIEWER 身分登入，並從查詢結果帶入待審案件。</div>
            <form id="reviewForm" class="review-form" novalidate>
                <div class="form-feedback hidden full-span" data-form-feedback aria-live="polite"></div>
                <label>
                    申請編號
                    <input type="text" name="applicationId" readonly>
                </label>
                <div class="identity-tile">
                    <span>審核人員</span>
                    <strong id="reviewActorDisplay">未登入</strong>
                </div>
                <label>
                    目標狀態
                    <select name="targetStatus">
                        <option value="APPROVED">APPROVED</option>
                        <option value="REJECTED">REJECTED</option>
                    </select>
                </label>
                <label class="full-span">
                    拒絕原因
                    <textarea name="rejectionReason" rows="3" placeholder="若選擇 REJECTED，請填寫原因"></textarea>
                </label>
                <fieldset class="document-checklist full-span">
                    <legend>文件完整性檢核</legend>
                    <label><input type="checkbox" name="docIdentity"> 身分證明</label>
                    <label><input type="checkbox" name="docProposal"> 要保書</label>
                    <label><input type="checkbox" name="docHealth"> 健康告知</label>
                </fieldset>
                <div class="action-row full-span">
                    <button type="submit" class="primary-button">送出審核</button>
                </div>
            </form>
        </section>

        <aside class="insight-column">
            <section class="insight-card">
                <h2>即時規則提示</h2>
                <dl>
                    <div>
                        <dt>保費比例</dt>
                        <dd id="premiumRatioHint">尚未計算</dd>
                    </div>
                    <div>
                        <dt>核保風險等級</dt>
                        <dd id="riskLevelHint">尚未判定</dd>
                    </div>
                    <div>
                        <dt>重複投保預警</dt>
                        <dd id="duplicateWarningHint">尚未檢查</dd>
                    </div>
                    <div>
                        <dt>文件檢核</dt>
                        <dd id="documentHint">請在審核前勾選全部文件</dd>
                    </div>
                </dl>
            </section>
            <section class="insight-card">
                <h2>商品參考</h2>
                <ul class="product-list">
                    <c:forEach items="${products}" var="product">
                        <li>
                            <strong>${product.code}</strong>
                            <span>${product.name}</span>
                            <small>年齡 ${product.minInsuredAge} - ${product.maxInsuredAge}，保額 ${product.minSumInsured} - ${product.maxSumInsured}</small>
                        </li>
                    </c:forEach>
                </ul>
            </section>
        </aside>
    </main>
</div>

<template id="productOptionsTemplate">
    <option value="">請選擇商品</option>
    <c:forEach items="${products}" var="product">
        <option value="${product.code}">${product.code} - ${product.name}</option>
    </c:forEach>
</template>

<script>
    window.policyWorkbenchConfig = {
        products: [
            <c:forEach items="${products}" var="product" varStatus="status">
            {
                code: "${product.code}",
                name: "${product.name}",
                minInsuredAge: ${product.minInsuredAge},
                maxInsuredAge: ${product.maxInsuredAge},
                minSumInsured: ${product.minSumInsured},
                maxSumInsured: ${product.maxSumInsured}
            }<c:if test="${!status.last}">,</c:if>
            </c:forEach>
        ]
    };
</script>
<script src="/js/policy-workbench.js"></script>
</body>
</html>