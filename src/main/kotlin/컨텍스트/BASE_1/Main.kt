package org.coroutine.컨텍스트.BASE_1

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

fun log(msg:String) =
    println(
        "[${Thread.currentThread().name}] $msg"
    )

fun main() = runBlocking {
    log("Hello World!")

    launch(Dispatchers.Default) {
        log("coroutine Default")
    }

    // 네트워크 작업 최적화(DB통신)
    // 많은 쓰레드
    launch(Dispatchers.IO) {
        log("coroutine io")
    }

    // 서버 개발자는 미사용
    launch(Dispatchers.Main) {
        log("coroutine main")
    }

    // 특정 작업에 국한 X. 실무에서는 많이 사용안함
    launch(Dispatchers.Unconfined) {
        log("coroutine unconfined")
    }
}