package model.service;

import java.sql.SQLException;

import model.dao.RestaurantDAO;
import model.domain.Restaurant;
import model.exception.LoginFailedException;

public class RestaurantManager {
	private static RestaurantManager restaurantMan = new RestaurantManager();
    private RestaurantDAO RestaurantDAO;

    private RestaurantManager() {
        try {
        	RestaurantDAO = new RestaurantDAO();
        } catch (Exception e) {
            e.printStackTrace();
        }           
    }
    
    public static RestaurantManager getInstance() {
    	return restaurantMan;
    }

    // 로그인
    public Restaurant login(String restaurantId, String restaurantPw) throws SQLException, LoginFailedException {
    	if (restaurantId == null || restaurantPw == null) {
    		throw new LoginFailedException("아이디와 비밀번호를 입력해 주세요.");
    	}
    	
    	Restaurant restaurant = RestaurantDAO.login(restaurantId, restaurantPw);
    	
    	if (restaurant == null) {
    		throw new LoginFailedException("아이디 또는 비밀번호가 올바르지 않습니다.");
    	}
    	
    	return restaurant;
    }
    
    // ID로 가게 조회
    public Restaurant findById(String restaurantId) {
        return RestaurantDAO.findRestaurantById(restaurantId);
    }

    
    public RestaurantDAO getRestaurantDAO() { 
    	return this.RestaurantDAO;
    }
    
    //회원 탈퇴
    public int deleteRestaurant(String restaurantId, String inputPwd) {
		try {
			return RestaurantDAO.deleteRestaurant(restaurantId, inputPwd);
		} catch (Exception e) {
			e.printStackTrace();
			return 0;
		}
	}
}
