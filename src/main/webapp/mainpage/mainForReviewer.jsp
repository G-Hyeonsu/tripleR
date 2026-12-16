<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="java.util.*" %>
<%@ page import="java.time.*" %>
<%@ page import="model.domain.*" %>
<%@ page import="model.dao.*" %>
<%@ page import="model.service.ReviewManager" %>
<%
	if (request.getAttribute("mainLoaded") == null) {
		request.getRequestDispatcher("/reviewer/main").forward(request, response);
		return;
	}

	Reviewer reviewer = (Reviewer) session.getAttribute("loginReviewer");

	Map<Restaurant, List<Reservation>> allReservations = (Map<Restaurant, List<Reservation>>) request.getAttribute("openReservations");

	Map<Restaurant, List<Reservation>> openReservations = new LinkedHashMap<Restaurant, List<Reservation>>();
	if (allReservations != null) {
		for (Restaurant r : allReservations.keySet()) {
			List<Reservation> list = new ArrayList<Reservation>();
			for (Reservation s : allReservations.get(r)) {
				if (s.getReviewerId() == null && s.getReservationDate().isAfter(LocalDateTime.now())) {
					list.add(s);
				}
			}
			if (list.size() > 0) {
				openReservations.put(r, list);
			}
		}
	}

	String selectedId = request.getParameter("restaurantId");
	String monthParam = request.getParameter("month");
	String selectedDate = request.getParameter("date");

	String success = request.getParameter("success");
	String error = request.getParameter("error");

	String tab = request.getParameter("tab");
	int showPage = 1;
	if (tab != null && tab.equals("my")) {
		showPage = 2;
	} else if (tab != null && tab.equals("profile")) {
		showPage = 3;
	}

	String pageUrl = request.getContextPath() + "/mainpage/mainForReviewer.jsp";
	String ctx = request.getContextPath();

	String birthText = "";
	if (reviewer.getBirth() != null) {
		birthText = reviewer.getBirth().toString();
	}
	// 리뷰 점수는 식당이 바꿀 수 있으므로 DB에서 다시 가져옴
	int score = 0;
	Reviewer freshReviewer = new ReviewerDAO().findReviewerById(reviewer.getReviewerId());
	if (freshReviewer != null && freshReviewer.getReviewerScore() != null) {
		score = freshReviewer.getReviewerScore();
	} else if (reviewer.getReviewerScore() != null) {
		score = reviewer.getReviewerScore();
	}
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>리뷰어 페이지</title>
<link rel="stylesheet" href="<%= ctx %>/css/ReviewerMain.css">
</head>
<body>

	<div class="header">
		<h1 class="logo">tripleR</h1>
		<div class="header-right">
			어서오세요, <b><%= reviewer.getReviewerName() %></b>님!
			<a href="<%= ctx %>/logout?type=reviewer" class="logout-btn">로그아웃</a>
		</div>
	</div>

	<div class="menu">
		<button type="button" id="menu1" class="menu-btn" onclick="showMenu(1)">체험단 찾기</button>
		<button type="button" id="menu2" class="menu-btn" onclick="showMenu(2)">내 신청 내역</button>
		<button type="button" id="menu3" class="menu-btn" onclick="showMenu(3)">내 프로필</button>
	</div>

	<div class="content">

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

		<div id="page1" class="searchPage">

			<div class="search-box">

				<!-- 왼쪽 : 식당 목록 -->
				<div class="left-box">
					<h2>체험단 모집 중인 식당</h2>
					<p class="list-help">식당을 누르면 예약 가능한 날짜와 시간을 볼 수 있어요.</p>
<%
	int count = 0;   // 화면에 보여준 식당 수
	Restaurant selectedRestaurant = null;
	List<Reservation> selectedSlots = null;

	for (Restaurant r : openReservations.keySet()) {
		List<Reservation> slots = openReservations.get(r);

		// 선택한 식당 찾기
		if (r.getRestaurantId().equals(selectedId)) {
			selectedRestaurant = r;
			selectedSlots = slots;
		}

		String address = r.getAddress();
		if (address == null) {
			address = "";
		}
		count++;

		LocalDateTime first = slots.get(0).getReservationDate();
		String firstText = first.getMonthValue() + "월 " + first.getDayOfMonth() + "일";

		String boxClass = "restaurant-box";
		if (r.getRestaurantId().equals(selectedId)) {
			boxClass = "restaurant-box selected";
		}
%>
					<div class="<%= boxClass %>">
						<a href="<%= pageUrl %>?restaurantId=<%= r.getRestaurantId() %>">
							<p class="restaurant-name"><%= r.getRestaurantName() %></p>
							<p class="restaurant-address"><%= address %></p>
							<p class="restaurant-info">예약 가능 시간 <%= slots.size() %>개 / 가장 빠른 날짜 <%= firstText %></p>
						</a>
					</div>
<%
	}

	if (count == 0) {
%>
					<p class="no-data">아직 식당이 올린 체험단 예약이 없습니다.</p>
<%
	}
%>
				</div>

				<div class="right-box">
<%
	if (selectedRestaurant == null) {
%>
					<p class="no-data">왼쪽에서 식당을 선택하면<br>예약 가능한 날짜를 볼 수 있어요.</p>
<%
	} else {
		int year;
		int month;
		if (monthParam != null && !monthParam.equals("")) {
			String[] parts = monthParam.split("-");
			year = Integer.parseInt(parts[0]);
			month = Integer.parseInt(parts[1]);
		} else {
			year = selectedSlots.get(0).getReservationDate().getYear();
			month = selectedSlots.get(0).getReservationDate().getMonthValue();
		}

		LocalDate firstDay = LocalDate.of(year, month, 1);   
		int lastDay = firstDay.lengthOfMonth();              
		int blank = firstDay.getDayOfWeek().getValue() % 7;  

		LocalDate prev = firstDay.minusMonths(1);
		LocalDate next = firstDay.plusMonths(1);
		String prevMonth = prev.getYear() + "-" + prev.getMonthValue();
		String nextMonth = next.getYear() + "-" + next.getMonthValue();


		String baseUrl = pageUrl + "?restaurantId=" + selectedRestaurant.getRestaurantId();
%>
					<h2><%= selectedRestaurant.getRestaurantName() %></h2>
					<p class="restaurant-address"><%= selectedRestaurant.getAddress() %></p>
					<p class="restaurant-address">전화번호 : <%= selectedRestaurant.getPhone() %></p>

					<div class="calendar-title">
						<a href="<%= baseUrl %>&month=<%= prevMonth %>">&lt; 이전</a>
						<span><%= year %>년 <%= month %>월</span>
						<a href="<%= baseUrl %>&month=<%= nextMonth %>">다음 &gt;</a>
					</div>

					<table class="calendar">
						<tr>
							<th class="sunday">일</th>
							<th>월</th>
							<th>화</th>
							<th>수</th>
							<th>목</th>
							<th>금</th>
							<th class="saturday">토</th>
						</tr>
						<tr>
<%
		for (int i = 0; i < blank; i++) {
%>
							<td></td>
<%
		}

		for (int day = 1; day <= lastDay; day++) {
			LocalDate thisDate = LocalDate.of(year, month, day);

			boolean hasSlot = false;
			for (Reservation s : selectedSlots) {
				if (s.getReservationDate().toLocalDate().equals(thisDate)) {
					hasSlot = true;
				}
			}

			if (hasSlot) {
				String tdClass = "can-reserve";
				if (thisDate.toString().equals(selectedDate)) {
					tdClass = "can-reserve selected-date";
				}
%>
							<td class="<%= tdClass %>">
								<a href="<%= baseUrl %>&month=<%= year %>-<%= month %>&date=<%= thisDate %>"><%= day %></a>
							</td>
<%
			} else {
%>
							<td><%= day %></td>
<%
			}

			if ((blank + day) % 7 == 0 && day != lastDay) {
%>
						</tr>
						<tr>
<%
			}
		}
%>
						</tr>
					</table>
					<p class="calendar-help">* 주황색 날짜를 누르면 예약 가능한 시간을 볼 수 있어요.</p>

					<!-- 선택한 날짜의 시간 목록 + 신청 -->
<%
		if (selectedDate != null && !selectedDate.equals("")) {
%>
					<div class="time-box">
						<h3><%= selectedDate %> 예약 가능 시간</h3>
						<form action="<%= ctx %>/reviewer/reservation/apply" method="post" onsubmit="return applyReservation()">
<%
			int timeCount = 0;
			for (Reservation s : selectedSlots) {
				if (s.getReservationDate().toLocalDate().toString().equals(selectedDate)) {
					timeCount++;
%>
							<label class="time-item">
								<input type="radio" name="reservationId" value="<%= s.getReservationId() %>">
								<%= s.getReservationDate().toLocalTime() %>
							</label>
<%
				}
			}

			if (timeCount == 0) {
%>
							<p class="no-data">이 날짜에는 예약 가능한 시간이 없습니다.</p>
<%
			} else {
%>
							<br>
							<button type="submit" class="apply-btn">신청하기</button>
<%
			}
%>
						</form>
					</div>
<%
		}
	}
%>
				</div>
			</div>
		</div>

		<div id="page2" class="invitedPage">
			<h2>내 신청 내역</h2>
<%
	// 내가 신청한 예약 목록
	List<Reservation> myList = new ReservationDAO().findReservationByReviewerId(reviewer.getReviewerId());
	if (myList == null) {
		myList = new ArrayList<Reservation>();
	}

	// 마감일이 지났는데 리뷰를 안 올린 리뷰는 기한 만료(E)로 바꾸기
	ReviewManager.getInstance().expireOverdueReviews();

	// 내 리뷰 목록 (리뷰 마감일, 제출 여부를 보여주기 위해)
	List<Review> myReviews = new ReviewDAO().getReviewByReviewerId(reviewer.getReviewerId());
	if (myReviews == null) {
		myReviews = new ArrayList<Review>();
	}

	RestaurantDAO restaurantDAO = new RestaurantDAO();

	if (myList.size() == 0) {
%>
			<p class="no-data">아직 신청한 체험단이 없습니다.<br>체험단 찾기에서 신청해보세요.</p>
<%
	} else {
%>
			<table class="my-table">
				<tr>
					<th>번호</th>
					<th>식당</th>
					<th>날짜</th>
					<th>시간</th>
					<th>상태</th>
					<th>리뷰 마감</th>
					<th>리뷰 제출</th>
					<th>예약 취소</th>
				</tr>
<%
		for (int i = 0; i < myList.size(); i++) {
			Reservation r = myList.get(i);

			String restaurantName = r.getRestaurantId();
			Restaurant rest = restaurantDAO.findRestaurantById(r.getRestaurantId());
			if (rest != null) {
				restaurantName = rest.getRestaurantName();
			}

			String status = r.getReservationStatus();
			String statusText = "";
			if ("R".equals(status)) {
				statusText = "승인 대기 중";
			} else if ("A".equals(status)) {
				statusText = "승인됨 (방문 예정)";
			} else if ("D".equals(status)) {
				statusText = "거절됨";
			} else if ("V".equals(status)) {
				statusText = "방문 완료";
			} else if ("C".equals(status)) {
				statusText = "취소됨";
			}

			String deadlineText = "-";
			Review myReview = null;   // 이 예약의 리뷰
			for (int k = 0; k < myReviews.size(); k++) {
				Review rv = myReviews.get(k);
				if (rv.getReservationId() == r.getReservationId()) {
					myReview = rv;
				}
				if (rv.getReservationId() == r.getReservationId() && rv.getDeadline() != null) {
					deadlineText = rv.getDeadline().toLocalDate() + " " + rv.getDeadline().toLocalTime();
					if ("S".equals(rv.getReviewStatus())) {
						deadlineText = deadlineText + " (작성 완료)";
					} else if ("E".equals(rv.getReviewStatus())) {
						deadlineText = deadlineText + " (기한 만료)";
					}
				}
			}
%>
				<tr>
					<td><%= i + 1 %></td>
					<td><%= restaurantName %></td>
					<td><%= r.getReservationDate().toLocalDate() %></td>
					<td><%= r.getReservationDate().toLocalTime() %></td>
					<td><%= statusText %></td>
					<td><%= deadlineText %></td>
					<td>
<%
			if (myReview == null) {
				// 아직 방문 완료 전이라 리뷰가 없음
%>
						-
<%
			} else if ("Y".equals(myReview.getSubmitted())) {
				// 이미 제출한 리뷰 → 내 리뷰 링크 + 주소 수정 / 리뷰 삭제
				int resId = r.getReservationId();
%>
						<a href="<%= myReview.getReviewUrl() %>" target="_blank" class="blog-link">내 리뷰 보기</a>
						<div id="reviewBtns<%= resId %>" class="review-btns">
							<button type="button" class="small-btn" onclick="showUrlEdit(<%= resId %>)">주소 수정</button>
							<form action="<%= ctx %>/reviewer/review/delete" method="post" class="inline-form"
								onsubmit="return confirm('리뷰를 삭제할까요?\n삭제하면 리뷰를 작성하지 않은 상태로 돌아가요.')">
								<input type="hidden" name="reservationId" value="<%= resId %>">
								<button type="submit" class="small-btn red">리뷰 삭제</button>
							</form>
						</div>
						<!-- 주소 수정 폼 (수정 버튼을 누르면 보임) -->
						<form action="<%= ctx %>/reviewer/review/update" method="post" class="review-form"
							id="urlEdit<%= resId %>" style="display: none;"
							onsubmit="return checkEditUrl(<%= resId %>)">
							<input type="hidden" name="reservationId" value="<%= resId %>">
							<input type="text" name="reviewUrl" id="editUrl<%= resId %>" value="<%= myReview.getReviewUrl() %>" required>
							<button type="submit" class="small-btn green">저장</button>
							<button type="button" class="small-btn gray" onclick="hideUrlEdit(<%= resId %>)">취소</button>
						</form>
<%
			} else if (myReview.getDeadline() == null) {
%>
						마감일 설정 전
<%
			} else {
				// 아직 제출 안 함 → URL 입력칸
				int resId = r.getReservationId();
%>
						<form action="<%= ctx %>/reviewer/review/submit" method="post" class="review-form"
							onsubmit="return checkReviewUrl(<%= resId %>)">
							<input type="hidden" name="reservationId" value="<%= resId %>">
							<input type="text" name="reviewUrl" id="reviewUrl<%= resId %>" placeholder="리뷰 글 주소 (https://...)" required>
							<!-- ReviewSubmitController가 rating 값을 꼭 받아야 해서 보내는 값 (화면에서는 사용하지 않음) -->
							<input type="hidden" name="rating" value="5">
							<button type="submit" class="small-btn">제출</button>
						</form>
<%
			}
%>
					</td>
					<td>
<%
			// 승인 대기(R) 또는 승인됨(A) 이고 아직 방문 날짜 전이면 취소 가능
			if (("R".equals(status) || "A".equals(status))
					&& r.getReservationDate().isAfter(LocalDateTime.now())) {
%>
						<form action="<%= ctx %>/reviewer/reservation/cancel" method="post" class="inline-form"
							onsubmit="return confirm('<%= restaurantName %> 체험단 신청을 취소할까요?')">
							<input type="hidden" name="reservationId" value="<%= r.getReservationId() %>">
							<button type="submit" class="small-btn red">예약 취소</button>
						</form>
<%
			} else {
%>
						-
<%
			}
%>
					</td>
				</tr>
<%
		}
%>
			</table>
			<p class="help">* 방문 완료 후 리뷰 마감일 안에 리뷰 글 주소를 제출하면 식당이 점수 +1을, 마감을 넘기면 -1을 줄 수 있어요.<br>
				* 받은 점수는 내 프로필의 리뷰 점수에 반영됩니다.<br>
				* 예약 취소는 승인 대기 중이거나 승인된 예약을 방문 날짜 전까지만 할 수 있어요.</p>
<%
	}
%>
		</div>

		<div id="page3" class="profilePage">
			<h2>내 프로필</h2>

			<!-- 내 정보 보기 -->
			<div id="infoView">
				<table class="info-table">
					<tr>
						<th>아이디</th>
						<td><%= reviewer.getReviewerId() %></td>
					</tr>
					<tr>
						<th>이름</th>
						<td><%= reviewer.getReviewerName() %></td>
					</tr>
					<tr>
						<th>전화번호</th>
						<td><%= reviewer.getPhone() %></td>
					</tr>
					<tr>
						<th>이메일</th>
						<td><%= reviewer.getEmail() %></td>
					</tr>
					<tr>
						<th>생년월일</th>
						<td><%= birthText %></td>
					</tr>
					<tr>
						<th>블로그 주소</th>
						<td><a href="<%= reviewer.getBlogUrl() %>" target="_blank" class="blog-link"><%= reviewer.getBlogUrl() %></a></td>
					</tr>
					<tr>
						<th>리뷰 점수</th>
						<td><b class="score"><%= score %>점</b>
							<p class="help">* 마감 안에 리뷰를 올리면 식당이 +1, 못 올리면 -1 할 수 있어요.</p></td>
					</tr>
				</table>
				<button type="button" class="btn" onclick="showEditForm()">정보 수정하기</button>
			</div>

			<!-- 내 정보 수정 (처음에는 숨겨져 있음) -->
			<div id="infoEdit" style="display: none;">
				<form action="<%= ctx %>/reviewer/info/update" method="post" onsubmit="return checkForm()">
					<table class="info-table">
						<tr>
							<th>아이디</th>
							<td><%= reviewer.getReviewerId() %>
								<p class="help">* 아이디는 바꿀 수 없어요.</p></td>
						</tr>
						<tr>
							<th>이름</th>
							<td><input type="text" name="reviewerName" value="<%= reviewer.getReviewerName() %>" maxlength="10" required></td>
						</tr>
						<tr>
							<th>전화번호</th>
							<td><input type="text" name="phone" value="<%= reviewer.getPhone() %>" maxlength="11" required></td>
						</tr>
						<tr>
							<th>이메일</th>
							<td><input type="text" name="email" value="<%= reviewer.getEmail() %>" required></td>
						</tr>
						<tr>
							<th>생년월일</th>
							<td><input type="date" name="birth" value="<%= birthText %>" required></td>
						</tr>
						<tr>
							<th>블로그 주소</th>
							<td><input type="text" name="blogUrl" value="<%= reviewer.getBlogUrl() %>" required></td>
						</tr>
						<tr>
							<th>현재 비밀번호</th>
							<td><input type="password" name="currentPassword" required>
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
					<p class="help">* 탈퇴하면 내 정보와 신청 내역, 리뷰 기록이 모두 삭제되고 되돌릴 수 없어요.</p>
					<form action="<%= ctx %>/reviewer/delete" method="post" onsubmit="return checkWithdraw()">
						비밀번호 <input type="password" name="password" id="withdrawPassword">
						<button type="submit" class="btn red">회원 탈퇴</button>
					</form>
				</div>
			</div>
		</div>

	</div>

<script>
	function showMenu(num) {
		for (var i = 1; i <= 3; i++) {
			document.getElementById("page" + i).style.display = "none";
			document.getElementById("menu" + i).className = "menu-btn";
		}
		document.getElementById("page" + num).style.display = "block";
		document.getElementById("menu" + num).className = "menu-btn selected";
	}

	// 리뷰 제출 전에 주소가 http로 시작하는지 확인
	function checkReviewUrl(id) {
		var url = document.getElementById("reviewUrl" + id).value;
		if (url.indexOf("http://") != 0 && url.indexOf("https://") != 0) {
			alert("리뷰 글 주소는 http:// 또는 https:// 로 시작해야 합니다.");
			return false;
		}
		return confirm("이 주소로 리뷰를 제출할까요?");
	}

	// 리뷰 주소 수정 버튼 → 수정 폼 보이기
	function showUrlEdit(id) {
		document.getElementById("reviewBtns" + id).style.display = "none";
		document.getElementById("urlEdit" + id).style.display = "block";
	}

	function hideUrlEdit(id) {
		document.getElementById("reviewBtns" + id).style.display = "block";
		document.getElementById("urlEdit" + id).style.display = "none";
	}

	// 수정한 주소가 http로 시작하는지 확인
	function checkEditUrl(id) {
		var url = document.getElementById("editUrl" + id).value;
		if (url.indexOf("http://") != 0 && url.indexOf("https://") != 0) {
			alert("리뷰 글 주소는 http:// 또는 https:// 로 시작해야 합니다.");
			return false;
		}
		return confirm("리뷰 주소를 이 주소로 바꿀까요?");
	}

	// 신청하기 버튼 : 시간을 골랐는지 확인하고 한 번 더 물어봄
	function applyReservation() {
		var radios = document.getElementsByName("reservationId");
		var checked = false;
		for (var i = 0; i < radios.length; i++) {
			if (radios[i].checked) {
				checked = true;
			}
		}
		if (!checked) {
			alert("시간을 선택해주세요.");
			return false;
		}
		return confirm("이 시간으로 체험단을 신청할까요?");
	}

	function showEditForm() {
		document.getElementById("infoView").style.display = "none";
		document.getElementById("infoEdit").style.display = "block";
	}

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

	showMenu(<%= showPage %>);
</script>
<%
	if (showPage == 3 && error != null) {
%>
<script>
	showEditForm();
</script>
<%
	}
%>
</body>
</html>
