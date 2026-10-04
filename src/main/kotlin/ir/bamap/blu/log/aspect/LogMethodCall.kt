package ir.bamap.blu.log.aspect

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
annotation class LogMethodCall(
    val requestInfo: Boolean = false,
    val userInfo: Boolean = false,
    val arguments: Boolean = true
)
