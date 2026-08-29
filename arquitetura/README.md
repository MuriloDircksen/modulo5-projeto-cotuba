# Arquitetura Cotubify

O Cotubify é uma plataforma de autopublicação de e-books. Autores conectam um repositório Git com os originais em Markdown e a plataforma se encarrega de gerar os arquivos em PDF e EPUB, publicá-los em uma loja online e cuidar da venda. Leitores navegam pelo catálogo, compram e baixam os títulos.

Os diagramas abaixo seguem o [C4 Model](https://c4model.com/): o primeiro mostra as fronteiras do sistema e com quem ele conversa; o segundo abre a plataforma e mostra as peças que a compõem; o terceiro abre o motor do Cotuba e mostra os módulos em que ele foi quebrado.

> Os diagramas usam a notação do C4 desenhada com `flowchart` do Mermaid. O modo `C4Context`/`C4Container` nativo ainda é experimental e posiciona caixas e rótulos em grade fixa, o que faz os textos se sobreporem. O `flowchart` reserva espaço para cada rótulo de seta, então o desenho sai legível.

**Legenda das cores**

| Cor | Significado |
| --- | --- |
| Azul escuro | Pessoa (ator externo) |
| Azul médio | O sistema em foco (nível 1) ou um container dele (nível 2) |
| Azul claro | Componente interno de um container (nível 3) |
| Cinza | Sistema externo, fora do nosso controle |

## Diagrama de Contexto

Nível 1. Quem usa o Cotubify e de quais sistemas de terceiros ele depende, sem olhar para dentro.

```mermaid
flowchart TB
    autor("<b>Autor</b><br/><i>[Pessoa]</i><br/>Escreve livros em Markdown e versiona<br/>os originais em um repositório Git")
    leitor("<b>Leitor</b><br/><i>[Pessoa]</i><br/>Navega pelo catálogo,<br/>compra e baixa e-books")

    cotubify["<b>Plataforma Cotubify</b><br/><i>[Sistema]</i><br/>Publica, distribui e vende e-books<br/>gerados a partir de originais em Markdown"]

    git["<b>Provedor Git Externo</b><br/><i>[Sistema Externo]</i><br/>GitHub ou GitLab. Hospeda os repositórios<br/>com os originais dos livros"]
    pagamento["<b>Gateway de Pagamento</b><br/><i>[Sistema Externo]</i><br/>Processa cobranças em<br/>Pix e cartão de crédito"]
    email["<b>Sistema de E-mail Externo</b><br/><i>[Sistema Externo]</i><br/>Entrega recibos, avisos<br/>e notificações"]

    autor -->|"Conecta o repositório, configura seus livros,<br/>acompanha vendas e solicita saques"| cotubify
    leitor -->|"Navega pelo catálogo,<br/>compra e baixa e-books"| cotubify

    cotubify -->|"Clona os repositórios com<br/>os originais em Markdown"| git
    cotubify -->|"Envia dados de cobrança e recebe<br/>a confirmação do pagamento"| pagamento
    cotubify -->|"Solicita o envio de recibos<br/>e notificações"| email

    email -.->|"Entrega recibos de<br/>compra e avisos"| leitor
    email -.->|"Entrega notificações de<br/>venda e de saque"| autor

    classDef pessoa fill:#08427B,stroke:#052E56,color:#FFFFFF
    classDef sistema fill:#1168BD,stroke:#0B4884,color:#FFFFFF
    classDef externo fill:#999999,stroke:#6B6B6B,color:#FFFFFF

    class autor,leitor pessoa
    class cotubify sistema
    class git,pagamento,email externo
```

## Diagrama de Container

Nível 2. Um "zoom" para dentro da Plataforma Cotubify, mostrando as unidades executáveis, as tecnologias de cada uma e os protocolos usados na comunicação.

```mermaid
flowchart TB
    autor("<b>Autor</b><br/><i>[Pessoa]</i><br/>Escreve livros em Markdown e versiona<br/>os originais em um repositório Git")
    leitor("<b>Leitor</b><br/><i>[Pessoa]</i><br/>Navega pelo catálogo,<br/>compra e baixa e-books")

    subgraph cotubify["Plataforma Cotubify"]
        web["<b>Aplicação Web Frontend</b><br/><i>[Container: JavaScript, SPA]</i><br/>Interface que autores e leitores<br/>acessam pelo navegador"]
        api["<b>API Principal</b><br/><i>[Container: Java, Spring Boot]</i><br/>Coração do sistema: contas, catálogo,<br/>vendas e saldo dos autores"]
        gerador["<b>Serviço Gerador de Ebooks</b><br/><i>[Container: Java, Spring Boot]</i><br/>API REST que clona o repositório do autor e<br/>roda o motor do Cotuba para gerar PDF e EPUB"]
        banco[("<b>Banco de Dados Relacional</b><br/><i>[Container: SGBD relacional]</i><br/>Cadastros, metadados dos livros, transações<br/>financeiras e o ledger dos autores")]
        storage[("<b>Armazenamento de Arquivos</b><br/><i>[Container: Object Storage estilo S3]</i><br/>Capas em alta resolução e os PDFs<br/>e EPUBs prontos para download")]
    end

    git["<b>Provedor Git Externo</b><br/><i>[Sistema Externo]</i><br/>GitHub ou GitLab"]
    pagamento["<b>Gateway de Pagamento</b><br/><i>[Sistema Externo]</i><br/>Processa Pix e cartão de crédito"]
    email["<b>Sistema de E-mail Externo</b><br/><i>[Sistema Externo]</i><br/>Entrega recibos e notificações"]

    autor -->|"Configura seus dados, livros e preferências;<br/>acompanha vendas<br/><i>[HTTPS]</i>"| web
    leitor -->|"Navega pelo catálogo<br/>e efetua compras<br/><i>[HTTPS]</i>"| web

    web -->|"Consome os endpoints<br/>da plataforma<br/><i>[JSON/HTTPS]</i>"| api

    api -->|"Lê e grava cadastros, catálogo,<br/>transações e saldo<br/><i>[JDBC]</i>"| banco
    api -->|"Solicita a geração dos arquivos quando<br/>um livro é criado ou editado<br/><i>[REST, JSON/HTTPS]</i>"| gerador
    api -->|"Grava as capas e emite links<br/>de download dos e-books<br/><i>[API S3/HTTPS]</i>"| storage
    api -->|"Envia dados de cobrança<br/>e recebe a confirmação<br/><i>[REST, JSON/HTTPS]</i>"| pagamento
    api -->|"Dispara recibos<br/>e notificações<br/><i>[SMTP]</i>"| email

    gerador -->|"Clona o repositório com os<br/>originais em Markdown<br/><i>[HTTPS/SSH]</i>"| git
    gerador -->|"Grava os arquivos PDF<br/>e EPUB gerados<br/><i>[API S3/HTTPS]</i>"| storage

    leitor -.->|"Baixa os arquivos dos<br/>e-books comprados<br/><i>[HTTPS]</i>"| storage

    classDef pessoa fill:#08427B,stroke:#052E56,color:#FFFFFF
    classDef container fill:#438DD5,stroke:#2E6295,color:#FFFFFF
    classDef externo fill:#999999,stroke:#6B6B6B,color:#FFFFFF
    classDef fronteira fill:#FFFFFF,stroke:#444444,stroke-dasharray:5 5,color:#444444

    class autor,leitor pessoa
    class web,api,gerador,banco,storage container
    class git,pagamento,email externo
    class cotubify fronteira
```


## Diagrama de Componentes

Nível 3. Um "zoom" para dentro do motor do Cotuba — o código que o Serviço Gerador de Ebooks
carrega. Cada caixa é ao mesmo tempo um **módulo Maven** (um `pom.xml`, um jar) e um **módulo
JPMS** (um `module-info.java`), e as setas são exatamente as diretivas `requires` declaradas
nesses descritores.

O que o desenho mostra e o compilador garante: as setas apontam **sempre para dentro**, até o
`cotuba.domain`, que não requer nenhum outro módulo do Cotuba e nem sequer conhece CDI. Nenhum
adaptador conhece outro adaptador, e o `cotuba.cli` — que exige todos eles para montar a
aplicação — não consegue tocar em nenhuma classe concreta, porque nenhum módulo de adaptador
exporta os seus pacotes.

As três setas `requires transitive` no fundo do desenho são o que faz um plugin caber em uma
linha. O `cotuba.estatisticas` declara `requires cotuba.plugin` e nada mais: o `Ebook` chega
até ele porque a SPI o expõe na assinatura, sem arrastar junto o serviço, as portas nem o CDI.

```mermaid
flowchart TB
    subgraph cotuba["Motor do Cotuba"]
        cli["<b>cotuba.cli</b><br/><i>[Módulo: Java, Apache Commons CLI]</i><br/>Lê a linha de comando, sobe o container de CDI<br/>e é o único módulo empacotado como executável"]

        md["<b>cotuba.md</b><br/><i>[Módulo: Java, CommonMark]</i><br/>Lê os capítulos .md<br/>e os renderiza em HTML"]
        cfg["<b>cotuba.config</b><br/><i>[Módulo: Java]</i><br/>Lê o cotuba.properties e prepara<br/>o arquivo ou diretório de saída"]
        pdf["<b>cotuba.pdf</b><br/><i>[Módulo: Java, iText]</i><br/>Gera o ebook em PDF"]
        epub["<b>cotuba.epub</b><br/><i>[Módulo: Java, Epublib]</i><br/>Gera o ebook em EPUB"]
        html["<b>cotuba.html</b><br/><i>[Módulo: Java]</i><br/>Gera o ebook como site estático"]

        app["<b>cotuba.application</b><br/><i>[Módulo: Java, CDI API]</i><br/>Portas de entrada e saída, DTOs e o<br/>serviço que orquestra a geração"]

        plug["<b>cotuba.plugin</b><br/><i>[Módulo: Java]</i><br/>A SPI: AoFinalizarGeracao<br/>e AoRenderizarHtml"]

        dom["<b>cotuba.domain</b><br/><i>[Módulo: Java]</i><br/>O Ebook, os capítulos e os value objects.<br/>Não requer nenhum outro módulo do Cotuba"]
    end

    estat["<b>cotuba.estatisticas</b><br/><i>[Módulo externo: Java, jsoup]</i><br/>Plugin: imprime estatísticas<br/>ao final da geração"]
    tema["<b>cotuba.tema.css</b><br/><i>[Módulo externo: Java]</i><br/>Plugin: injeta uma folha de estilo<br/>no HTML de cada capítulo"]

    cli -->|"<i>requires</i>: compila<br/>contra as portas"| app
    cli -.->|"<i>requires</i>: só para o CDI<br/>encontrá-los em execução"| md
    cli -.->|" "| cfg
    cli -.->|" "| pdf
    cli -.->|" "| epub
    cli -.->|" "| html

    md -->|"<i>requires</i>: implementa<br/>RenderizadorDeMarkdown<br/>e RepositorioDeCapitulos"| app
    cfg -->|"<i>requires</i>: implementa<br/>CarregadorDePropriedades<br/>e PreparadorDeSaida"| app
    pdf -->|"<i>requires</i>:<br/>implementa GeradorEbook"| app
    epub -->|"<i>requires</i>:<br/>implementa GeradorEbook"| app
    html -->|"<i>requires</i>:<br/>implementa GeradorEbook"| app

    app -->|"<i>requires transitive</i>:<br/>as portas falam de Ebook"| dom
    app -->|"<i>requires transitive</i>: carrega<br/>os plugins ao terminar"| plug
    plug -->|"<i>requires transitive</i>: a SPI<br/>expõe o Ebook na assinatura"| dom

    estat -->|"<i>provides</i> AoFinalizarGeracao,<br/>que o cotuba.application declara em <i>uses</i>"| plug
    tema -->|"<i>provides</i> AoRenderizarHtml,<br/>que o cotuba.md declara em <i>uses</i>"| plug

    classDef componente fill:#85BBF0,stroke:#5D82A8,color:#000000
    classDef externo fill:#999999,stroke:#6B6B6B,color:#FFFFFF
    classDef fronteira fill:#FFFFFF,stroke:#444444,stroke-dasharray:5 5,color:#444444

    class cli,app,plug,dom,md,cfg,pdf,epub,html componente
    class estat,tema externo
    class cotuba fronteira
```

### O que cada módulo exporta

O `exports` é onde a arquitetura vira regra de compilação. Só os três módulos do hexágono
exportam alguma coisa — e o `cotuba.application` guarda o serviço para si. Todo o resto é
implementação fechada.

| Módulo | Exporta | Abre para reflexão (`opens`) |
| --- | --- | --- |
| `cotuba.domain` | `domain` | — |
| `cotuba.plugin` | `plugin` | — |
| `cotuba.application` | `dto`, `ports.in`, `ports.out`, `support` | `application`, `ports.in`, `ports.out` |
| `cotuba.md` | nada | `adapters.out.md` |
| `cotuba.config` | nada | `adapters.out.config`, `adapters.out.disco` |
| `cotuba.pdf` | nada | `adapters.out.pdf` |
| `cotuba.epub` | nada | `adapters.out.epub` |
| `cotuba.html` | nada | `adapters.out.html` |
| `cotuba.cli` | nada | `cli` |

Os `opens` existem por causa do CDI: o Weld instancia os beans e gera proxies por reflexão, e
para isso `exports` não basta. Repare na diferença de intenção — `exports` é para o compilador,
`opens` é para o container. Um pacote como `adapters.out.pdf` é aberto sem ser exportado: o Weld
consegue instanciar o `GeradorPDF`, e nenhum outro módulo consegue nem escrever o nome dele.

A prova disso é um erro de compilação. Escrever `new GeradorPDF()` dentro da `Main`, no
`cotuba.cli`, não passa do javac:

```
[ERROR] package br.com.unipds.cotuba.adapters.out.pdf is not visible
[ERROR]   (package br.com.unipds.cotuba.adapters.out.pdf is declared in module cotuba.pdf,
           which does not export it)
```

### O que mudou em relação à versão anterior

O motor do Cotuba era um único jar. Os pacotes já separavam o hexágono dos adaptadores, mas nada
além de disciplina impedia um `import` no sentido errado, e quem quisesse embutir só o núcleo do
Cotuba em uma aplicação Web levava junto a CLI e o Apache Commons CLI.

Quebrar o motor em sete módulos transformou a convenção em fronteira física: o Maven decide o que
cada jar carrega e o JPMS decide o que cada jar deixa ver. As duas coisas juntas fazem o `import`
errado virar erro de compilação, e não observação de code review.
