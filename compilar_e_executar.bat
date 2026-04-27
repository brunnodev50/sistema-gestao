@echo off
chcp 65001 > nul
echo Compilando...

if not exist "out" mkdir out

set CP=lib\sqlite-jdbc.jar

javac -encoding UTF-8 -cp %CP% -d out ^
  src\main\java\com\sistema\SessaoAtual.java ^
  src\main\java\com\sistema\model\Cliente.java ^
  src\main\java\com\sistema\model\Funcionario.java ^
  src\main\java\com\sistema\model\Fornecedor.java ^
  src\main\java\com\sistema\model\Produto.java ^
  src\main\java\com\sistema\model\ItemCarrinho.java ^
  src\main\java\com\sistema\model\Venda.java ^
  src\main\java\com\sistema\model\ItemVenda.java ^
  src\main\java\com\sistema\model\MovimentacaoEstoque.java ^
  src\main\java\com\sistema\db\Banco.java ^
  src\main\java\com\sistema\service\ClienteService.java ^
  src\main\java\com\sistema\service\FuncionarioService.java ^
  src\main\java\com\sistema\service\FornecedorService.java ^
  src\main\java\com\sistema\service\ProdutoService.java ^
  src\main\java\com\sistema\service\VendaService.java ^
  src\main\java\com\sistema\service\MovimentacaoService.java ^
  src\main\java\com\sistema\service\EmailService.java ^
  src\main\java\com\sistema\ui\Tema.java ^
  src\main\java\com\sistema\ui\BotaoArredondado.java ^
  src\main\java\com\sistema\ui\CampoTexto.java ^
  src\main\java\com\sistema\ui\MascaraCampo.java ^
  src\main\java\com\sistema\ui\ClientePanel.java ^
  src\main\java\com\sistema\ui\FuncionarioPanel.java ^
  src\main\java\com\sistema\ui\FornecedorPanel.java ^
  src\main\java\com\sistema\ui\ProdutoPanel.java ^
  src\main\java\com\sistema\ui\PdvPanel.java ^
  src\main\java\com\sistema\ui\HistoricoPanel.java ^
  src\main\java\com\sistema\ui\RelatorioEstoquePanel.java ^
  src\main\java\com\sistema\ui\RelatorioFinanceiroPanel.java ^
  src\main\java\com\sistema\ui\MovimentacaoPanel.java ^
  src\main\java\com\sistema\ui\MeuPerfilDialog.java ^
  src\main\java\com\sistema\ui\ConfigEmailDialog.java ^
  src\main\java\com\sistema\ui\RedefinirSenhaDialog.java ^
  src\main\java\com\sistema\ui\BuscaRapidaDialog.java ^
  src\main\java\com\sistema\ui\TelaPrincipal.java ^
  src\main\java\com\sistema\ui\TelaLogin.java ^
  src\main\java\com\sistema\api\ApiUtils.java ^
  src\main\java\com\sistema\api\AuthHandler.java ^
  src\main\java\com\sistema\api\ClienteHandler.java ^
  src\main\java\com\sistema\api\ProdutoHandler.java ^
  src\main\java\com\sistema\api\FornecedorHandler.java ^
  src\main\java\com\sistema\api\VendaHandler.java ^
  src\main\java\com\sistema\api\FuncionarioHandler.java ^
  src\main\java\com\sistema\api\MovimentacaoHandler.java ^
  src\main\java\com\sistema\api\RelatorioHandler.java ^
  src\main\java\com\sistema\api\ResetSenhaHandler.java ^
  src\main\java\com\sistema\api\ApiServer.java ^
  src\main\java\com\sistema\Main.java

if %errorlevel% neq 0 (
    echo ERRO na compilacao!
    pause
    exit /b 1
)

echo Compilado com sucesso. Iniciando...
java -Dfile.encoding=UTF-8 -cp "out;%CP%" com.sistema.Main
if %errorlevel% neq 0 (
    echo.
    echo ERRO ao executar o sistema. Verifique a mensagem acima.
    pause
)
