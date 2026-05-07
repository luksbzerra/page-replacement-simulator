# Simulador de Algoritmos de Substituição de Páginas

Projeto desenvolvido em Java para comparar algoritmos de substituição de páginas em memória virtual.

## Algoritmos implementados

- FIFO (First In, First Out)
- LRU (Least Recently Used)
- Relógio / Segunda Chance
- Ótimo

## Requisitos

- Java JDK 8 ou superior

## Como executar

Abra o terminal na pasta do projeto e execute:

```bash
javac src/PageReplacementSimulator.java
java -cp src PageReplacementSimulator
```

## Como usar

1. Digite a cadeia de páginas, separando os números por vírgula ou espaço.
2. Informe a quantidade de molduras de página disponíveis na memória.
3. Clique em **Executar simulação**.
4. O programa exibirá a quantidade de faltas de página em cada algoritmo e um gráfico comparativo.

## Exemplo de entrada

```text
7, 0, 1, 2, 0, 3, 0, 4, 2, 3, 0, 3, 2
```

Quantidade de molduras:

```text
3
```

## Exemplo de saída

```text
Método 1 - FIFO - 10 faltas de página
Método 2 - LRU - 9 faltas de página
Método 3 - Relógio - 9 faltas de página
Método 4 - Ótimo - 7 faltas de página
```

## Estrutura do projeto

```text
page-replacement-simulator/
├── README.md
└── src/
    └── PageReplacementSimulator.java
```

## Link do GitHub

Após criar o repositório, substitua este trecho pelo link:

```text
https://github.com/seu-usuario/page-replacement-simulator
```
