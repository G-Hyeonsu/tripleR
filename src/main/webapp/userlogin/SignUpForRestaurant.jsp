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
<link rel="stylesheet" href="<%=ctx%>/css/SignUp.css">
<title>사장님 회원가입</title>
</head>
<body>
	<main>
		<div class="form-container">
			<form class="signup-form" action="<%=ctx%>/user/register"
				method="post" enctype="multipart/form-data">
				<h1>회원가입</h1>
				<div class="form-group">
					<label for="id">아이디</label> <input type="text" id="id" name="id"
						required>
				</div>

				<div class="form-group">
					<label for="password">비밀번호</label> <input type="password"
						id="password" name="password" required>
				</div>

				<div class="form-group">
					<label for="confirm-password">비밀번호 확인</label> <input
						type="password" id="confirm-password" name="confirmPassword"
						required>
				</div>

				<div class="form-group">
					<label for="restaurantName">식당명</label> <input type="text"
						id="restaurantName" name="restaurantName" maxlength="26" required>
				</div>

				<div class="form-group">
					<label for="name">이름</label> <input type="text" id="name"
						name="name" maxlength="26" required>
				</div>

				<div class="form-group">
					<label for="phoneNumber">휴대폰 번호</label> <input type="text"
						id="phoneNumber" name="phoneNumber" maxlength="11" required>
				</div>

				<div class="form-group">
					<label for="email">이메일</label>
					<div class="input-group email-group">
						<input type="text" id="email-prefix" name="emailPrefix"
							placeholder="이메일"> <span>@</span> <select
							id="email-domain" name="emailDomain" required>
							<option value="">도메인 선택</option>
							<option value="gmail.com">gmail.com</option>
							<option value="naver.com">naver.com</option>
							<option value="daum.net">daum.net</option>
						</select>
					</div>
				</div>


				<div class="form-group">
					<label for="address">주소</label> <input type="text" id="address"
						name="address" required>
				</div>

				<button type="submit">회원가입하기</button>
			</form>
		</div>
	</main>
</body>
</html>