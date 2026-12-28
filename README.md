# Sistema de pedidos para nutricionistas

## Etapa 7 · Testes JUnit

Este projeto Maven contém o código da Etapa 6 em `src/main/java` e os testes da Etapa 7 em `src/test/java/pi`. O JUnit Jupiter 6.1.3 é uma dependência exclusiva dos testes. A suíte funciona sem MySQL e sem abrir a interface Swing.

1. No NetBeans, abra a pasta que contém o `pom.xml`. Selecione JDK 17 ou superior e aguarde o Maven baixar as dependências na primeira execução.
2. Clique com o botão direito no projeto e escolha **Testar** (Test). No terminal, na mesma pasta, use `mvn test`.
3. Confira o total de 30 testes, com zero falhas, erros ou testes ignorados. O Maven gera relatórios em `target/surefire-reports`.

| Classe | Casos | Regras verificadas |
| --- | ---: | --- |
| [CalculadoraTest](src/test/java/pi/CalculadoraTest.java) | 12 | RF05 · Multiplicação, valores inválidos e preservação das unidades |
| [CardapioTest](src/test/java/pi/CardapioTest.java) | 8 | RF02 e RF03 · Itens obrigatórios, repetição, precisão e limites |
| [CadastroServiceTest](src/test/java/pi/CadastroServiceTest.java) | 5 | RF01, RF02, RF03 e RF06 · Inclusão, vínculos e consulta |
| [PedidoServiceTest](src/test/java/pi/PedidoServiceTest.java) | 5 | RF04, RF05 e RF07 · Simulação, gravação e histórico em memória |

Cada linha de dados dos testes parametrizados conta como uma execução. Para rodar apenas a calculadora, use `mvn -Dtest=CalculadoraTest test`. A operação **Executar** da IDE chama o programa da Etapa 6. Use **Testar** para executar o JUnit.

## Aplicação da Etapa 6

A aplicação usa Java 17, Swing e persistência opcional em MySQL. O núcleo de cálculo também funciona sem interface gráfica.

## Executar no NetBeans

1. Selecione **Arquivo → Abrir projeto** e escolha a pasta que contém o arquivo `pom.xml`.
2. Use um JDK 17 ou superior. Na primeira compilação, o Maven precisa de internet para obter as dependências.
3. Execute **pi.Principal**. Sem argumentos, o método `main()` roda 35 verificações em memória e encerra com erro se uma delas falhar.
4. Para abrir a janela, em **Propriedades → Executar**, informe `--desktop` nos argumentos e execute o projeto. Apague o argumento para voltar aos testes.

## Pelo terminal

Na raiz do projeto, execute `mvn package`. O JAR simples funciona sem bibliotecas adicionais nos dois modos em memória.

| Comando | Resultado |
| --- | --- |
| `java -jar target/nutricionistas.jar` | Testa o núcleo em memória |
| `java -jar target/nutricionistas.jar --desktop` | Abre o exemplo do almoço escolar |
| `mvn exec:java -Dexec.args=--mysql` | Abre a janela com banco persistente |
| `mvn exec:java -Dexec.args=--testar-mysql` | Executa a suíte e o teste de rollback no banco de testes |

O Maven inclui o Connector/J no classpath de execução. O JAR simples não incorpora o driver. As verificações antigas do método principal são independentes dos 30 testes JUnit executados pelo Maven.

## Roteiro de demonstração

Em Pedidos, escolha Almoço Escolar, informe 100 pessoas e clique em Simular. Confira 8 kg de arroz, 6 kg de feijão e 12 kg de frango. Salve e consulte o Histórico. Em Alimentos, cadastre um novo código inteiro positivo. Em Cardápios, informe um código livre, nome e porções, clicando em Adicionar para cada alimento. Use a unidade do cadastro. Para 80 g de um alimento cadastrado em kg, digite 0,080. Salve e retorne a Pedidos.

No modo de demonstração, os registros duram até o fechamento da janela.

## MySQL 8

Execute `sql/etapa6.sql` no MySQL Workbench. A nova base começa vazia e preserva a base da Etapa 4. Cadastre alimentos e depois os cardápios. A aplicação usa SELECT e INSERT nas cinco tabelas. Crie uma conta apropriada no servidor e defina no ambiente do processo Java as variáveis abaixo.

| Variável | Uso |
| --- | --- |
| PI_DB_URL | `jdbc:mysql://localhost:3306/nutricionistas_etapa6` |
| PI_DB_USUARIO | Usuário do banco |
| PI_DB_SENHA | Senha local da conta, fora do código |

Para o modo de teste, execute `sql/testes.sql` em uma instância de testes e ajuste a URL para `jdbc:mysql://localhost:3306/nutricionistas_etapa6_testes`. A suíte exige essa base vazia. Ela cria dados fictícios e mantém os registros para conferência. Para repetir, use uma instância de testes nova ou restaure a cópia vazia. O teste extra tenta incluir um alimento inexistente e verifica a reversão da transação.

## Organização

- `pi` contém as entidades, a calculadora, os serviços, as interfaces e os repositórios em memória.
- `pi.jdbc` concentra SQL, conexões e transações.
- `pi.desktop` contém as quatro abas Swing. Apenas o pacote de apresentação conhece os componentes visuais.
- `pi.testes` reúne os cenários funcionais e a verificação de atomicidade.

Para uma interface web, o controlador pode injetar CadastroService e PedidoService. A operação simular consulta e calcula. A operação gerar registra o pedido completo.
