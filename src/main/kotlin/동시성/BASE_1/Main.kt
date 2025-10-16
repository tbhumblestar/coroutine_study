package org.coroutine.동시성.BASE_1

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
        // 동시성 미적용
//        val one = one()
//        val two = two()
//        println("The answer is = ${one + two}")

        /*
        async
        - deffered 반환함
            - deffered는 job을 상속받고 있으며 job과 동일하게 동작. 실제로 deferred는 job을 상속받고 있음
            - deffered를 통해서 코루틴 작업의 응답값을 받을 수 있음
        - 결과적으로 async는 launch와 동일하되 코루틴의 값을 받을 수 있다는 차이(launch는 불가능)
         */
        val one = async { one() }
        val two = async { two() }
        println("The answer is = ${one.await() + two.await()}")
    }

    println("Completed in $time ms")
}