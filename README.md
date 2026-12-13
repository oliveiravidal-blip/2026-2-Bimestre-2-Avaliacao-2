# Atividade 2.2 - Problema clássicos de concorrência

## Informações gerais

- **Público-alvo**: estudantes da disciplina de **Sistemas Operacionais** do curso de [TADS](https://diatinf.ifrn.edu.br/cursos/tecnologia-em-analise-e-desenvolvimento-de-sistemas/) na [DIATINF](https://diatinf.ifrn.edu.br/).
- **Professor**: [L. A. Minora](https://github.com/leonardo-minora/).
- **Objetivo geral**: implementar solução em tecnologias diferentes os problemas clássicos de concorrência (jantar dos filósofos, produtor e consumidor, leitor e escritor, bardeiro)
👥​ O grupo de trabalho foi formado por: **Ana Leticia Vidal de Oliveira, Iago Vinícius Souza de Sales e Valentine Varela.**

---
## Exemplo em Kotlin

### jantar dos filósofos

### produtor e consumidor

### leitor e escritor

### bardeiro
Acompanhar o Problema do Barbeiro Dorminhoco em Kotlin é uma excelente forma de visualizar como várias tarefas (threads) executam ao mesmo tempo sem corromper os dados compartilhados.

Em Kotlin (rodando na JVM), utilizamos a função idiomática thread do pacote kotlin.concurrent para criar e iniciar threads do sistema operacional, a classe ReentrantLock com o bloco withLock (nosso mutex) e a classe Semaphore de java.util.concurrent (nosso semáforo) — sem precisar de bibliotecas externas.

#### Código Completo em Kotlin

```Kotlin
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

```

#### Explicação Passo a Passo (Para Quem Está Começando)

**O que é o bloco `thread { ... }?`**
É uma função da biblioteca padrão do Kotlin (kotlin.concurrent) que cria e já inicia (start = true por padrão) uma thread paralela. Aqui temos 1 thread para o barbeiro (marcada com isDaemon = true para encerrar automaticamente quando a função main terminar) e várias threads para os clientes chegando ao mesmo tempo.

**Por que usar `mutex.withLock { ... }?`**
A variável clientesEsperando é compartilhada entre várias threads (e marcada com @Volatile para garantir visibilidade imediata entre núcleos da CPU). O mutex.withLock funciona como uma chave de porta: ele adquire o bloqueio, executa o bloco e garante a liberação automática ao sair — inclusive se houver um return antecipado quando a sala estiver cheia.

**O que fazem `.acquire()` e `.release()` nos semáforos (Semaphore)?**

    .acquire() ("adquirir"): se o contador do semáforo for maior que 0, ele subtrai 1 e segue; se for 0, a thread pausa (dorme) até alguém chamar .release().

    .release() ("liberar"): aumenta o contador do semáforo em 1 e acorda uma thread que esteja aguardando nele, se houver.

**Por que `Thread.sleep(...)` fica FORA do mutex.withLock?**
O Thread.sleep simula o tempo de cortar cabelo (em milissegundos). Se ficasse dentro do withLock, nenhum outro cliente conseguiria sequer verificar se há vaga na sala de espera enquanto o corte acontece.


#### Como Testar e Observar o Comportamento

Salve o código como Barbeiro.kt.

Compile e execute no terminal com o compilador Kotlin:

```Bash

kotlinc Barbeiro.kt -include-runtime -d Barbeiro.jar
java -jar Barbeiro.jar

```

Como os intervalos de chegada e de corte usam Random.nextLong(...), cada execução gera uma ordem diferente.

Experimente mudar N_CADEIRAS = 1 ou diminuir o intervalo de chegada dos clientes (Random.nextLong(50, 200)) para forçar a sala a lotar e ver clientes indo embora.


---
## Equipes
