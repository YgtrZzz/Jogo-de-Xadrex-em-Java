# Jogo de Xadrez em Java

Jogo de xadrez completo para terminal desenvolvido em **Java puro**, com o objetivo de aplicar na prática os fundamentos de Programação Orientada a Objetos, arquitetura em camadas e estruturas de dados aprendidos no curso do **Prof. Dr. Nelio Alves** ([Educando Web](http://educandoweb.com.br)).

## Funcionalidades Implementadas

- Tabuleiro 8x8 interativo no terminal com cores ANSI e destaque visual dos movimentos possíveis
- Todas as 6 peças oficiais do xadrez com suas regras de movimentação: **Rei (`K`)**, **Rainha (`Q`)**, **Torre (`R`)**, **Bispo (`B`)**, **Cavalo (`N`)** e **Peão (`P`)**
- Alternância automática de turnos (`WHITE` / `BLACK`) e validação de posse da peça
- Controle e exibição das peças capturadas separadas por cor
- Detecção de **Xeque (`CHECK!`)**, bloqueio de auto-xeque e encerramento automático em **Xeque-Mate (`CHECKMATE!`)**
- Jogadas especiais completas:
  - **Roque (*Castling*)** pequeno (lado do rei) e grande (lado da rainha)
  - ***En Passant*** para brancas e pretas
  - **Promoção (*Promotion*)** com escolha validada entre Bispo (`B`), Cavalo (`N`), Torre (`R`) e Rainha (`Q`)
- Tratamento de exceções personalizadas (`BoardException`, `ChessException`) e de entrada inválida (`InputMismatchException`)

## Arquitetura em Camadas

```text
src/
├── application/
│   ├── Program.java          # Loop principal da partida e leitura de jogadas
│   └── UI.java               # Renderização do tabuleiro com cores ANSI e limpeza de tela
├── boardgame/
│   ├── Position.java         # Coordenadas de matriz (linha, coluna)
│   ├── Piece.java            # Classe abstrata base (Template Method de movimentos)
│   ├── Board.java            # Tabuleiro genérico com programação defensiva
│   └── BoardException.java   # Exceção da camada de tabuleiro
└── chess/
    ├── Color.java            # Enumeração de cores (BLACK, WHITE)
    ├── ChessException.java   # Exceção da camada de xadrez
    ├── ChessPosition.java    # Conversão entre notação a1..h8 e índices da matriz
    ├── ChessPiece.java       # Peça abstrata de xadrez (cor e contador de movimentos)
    ├── ChessMatch.java       # Motor completo da partida e regras especiais
    └── pieces/
        ├── King.java         # Rei (inclui validação de Roque)
        ├── Queen.java        # Rainha
        ├── Rook.java         # Torre
        ├── Bishop.java       # Bispo
        ├── Knight.java       # Cavalo
        └── Pawn.java         # Peão (inclui validação de En Passant)
```

## Conceitos de POO e Estruturas de Dados Aplicados

- **Encapsulamento e Modificadores de Acesso:** uso criterioso de `private`, `protected` e `public` para preservar o isolamento entre camadas.
- **Herança, Sobrescrita e Polimorfismo:** hierarquia `Piece` → `ChessPiece` → peças concretas, com despacho polimórfico de `possibleMoves()` e `toString()`.
- **Classes e Métodos Abstratos (*Template Method*):** `Piece.possibleMove()` e `Piece.isThereAnyPossibleMove()` operam sobre o método abstrato `possibleMoves()`.
- **Sobrecarga (*Overloading*):** múltiplas assinaturas em `Board.piece(...)` e `UI.printBoard(...)`.
- **Enumerações e Exceções Personalizadas:** `Color`, `BoardException` e `ChessException`.
- **Estruturas de Dados e Streams:** matrizes bidimensionais (`Piece[][]`, `boolean[][]`), listas (`List<Piece>`, `List<ChessPiece>`) e filtragem com Java Streams.

## Como Compilar e Executar

### Pré-requisitos
- **JDK 11 ou superior** instalado (testado em OpenJDK 25)
- Terminal com suporte a cores ANSI (Windows Terminal, PowerShell moderno, Git Bash, Linux ou macOS)

### Compilação
```bash
javac -d bin src/boardgame/*.java src/chess/*.java src/chess/pieces/*.java src/application/*.java
```

### Execução
```bash
java -cp bin application.Program
```

### Como Jogar
1. Informe a casa de origem da peça no formato coluna+linha (ex.: `e2`) e pressione **Enter**.
2. As casas válidas serão destacadas em **azul** no tabuleiro.
3. Informe a casa de destino (ex.: `e4`) e pressione **Enter**.
4. Caso um peão alcance a última fileira, escolha a peça promovida digitando `B`, `N`, `R` ou `Q`.

## Referências

- Modelagem UML do sistema: [acenelio/chess-system-design](https://github.com/acenelio/chess-system-design)
- Repositório oficial do curso: [acenelio/chess-system-java](https://github.com/acenelio/chess-system-java)
