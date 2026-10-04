package ir.bamap.blu.log.aspect

import ir.bamap.blu.log.service.RequestInfoService
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect

@Aspect
class MethodCallLoggerAspect(requestInfoService: RequestInfoService) : MethodCallLogger(requestInfoService) {

    @Around("@annotation(logMethodCall)")
    fun logAround(joinPoint: ProceedingJoinPoint, logMethodCall: LogMethodCall): Any? {
        val logConfig = LogConfig(logMethodCall.requestInfo, logMethodCall.userInfo, logMethodCall.arguments)
        return callMethodAndLog(joinPoint, logConfig)
    }
}