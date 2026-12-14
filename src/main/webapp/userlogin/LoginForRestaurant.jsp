<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>

<%
	String ctx = request.getContextPath();
	String errorMessage = (String) request.getAttribute("errorMessage");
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


		<form class="loginForm" action="<%= ctx %>/restaurant/login" method="post">
			<input type="text" name="id" placeholder="아이디" required autofocus>
			<input type="password" name="password" placeholder="비밀번호" required>

			<button type="submit">로그인</button>
		</form>

		<div class="link-group">
			아직 회원이 아니시라면<a href="<%= ctx %>/userlogin/SignUpForRestaurant.jsp">사장님 회원가입</a>
			<a class="switch" href="<%= ctx %>/userlogin/LoginForReviewer.jsp">리뷰어 로그인으로 돌아가기</a>
		</div>
	</div>
</main>
</body>
</html>
