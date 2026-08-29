# Cotuba

O **Cotuba** é um gerador de ebooks via linha de comando (CLI) que converte arquivos em formato Markdown (`.md`) para os formatos **PDF** e **EPUB**. 

Ele é projetado para ser simples, rápido e executável em qualquer ambiente com o Java instalado.

O motor do Cotuba é um projeto Maven multi-módulo, e cada módulo Maven é também um módulo JPMS,
com o seu `module-info.java`. O desenho completo, com o grafo de dependências e a tabela de
`exports`, está no [Diagrama de Componentes](arquitetura/README.md#diagrama-de-componentes):

| Pasta | Módulo JPMS | O que carrega |
| :--- | :--- | :--- |
| [cotuba/cotuba-domain](cotuba/cotuba-domain) | `cotuba.domain` | O `Ebook`, os capítulos e os value objects |
| [cotuba/cotuba-plugin](cotuba/cotuba-plugin) | `cotuba.plugin` | A SPI de plugins: `AoFinalizarGeracao` e `AoRenderizarHtml` |
| [cotuba/cotuba-application](cotuba/cotuba-application) | `cotuba.application` | Portas de entrada e saída, DTOs e o serviço orquestrador |
| [cotuba/cotuba-md](cotuba/cotuba-md) | `cotuba.md` | Leitura dos `.md` e renderização em HTML (CommonMark) |
| [cotuba/cotuba-config](cotuba/cotuba-config) | `cotuba.config` | `cotuba.properties` e preparação da saída em disco |
| [cotuba/cotuba-pdf](cotuba/cotuba-pdf) | `cotuba.pdf` | Geração de PDF (iText) |
| [cotuba/cotuba-epub](cotuba/cotuba-epub) | `cotuba.epub` | Geração de EPUB (Epublib) |
| [cotuba/cotuba-html](cotuba/cotuba-html) | `cotuba.html` | Geração de site estático |
| [cotuba/cotuba-cli](cotuba/cotuba-cli) | `cotuba.cli` | Linha de comando, `Main` e o empacotamento final |

Os três primeiros são o hexágono, do mais interno para fora: o `cotuba.domain` não requer
nenhum outro módulo do Cotuba e não conhece nem CDI; a SPI vem em seguida; e o
`cotuba.application` fecha com as portas e o serviço. Nenhum adaptador exporta pacote algum.

Os plugins ([estatisticas/](estatisticas) e [tema-css/](tema-css)) ficam fora do reator: são
projetos independentes que declaram **um módulo só**, o `cotuba-plugin`, e se registram via
`provides`. O domínio chega até eles por `requires transitive`, porque a SPI expõe o `Ebook`
na assinatura — nada de serviço, portas ou CDI no caminho.

## 🛠 Tecnologias Utilizadas

* **Linguagem:** Java 25
* **Gerenciador de Dependências:** Maven, em projeto multi-módulo
* **Modularização:** JPMS — um `module-info.java` por módulo
* **Injeção de dependências:** CDI (Weld SE)
* **Empacotamento:** Maven Assembly Plugin (distribuição modular) e Maven Shade Plugin (*fat jar*), ambos só no módulo `cotuba-cli`
* **Bibliotecas Principais:**
  * **Apache Commons CLI:** Para o parsing dos argumentos de linha de comando.
  * **CommonMark:** Para o parsing e renderização dos arquivos Markdown.
  * **iTextPDF:** Para a geração do arquivo final em PDF.
  * **Epublib:** Para a geração do arquivo final em EPUB.

---

## ⚙️ Como compilar o projeto

Certifique-se de ter o Java 25 e o Maven instalados. O POM pai fica em `cotuba/`, e é dali que
sai o build do motor inteiro:

```bash
cd cotuba/
mvn clean install
```

O Maven resolve sozinho a ordem dos módulos (*Reactor Build Order*): primeiro o `cotuba-domain`,
depois a SPI e o caso de uso, então os adaptadores, e o `cotuba-cli` por último. O `install` publica os jars no repositório
local, o que os plugins precisam para compilar.

O módulo `cotuba-cli` produz três coisas em `cotuba/cotuba-cli/target/`:

| Artefato | Para que serve |
| :--- | :--- |
| `cotuba-cli-1.0-SNAPSHOT-dist.zip` | A **distribuição modular**: jars separados, scripts e a pasta de plugins |
| `cotuba-cli-1.0-SNAPSHOT-fat.jar` | O *fat jar* executável, com tudo fundido em um arquivo |
| `cotuba-cli-1.0-SNAPSHOT.jar` + `modules/` + `classpath/` | O artefato modular e as dependências, já separadas |

O `.jar` sem classificador é o artefato **principal**, e ele é modular — tem o seu
`module-info.class`. O fat jar é um extra.

Os plugins são projetos separados e se compilam um a um:

```bash
cd estatisticas/ && mvn clean package
cd ../tema-css/  && mvn clean package
```

---

## 🚀 Como usar

Depois da modularização o Cotuba tem **dois modos de execução**, e a diferença entre eles não é
cosmética:

| Modo | Chamada | Plugins |
| :--- | :--- | :--- |
| **Distribuição** (JPMS) | `./cotuba.sh` ou `cotuba.cmd`, do zip descompactado | sim |
| **Module-path** direto do build (JPMS) | `java @cotuba-modular.args` | sim |
| **Fat jar** (classpath) | `java -jar cotuba/cotuba-cli/target/cotuba-cli-1.0-SNAPSHOT-fat.jar` | não |

No fat jar tudo vira um único jar e a JVM ignora os `module-info.class` — as fronteiras entre os
módulos só valeram no compilador. É o modo mais simples de distribuir, e é o que os exemplos
abaixo usam.

No module-path cada jar continua sendo um módulo de verdade, com as fronteiras valendo também em
tempo de execução. É também o **único** modo em que os plugins funcionam: eles se registram por
`provides`, e essa diretiva só existe para a JVM quando o jar é carregado como módulo. Veja
[Rodando no module-path](#rodando-no-module-path-e-usando-os-plugins).

> Todos os comandos abaixo rodam **a partir da raiz do repositório**, depois de um
> `mvn clean install` dentro de `cotuba/`.

### Opções de Linha de Comando

| Opção | Argumento Longo | Descrição | Valor Padrão |
| :--- | :--- | :--- | :--- |
| `-d` | `--dir <arg>` | Diretório que contém os arquivos `.md`. | Diretório atual (`.`) |
| `-f` | `--format <arg>`| Formato de saída do ebook (`pdf` ou `epub`). | `pdf` |
| `-o` | `--output <arg>`| Nome do arquivo de saída do ebook gerado. | `book.{formato}` |
| `-v` | `--verbose` | Habilita o modo verboso para depuração/logs de erro. | Desativado |

### Livro de Exemplo

A pasta `apostila-design/` contém um livro de exemplo com 12 capítulos sobre **Software Design & System Design**, que cobre desde fundamentação teórica até implementação prática de padrões arquiteturais modernos.

Os arquivos Markdown são processados em ordem alfabética e convertidos em capítulos do ebook gerado.

### Exemplos de Uso

**1. Gerar um PDF (Comportamento Padrão)**
Se você apontar apenas o diretório, o Cotuba vai ler os arquivos Markdown e gerar um arquivo chamado `book.pdf` no diretório atual.

```bash
java -jar cotuba/cotuba-cli/target/cotuba-cli-1.0-SNAPSHOT-fat.jar -d apostila-design
```
*Equivalente a rodar explicitamente com a flag de formato:*
```bash
java -jar cotuba/cotuba-cli/target/cotuba-cli-1.0-SNAPSHOT-fat.jar -d apostila-design -f pdf
```

**2. Gerar um EPUB**
Para alterar o formato de saída para EPUB, utilize a flag `-f epub`. Isso irá gerar um arquivo `book.epub`.

```bash
java -jar cotuba/cotuba-cli/target/cotuba-cli-1.0-SNAPSHOT-fat.jar -d apostila-design -f epub
```

**3. Customizar o nome do arquivo de saída**
Você pode usar a flag `-o` para definir o nome exato e o caminho do arquivo gerado.

```bash
java -jar cotuba/cotuba-cli/target/cotuba-cli-1.0-SNAPSHOT-fat.jar -d apostila-design -o apostila-design.pdf
```

**4. A mesma geração, no module-path**
Os argumentos ficam todos no [cotuba-modular.args](cotuba-modular.args); os do Cotuba vêm depois.

```bash
java @cotuba-modular.args -d apostila-design -f epub -o apostila-design.epub
```

### Distribuindo: o zip modular

O `cotuba-cli-1.0-SNAPSHOT-dist.zip` é a forma de entregar o Cotuba sem abrir mão do JPMS.
Diferente do fat jar, aqui **nada é fundido**: cada jar continua sendo um módulo nomeado, com
o seu `module-info.class` intacto. É essa a diferença entre o `maven-assembly-plugin` e o
`maven-shade-plugin` — não é o plugin em si, é fundir ou não fundir.

Descompacte em qualquer lugar e rode:

```bash
unzip cotuba-cli-1.0-SNAPSHOT-dist.zip
cd cotuba-cli-1.0-SNAPSHOT
./cotuba.sh -d ../apostila-design -f epub -o apostila.epub     # Linux e macOS
cotuba.cmd  -d ..postila-design -f epub -o apostila.epub     # Windows
```

Dentro do zip:

```
cotuba-cli-1.0-SNAPSHOT/
├── modules/      33 jars — os nove módulos do Cotuba e as dependências modularizáveis
├── classpath/    15 jars — o Weld e o que ele arrasta, que não viram módulo
├── plugins/      onde você larga os jars de plugin
├── cotuba.args   os argumentos da JVM
├── cotuba.sh
└── cotuba.cmd
```

Para ativar um plugin **não é preciso editar nada**: copie o jar dele (e os das dependências
dele) para `plugins/`. O `cotuba.args` usa `--add-modules ALL-MODULE-PATH`, então todo jar do
module-path entra como módulo raiz — que é exatamente o que um plugin precisa, já que ninguém
faz `requires` dele.

```bash
cp .../estatisticas-1.0-SNAPSHOT.jar .../jsoup-1.21.2.jar .../tema-css-1.0-SNAPSHOT.jar plugins/
```

O motivo de o `--module-path` e o `-classpath` estarem nos scripts, e não no `cotuba.args`, é
que o separador de caminhos muda entre Windows (`;`) e Unix (`:`) — um único arquivo de
argumentos não serviria aos dois.

### Rodando no module-path direto do build

Mesma coisa que a distribuição, sem descompactar nada — útil enquanto se desenvolve. O build já
deixa quase tudo pronto; só falta montar a pasta `plugins/` na raiz do repositório:

```bash
mkdir plugins
cp estatisticas/target/estatisticas-1.0-SNAPSHOT.jar plugins/
cp estatisticas/target/modules/*.jar                 plugins/
cp tema-css/target/tema-css-1.0-SNAPSHOT.jar         plugins/
```

E rodar, da raiz do repositório:

```bash
java @cotuba-modular.args -d apostila-design -o book.pdf
```

O arquivo [cotuba-modular.args](cotuba-modular.args) guarda os argumentos da JVM — o
`--module-path`, o `-classpath` e as diretivas de abertura — para a chamada não virar uma linha
de doze flags. Cada uma delas tem um motivo, e os motivos dizem bastante sobre o estado do
ecossistema:

- **Nem toda dependência vira módulo.** O `kxml2` e o `xmlpull`, que o Epublib arrasta, têm um
  `META-INF/services` em formato próprio que impede a JVM até de *derivar* um nome de automatic
  module. Eles e o Weld ficam no `-classpath`, no módulo sem nome. Os automatic modules enxergam
  o módulo sem nome, então o Epublib continua achando o serializer dele.
- **O Weld não é modular.** Ele gera proxies de escopo *dentro* dos nossos pacotes, e essas
  classes precisam enxergar as classes dele. Como o Weld está no classpath, cada módulo do Cotuba
  precisa de um `--add-reads <módulo>=ALL-UNNAMED`. É o preço de usar um container de injeção
  anterior ao JPMS.
- **Os plugins entram como módulos raiz.** Ninguém faz `requires` deles — é justamente esse o
  ponto de um plugin —, então sem `--add-modules ALL-MODULE-PATH` a JVM não os resolveria e o
  `ServiceLoader` não acharia nada. Com essa flag a pasta `plugins/` pode até estar vazia.

Com os dois plugins no lugar, a geração passa pelo tema CSS e termina imprimindo o relatório de
estatísticas — sem nenhum arquivo `META-INF/services`, só com o `provides` de cada
`module-info.java`:

```
--- Estatísticas do ebook ---
Título...........: Software Design & System Design
Autor............: UNIPDS
Capítulos........: 12
Palavras.........: 15562
...
Arquivo gerado com sucesso: book.pdf
```

### Acentuação no console (Windows)

Se o console não estiver em UTF-8, todo texto acentuado que o Cotuba imprime sai quebrado —
`Estat�sticas`, `n�o`, `diret�rio`. Isso vale para as mensagens de erro, para o modo verboso e
para a saída de qualquer plugin: não é problema de nenhum deles em particular, e sim da
codificação do terminal.

Para resolver, rode a JVM com a saída padrão em UTF-8. São duas flags, uma para cada canal —
`stdout.encoding` cobre o `System.out` e `stderr.encoding` cobre as mensagens de erro (no
module-path essas duas flags já estão dentro do `cotuba-modular.args`):

```bash
java -Dstdout.encoding=UTF-8 -Dstderr.encoding=UTF-8 -jar cotuba/cotuba-cli/target/cotuba-cli-1.0-SNAPSHOT-fat.jar -d apostila-design -v
```

Os arquivos gerados (PDF, EPUB e HTML) são sempre gravados em UTF-8 e nunca são afetados por
isso: o problema é só de exibição no terminal.
