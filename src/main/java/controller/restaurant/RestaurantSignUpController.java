package controller.restaurant;

import java.io.IOException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import model.dao.RestaurantDAO;
import model.domain.Restaurant;

@WebServlet("/restaurant/signup")
public class RestaurantSignUpController extends HttpServlet {
	private static final String SIGNUP_FORM = "/userlogin/SignUpForRestaurant.jsp";
	private static final String LOGIN_URL = "/userlogin/LoginForRestaurant.jsp";
	
	private RestaurantDAO restaurantDAO = new RestaurantDAO();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.getRequestDispatcher(SIGNUP_FORM).forward(request, response);
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		String id = request.getParameter("id");
		String password = request.getParameter("password");
		String restaurantName = request.getParameter("restaurantName");
		String ownerName = request.getParameter("name");
		String phone = request.getParameter("phoneNumber");
		String emailPrefix = request.getParameter("emailPrefix");
		String emailDomain = request.getParameter("emailDomain");
		String address = request.getParameter("address");

		Restaurant restaurant = new Restaurant();
		restaurant.setRestaurantId(id);
		restaurant.setPassword(password);
		restaurant.setRestaurantName(restaurantName);
		restaurant.setOwnerName(ownerName);
		restaurant.setPhone(phone);
		restaurant.setEmail(emailPrefix + "@" + emailDomain);
		restaurant.setAddress(address);
		
		// DAO 호출
		try {
			int signedUp = restaurantDAO.insertRestaurant(restaurant);
			
			if (signedUp == 1) {
				response.sendRedirect(request.getContextPath() + LOGIN_URL + "?signup=success");
			}
		} catch (Exception e) {
			 e.printStackTrace();
		}
	}
}
