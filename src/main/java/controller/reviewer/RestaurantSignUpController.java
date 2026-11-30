package controller.reviewer;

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
	private static final long serialVersionUID = 1L;

	private static final String SIGNUP_FORM = "/userlogin/SignUpForRestaurant.jsp";
	private static final String LOGIN_URL = "/restaurant/login";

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

		String id = trim(request.getParameter("id"));
		String password = request.getParameter("password");
		String confirmPassword = request.getParameter("confirmPassword");
		String restaurantName = trim(request.getParameter("restaurantName"));
		String ownerName = trim(request.getParameter("name"));
		String phone = trim(request.getParameter("phoneNumber"));
		String emailPrefix = trim(request.getParameter("emailPrefix"));
		String emailDomain = trim(request.getParameter("emailDomain"));
		String address = trim(request.getParameter("address"));

		Restaurant restaurant = new Restaurant();
		restaurant.setRestaurantId(id);
		restaurant.setPassword(password);
		restaurant.setRestaurantName(restaurantName);
		restaurant.setOwnerName(ownerName);
		restaurant.setPhone(phone);
		restaurant.setEmail(emailPrefix + "@" + emailDomain);
		restaurant.setAddress(address);

	}

	private void backToForm(HttpServletRequest request, HttpServletResponse response, String message)
			throws ServletException, IOException {
		request.setAttribute("errorMessage", message);
		request.getRequestDispatcher(SIGNUP_FORM).forward(request, response);
	}

	private String trim(String s) {
		return (s == null) ? null : s.trim();
	}

	private boolean isEmpty(String s) {
		return s == null || s.trim().isEmpty();
	}
}
