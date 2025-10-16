package org.coroutine.코루틴_자식들.BASE_3

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlin.coroutines.CoroutineContext

/*
- class MyActive: CoroutineScope라고 선언하는 순간,
- "이 MyActive 클래스의 모든 인스턴스는 CoroutineScope의 자격을 갖습니다"라고 약속하는 것과 같습니다.
- 이 약속을 지키기 위해, CoroutineScope 인터페이스가 요구하는 coroutineContext를 반드시 구현(override)해야 합니다.
- 이렇게 클래스 자체가 CoroutineScope가 되면, 그 클래스 내부의 메서드(startOperation) 안에서는 CoroutineScope가 **this**로 이미 존재
- 이후 내부에서 호출되는 launch는 사실 this.launch를 호출하게 됨
    - 이때 this는 코루틴스코프인 MyActive. 즉 코루틴스코프가 launch를 호출하는 것이고 자연스럽게 가지고 있는 코루틴 컨텍스를 제공해서 launch를 사용하게 됨
 */
class MyActive: CoroutineScope{


    // SupervisorJob: 자식 코루틴이 실패하더라도 다른 자식 코루틴이나 부모 SupervisorJob 자신에게 영향을 주지 않습니다.
    // 실패가 위로 전파되지 않는 것이죠. "각자 자기 일은 스스로 책임지는" 방식
    // 결국 MyActive 내에서 실행되는 여러 코루틴(데이터 패치, 애니메이션 등)이 서로 독립적으로 동작
    // 물론 여전히 부모 -> 자식으로의 취소전파는 전달됨(activeJob.cancel() 이 호출되면 자식들은 모두 종료됨)
    private val activeJob = SupervisorJob()


    // MyActive 클래스는 CoroutineScope 인터페이스를 구현하므로, coroutineContext를 반드시 제공해야 함
    // active job + Dispatchers.Default를 사용함
    override val coroutineContext: CoroutineContext
        get() = activeJob + Dispatchers.Default

    fun startOperation(){
        // launch는 [activeJob + Dispatchers.Default]를 상속받는 새로운 Job을 만들고, 부모 코루틴 activeJob으로 설정함
        launch {
            println("Thread : [${Thread.currentThread().name}] 데이터 패치 시작")
            delay(1000)
            println("Thread : [${Thread.currentThread().name}] 데이터 패치 종료")
        }

        launch {
            println("Thread : [${Thread.currentThread().name}] 애니메이션 시작")
            delay(3000)
            println("Thread : [${Thread.currentThread().name}] 애니메이션 종료")
        }

    }

    fun destroy(){
        println("MyActive destroyed")
        // 자식 코루틴들에게 종료 요청을 보냄
        activeJob.cancel()
    }
}

fun main() : Unit = runBlocking {
    println("예제 시작")
    val active = MyActive()
    active.startOperation()

    delay(1500)
    active.destroy()

    println("예제 종료")

}