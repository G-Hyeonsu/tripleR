package controller.restaurant;

import java.io.IOException;
import java.net.URLEncoder;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import model.dao.RestaurantDAO;
import model.domain.Restaurant;

@WebServlet("/restaurant/info/update")
public class RestaurantInfoUpdateController extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private RestaurantDAO restaurantDAO = new RestaurantDAO();

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		HttpSession session = request.getSession();
		String restaurantId = (String) session.getAttribute("userId");
		if (restaurantId == null || !"restaurant".equals(session.getAttribute("userType"))) {
			response.sendRedirect(request.getContextPath() + "/userlogin/LoginForRestaurant.jsp");
			return;
		}

		// 폼에서 입력한 값
		String restaurantName = request.getParameter("restaurantName");
		String ownerName = request.getParameter("ownerName");
		String phone = request.getParameter("phone");
		String email = request.getParameter("email");
		String address = request.getParameter("address");
		String currentPassword = request.getParameter("currentPassword");
		String newPassword = request.getParameter("newPassword");
		String newPasswordConfirm = request.getParameter("newPasswordConfirm");

		// 빈 칸이 있는지 확인
		if (restaurantName == null || restaurantName.trim().equals("")
				|| ownerName == null || ownerName.trim().equals("")
				|| phone == null || phone.trim().equals("")
				|| email == null || email.trim().equals("")
				|| address == null || address.trim().equals("")) {
			goBack(request, response, "error", "가게 정보를 모두 입력해주세요.");
			return;
		}

		// 현재 비밀번호가 맞는지 확인 (login 메소드는 아이디/비밀번호가 맞으면 객체, 틀리면 null을 돌려줌)
		if (currentPassword == null || restaurantDAO.login(restaurantId, currentPassword) == null) {
			goBack(request, response, "error", "현재 비밀번호가 맞지 않습니다.");
			return;
		}

		// 저장할 비밀번호 정하기 (새 비밀번호를 안 쓰면 원래 비밀번호)
		String password = currentPassword;
		if (newPassword != null && !newPassword.equals("")) {
			if (!newPassword.equals(newPasswordConfirm)) {
				goBack(request, response, "error", "새 비밀번호가 서로 다릅니다.");
				return;
			}
			password = newPassword;
		}

		// 화면에서 다루지 않는 리뷰 마감 기본값은 원래 값 그대로 쓰기
		Restaurant before = restaurantDAO.findRestaurantById(restaurantId);

		Restaurant restaurant = new Restaurant();
		restaurant.setRestaurantId(restaurantId);
		restaurant.setPassword(password);
		restaurant.setRestaurantName(restaurantName.trim());
		restaurant.setOwnerName(ownerName.trim());
		restaurant.setPhone(phone.trim());
		restaurant.setEmail(email.trim());
		restaurant.setAddress(address.trim());
		if (before != null) {
			restaurant.setDefaultReviewDate(before.getDefaultReviewDate());
		}

		int result = restaurantDAO.updateRestaurant(restaurant);

		if (result > 0) {
			goBack(request, response, "success", "가게 정보가 수정되었습니다.");
		} else {
			goBack(request, response, "error", "가게 정보를 수정하지 못했습니다. 다시 시도해주세요.");
		}
	}

	// 메시지를 가지고 사장님 메인 페이지의 가게 정보 관리 탭으로 돌아가기
	private void goBack(HttpServletRequest request, HttpServletResponse response, String type, String message)
			throws IOException {
		String url = request.getContextPath() + "/restaurant/main?tab=info&" + type + "=" + URLEncoder.encode(message, "UTF-8");
		response.sendRedirect(url);
	}
}
