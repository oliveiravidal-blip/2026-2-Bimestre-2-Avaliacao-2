import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlin.random.Random

const val CAPACIDADE_BUFFER = 5
const val QUANTIDADE_PRODUTORES = 3
const val QUANTIDADE_CONSUMIDORES = 2
const val ITENS_POR_PRODUTOR = 5

// Valor especial que avisa ao consumidor que não haverá mais itens
const val FIM = -1

// Recurso compartilhado (fila FIFO)
val buffer = ArrayDeque<Int>()

// Garante que apenas uma corrotina por vez acesse o buffer
val mutex = Mutex()

// Conta as vagas livres: começa com todas disponíveis
val vagas = Semaphore(permits = CAPACIDADE_BUFFER)

// Conta os itens disponíveis: começa em zero (todas as permissões já adquiridas)
val itens = Semaphore(permits = CAPACIDADE_BUFFER, acquiredPermits = CAPACIDADE_BUFFER)

suspend fun inserir(item: Int, origem: String) {
    vagas.acquire() // suspende se o buffer estiver cheio

    mutex.withLock {
        buffer.addLast(item)
        val descricao = if (item == FIM) "o aviso de FIM" else "o item $item"
        println("$origem inseriu $descricao [buffer: ${buffer.size}/$CAPACIDADE_BUFFER]")
    }

    itens.release() // avisa que há um item disponível
}

suspend fun retirar(idConsumidor: Int): Int {
    itens.acquire() // suspende se o buffer estiver vazio

    val item = mutex.withLock {
        val retirado = buffer.removeFirst()
        val descricao = if (retirado == FIM) "o aviso de FIM" else "o item $retirado"
        println("Consumidor $idConsumidor retirou $descricao [buffer: ${buffer.size}/$CAPACIDADE_BUFFER]")
        retirado
    }

    vagas.release() // avisa que há uma vaga livre
    return item
}

suspend fun produtor(id: Int) {
    repeat(ITENS_POR_PRODUTOR) { indice ->
        delay(Random.nextLong(200, 600)) // tempo de produção
        val item = id * 100 + indice + 1 // ex.: 101, 102, 201...
        inserir(item, "Produtor $id")
    }
    println("Produtor $id terminou.")
}

suspend fun consumidor(id: Int) {
    while (true) {
        val item = retirar(id)
        if (item == FIM) break

        delay(Random.nextLong(500, 1200)) // tempo de consumo
        println("Consumidor $id terminou de consumir o item $item")
    }
    println("Consumidor $id encerrou.")
}

fun main() = runBlocking {
    println("Iniciando o Produtor e Consumidor!")

    coroutineScope {
        repeat(QUANTIDADE_CONSUMIDORES) { indice ->
            launch(Dispatchers.Default) { consumidor(indice + 1) }
        }

        val produtores = List(QUANTIDADE_PRODUTORES) { indice ->
            launch(Dispatchers.Default) { produtor(indice + 1) }
        }

        // Só depois que todos produzirem, envia um aviso de FIM por consumidor
        produtores.joinAll()
        repeat(QUANTIDADE_CONSUMIDORES) { inserir(FIM, "Principal") }
    }

    println("Todos os itens foram produzidos e consumidos!")
}
