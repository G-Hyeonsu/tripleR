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
<title>리뷰어 회원가입</title>
<link rel="stylesheet" href="<%=ctx%>/css/SignUp.css">
</head>
<body>
	<main>
		<div class="form-container">
			<form class="signup-form" action="<%=ctx%>/reviewer/signup"
				method="post" onsubmit="return checkSignUp()">
				<h1>리뷰어 회원가입</h1>
				<div class="form-group">
					<label for="id">아이디 <span class="required">*</span></label> <div class="input-group">
						<input type="text" id="id" name="id" maxlength="20"
							pattern="[A-Za-z0-9]{4,20}" title="영문, 숫자 4~20자" required
							oninput="idChanged()">
						<button type="button" onclick="checkId()">중복 확인</button>
					</div>
					<!-- 중복 확인을 통과하면 Y (확인 창에서 바꿔줌) -->
					<input type="hidden" id="idChecked" value="N">
					<span class="hint">영문, 숫자 4~20자</span>
					<span class="id-ok" id="idMsg"></span>
				</div>

				<div class="form-group">
					<label for="password">비밀번호 <span class="required">*</span></label>
					<input type="password" id="password" name="password" minlength="4"
						maxlength="20" required>
				</div>

				<div class="form-group">
					<label for="confirm-password">비밀번호 확인 <span
						class="required">*</span></label> <input type="password"
						id="confirm-password" name="confirmPassword" maxlength="20"
						required> <span class="field-error" id="pwError">비밀번호가
						일치하지 않습니다.</span>
				</div>

				<div class="form-group">
					<label for="name">이름 <span class="required">*</span></label> <input
						type="text" id="name" name="name" maxlength="10" required>
				</div>

				<div class="form-group">
					<label for="phoneNumber">휴대폰 번호 <span class="required">*</span></label>
					<input type="tel" id="phoneNumber" name="phoneNumber"
						maxlength="11" pattern="01[0-9]{8,9}"
						title="'-' 없이 숫자만 입력 (예: 01012345678)" placeholder="01012345678"
						required> <span class="hint">'-' 없이 숫자만 입력</span>
				</div>

				<div class="form-group">
					<label for="email-prefix">이메일 <span class="required">*</span></label>
					<div class="input-group email-group">
						<input type="text" id="email-prefix" name="emailPrefix"
							placeholder="이메일" required> <span>@</span> <select
							id="email-domain" name="emailDomain" required>
							<option value="">도메인 선택</option>
							<option value="gmail.com">gmail.com</option>
							<option value="naver.com">naver.com</option>
							<option value="daum.net">daum.net</option>
						</select>
					</div>
				</div>

				<div class="form-group">
					<label for="birth">생년월일 <span class="required">*</span></label> <input
						type="date" id="birth" name="birth" required>
				</div>

				<div class="form-group">
					<label for="blogUrl">블로그 주소 <span class="required">*</span></label>
					<input type="url" id="blogUrl" name="blogUrl"
						placeholder="https://blog.naver.com/아이디" required> <span
						class="hint">체험 리뷰를 올릴 블로그 주소</span>
				</div>

				<div class="form-actions">
					<button type="submit">회원가입하기</button>
				</div>

				<div class="link-group">
					이미 회원이신가요?<a href="<%=ctx%>/reviewer/login">로그인</a>
				</div>
			</form>
		</div>
	</main>

	<script>
		// 아이디 중복 확인 창 열기
		function checkId() {
			var id = document.getElementById("id").value;
			if (id == "") {
				alert("아이디를 먼저 입력해주세요.");
				return;
			}
			window.open("<%=ctx%>/reviewer/checkId?type=reviewer&id=" + encodeURIComponent(id),
					"idCheck", "width=420,height=300");
		}

		// 아이디를 다시 고치면 중복 확인을 다시 해야 함
		function idChanged() {
			document.getElementById("idChecked").value = "N";
			document.getElementById("idMsg").innerHTML = "";
		}

		// 회원가입 버튼을 누르면 확인
		function checkSignUp() {
			if (document.getElementById("idChecked").value != "Y") {
				alert("아이디 중복 확인을 해주세요.");
				return false;
			}
			var pw = document.getElementById("password").value;
			var pw2 = document.getElementById("confirm-password").value;
			if (pw != pw2) {
				document.getElementById("pwError").className = "field-error show";
				return false;
			}
			return true;
		}
	</script>
</body>
</html>
