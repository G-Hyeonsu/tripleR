<%@ page language="java" contentType="text/html; charset=UTF-8"
	pageEncoding="UTF-8"%>
<%
	// 아이디 중복 확인 결과를 보여주는 작은 창 (회원가입 페이지에서 window.open으로 열림)
	// 컨트롤러가 넘겨줘야 하는 값 : request.setAttribute("idExists", true 또는 false)
	String ctx = request.getContextPath();
	String id = request.getParameter("id");
	String type = request.getParameter("type");   // reviewer 또는 restaurant
	if (id == null) {
		id = "";
	}
	if (type == null || !type.equals("restaurant")) {
		type = "reviewer";
	}
	Boolean idExists = (Boolean) request.getAttribute("idExists");
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>아이디 중복 확인</title>
<link rel="stylesheet" href="<%=ctx%>/css/SignUp.css">
</head>
<body>
	<div class="id-check-box">
		<h3>아이디 중복 확인</h3>
<%
	if (idExists == null) {
%>
		<p class="id-no">확인하지 못했습니다. 다시 시도해주세요.</p>
<%
	} else if (idExists) {
%>
		<p class="id-no"><b><%= id %></b> 는(은) 이미 사용 중인 아이디입니다.</p>
<%
	} else {
%>
		<p class="id-ok"><b><%= id %></b> 는(은) 사용할 수 있는 아이디입니다.</p>
		<button type="button" onclick="useId()">이 아이디 사용하기</button>
<%
	}
%>

		<!-- 다른 아이디로 다시 확인 -->
		<form action="<%=ctx%>/<%= type %>/checkId" method="get" class="id-check-form">
			<input type="hidden" name="type" value="<%= type %>">
			<input type="text" name="id" id="newId" value="<%= id %>" required>
			<button type="submit">다시 확인</button>
		</form>
	</div>

	<script>
		// 회원가입 창의 아이디 칸에 넣고, 중복 확인 완료 표시
		function useId() {
			opener.document.getElementById("id").value = "<%= id %>";
			opener.document.getElementById("idChecked").value = "Y";
			opener.document.getElementById("idMsg").innerHTML = "사용할 수 있는 아이디입니다.";
			window.close();
		}
	</script>
</body>
</html>
