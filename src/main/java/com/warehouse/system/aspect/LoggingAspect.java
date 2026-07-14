package com.warehouse.system.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * Реализация требования по Spring AOP: логирует вход/выход и время выполнения
 * методов сервисного и контроллерного слоёв. Это же закрывает требование
 * "никаких System.out.println — только log" — методы логируются автоматически,
 * без необходимости расставлять log.info() вручную в каждом методе.
 */
@Slf4j
@Aspect
@Component
public class LoggingAspect {

    @Around("execution(* com.warehouse.system.service..*(..))")
    public Object logServiceCall(ProceedingJoinPoint joinPoint) throws Throwable {
        return logExecution(joinPoint, "SERVICE");
    }

    @Around("execution(* com.warehouse.system.controller..*(..))")
    public Object logControllerCall(ProceedingJoinPoint joinPoint) throws Throwable {
        return logExecution(joinPoint, "CONTROLLER");
    }

    private Object logExecution(ProceedingJoinPoint joinPoint, String layer) throws Throwable {
        String signature = joinPoint.getSignature().toShortString();
        long start = System.currentTimeMillis();
        log.info("[{}] -> {}", layer, signature);
        try {
            Object result = joinPoint.proceed();
            long took = System.currentTimeMillis() - start;
            log.info("[{}] <- {} completed in {}ms", layer, signature, took);
            return result;
        } catch (Throwable ex) {
            long took = System.currentTimeMillis() - start;
            log.error("[{}] <- {} failed after {}ms: {}", layer, signature, took, ex.getMessage());
            throw ex;
        }
    }
}
