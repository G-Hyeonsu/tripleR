<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="java.util.*" %>
<%@ page import="java.time.*" %>
<%@ page import="model.domain.*" %>
<!-- 가게 아이디 정보 넘어가도록 -->
<%
	// 처음 들어오면 컨트롤러(/restaurant/main)에서 정보를 가져온 다음 다시 이 페이지로 돌아옴
	if (request.getAttribute("mainLoaded") == null) {
		request.getRequestDispatcher("/restaurant/main").forward(request, response);
		return;
	}

	// 컨트롤러가 넘겨준 가게 정보와 예약 목록
	Restaurant restaurant = (Restaurant) request.getAttribute("restaurant");
	List<Reservation> reservationList = (List<Reservation>) request.getAttribute("reservationList");

	// 예약 만들기/삭제, 가게 정보 수정 후 돌아왔을 때 보여줄 메시지
	String success = request.getParameter("success");
	String error = request.getParameter("error");

	// 처음에 보여줄 메뉴 (tab=info 이면 가게 정보 관리, 아니면 예약 관리)
	String tab = request.getParameter("tab");
	boolean showInfo = false;
	if (tab != null && tab.equals("info")) {
		showInfo = true;
	}

	String page1Display = "block";
	String page2Display = "none";
	String menu1Class = "menu-btn selected";
	String menu2Class = "menu-btn";
	if (showInfo) {
		page1Display = "none";
		page2Display = "block";
		menu1Class = "menu-btn";
		menu2Class = "menu-btn selected";
	}

	// 예약 만들기에서 오늘 이전 날짜는 고를 수 없게
	String today = LocalDate.now().toString();
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>사장님 페이지</title>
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

		<!-- 예약 관리 -->
		<div id="page1" style="display: <%= page1Display %>;">

			<!-- 예약 만들기 / 삭제 결과 메시지 -->
<%
	if (!showInfo && success != null) {
%>
			<p class="success-msg"><%= success %></p>
<%
	}
	if (!showInfo && error != null) {
%>
			<p class="error-msg"><%= error %></p>
<%
	}
%>

			<div class="reservation-box">

				<!-- 만들어진 예약 -->
				<div class="madeReservation">
					<h2>만들어진 예약</h2>
<%
	if (reservationList == null || reservationList.size() == 0) {
%>
					<p class="no-data">아직 만든 예약이 없습니다.<br>오른쪽에서 예약을 만들어보세요.</p>
<%
	} else {
%>
					<table class="reservation-table">
						<tr>
							<th>번호</th>
							<th>날짜</th>
							<th>시간</th>
							<th>상태</th>
							<th>삭제</th>
						</tr>
<%
		for (int i = 0; i < reservationList.size(); i++) {
			Reservation r = reservationList.get(i);

			// 날짜와 시간 나누기
			String date = r.getReservationDate().toLocalDate().toString();
			String time = r.getReservationDate().toLocalTime().toString();

			// 상태 글자 정하기
			String statusText = "";
			String statusClass = "";
			if (r.getReviewerId() == null) {
				statusText = "모집 중";
				statusClass = "status-open";
			} else if ("R".equals(r.getReservationStatus())) {
				statusText = "신청 들어옴 (" + r.getReviewerId() + ")";
				statusClass = "status-request";
			} else if ("A".equals(r.getReservationStatus())) {
				statusText = "승인 (" + r.getReviewerId() + ")";
				statusClass = "status-done";
			} else if ("D".equals(r.getReservationStatus())) {
				statusText = "거절";
				statusClass = "status-end";
			} else if ("V".equals(r.getReservationStatus())) {
				statusText = "방문 완료";
				statusClass = "status-done";
			} else if ("C".equals(r.getReservationStatus())) {
				statusText = "취소";
				statusClass = "status-end";
			}

			// 이미 지나간 예약인지
			boolean isPast = r.getReservationDate().isBefore(LocalDateTime.now());
			if (isPast && r.getReviewerId() == null) {
				statusText = "기간 지남";
				statusClass = "status-end";
			}
%>
						<tr>
							<td><%= i + 1 %></td>
							<td><%= date %></td>
							<td><%= time %></td>
							<td class="<%= statusClass %>"><%= statusText %></td>
							<td>
								<form action="<%= request.getContextPath() %>/restaurant/reservation/delete" method="post"
									onsubmit="return confirm('<%= date %> <%= time %> 예약을 삭제할까요?')">
									<input type="hidden" name="reservationId" value="<%= r.getReservationId() %>">
									<button type="submit" class="delete-btn">삭제</button>
								</form>
							</td>
						</tr>
<%
		}
%>
					</table>
					<p class="help">* 모집 중인 예약은 리뷰어 메인 페이지에 바로 보입니다.</p>
<%
	}
%>
				</div>

				<!-- 예약 만들기 -->
				<div class="makeReservation">
					<h2>예약 만들기</h2>
					<p class="help">리뷰어가 체험하러 올 수 있는 날짜와 시간을 정해주세요.<br>
						같은 날에 여러 시간을 열고 싶으면 시간을 바꿔서 여러 번 만들면 됩니다.</p>

					<form action="<%= request.getContextPath() %>/restaurant/reservation/create" method="post" onsubmit="return checkReservation()">
						<table class="info-table">
							<tr>
								<th>날짜</th>
								<td><input type="date" name="date" id="resDate" min="<%= today %>" required></td>
							</tr>
							<tr>
								<th>시간</th>
								<td><input type="time" name="time" id="resTime" required></td>
							</tr>
						</table>
						<button type="submit" class="btn">예약 만들기</button>
					</form>
				</div>

			</div>
		</div>

		<!-- ================= 2. 가게 정보 관리 ================= -->
		<div id="page2" style="display: <%= page2Display %>;">
			<div class="restaurantInfo">
				<h2>가게 정보</h2>

				<!-- 수정 결과 메시지 -->
<%
	if (showInfo && success != null) {
%>
				<p class="success-msg"><%= success %></p>
<%
	}
	if (showInfo && error != null) {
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

				<!-- 가게 정보 수정 -->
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
	// 메뉴 버튼을 누르면 해당 화면만 보이게
	function showMenu(num) {
		document.getElementById("page1").style.display = "none";
		document.getElementById("page2").style.display = "none";
		document.getElementById("menu1").className = "menu-btn";
		document.getElementById("menu2").className = "menu-btn";

		document.getElementById("page" + num).style.display = "block";
		document.getElementById("menu" + num).className = "menu-btn selected";
	}


	// 정보 수정
	function showEditForm() {
		document.getElementById("infoView").style.display = "none";
		document.getElementById("infoEdit").style.display = "block";
	}

	// 취소
	function hideEditForm() {
		document.getElementById("infoView").style.display = "block";
		document.getElementById("infoEdit").style.display = "none";
	}

</script>
<%
	// 가게 정보를 수정하다가 오류가 나서 돌아온 경우에는 수정 화면을 바로 보여줌
	if (showInfo && error != null) {
%>
<script>
	showEditForm();
</script>
<%
	}
%>
</body>
</html>
