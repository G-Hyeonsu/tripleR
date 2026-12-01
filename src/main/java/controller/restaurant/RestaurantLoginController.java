package controller.restaurant;

import controller.Controller;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import model.domain.Restaurant;
import model.service.RestaurantManager;

public class RestaurantLoginController implements Controller {

	@Override
	public String execute(HttpServletRequest request, HttpServletResponse response) throws Exception {
		String restaurantId = request.getParameter("id");
		String restaurantPw = request.getParameter("password");
		
		try {
			RestaurantManager manager = RestaurantManager.getInstance();
			Restaurant restaurant = manager.login(restaurantId, restaurantPw);
			
			HttpSession session = request.getSession();
			session.setAttribute("userId", restaurant.getRestaurantId());
			session.setAttribute("userType", "restaurant");  // 회원 유형 구분용 (리뷰어 또는 식당)
			
			return "redirect:/restaurant/main";
			
		} catch (Exception e) {
			e.printStackTrace(); 
			request.setAttribute("loginFailed", true);
			request.setAttribute("exception", e);
			
			return "/userlogin/LoginForRestaurant.jsp"; 
		}
	}

}
