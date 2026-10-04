package ir.bamap.blu.log.model

open class RequestInfo(
    val id: String,
    val uri: String,
    val method: String,
    val username: String
)