<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%!
	// 화면에 출력하는 값의 특수문자 처리 (XSS 방지)
	private String h(String s) {
		if (s == null) return "";
		return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
				.replace("\"", "&quot;").replace("'", "&#39;");
	}
%>
<%
	String ctx = request.getContextPath();
	String errorMessage = (String) request.getAttribute("errorMessage");

	// 입력했던 아이디 → 없으면 "아이디 저장" 쿠키 값
	String inputId = (String) request.getAttribute("inputId");
	boolean remembered = false;
	if (inputId == null && request.getCookies() != null) {
		for (jakarta.servlet.http.Cookie c : request.getCookies()) {
			if ("savedRestaurantId".equals(c.getName())) {
				inputId = java.net.URLDecoder.decode(c.getValue(), "UTF-8");
				remembered = true;
			}
		}
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<meta name="viewport" content="width=device-width, initial-scale=1">
<title>사장님 로그인 | tripleR</title>
<link rel="stylesheet" href="<%= ctx %>/css/Login.css">
</head>
<body>
<main>
	<div class="formContainer">
		<h1>사장님 로그인</h1>
		<p class="subtitle">체험단을 모집하는 식당 계정으로 로그인하세요</p>

		<% if ("success".equals(request.getParameter("signup"))) { %>
			<p class="info-message">회원가입이 완료되었습니다. 로그인해 주세요.</p>
		<% } %>
		<% if (errorMessage != null) { %>
			<p class="error-message"><%= h(errorMessage) %></p>
		<% } %>

		<form class="loginForm" action="<%= ctx %>/restaurant/login" method="post">
			<input type="text" name="id" placeholder="아이디" value="<%= h(inputId) %>" required autofocus>
			<input type="password" name="password" placeholder="비밀번호" required>

			<label class="remember" for="rememberCheck">
				<input type="checkbox" id="rememberCheck" name="rememberId" value="Y" <%= remembered ? "checked" : "" %>>
				아이디 저장하기
			</label>

			<button type="submit">로그인</button>
		</form>

		<div class="link-group">
			아직 회원이 아니시라면<a href="<%= ctx %>/userlogin/SignUpForRestaurnt.jsp">사장님 회원가입</a>
			<a class="switch" href="<%= ctx %>/userlogin/LoginForReviewer.jsp">리뷰어 로그인으로 돌아가기</a>
		</div>
	</div>
</main>
</body>
</html>
