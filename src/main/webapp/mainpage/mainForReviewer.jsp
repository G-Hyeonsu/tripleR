<%@ page language="java" contentType="text/html; charset=UTF-8"
    pageEncoding="UTF-8"%>
<%@ page import="java.util.*" %>
<%@ page import="java.time.*" %>
<%@ page import="model.domain.*" %>
<%
	// 처음 들어오면 컨트롤러(/reviewer/main)에서 데이터를 가져온 다음 다시 이 페이지로 돌아옴
	if (request.getAttribute("mainLoaded") == null) {
		request.getRequestDispatcher("/reviewer/main").forward(request, response);
		return;
	}

	// 로그인한 리뷰어 정보
	Reviewer reviewer = (Reviewer) session.getAttribute("loginReviewer");

	// 컨트롤러가 넘겨준 식당별 예약 목록
	Map<Restaurant, List<Reservation>> openReservations = (Map<Restaurant, List<Reservation>>) request.getAttribute("openReservations");

	// 주소창으로 넘어온 값들
	String keyword = request.getParameter("keyword");               // 검색어
	String selectedId = request.getParameter("restaurantId");       // 선택한 식당 아이디
	String monthParam = request.getParameter("month");              // 달력에 보여줄 달 (예: 2026-12)
	String selectedDate = request.getParameter("date");             // 선택한 날짜 (예: 2026-12-10)

	if (keyword == null) {
		keyword = "";
	}

	// 이 페이지 주소
	String pageUrl = request.getContextPath() + "/mainpage/mainForReviewer.jsp";
%>
<!DOCTYPE html>
<html>
<head>
<meta charset="UTF-8">
<title>tripleR 리뷰어 페이지</title>
<link rel="stylesheet" href="<%= request.getContextPath() %>/css/ReviewerMain.css">
</head>
<body>

	<!-- 상단 -->
	<div class="header">
		<h1 class="logo">tripleR</h1>
		<div class="header-right">
			어서오세요, <b><%= reviewer.getReviewerName() %></b>님!
			<a href="<%= request.getContextPath() %>/logout?type=reviewer" class="logout-btn">로그아웃</a>
		</div>
	</div>

	<!-- 메뉴 -->
	<div class="menu">
		<button type="button" id="menu1" class="menu-btn selected" onclick="showMenu(1)">체험단 찾기</button>
		<button type="button" id="menu2" class="menu-btn" onclick="showMenu(2)">내 신청 내역</button>
		<button type="button" id="menu3" class="menu-btn" onclick="showMenu(3)">내 프로필</button>
	</div>

	<div class="content">

		<!-- ================= 1. 체험단 찾기 ================= -->
		<div id="page1" class="searchPage">

			<!-- 검색 -->
			<form action="<%= pageUrl %>" method="get" class="search-form">
				<input type="text" name="keyword" value="<%= keyword %>" placeholder="식당 이름이나 주소를 입력하세요">
				<button type="submit">검색</button>
			</form>

			<div class="search-box">

				<!-- 왼쪽 : 식당 목록 -->
				<div class="left-box">
					<h2>체험단 모집 중인 식당</h2>
<%
	int count = 0;   // 화면에 보여준 식당 수
	Restaurant selectedRestaurant = null;        // 선택한 식당
	List<Reservation> selectedSlots = null;      // 선택한 식당의 예약 목록

	if (openReservations != null) {
		for (Restaurant r : openReservations.keySet()) {
			List<Reservation> slots = openReservations.get(r);

			// 선택한 식당 찾기
			if (r.getRestaurantId().equals(selectedId)) {
				selectedRestaurant = r;
				selectedSlots = slots;
			}

			// 검색어가 있으면 이름이나 주소에 검색어가 들어간 식당만 보여줌
			String address = r.getAddress();
			if (address == null) {
				address = "";
			}
			if (!keyword.equals("")) {
				if (!r.getRestaurantName().contains(keyword) && !address.contains(keyword)) {
					continue;
				}
			}
			count++;

			// 가장 빠른 예약 날짜 (컨트롤러에서 날짜순으로 정렬해서 첫번째가 가장 빠름)
			LocalDateTime first = slots.get(0).getReservationDate();
			String firstText = first.getMonthValue() + "월 " + first.getDayOfMonth() + "일";

			// 선택한 식당이면 다른 색으로 표시
			String boxClass = "restaurant-box";
			if (r.getRestaurantId().equals(selectedId)) {
				boxClass = "restaurant-box selected";
			}
%>
					<div class="<%= boxClass %>">
						<a href="<%= pageUrl %>?keyword=<%= keyword %>&restaurantId=<%= r.getRestaurantId() %>">
							<p class="restaurant-name"><%= r.getRestaurantName() %></p>
							<p class="restaurant-address"><%= address %></p>
							<p class="restaurant-info">예약 가능 시간 <%= slots.size() %>개 / 가장 빠른 날짜 <%= firstText %></p>
						</a>
					</div>
<%
		}
	}

	if (count == 0) {
%>
					<p class="no-data">신청할 수 있는 체험단이 없습니다.</p>
<%
	}
%>
				</div>

				<!-- 오른쪽 : 선택한 식당의 달력 -->
				<div class="right-box">
<%
	if (selectedRestaurant == null) {
%>
					<p class="no-data">왼쪽에서 식당을 선택하면<br>예약 가능한 날짜를 볼 수 있어요.</p>
<%
	} else {
		// 1) 달력에 보여줄 달 정하기 (주소에 month가 없으면 가장 빠른 예약이 있는 달)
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

		LocalDate firstDay = LocalDate.of(year, month, 1);   // 이번 달 1일
		int lastDay = firstDay.lengthOfMonth();               // 이번 달 마지막 날
		int blank = firstDay.getDayOfWeek().getValue() % 7;   // 1일 앞의 빈칸 수 (일요일=0, 월요일=1 ...)

		// 이전 달, 다음 달
		LocalDate prev = firstDay.minusMonths(1);
		LocalDate next = firstDay.plusMonths(1);
		String prevMonth = prev.getYear() + "-" + prev.getMonthValue();
		String nextMonth = next.getYear() + "-" + next.getMonthValue();

		// 달력 링크에 공통으로 붙는 주소
		String baseUrl = pageUrl + "?keyword=" + keyword + "&restaurantId=" + selectedRestaurant.getRestaurantId();
%>
					<h2><%= selectedRestaurant.getRestaurantName() %></h2>
					<p class="restaurant-address"><%= selectedRestaurant.getAddress() %></p>
					<p class="restaurant-address">전화번호 : <%= selectedRestaurant.getPhone() %></p>

					<!-- 달력 위쪽 (이전 달 / 현재 달 / 다음 달) -->
					<div class="calendar-title">
						<a href="<%= baseUrl %>&month=<%= prevMonth %>">&lt; 이전</a>
						<span><%= year %>년 <%= month %>월</span>
						<a href="<%= baseUrl %>&month=<%= nextMonth %>">다음 &gt;</a>
					</div>

					<!-- 달력 -->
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
		// 1일 앞 빈칸
		for (int i = 0; i < blank; i++) {
%>
							<td></td>
<%
		}

		// 1일 ~ 마지막 날
		for (int day = 1; day <= lastDay; day++) {
			LocalDate thisDate = LocalDate.of(year, month, day);

			// 이 날짜에 예약 가능한 시간이 있는지 확인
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

			// 토요일이 끝나면 다음 줄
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

					<!-- 선택한 날짜의 시간 목록 -->
<%
		if (selectedDate != null && !selectedDate.equals("")) {
%>
					<div class="time-box">
						<h3><%= selectedDate %> 예약 가능 시간</h3>
						<form onsubmit="return applyReservation()">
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

		<!-- ================= 2. 내 신청 내역 (나중에 구현) ================= -->
		<div id="page2" class="invitedPage" style="display: none;">
			<h2>내 신청 내역</h2>
			<p class="no-data">준비 중입니다.</p>
		</div>

		<!-- ================= 3. 내 프로필 (나중에 구현) ================= -->
		<div id="page3" class="profilePage" style="display: none;">
			<h2>내 프로필</h2>
			<p class="no-data">준비 중입니다.</p>
		</div>

	</div>

<script>
	// 메뉴 버튼을 누르면 해당 화면만 보이게 함
	function showMenu(num) {
		for (var i = 1; i <= 3; i++) {
			document.getElementById("page" + i).style.display = "none";
			document.getElementById("menu" + i).className = "menu-btn";
		}
		document.getElementById("page" + num).style.display = "block";
		document.getElementById("menu" + num).className = "menu-btn selected";
	}

	// 신청하기 버튼 (신청 기능은 나중에 구현)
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
		alert("신청 기능은 준비 중입니다.");
		return false;
	}
</script>
</body>
</html>
