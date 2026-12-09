package tn.esprit.tpautoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class LoggingAspect {
    @Before("execution(* tn.esprit.tpautoloc.service..*(..))")
    public void logBefore(JoinPoint joinPoint) {
        log.info("Appel de {} avec les paramètres : {}",
                joinPoint.getSignature().getName(),
                Arrays.toString(joinPoint.getArgs()));
    }
    @After("execution(* tn.esprit.tpautoloc.service..*(..))")
    public void logAfter(JoinPoint joinPoint) {
        log.info("Fin d'exécution de {}",
                joinPoint.getSignature().getName());
    }
}