import java.util.concurrent.Semaphore
import java.util.concurrent.locks.ReentrantLock
import kotlin.concurrent.thread
import kotlin.concurrent.withLock
import kotlin.random.Random

// Capacidade máxima de cadeiras na sala de espera (a cadeira de corte é à parte)
const val N_CADEIRAS = 3
const val TOTAL_CLIENTES = 7

// Contador compartilhado de quantos clientes estão sentados na sala de espera
@Volatile
var clientesEsperando = 0

// Mutex (ReentrantLock): garante que apenas uma thread mexa em 'clientesEsperando' por vez
val mutex = ReentrantLock()

// Semáforo 'clientes': começa em 0 (nenhum cliente esperando).
// O barbeiro faz .acquire() para dormir; o cliente faz .release() para avisar que há cliente.
val semClientes = Semaphore(0)

// Semáforo 'barbeiro': começa em 0 (barbeiro ainda não chamou ninguém).
// O cliente faz .acquire() para esperar ser chamado; o barbeiro faz .release() para chamar.
val semBarbeiro = Semaphore(0)

fun cliente(idCliente: Int) {
    // 1. Entra na seção crítica para olhar a sala de espera com segurança
    mutex.withLock {
        if (clientesEsperando < N_CADEIRAS) {
            clientesEsperando++
            println("[Cliente $idCliente] Sentou na espera. Esperando agora: $clientesEsperando/$N_CADEIRAS")
            // Avisa que há mais um cliente (e acorda o barbeiro se ele estiver dormindo)
            semClientes.release()
        } else {
            println("[Cliente $idCliente] Sala cheia ($N_CADEIRAS/$N_CADEIRAS). Foi embora!")
            return
        }
    }

    // 2. Espera o barbeiro chamar para a cadeira de corte
    semBarbeiro.acquire()

    // 3. Recebe o corte (fora do mutex para não travar outros clientes)
    println("[Cliente $idCliente] Está tendo o cabelo cortado...")
    Thread.sleep(Random.nextLong(1000, 2000))
    println("[Cliente $idCliente] Corte finalizado e saiu da barbearia.")
}

fun barbeiro() {
    while (true) {
        // 1. Dorme se não houver clientes esperando (semClientes == 0)
        semClientes.acquire()

        // 2. Atualiza o contador da sala de espera com exclusão mútua
        mutex.withLock {
            clientesEsperando--
            println("[Barbeiro] Chamou 1 cliente. Vagas livres na espera: ${N_CADEIRAS - clientesEsperando}/$N_CADEIRAS")
            // Sinaliza ao cliente que ele pode ir para a cadeira de corte
            semBarbeiro.release()
        }

        // 3. Corta o cabelo (fora do mutex para não bloquear chegadas/saídas)
        println("[Barbeiro] Cortando cabelo...")
        Thread.sleep(Random.nextLong(1200, 2200))
        println("[Barbeiro] Terminou um corte.")
    }
}

fun main() {
    // Cria e inicia a thread do barbeiro (isDaemon = true encerra junto com o programa principal)
    thread(isDaemon = true) {
        barbeiro()
    }

    // Simula clientes chegando em intervalos variados
    val threadsClientes = mutableListOf<Thread>()
    for (i in 1..TOTAL_CLIENTES) {
        val t = thread {
            cliente(i)
        }
        threadsClientes.add(t)
        Thread.sleep(Random.nextLong(200, 800))
    }

    // Espera todos os clientes terminarem seu fluxo
    for (t in threadsClientes) {
        t.join()
    }

    Thread.sleep(2500)
    println("Simulação encerrada.")
}
