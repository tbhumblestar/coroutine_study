package org.coroutine.동시성.BASE_3

import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.DelicateCoroutinesApi
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlin.system.measureTimeMillis

/*
비구조적 동시성
-
 */

suspend fun one():Int{
    delay(1000L)
    return 13
}

suspend fun two():Int{
    delay(1000L)
    return 29
}

/*
GlobalScope를 통해 만들어진 코투틴
 - 부모 자식 관계가 없는 코루틴 -> 관리 주체가 없음
 - 해당 코루틴을 실행한
 */
//
@OptIn(DelicateCoroutinesApi::class)
fun somethingOne() = GlobalScope.async{one()}

@OptIn(DelicateCoroutinesApi::class)
fun somethingTwo() = GlobalScope.async{two()}



fun main() {
    notConcurrency()
}

// 구조적 동시성 X
// 실행자체가 안됨. suspend함수가 아니여서 await을 할 수 조차 없음
fun notConcurrency(){
    val one = somethingOne()
    val two = somethingTwo()
}

// 구조적 동시성이 적용되긴 함
// one, two가 실행완료될때까지 기다려주긴 하나, 반대로 타임아웃등으로 일괄취소해도 one,two는 실행취소되지 않음
// 부모 자식 관계가 아니여서, one, two가 취소신호를 받지 못하는 것
fun tinyConcurrency() {
    runBlocking {
        println("계산 시작")
        val one = somethingOne() // GlobalScope에서 비동기 작업 시작
        val two = somethingTwo() // GlobalScope에서 또 다른 비동기 작업 시작

        val result = one.await() + two.await() // 이제 await() 호출이 가능합니다.
        println("결과: $result") // 42
    }
}

// 구조적 동시성 O
suspend fun suspend (): Int = coroutineScope {
    val one = async { one() }
    val two = async { two() }
    one.await() + two.await()
}
