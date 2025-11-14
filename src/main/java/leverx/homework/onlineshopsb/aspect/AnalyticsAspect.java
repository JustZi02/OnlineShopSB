package leverx.homework.onlineshopsb.aspect;

import leverx.homework.onlineshopsb.model.Order;
import leverx.homework.onlineshopsb.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

@Aspect
@Component
@RequiredArgsConstructor
public class AnalyticsAspect {

    private final AnalyticsService analyticsService;

    @Before("execution(* leverx.homework.onlineshopsb.service.CheckOutService.shutdown(..))")
    public void beforeShutDown() {
        analyticsService.printReport();
    }

    @After("execution(* leverx.homework.onlineshopsb.service.CheckOutService.processOrder(..))")
    public void afterProcessOrder(JoinPoint joinPoint) {
        Order order = (Order) joinPoint.getArgs()[0];
        analyticsService.trackProcessedOrder(order);
    }


    @After("execution(* leverx.homework.onlineshopsb.service.CheckOutService.reserveOrder(..))")
    public void afterReserveOrder(JoinPoint joinPoint) {
        Order order = (Order) joinPoint.getArgs()[0];
        analyticsService.trackReservation(order);
    }

    @After("execution(* leverx.homework.onlineshopsb.service.CheckOutService.cancelReservation(..))")
    public void afterCancelReservation(JoinPoint joinPoint) {
        Order order = (Order) joinPoint.getArgs()[0];
        analyticsService.trackReservationCancellation(order);
    }

}
