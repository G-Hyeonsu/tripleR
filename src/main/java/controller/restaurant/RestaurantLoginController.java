package controller.restaurant;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.domain.Restaurant;
import model.service.RestaurantManager;

public class RestaurantLoginController implements Controller {

	//소원님 혹시 로그인 하고 mainpage폴더 안에 있는 main들로 이동할 수 있게 해주실 수 있나요?
	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		String restaurantId = request.getParameter("restaurantId");
		String restaurantPw = request.getParameter("restaurantPw");
		
		try {
			RestaurantManager manager = RestaurantManager.getInstance();
			Restaurant restaurant = manager.login(restaurantId, restaurantPw);
			
			HttpSession session = request.getSession();
			session.setAttribute("userId", restaurant.getRestaurantId());
			session.setAttribute("userType", "restaurant");  // 회원 유형 구분용 (리뷰어 또는 식당)
			
			return "redirect:/미정";
			
		} catch (Exception e) {
			request.setAttribute("loginFailed", true);
			request.setAttribute("exception", e);
			
			return "/UserLogin/LoginForStore.jsp"; 
		}
	}

}
