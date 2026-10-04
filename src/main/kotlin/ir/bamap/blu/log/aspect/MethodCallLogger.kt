package ir.bamap.blu.log.aspect

import ir.bamap.blu.log.LogUtil
import ir.bamap.blu.log.LogUtil.Companion.getRequestLogArguments
import ir.bamap.blu.log.errorByParam
import ir.bamap.blu.log.infoByParam
import ir.bamap.blu.log.service.RequestInfoService
import org.aspectj.lang.ProceedingJoinPoint
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.util.Arrays
import java.util.HashMap
import java.util.Random
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong
import java.util.function.Function

open class MethodCallLogger(
    private val requestInfoService: RequestInfoService
) {

    protected val loggerMap: MutableMap<String, Logger> = ConcurrentHashMap()

    companion object {
        protected const val LOG_GROUP_ID = "groupId"
    }

    open fun callMethodAndLog(joinPoint: ProceedingJoinPoint, logConfig: LogConfig): Any? {
        val result: Any?

        logStartMethodCall(joinPoint, logConfig)

        try {
            result = joinPoint.proceed()
        } catch (throwable: Throwable) {
            logMethodCallException(joinPoint, throwable, logConfig)
            throw throwable
        }

        logMethodCallCompleted(joinPoint, result, logConfig)

        return result
    }

    protected open fun logStartMethodCall(joinPoint: ProceedingJoinPoint, logConfig: LogConfig) {
        val requestInfo = requestInfoService.requestInfo

        val arguments = mutableMapOf<String?, Any?>()
        arguments[LOG_GROUP_ID] = logConfig.groupId

        if (logConfig.request) arguments["request"] = getRequestLogArguments(requestInfo)

        if (logConfig.user) arguments["user"] = getUserLogArguments(requestInfo)

        if (logConfig.method) arguments["method"] = getMethodLogArguments(joinPoint)

        val logger = getLoggerByJoinPoint(joinPoint)
        logger.infoByParam("Calling method", arguments)
    }

    protected open fun logMethodCallCompleted(joinPoint: ProceedingJoinPoint, result: Any?, logConfig: LogConfig) {
        val requestInfo = requestInfoService.requestInfo

        val arguments = HashMap<String?, Any?>()
        arguments[LOG_GROUP_ID] = logConfig.groupId

        if (logConfig.request) arguments["request"] = getRequestLogArguments(requestInfo)

        if (logConfig.method) {
            val methodArguments = getMethodLogArguments(joinPoint).toMutableMap()
            methodArguments["result"] = result
            arguments["method"] = methodArguments
        }

        if (logConfig.user) arguments["user"] = getUserLogArguments(requestInfo)

        val logger = getLoggerByJoinPoint(joinPoint)
        logger.infoByParam("Successful call method", arguments)
    }

    protected open fun logMethodCallException(joinPoint: ProceedingJoinPoint, throwable: Throwable?, logConfig: LogConfig) {
        val logger = getLoggerByJoinPoint(joinPoint)

        val requestInfo = requestInfoService.requestInfo
        val arguments: Map<String?, Any?> = mapOf(
            LOG_GROUP_ID to logConfig.groupId,
            "request" to getRequestLogArguments(requestInfo),
            "method" to getMethodLogArguments(joinPoint),

            "cause" to throwable,
            "stackTrace" to LogUtil.getStackTrace(throwable).take(2000)
        )

        logger.errorByParam("Exception occurred in method call", arguments)
    }

    protected open fun getLoggerByJoinPoint(joinPoint: ProceedingJoinPoint): Logger {
        val clsName = joinPoint.signature.declaringTypeName
        return loggerMap.computeIfAbsent(clsName) { LoggerFactory.getLogger(it) }
    }

    protected open fun getMethodLogArguments(joinPoint: ProceedingJoinPoint): Map<String, Any?> {
        val methodInfo = HashMap<String, Any>()

        val arguments = Arrays.stream(joinPoint.args)
            .map { argument: Any? ->
                if (argument == null) return@map "null"
                argument.toString()
            }
            .reduce { a: String, b: String -> "$a, $b" }
            .map(Function { s: String -> "[$s]" })
            .orElse("[]")
        val signature = joinPoint.signature
        methodInfo["class"] = signature.declaringTypeName
        methodInfo["name"] = signature.name
        methodInfo["arguments"] = arguments

        return methodInfo
    }

    class LogConfig constructor(val request: Boolean, val user: Boolean, val method: Boolean) {
        val groupId: String = PREFIX_LOG + LOG_COUNTER.incrementAndGet()
            .toString().reversed().chunked(3)
            .map { it.reversed() }
            .reversed()
            .mapIndexed { index, chunk -> if (index == 0) chunk.padStart(3, '0') else chunk }
            .joinToString("-")

        companion object {

            protected val PREFIX_LOG = Random.nextString(3, BIG_LETTERS).uppercase() + "-"
            protected var LOG_COUNTER: AtomicLong = AtomicLong(0)
        }
    }
}