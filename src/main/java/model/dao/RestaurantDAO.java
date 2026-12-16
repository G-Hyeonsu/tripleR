package model.dao;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import org.apache.ibatis.io.Resources;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;

import model.domain.Restaurant;
import model.mapper.RestaurantMapper;

public class RestaurantDAO {
	private SqlSessionFactory sqlSessionFactory;

	public RestaurantDAO() {
		String resource = "mybatis-config.xml"; 
		InputStream inputStream;
		try {
			inputStream = Resources.getResourceAsStream(resource);
		} catch (IOException e) {
			throw new IllegalArgumentException(e);
		}
		sqlSessionFactory = new SqlSessionFactoryBuilder().build(inputStream);
	}

    // 식당 회원 등록
    // : default_review_date기본 값 NULL로 등록
    public int insertRestaurant(Restaurant restaurant) {
    	SqlSession sqlSession = sqlSessionFactory.openSession();
		try {
			int result = sqlSession.getMapper(RestaurantMapper.class).insertRestaurant(restaurant);
			if (result > 0) {
				sqlSession.commit();
			}
			return result;
		} finally {
			sqlSession.close();
		}
    }

    // 식당 회원 정보 수정
    // : restaurant_id는 PK이므로 수정 불가
    public int updateRestaurant(Restaurant restaurant) {
    	SqlSession sqlSession = sqlSessionFactory.openSession();
		try {
			int result = sqlSession.getMapper(RestaurantMapper.class).updateRestaurant(restaurant);
			if (result > 0) {
				sqlSession.commit();
			}
			return result;
		} finally {
			sqlSession.close();
		}
    }

    // 식당 회원 탈퇴
    // : ★ 식당 탈퇴 시 해당 식당의 restaurant_id를 FK로 참조하는 Reservation을 함께 삭제할지(ON DELETE CASCADE),
    //   FK만 NULL로 남겨둘지(ON DELETE SET NULL) 정해야함!
    public int deleteRestaurant(String restaurantId, String inputPwd) {
    	SqlSession sqlSession = sqlSessionFactory.openSession();
		try {
			sqlSession.getMapper(RestaurantMapper.class).deleteRestaurantReviewerScores(restaurantId);
			sqlSession.getMapper(RestaurantMapper.class).deleteRestaurantReviews(restaurantId);
			sqlSession.getMapper(RestaurantMapper.class).deleteRestaurantReservations(restaurantId);
			int result = sqlSession.getMapper(RestaurantMapper.class).deleteRestaurant(restaurantId, inputPwd);
			
			if (result > 0) {
				sqlSession.commit();
			}
			return result;
		} catch (Exception e) {
	        sqlSession.rollback();
	        e.printStackTrace();
	        throw e;
	    }finally {
			sqlSession.close();
		}
    }
    
    // 식당 전체 조회
    // : password 제외한 정보 조회
    public List<Restaurant> getRestaurantList() {
    	SqlSession sqlSession = sqlSessionFactory.openSession();
		try {
			return sqlSession.getMapper(RestaurantMapper.class).getRestaurantList();
		} finally {
			sqlSession.close();
		}
    }

    // ID로 특정 식당 한 곳 조회
    // : password 제외한 정보 조회
    public Restaurant findRestaurantById(String restaurantId) {
    	SqlSession sqlSession = sqlSessionFactory.openSession();
		try {
			return sqlSession.getMapper(RestaurantMapper.class).findRestaurantById(restaurantId);
		} finally {
			sqlSession.close();
		}
    }

    

    // 식당명으로 식당 검색
    // : 식당명 부분 일치 시에도 반환
    public List<Restaurant> findRestaurantByName(String keyword) {
    	SqlSession sqlSession = sqlSessionFactory.openSession();
		try {
			return sqlSession.getMapper(RestaurantMapper.class).findRestaurantByName(keyword);
		} finally {
			sqlSession.close();
		}
    }

    // 로그인 인증 
    // : 성공 시 Restaurant, 실패 시 null 반환
    // : password는 WHERE 조건으로만 사용하고 결과로는 가져오지 않음
    public Restaurant login(String restaurantId, String password) {
    	SqlSession sqlSession = sqlSessionFactory.openSession();
		try {
			return sqlSession.getMapper(RestaurantMapper.class).login(restaurantId, password);
		} finally {
			sqlSession.close();
		}
    }

    // ID 중복 체크 
    // : 존재하면 true, 없으면 false 반환
    public boolean existsById(String id) {
    	SqlSession sqlSession = sqlSessionFactory.openSession();
		try {
			return sqlSession.getMapper(RestaurantMapper.class).countById(id) > 0;
		} finally {
			sqlSession.close();
		}
    }
}