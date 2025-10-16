package org.coroutine.동시성.BASE_4

import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking

fun main():Unit = runBlocking {
    try {
        sum()
    } catch (e: Exception) {
        println("Exception occured")

    }
}

// 에러가 two의 에러가 부모 코루틴 스코프로 전파됨 -> 자식 코루틴인 one에게 전파됨
suspend fun sum() :Int{
    return coroutineScope {
        val one = async<Int>{
            try{
                delay(Long.MAX_VALUE)
                println("delay ended")
                42
            } finally{
                println("job cancelled")
            }
        }

        val two = async<Int>{
            println("second job")
            throw ArithmeticException()
        }
        one.await() + two.await()
    }
}