package ir.bamap.blu.log.aspect

import ir.bamap.blu.info.execution.service.ExecutionContextInfoService
import ir.bamap.blu.log.annotation.DebugExecution
import ir.bamap.blu.log.annotation.LogExecution
import ir.bamap.blu.log.enums.LogLevel
import ir.bamap.blu.log.formatter.JsonMethodArgumentsFormatter
import ir.bamap.blu.log.formatter.MethodArgumentsFormatter
import org.aspectj.lang.ProceedingJoinPoint
import org.aspectj.lang.annotation.Around
import org.aspectj.lang.annotation.Aspect

@Aspect
class MethodCallLoggerAspect(
    requestInfoService: ExecutionContextInfoService,
    argumentsFormatter: MethodArgumentsFormatter = JsonMethodArgumentsFormatter()
) : MethodCallLogger(requestInfoService, argumentsFormatter) {

    @Around("@annotation(log)")
    fun logExecutionAround(joinPoint: ProceedingJoinPoint, log: LogExecution): Any? {
        val logConfig = LogConfig(logLevel = log.level, log.slowThresholdMs)
        return callMethodAndLog(joinPoint, logConfig)
    }

    @Around("@annotation(log)")
    fun debugExecutionAround(joinPoint: ProceedingJoinPoint, log: DebugExecution): Any? {
        val logConfig = LogConfig(LogLevel.DEBUG, log.slowThresholdMs)
        return callMethodAndLog(joinPoint, logConfig)
    }
}