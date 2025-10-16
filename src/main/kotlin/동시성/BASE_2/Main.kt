package org.coroutine.동시성.BASE_2

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlin.system.measureTimeMillis

suspend fun one():Int{
    delay(1000L)
    return 13
}

suspend fun two():Int{
    delay(1000L)
    return 29
}

fun main() = runBlocking {
    val time = measureTimeMillis {
        // 바로 시작되지 않음
        val one = async(start = CoroutineStart.LAZY) { one() }
        val two = async(start = CoroutineStart.LAZY) { two() }

        one.start() // 여기서 시작됨
        two.start()
        println("${one.await() + two.await()}")
    }

    println("Completed in $time ms")
}