# Calculadora de Atrito

Aplicacao desktop em Java com interface grafica Swing para resolver um exercicio de Fisica sobre bloco em movimento com atrito.

O programa recebe os valores informados pelo usuario, calcula as componentes da forca aplicada, a normal, a forca de atrito, a aceleracao e indica se o bloco se move ou permanece em equilibrio.

## Preview

- Interface grafica feita com Swing
- Validacao das entradas com base nas restricoes do exercicio
- Calculo automatico da forca de atrito
- Exibicao da aceleracao do bloco
- Indicacao se o bloco se move ou nao
- Botao para resetar os campos e limpar os resultados

## Tecnologias

- Java
- Swing
- Maven
- VSCode

## Entradas da calculadora

O sistema trabalha com os seguintes dados:

- Massa `m`: `0 < m <= 100 kg`
- Forca `F`: `0 < F <= 500 N`
- Angulo `theta`: `-90 < theta < 90`
- Atrito dinamico `Md`: `0 < Md <= 1`
- Atrito estatico `Me`: `0 < Me <= 1`
- Regra adicional: `Me > Md`

## Saidas exibidas

- Forca de atrito
- Aceleracao
- Situacao do bloco: move ou nao move
- Forca normal
- Forca resultante estatica

## Logica do calculo

As formulas usadas na aplicacao sao:

```text
rad = Math.toRadians(angulo)
Fx = F * cos(rad)
Fy = F * sin(rad)
N = m * g - Fy
Fat_est_max = Me * N
Fres_est = Fx - Fat_est_max
```

Se `Fres_est > 0`, o bloco se move:

```text
Fat = Md * N
a = (Fx - Fat) / m
```

Se `Fres_est <= 0`, o bloco permanece estatico:

```text
Fat = Fx
a = 0
```

Constante adotada:

```text
g = 9.8 m/s2
```

## Estrutura do projeto

```text
PhysicsFrictionCalculator/
|- pom.xml
|- README.md
|- .vscode/
|  |- launch.json
|- src/
   |- main/
      |- java/
         |- br/
            |- com/
               |- fisica/
                  |- App.java
```

## Como executar no VSCode

1. Abra a pasta `PhysicsFrictionCalculator` no VSCode.
2. Instale a extensao `Extension Pack for Java`, se ainda nao estiver instalada.
3. Abra o arquivo `src/main/java/br/com/fisica/App.java`.
4. Execute pela opcao `Run` acima do metodo `main` ou use a configuracao `Executar Calculadora de Atrito`.

## Como executar com Maven

No terminal, dentro da pasta do projeto:

```powershell
mvn compile exec:java
```

## Objetivo academico

Este projeto foi criado para representar, de forma visual e interativa, a resolucao de um exercicio de Fisica envolvendo atrito estatico e atrito dinamico em um bloco submetido a uma forca inclinada.

## Autor

Projeto desenvolvido por Bruno.
