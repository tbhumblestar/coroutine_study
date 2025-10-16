package org.coroutine.기초.BASE_2

import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.supervisorScope
import kotlin.random.Random

//fun main() = runBlocking {
//
//    // 코루틴 빌더
//    // 독립적으로 동작하며, 새로운 코루틴을 생성
//    // 코루틴 스코프내에서 실행되어야 함
//    val job = launch {
//        delay(1000L)
//        println("world")
//    }
//    println("hello")
//    job.join() // job이 종료될 때까지 대기하게 됨.
//    println("done")
//}

//fun main() = runBlocking {
//}
//
//
//suspend fun dowork() = coroutineScope {
//    launch {
//        delay(1000L)
//        println("world")
//    }
//}
//
//suspend fun dowork2() = coroutineScope {
//    launch {
//        delay(1000L)
//        println("world")
//    }
//
//    launch {
//        delay(1000L)
//        println("world")
//    }
//
//    println("hello")
//}




fun main() = runBlocking {
    val mock = listOf(1,2,3,4,5)
    try{
        val result = supervisorScope {
            mock.map {id ->
                async{
                    fetch(id)
                }
            }.mapNotNull { deferred ->
                try{
                    deferred.await()
                } catch (e: Exception) {
                    // TODO 자원반환
                    println("Exception occured")
                    null
                }
            }
        }

    } catch (e: Exception) {
        println(e.message)
    }
}

suspend fun fetch(id:Int): String {
    delay(Random.nextLong(500,1500))
    if (Random.nextBoolean()) throw Exception("failed To Fetch")
    return "fetchResult(id =$id)"

}