# NEXORA Verificação Android
Projeto Android nativo (Java, sem bibliotecas de execução externas), para diagnóstico local e encaminhamento a telas oficiais. Não é um produto da CAIXA e não altera nem contorna a verificação de segurança do banco. Solicita somente ACCESS_NETWORK_STATE (permissão normal, sem INTERNET), não faz conexões de rede e não coleta credenciais. Não garante aprovação pela CAIXA.

## Antes de instalar
A recomendação é tentar as configurações oficiais antes de instalar outro APK. Instalação externa, por si só, pode aumentar o problema. Desative o modo desenvolvedor e a depuração; revise somente permissões desnecessárias de apps recém-criados, mantenha o Play Protect ativo e reinicie. Se usar acessibilidade por necessidade, preserve o recurso assistivo e consulte o suporte.
Não desinstale apps sem backup. Não faça reset de fábrica como primeira tentativa.

## Compilar
Este pacote contém código-fonte, não um APK. O ambiente de criação não dispunha de JDK completo nem SDK/build-tools Android; portanto não houve compilação nem teste em aparelho.
1. Abra a pasta android-security-check no Android Studio com JDK 17 e Android SDK 35, AGP 8.7.3 e Gradle 8.9 (obtenha-os pelos canais oficiais do Android Studio). O Gradle é necessário localmente, não há wrapper incluído.
2. Sincronize e gere uma versão release assinada pelo assistente Generate Signed Bundle/APK, usando sua própria chave protegida. Não use a chave de outro aplicativo.
3. Revise as permissões no APK Analyzer, teste em aparelho secundário e somente então considere instalar. Não habilite modo desenvolvedor nem instalação externa no celular bancário só para testar.

## Novidades 2.0
Observa o tipo da rede ativa, indicação de VPN, conectividade validada pelo Android, estado reportado do DNS particular e valores de data/fuso automáticos. A leitura de dados locais não garante conectividade com a CAIXA. Permite copiar um relatório sem IP, SSID, hostname DNS, nome de conta ou dados bancários.
Use o relatório e o código B-TZ-BLK-LGN para avaliação do suporte oficial da CAIXA. Se já desinstalou os apps causadores, não reative serviços ou instale novamente apenas para testar. Prefira executar o diagnóstico em dispositivo secundário antes de considerar o Moto G15.
## Limitações
As APIs de terceiros não permitem confirmar o modo desenvolvedor e a depuração USB de forma confiável. A aplicação abre as telas correspondentes; a confirmação é manual. A quantidade de serviços de acessibilidade reportada pela API não exclui outros riscos. A verificação do bloqueio de tela e a data do patch não são atestação de integridade. O projeto não acessa Play Integrity nem o aplicativo da CAIXA. 
Referências:
- https://www.caixa.gov.br/seguranca/na-internet/Paginas/default.aspx
- https://support.google.com/android/answer/7165974?hl=pt-BR
- https://developer.android.com/reference/android/provider/Settings.Global
