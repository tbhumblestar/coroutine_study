package org.coroutine.Flow.BASE_3

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.fold
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.runBlocking
import java.time.LocalDateTime
import kotlin.random.Random

/*
데이터 모델 계층 : 단순하게 임시로 데이터 생성
로그 생성 계층 : 로그를 예시로 생성하는 역할을 수행
분석계층 : 들어오는 로그를 분석
main : 실행계층
 */
data class logEntry(
    val timestamp: LocalDateTime,
    val level: LogLevel,
    val service:String,
    val message:String,
    val metadata:Map<String,String> = emptyMap()
)

enum class LogLevel(val v:String){
    DEBUG("DEBUG"),
    INFO("INFO"),
    WARN("WARN"),
    ERROR("ERROR")
}

class LogStreamGenerator{
    private val services = listOf("auth","user","payment","notification")
    private val debugMessages = listOf("Connection estabilished","User logged in","Payment received")
    private val infoMessages = listOf("User registered","Item purchased")
    private val warnMessages = listOf("User not found","Item not found", "Retry Attempt")
    private val errorMessages = listOf("Invalid credentials","Insufficient funds", "Service unavailable")

    fun generateLogStream() : Flow<logEntry> = flow{
        repeat(500){
            delay(10)
            emit(createRandomLogEntry())
        }
    }

    private fun createRandomLogEntry() : logEntry{
        val level = LogLevel.entries[Random.nextInt(LogLevel.entries.size)]
        val service = services.random()
        val message = when(level){
            LogLevel.DEBUG -> debugMessages.random()
            LogLevel.INFO -> infoMessages.random()
            LogLevel.WARN -> warnMessages.random()
            LogLevel.ERROR -> errorMessages.random()
        }
        return logEntry(
            timestamp = LocalDateTime.now(),
            level = level,
            service = service,
            message = message,
        )
    }
}

class LogAnalysisService{
    fun formatLogEntries(logFlow : Flow<logEntry>) : Flow<String> = logFlow.map{ log ->
        "[${log.timestamp}] [${log.level.v}] [${log.service}] [${log.message}]"
    }

    fun filterErrorLogs(logFlow : Flow<logEntry>) : Flow<logEntry> = logFlow.filter { it.level == LogLevel.ERROR }

    suspend fun countLogsByService(logFlow:Flow<logEntry>) : Map<String, Int> = logFlow
        .fold(mutableMapOf<String,Int>()){count, log ->
            count[log.service] = (count[log.service] ?: 0) + 1
            count
    }
}
fun main() = runBlocking {
    val logAnalysis = LogAnalysisService()
    val logStreamGenerator = LogStreamGenerator()

    // shareIn : ColdStream -> HotStream으로 변경
    val logStream = logStreamGenerator.generateLogStream().shareIn(
        scope = CoroutineScope(Dispatchers.IO),
        replay = 100,
        started = SharingStarted.Eagerly
    )
    logAnalysis.formatLogEntries(logStream).take(100).collect { println(it) }

    logAnalysis.filterErrorLogs(logStream).take(5).collect { println(it) }
    val logList = logStreamGenerator.generateLogStream().toList()
    val serviceCount = logList.groupBy{it.service}.mapValues{it.value.size}
    println(serviceCount)
}