# Sistema de pedidos para nutricionistas

Projeto Integrador, Etapa 6. Aplicação Java 17 com Maven, Swing e persistência opcional em MySQL. O núcleo de cálculo também funciona sem interface gráfica.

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

O Maven inclui o Connector/J no classpath de execução. O JAR simples não incorpora o driver. A suíte está no método principal e exige execução explícita após o empacotamento.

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
