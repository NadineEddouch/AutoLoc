package tn.esprit.autoloc.aspect;

import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.After;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.springframework.stereotype.Component;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Aspect
@Component
public class RepositoryLogging {

    private final Logger logger = LoggerFactory.getLogger(getClass());

    @Before("execution(* tn.esprit.autoloc.repository.*.*(..))")
    public void logMethodEntry(JoinPoint joinPoint) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        logger.info("Début de l'exécution - Classe: {}, Méthode: {}", className, methodName);
    }

    @After("execution(* tn.esprit.autoloc.repository.*.*(..))")
    public void logMethodExit(JoinPoint joinPoint) {
        String className = joinPoint.getTarget().getClass().getSimpleName();
        String methodName = joinPoint.getSignature().getName();
        logger.info("Fin de l'exécution - Classe: {}, Méthode: {}", className, methodName);
    }
}
