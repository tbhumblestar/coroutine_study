package org.coroutine.코루틴취소.BASE_2

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield

fun main() = runBlocking {
    val startTime = System.currentTimeMillis()
    val job = launch(Dispatchers.Default) {
        var nextPrintTime = startTime
        var i =0

        // 취소지점이 없음 -> 고아코루틴
        while (true) { // 계산을 하는 루프 -> CPU소모
            if (System.currentTimeMillis() >= nextPrintTime) {
                println("job: I'm sleeping ${i++} ...")
                nextPrintTime += 500L
            }
            yield() // 이게 없으면 종료가 안됨
        }
    }

    delay(3000L)
    println("job: I'm tired of waiting!")
    job.cancelAndJoin()
    println("main: Now i can quit.")
    delay(3000L)
}