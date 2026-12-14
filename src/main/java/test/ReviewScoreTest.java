package test;

import java.util.Scanner;
import model.dao.ReviewDAO;
import model.domain.Review;
import model.service.ReviewManager;

// 리뷰 URL 제출 + 리뷰어 점수 수동 테스트
public class ReviewScoreTest {

    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        ReviewManager manager = ReviewManager.getInstance();

        System.out.println("1) 리뷰 URL 제출  2) 점수 +1  3) 점수 -1  4) 기한 만료 처리");
        System.out.print("선택: ");
        int menu = scanner.nextInt();

        printReviews();

        if (menu == 1) {
            System.out.print("reservationId: ");
            int id = scanner.nextInt();
            System.out.print("reviewerId: ");
            String reviewerId = scanner.next();
            System.out.print("리뷰 URL: ");
            String url = scanner.next();
            System.out.print("rating(1~5): ");
            int rating = scanner.nextInt();
            System.out.println(">>> 제출 결과 상태: " + manager.submitReview(id, reviewerId, url, rating) + " (null이면 실패)");
        } else if (menu == 2 || menu == 3) {
            System.out.print("reservationId: ");
            int id = scanner.nextInt();
            System.out.print("restaurantId: ");
            String restaurantId = scanner.next();
            int r = (menu == 2)
                    ? manager.increaseReviewerScore(id, restaurantId)
                    : manager.decreaseReviewerScore(id, restaurantId);
            System.out.println(">>> 결과: " + r + (r > 0 ? " (성공)" : " (실패 - 조건 불충족/이미 점수 부여)"));
        } else if (menu == 4) {
            System.out.println(">>> 만료 처리된 리뷰 수: " + manager.expireOverdueReviews());
        }

        printReviews();
        scanner.close();
    }

    private static void printReviews() {
        System.out.println("\n===== 전체 리뷰 =====");
        for (Review rv : new ReviewDAO().getReviewList()) {
            System.out.println(rv);
        }
        System.out.println();
    }
}

