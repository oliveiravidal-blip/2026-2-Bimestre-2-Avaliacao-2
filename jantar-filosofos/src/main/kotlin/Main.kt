import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

const val QUANTIDADE_FILOSOFOS = 5
const val RODADAS = 3

// Cada garfo possui um Mutex para controlar seu acesso.
val garfos = List(QUANTIDADE_FILOSOFOS) { Mutex() }

suspend fun pensar(id: Int) {
    println("Filósofo $id está pensando...")
    delay(Random.nextLong(500, 1500))
}

suspend fun comer(id: Int) {
    println("Filósofo $id está comendo!")
    delay(Random.nextLong(500, 1500))
}

suspend fun jantar(id: Int) {
    val garfoEsquerdo = id
    val garfoDireito = (id + 1) % QUANTIDADE_FILOSOFOS

    // Ordena os garfos para evitar deadlock.
    val primeiro = minOf(garfoEsquerdo, garfoDireito)
    val segundo = maxOf(garfoEsquerdo, garfoDireito)

    repeat(RODADAS) { rodada ->

        pensar(id)

        // Adquire os garfos na ordem estabelecida.
        garfos[primeiro].withLock {
            println("Filósofo $id pegou o garfo $primeiro")

            garfos[segundo].withLock {
                println("Filósofo $id pegou o garfo $segundo")

                comer(id)
            }

            println("Filósofo $id devolveu o garfo $segundo")
        }

        println("Filósofo $id devolveu o garfo $primeiro")
        println("Filósofo $id terminou a rodada ${rodada + 1}")
        println("--------------------------------")
    }

    println("Filósofo $id terminou de jantar!")
}

fun main() = runBlocking {

    println("Iniciando o jantar dos filósofos!")
    println("--------------------------------")

    coroutineScope {
        repeat(QUANTIDADE_FILOSOFOS) { id ->
            launch(Dispatchers.Default) {
                jantar(id)
            }
        }
    }

    println("--------------------------------")
    println("Todos os filósofos terminaram de jantar!")
}
