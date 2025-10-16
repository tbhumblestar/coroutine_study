package org.coroutine.Flow.BASE_2

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.asFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.flatMapConcat
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.runBlocking
import java.time.LocalDateTime
import kotlin.system.measureTimeMillis

/*
DB조회용 예시케이스
 */

data class User(
    val id: Long,
    val userName: String,
    val email: String,
    val createdAt : LocalDateTime = LocalDateTime.now()
)

data class UserDTO(
    val id: Long,
    val userName: String,
    val email: String,
)

// Producer : 생성자
class UserRepository{
    private val users = (1..1000).map {
        User(
            id = it.toLong(),
            userName = "user$it",
            email = "user$it@example.com"
        )
    }

    suspend fun getUserByPage(pageSize:Int = 100) : Flow<List<User>>  = flow{
        val totalPages = (users.size+ pageSize - 1) / pageSize

        for (page in 0 until totalPages){
            delay(100)
            val startIdx = page * pageSize
            val endIdx = minOf(startIdx + pageSize, users.size)
            // 해당 부분에는 실제 DB 조회하여 값을 emit 하면 된다.
            emit(users.subList(startIdx, endIdx))
            println("페이지 $page 로드됨 (${endIdx - startIdx})개 레코드")
        }
    }

    suspend fun findById(id:Long) : User?{
        delay(50)
        return users.find { it.id == id }
    }
}

// processor : 중간 데이터를 받아서 가공하는 역할
class UserService(private val repository: UserRepository) {
    suspend fun getAllusersAsDTO() : Flow<UserDTO> = repository.getUserByPage()
        .onEach { println("페이징 처리하면서 가져오는 중") }
        // flatMapConcat : 엄격한 순서보장
        // 앞선 flow에 관한 작업이 모두 마무리되어야 그다음이 진행된다.
        // 만약 FlatMapMerge를 사용하면, 도착하는 페이지들을 모두 열고 순서보장없이 그냥 최대한 빠르게 쏟아낸다.
        .flatMapConcat { it.asFlow() } // 들어오는 리스트를 개별 사용자로 펼쳐준다
        .map{user ->
            delay(5)
            UserDTO(
                id = user.id,
                userName = user.userName,
                email = user.email
            )
        }.flowOn(Dispatchers.Default)
}

// subscriber : 데이터를 받는 역할
fun main () = runBlocking {
    val service = UserService(UserRepository())
    println("전체 유저 DTO 변환 시작")

    var count = 0
    val time = measureTimeMillis {
        // buffer : 성능 최적화를 위한 부분. 생산속도가 소비속도 보다 빨라도 최대 50개까지 저장할 수 있게 해줌
        service.getAllusersAsDTO().buffer(50).collect{
            count ++
            if (count % 100 == 0){
                println("$count 사용자 처리 완료")
            }
            delay(2)
        }
    }

    println("총 유저 처리 시간 소요 시간 ${time} ms")

}