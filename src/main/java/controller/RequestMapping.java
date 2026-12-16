package controller;

import java.util.HashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import controller.restaurant.*;
import controller.reviewer.*;
import controller.reservation.*;
import controller.review.*;

public class RequestMapping {
    private static final Logger logger = LoggerFactory.getLogger(DispatcherServlet.class);
    
    // 각 요청 url에 대한 controller 객체를 저장할 HashMap 생성
    private Map<String, Controller> mappings = new HashMap<String, Controller>();

    public void initMapping() {
    	mappings.put("/reviewer/login", new ReviewerLoginController());
    	mappings.put("/restaurant/login", new RestaurantLoginController());
    	
    	mappings.put("/reviewer/main", new ReviewerMainController());
    	mappings.put("/restaurant/main", new RestaurantMainController());
    	
    	mappings.put("/restaurant/reservation/create", new ReservationCreateController());
    	mappings.put("/restaurant/reservation/visit", new ReservationVisitController());
    	mappings.put("/restaurant/reservation/delete", new ReservationDeleteController());
    	mappings.put("/restaurant/reservation/update", new ReservationUpdateController());
    	mappings.put("/reviewer/reservation/cancel", new ReservationCancelController());
    	
    	//예약 신청
    	mappings.put("/reviewer/reservation/apply", new ReservationApplyController());
    	mappings.put("/restaurant/reservation/approve", new ReservationApproveController());
    	mappings.put("/restaurant/reservation/decline", new ReservationDeclineController());
    	
    	mappings.put("/restaurant/review/deadline", new ReviewDeadlineController());
    	
    	// 리뷰 URL 제출 (리뷰어)
    	mappings.put("/reviewer/review/submit", new ReviewSubmitController());
    	// 리뷰 URL 수정, 리뷰 삭제 (리뷰어)
    	mappings.put("/reviewer/review/update", new ReviewUrlUpdateController());
    	mappings.put("/reviewer/review/delete", new ReviewDeleteController());
    	// 리뷰어 점수
    	mappings.put("/restaurant/review/score", new ReviewerScoreController());
    	
    	//회원 탈퇴
    	mappings.put("/restaurant/delete", new DeleteAccountController());
    	mappings.put("/reviewer/delete", new DeleteAccountController());
    	
        logger.info("Initialized Request Mapping!");
    }

    public Controller findController(String uri) {	
    	// 주어진 uri에 대응되는 controller 객체를 찾아 반환
        return mappings.get(uri);
    }
}
