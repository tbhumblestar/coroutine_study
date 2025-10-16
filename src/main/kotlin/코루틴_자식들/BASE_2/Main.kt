package org.coroutine.코루틴_자식들.BASE_2

import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.coroutines.coroutineContext

suspend fun log(msg: String) = println(
    "Thread : [${Thread.currentThread().name}] "
            + "Couroutine : [${currentCoroutineContext()[CoroutineName.Key]}]"
            + "msg : $msg"
)

fun main(): Unit = runBlocking<Unit> {
    log("start")

    launch(CoroutineName("coroutineName")) {
        log("start")
        delay(500L)
        log("end")
    }

    launch(CoroutineName("secondName")) {
        log("start")
        delay(500L)
        log("end")
    }
}