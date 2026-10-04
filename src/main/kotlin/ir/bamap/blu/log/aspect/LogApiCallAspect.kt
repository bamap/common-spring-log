package ir.bamap.blu.log.aspect

import ir.bamap.blu.log.annotation.LoggableDeleteMapping
import ir.bamap.blu.log.annotation.LoggableGetMapping
import ir.bamap.blu.log.annotation.LoggablePostMapping
import ir.bamap.blu.log.annotation.LoggablePutMapping
import ir.bamap.blu.log.service.RequestInfoService
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect

@Aspect
class LogApiCallAspect(requestInfoService: RequestInfoService) : MethodCallLogger(requestInfoService) {

    @Around("@annotation(loggableGetMapping)")
    fun getLogAround(joinPoint: ProceedingJoinPoint, loggableGetMapping: LoggableGetMapping?): Any? {
        val logConfig = LogConfig(request = true, user = true, method = true)
        return callMethodAndLog(joinPoint, logConfig)
    }

    @Around("@annotation(loggablePostMapping)")
    fun postLogAround(joinPoint: ProceedingJoinPoint, loggablePostMapping: LoggablePostMapping?): Any? {
        val logConfig = LogConfig(request = true, user = true, method = true)
        return callMethodAndLog(joinPoint, logConfig)
    }

    @Around("@annotation(loggablePutMapping)")
    fun putLogAround(joinPoint: ProceedingJoinPoint, loggablePutMapping: LoggablePutMapping?): Any? {
        val logConfig = LogConfig(request = true, user = true, method = true)
        return callMethodAndLog(joinPoint, logConfig)
    }

    @Around("@annotation(loggableDeleteMapping)")
    fun deleteLogAround(joinPoint: ProceedingJoinPoint, loggableDeleteMapping: LoggableDeleteMapping?): Any? {
        val logConfig = LogConfig(request = true, user = true, method = true)
        return callMethodAndLog(joinPoint, logConfig)
    }
}