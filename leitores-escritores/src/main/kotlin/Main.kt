import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

// Controla a entrada dos leitores e escritores
val turnstile = Mutex()

// Controla o acesso ao recurso compartilhado
val roomEmpty = Mutex()

// Protege o contador de leitores
val readerMutex = Mutex()

// Quantidade de leitores atualmente lendo
var readers = 0

// Recurso compartilhado
var dados = 100

suspend fun leitor(id: Int) {
    // Entrada na área de controle
    turnstile.lock()

    readerMutex.lock()
    readers++

    // O primeiro leitor bloqueia os escritores
    if (readers == 1) {
        roomEmpty.lock()
    }

    readerMutex.unlock()
    turnstile.unlock()

    // Região de leitura
    println("Leitor $id está lendo: $dados")
    delay(1000)
    println("Leitor $id terminou de ler.")

    // Saída da região de leitura
    readerMutex.lock()
    readers--

    // O último leitor libera o recurso
    if (readers == 0) {
        roomEmpty.unlock()
    }

    readerMutex.unlock()
}

suspend fun escritor(id: Int) {
    // Impede que novos leitores ultrapassem o escritor
    turnstile.lock()

    // Espera todos os leitores terminarem
    roomEmpty.lock()

    turnstile.unlock()

    // Região de escrita
    println("Escritor $id está escrevendo...")

    dados += 10

    delay(2000)

    println("Escritor $id terminou. Novo valor: $dados")

    // Libera o recurso compartilhado
    roomEmpty.unlock()
}

fun main() = runBlocking {
    val tarefas = mutableListOf<Job>()

    // Criando leitores
    repeat(3) { id ->
        tarefas.add(
            launch {
                leitor(id + 1)
            }
        )
    }

    // Criando escritores
    repeat(2) { id ->
        tarefas.add(
            launch {
                escritor(id + 1)
            }
        )
    }

    // Espera todas as corrotinas terminarem
    tarefas.forEach { it.join() }

    println("Processamento finalizado!")
}
