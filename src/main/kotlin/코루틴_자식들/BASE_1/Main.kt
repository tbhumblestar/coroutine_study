package org.coroutine.코루틴_자식들.BASE_1

import kotlinx.coroutines.CoroutineName
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

fun log(msg: String) = println(
    "Thread : [${Thread.currentThread().name}] "
            + "msg : $msg"
)

fun main(){
    lateinit var globalJob: Job
    lateinit var customJob: Job

    try{
        runBlocking {
            log("parent-child 시작")


            // RunBlocking의 자식 스코프
            val parentJob = launch {
                log("[A] 자식 코루틴 시작")
                delay(500)
                throw RuntimeException("[A] 예외 발생")
            }

            // GlobalScope : 애플리케이션 전체에 묶이는 최상위 스코프
            // runBlocking과 독립적인 scope -> runBlocking과 관계가 없음
            globalJob = GlobalScope.launch{
                try{
                    log("[B] Global Scope 시작 모와 무관")
                    delay(2000)
                    log("[B] Global scope 종료")
                } catch (e: Exception){
                    log("[B] 전파 취소 감지")
                }
            }

            // launch의 첫인자로 새로운 Job -> 새로생성한 job을 컨텍스트로 넣어줌
            // 따라서 기존의 runBlocking과는 자식관계가 X
            customJob = launch(Job()){
                try{
                    log("[C] 새로운 Job으로 시작")
                    delay(2000)
                    log("[b] 새로운 Job 종료됨")
                } catch (e: Exception){
                    log("[C] 전파 취소 감지")
                }

            }
                delay(1500)
        }
    } catch (e: Exception){
        log("run ended")
    }

    runBlocking {
        globalJob.join()
        customJob.join()
        log("모든 코루틴 종료")
    }
}