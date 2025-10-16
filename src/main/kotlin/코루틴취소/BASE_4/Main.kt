package org.coroutine.코루틴취소.BASE_4

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import kotlinx.coroutines.yield
import java.io.BufferedReader
import java.io.File
import java.io.FileReader
import kotlin.coroutines.cancellation.CancellationException

fun main() = runBlocking {
    val file = File("test.txt")
    file.writeText("Hello World!")
    val reader = BufferedReader(FileReader(file))

    // 코루틴이 취소가 되어도 리소스를 해제해주는 방식
    val job = launch{
        try{
            repeat(1000){
                val line = reader.readLine()
                if (line != null) return@repeat
                println(line)
                delay(500)
            }
        } finally {
            // 반드시 호출
            // 리소스 해제
            withContext(NonCancellable){
                /*
                NonCancellable
                - 코루틴이 취소중 상태라면 중단함수를 만났을 떄 바로 종료됨
                - 따라서 finally구문에서도 중단함수를 만나면 이후의 내부 로직이 온전히 실행되지 않을 수 있음
                - 취소중 상태임에도 불구하고, 중단함수를 만났을 때 코루틴이 즉시 종료되지 않고 모든 로직을 다 실행할 수 있게 함
                 */
                //  :
                // 따라서 finally

                println("clean up")
                reader.close() //
                println("clean up end")
            }

        }
    }

    delay(1300L)
    println("job: I'm tired of waiting!")
    job.cancelAndJoin()
    println("done")
}