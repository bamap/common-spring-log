package ir.bamap.blu.log.annotation

import org.springframework.core.annotation.AliasFor
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestMethod

@Target(AnnotationTarget.FUNCTION)
@Retention(AnnotationRetention.RUNTIME)
@RequestMapping(method = [RequestMethod.DELETE])
annotation class LoggableDeleteMapping(

    @get:AliasFor(annotation = RequestMapping::class)
    val name: String = "",

    @get:AliasFor(annotation = RequestMapping::class)
    val value: Array<String> = [],

    @get:AliasFor(annotation = RequestMapping::class)
    val path: Array<String> = [],

    @get:AliasFor(annotation = RequestMapping::class)
    val params: Array<String> = [],

    @get:AliasFor(annotation = RequestMapping::class)
    val headers: Array<String> = [],

    @get:AliasFor(annotation = RequestMapping::class)
    val consumes: Array<String> = [],

    @get:AliasFor(annotation = RequestMapping::class)
    val produces: Array<String> = []
)