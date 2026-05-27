<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%
    String formMode = request.getParameter("formMode");
%>
<div class="form-grid" data-form-mode="<%= formMode %>">
    <label>
        投保人身分證
        <input type="text" name="applicantIdNo" pattern="[A-Za-z][0-9]{9}" maxlength="10" autocomplete="off" required>
    </label>
    <label>
        投保人姓名
        <input type="text" name="applicantName" maxlength="50" required>
    </label>
    <label>
        投保人性別
        <select name="applicantGender" required>
            <option value="MALE">MALE</option>
            <option value="FEMALE">FEMALE</option>
        </select>
    </label>
    <label>
        投保人生日
        <input type="date" name="applicantBirthdate" max="2099-12-31" required>
    </label>
    <label>
        關係
        <select name="relationshipToInsured" required>
            <option value="SELF">SELF</option>
            <option value="SPOUSE">SPOUSE</option>
            <option value="CHILD">CHILD</option>
            <option value="PARENT">PARENT</option>
            <option value="OTHER">OTHER</option>
        </select>
    </label>
    <label>
        被保險人身分證
        <input type="text" name="insuredIdNo" pattern="[A-Za-z][0-9]{9}" maxlength="10" autocomplete="off" required>
    </label>
    <label>
        被保險人姓名
        <input type="text" name="insuredName" maxlength="50" required>
    </label>
    <label>
        被保險人性別
        <select name="insuredGender" required>
            <option value="MALE">MALE</option>
            <option value="FEMALE">FEMALE</option>
        </select>
    </label>
    <label>
        被保險人生日
        <input type="date" name="insuredBirthdate" max="2099-12-31" required>
    </label>
    <label>
        商品代碼
        <select name="productCode" required>
            <option value="">請選擇商品</option>
            <c:forEach items="${products}" var="product">
                <option value="${product.code}">${product.code} - ${product.name}</option>
            </c:forEach>
        </select>
    </label>
    <label>
        保額
        <input type="number" name="sumInsured" step="0.01" min="1" required>
    </label>
    <label>
        年繳保費
        <input type="number" name="annualPremium" step="0.01" min="1" required>
    </label>
    <label>
        聯絡電話
        <input type="text" name="contactPhone" pattern="09[0-9]{8}" maxlength="10" inputmode="numeric" required>
    </label>
</div>