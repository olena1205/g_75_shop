package de.ait.g_75_shop.logging;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
public class AspectLogging {

    private final Logger logger = LoggerFactory.getLogger(AspectLogging.class);

    @Pointcut("execution(* de.ait.g_75_shop.service.ProductServiceImpl.*(..))")
    public void anyMethodInProductService() {
    }

    @Before("anyMethodInProductService()")
    public void beforeAnyMethodInProductService(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        Object[] args = joinPoint.getArgs();
        logger.debug("Method {} of the class ProductServiceImpl called with arguments:{}",
                methodName, Arrays.toString(args));
    }
    // Нужно аккуратно относиться к логированию аргументов.
    // 1. Аргумент может

    // Вместо @After более информативно применять связку @AfterReturning + @AfterThrowing
    @After("anyMethodInProductService()")
    public void afterAnyMethodInProductService(JoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        logger.debug("Method {} of the class ProductServiceImpl finished its work",
                methodName);
    }

    @AfterReturning(
            pointcut = "anyMethodInProductService()",
            returning = "result"
    )
    public void afterReturningAnyMethodInProductService(JoinPoint joinPoint, Object result) {
        String methodName = joinPoint.getSignature().getName();
        logger.debug("Method {} of the class ProductServiceImpl returned result: {}",
                methodName, result);
    }

    @AfterThrowing(
            pointcut = "anyMethodInProductService()",
            throwing = "e"
    )
    public void afterThrowingAnyMethodInProductService(JoinPoint joinPoint, Exception e) {
        String methodName = joinPoint.getSignature().getName();
        logger.debug("Method {} of the class ProductServiceImpl threw an exception",
                methodName, e);
    }

    // @Around - разобраться самостоятельно
}