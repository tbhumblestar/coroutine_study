package org.coroutine.코루틴취소.BASE_3

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import kotlin.coroutines.cancellation.CancellationException

fun main() = runBlocking {
    val job = launch(Dispatchers.Default) {
        repeat(5) { i ->
            try {
                println("job: I'm sleeping $i ...")
                delay(500L)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                // cancel & join -> Exception이 발생함
                // 근데 여기서 예외를 먹어버리면 코루틴이 종료가 안됨 -> 고아
                println(e)
            }
        }

    }
    delay(1300L)
    println("job: I'm tired of waiting!")
    job.cancelAndJoin()
}