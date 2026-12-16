package model.mapper;

import java.util.List;

import org.apache.ibatis.annotations.Param;

import model.domain.Restaurant;

public interface RestaurantMapper {

    int insertRestaurant(Restaurant restaurant);

    int updateRestaurant(Restaurant restaurant);

    int deleteRestaurant(@Param("restaurantId") String restaurantId, @Param("inputPwd") String inputPwd);

    List<Restaurant> getRestaurantList();

    Restaurant findRestaurantById(String restaurantId);

    List<Restaurant> findRestaurantByName(String keyword);

    Restaurant login(@Param("restaurantId") String restaurantId, @Param("password") String password);

    int countById(String id);
    
    int deleteRestaurantReviewerScores(@Param("restaurantId") String restaurantId);

    int deleteRestaurantReviews(@Param("restaurantId") String restaurantId);
    
    int deleteRestaurantReservations(@Param("restaurantId") String restaurantId);
}