# Arquitetura do Projeto

## Módulos do Projeto
Todos os módulos do projeto devem ser mapeados no arquivo `settings.gradle.kts`.

### `/core`
O projeto core armazena toda a camada de serviço e persistência de dados do projeto.

#### Dependências e Plugins do projeto com `build.gradle.kts`
Arquivo contém as dependências do projeto e plugins.

##### Principais plugins
###### allOpen
No Kotlin nativo as classes criadas são sempre _final_ mas para o correto funcionamento de algumas _frameworks_ como 
_Spring_ e _Hibernate_ alguns tipos devem ser abertos. O plugin **allOpen** facilita este processo.

No arquivo `build.gradle` adicione _annotations_ que devem ser sempre _open_ para garantir o funcionamento facilitado
das frameworks

#### Principais diretórios

Abaixo segue a descrição de diretórios
- `core/build` - Gerado automaticamente durante os processos de _build_ do projeto. Não deve ser manuseado.
- `src` - Contém o código-fonte do projeto
- `src/main` - Contém o código-fonte do projeto principal
- `src/main/kotlin/io.felipepoliveira.specops` - Pacote raiz de todo o código-fonte que representam as especificações
funcionais e técnicas do projeto. Será descrito especificamente abaixo
- `src/main/resources` - Armazena arquivos que serão contidos dentro da _build_ do projeto, tais como templates de e-mail
e arquivos i18n
- `src/test` - Contém o código-fonte referente a testes. Este código não é compilado na versão final distribuída do 
projeto
- `src/test/kotlin/io.felipepoliveira.specops.tests` - Pacote raiz de todo o código-fonte para testes do código em
`src/main/kotlin/io.felipepoliveira.specops`. Será descrito especificamente abaixo

#### Arquitetura do módulo `src/main/kotlin/io.felipepoliveira.specops`
Pacote raiz de todo o código-fonte que representam as especificações funcionais e técnicas do projeto

##### `/components`
Aqui é armazenado as principais abstrações de injeção de dependência do projeto.

##### `/config`
Aqui é armazenado a configuração primordial do projeto. 

###### Arquivos relevantes
- `CoreConfig`: Tem o papel de inicializar a configuração do projeto. Em cenários onde não é interessante carregar
componentes do projeto, por exemplo, em casos de testes unitários, essa classe não deve ser carregada.
  - Pacotes inicializados no CoreConfig:
    - `/components`
    - `/features`

##### `/errors`
Aqui é armazenado tipos que representam erros do sistema.

###### Arquivos relevantes
- `BusinessRuleException`: Armazena exceções de regra de negócio da aplicação

##### `/extensions`
Aqui é armazenado scripts contendo métodos de extensão de tipos da aplicação.

A padronização de métodos de extensão deve ser:
`<Classe extendida>Extensions`

##### `/features`
Pacote principal do projeto. Aqui é contido as entidades e suas especificações funcionais e técnicas, contendo ações
reproduzidas no sistema e as suas regras de negócio.

A arquitetura de diretórios desse módulo segue o padrão abaixo:

`/features/<entidade>` onde a entidade é o módulo do sistema. Dentro do diretório deve ser contido os arquivos seguindo 
a estrutura:

- `<Entidade>Model` - Representa a modelagem da entidade que será persistida em banco de dados
  - Para que a entidade seja persistida utilizando **Hibernate**
    - Herdar de `@Entity` e `@Table` e fazer as devidas anotações na suas propriedades
  - É recomendado que as propriedades da classe sejam anotadas com `jakarta.validation` para garantir a persistência 
  devida de dados
- `<Entidade>Service` - Representa a camada de serviços da entidade contendo as ações que podem ser disparado para
manipulá-la no sistema. 
  - Classe deve ser anotada com `@Service` para ser injetada com dependência
  - Opcionalmente, pode herdar de `BaseRestController` para ter acesso a métodos facilitadores
  - Objetos DTO (_Data Transfer Objects_) devem ser usados preferencialmente nos métodos de especificação técnica do 
  projeto. Deve ser criado um DTO por método dentro do diretório `/features/<entidade>/dto`
  - Validações de regra de negócio devem ser gerenciadas disparado _exception_ do tipo `BusinessRuleException`
  - Todo método público da camada de serviço deve ser documentado com um comentário KDoc (`/** ... */`). Veja a seção
  [Documentação de métodos da camada de serviço](#documentação-de-métodos-da-camada-de-serviço)
- `<Entidade>DAO` - Representa a camada de persistência da entidade. É uma interface que deve conter todos os método que
manipula o estado de persistência da entidade no banco de dados. Deve ser uma interface que herda de `DAO<Key, Value>`
- `<Entidade>Mail` - Caso a entidade tenha funcionalidades de envio de e-mail este tipo servirá de componente para 
gerenciar métodos de envio de e-mail. Deve ser anotado com `@Component` e utilizar a dependência `MailDelivery` para 
realizar o envio de e-mail

##### Documentação de métodos da camada de serviço
Todo método público de um `<Entidade>Service` deve conter um comentário KDoc logo acima de sua declaração (antes das
_annotations_, como `@Transactional`). O comentário segue a estrutura abaixo:

1. **Referência à especificação** - Caso o método implemente uma especificação técnica (ETF/ETS) descrita em
`docs/specs.md`, a primeira linha deve ser `Service for specification #<RFID>`, onde `<RFID>` é o identificador da
especificação. Métodos que não implementam uma especificação (ex.: métodos utilitários como `assertFindByUuid`) omitem
esta linha
2. **Objetivo** - Descrição do que o método faz. Para métodos que implementam uma especificação, utilize o texto do
campo **Objetivo** da especificação
3. **Exceções** - Bloco `@throws BusinessRuleException for:` listando cada `BusinessRuleError` que o método pode
disparar e o motivo, no formato `- **<BusinessRuleError>**: <motivo>`. Caso o método não dispare
`BusinessRuleException` este bloco deve ser omitido

Exemplo (`features/useraccount/UserAccountService.kt`):

```kotlin
/**
 * Service for specification #0A59BC1A
 *
 *  Permite que um usuário anônimo crie uma conta de Usuário Padrão na plataforma
 *
 *  @throws BusinessRuleException for:
 *  - **CONFLICT**: If the e-mail contained in token used to create the new account was already taken
 *  - **DATA_VALIDATION_RULES**: For data validation errors on dto / If the password on dto is considered unsafe
 *  - **FORBIDDEN**: If the provided token or verification code does not match
 */
@Transactional
fun createUserAccountWithConfirmationToken(dto: CreateUserAccountWithConfirmationTokenDTO): UserAccountModel
```

Ao alterar as regras de negócio de um método, o comentário deve ser atualizado para refletir as novas exceções
disparadas.


#### Arquitetura do módulo `src/test/kotlin/io.felipepoliveira.specops.tests`
Pacote raiz de todo o código-fonte para testes do código em
`src/main/kotlin/io.felipepoliveira.specops`

##### Bibliotecas de teste
As dependências de teste são declaradas no `build.gradle.kts` como `testImplementation`:
- `kotest-runner-junit5` - _Runner_ dos testes sobre a plataforma JUnit 5
- `kotest-assertions-core-jvm` - _Matchers_ e asserções (`shouldBe`, `shouldNotBeNull`, `shouldThrow`, etc.)
- `kotest-extensions-spring` - Integração do Kotest com o contexto de injeção de dependência do Spring
- `spring-boot-test` - Fornece `@SpringBootTest` e `@ContextConfiguration` para inicializar o contexto nos testes

##### Arquivos relevantes
- `KotestConfig` - Arquivo obrigatório utilizado na configuração de testes unitários com a biblioteca `kotest`. Herda de
`AbstractProjectConfig` e registra a `SpringExtension`, permitindo que as classes de teste recebam dependências por
injeção via construtor
- `UnitTestsConfiguration` - Arquivo de configuração principal utilizado no contexto de teste unitário. Ele é referenciado
em cada teste unitário para inicializar o sistema. Diferente do `CoreConfig`, ele:
  - Implementa `ContextualBeans` (que herda de `Environment`), fornecendo valores fixos para o ambiente de teste
  (`Context.TEST`, chave de assinatura de tokens e URL da aplicação web). Os valores de JDBC/JPA são vazios, pois os
  testes unitários não acessam banco de dados, e `mailDelivery()` retorna o `MockedMailDelivery`
  - Registra os _beans_ que no ambiente real seriam providos por outra configuração (ex.: `SmartValidator`)
  - Pacotes inicializados no `UnitTestsConfiguration`:
    - `io.felipepoliveira.specops.components`
    - `io.felipepoliveira.specops.features`
    - `io.felipepoliveira.specops.tests.unit.mocks`
- `LocalDevelopmentLauncher` - Ponto de entrada (`main`) que inicializa o `CoreConfiguration` completo, sem servidor web,
para uso em desenvolvimento local. Não é um teste e não deve ser referenciado pelos testes unitários

##### `/ext`
Aqui é armazenado scripts contendo métodos de extensão e utilitários de uso exclusivo dos testes, seguindo a mesma
padronização de nomes do pacote `/extensions` do código principal: `<Classe extendida>Extensions`.

###### Arquivos relevantes
- `CollectionExtensions` - Utilitários para simular o comportamento de consultas nos DAOs mockados:
  - `Collection<T>.toPaginationResult(paginationSearchParams)` - Converte uma coleção em um `PaginationResult`
  (`MockedPaginationResult`), aplicando a paginação (`page` iniciando em 1) da mesma forma que a implementação JPA
  - `Collection<T>.andOrderDirection(dir)` - Inverte a coleção quando a direção de ordenação for `OrderDirection.DESC`

##### `/unit`
Pacote raiz para os testes unitários da aplicação. Os testes unitários validam a camada de serviço (`<Entidade>Service`)
isoladamente, substituindo a camada de persistência e componentes de infraestrutura (como envio de e-mail) por
implementações mockadas em memória. Nenhum teste unitário deve depender de banco de dados ou serviços externos.

##### `/unit/features`
Contém os testes das especificações técnicas implementadas em `/features`. Segue a mesma estrutura de diretórios do
código principal:

`/unit/features/<entidade>/<Método do serviço>Tests` - Um arquivo de teste por método público do `<Entidade>Service`,
onde o nome do arquivo é o nome do método testado em _PascalCase_ seguido do sufixo `Tests`. Exemplo: o método
`UserAccountService.updatePassword` é testado em `/unit/features/useraccount/UpdatePasswordTests.kt`.

###### 
iedade de testes para especificações técnicas
Todo e qualquer método de serviço que implemente uma especificação técnica (ETF/ETS) descrita em `docs/specs.md` —
identificado pela linha `Service for specification #<RFID>` em seu KDoc — **deve** possuir um teste unitário que o
sustente. Uma especificação só é considerada implementada quando seu teste unitário existe e passa. O teste deve cobrir:
- O fluxo de sucesso, validando as pós-condições e os campos definidos nas regras de negócio da especificação
- Cada regra de negócio (RN) e fluxo alternativo da especificação que possa ser verificado na camada de serviço
- Cada `BusinessRuleError` documentado no bloco `@throws` do KDoc do método

Ao alterar as regras de negócio de uma especificação, os testes correspondentes devem ser atualizados junto com a
implementação e o KDoc.

###### Estrutura de uma classe de teste
- Deve ser anotada com `@SpringBootTest` e `@ContextConfiguration(classes = [UnitTestsConfiguration::class])`
- Deve herdar do estilo `FunSpec` do Kotest
- As dependências (serviços, providers e DAOs mockados) são recebidas via construtor anotado com `@Autowired`. Os DAOs
devem ser injetados pelo seu tipo mockado (ex.: `MockedUserAccountDAO`) para dar acesso aos métodos de manipulação de
contexto
- Deve conter um bloco `beforeEach` que chama `clearContext()` em todos os DAOs mockados utilizados, garantindo que
cada teste seja executado com o banco de dados em memória limpo, já que os _beans_ são compartilhados entre os testes

###### Práticas de escrita dos testes
- Cada `test("...")` deve validar um único cenário. A descrição segue o padrão `Test success` / `Test if <cenário>` para
o fluxo de sucesso e `Test if fails when <condição>` para os fluxos de erro
- O corpo do teste segue o padrão _Arrange / Act / Assert_, separado pelos comentários `// arrange`, `// act` e
`// assert`. Quando o teste precisa popular o banco de dados mockado antes da preparação dos dados de entrada, pode ser
utilizado o comentário `// database context`
- O estado do banco de dados mockado deve ser montado com os métodos fábrica do DAO mockado (ex.:
`mockedUserAccountDAO.mockUserAccount1()`) e adicionado com `addToContext(...)`
- Cenários de erro devem utilizar `shouldThrow<BusinessRuleException> { ... }` e validar o `BusinessRuleError`
disparado (`e.error shouldBe BusinessRuleError.<ERRO>`). Para erros `DATA_VALIDATION_RULES`, devem ser validados também
os campos inválidos contidos em `e.details` (`details.shouldContainKey("<campo>")`)
- Toda `BusinessRuleError` documentada no bloco `@throws` do KDoc do método de serviço (veja
[Documentação de métodos da camada de serviço](#documentação-de-métodos-da-camada-de-serviço)) deve ter ao menos um
cenário de teste correspondente

Exemplo (`unit/features/useraccount/UpdatePasswordTests.kt`):

```kotlin
@SpringBootTest
@ContextConfiguration(classes = [UnitTestsConfiguration::class])
class UpdatePasswordTests @Autowired constructor(
    private val mockedUserAccountDAO: MockedUserAccountDAO,
    private val userAccountService: UserAccountService,
) : FunSpec({

    beforeEach {
        mockedUserAccountDAO.clearContext()
    }

    test("Test if fails when given a wrong current password") {
        // arrange
        val requester = mockedUserAccountDAO.mockUserAccount1()
        mockedUserAccountDAO.addToContext(requester)
        val dto = UpdatePasswordDTO(
            currentPassword = "WRONG",
            newPassword = "NewPasswords123!@"
        )

        // act
        val e = shouldThrow<BusinessRuleException> {
            userAccountService.updatePassword(requester.uuid.toString(), dto)
        }

        // assert
        e.error shouldBe BusinessRuleError.FORBIDDEN
    }
})
```

##### `/unit/mocks`
Contém as implementações mockadas das dependências da camada de serviço. Este pacote é carregado pelo
`UnitTestsConfiguration`, portanto os mocks substituem as implementações reais no contexto de teste.

###### `/unit/mocks/components`
Implementações mockadas das interfaces de `/components` que dependem de infraestrutura externa. Devem ser anotadas com
`@Component` e seguir o padrão de nome `Mocked<Componente>`.
- `MockedMailDelivery` - Implementa `MailDelivery` sem realizar o envio real de e-mails

###### `/unit/mocks/dao`
Implementações em memória das interfaces `<Entidade>DAO`. Para cada `<Entidade>DAO` do código principal deve existir um
`Mocked<Entidade>DAO` que:
- É anotado com `@Repository`
- Implementa a interface `<Entidade>DAO` e herda de `BaseMockedDAO<Key, Type>`
- Implementa cada método de consulta da interface filtrando a lista `database` herdada, reproduzindo o mesmo
comportamento esperado da implementação real (filtros, ordenação e paginação — utilize os utilitários de `/ext`)
- Implementa `removeFromContext(o)` para remover um item do banco de dados em memória
- Fornece métodos fábrica para criação de entidades mockadas, no padrão `mock<Entidade><N>()` (ex.: `mockUserAccount1()`),
com identificadores (`id`, `uuid`) fixos para que os testes sejam determinísticos. Dados auxiliares compartilhados
também devem ser expostos por métodos (ex.: `defaultMockedUsersPassword()`)
- Pode receber outros DAOs mockados por injeção de dependência para compor entidades relacionadas (ex.:
`MockedOrganizationDAO` utiliza `MockedUserAccountDAO` para definir o `owner` da organização)

O `BaseMockedDAO` fornece a estrutura comum a todos os DAOs mockados:
- `database` - Lista mutável que representa o estado do banco de dados em memória
- `clearContext()` - Limpa todo o estado do banco de dados em memória
- `addToContext(o)` - Adiciona um item ao banco de dados em memória
- `persist(o)` / `update(o)` - Implementações padrão de `DAO` que adicionam o item ao contexto / retornam o item
atualizado


