package controller;

import java.io.IOException;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

// 로그아웃 (리뷰어 / 사장님 공통)
//   /logout?type=reviewer   → 세션을 지우고 리뷰어 로그인 페이지로
//   /logout?type=restaurant → 세션을 지우고 사장님 로그인 페이지로
// (회원가입 컨트롤러처럼 @WebServlet을 쓰기 때문에 RequestMapping에 따로 등록하지 않아도 됨)
@WebServlet("/logout")
public class LogoutController extends HttpServlet {
	private static final long serialVersionUID = 1L;

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		HttpSession session = request.getSession(false);
		if (session != null) {
			session.invalidate();
		}

		String type = request.getParameter("type");
		if (type != null && type.equals("restaurant")) {
			response.sendRedirect(request.getContextPath() + "/userlogin/LoginForRestaurant.jsp");
		} else {
			response.sendRedirect(request.getContextPath() + "/userlogin/LoginForReviewer.jsp");
		}
	}
}
