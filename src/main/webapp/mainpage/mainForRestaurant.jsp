<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="model.domain.Restaurant" %>
<%
	// 처음 들어오면 컨트롤러(/restaurant/main)에서 가게 정보를 가져온 다음 다시 이 페이지로 돌아옴
	if (request.getAttribute("mainLoaded") == null) {
		request.getRequestDispatcher("/restaurant/main").forward(request, response);
		return;
	}

	// 컨트롤러가 넘겨준 가게 정보
	Restaurant restaurant = (Restaurant) request.getAttribute("restaurant");

	// 가게 정보 수정 후 돌아왔을 때 보여줄 메시지
	String success = request.getParameter("success");
	String error = request.getParameter("error");

	// 처음에 보여줄 메뉴 (tab=info 이면 가게 정보 관리, 아니면 예약 관리)
	String tab = request.getParameter("tab");
	String page1Display = "block";
	String page2Display = "none";
	String menu1Class = "menu-btn selected";
	String menu2Class = "menu-btn";
	if (tab != null && tab.equals("info")) {
		page1Display = "none";
		page2Display = "block";
		menu1Class = "menu-btn";
		menu2Class = "menu-btn selected";
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>tripleR 사장님 페이지</title>
<link rel="stylesheet" href="<%= request.getContextPath() %>/css/RestaurantMain.css">
</head>
<body>

	<!-- 상단 -->
	<div class="header">
		<h1 class="logo">tripleR</h1>
		<div class="header-right">
			<b><%= restaurant.getRestaurantName() %></b> 사장님 안녕하세요!
			<a href="<%= request.getContextPath() %>/logout?type=restaurant" class="logout-btn">로그아웃</a>
		</div>
	</div>

	<!-- 메뉴 -->
	<div class="menu">
		<button type="button" id="menu1" class="<%= menu1Class %>" onclick="showMenu(1)">예약 관리</button>
		<button type="button" id="menu2" class="<%= menu2Class %>" onclick="showMenu(2)">가게 정보 관리</button>
	</div>

	<div class="content">

		<!-- ================= 1. 예약 관리 ================= -->
		<div id="page1" style="display: <%= page1Display %>;">
			<div class="reservation-box">

				<!-- 만들어진 예약 -->
				<div class="madeReservation">
					<h2>만들어진 예약</h2>
					<!-- 여기에 만들어진 예약 목록 구현 -->
					<p class="no-data">준비 중입니다.</p>
				</div>

				<!-- 예약 만들기 -->
				<div class="makeReservation">
					<h2>예약 만들기</h2>
					<!-- 여기에 예약 만들기 구현 -->
					<p class="no-data">준비 중입니다.</p>
				</div>

			</div>
		</div>

		<!-- ================= 2. 가게 정보 관리 ================= -->
		<div id="page2" style="display: <%= page2Display %>;">
			<div class="restaurantInfo">
				<h2>가게 정보</h2>

				<!-- 수정 결과 메시지 -->
<%
	if (success != null) {
%>
				<p class="success-msg"><%= success %></p>
<%
	}
	if (error != null) {
%>
				<p class="error-msg"><%= error %></p>
<%
	}
%>

				<!-- 가게 정보 보기 -->
				<div id="infoView">
					<table class="info-table">
						<tr>
							<th>아이디</th>
							<td><%= restaurant.getRestaurantId() %></td>
						</tr>
						<tr>
							<th>식당명</th>
							<td><%= restaurant.getRestaurantName() %></td>
						</tr>
						<tr>
							<th>대표자 이름</th>
							<td><%= restaurant.getOwnerName() %></td>
						</tr>
						<tr>
							<th>전화번호</th>
							<td><%= restaurant.getPhone() %></td>
						</tr>
						<tr>
							<th>이메일</th>
							<td><%= restaurant.getEmail() %></td>
						</tr>
						<tr>
							<th>주소</th>
							<td><%= restaurant.getAddress() %></td>
						</tr>
					</table>
					<button type="button" class="btn" onclick="showEditForm()">정보 수정하기</button>
				</div>

				<!-- 가게 정보 수정 (처음에는 숨겨져 있음) -->
				<div id="infoEdit" style="display: none;">
					<form action="<%= request.getContextPath() %>/restaurant/info/update" method="post" onsubmit="return checkForm()">
						<table class="info-table">
							<tr>
								<th>식당명</th>
								<td><input type="text" name="restaurantName" value="<%= restaurant.getRestaurantName() %>" required></td>
							</tr>
							<tr>
								<th>대표자 이름</th>
								<td><input type="text" name="ownerName" value="<%= restaurant.getOwnerName() %>" required></td>
							</tr>
							<tr>
								<th>전화번호</th>
								<td><input type="text" name="phone" value="<%= restaurant.getPhone() %>" maxlength="11" required></td>
							</tr>
							<tr>
								<th>이메일</th>
								<td><input type="text" name="email" value="<%= restaurant.getEmail() %>" required></td>
							</tr>
							<tr>
								<th>주소</th>
								<td><input type="text" name="address" value="<%= restaurant.getAddress() %>" required></td>
							</tr>
							<tr>
								<th>현재 비밀번호</th>
								<td><input type="password" name="currentPassword" id="currentPassword" required>
									<p class="help">* 정보를 수정하려면 현재 비밀번호를 입력해야 합니다.</p></td>
							</tr>
							<tr>
								<th>새 비밀번호</th>
								<td><input type="password" name="newPassword" id="newPassword">
									<p class="help">* 비밀번호를 바꾸지 않으려면 비워두세요.</p></td>
							</tr>
							<tr>
								<th>새 비밀번호 확인</th>
								<td><input type="password" name="newPasswordConfirm" id="newPasswordConfirm"></td>
							</tr>
						</table>
						<button type="button" class="btn gray" onclick="hideEditForm()">취소</button>
						<button type="submit" class="btn">저장하기</button>
					</form>
				</div>
			</div>
		</div>

	</div>

<script>
	// 메뉴 버튼을 누르면 해당 화면만 보이게 함
	function showMenu(num) {
		document.getElementById("page1").style.display = "none";
		document.getElementById("page2").style.display = "none";
		document.getElementById("menu1").className = "menu-btn";
		document.getElementById("menu2").className = "menu-btn";

		document.getElementById("page" + num).style.display = "block";
		document.getElementById("menu" + num).className = "menu-btn selected";
	}

	// 정보 수정하기 버튼
	function showEditForm() {
		document.getElementById("infoView").style.display = "none";
		document.getElementById("infoEdit").style.display = "block";
	}

	// 취소 버튼
	function hideEditForm() {
		document.getElementById("infoView").style.display = "block";
		document.getElementById("infoEdit").style.display = "none";
	}

	// 저장하기 전에 새 비밀번호 확인
	function checkForm() {
		var newPw = document.getElementById("newPassword").value;
		var newPw2 = document.getElementById("newPasswordConfirm").value;
		if (newPw != newPw2) {
			alert("새 비밀번호가 서로 다릅니다.");
			return false;
		}
		return true;
	}
</script>
<%
	// 수정하다가 오류가 나서 돌아온 경우에는 수정 화면을 바로 보여줌
	if (error != null) {
%>
<script>
	showEditForm();
</script>
<%
	}
%>
</body>
</html>
