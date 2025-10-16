package org.coroutine.Flow.BASE_1

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

suspend fun main() {
    val simpleFlow : Flow<Int> = flow {
        emit(1)
        delay(100)
        emit(2)
        delay(100)
        emit(3)
    }

    /*
    flow
    - 소비자가 값을 요청할때만 값을 생성
     - 따라서 구독자가 없으면 데이터가 생성되지 않는다.

    flow 구성요소
    1. publisher : 데이터 생성자
    2. subscriber : 데이터 소비자
    3. processor : 중단 단계 연결자(없는 경우도 있음)
     */

    val f = flow{
        println("start")
        emit(1)
    }

    println("flow 정의")

    f.collect{value -> println(value)}
    f.collect{value -> println(value)}
}