package model.service;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.*;
import model.dao.*;
import model.domain.*;
import model.util.JDBCUtil;

public class ReservationManager {
	private static ReservationManager reservationMan = new ReservationManager();
	private ReservationDAO reservationDAO;
	private RestaurantDAO restaurantDAO; 
	private ReviewDAO reviewDAO;
	
	private ReservationManager() {
	    try {
			reservationDAO = new ReservationDAO();
			restaurantDAO = new RestaurantDAO();
			reviewDAO = new ReviewDAO();
	    } catch(Exception e) {
	    	e.printStackTrace();
	    }
	}
	public static ReservationManager getInstance() {return reservationMan;}
	
	public int createReservation(Reservation reservation) throws SQLException {
	        return reservationDAO.insertReservation(reservation);
	}
	//R상태인 예약 정보 리스트 반환
	public Map<Restaurant, List<Reservation>> findOpenReservationsByRestaurant() {
		Map<Restaurant, List<Reservation>> reservationMap = new HashMap<>();
		Map<String, Restaurant> restaurantCache = new HashMap<>();
		List<Reservation> reservationList = reservationDAO.findReservationByStatus("R");
		
		for (Reservation reservation : reservationList) {
			String restaurantId = reservation.getRestaurantId();
			
			Restaurant restaurant = restaurantCache.get(restaurantId);
			
			if(restaurant == null) {
				restaurant = restaurantDAO.findRestaurantById(restaurantId);
				restaurantCache.put(restaurantId, restaurant);
			}
	
			if (!reservationMap.containsKey(restaurant)) {
				reservationMap.put(restaurant, new ArrayList<>());
			}
			reservationMap.get(restaurant).add(reservation);
			//reservationMap.put(restaurant, reservationList);
		}
		
		return reservationMap;
	}
	
	public int completeVisitAndCreateReview(int reservationId) {
		JDBCUtil jdbcUtil = new JDBCUtil();
		try {
			int updated = reservationDAO.updateReservationStatus(reservationId, "A", "V", jdbcUtil);
			if (updated == 0) {
				jdbcUtil.rollback();
				return 0;
			}
			
			int inserted = reviewDAO.insertReview(reservationId, jdbcUtil);
			if (inserted == 0) {
				jdbcUtil.rollback();
				return 0;
			}
			
			jdbcUtil.commit();
			return 1;
		} catch (Exception e) {
			jdbcUtil.rollback();
			e.printStackTrace();
			return 0;
		} finally {
			jdbcUtil.close();
		}
		
	}
	
	//restaurant 아이디로 예약 찾기
	public List<Reservation> findReservationsByRestaurant(String restaurantId) {
		List<Reservation> reservationList = reservationDAO.findReservationByRestaurantId(restaurantId);

		return reservationList;
	}
	
	//예약 삭제
	public int deleteReservationById(int reservationId) {
		try {
			reservationDAO.deleteReservation(reservationId);
			return 1;
		} catch (Exception e) {
			e.printStackTrace();
			return 0;
		}
	}
	
	//예약 수정
	public int updateReservationById(int reservationId, LocalDateTime newDate) {
		try {
			reservationDAO.updateReservationDate(reservationId, newDate);
			return 1;
		} catch (Exception e) {
			e.printStackTrace();
			return 0;
		}
	}
	
	//예약 신청
	public int applyReservation(int reservationId, String reviewerId) {
		try {
			reservationDAO.applyReservation(reservationId, reviewerId);
			return 1;
		} catch (Exception e) {
			e.printStackTrace();
			return 0;
		}
	}
	
	//예약 승인
	public int approveReservation(int reservationId) {
		try {
			reservationDAO.updateReservationStatus(reservationId, "A");
			return 1;
		} catch (Exception e) {
			e.printStackTrace();
			return 0;
		}
	}
	//예약 거절
	public int declineReservation(int reservationId) {
		JDBCUtil jdbcUtil = new JDBCUtil();
		try {	
			int inserted = reservationDAO.copyReservation(reservationId, jdbcUtil);
			if (inserted == 0) {
				jdbcUtil.rollback();
				return 0;
			}
			int updated = reservationDAO.updateReservationStatus(reservationId, "R", "D", jdbcUtil);
			if (updated == 0) {
				jdbcUtil.rollback();
				return 0;
			}
			jdbcUtil.commit();
			return 1;
		} catch (Exception e) {
			jdbcUtil.rollback();
			e.printStackTrace();
			return 0;
		} finally {
			jdbcUtil.close();
		}
	}
	//예약 취소
	public int cancelReservation(int reservationId) {
		JDBCUtil jdbcUtil = new JDBCUtil();
		try {	
			int inserted = reservationDAO.copyReservation(reservationId, jdbcUtil);
			if (inserted == 0) {
				jdbcUtil.rollback();
				return 0;
			}
			int updated = reservationDAO.updateReservationStatus(reservationId, "R", "C", jdbcUtil);
			if (updated == 0) {
				jdbcUtil.rollback();
				return 0;
			}
			jdbcUtil.commit();
			return updated;
		} catch (Exception e) {
			jdbcUtil.rollback();
			e.printStackTrace();
			return 0;
		} finally {
			jdbcUtil.close();
		}
	}
}
