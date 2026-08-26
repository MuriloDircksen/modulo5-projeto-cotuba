# Arquitetura Cotubify

O Cotubify é uma plataforma de autopublicação de e-books. Autores conectam um repositório Git com os originais em Markdown e a plataforma se encarrega de gerar os arquivos em PDF e EPUB, publicá-los em uma loja online e cuidar da venda. Leitores navegam pelo catálogo, compram e baixam os títulos.

Os diagramas abaixo seguem o [C4 Model](https://c4model.com/): o primeiro mostra as fronteiras do sistema e com quem ele conversa; o segundo abre a plataforma e mostra as peças que a compõem.

> Os diagramas usam a notação do C4 desenhada com `flowchart` do Mermaid. O modo `C4Context`/`C4Container` nativo ainda é experimental e posiciona caixas e rótulos em grade fixa, o que faz os textos se sobreporem. O `flowchart` reserva espaço para cada rótulo de seta, então o desenho sai legível.

**Legenda das cores**

| Cor | Significado |
| --- | --- |
| Azul escuro | Pessoa (ator externo) |
| Azul médio | O sistema em foco (nível 1) ou um container dele (nível 2) |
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
