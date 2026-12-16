package controller.restaurant;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.dao.RestaurantDAO;
import model.dao.ReviewerDAO;

@WebServlet("/restaurant/checkId")
public class RestaurantIdCheckController extends HttpServlet {
	private static final long serialVersionUID = 1L;

	private RestaurantDAO restaurantDAO = new RestaurantDAO();
	private ReviewerDAO reviewerDAO = new ReviewerDAO();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		request.setCharacterEncoding("UTF-8");

		String id = request.getParameter("id");

		if (id != null && !id.trim().equals("")) {
			// 식당 아이디, 리뷰어 아이디 둘 다 중복 확인 중에 있는지 둘 다 확인
			boolean inRestaurant = restaurantDAO.existsById(id.trim());
			boolean inReviewer = reviewerDAO.existsById(id.trim());
			boolean exists = false;
			if (inRestaurant || inReviewer) {
				exists = true;
			}
			request.setAttribute("idExists", exists);
		}

		request.getRequestDispatcher("/userlogin/IdCheck.jsp").forward(request, response);
	}
}