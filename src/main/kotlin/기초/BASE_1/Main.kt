package org.coroutine.기초.BASE_1

import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.supervisorScope
import kotlin.random.Random

/*
동시성 프로그래밍의 단점은 리소스 누수
이를 해결하기 위해 [구조화된 동시성]이라는 개념
 */

//fun main() = runBlocking {
//
//    // 코루틴 빌더
//    // 독립적으로 동작하며, 새로운 코루틴을 생성
//    // 코루틴 스코프내에서 실행되어야 함
//    launch {
//        delay(1000L)
//        println("world")
//    }
//    println("hello")
//}

// 부모는 자식이 모두 마무리가 되었을 때 종료가 된다.
fun main() = runBlocking {
    val mock = listOf(1,2,3,4,5)
    try{
        val result = supervisorScope {
            mock.map {it ->
                async{
                    apiFetch()
                }
            }.mapNotNull { it.await() }
        }

    } catch (e: Exception) {
        println(e.message)

    }
}

suspend fun apiFetch() {
    delay(Random.nextLong(500,1500))
}