<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="java.util.*" %>
<%@ page import="java.time.*" %>
<%@ page import="model.domain.*" %>
<%@ page import="model.dao.ReviewDAO" %>
<%@ page import="model.dao.ReviewerDAO" %>
<%@ page import="model.service.ReviewManager" %>
<%
	if (request.getAttribute("mainLoaded") == null) {
		request.getRequestDispatcher("/restaurant/main").forward(request, response);
		return;
	}

	Restaurant restaurant = (Restaurant) request.getAttribute("restaurant");
	List<Reservation> reservationList = (List<Reservation>) request.getAttribute("reservationList");
	if (reservationList == null) {
		reservationList = new ArrayList<Reservation>();
	}

	for (int i = 0; i < reservationList.size() - 1; i++) {
		for (int j = 0; j < reservationList.size() - 1 - i; j++) {
			Reservation a = reservationList.get(j);
			Reservation b = reservationList.get(j + 1);
			if (a.getReservationDate().isAfter(b.getReservationDate())) {
				reservationList.set(j, b);
				reservationList.set(j + 1, a);
			}
		}
	}

	// 마감일이 지났는데 리뷰를 안 올린 리뷰는 기한 만료(E)로 바꾸기 (그래야 -1 점수를 줄 수 있음)
	ReviewManager.getInstance().expireOverdueReviews();

	// 이 가게의 리뷰 목록 (방문 완료된 예약의 리뷰 마감일, 리뷰 상태를 보여주기 위해)
	List<Review> reviewList = new ReviewDAO().getReviewListByRestaurantId(restaurant.getRestaurantId());
	if (reviewList == null) {
		reviewList = new ArrayList<Review>();
	}
	
	// 이미 점수를 준 예약 (점수 버튼을 숨기기 위해)
	Map<Integer, Integer> givenScores = ReviewManager.getInstance().findGivenScores(restaurant.getRestaurantId());

	String success = request.getParameter("success");
	String error = request.getParameter("error");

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

	String today = LocalDate.now().toString();

	String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>사장님 페이지</title>
<link rel="stylesheet" href="<%= ctx %>/css/RestaurantMain.css">
</head>
<body>

	<!-- 상단 -->
	<div class="header">
		<h1 class="logo">tripleR</h1>
		<div class="header-right">
			<b><%= restaurant.getRestaurantName() %></b> 사장님 안녕하세요!
			<a href="<%= ctx %>/logout?type=restaurant" class="logout-btn">로그아웃</a>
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

			<!-- 예약 만들기 -->
			<div class="makeReservation">
				<h2>예약 만들기</h2>
				<p class="help">리뷰어가 체험하러 올 수 있는 날짜와 시간을 정해주세요.
					같은 날에 여러 시간을 열고 싶으면 시간을 바꿔서 여러 번 만들면 됩니다.</p>

				<form action="<%= ctx %>/restaurant/reservation/create" method="post" onsubmit="return checkReservation()">
					날짜 <input type="date" name="date" id="resDate" min="<%= today %>" required>
					시간 <input type="time" name="time" id="resTime" required>
					<button type="submit" class="btn">예약 만들기</button>
				</form>
			</div>

			<!-- 만들어진 예약 -->
			<div class="madeReservation">
				<h2>만들어진 예약</h2>
<%
	if (reservationList.size() == 0) {
%>
				<p class="no-data">아직 만든 예약이 없습니다.<br>위에서 예약을 만들어보세요.</p>
<%
	} else {
%>
				<table class="reservation-table">
					<tr>
						<th>번호</th>
						<th>날짜</th>
						<th>시간</th>
						<th>리뷰어</th>
						<th>상태</th>
						<th>처리</th>
						<th>삭제</th>
					</tr>
<%
		ReviewerDAO reviewerDAO = new ReviewerDAO();
		for (int i = 0; i < reservationList.size(); i++) {
			Reservation r = reservationList.get(i);

			String date = r.getReservationDate().toLocalDate().toString();
			String time = r.getReservationDate().toLocalTime().toString();

			String reviewerText = "-";
			// 신청한 리뷰어의 블로그 주소와 점수
			String reviewerBlog = null;
			Integer reviewerScore = null;
			if (r.getReviewerId() != null) {
				reviewerText = r.getReviewerId();
				Reviewer applyReviewer = reviewerDAO.findReviewerById(r.getReviewerId());
				if (applyReviewer != null) {
					reviewerBlog = applyReviewer.getBlogUrl();
					reviewerScore = applyReviewer.getReviewerScore();
					if (reviewerScore == null) {
						reviewerScore = 0;
					}
				}
			}

			String status = r.getReservationStatus();
			String statusText = "";
			String statusClass = "";
			if ("R".equals(status) && r.getReviewerId() == null) {
				statusText = "모집 중";
				statusClass = "status-open";
				if (r.getReservationDate().isBefore(LocalDateTime.now())) {
					statusText = "기간 지남";
					statusClass = "status-end";
				}
			} else if ("R".equals(status)) {
				statusText = "신청 들어옴";
				statusClass = "status-request";
			} else if ("A".equals(status)) {
				statusText = "승인 (방문 예정)";
				statusClass = "status-done";
			} else if ("D".equals(status)) {
				statusText = "거절";
				statusClass = "status-end";
			} else if ("V".equals(status)) {
				statusText = "방문 완료";
				statusClass = "status-done";
			} else if ("C".equals(status)) {
				statusText = "취소";
				statusClass = "status-end";
			}

			// 방문 완료된 예약이면 리뷰 정보 찾기
			Review review = null;
			for (int k = 0; k < reviewList.size(); k++) {
				if (reviewList.get(k).getReservationId() == r.getReservationId()) {
					review = reviewList.get(k);
				}
			}
%>
					<tr>
						<td><%= i + 1 %></td>
						<td><%= date %></td>
						<td><%= time %></td>
						<td>
							<%= reviewerText %>
<%
			if (reviewerScore != null) {
%>
							<p class="reviewer-info">점수 : <b><%= reviewerScore %></b></p>
<%
				if (reviewerBlog != null && !reviewerBlog.trim().equals("")) {
%>
							<p class="reviewer-info"><a href="<%= reviewerBlog %>" target="_blank" class="blog-link">블로그 보기</a></p>
<%
				} else {
%>
							<p class="reviewer-info">블로그 없음</p>
<%
				}
			}
%>
						</td>
						<td class="<%= statusClass %>"><%= statusText %></td>
						<td class="action-cell">
<%
			if ("R".equals(status) && r.getReviewerId() != null) {
				// 신청이 들어온 예약 → 승인 / 거절
%>
							<form action="<%= ctx %>/restaurant/reservation/approve" method="post" class="inline-form">
								<input type="hidden" name="reservationId" value="<%= r.getReservationId() %>">
								<button type="submit" class="small-btn green">승인</button>
							</form>
							<form action="<%= ctx %>/restaurant/reservation/decline" method="post" class="inline-form"
								onsubmit="return confirm('<%= reviewerText %>님의 신청을 거절할까요?')">
								<input type="hidden" name="reservationId" value="<%= r.getReservationId() %>">
								<button type="submit" class="small-btn gray">거절</button>
							</form>
<%
			} else if ("A".equals(status)) {
				// 승인된 예약 → 리뷰어가 방문하면 방문 완료 처리 (리뷰 작성 기간이 시작됨)
%>
							<form action="<%= ctx %>/restaurant/reservation/visit" method="post" class="inline-form"
								onsubmit="return confirm('방문 완료로 처리할까요?\n처리하면 리뷰 작성 기간(7일)이 시작됩니다.')">
								<input type="hidden" name="reservationId" value="<%= r.getReservationId() %>">
								<button type="submit" class="small-btn">방문 완료</button>
							</form>
<%
			} else if ("V".equals(status) && review != null) {
				// 방문 완료된 예약 → 리뷰 마감일 확인 / 변경
				String deadlineText = "-";
				String deadlineDate = "";
				String deadlineTime = "";
				if (review.getDeadline() != null) {
					deadlineDate = review.getDeadline().toLocalDate().toString();
					deadlineTime = review.getDeadline().toLocalTime().toString();
					deadlineText = deadlineDate + " " + deadlineTime;
				}

				String reviewStatusText = "작성 대기";
				if ("S".equals(review.getReviewStatus())) {
					reviewStatusText = "작성 완료";
				} else if ("E".equals(review.getReviewStatus())) {
					reviewStatusText = "기한 만료";
				}
%>
							<p class="review-info">리뷰 : <b><%= reviewStatusText %></b><br>마감 : <%= deadlineText %></p>
<%
				if (review.getReviewUrl() != null) {
%>
							<p class="review-info"><a href="<%= review.getReviewUrl() %>" target="_blank">리뷰 글 보기</a></p>
<%
				}
				if ("P".equals(review.getReviewStatus())) {
					// 아직 리뷰를 안 썼을 때만 마감일을 바꿀 수 있음
%>
							<form action="<%= ctx %>/restaurant/review/deadline" method="post" class="deadline-form">
								<input type="hidden" name="reservationId" value="<%= r.getReservationId() %>">
								<input type="date" name="date" value="<%= deadlineDate %>" min="<%= today %>" required>
								<input type="time" name="time" value="<%= deadlineTime %>" required>
								<button type="submit" class="small-btn">마감일 변경</button>
							</form>
<%
				}

				// ----- 리뷰어 점수 주기 -----
				// S(마감 안에 제출) → +1,  E(마감 후 제출 또는 미제출) → -1
				// 점수는 예약 하나당 한 번만 줄 수 있음 (이미 줬으면 버튼 대신 부여한 점수를 보여줌)
				Integer givenScore = givenScores.get(r.getReservationId());
				if (givenScore != null) {
%>
							<p class="review-info">리뷰어 점수 <b><%= givenScore > 0 ? "+" + givenScore : String.valueOf(givenScore) %></b> 반영 완료</p>
<%
				} else if ("S".equals(review.getReviewStatus())) {
%>
							<form action="<%= ctx %>/restaurant/review/score" method="post" class="inline-form"
								onsubmit="return confirm('마감 안에 리뷰를 올려준 리뷰어에게 +1 점을 줄까요?')">
								<input type="hidden" name="reservationId" value="<%= r.getReservationId() %>">
								<input type="hidden" name="action" value="up">
								<button type="submit" class="small-btn green">점수 +1</button>
							</form>
<%
				} else if ("E".equals(review.getReviewStatus())) {
%>
							<form action="<%= ctx %>/restaurant/review/score" method="post" class="inline-form"
								onsubmit="return confirm('마감 안에 리뷰를 올리지 않은 리뷰어에게 -1 점을 줄까요?')">
								<input type="hidden" name="reservationId" value="<%= r.getReservationId() %>">
								<input type="hidden" name="action" value="down">
								<button type="submit" class="small-btn red">점수 -1</button>
							</form>
<%
				}
			} else if ("R".equals(status) && r.getReviewerId() == null
					&& r.getReservationDate().isAfter(LocalDateTime.now())) {
				// 아직 아무도 신청하지 않은 예약 → 날짜와 시간 수정 가능
				int resId = r.getReservationId();
%>
							<button type="button" class="small-btn" id="editBtn<%= resId %>" onclick="showUpdateForm(<%= resId %>)">수정</button>
							<form action="<%= ctx %>/restaurant/reservation/update" method="post" class="update-form"
								id="updateForm<%= resId %>" style="display: none;" onsubmit="return checkUpdate(<%= resId %>)">
								<input type="hidden" name="reservationId" value="<%= resId %>">
								<input type="date" name="date" id="updateDate<%= resId %>" value="<%= date %>" min="<%= today %>" required>
								<input type="time" name="time" id="updateTime<%= resId %>" value="<%= time %>" required>
								<br>
								<button type="submit" class="small-btn green">저장</button>
								<button type="button" class="small-btn gray" onclick="hideUpdateForm(<%= resId %>)">취소</button>
							</form>
<%
			} else {
%>
							-
<%
			}
%>
						</td>
						<td>
							<form action="<%= ctx %>/restaurant/reservation/delete" method="post"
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
				<p class="help">* 모집 중인 예약은 리뷰어 메인 페이지에 바로 보입니다.<br>
					* 진행 순서 : 모집 중 → 신청 들어옴(승인/거절) → 승인 → 방문 완료(리뷰 마감일 설정) → 리뷰 확인 후 점수 +1 / -1<br>
					* 점수는 예약 하나당 한 번만 줄 수 있어요.</p>
<%
	}
%>
			</div>

		</div>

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
					<form action="<%= ctx %>/restaurant/info/update" method="post" onsubmit="return checkForm()">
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

					<!-- 회원 탈퇴 -->
					<div class="withdraw-box">
						<h3>회원 탈퇴</h3>
						<p class="help">* 탈퇴하면 가게 정보와 만든 예약, 리뷰 기록이 모두 삭제되고 되돌릴 수 없어요.</p>
						<form action="<%= ctx %>/restaurant/delete" method="post" onsubmit="return checkWithdraw()">
							비밀번호 <input type="password" name="password" id="withdrawPassword">
							<button type="submit" class="btn red">회원 탈퇴</button>
						</form>
					</div>
				</div>
			</div>
		</div>

	</div>

<script>
	function showMenu(num) {
		document.getElementById("page1").style.display = "none";
		document.getElementById("page2").style.display = "none";
		document.getElementById("menu1").className = "menu-btn";
		document.getElementById("menu2").className = "menu-btn";

		document.getElementById("page" + num).style.display = "block";
		document.getElementById("menu" + num).className = "menu-btn selected";
	}

	function checkReservation() {
		var date = document.getElementById("resDate").value;
		var time = document.getElementById("resTime").value;
		if (date == "" || time == "") {
			alert("날짜와 시간을 모두 선택해주세요.");
			return false;
		}
		return true;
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

	function checkForm() {
		var newPw = document.getElementById("newPassword").value;
		var newPw2 = document.getElementById("newPasswordConfirm").value;
		if (newPw != newPw2) {
			alert("새 비밀번호가 서로 다릅니다.");
			return false;
		}
		return true;
	}

	function checkWithdraw() {
		var pw = document.getElementById("withdrawPassword").value;
		if (pw == "") {
			alert("탈퇴하려면 비밀번호를 입력해주세요.");
			return false;
		}
		return confirm("정말 탈퇴하시겠습니까? 탈퇴하면 되돌릴 수 없어요.");
	}

	// 예약 수정 버튼 → 날짜/시간 입력칸 보이기
	function showUpdateForm(id) {
		document.getElementById("editBtn" + id).style.display = "none";
		document.getElementById("updateForm" + id).style.display = "block";
	}

	// 예약 수정 취소 → 다시 수정 버튼만 보이기
	function hideUpdateForm(id) {
		document.getElementById("editBtn" + id).style.display = "inline";
		document.getElementById("updateForm" + id).style.display = "none";
	}

	// 예약 수정 저장 전에 지난 시간인지 확인
	function checkUpdate(id) {
		var date = document.getElementById("updateDate" + id).value;
		var time = document.getElementById("updateTime" + id).value;
		if (date == "" || time == "") {
			alert("날짜와 시간을 모두 선택해주세요.");
			return false;
		}
		var picked = new Date(date + "T" + time);
		if (picked < new Date()) {
			alert("지난 날짜나 시간으로는 바꿀 수 없습니다.");
			return false;
		}
		return confirm(date + " " + time + " 로 예약을 수정할까요?");
	}

</script>
<%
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
