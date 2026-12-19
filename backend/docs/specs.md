# Atores do Projeto, Permissões & STL

<table>
<colgroup>
<col style="width: 19%" />
<col style="width: 28%" />
<col style="width: 51%" />
</colgroup>
<thead>
<tr>
<th>Ator</th>
<th>Descrição</th>
<th>Permissões</th>
</tr>
</thead>
<tbody>
<tr>
<td>Usuário Padrão</td>
<td>Representa o usuário final da plataforma</td>
<td><strong>*Não se aplica</strong></td>
</tr>
<tr>
<td>Ator de Organização</td>
<td><p>Representa um ator que age em nome de uma organização. Ele pode
ser:</p>
<ul>
<li><p>Membro de organização</p></li>
<li><p>Usuário Padrão dono de uma organização</p></li>
</ul></td>
<td><ul>
<li><p><strong>DONO_DE_ORGANIZAÇÃO:</strong> O ator poderá realizar
alterações de maior nível diretamente na organização. Apenas o Usuário
Padrão dono da organização possui essa permissão</p></li>
<li><p><strong>GERENTE_DE_MEMBROS:</strong> O ator poderá convidar e
remover membros para a organização. O Usuário Padrão dono da organização
sempre terá esta permissão, caso seja um membro a permissão deve ser
concedida</p></li>
<li><p><strong>PADRÃO:</strong> Definido automaticamente pelo fato do
ator ser um membro de uma organização</p></li>
</ul></td>
</tr>
<tr>
<td>Anônimo</td>
<td>Representa um usuário sem identificação ou registros na
plataforma</td>
<td><strong>*Não se aplica</strong></td>
</tr>
</tbody>
</table>

## STL (*Security Tier Level* / Nível de Patente de Segurança)

<table>
<colgroup>
<col style="width: 21%" />
<col style="width: 78%" />
</colgroup>
<thead>
<tr>
<th>Nível</th>
<th>Critérios</th>
</tr>
</thead>
<tbody>
<tr>
<td>1</td>
<td><ul>
<li><p>Sessão tem mais de 1 hora de idade, ou</p></li>
<li><p>IP do usuário solicitante é diferente do IP do criador da
sessão</p></li>
</ul></td>
</tr>
<tr>
<td>2</td>
<td><ul>
<li><p>Sessão tem até 1 hora de idade, e</p></li>
<li><p>IP do usuário solicitante é igual do IP do criador da
sessão</p></li>
</ul></td>
</tr>
<tr>
<td>3</td>
<td><ul>
<li><p>Sessão tem até 10 minutos de idade, e</p></li>
<li><p>IP do usuário solicitante é igual do IP do criador da
sessão</p></li>
</ul></td>
</tr>
</tbody>
</table>

# Aplicativos Desenvolvidos

<table>
<colgroup>
<col style="width: 50%" />
<col style="width: 50%" />
</colgroup>
<thead>
<tr>
<th>Aplicativo</th>
<th>Descrição</th>
</tr>
</thead>
<tbody>
<tr>
<td>Aplicativo Web</td>
<td><p>Aplicativo utilizado por Consumidores para ter interface com as
funcionalidades da plataforma.</p>
<p><strong>Plataforma</strong>: Navegadores de Internet</p>
<p><strong>Dispositivos alvo</strong>: Qualquer dispositivo com layout
para smartphone ou computadores pessoais com acesso à internet através
de navegadores</p></td>
</tr>
</tbody>
</table>

# Sistemas Desenvolvidos

| Sistema | Descrição |
|----|----|
| Back-End | Sistema criado para gerenciar as regras de negócio da plataforma. |

# Requisitos Funcionais do Sistema

## F – Convite de Membro de Organização

Representa um convite enviado para que um usuário dono de um
identificador eletrônico, como e-mails, possa ser convidado à participar
como **Membro de Organização**.

<table>
<colgroup>
<col style="width: 25%" />
<col style="width: 19%" />
<col style="width: 31%" />
<col style="width: 23%" />
</colgroup>
<thead>
<tr>
<th>Campo</th>
<th>Tipo</th>
<th>Descrição</th>
<th>Parâmetros</th>
</tr>
</thead>
<tbody>
<tr>
<td>Criado em</td>
<td>Data</td>
<td>Data de envio do convite</td>
<td><ul>
<li><p>Obrigatório</p></li>
</ul></td>
</tr>
<tr>
<td>Expira em</td>
<td>Data</td>
<td>Data em que o convite será expirado</td>
<td><ul>
<li><p>Obrigatório</p></li>
</ul></td>
</tr>
<tr>
<td>Enviado por</td>
<td>Usuário Padrão</td>
<td>Usuário que enviou o convite</td>
<td><ul>
<li><p>Obrigatório</p></li>
</ul></td>
</tr>
<tr>
<td>Organização</td>
<td>Organização</td>
<td>A organização que o usuário fará parte ao aceitar o convite</td>
<td><ul>
<li><p>Pode ser vazio</p></li>
</ul></td>
</tr>
<tr>
<td>E-mail</td>
<td>Texto / E-mail</td>
<td><p>O e-mail eletrônico do destinatário do convite.</p>
<p>O convidado deverá ter uma conta <strong>Usuário Padrão</strong> com
e-mail verificado que corresponda com o
<strong>E-mail</strong>.</p></td>
<td><ul>
<li><p>Obrigatório</p></li>
<li><p>Único em composição (Organização, E-mail)</p></li>
</ul></td>
</tr>
</tbody>
</table>

### ETF – Criar Convite de Membro de Organização \#C1AD27E6

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK </th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> C1AD27E6</td>
</tr>
<tr>
<td>Objetivo </td>
<td> Permite que o ator envie um convite</td>
</tr>
<tr>
<td>Aplicativos </td>
<td> Aplicativo Web</td>
</tr>
<tr>
<td>Ator </td>
<td>Ator de Organização</td>
</tr>
<tr>
<td>Permissão </td>
<td> GERENTE_DE_MEMBROS</td>
</tr>
<tr>
<td>Pré-Condições </td>
<td><ul>
<li><p>Uma organização deve ser previamente criada para receber o
convidado: #95634EE1</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxo do Usuário </td>
<td><ol type="1">
<li><p>Ator acessa interface da ETF</p></li>
<li><p>Ator informa os campos:</p>
<ol type="a">
<li><p>E-mail</p></li>
</ol></li>
<li><p>Ator confirma a operação</p></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>Um novo registro de <strong>Convite de Membro de
Organização</strong> deve ser criado</p></li>
<li><p>Um e-mail deve ser disparado para o <strong>E-mail</strong>
inserido convidado o usuário a participar da organização</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td><ul>
<li><p>RN01: Definir campos:</p>
<ul>
<li><p>Criado em: Data atual do servidor</p></li>
<li><p>Expira em: 7 dias após a <strong>Criado em</strong></p></li>
<li><p>Enviado por: Ator da ETF</p></li>
<li><p>Organização: organização associada ao ator da ETF</p></li>
<li><p>E-mail: E-mail inserido</p></li>
</ul></li>
<li><p>RN02: O E-mail deve ser único em composição com
(<strong>Organização,</strong> <strong>E-mail</strong>)</p></li>
<li><p>RN03: Um e-mail deve ser disparado para o E-mail inserido
contendo informações sobre o convite à organização. Ele deve ser
composto de:</p>
<ul>
<li><p>Design e Texto de ingresso à organização</p></li>
<li><p>Conter um link que o usuário poderá clicar para ingressar na
organização, acionando: #B8BA4312</p></li>
</ul></li>
</ul></td>
</tr>
<tr>
<td>Fluxos Alternativos </td>
<td><ul>
<li><p>RN02: Um <em>feedback</em> deve ser apresentado para o
ator</p></li>
</ul></td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Criar Membro de Organização através de convite #B8BA4312</p></li>
<li><p>Criar Organização #95634EE1</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>1 </td>
</tr>
</tbody>
</table>

### ETF – Excluir Convite de Membro de Organização \#8290984E

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK </th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> 8290984E</td>
</tr>
<tr>
<td>Objetivo </td>
<td> Permite que o ator exclua um convite</td>
</tr>
<tr>
<td>Aplicativos </td>
<td> Aplicativo Web</td>
</tr>
<tr>
<td>Ator </td>
<td>Ator de Organização</td>
</tr>
<tr>
<td>Permissão </td>
<td> GESTOR_DE_MEMBROS</td>
</tr>
<tr>
<td>Pré-Condições </td>
<td><ul>
<li><p>Um <strong>Convite de Membro da Organização</strong> deve ter
sido previamente selecionado para exclusão através da
ETF#C1195FB5</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxo do Usuário </td>
<td><ol type="1">
<li><p>Ator seleciona a opção de remover o <strong>Convite de Membro da
Organização</strong> selecionado</p></li>
<li><p>Ator confirma a operação</p></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>O convite deve ser removido do banco de dados</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td>*Não se aplica</td>
</tr>
<tr>
<td>Fluxos Alternativos </td>
<td>*Não se aplica</td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Listar/Ver Convites de Membro de Organização #C1195FB5</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td>*Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>1 </td>
</tr>
</tbody>
</table>

### ETF – Listar/Ver Convites de Membro de Organização \#C1195FB5

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK </th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> C1195FB5</td>
</tr>
<tr>
<td>Objetivo </td>
<td>Permite que ator visualize convites cadastrados em uma
organização</td>
</tr>
<tr>
<td>Aplicativos </td>
<td> Aplicativo Web</td>
</tr>
<tr>
<td>Ator </td>
<td>Ator de Organização</td>
</tr>
<tr>
<td>Permissão </td>
<td> GESTOR_DE_MEMBROS</td>
</tr>
<tr>
<td>Pré-Condições </td>
<td><ul>
<li><p>Um convite deve ter sido previamente cadastrado:
ETF#C1AD27E6</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxo do Usuário </td>
<td><ol type="1">
<li><p>Ator seleciona a <strong>Organização</strong> através da listagem
de organizações #6B76B398</p></li>
<li><p>Ator acessará a interface da ETF</p></li>
<li><p>Sistema listará os dados:</p>
<ol type="a">
<li><p>Exibindo:</p>
<ol type="i">
<li><p>Criado em</p></li>
<li><p>Expira em</p></li>
<li><p>Enviado por</p></li>
<li><p>E-mail</p></li>
</ol></li>
<li><p>Ator poderá filtrar por:</p>
<ol type="i">
<li><p>E-mail</p></li>
</ol></li>
<li><p>Ator poderá ordenar por:</p>
<ol type="i">
<li><p>Criado em</p></li>
<li><p>Expira em</p></li>
<li><p>E-mail</p></li>
</ol></li>
</ol></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>Dados de <strong>Convite de Membro de Organização</strong> deve
ser exibidos para o ator</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td><ul>
<li><p>RN01: Os dados devem ser paginados respeitando os seguintes
critérios:</p>
<ul>
<li><p>Limite de paginação: 30</p></li>
</ul></li>
<li><p>RN02: O ator deve conseguir realizar filtragem dos campos
descritos no fluxo</p></li>
<li><p>RN03: O ator deve conseguir ordenar os campos descritos no
fluxo</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxos Alternativos </td>
<td><ul>
<li><p>Caso nenhum dado esteja disponível para exibir:</p>
<ul>
<li><p>Mostrar um <em>feedback</em> para o ator</p></li>
<li><p>Apresentar a ETF#C1AD27E6 como <em>fallback</em></p></li>
</ul></li>
</ul></td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Criar Convite de Membro de Organização #C1AD27E6</p></li>
<li><p>Listar Organizações pertencentes ao Usuário Padrão solicitante
#6B76B398</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>1 </td>
</tr>
</tbody>
</table>

## F – Membro de Organização

Representa a associação de um **Usuário Padrão** com uma **Organização**
definindo-o como membro dela. Uma vez membro, o usuário, quando
devidamente permissionado, poderá realizar diversas ações em informações
contidas na organização.

<table>
<colgroup>
<col style="width: 25%" />
<col style="width: 19%" />
<col style="width: 31%" />
<col style="width: 23%" />
</colgroup>
<thead>
<tr>
<th>Campo</th>
<th>Tipo</th>
<th>Descrição</th>
<th>Parâmetros</th>
</tr>
</thead>
<tbody>
<tr>
<td>Criado em</td>
<td>Data</td>
<td>Data de ingresso do membro na organização</td>
<td><ul>
<li><p>Obrigatório</p></li>
</ul></td>
</tr>
<tr>
<td>Membro</td>
<td>Usuário Padrão</td>
<td>O usuário membro da organização</td>
<td><ul>
<li><p>Obrigatório</p></li>
</ul></td>
</tr>
<tr>
<td>Organização</td>
<td>Organização</td>
<td>A organização em que o usuário é membro</td>
<td><ul>
<li><p>Obrigatório</p></li>
<li><p>Único (Membro, Organização)</p></li>
</ul></td>
</tr>
<tr>
<td>Permissões</td>
<td><p>Enumeração /</p>
<p>Coleção /</p>
<p>Permissões de Membro de Organização</p></td>
<td>Uma coleção enumerada de permissões designadas atribuídas ao membro
da organização</td>
<td><ul>
<li><p>Pode ser vazio</p></li>
</ul></td>
</tr>
</tbody>
</table>

### ETF – Criar Membro de Organização através de convite \#B8BA4312

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK </th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> B8BA4312</td>
</tr>
<tr>
<td>Objetivo </td>
<td> Permite que o ator ingresso em uma <strong>Organização</strong>
como <strong>Membro de Organização</strong> através de um
<strong>Convite de Membro de Organização</strong></td>
</tr>
<tr>
<td>Aplicativos </td>
<td> Aplicativo Web</td>
</tr>
<tr>
<td>Ator </td>
<td>Usuário Padrão</td>
</tr>
<tr>
<td>Permissão </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Pré-Condições </td>
<td><ul>
<li><p>O ator deve ter criado uma conta: #0A59BC1A</p></li>
<li><p>Um convite deve ter sido enviado para o ator previamente:
#C1AD27E6</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxo do Usuário </td>
<td><ol type="1">
<li><p>Ator acessa a interface da ETF através do link enviado por e-mail
através de: #C1AD27E6</p></li>
<li><p>Ator confirma ingresso na organização</p></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>Um novo registro de <strong>Membro de Organização</strong> deve
ser criado na plataforma</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td><ul>
<li><p>RN01: Definir campos:</p>
<ul>
<li><p>Criado em: Data atual do servidor</p></li>
<li><p>Membro: O ator solicitante</p></li>
<li><p>Organização: a organização associada ao <strong>Convite de Membro
de Organização</strong> enviado por #C1AD27E6</p></li>
<li><p>Permissões: Vazio</p></li>
</ul></li>
<li><p>RN02: O campo (Membro, Organização) deve ser único, ou seja, caso
já tenha adentrado à organização um erro deve ser disparado</p></li>
<li><p>RN03: Caso o <strong>Convite de Membro de Organização</strong>
tenha expirado ou deletado um erro deve ser disparado</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxos Alternativos </td>
<td><ul>
<li><p>RN02: Um <em>feedback</em> deve ser exibido para o ator</p></li>
<li><p>RN03: Um <em>feedback</em> deve ser exibido para o ator</p></li>
<li><p>Caso o usuário acesse o link enviado por e-mail no ETF#C1AD27E6
tratar os seguintes cenários de exceção:</p>
<ul>
<li><p>Caso o ator não tenha logado no sistema:</p></li>
</ul></li>
</ul></td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Criar Convite de Membro de Organização #C1AD27E6</p></li>
<li><p>Criar Usuário Padrão #0A59BC1A</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td> </td>
</tr>
<tr>
<td>Versão </td>
<td>1 </td>
</tr>
</tbody>
</table>

### ETF – Editar Membro de Organização \#27573B85

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK </th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> 27573B85</td>
</tr>
<tr>
<td>Objetivo </td>
<td> Permite que o ator edite um membro de organização</td>
</tr>
<tr>
<td>Aplicativos </td>
<td> Aplicativo Web</td>
</tr>
<tr>
<td>Ator </td>
<td>Ator de Organização</td>
</tr>
<tr>
<td>Permissão </td>
<td>GERENTE_DE_MEMBROS</td>
</tr>
<tr>
<td>Pré-Condições </td>
<td><ul>
<li><p>Ator deve ter previamente selecionado um <strong>Membro de
Organização</strong> através da ETF#EAA7FDE0</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxo do Usuário </td>
<td><ol type="1">
<li><p>Ator seleciona a opção de editar o <strong>Membro de
Organização</strong> selecionado</p></li>
<li><p>Ator edita os campos:</p>
<ol type="a">
<li><p>Permissões</p></li>
</ol></li>
<li><p>Ator confirma a operação</p></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>O <strong>Membro de Organização</strong> selecionado deve ser
atualizado no banco de dados com os campos inseridos</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td>*Não se aplica</td>
</tr>
<tr>
<td>Fluxos Alternativos </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Listar Membros de Organização #EAA7FDE0</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>1 </td>
</tr>
</tbody>
</table>

### ETF – Listar Membros de Organização \#EAA7FDE0

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK </th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> EAA7FDE0</td>
</tr>
<tr>
<td>Objetivo </td>
<td> Permite que o ator liste os membros de uma organização</td>
</tr>
<tr>
<td>Aplicativos </td>
<td>Aplicativo Web</td>
</tr>
<tr>
<td>Ator </td>
<td>Ator de organização</td>
</tr>
<tr>
<td>Permissão </td>
<td>GERENTE_DE_MEMBROS</td>
</tr>
<tr>
<td>Pré-Condições </td>
<td><ul>
<li><p>Membros devem adentrar à organização: ETF#B8BA4312</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxo do Usuário </td>
<td><ol type="1">
<li><p>Ator seleciona a organização através da ETF: #6B76B398</p></li>
<li><p>Ator acessa a interface da ETF</p></li>
<li><p>Sistema listará os membros da organização:</p>
<ol type="a">
<li><p>Exibindo:</p>
<ol type="i">
<li><p>Nome (Membro. Nome)</p></li>
<li><p>E-mail (Membro. Email)</p></li>
<li><p>Criado em</p></li>
<li><p>Permissões</p></li>
</ol></li>
<li><p>Ator poderá filtrar por:</p>
<ol type="i">
<li><p>Em barra de pesquisa (Nome ou E-mail)</p></li>
<li><p>Permissões (múltiplas seleções)</p></li>
</ol></li>
<li><p>Ator poderá ordenar por:</p>
<ol type="i">
<li><p>Nome</p></li>
<li><p>E-mail</p></li>
<li><p>Criado em</p></li>
</ol></li>
</ol></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>Dados de Membros de Organização devem ser enviados para
ator</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td><ul>
<li><p>RN01: A busca deve ser paginada, considerando:</p>
<ul>
<li><p>Limite de itens por página: 30</p></li>
</ul></li>
<li><p>RN02: O ator apenas poderá buscar membros de organização que ele
é membro ou dono selecionada por ele</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxos Alternativos </td>
<td><ul>
<li><p>Caso nenhum membro de organização exista:</p>
<ul>
<li><p>Um <em>feedback</em> deve ser apresentado para o usuário</p></li>
<li><p>Sugerir <em>fallback</em> para ETF#C1AD27E6</p></li>
</ul></li>
</ul></td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Criar Convite de Membro de Organização #C1AD27E6</p></li>
<li><p>Criar Membro de Organização através de convite #B8BA4312</p></li>
<li><p>Listar Organizações pertencentes ao Usuário Padrão solicitante
#6B76B398</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>1 </td>
</tr>
</tbody>
</table>

### ETF – Remover Membro de Organização \#F6AB3509

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK </th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> F6AB3509</td>
</tr>
<tr>
<td>Objetivo </td>
<td>Permite que o ator remova um membro da organização</td>
</tr>
<tr>
<td>Aplicativos </td>
<td> Aplicativo Web</td>
</tr>
<tr>
<td>Ator </td>
<td>Ator de Organização</td>
</tr>
<tr>
<td>Permissão </td>
<td>GERENTE_DE_MEMBROS</td>
</tr>
<tr>
<td>Pré-Condições </td>
<td><ul>
<li><p>Ator deve ter previamente selecionado um <strong>Membro de
Organização</strong> através da ETF#EAA7FDE0</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxo do Usuário </td>
<td><ol type="1">
<li><p>Ator seleciona a opção de remover o <strong>Membro de
Organização</strong> selecionado</p></li>
<li><p>Ator confirma a operação</p></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>O <strong>Membro de Organização</strong> selecionado deve ser
removido do banco de dados</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td><ul>
<li><p>RN01: O ator deve ser membro ou dono da organização do
<strong>Membro de Organização</strong> selecionado</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxos Alternativos </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Listar Membros de Organização #EAA7FDE0</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>1 </td>
</tr>
</tbody>
</table>

## F – Organização

Uma organização é uma entidade que agrupa diversos membros que podem
operar em projetos compartilhados

<table>
<colgroup>
<col style="width: 25%" />
<col style="width: 19%" />
<col style="width: 31%" />
<col style="width: 23%" />
</colgroup>
<thead>
<tr>
<th>Campo</th>
<th>Tipo</th>
<th>Descrição</th>
<th>Parâmetros</th>
</tr>
</thead>
<tbody>
<tr>
<td>Criado em</td>
<td>Data</td>
<td>Data da criação da organização</td>
<td><ul>
<li><p>Obrigatório</p></li>
</ul></td>
</tr>
<tr>
<td>Nome</td>
<td>Texto</td>
<td>Nome da organização</td>
<td><ul>
<li><p>Obrigatório</p></li>
<li><p>Único em combinação com (Nome, Dono)</p></li>
<li><p>Deve ter no mínimo 3 caracteres</p></li>
<li><p>Até 80 caracteres</p></li>
<li><p>Não pode começar ou terminar com espaços em branco</p></li>
</ul></td>
</tr>
<tr>
<td>Dono</td>
<td>Usuário Padrão</td>
<td>O usuário dono da organização. É definido no ato da criação da
organização mas pode ser transferido para outro usuário</td>
<td><ul>
<li><p>Obrigatório</p></li>
</ul></td>
</tr>
</tbody>
</table>

### ETF – Criar Organização #95634EE1

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK </th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> 95634EE1</td>
</tr>
<tr>
<td>Objetivo </td>
<td> Permite que o ator crie uma organização em que ele seja dono</td>
</tr>
<tr>
<td>Aplicativos </td>
<td>Aplicativo Web</td>
</tr>
<tr>
<td>Ator </td>
<td>Usuário Padrão</td>
</tr>
<tr>
<td>Permissão </td>
<td>*Não se aplica</td>
</tr>
<tr>
<td>Pré-Condições </td>
<td><ul>
<li><p>A conta do usuário deve existir previamente: #0A59BC1A</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxo do Usuário </td>
<td><ol type="1">
<li><p>Ator acessa a interface da ETF</p></li>
<li><p>Ator insere os campos:</p>
<ol type="a">
<li><p>Nome da organização</p></li>
</ol></li>
<li><p>Ator confirma a operação</p></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>Uma nova <strong>Organização</strong> deve ser criada</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td><ul>
<li><p>RN01: Definir os campos para:</p>
<ul>
<li><p>Criado em: Data atual do servidor</p></li>
<li><p>Nome: O nome inserido pelo ator</p></li>
<li><p>Dono: O ator solicitante</p></li>
</ul></li>
<li><p>RN02: O ator solicitante pode ser dono de até 10
organizações. Caso já seja dono de 10 organizações, a operação deve ser
bloqueada (erro FORBIDDEN)</p></li>
<li><p>RN03: O campo (Nome, Dono) deve ser único</p></li>
<li><p>RN04: Validação dos campos:</p>
<ul>
<li><p>Nome da organização:</p>
<ul>
<li><p>Não pode ser vazio</p></li>
<li><p>Não pode começar ou terminar com espaços em branco</p></li>
<li><p>Deve ter no mínimo 3 caracteres</p></li>
<li><p>Deve ter até 80 caracteres</p></li>
</ul></li>
</ul></li>
</ul></td>
</tr>
<tr>
<td>Fluxos Alternativos </td>
<td><ul>
<li><p>RN02: Um <em>feedback</em> deve ser exibido para o ator</p></li>
<li><p>RN03: Um <em>feedback</em> deve ser exibido para o ator</p></li>
<li><p>RN04: Um <em>feedback</em> deve ser exibido para o ator</p></li>
</ul></td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Criar Usuário Padrão #0A59BC1A</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>2 </td>
</tr>
</tbody>
</table>

### ETF – Editar Organização \#913CC8B5 

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK </th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> 913CC8B5</td>
</tr>
<tr>
<td>Objetivo </td>
<td> Permite que ator edite dados da organização</td>
</tr>
<tr>
<td>Aplicativos </td>
<td>Aplicativo Web</td>
</tr>
<tr>
<td>Ator </td>
<td>Ator de Organização</td>
</tr>
<tr>
<td>Permissão </td>
<td> DONO_DE_ORGANIZAÇÃO</td>
</tr>
<tr>
<td>Pré-Condições </td>
<td><ul>
<li><p>A organização deve existir: #95634EE1</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxo do Usuário </td>
<td><ol type="1">
<li><p>Ator acessa a interface de listagem de organizações:
ETF#6B76B398</p></li>
<li><p>Ator seleciona a organização que deseja editar</p></li>
<li><p>Ator define os campos:</p>
<ol type="a">
<li><p>Nome</p></li>
</ol></li>
<li><p>Ator confirma a operação</p></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>A organização deve ser alterada no banco de dados</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td><ul>
<li><p>RN01: Validação dos campos:</p>
<ul>
<li><p>Nome da organização:</p>
<ul>
<li><p>Não pode ser vazio</p></li>
<li><p>Não pode começar ou terminar com espaços em branco</p></li>
<li><p>Deve ter no mínimo 3 caracteres</p></li>
<li><p>Deve ter até 80 caracteres</p></li>
</ul></li>
</ul></li>
<li><p>RN02: O campo (Nome, Dono) deve ser único, desconsiderando a
própria organização editada</p></li>
<li><p>RN03: Apenas o dono da organização (permissão
DONO_DE_ORGANIZAÇÃO) pode editá-la; caso contrário a operação deve ser
bloqueada (erro FORBIDDEN)</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxos Alternativos </td>
<td><ul>
<li><p>RN01: Um <em>feedback</em> deve ser apresentado para o
ator</p></li>
<li><p>RN02: Um <em>feedback</em> deve ser apresentado para o
ator</p></li>
<li><p>RN03: Um <em>feedback</em> deve ser apresentado para o
ator</p></li>
</ul></td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p> Criar Organização #95634EE1</p></li>
<li><p>Listar Organizações pertencentes ao Usuário Padrão solicitante
#6B76B398</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>2 </td>
</tr>
</tbody>
</table>

### ETF – Listar Organizações pertencentes ao Usuário Padrão solicitante \#6B76B398

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK </th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> #6B76B398</td>
</tr>
<tr>
<td>Objetivo </td>
<td> Permite que ator visualize dados de organizações em que ele é
membro</td>
</tr>
<tr>
<td>Aplicativos </td>
<td> Aplicativo Web</td>
</tr>
<tr>
<td>Ator </td>
<td> Usuário Padrão</td>
</tr>
<tr>
<td>Permissão </td>
<td>*Não se aplica</td>
</tr>
<tr>
<td>Pré-Condições </td>
<td><ul>
<li><p>Para poder visualizar dados de organização em que o ator faz
parte, ele deverá:</p>
<ul>
<li><p>Ser dono da organização ETF#95634EE1, ou</p></li>
<li><p>Ser membro da organização: ETF#B8BA4312</p></li>
</ul></li>
</ul></td>
</tr>
<tr>
<td>Fluxo do Usuário </td>
<td><ol type="1">
<li><p>Ator acessa interface da ETF</p></li>
<li><p>Sistema listará as organizações em que o ator é membro ou
dono:</p>
<ol type="a">
<li><p>Exibindo:</p>
<ol type="i">
<li><p>Nome</p></li>
</ol></li>
<li><p>Usuário poderá filtrar por:</p>
<ol type="i">
<li><p>Nome</p></li>
</ol></li>
<li><p>Usuário poderá ordenar por:</p>
<ol type="i">
<li><p>Nome</p></li>
</ol></li>
</ol></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>Dados de organizações devem ser exibidos para o ator
solicitante</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td><ul>
<li><p>RN01: Devem ser exibidos organizações na listagem, caso:</p>
<ul>
<li><p>O ator seja dono da organização</p></li>
<li><p>O ator seja um membro da organização</p></li>
</ul></li>
<li><p>RN02: Os dados da listagem devem ser paginados, respeitando os
critérios:</p>
<ul>
<li><p>Máximo de itens por página 30; quantidades maiores solicitadas
devem ser reduzidas para 30</p></li>
</ul></li>
</ul></td>
</tr>
<tr>
<td>Fluxos Alternativos </td>
<td><ul>
<li><p>Caso nenhum dado seja listado:</p>
<ul>
<li><p>Apresentar um <em>feedback</em> para o ator</p></li>
<li><p>Sugerir fluxo alternativo: Criar Organização #95634EE1</p></li>
</ul></li>
</ul></td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Criar Organização #95634EE1</p></li>
<li><p>Criar Membro de Organização através de convite #B8BA4312</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>2 </td>
</tr>
</tbody>
</table>

## F – Usuário Padrão

Representa o usuário padrão da plataforma

<table>
<colgroup>
<col style="width: 25%" />
<col style="width: 19%" />
<col style="width: 31%" />
<col style="width: 23%" />
</colgroup>
<thead>
<tr>
<th>Campo</th>
<th>Tipo</th>
<th>Descrição</th>
<th>Parâmetros</th>
</tr>
</thead>
<tbody>
<tr>
<td>Criado em</td>
<td>Data</td>
<td>Quando o usuário foi criado</td>
<td><ul>
<li><p>Obrigatório</p></li>
</ul></td>
</tr>
<tr>
<td>Email</td>
<td>Texto / E-mail</td>
<td>O endereço primário do usuário</td>
<td><ul>
<li><p>Obrigatório</p></li>
<li><p>Único</p></li>
</ul></td>
</tr>
<tr>
<td>Senha</td>
<td>Texto / Criptografado</td>
<td>A senha do usuário armazenada de forma segura</td>
<td><ul>
<li><p>Obrigatório</p></li>
</ul></td>
</tr>
<tr>
<td>Nome</td>
<td>Texto</td>
<td>Nome de identificação do usuário</td>
<td><ul>
<li><p>Obrigatório</p></li>
<li><p>Entre 1 e 80 caracteres</p></li>
</ul></td>
</tr>
<tr>
<td>Linguagem preferencial</td>
<td>Enumeração / Linguagens Suportadas</td>
<td>A linguagem escolhida pelo usuário que será utilizado para enviar
informativos em linguagem personalizada</td>
<td><ul>
<li><p>Obrigatório</p></li>
<li><p>Enumerado</p></li>
</ul></td>
</tr>
<tr>
<td>Data mínima de sessões</td>
<td>Data</td>
<td><p>Armazena a data mínima que as sessões do usuário padrão deve ter
desde sua emissão.</p>
<p>Este campo serve de mecanismo de segurança para que o usuário tenha
todas as sessões abertas revogadas requerendo autenticação
novamente</p></td>
<td><ul>
<li><p>Pode ser nulo</p></li>
</ul></td>
</tr>
</tbody>
</table>

### ETF – Alterar senha de usuário padrão \#22254D5B

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK</th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td>22254D5B</td>
</tr>
<tr>
<td>Objetivo </td>
<td> Permite que o ator troque a senha de sua conta</td>
</tr>
<tr>
<td>Aplicativos </td>
<td>Aplicativo Web</td>
</tr>
<tr>
<td>Ator </td>
<td> Usuário Padrão</td>
</tr>
<tr>
<td>Permissão </td>
<td>*Não se aplica</td>
</tr>
<tr>
<td>Pré-Condições </td>
<td><ul>
<li><p>A conta deve da senha alterada deve existir previamente:
#0A59BC1A</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxo do Usuário </td>
<td><ol type="1">
<li><p>Usuário acessa a interface da ETF</p></li>
<li><p>Usuário informa os campos:</p>
<ol type="a">
<li><p>Senha atual</p></li>
<li><p>Nova senha</p></li>
</ol></li>
<li><p>Usuário confirma a operação</p></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>A senha do ator solicitante deve ser alterada para a <strong>Nova
Senha</strong></p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td><ul>
<li><p>RN01: A <strong>Senha atual</strong> inserida pelo ator deve
conferir com a senha cadastrada no banco de dados</p></li>
<li><p>RN02: A <strong>Nova Senha</strong> deve atender todos os
critérios de segurança de #8E1F8C6C</p></li>
<li><p>RN03: A <strong>Senha atual</strong> deve ser diferente da
<strong>Nova Senha</strong></p></li>
<li><p>RN04: Deve definir os campos:</p>
<ul>
<li><p>Senha: Conforme inserido pelo usuário e criptografada conforme
ETS#D911B1C3</p></li>
</ul></li>
</ul></td>
</tr>
<tr>
<td>Fluxos Alternativos </td>
<td><ul>
<li><p>RN01: Um <em>feedback</em> deve ser informado para o
usuário</p></li>
<li><p>RN02: Um <em>feedback</em> deve ser informado para o
usuário</p></li>
<li><p>RN03: Um <em>feedback</em> deve ser informado para o
usuário</p></li>
</ul></td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Criar Usuário Padrão #0A59BC1A</p></li>
<li><p>Criptografar senha de Usuário Padrão #D911B1C3</p></li>
<li><p>Verificar senha segura de Usuário Padrão #8E1F8C6C</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>1 </td>
</tr>
</tbody>
</table>

### ETF – Criar Usuário Padrão \#0A59BC1A

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK</th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> 0A59BC1A</td>
</tr>
<tr>
<td>Objetivo </td>
<td> Permite que um usuário anônimo crie uma conta de Usuário Padrão na
plataforma</td>
</tr>
<tr>
<td>Aplicativos </td>
<td>Aplicativo Web</td>
</tr>
<tr>
<td>Ator </td>
<td> Anônimo</td>
</tr>
<tr>
<td>Permissão </td>
<td>*Não se aplica</td>
</tr>
<tr>
<td>Pré-Condições </td>
<td><ul>
<li><p>Ator deve enviar um e-mail de confirmação de posse de e-mail
eletrônico para que consiga criar uma conta de usuário:
#F8358859</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxo do Usuário </td>
<td><ol type="1">
<li><p>Usuário acessa a interface da ETF</p></li>
<li><p>Usuário insere os campos:</p>
<ol type="a">
<li><p>Nome</p></li>
<li><p>Senha</p></li>
<li><p>Linguagem preferencial</p></li>
<li><p>Código de Verificação (Obtido do e-mail de confirmação
#F8358859)</p></li>
<li><p>Token de Verificação (obtido do e-mail de confirmação
#F8358859)</p></li>
</ol></li>
<li><p>Usuário confirma a operação</p></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>Uma conta de <strong>Usuário Padrão</strong> deve ser
criada</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td><ul>
<li><p>Validação dos campos:</p>
<ul>
<li><p>Nome</p>
<ul>
<li><p>Obrigatório</p></li>
<li><p>Deve ter entre 1 e 80 caracteres</p></li>
</ul></li>
<li><p>Senha:</p>
<ul>
<li><p>Deve atender os critérios de #8E1F8C6C</p></li>
</ul></li>
<li><p>Linguagem preferencial</p>
<ul>
<li><p>Obrigatório</p></li>
<li><p>Deve ser um valor de <strong>Linguagens
Suportadas</strong></p></li>
</ul></li>
<li><p>Código de Verificação</p>
<ul>
<li><p>Obrigatório</p></li>
</ul></li>
<li><p>Token de Verificação</p>
<ul>
<li><p>Obrigatório</p></li>
</ul></li>
</ul></li>
<li><p>Definições de campos:</p>
<ul>
<li><p><strong>Criado em</strong>: Hora atual do servidor</p></li>
<li><p><strong>Email</strong>: Obtido do <strong>Token de
Verificação</strong></p></li>
<li><p><strong>Senha</strong>: Obtido do usuário e criptografado
conforme ETS#D911B1C3</p></li>
<li><p><strong>Nome</strong>: Obtido do usuário</p></li>
<li><p><strong>Linguagem preferencial</strong>: Obtido do
usuário</p></li>
<li><p><strong>Data mínima de sessões</strong>: Hora atual do
servidor</p></li>
</ul></li>
<li><p>O <strong>Código de Verificação</strong> deve ser usado para
checar a assinatura do <strong>Token em Validação</strong> em conjunto
de uma chave privada secreta</p></li>
<li><p>Se a combinação de <strong>Token de Verificação</strong> +
<strong>Código de Verificação</strong> for bem-sucedida o usuário poderá
proceder à criação de sua conta</p></li>
<li><p>O e-mail associado ao <strong>Token de Verificação</strong> deve
ser utilizado como e-mail da conta criada</p></li>
<li><p>O e-mail associado ao <strong>Token de Verificação</strong> deve
ser único na plataforma</p></li>
<li><p>A senha deve ser armazenada criptografada no sistema com
algoritmo seguro</p></li>
</ul></td>
</tr>
</tbody>
</table>

(continua)

(continuação)

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Fluxos Alternativos </th>
<th><ul>
<li><p>Caso haja erros de validação dos campos:</p>
<ul>
<li><p>Um <em>feedback</em> deve ser apresentado para o usuário</p></li>
</ul></li>
<li><p>Um erro de credenciais inválidas deve ser apresentado caso o
usuário insira errado um dos campos:</p>
<ul>
<li><p>Código de Verificação</p></li>
<li><p>Token de Verificação</p></li>
</ul></li>
</ul></th>
</tr>
</thead>
<tbody>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Criptografar senha de Usuário Padrão #D911B1C3</p></li>
<li><p>Enviar e-mail de confirmação de e-mail #F8358859</p></li>
<li><p>Verificar senha segura de Usuário Padrão #8E1F8C6C</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td>*Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>1 </td>
</tr>
</tbody>
</table>

### ETS – Criptografar senha de Usuário Padrão \#D911B1C3

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK </th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> D911B1C3</td>
</tr>
<tr>
<td>Objetivo </td>
<td> Criptografa uma senha inserida</td>
</tr>
<tr>
<td>Serviço </td>
<td>Back-End</td>
</tr>
<tr>
<td>Gatilho </td>
<td><ul>
<li><p>Ao criar um usuário: #0A59BC1A</p></li>
<li><p>Ao alterar a senha de um usuário: #22254D5B</p></li>
</ul></td>
</tr>
<tr>
<td>Inputs </td>
<td><ul>
<li><p>Senha: Texto – A senha que será criptografada</p></li>
</ul></td>
</tr>
<tr>
<td>Pré-Condições </td>
<td>*Não se aplica</td>
</tr>
<tr>
<td>Fluxo do Sistema </td>
<td><ol type="1">
<li><p>Criptografa a senha utilizando algoritmo <em>Bcrypt</em> com
<em>salt</em> gerado em de no mínimo 10 iterações</p></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>Uma versão <em>hasheada</em> da senha em BCrypt</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td>*Não se aplica</td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Alterar senha de usuário padrão #22254D5B</p></li>
<li><p>Criar Usuário Padrão #0A59BC1A</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>1 </td>
</tr>
</tbody>
</table>

### ETF – Enviar e-mail de confirmação de e-mail \#F8358859

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK </th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> F8358859</td>
</tr>
<tr>
<td>Objetivo </td>
<td> Permite que o ator envie um e-mail de confirmação de posse de um
endereço de e-mail. Tal e-mail permite que o ator possa, por exemplo,
criar uma conta de usuário padrão</td>
</tr>
<tr>
<td>Aplicativos </td>
<td>Aplicativo Web</td>
</tr>
<tr>
<td>Ator </td>
<td>Anônimo</td>
</tr>
<tr>
<td>Permissão </td>
<td>*Não se aplica</td>
</tr>
<tr>
<td>Pré-Condições </td>
<td>*Não se aplica</td>
</tr>
<tr>
<td>Fluxo do Usuário </td>
<td><ol type="1">
<li><p>Ator acessa a interface da ETF</p></li>
<li><p>Ator informa:</p>
<ol type="a">
<li><p>E-mail que receberá o e-mail de confirmação</p></li>
</ol></li>
<li><p>Ator confirma a operação</p></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>Um e-mail deve ser enviado para o endereço de e-mail informado
com instruções para a confirmação de e-mail</p></li>
<li><p>Deve acionar o fluxo de criação de conta de usuário padrão:
#0A59BC1A</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td><ul>
<li><p>Caso o e-mail informado já pertença à outra conta um aviso deve
ser disparado para o ator</p></li>
<li><p>Deve ser gerado um código de 8 dígitos aleatório que dure 15
minutos que ao ser informado pelo ator permite criar uma conta na
plataforma</p></li>
<li><p>Deve ser gerado um token de verificação anexado ao e-mail que
autentique o usuário dono do e-mail</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxos Alternativos </td>
<td><ul>
<li><p>Caso o e-mail informado já pertença à outra conta:</p>
<ul>
<li><p>Um <em>feedback</em> deve ser enviado para o usuário</p></li>
</ul></li>
</ul></td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Criar Usuário Padrão #0A59BC1A</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td>*Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>1 </td>
</tr>
</tbody>
</table>

### ETF – Enviar e-mail de troca de senha \#0EA0C547

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK </th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> #0EA0C547</td>
</tr>
<tr>
<td>Objetivo </td>
<td> Permite o ator a enviar um e-mail de troca de senha</td>
</tr>
<tr>
<td>Aplicativos </td>
<td>Aplicativo Web</td>
</tr>
<tr>
<td>Ator </td>
<td>Anônimo</td>
</tr>
<tr>
<td>Permissão </td>
<td>*Não se aplica</td>
</tr>
<tr>
<td>Pré-Condições </td>
<td><ul>
<li><p>Uma conta de usuário padrão deve ser previamente criada:
#0A59BC1A</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxo do Usuário </td>
<td><ol type="1">
<li><p>Ator acessa a interface da ETF</p></li>
<li><p>Ator informa os campos:</p>
<ol type="a">
<li><p>E-mail da conta</p></li>
</ol></li>
<li><p>Ator confirma a operação</p></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>Um e-mail de recuperação de senha deve ser enviado para o e-mail
informado pelo ator</p></li>
<li><p>Um <em>feedback</em> de sucesso deve ser apresentado para o
usuário</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td><ul>
<li><p>RN01: O e-mail deve ser enviado somente se pertence a uma conta de
<strong>Usuário Padrão</strong></p></li>
<li><p>RN02: Deve ser anexado ao <em>e-mail</em> um link contendo um
<em>token</em> de troca de senha que identifica a conta de
<strong>Usuário Padrão</strong> pelo seu identificador único público
(UUID) e expira 15 minutos após sua emissão</p></li>
<li><p>RN03: Ao utilizar o <em>token</em> para redefinir a senha, o ator
informa a <strong>Nova Senha</strong>, que deve atender todos os
critérios de segurança de #8E1F8C6C e ser criptografada conforme
ETS#D911B1C3</p></li>
<li><p>RN04: O <em>token</em> de troca de senha deve ter assinatura
válida, não estar expirado e ser do tipo <em>token</em> de troca de
senha; <em>tokens</em> de outros tipos (ex.: <em>token</em> de
autenticação ETS#70F393E8) não são aceitos</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxos Alternativos </td>
<td><ul>
<li><p>RN03: Caso a <strong>Nova Senha</strong> não atenda os critérios
de segurança, um <em>feedback</em> deve ser informado para o
usuário</p></li>
<li><p>RN04: Caso o <em>token</em> seja inválido, expirado ou de outro
tipo, a redefinição é recusada e um <em>feedback</em> deve ser
informado para o usuário</p></li>
</ul></td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Criar Usuário Padrão #0A59BC1A</p></li>
<li><p>Criptografar senha de Usuário Padrão #D911B1C3</p></li>
<li><p>Verificar senha segura de Usuário Padrão #8E1F8C6C</p></li>
<li><p>Gerar token de autenticação para Usuário Padrão #70F393E8</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>2 </td>
</tr>
</tbody>
</table>

### ETS – Gerar token de autenticação para Usuário Padrão \#70F393E8

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK </th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> 70F393E8</td>
</tr>
<tr>
<td>Objetivo </td>
<td> Cria um token de autenticação para um <strong>Usuário
Padrão</strong></td>
</tr>
<tr>
<td>Serviço </td>
<td>Back-End</td>
</tr>
<tr>
<td>Gatilho </td>
<td><ul>
<li><p>Ao realizar login no sistema: #6358B316</p></li>
</ul></td>
</tr>
<tr>
<td>Inputs </td>
<td><ul>
<li><p><strong>Sessão</strong>: Sessão de <em>refresh token</em> do
<strong>Usuário Padrão</strong> (ETS#D298B5DA)</p></li>
<li><p><strong>Data de expiração</strong>: Data</p></li>
<li><p><strong>Perfis</strong>: Lista de perfis do cliente</p></li>
</ul></td>
</tr>
<tr>
<td>Pré-Condições </td>
<td><ul>
<li><p>O usuário deve existir no banco de dados: #0A59BC1A</p></li>
<li><p>A sessão de <em>refresh token</em> do usuário deve existir:
#D298B5DA</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxo do Sistema </td>
<td><ol type="1">
<li><p>Sistema gera um <em>token</em> JWT, assinado com HMAC-SHA512, com
os seguintes atributos</p>
<ol type="a">
<li><p><em>Claims</em> personalizados:</p>
<ol type="i">
<li><p><em>roles:</em> <strong>Perfis</strong></p></li>
<li><p><em>sessionId:</em> O identificador da
<strong>Sessão</strong></p></li>
<li><p><em>userId:</em> O identificador único público do
<strong>Usuário</strong> dono da <strong>Sessão</strong></p></li>
</ol></li>
<li><p><em>Claims</em> padrão:</p>
<ol type="i">
<li><p><em>issuer:</em> Emissor de <em>tokens</em> do sistema</p></li>
<li><p><em>subject:</em> AuthenticationToken/1.0</p></li>
<li><p><em>issuedAt:</em> Data atual do servidor</p></li>
<li><p>expiresAt: <strong>Data de expiração</strong></p></li>
</ol></li>
</ol></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>O token de sessão deve ser emitido e retornado</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td><ul>
<li><p>RN01: A <strong>Data de expiração</strong> deve ser 15 minutos
após a data de emissão</p></li>
<li><p>RN02: A <strong>Data de expiração</strong> não pode ser anterior
à data de emissão; caso seja, um erro deve ser disparado</p></li>
</ul></td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Criar Usuário Padrão #0A59BC1A</p></li>
<li><p>Realizar login de Usuário Padrão através de e-mail e senha
#6358B316</p></li>
<li><p>Gerar token <em>refresh</em> para dispositivo de Usuário Padrão
#D298B5DA</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>2 </td>
</tr>
</tbody>
</table>

### ETS – Gerar token *refresh* para dispositivo de Usuário Padrão \#D298B5DA

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK </th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> D298B5DA</td>
</tr>
<tr>
<td>Objetivo </td>
<td><p>Cria um <em>token</em> do tipo <em>refresh token</em> que deve
ser armazenado de forma segura no dispositivo do usuário. Através deste
<em>token</em> será possível emitir novos <em>tokens</em> de
autenticação (ETS#70F393E8) para o usuário sem que ele insira
credenciais.</p>
<p>Este <em>token</em> tem um tempo de expiração que, uma vez excedido,
impossibilitará o usuário de gerar novos <em>tokens</em> obrigando-o a
autenticar-se com credenciais novamente.</p></td>
</tr>
<tr>
<td>Serviço </td>
<td>Back-End</td>
</tr>
<tr>
<td>Gatilho </td>
<td><ul>
<li><p>Ao realizar login no sistema: #6358B316</p></li>
</ul></td>
</tr>
<tr>
<td>Inputs </td>
<td><ul>
<li><p><strong>Usuário</strong>: Usuário Padrão</p></li>
<li><p><strong>Duração da sessão</strong>: Duração</p></li>
<li><p><strong>Endereço IP de origem</strong>: Texto – O endereço IP do
cliente que solicitou a criação</p></li>
<li><p><strong>Agente de usuário</strong> (opcional):</p>
<ul>
<li><p><strong>Nome do agente de usuário</strong>: Texto</p></li>
<li><p><strong>Tipo do agente de usuário</strong>: Enumeração /
<strong>Tipos de Agente de Usuário</strong></p></li>
</ul></li>
<li><p><strong>Perfis</strong>: Lista de perfis do cliente</p></li>
</ul></td>
</tr>
<tr>
<td>Pré-Condições </td>
<td><ul>
<li><p>O usuário deve existir no banco de dados: #0A59BC1A</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxo do Sistema </td>
<td><ol type="1">
<li><p>Sistema gera um <strong>Código de autenticação</strong> aleatório
de 64 caracteres (letras maiúsculas, letras minúsculas e
dígitos)</p></li>
<li><p>Sistema cria uma sessão de <em>refresh token</em> com os
seguintes dados:</p>
<ol type="a">
<li><p><strong>Identificador da sessão</strong>: Um UUID aleatório
(único)</p></li>
<li><p><strong>Usuário</strong>: <strong>Usuário</strong></p></li>
<li><p><strong>Código de autenticação atual</strong>: O
<strong>Código de autenticação</strong> criptografado (hash
bcrypt)</p></li>
<li><p><strong>Código de autenticação anterior</strong>: Vazio</p></li>
<li><p><strong>Data de emissão</strong>: Data atual do servidor</p></li>
<li><p><strong>Data de expiração</strong>: <strong>Data de
emissão</strong> + <strong>Duração da sessão</strong></p></li>
<li><p><strong>Endereço IP de origem</strong>: <strong>Endereço IP de
origem</strong></p></li>
<li><p><strong>Nome do agente de usuário</strong>: <strong>Nome do
agente de usuário</strong></p></li>
<li><p><strong>Tipo do agente de usuário</strong>: <strong>Tipo do
agente de usuário</strong></p></li>
</ol></li>
<li><p>Sistema remove do banco de dados todas as sessões de <em>refresh
token</em> expiradas</p></li>
<li><p>Sistema persiste a sessão criada no banco de dados</p></li>
<li><p>Sistema gera um <em>token</em> JWT, assinado com HMAC-SHA512, com
os seguintes atributos</p>
<ol type="a">
<li><p><em>Claims</em> personalizados:</p>
<ol type="i">
<li><p><em>authCode:</em> O <strong>Código de autenticação</strong> (em
texto puro)</p></li>
<li><p><em>originalClientIpAddress:</em> <strong>Endereço IP de
origem</strong></p></li>
<li><p><em>roles:</em> <strong>Perfis</strong></p></li>
<li><p><em>sessionId:</em> O <strong>Identificador da
sessão</strong></p></li>
<li><p><em>userId:</em> O identificador único público do
<strong>Usuário</strong></p></li>
</ol></li>
<li><p><em>Claims</em> padrão:</p>
<ol type="i">
<li><p><em>issuer:</em> Emissor de <em>tokens</em> do sistema</p></li>
<li><p><em>subject:</em> RefreshToken/1.0</p></li>
<li><p><em>issuedAt:</em> <strong>Data de emissão</strong> da
sessão</p></li>
<li><p>expiresAt: <strong>Data de expiração</strong> da sessão</p></li>
</ol></li>
</ol></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>A sessão de <em>refresh token</em> deve ser persistida no banco
de dados</p></li>
<li><p>O token de sessão deve ser emitido e retornado</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td><ul>
<li><p>RN01: A <strong>Duração da sessão</strong> deve ser de 7
dias</p></li>
<li><p>RN02: O <strong>Código de autenticação</strong> não pode ser
armazenado em texto puro; apenas o seu <em>hash</em> deve ser
persistido</p></li>
<li><p>RN03: O <strong>Endereço IP de origem</strong> é obrigatório;
caso não seja informado, um erro deve ser disparado</p></li>
<li><p>RN04: O <strong>Nome do agente de usuário</strong> deve conter no
máximo 255 caracteres; caso contrário, um erro deve ser
disparado</p></li>
<li><p>RN05: Caso o <strong>Tipo do agente de usuário</strong> não seja
informado, deve ser utilizado UNKNOWN</p></li>
</ul></td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Gerar token de autenticação para Usuário Padrão
#70F393E8</p></li>
<li><p>Realizar login de Usuário Padrão através de e-mail e senha
#6358B316</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>2 </td>
</tr>
</tbody>
</table>

### ETF – Realizar login de Usuário Padrão através de e-mail e senha \#6358B316

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK </th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> #6358B316</td>
</tr>
<tr>
<td>Objetivo </td>
<td> Permite que o ator realize login de uma conta <strong>Usuário
Padrão</strong> no sistema</td>
</tr>
<tr>
<td>Aplicativos </td>
<td>Aplicativo Web</td>
</tr>
<tr>
<td>Ator </td>
<td>Anônimo</td>
</tr>
<tr>
<td>Permissão </td>
<td>*Não se aplica</td>
</tr>
<tr>
<td>Pré-Condições </td>
<td><ul>
<li><p>Uma conta <strong>Usuário Padrão</strong> deve existir
previamente: #0A59BC1A</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxo do Usuário </td>
<td><ol type="1">
<li><p>Ator acessa interface da ETF</p></li>
<li><p>Ator informa os campos:</p>
<ol type="a">
<li><p>E-mail</p></li>
<li><p>Senha</p></li>
</ol></li>
<li><p>Ator pode informar os campos:</p>
<ol type="a">
<li><p>Confiar minhas credenciais neste dispositivo</p></li>
</ol></li>
<li><p>Ator confirma a operação</p></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>Credencias de acesso devem ser geradas para que o ator acesse o
sistema como <strong>Usuário Padrão</strong> através de
ETS#70F393E8</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td><ul>
<li><p>RN01: Caso não exista um <strong>Usuário Padrão</strong> com o
<strong>E-mail</strong> inserido um erro deve ser disparado</p></li>
<li><p>RN02: Caso a <strong>Senha</strong> informada não confira com a
do <strong>Usuário Padrão</strong> identificado pelo
<strong>E-mail</strong> um erro deve ser disparado</p></li>
<li><p>RN03: A sessão de login deve ser gerenciar por token gerado por
ETS#70F393E8:</p>
<ul>
<li><p><strong>Sessão</strong>: A sessão de <em>refresh token</em>
(ETS#D298B5DA) criada neste login para o usuário identificado pela
combinação de <strong>E-mail</strong> e <strong>Senha</strong></p></li>
<li><p><strong>Data de expiração</strong>: 15 minutos após a data
atual</p></li>
<li><p><strong>Perfis</strong>: Nenhum</p></li>
</ul></li>
<li><p>RN04: Caso o usuário tenha marcado a opção “<strong>Confiar
minhas credenciais neste dispositivo”: Gerar um token refresh token que
será armazenado no dispositivo:</strong></p>
<ul>
<li><p><strong>Usuário</strong>: Usuário identificado pela combinação de
<strong>E-mail</strong> e <strong>Senha</strong></p></li>
<li><p><strong>Data de expiração</strong>: 7 dias após a data
atual</p></li>
<li><p><strong>Identificador do Cliente</strong>: Um código de até 32
caracteres aleatórios gerado do cliente</p></li>
<li><p><strong>Nome do Cliente</strong>: Concatenar” &lt;Navegador do
usuário&gt; + , + &lt;SO&gt;”</p></li>
</ul></li>
</ul></td>
</tr>
<tr>
<td>Fluxos Alternativos </td>
<td><ul>
<li><p>RN01, RN02: Um feedback deve ser disparado para o ator</p></li>
</ul></td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Criar Usuário Padrão #0A59BC1A</p></li>
<li><p>Gerar token de autenticação para Usuário Padrão
#70F393E8</p></li>
<li><p>Gerar token <em>refresh</em> para dispositivo de Usuário Padrão
#D298B5DA</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>2 </td>
</tr>
</tbody>
</table>

### ETF – Realizar login de Usuário Padrão através de *refresh token* \#BF496692

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK </th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> BF496692</td>
</tr>
<tr>
<td>Objetivo </td>
<td> Permite que aplicações cliente mantenham a conexão do usuário
conectada gerando novos <em>tokens</em> de autenticação</td>
</tr>
<tr>
<td>Serviço </td>
<td> Aplicativo Web</td>
</tr>
<tr>
<td>Gatilho </td>
<td><ul>
<li><p>A cada 30 minutos</p></li>
<li><p>Quando a aplicação for carregada</p></li>
</ul></td>
</tr>
<tr>
<td>Inputs </td>
<td><ul>
<li><p>Refesh Token: Texto / Token – O token gerado por ETS#D298B5DA
durante o processo de login ETF#6358B316, ou o último Refresh Token
retornado por esta especificação após a rotação</p></li>
</ul></td>
</tr>
<tr>
<td>Pré-Condições </td>
<td><ul>
<li><p>O Refresh Token deve ter sido gerado e armazenado em um
dispositivo de confiança do ator através do processo de login:
ETF#6358B316</p></li>
</ul></td>
</tr>
<tr>
<td>Fluxo do Sistema </td>
<td><ol type="1">
<li><p>Aplicativo envia o <em>token refresh</em> para realizar
login</p></li>
<li><p>Sistema valida e decodifica o token extraindo os campos:</p>
<ol type="a">
<li><p><em>Claims</em> personalizados:</p>
<ol type="i">
<li><p><em><strong>authCode</strong>:</em> O código de autenticação do
<em>token</em></p></li>
<li><p><em><strong>originalClientIpAddress</strong>:</em> O endereço IP
do cliente</p></li>
<li><p><em><strong>roles</strong>:</em> Os perfis do cliente</p></li>
<li><p><em><strong>sessionId</strong>:</em> O identificador da sessão de
<em>refresh token</em></p></li>
<li><p><strong>userId</strong>: O identificador único público do
<strong>Usuário</strong></p></li>
</ol></li>
<li><p><em>Claims</em> padrão:</p>
<ol type="i">
<li><p><em><strong>issuedAt</strong>:</em> Data de emissão</p></li>
<li><p><strong>expiresAt</strong>: <strong>Data de
expiração</strong></p></li>
</ol></li>
</ol></li>
<li><p>Sistema localiza a sessão de <em>refresh token</em> identificada
pelo <strong>sessionId</strong></p></li>
<li><p>Sistema compara o <strong>authCode</strong> com o código de
autenticação atual armazenado na sessão</p></li>
<li><p>Sistema rotaciona o código de autenticação da sessão:</p>
<ol type="a">
<li><p>Gera um novo código de autenticação aleatório de 64 caracteres
(letras maiúsculas, letras minúsculas e dígitos)</p></li>
<li><p><strong>Código de autenticação anterior</strong>: O código de
autenticação atual da sessão</p></li>
<li><p><strong>Código de autenticação atual</strong>: O novo código de
autenticação criptografado (<em>hash</em> bcrypt)</p></li>
<li><p><strong>Data de emissão</strong>: Data atual do servidor</p></li>
<li><p><strong>Data de expiração</strong>: 7 dias após a
<strong>Data de emissão</strong></p></li>
</ol></li>
<li><p>Sistema remove do banco de dados todas as sessões de <em>refresh
token</em> expiradas e atualiza a sessão rotacionada</p></li>
<li><p>Sistema gera um novo <em>token</em> de autenticação ETS#70F393E8,
passando:</p>
<ol type="a">
<li><p><strong>Sessão</strong>: A sessão rotacionada</p></li>
<li><p><strong>Data de expiração</strong>: 15 minutos após a data
atual</p></li>
<li><p><strong>Perfis</strong>: Nenhum</p></li>
</ol></li>
<li><p>Sistema gera um novo <em>refresh token</em> JWT para a sessão
rotacionada, com os mesmos atributos definidos em ETS#D298B5DA, sendo
<strong>authCode</strong> o novo código de autenticação e
<strong>originalClientIpAddress</strong> o endereço IP do cliente desta
requisição</p></li>
<li><p>Sistema retorna o novo <em>token</em> de autenticação e o novo
<em>refresh token</em> ao aplicativo</p></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>Um novo token de autenticação deve ser gerado:
ETS#70F393E8</p></li>
<li><p>O código de autenticação da sessão de <em>refresh token</em> deve
ser rotacionado, invalidando o Refresh Token recebido</p></li>
<li><p>Um novo Refresh Token deve ser emitido e retornado ao
aplicativo</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td><ul>
<li><p>O Refresh Token recebido deve ter sus assinatura válida</p></li>
<li><p>O Refresh Token não pode estar expirado</p></li>
<li><p>Caso a data de emissão do Refresh Token seja menor do que a
<strong>Data mínima de sessões</strong> do usuário um erro deve ser
disparado</p></li>
<li><p>Caso o Refresh Token não seja enviado, um erro de acesso não
autenticado deve ser disparado</p></li>
<li><p>Caso não exista uma sessão de <em>refresh token</em> identificada
pelo <strong>sessionId</strong> do Refresh Token, um erro de credenciais
inválidas deve ser disparado</p></li>
<li><p>Detecção de reuso: caso o <strong>authCode</strong> do Refresh
Token não confira com o código de autenticação atual da sessão (por
exemplo, um Refresh Token já rotacionado sendo reutilizado), a sessão
deve ser revogada (removida do banco de dados) e um erro de credenciais
inválidas deve ser disparado</p></li>
<li><p>Rotação: a cada uso válido do Refresh Token, o código de
autenticação da sessão deve ser substituído por um novo e a
<strong>Data de expiração</strong> da sessão deve ser renovada para 7
dias após a data atual; o Refresh Token anterior deixa de ser
aceito</p></li>
</ul></td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Gerar token de autenticação para Usuário Padrão
#70F393E8</p></li>
<li><p>Gerar token refresh para dispositivo de Usuário Padrão
#D298B5DA</p></li>
<li><p>Realizar login de Usuário Padrão através de e-mail e senha
#6358B316</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>2 </td>
</tr>
</tbody>
</table>

### ETS – Verificar senha segura de Usuário Padrão \#8E1F8C6C

<table style="width:100%;">
<colgroup>
<col style="width: 23%" />
<col style="width: 76%" />
</colgroup>
<thead>
<tr>
<th>Status </th>
<th>OK </th>
</tr>
</thead>
<tbody>
<tr>
<td>RFID </td>
<td> 8E1F8C6C</td>
</tr>
<tr>
<td>Objetivo </td>
<td> Verifica se uma determinada senha atribuída a uma conta de Usuário
Padrão é considerada segura</td>
</tr>
<tr>
<td>Serviço </td>
<td>Back-End</td>
</tr>
<tr>
<td>Gatilho </td>
<td><ul>
<li><p>Ao criar uma conta de usuário padrão: #0A59BC1A</p></li>
<li><p>Ao alterar a senha de um usuário padrão: #22254D5B</p></li>
</ul></td>
</tr>
<tr>
<td>Inputs </td>
<td><ul>
<li><p>Senha</p></li>
</ul></td>
</tr>
<tr>
<td>Pré-Condições </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Fluxo do Sistema </td>
<td><ol type="1">
<li><p>Recebe a senha</p></li>
<li><p>Realizar as verificações de critério de segurança
<strong>conforme regras de negócio</strong></p></li>
<li><p>Retorna um valor <em>booleano</em> indicando se a senha é ou não
segura</p></li>
</ol></td>
</tr>
<tr>
<td>Pós-Condições </td>
<td><ul>
<li><p>É retornado um valor <em>booleano</em> indicando se a senha é ou
não segura</p></li>
</ul></td>
</tr>
<tr>
<td>Regras de negócio </td>
<td><ul>
<li><p>A senha deve conter pelo menos 1 caractere de a-z
(minúsculo)</p></li>
<li><p>A senha deve conter pelo menos 1 caractere de A-Z
(maiúsculo)</p></li>
<li><p>A senha deve conter pelo menos 1 caractere de 0-9
(dígito)</p></li>
<li><p>A senha deve conter pelo menos 1 caractere que não atenda nenhum
dos critérios acima</p></li>
</ul></td>
</tr>
<tr>
<td>Requisitos Relacionados </td>
<td><ul>
<li><p>Alterar senha de usuário padrão #22254D5B</p></li>
<li><p>Criar Usuário Padrão #0A59BC1A</p></li>
</ul></td>
</tr>
<tr>
<td>Anexos </td>
<td> *Não se aplica</td>
</tr>
<tr>
<td>Versão </td>
<td>1 </td>
</tr>
</tbody>
</table>

## Enumerações

### Linguagens Suportadas

| Nome  | Descrição                                |
|-------|------------------------------------------|
| PT_BR | Suporte à linguage Portuguesa Brasileira |

### Métodos de Autenticação

| Nome | Descrição |
|----|----|
| USER_CREDENTIALS_EMAIL_AND_PASSWORD | Determina que o método de autenticação utilizado foi de credenciais de usuário identificado por e-mail e senha |
| USER_DEVICE_REFRESH_TOKEN | Determina que o método de autenticação utilizado foi de *refresh token* de um dispositivo autorizado |

### Permissões de Membro de Organização

| Nome | Descrição |
|----|----|
| GERENTE_DE_MEMBROS | Atribui permissões para gerenciar membros em uma organização. Veja a seção de [permissões](#atores-do-projeto-permissões-stl) para mais detalhes |

### Tipos de Agente de Usuário

| Nome | Descrição |
|----|----|
| UNKNOWN | O cliente não identificou o tipo do agente de usuário |
| WEB_BROWSER | O agente de usuário é um navegador web |

## Templates 

### ETF – Especificação Técnica de Funcionalidade 

| Status                   | OK  |
|--------------------------|-----|
| RFID                     |     |
| Objetivo                 |     |
| Aplicativos              |     |
| Ator                     |     |
| Permissão                |     |
| Pré-Condições            |     |
| Fluxo do Usuário         |     |
| Pós-Condições            |     |
| Regras de negócio        |     |
| Fluxos Alternativos      |     |
| Requisitos Relacionados  |     |
| Anexos                   |     |
| Versão                   | 1   |

 

 

### ETS – Especificação Técnica Sistêmica 

| Status                   | OK  |
|--------------------------|-----|
| RFID                     |     |
| Objetivo                 |     |
| Serviço                  |     |
| Gatilho                  |     |
| Inputs                   |     |
| Pré-Condições            |     |
| Fluxo do Sistema         |     |
| Pós-Condições            |     |
| Regras de negócio        |     |
| Requisitos Relacionados  |     |
| Anexos                   |     |
| Versão                   | 1   |
