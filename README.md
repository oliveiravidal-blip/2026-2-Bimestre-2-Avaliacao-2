# Atividade 2.2 - Problema clássicos de concorrência

## Informações gerais

- **Público-alvo**: estudantes da disciplina de **Sistemas Operacionais** do curso de [TADS](https://diatinf.ifrn.edu.br/cursos/tecnologia-em-analise-e-desenvolvimento-de-sistemas/) na [DIATINF](https://diatinf.ifrn.edu.br/).
- **Professor**: [L. A. Minora](https://github.com/leonardo-minora/).
- **Objetivo geral**: implementar solução em tecnologias diferentes os problemas clássicos de concorrência (jantar dos filósofos, produtor e consumidor, leitor e escritor, bardeiro)
- 👥​ O grupo de trabalho foi formado por: **Ana Leticia Vidal de Oliveira, Iago Vinícius Souza de Sales e Valentine Varela.**

---

## Introdução
A programação concorrente é um dos pilares fundamentais da disciplina de Sistemas Operacionais, permitindo que múltiplos fluxos de execução compartilhem recursos computacionais de forma eficiente. Contudo, o acesso simultâneo a dados e dispositivos compartilhados introduz desafios críticos de sincronização, como condições de corrida (race conditions), impasses (deadlocks) e inanição (starvation).

Este repositório reúne soluções práticas desenvolvidas em Kotlin para quatro problemas clássicos da literatura de computação concorrente: Jantar dos Filósofos, Produtor e Consumidor, Leitor e Escritor e Barbeiro Dorminhoco. Ao longo das implementações, são exploradas duas abordagens distintas e complementares no ecossistema Kotlin/JVM:

    Concorrência estruturada e não bloqueante: utilizando Kotlin Coroutines (kotlinx.coroutines), primitivas de suspensão (Mutex e Semaphore) e conteinerização com Docker para garantir portabilidade e isolamento de ambiente.

    Concorrência clássica baseada em threads do sistema operacional: utilizando a API kotlin.concurrent.thread integrada às primitivas tradicionais da JVM (ReentrantLock e java.util.concurrent.Semaphore).

Por meio desses exemplos, busca-se demonstrar como diferentes mecanismos de exclusão mútua e sinalização asseguram a integridade dos dados e a coordenação segura entre tarefas concorrentes.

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

#### 📖 Leitor e Escritor

Implementação do problema clássico de concorrência Leitor e Escritor, utilizando Kotlin, Coroutines e Docker.

#### 📌 Sobre o projeto

O problema do Leitor e Escritor (Readers-Writers Problem) trata do controle de acesso simultâneo a um mesmo recurso compartilhado (como um banco de dados ou variável em memória) por dois tipos de tarefas concorrentes:

    Leitores (Readers): apenas consultam os dados compartilhados, sem alterá-los.

    Escritores (Writers): modificam o conteúdo do recurso compartilhado.

O desafio é sincronizar o acesso para garantir que:

    múltiplos leitores possam ler os dados simultaneamente;

    apenas um escritor altere os dados por vez, com acesso exclusivo (sem leitores ou outros escritores ativos);

    escritores que já estejam aguardando não sofram inanição (starvation) devido à chegada contínua de novos leitores.

#### 🛠️ Tecnologias utilizadas

    Kotlin 1.9.23: linguagem utilizada na implementação.

    Kotlin Coroutines 1.8.1: execução concorrente utilizando corrotinas.

    Kotlin Mutex: exclusão mútua e controle de acesso ao recurso compartilhado.

    Gradle 8.7: gerenciamento de dependências e compilação.

    JDK 17: ambiente de desenvolvimento e compilação.

    Docker: conteinerização e execução da aplicação.

#### 📂 Estrutura do Projeto

```
leitores-escritores/
├── src/
│   └── main/
│       └── kotlin/
│           └── Main.kt
├── build.gradle.kts
├── settings.gradle.kts
└── Dockerfile
```
#### ⚙️ Funcionamento do código
1. Recursos compartilhados e sincronização
   
```Kotlin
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

São definidos três mecanismos de bloqueio `(Mutex)` e duas variáveis compartilhadas:

    1. turnstile (catraca)`: controla a ordem de passagem de leitores e escritores, impedindo que novos leitores ultrapassem um escritor que já está na fila.

    2. roomEmpty`: garante exclusividade de acesso à região crítica quando há um escritor ativo.

    3. readerMutex: protege o contador readers contra condições de corrida quando vários leitores entram ou saem ao mesmo tempo.

    4. readers: contabiliza quantos leitores estão acessando o recurso naquele instante.

    5. dados: representa o estado compartilhado que será lido e atualizado.

2. Controle de entrada e saída dos leitores

```Kotlin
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
````

A função leitor() coordena a leitura compartilhada em três etapas:

    Protocolo de entrada: o leitor passa pela catraca (turnstile) e incrementa readers protegido por readerMutex. Se for o primeiro leitor (readers == 1), ele adquire roomEmpty, bloqueando a entrada de escritores. Em seguida, libera ambos os bloqueios para que outros leitores também possam entrar.

    Região de leitura: fora de qualquer Mutex, o leitor consulta dados e suspende a corrotina por 1000 ms com delay(), permitindo que vários leitores executem essa etapa em paralelo.

    Protocolo de saída: ao concluir a leitura, decrementa readers com exclusão mútua. Se for o último leitor (readers == 0), libera roomEmpty, permitindo que escritores aguardando assumam o recurso.

    3. Acesso exclusivo dos escritores
    
```Kotlin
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
```
A função escritor() garante a integridade das alterações no recurso compartilhado:

    Bloqueio de passagem: ao adquirir turnstile, o escritor fecha a catraca para novos leitores que chegarem depois dele.

    Espera pela sala vazia: solicita roomEmpty.lock(), ficando suspenso até que todos os leitores que já estavam na sala terminem ou que outro escritor finalize seu trabalho. Após obter o acesso, libera turnstile.

    Região de escrita e liberação: incrementa dados em 10, simula o tempo de escrita com delay(2000) e libera roomEmpty ao final.
    
    4. Execução das corrotinas
```Kotlin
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
```

A função main() utiliza runBlocking para coordenar o ciclo de vida das tarefas concorrentes:

    repeat(3) e repeat(2): disparam 3 corrotinas de leitura e 2 de escrita.

    launch: inicia cada corrotina de forma assíncrona e retorna um objeto Job.

    tarefas.forEach { it.join() }: suspende a corrotina principal até que todos os leitores e escritores tenham concluído sua execução.

🐳 Executando com Docker

O Dockerfile utiliza Multi-stage Build, separando a etapa de compilação da imagem final de execução.

Etapa 1: Construir a imagem

Na raiz do projeto leitores-escritores, execute:
```Bash

docker build -t leitores-escritores .
```

Etapa 2: Executar o contêiner
```Bash

docker run --rm leitores-escritores
```

A opção --rm remove automaticamente o contêiner após o término da execução.


🖥️ Exemplo de saída

Trecho de uma execução (a ordem pode variar conforme o escalonamento das corrotinas):

```
Leitor 1 está lendo: 100
Leitor 2 está lendo: 100
Leitor 3 está lendo: 100
Leitor 1 terminou de ler.
Leitor 2 terminou de ler.
Leitor 3 terminou de ler.
Escritor 1 está escrevendo...
Escritor 1 terminou. Novo valor: 110
Escritor 2 está escrevendo...
Escritor 2 terminou. Novo valor: 120
Processamento finalizado!
```

Como o valor inicial de dados é 100 e cada um dos 2 escritores soma 10 de forma exclusiva, o resultado final é sempre 120, sem perda de atualizações.


#### 🏭 Produtor e Consumidor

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

```produtor-consumidor/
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

### Problema do Leitor e Escritor — Kotlin

#### Sobre o projeto

Este projeto implementa o clássico problema de concorrência **Leitor e Escritor (Readers-Writers Problem)** utilizando Kotlin e corrotinas.

O objetivo é demonstrar como controlar o acesso simultâneo a um recurso compartilhado, permitindo que vários leitores acessem os dados ao mesmo tempo, enquanto os escritores precisam de acesso exclusivo.

A implementação utiliza a biblioteca `kotlinx.coroutines` e mecanismos de sincronização com `Mutex`, sem a necessidade de criar threads manualmente.

#### Tecnologias utilizadas

- **Kotlin 1.9.23:** linguagem de programação utilizada.
- **Kotlin Coroutines 1.8.1:** biblioteca para execução concorrente com corrotinas.
- **Gradle 8.7:** ferramenta de gerenciamento de dependências e construção do projeto.
- **JDK 17:** ambiente de execução Java.
- **Docker:** utilizado para construir e executar a aplicação em um container.

#### Estrutura do projeto

```text
leitores-escritores/
├── src/
│   └── main/
│       └── kotlin/
│           └── Main.kt
├── build.gradle.kts
├── settings.gradle.kts
└── Dockerfile
```

#### Entendendo o problema

O problema do leitor e escritor consiste em controlar o acesso de diferentes processos a um mesmo recurso compartilhado.

Existem dois tipos de processos:

- **Leitores (Readers):** podem consultar os dados simultaneamente, pois não realizam modificações.
- **Escritores (Writers):** precisam de acesso exclusivo, pois modificam os dados compartilhados.

##### Regras de sincronização

1. Vários leitores podem acessar o recurso simultaneamente.
2. Apenas um escritor pode acessar o recurso por vez.
3. Enquanto um escritor estiver modificando os dados, nenhum leitor ou outro escritor poderá acessar o recurso.
4. Um escritor que já esteja aguardando acesso não deve ser ultrapassado por novos leitores.

#### Implementação

##### Variáveis compartilhadas

O projeto utiliza três objetos `Mutex` e duas variáveis compartilhadas:

| Variável | Função |
|---|---|
| `turnstile` | Controla a entrada de leitores e escritores, impedindo que novos leitores ultrapassem escritores que já estão aguardando. |
| `roomEmpty` | Controla o acesso ao recurso compartilhado, garantindo exclusividade para escritores. |
| `readerMutex` | Protege o contador de leitores contra condições de corrida. |
| `readers` | Armazena a quantidade de leitores que estão acessando o recurso. |
| `dados` | Representa o recurso compartilhado que pode ser consultado e modificado. |

##### Funcionamento dos leitores

A função `leitor()` representa um processo que deseja consultar os dados.

Seu funcionamento acontece nas seguintes etapas:

1. Adquire o `turnstile` para controlar a entrada.
2. Adquire o `readerMutex` e incrementa o contador `readers`.
3. Verifica se é o primeiro leitor. Caso seja, adquire o `roomEmpty`, impedindo a entrada de escritores.
4. Libera o `readerMutex` e o `turnstile`.
5. Realiza a leitura dos dados compartilhados.
6. Após terminar, adquire novamente o `readerMutex` e decrementa `readers`.
7. Verifica se é o último leitor. Caso seja, libera o `roomEmpty`.
8. Libera o `readerMutex`.

O primeiro leitor bloqueia o acesso dos escritores, enquanto o último leitor libera esse acesso.

Dessa maneira, vários leitores conseguem consultar os dados simultaneamente.

##### Funcionamento dos escritores

A função `escritor()` representa um processo que deseja modificar os dados compartilhados.

Seu funcionamento acontece nas seguintes etapas:

1. Adquire o `turnstile`, impedindo que novos leitores ultrapassem o escritor.
2. Solicita acesso ao `roomEmpty`.
3. Aguarda até que todos os leitores terminem e que nenhum outro escritor esteja utilizando o recurso.
4. Libera o `turnstile`.
5. Realiza a modificação dos dados compartilhados.
6. Libera o `roomEmpty`, permitindo que outros processos acessem o recurso.

Dessa maneira, apenas um escritor consegue modificar os dados por vez.

##### Mecanismos de sincronização

O projeto utiliza os seguintes mecanismos:

| Mecanismo | Descrição |
|---|---|
| `Mutex` | Garante exclusão mútua, permitindo que apenas uma corrotina adquira determinado bloqueio por vez. |
| `lock()` | Solicita a aquisição de um Mutex. Caso esteja ocupado, suspende a corrotina até que esteja disponível. |
| `unlock()` | Libera o Mutex para permitir que outra corrotina o adquira. |
| `delay()` | Suspende temporariamente a corrotina sem bloquear a thread, simulando o tempo de leitura e escrita. |
| `launch` | Cria e inicia uma nova corrotina. |
| `join()` | Aguarda a conclusão de uma corrotina. |

##### Função main

A função `main()` utiliza `runBlocking` para iniciar e aguardar a execução das corrotinas.

São criados:

- 3 leitores, utilizando `repeat(3)`.
- 2 escritores, utilizando `repeat(2)`.

Cada processo é executado através de `launch` e seu respectivo `Job` é armazenado em uma lista.

Ao final, o programa percorre a lista de tarefas utilizando `join()`, garantindo que todas as corrotinas terminem antes do encerramento da aplicação.

#### Executando o projeto

##### Pré-requisitos

- Docker instalado.
- Git (opcional, para clonar o repositório).

##### Construindo a imagem

Na raiz do projeto, execute:

```bash
docker build -t leitores-escritores .
```

##### Executando o container

```bash
docker run --rm leitores-escritores
```

#### Exemplo de execução

Uma possível saída do programa:

```text
Leitor 1 está lendo: 100
Leitor 2 está lendo: 100
Leitor 3 está lendo: 100

Leitor 1 terminou de ler.
Leitor 2 terminou de ler.
Leitor 3 terminou de ler.

Escritor 1 está escrevendo...
Escritor 1 terminou. Novo valor: 110

Escritor 2 está escrevendo...
Escritor 2 terminou. Novo valor: 120

Processamento finalizado!
```

A ordem das mensagens pode variar conforme o escalonamento das corrotinas.

O valor inicial dos dados é `100`. Cada escritor adiciona `10` ao valor compartilhado. Portanto, após os dois escritores, o valor final será `120`.

#### Código-fonte

O arquivo `src/main/kotlin/Main.kt` contém toda a implementação do problema.

```kotlin
import kotlinx.coroutines.*
import kotlinx.coroutines.sync.Mutex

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

    // Aguarda todas as corrotinas terminarem
    tarefas.forEach { it.join() }

    println("Processamento finalizado!")
}
```

##### Explicação do código

O código está dividido em três partes principais:

1. **Variáveis e Mutex:** definem o recurso compartilhado e os mecanismos de sincronização.
2. **Função `leitor()` e `escritor()`:** implementam as regras de acesso ao recurso.
3. **Função `main()`:** cria e executa as corrotinas utilizando `launch` e aguarda sua conclusão com `join()`.

O `delay(1000)` simula um segundo de leitura, enquanto `delay(2000)` simula dois segundos de escrita.



#### Conclusão

O projeto demonstra a aplicação de conceitos fundamentais de programação concorrente, como corrotinas, exclusão mútua, sincronização e controle de acesso a recursos compartilhados.

A implementação permite compreender como diferentes processos podem trabalhar simultaneamente sem comprometer a integridade dos dados.

Além disso, demonstra como utilizar Kotlin Coroutines para desenvolver aplicações concorrentes sem precisar gerenciar threads manualmente.

### Barbeiro Dorminhoco

link: https://drive.google.com/file/d/1dQYyPma4EULDuGPcqg3tHRP05XWKJ2uc/view?usp=sharing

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
## Conclusão

A implementação dos quatro problemas clássicos de concorrência em Kotlin permitiu consolidar, na prática, os conceitos teóricos de sincronização de processos, exclusão mútua e gerenciamento de recursos compartilhados estudados em Sistemas Operacionais.

Cada cenário evidenciou estratégias específicas para evitar falhas de concorrência: a ordenação global de recursos no Jantar dos Filósofos eliminou a espera circular e preveniu deadlocks; a combinação de mutexes e semáforos contadores garantiu o controle seguro de capacidade tanto no buffer limitado do Produtor e Consumidor quanto na sala de espera do Barbeiro Dorminhoco; e o padrão de catraca (turnstile) no Leitor e Escritor equilibrou leituras simultâneas sem penalizar escritores com starvation.

Além disso, o contraste entre threads tradicionais da JVM e Kotlin Coroutines demonstrou como a suspensão cooperativa (suspend e delay) reduz o custo de bloqueio de threads, mantendo a necessidade de disciplina rigorosa ao manipular estados compartilhados. Como resultado, o projeto oferece uma base sólida e reproduzível — potencializada pelo uso do Docker — para compreender e projetar sistemas concorrentes seguros e eficientes.
