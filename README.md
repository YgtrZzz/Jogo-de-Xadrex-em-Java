# Jogo de Xadrez em Java (Console + JavaFX)

Jogo de xadrez completo desenvolvido em **Java puro**, com **duas interfaces sobre o mesmo motor de regras**:
1. **Interface Console ANSI** (fiel ao projeto original de POO em camadas)
2. **Interface Gráfica Desktop em JavaFX** (arquitetura MVC com FXML, CSS, diálogos modais e padrão *Observer*)

Baseado nos módulos de **Programação Orientada a Objetos** e **JavaFX** do curso *Java COMPLETO* do **Prof. Dr. Nelio Alves** ([Educando Web](http://educandoweb.com.br)).

## Funcionalidades Implementadas

- **Motor de Xadrez Completo (`boardgame` + `chess`):**
  - Todas as 6 peças oficiais: **Rei (`K`)**, **Rainha (`Q`)**, **Torre (`R`)**, **Bispo (`B`)**, **Cavalo (`N`)** e **Peão (`P`)**
  - Alternância automática de turnos (`WHITE` / `BLACK`) e validação de posse
  - Controle de peças capturadas separadas por cor
  - Detecção de **Xeque**, bloqueio de auto-xeque e encerramento automático em **Xeque-Mate**
  - Jogadas especiais: **Roque** (pequeno e grande), ***En Passant*** (brancas e pretas) e **Promoção** (`B`, `N`, `R`, `Q`)
  - Tratamento de exceções personalizadas (`BoardException`, `ChessException`)
- **Interface Gráfica JavaFX (`gui` + `ChessGuiApp`):**
  - Tabuleiro 8x8 interativo em `GridPane` com coordenadas `a–h` / `1–8` e peças em símbolos Unicode estilizados via CSS
  - Interação em 2 cliques com destaque visual de peça selecionada, casas válidas, alvos de captura, último lance e Rei em xeque
  - Painel lateral com turno, jogador da vez, peças capturadas por cor e histórico de lances (`ObservableList` + `ListView`)
  - Janela modal de **Promoção** (`PromotionDialog.fxml`) utilizando o padrão de projeto **Observer** (`DataChangeListener`)
  - Menu superior (`Partida → Nova Partida / Sair` e `Ajuda → Sobre`) e alertas com `gui.util.Alerts`

## Arquitetura em Camadas + MVC

```text
src/
├── application/
│   ├── Program.java                 # Ponto de entrada no modo Console (original)
│   ├── UI.java                      # Renderização ANSI no terminal
│   └── ChessGuiApp.java             # Ponto de entrada no modo JavaFX (extends Application)
├── boardgame/
│   ├── Position.java                # Coordenadas de matriz (linha, coluna)
│   ├── Piece.java                   # Classe abstrata base (Template Method)
│   ├── Board.java                   # Tabuleiro genérico com programação defensiva
│   └── BoardException.java          # Exceção da camada de tabuleiro
├── chess/
│   ├── Color.java                   # Enumeração (BLACK, WHITE)
│   ├── ChessException.java          # Exceção da camada de xadrez
│   ├── ChessPosition.java           # Conversão a1..h8 <-> matriz
│   ├── ChessPiece.java              # Peça abstrata (cor e contador de movimentos)
│   ├── ChessMatch.java              # Motor completo da partida e jogadas especiais
│   └── pieces/
│       ├── King.java                # Rei (+ Roque)
│       ├── Queen.java               # Rainha
│       ├── Rook.java                # Torre
│       ├── Bishop.java              # Bispo
│       ├── Knight.java              # Cavalo
│       └── Pawn.java                # Peão (+ En Passant)
└── gui/
    ├── MainView.fxml                # Tela principal (BorderPane, MenuBar, GridPane, VBox)
    ├── PromotionDialog.fxml         # Janela modal de escolha de promoção
    ├── AboutView.fxml               # Janela modal Sobre
    ├── chess.css                    # Estilização do tabuleiro, peças e painel
    ├── ChessViewController.java     # Controller principal (Initializable + DataChangeListener)
    ├── PromotionDialogController.java # Controller do modal de promoção (Subject Observer)
    ├── listeners/
    │   └── DataChangeListener.java  # Interface do padrão Observer
    └── util/
        ├── Alerts.java              # Alertas e confirmações JavaFX
        ├── PieceSymbols.java        # Mapeamento de peças para símbolos Unicode
        └── Utils.java               # Utilitário currentStage(ActionEvent)
```

## Como Compilar e Executar

### Pré-requisitos
- **JDK 11 ou superior** (testado em OpenJDK 25.0.2 LTS)
- Para o **modo JavaFX**: **JavaFX SDK** compatível com a versão do JDK (baixado da [Gluon](https://gluonhq.com/products/javafx/)), extraído em `C:\java-libs\javafx-sdk-25.0.2` ou configurado na variável de ambiente `PATH_TO_FX` apontando para a pasta `lib`.

### 1. Modo Interface Gráfica (JavaFX)

**Usando os scripts `.bat` (Windows):**
```powershell
.\build-gui.bat
.\run-gui.bat
```

**Ou diretamente via linha de comando:**
```powershell
javac --module-path "C:\java-libs\javafx-sdk-25.0.2\lib" --add-modules javafx.controls,javafx.fxml -d bin src/boardgame/*.java src/chess/*.java src/chess/pieces/*.java src/gui/listeners/*.java src/gui/util/*.java src/gui/*.java src/application/*.java
copy src\gui\*.fxml bin\gui\
copy src\gui\*.css bin\gui\
java --enable-native-access=javafx.graphics --module-path "C:\java-libs\javafx-sdk-25.0.2\lib" --add-modules javafx.controls,javafx.fxml -cp bin application.ChessGuiApp
```

### 2. Modo Console Original (ANSI)

**Usando o script `.bat` (Windows):**
```powershell
.\run-console.bat
```

**Ou diretamente via linha de comando:**
```powershell
javac -d bin src/boardgame/*.java src/chess/*.java src/chess/pieces/*.java src/application/UI.java src/application/Program.java
java -cp bin application.Program
```

## Referências

- Modelagem UML do Xadrez: [acenelio/chess-system-design](https://github.com/acenelio/chess-system-design)
- Projeto Xadrez Java original: [acenelio/chess-system-java](https://github.com/acenelio/chess-system-java)
- Workshop JavaFX (MVC, Modais e Observer): [acenelio/workshop-javafx-jdbc](https://github.com/acenelio/workshop-javafx-jdbc)
