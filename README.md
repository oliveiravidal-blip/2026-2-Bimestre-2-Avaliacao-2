# Atividade 2.2 - Problema clássicos de concorrência

## Informações gerais

- **Público-alvo**: estudantes da disciplina de **Sistemas Operacionais** do curso de [TADS](https://diatinf.ifrn.edu.br/cursos/tecnologia-em-analise-e-desenvolvimento-de-sistemas/) na [DIATINF](https://diatinf.ifrn.edu.br/).
- **Professor**: [L. A. Minora](https://github.com/leonardo-minora/).
- **Objetivo geral**: implementar solução em tecnologias diferentes os problemas clássicos de concorrência (jantar dos filósofos, produtor e consumidor, leitor e escritor, bardeiro)
👥​ O grupo de trabalho foi formado por: **Ana Leticia Vidal de Oliveira, Iago Vinícius Souza de Sales e Valentine Varela.**

---
## Exemplo em Kotlin

### 🍽️ Jantar dos Filósofos

Implementação do problema clássico de concorrência **Jantar dos Filósofos**, utilizando Kotlin, Coroutines e Docker.

#### 📌 Sobre o projeto

O Jantar dos Filósofos é um problema clássico de programação concorrente que demonstra dificuldades relacionadas ao compartilhamento de recursos entre processos executados simultaneamente.

O cenário consiste em cinco filósofos sentados ao redor de uma mesa circular, com um garfo entre cada par de filósofos.

Cada filósofo alterna entre dois estados:

- **Pensando:** não utiliza nenhum recurso.
- **Comendo:** precisa adquirir os dois garfos adjacentes para conseguir comer.

O desafio é controlar o acesso aos garfos para evitar problemas de concorrência, principalmente o *deadlock*.

#### 🛠️ Tecnologias utilizadas

- **Kotlin 1.9.23:** linguagem utilizada na implementação.
- **Kotlin Coroutines 1.8.1:** execução concorrente utilizando corrotinas.
- **Kotlin Mutex:** sincronização e controle de acesso aos garfos.
- **Gradle 8.7:** gerenciamento de dependências e compilação.
- **JDK 17:** ambiente de desenvolvimento e compilação.
- **Docker:** conteinerização e execução da aplicação.

#### 📂 Estrutura do projeto

```text
jantar-filosofos/
├── src/
│   └── main/
│       └── kotlin/
│           └── Main.kt
├── build.gradle.kts
├── settings.gradle.kts
└── Dockerfile
```

#### ⚙️ Funcionamento do código

##### 1. Configurações iniciais

```kotlin
const val QUANTIDADE_FILOSOFOS = 5
const val RODADAS = 3

val garfos = List(QUANTIDADE_FILOSOFOS) { Mutex() }
```

São definidas duas constantes:

- `QUANTIDADE_FILOSOFOS`: quantidade de filósofos e garfos.
- `RODADAS`: quantidade de vezes que cada filósofo realizará o ciclo de pensamento e alimentação.

A lista `garfos` cria cinco objetos `Mutex`, cada um representando um garfo.

O `Mutex` permite que apenas uma corrotina por vez utilize determinado garfo.

##### 2. Pensar e comer

```kotlin
suspend fun pensar(id: Int) {
    println("Filósofo $id está pensando...")
    delay(Random.nextLong(500, 1500))
}

suspend fun comer(id: Int) {
    println("Filósofo $id está comendo!")
    delay(Random.nextLong(500, 1500))
}
```

As funções `pensar()` e `comer()` simulam as atividades dos filósofos.

A palavra-chave `suspend` indica que essas funções podem suspender a execução de uma corrotina sem bloquear a thread.

A função `delay()` introduz um intervalo aleatório entre 500 e 1500 milissegundos, simulando o tempo gasto em cada atividade.

##### 3. Aquisição dos garfos

```kotlin
suspend fun jantar(id: Int) {
    val garfoEsquerdo = id
    val garfoDireito = (id + 1) % QUANTIDADE_FILOSOFOS

    val primeiro = minOf(garfoEsquerdo, garfoDireito)
    val segundo = maxOf(garfoEsquerdo, garfoDireito)
}
```

Cada filósofo possui dois garfos adjacentes:

- `garfoEsquerdo`: identificador correspondente ao próprio filósofo.
- `garfoDireito`: próximo garfo da mesa.

O operador `%` (módulo) permite representar a organização circular da mesa. Assim, o último filósofo também consegue acessar o primeiro garfo.

As funções `minOf()` e `maxOf()` estabelecem uma ordem de aquisição dos recursos.

Todos os filósofos devem adquirir primeiro o garfo de menor identificador e depois o de maior identificador.

Essa estratégia é fundamental para evitar o deadlock.

##### 4. Sincronização com Mutex e withLock

```kotlin
garfos[primeiro].withLock {
    println("Filósofo $id pegou o garfo $primeiro")

    garfos[segundo].withLock {
        println("Filósofo $id pegou o garfo $segundo")

        comer(id)
    }

    println("Filósofo $id devolveu o garfo $segundo")
}

println("Filósofo $id devolveu o garfo $primeiro")
```

O método `withLock` controla a aquisição e liberação dos garfos.

Seu funcionamento consiste em:

1. Adquirir o bloqueio do primeiro garfo.
2. Adquirir o bloqueio do segundo garfo.
3. Executar a função `comer()`.
4. Liberar o segundo garfo ao sair do bloco.
5. Liberar o primeiro garfo ao sair do bloco.

Caso um garfo esteja ocupado, a corrotina que tentar adquiri-lo será suspensa até que ele seja liberado.

O `withLock` garante a liberação do recurso mesmo quando ocorre uma exceção ou cancelamento.

##### 5. Prevenção de Deadlock

O deadlock acontece quando duas ou mais tarefas ficam esperando indefinidamente por recursos que estão sendo utilizados umas pelas outras.

No problema dos filósofos, isso poderia acontecer caso todos adquirissem um garfo e aguardassem pelo segundo simultaneamente.

Para evitar esse cenário, o projeto utiliza uma estratégia de **ordenação global dos recursos**.

Todos os filósofos seguem a mesma regra: adquirir primeiro o garfo de menor identificador e depois o de maior identificador.

Essa estratégia elimina a possibilidade de espera circular, impedindo o deadlock.

##### 6. Execução das corrotinas

```kotlin
fun main() = runBlocking {

    println("Iniciando o jantar dos filósofos!")

    coroutineScope {
        repeat(QUANTIDADE_FILOSOFOS) { id ->
            launch(Dispatchers.Default) {
                jantar(id)
            }
        }
    }

    println("Todos os filósofos terminaram de jantar!")
}
```

A função `main()` utiliza `runBlocking` para criar um escopo de corrotinas e aguardar sua conclusão.

Dentro dela:

- `coroutineScope`: cria um escopo estruturado que aguarda todas as corrotinas filhas.
- `repeat()`: percorre a quantidade de filósofos.
- `launch()`: inicia uma nova corrotina para cada filósofo.
- `Dispatchers.Default`: utiliza um conjunto de threads para executar tarefas concorrentes.

Cada filósofo executa sua própria função `jantar()`, realizando três rodadas de pensamento e alimentação.

#### 🐳 Executando com Docker

O projeto utiliza um Dockerfile com **Multi-stage Build**, separando o ambiente de compilação do ambiente de execução.

##### Etapa 1: Construir a imagem

Na raiz do projeto, execute:

```bash
docker build -t jantar-filosofos .
```

Esse comando:

- Utiliza o Dockerfile para construir a imagem.
- Prepara o ambiente Gradle e JDK 17.
- Compila o projeto Kotlin.
- Gera a distribuição executável da aplicação.
- Prepara uma imagem final contendo somente o ambiente necessário para execução.

##### Etapa 2: Executar o contêiner

```bash
docker run --rm jantar-filosofos
```

O comando inicia a aplicação dentro de um contêiner Docker.

A opção `--rm` remove automaticamente o contêiner após o encerramento da execução.

#### 📦 Configuração do Gradle

O arquivo `build.gradle.kts` configura os plugins, as dependências e as ferramentas utilizadas no projeto.

Principais configurações:

- Plugin Kotlin JVM na versão 1.9.23.
- Plugin Application para facilitar a execução e distribuição.
- Dependência `kotlinx-coroutines-core` na versão 1.8.1.
- JDK Toolchain 17.
- Classe principal definida como `MainKt`.

O arquivo `settings.gradle.kts` define o nome do projeto:

```kotlin
rootProject.name = "jantar-filosofos"
```

#### 🎯 Conceitos de concorrência aplicados

| Conceito | Aplicação no projeto |
|---|---|
| Corrotinas | Execução concorrente dos filósofos. |
| Mutex | Controle de acesso aos garfos. |
| Suspensão | `delay()` e espera por recursos ocupados. |
| Sincronização | Aquisição e liberação dos garfos. |
| Deadlock | Prevenido pela ordenação dos recursos. |
| Concorrência | Filósofos executando suas atividades simultaneamente. |

#### 📚 Referências

- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [Kotlin Mutex](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines.sync/-mutex/)
- [Gradle Documentation](https://docs.gradle.org/current/userguide/userguide.html)
- [Docker Documentation](https://docs.docker.com/)

---


### 🏭 Produtor e Consumidor

Implementação do problema clássico de concorrência **Produtor e Consumidor**, utilizando **Kotlin, Coroutines e Docker**.

## 📌 Sobre o projeto

O problema do Produtor e Consumidor envolve tarefas que compartilham um **buffer de tamanho limitado**:

- **Produtores:** geram itens e os colocam no buffer.
- **Consumidores:** retiram itens do buffer e os processam.

O desafio é sincronizar o acesso para que:

- o produtor não insira itens quando o buffer estiver **cheio**;
- o consumidor não retire itens quando o buffer estiver **vazio**;
- duas tarefas não alterem o buffer ao mesmo tempo (**condição de corrida**).

## 🛠️ Tecnologias utilizadas

- **Kotlin 1.9.23:** linguagem utilizada na implementação.
- **Kotlin Coroutines 1.8.1:** execução concorrente utilizando corrotinas.
- **Mutex e Semaphore:** exclusão mútua e controle de vagas e itens.
- **Gradle 8.7:** gerenciamento de dependências e compilação.
- **JDK 17:** ambiente de compilação e execução.
- **Docker:** conteinerização da aplicação.

## 📂 Estrutura do projeto

```text
produtor-consumidor/
├── src/
│   └── main/
│       └── kotlin/
│           └── Main.kt
├── build.gradle.kts
├── settings.gradle.kts
└── Dockerfile
```

## ⚙️ Funcionamento do código

### 1. Configurações iniciais

```kotlin
const val CAPACIDADE_BUFFER = 5
const val QUANTIDADE_PRODUTORES = 3
const val QUANTIDADE_CONSUMIDORES = 2
const val ITENS_POR_PRODUTOR = 5
const val FIM = -1
```

São 3 produtores, cada um gerando 5 itens (15 no total), 2 consumidores e um buffer com 5 posições. `FIM` é um valor especial que indica o encerramento.

### 2. Recursos compartilhados e sincronização

```kotlin
val buffer = ArrayDeque<Int>()
val mutex = Mutex()
val vagas = Semaphore(permits = CAPACIDADE_BUFFER)
val itens = Semaphore(permits = CAPACIDADE_BUFFER, acquiredPermits = CAPACIDADE_BUFFER)
```

- `buffer`: fila em que o primeiro item a entrar é o primeiro a sair (FIFO).
- `mutex`: permite que apenas uma corrotina por vez altere o buffer.
- `vagas`: conta as posições livres. Começa em 5.
- `itens`: conta os itens disponíveis. Começa em 0.

### 3. Inserção no buffer

```kotlin
vagas.acquire()
mutex.withLock { buffer.addLast(item) }
itens.release()
```

O produtor reserva uma vaga, insere o item com exclusão mútua e avisa que há um item disponível. Se o buffer estiver cheio, a corrotina é **suspensa** até surgir uma vaga.

### 4. Retirada do buffer

```kotlin
itens.acquire()
val item = mutex.withLock { buffer.removeFirst() }
vagas.release()
```

O consumidor aguarda um item, retira-o com exclusão mútua e libera uma vaga. Se o buffer estiver vazio, a corrotina é suspensa até que algo seja produzido.

A espera pelos semáforos acontece **fora** do mutex. Caso contrário, um produtor esperando vaga poderia segurar o mutex e impedir o consumidor de liberar espaço, causando **deadlock**.

### 5. Encerramento

```kotlin
produtores.joinAll()
repeat(QUANTIDADE_CONSUMIDORES) { inserir(FIM, "Principal") }
```

Depois que todos os produtores terminam, o programa insere um aviso `FIM` para cada consumidor. Como o buffer é FIFO, os avisos só são lidos depois de todos os itens.

## 🐳 Executando com Docker

O `Dockerfile` usa **Multi-stage Build**, separando a compilação da execução.

Dentro da pasta `produtor-consumidor`, construa a imagem:

```bash
docker build -t produtor-consumidor .
```

Depois, execute o contêiner:

```bash
docker run --rm produtor-consumidor
```

A opção `--rm` remove o contêiner após o encerramento.

## 🖥️ Exemplo de saída

Trecho de uma execução (a ordem muda a cada vez, pois os tempos são aleatórios):

```text
Produtor 1 inseriu o item 103 [buffer: 5/5]
Consumidor 1 terminou de consumir o item 101
Consumidor 1 retirou o item 102 [buffer: 4/5]
Produtor 1 inseriu o item 104 [buffer: 5/5]
```

Os produtores são mais rápidos que os consumidores, por isso o buffer chega a encher.

## 🎯 Conceitos de concorrência aplicados

| Conceito | Aplicação no projeto |
|---|---|
| Corrotinas | Execução concorrente de produtores e consumidores. |
| Mutex | Acesso exclusivo ao buffer. |
| Semáforos | Controle de vagas livres e itens disponíveis. |
| Suspensão | Espera com o buffer cheio ou vazio. |
| Buffer limitado | Comunicação entre quem produz e quem consome. |
| Encerramento | Aviso `FIM` para cada consumidor. |

## 📚 Referências

- [Kotlin Coroutines](https://kotlinlang.org/docs/coroutines-overview.html)
- [Kotlin Mutex](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines.sync/-mutex/)
- [Kotlin Semaphore](https://kotlinlang.org/api/kotlinx.coroutines/kotlinx-coroutines-core/kotlinx.coroutines.sync/-semaphore/)
- [Docker Documentation](https://docs.docker.com/)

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
